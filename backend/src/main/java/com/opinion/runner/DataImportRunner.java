package com.opinion.runner;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 数据导入启动器
 * 系统启动时自动检测opinion_data表数据量，
 * 若不足100条则自动从data目录下Excel文件导入舆情数据
 */
@Component
@Order(1)
public class DataImportRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataImportRunner.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 批量插入大小 */
    private static final int BATCH_SIZE = 500;

    /** 高校名称与ID的映射关系 */
    private static final String[][] UNIVERSITY_MAP = {
            {"清华大学", "1"},
            {"北京理工大学", "3"},
            {"北京科技大学", "4"},
            {"北京协和医学院", "5"},
            {"北京大学", "2"}
    };

    /** 匹配分析词中 高校名(数字) 格式的正则 */
    private static final Pattern ANALYSIS_PATTERN = Pattern.compile("([\\u4e00-\\u9fa5]+)\\((\\d+)\\)");

    @Override
    public void run(String... args) throws Exception {
        try {
            // 检查当前数据量
            Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM opinion_data", Long.class);
            if (count != null && count >= 100) {
                log.info("舆情数据表已有{}条记录，跳过数据导入", count);
                return;
            }
            log.info("舆情数据表仅有{}条记录，开始导入数据...", count);

            // 优先读取data目录下的Excel文件
            List<File> excelFiles = findExcelFiles();
            if (excelFiles.isEmpty()) {
                log.warn("未找到data目录下的Excel文件，尝试回退读取高校数据.csv");
                File csvFile = findCsvFile();
                if (csvFile == null) {
                    log.warn("未找到可用的数据源文件，跳过导入");
                    return;
                }
                log.info("回退使用CSV文件: {}", csvFile.getAbsolutePath());
                // 清空现有数据
                resetOpinionDataTable();
                importCsv(csvFile);
                return;
            }
            log.info("找到{}个Excel文件，开始导入", excelFiles.size());
            for (File file : excelFiles) {
                log.info("  - {}", file.getAbsolutePath());
            }
            resetOpinionDataTable();
            importExcelFiles(excelFiles);

        } catch (Exception e) {
            log.error("数据导入失败: {}", e.getMessage(), e);
        }
    }

    private void resetOpinionDataTable() {
        jdbcTemplate.execute("DELETE FROM opinion_data");
        jdbcTemplate.execute("ALTER TABLE opinion_data AUTO_INCREMENT = 1");
        log.info("已清空旧数据，开始导入...");
    }

    /**
     * 在多个可能路径中查找data目录下的Excel文件
     */
    private List<File> findExcelFiles() {
        String[] dataPaths = {
                "data",
                "../data",
                "../../data",
                "../../../data"
        };
        List<File> result = new ArrayList<>();
        for (String path : dataPaths) {
            File dataDir = new File(path);
            if (!dataDir.exists() || !dataDir.isDirectory()) {
                continue;
            }
            File[] files = dataDir.listFiles((dir, name) -> {
                String lowerName = name.toLowerCase(Locale.ROOT);
                return lowerName.endsWith(".xlsx") || lowerName.endsWith(".xls");
            });
            if (files != null && files.length > 0) {
                result.addAll(Arrays.asList(files));
                break;
            }
        }
        result.sort(Comparator.comparing(File::getName));
        return result;
    }

    /**
     * 在多个可能的路径中查找CSV文件
     */
    private File findCsvFile() {
        String[] paths = {
                "高校数据.csv",
                "../高校数据.csv",
                "../../高校数据.csv",
                "../../../高校数据.csv"
        };
        for (String path : paths) {
            File file = new File(path);
            if (file.exists() && file.isFile()) {
                return file;
            }
        }
        String userDir = System.getProperty("user.dir");
        log.info("当前工作目录: {}", userDir);
        return null;
    }

    private void importExcelFiles(List<File> excelFiles) throws Exception {
        String insertSql = buildInsertSql();
        int totalImported = 0;
        int totalErrors = 0;
        DataFormatter formatter = new DataFormatter();

        for (File excelFile : excelFiles) {
            log.info("正在导入Excel文件: {}", excelFile.getName());
            Long fileUniversityId = determineUniversityIdFromFileName(excelFile.getName());
            if (fileUniversityId == null) {
                log.warn("无法根据文件名识别高校，将回退到analysis_word推断: {}", excelFile.getName());
            } else {
                log.info("文件 {} 识别高校ID: {}", excelFile.getName(), fileUniversityId);
            }
            try (InputStream is = new FileInputStream(excelFile);
                 Workbook workbook = WorkbookFactory.create(is)) {
                if (workbook.getNumberOfSheets() == 0) {
                    log.warn("Excel文件没有工作表，已跳过: {}", excelFile.getName());
                    continue;
                }
                Sheet sheet = workbook.getSheetAt(0);
                int lastRowNum = sheet.getLastRowNum();
                List<Object[]> batchParams = new ArrayList<>();

                // 跳过表头，从第2行开始
                for (int rowIndex = 1; rowIndex <= lastRowNum; rowIndex++) {
                    Row row = sheet.getRow(rowIndex);
                    if (row == null) {
                        continue;
                    }
                    try {
                        String[] line = new String[23];
                        for (int col = 0; col < line.length; col++) {
                            line[col] = getCellStringValue(row.getCell(col), formatter);
                        }
                        Object[] params = buildInsertParams(line, fileUniversityId);
                        if (params == null) {
                            continue;
                        }
                        batchParams.add(params);
                        if (batchParams.size() >= BATCH_SIZE) {
                            int[] result = executeBatchInsert(insertSql, batchParams);
                            totalImported += result[0];
                            totalErrors += result[1];
                        }
                    } catch (Exception rowEx) {
                        totalErrors++;
                        if (totalErrors <= 5) {
                            log.warn("文件{}第{}行解析失败: {}", excelFile.getName(), rowIndex + 1, rowEx.getMessage());
                        }
                    }
                }
                if (!batchParams.isEmpty()) {
                    int[] result = executeBatchInsert(insertSql, batchParams);
                    totalImported += result[0];
                    totalErrors += result[1];
                }
            }
        }

        printImportSummary("Excel", totalImported, totalErrors);
    }

    /**
     * 导入CSV文件数据到数据库
     * 使用OpenCSV解析，JdbcTemplate批量插入
     */
    private void importCsv(File csvFile) throws Exception {
        String insertSql = buildInsertSql();
        int totalImported = 0;
        int totalErrors = 0;
        List<Object[]> batchParams = new ArrayList<>();

        try (InputStreamReader isr = new InputStreamReader(new FileInputStream(csvFile), StandardCharsets.UTF_8);
             CSVReader reader = new CSVReaderBuilder(isr).build()) {
            String[] header = reader.readNext();
            if (header == null) {
                log.warn("CSV文件为空");
                return;
            }

            String[] line;
            while ((line = reader.readNext()) != null) {
                try {
                    Object[] params = buildInsertParams(line, null);
                    if (params == null) {
                        continue;
                    }
                    batchParams.add(params);

                    if (batchParams.size() >= BATCH_SIZE) {
                        int[] result = executeBatchInsert(insertSql, batchParams);
                        totalImported += result[0];
                        totalErrors += result[1];
                        if (totalImported % 2000 == 0) {
                            log.info("已导入 {} 条数据...", totalImported);
                        }
                    }
                } catch (Exception e) {
                    totalErrors++;
                    if (totalErrors <= 5) {
                        log.warn("第{}行数据解析失败: {}", totalImported + totalErrors, e.getMessage());
                    }
                }
            }

            // 插入剩余数据
            if (!batchParams.isEmpty()) {
                int[] result = executeBatchInsert(insertSql, batchParams);
                totalImported += result[0];
                totalErrors += result[1];
            }
        }
        printImportSummary("CSV", totalImported, totalErrors);
    }

    private String buildInsertSql() {
        return "INSERT INTO opinion_data (platform_type, platform, title, summary, source_url, " +
                "publish_time, sentiment, publisher, auth_type, author, original_author, keywords, " +
                "publish_area, mention_area, read_count, like_count, comment_count, forward_count, " +
                "fans_count, emotion_word, ip_location, analysis_word, university_id, create_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";
    }

    private int[] executeBatchInsert(String insertSql, List<Object[]> batchParams) {
        int imported = 0;
        int errors = 0;
        try {
            jdbcTemplate.batchUpdate(insertSql, batchParams);
            imported += batchParams.size();
        } catch (Exception be) {
            log.warn("批量插入失败，尝试逐条插入.. 原因: {}", be.getMessage());
            for (Object[] p : batchParams) {
                try {
                    jdbcTemplate.update(insertSql, p);
                    imported++;
                } catch (Exception se) {
                    errors++;
                }
            }
        }
        batchParams.clear();
        return new int[]{imported, errors};
    }

    private void printImportSummary(String sourceType, int totalImported, int totalErrors) {
        log.info("============================================");
        log.info("  {}数据导入完成！", sourceType);
        log.info("  成功导入: {} 条", totalImported);
        log.info("  解析失败: {} 条", totalErrors);
        log.info("============================================");
    }

    private String getCellStringValue(Cell cell, DataFormatter formatter) {
        if (cell == null) {
            return "";
        }
        String value = formatter.formatCellValue(cell);
        return value != null ? value.trim() : "";
    }

    private Object[] buildInsertParams(String[] line, Long forcedUniversityId) {
        if (line == null || line.length < 22) {
            return null;
        }
        String platformType = safeGet(line, 1);
        String platform = safeGet(line, 2);
        String title = safeGet(line, 3);
        String summary = safeGet(line, 4);
        String sourceUrl = safeGet(line, 5);
        String publishTimeStr = safeGet(line, 6);
        String sentiment = safeGet(line, 7);
        String publisher = safeGet(line, 8);
        String authType = safeGet(line, 9);
        String author = safeGet(line, 10);
        String originalAuthor = safeGet(line, 11);
        String keywords = safeGet(line, 12);
        String publishArea = safeGet(line, 13);
        String mentionArea = safeGet(line, 14);
        int readCount = safeParseInt(line, 15);
        int likeCount = safeParseInt(line, 16);
        int commentCount = safeParseInt(line, 17);
        int forwardCount = safeParseInt(line, 18);
        int fansCount = safeParseInt(line, 19);
        String emotionWord = safeGet(line, 20);
        String ipLocation = safeGet(line, 21);
        String analysisWord = line.length > 22 ? safeGet(line, 22) : "";

        Timestamp publishTime = parseTimestamp(publishTimeStr);
        Long universityId = forcedUniversityId != null ? forcedUniversityId : determineUniversityId(analysisWord);

        title = truncate(title, 500);
        sourceUrl = truncate(sourceUrl, 500);
        keywords = truncate(keywords, 500);
        analysisWord = truncate(analysisWord, 500);
        publishArea = truncate(publishArea, 200);
        mentionArea = truncate(mentionArea, 200);
        publisher = truncate(publisher, 100);
        author = truncate(author, 100);
        originalAuthor = truncate(originalAuthor, 100);
        emotionWord = truncate(emotionWord, 100);
        ipLocation = truncate(ipLocation, 100);
        authType = truncate(authType, 50);
        platformType = truncate(platformType, 50);
        platform = truncate(platform, 50);
        sentiment = truncate(sentiment, 20);

        return new Object[]{
                platformType, platform, title, summary, sourceUrl,
                publishTime, sentiment, publisher, authType, author,
                originalAuthor, keywords, publishArea, mentionArea,
                readCount, likeCount, commentCount, forwardCount,
                fansCount, emotionWord, ipLocation, analysisWord,
                universityId
        };
    }

    /**
     * 根据文件名确定高校ID（Excel导入优先使用）
     */
    private Long determineUniversityIdFromFileName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return null;
        }
        String lowerFileName = fileName.toLowerCase(Locale.ROOT);
        for (String[] mapping : UNIVERSITY_MAP) {
            String universityName = mapping[0];
            if (fileName.contains(universityName) || lowerFileName.contains(universityName.toLowerCase(Locale.ROOT))) {
                return Long.parseLong(mapping[1]);
            }
        }
        return null;
    }

    private Timestamp parseTimestamp(String publishTimeStr) {
        if (publishTimeStr == null || publishTimeStr.trim().isEmpty()) {
            return new Timestamp(System.currentTimeMillis());
        }
        String value = publishTimeStr.trim();
        List<String> formats = Arrays.asList(
                "yyyy/MM/dd HH:mm:ss",
                "yyyy/MM/dd H:mm:ss",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-M-d H:mm:ss",
                "yyyy/MM/dd HH:mm",
                "yyyy-MM-dd HH:mm"
        );
        for (String format : formats) {
            try {
                return new Timestamp(new SimpleDateFormat(format).parse(value).getTime());
            } catch (Exception ignore) {
                // 尝试下一个格式
            }
        }
        return new Timestamp(System.currentTimeMillis());
    }

    /**
     * 根据分析词字段判断关联的高校ID
     * 分析词格式: 清华大学(4) 北京大学(4) 北京理工大学(5)
     */
    private Long determineUniversityId(String analysisWord) {
        if (analysisWord == null || analysisWord.isEmpty()) return null;

        String bestName = null;
        int bestCount = 0;

        Matcher matcher = ANALYSIS_PATTERN.matcher(analysisWord);
        while (matcher.find()) {
            String name = matcher.group(1);
            int count = Integer.parseInt(matcher.group(2));
            for (String[] mapping : UNIVERSITY_MAP) {
                if (name.contains(mapping[0])) {
                    if (count > bestCount) {
                        bestCount = count;
                        bestName = mapping[0];
                    }
                }
            }
        }

        if (bestName == null) {
            for (String[] mapping : UNIVERSITY_MAP) {
                if (analysisWord.contains(mapping[0])) {
                    return Long.parseLong(mapping[1]);
                }
            }
            return null;
        }

        for (String[] mapping : UNIVERSITY_MAP) {
            if (mapping[0].equals(bestName)) {
                return Long.parseLong(mapping[1]);
            }
        }
        return null;
    }

    /** 安全获取数组元素 */
    private String safeGet(String[] arr, int index) {
        if (arr == null || index >= arr.length) return "";
        String val = arr[index];
        return val != null ? val.trim() : "";
    }

    /** 安全解析整数，处理"暂无"等异常值 */
    private int safeParseInt(String[] arr, int index) {
        String val = safeGet(arr, index);
        if (val.isEmpty() || "暂无".equals(val) || "-".equals(val)) return 0;
        try {
            val = val.replace(",", "").replace("，", "");
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            try {
                return (int) Double.parseDouble(val);
            } catch (NumberFormatException ex) {
                return 0;
            }
        }
    }

    /** 截断字符串到指定最大长度 */
    private String truncate(String str, int maxLen) {
        if (str == null) return null;
        return str.length() > maxLen ? str.substring(0, maxLen) : str;
    }
}
