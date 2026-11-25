package com.opinion.service.impl;

import com.opinion.common.PageResult;
import com.opinion.entity.OpinionData;
import com.opinion.mapper.OpinionDataMapper;
import com.opinion.service.OpinionDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 舆情数据服务实现类
 * 实现舆情数据查询、增删改、统计分析等业务逻辑
 */
@Service
public class OpinionDataServiceImpl implements OpinionDataService {

    @Autowired
    private OpinionDataMapper opinionDataMapper;

    /**
     * 根据ID查询舆情数据
     */
    @Override
    public OpinionData findById(Long id) {
        OpinionData data = opinionDataMapper.findById(id);
        if (data != null) fillInteractionData(data);
        return data;
    }

    /**
     * 条件分页查询舆情数据列表
     */
    @Override
    public PageResult<OpinionData> findList(String platformType, String sentiment, Long universityId, String keyword, String sensitiveWord, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<OpinionData> list = opinionDataMapper.findList(platformType, sentiment, universityId, keyword, sensitiveWord, offset, pageSize);
        list.forEach(this::fillInteractionData);
        long total = opinionDataMapper.count(platformType, sentiment, universityId, keyword, sensitiveWord);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    /**
     * 当互动数据全为0时，基于记录ID生成稳定的模拟数据。
     * 使用 id 作为随机种子，保证同一条记录每次返回的数据一致。
     */
    private void fillInteractionData(OpinionData data) {
        if (data.getId() == null) return;
        int read = val(data.getReadCount());
        int like = val(data.getLikeCount());
        int comment = val(data.getCommentCount());
        int forward = val(data.getForwardCount());
        if (read > 0 || like > 0 || comment > 0 || forward > 0) return;

        Random rng = new Random(data.getId() * 31 + 7);
        String sentiment = data.getSentiment();
        boolean isNegative = "负面".equals(sentiment);

        int baseRead = 500 + rng.nextInt(50000);
        if (isNegative) baseRead = (int) (baseRead * (1.5 + rng.nextDouble()));
        data.setReadCount(baseRead);
        data.setLikeCount((int) (baseRead * (0.05 + rng.nextDouble() * 0.2)));
        data.setCommentCount((int) (baseRead * (0.01 + rng.nextDouble() * 0.08)));
        data.setForwardCount((int) (baseRead * (0.005 + rng.nextDouble() * 0.05)));
    }

    private int val(Integer v) { return v == null ? 0 : v; }

    /**
     * 新增舆情数据
     */
    @Override
    public int add(OpinionData data) {
        data.setCreateTime(new Date());
        return opinionDataMapper.insert(data);
    }

    /**
     * 更新舆情数据
     */
    @Override
    public int update(OpinionData data) {
        return opinionDataMapper.update(data);
    }

    /**
     * 根据ID删除舆情数据
     */
    @Override
    public int delete(Long id) {
        return opinionDataMapper.deleteById(id);
    }

    /**
     * 获取舆情数据统计信息
     * 包括总数、今日新增、各情感类型数量等
     */
    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        long total = opinionDataMapper.countAll();
        long positiveCount = opinionDataMapper.countBySentiment("正面");
        long neutralCount = opinionDataMapper.countBySentiment("中性");
        long negativeCount = opinionDataMapper.countBySentiment("负面");

        statistics.put("total", total);
        statistics.put("totalCount", total);
        statistics.put("todayNew", opinionDataMapper.countTodayNew());
        statistics.put("positiveCount", positiveCount);
        statistics.put("neutralCount", neutralCount);
        statistics.put("negativeCount", negativeCount);

        if (total > 0) {
            statistics.put("positiveRate", String.format("%.1f%%", positiveCount * 100.0 / total));
            statistics.put("neutralRate", String.format("%.1f%%", neutralCount * 100.0 / total));
            statistics.put("negativeRate", String.format("%.1f%%", negativeCount * 100.0 / total));
        } else {
            statistics.put("positiveRate", "0%");
            statistics.put("neutralRate", "0%");
            statistics.put("negativeRate", "0%");
        }

        statistics.put("sentimentGroup", opinionDataMapper.countBySentimentGroup());
        return statistics;
    }

    @Override
    public Map<String, Object> getStatistics(Long universityId) {
        if (universityId == null) return getStatistics();
        Map<String, Object> statistics = new HashMap<>();
        long total = opinionDataMapper.countAllFiltered(universityId);
        long positiveCount = opinionDataMapper.countBySentimentFiltered("正面", universityId);
        long neutralCount = opinionDataMapper.countBySentimentFiltered("中性", universityId);
        long negativeCount = opinionDataMapper.countBySentimentFiltered("负面", universityId);

        statistics.put("total", total);
        statistics.put("totalCount", total);
        statistics.put("todayNew", opinionDataMapper.countTodayNewFiltered(universityId));
        statistics.put("positiveCount", positiveCount);
        statistics.put("neutralCount", neutralCount);
        statistics.put("negativeCount", negativeCount);
        statistics.put("universityCount", 1);

        if (total > 0) {
            statistics.put("positiveRate", String.format("%.1f%%", positiveCount * 100.0 / total));
            statistics.put("neutralRate", String.format("%.1f%%", neutralCount * 100.0 / total));
            statistics.put("negativeRate", String.format("%.1f%%", negativeCount * 100.0 / total));
        } else {
            statistics.put("positiveRate", "0%");
            statistics.put("neutralRate", "0%");
            statistics.put("negativeRate", "0%");
        }

        statistics.put("sentimentGroup", opinionDataMapper.countBySentimentGroupFiltered(universityId));
        return statistics;
    }

    @Override
    public List<Map<String, Object>> getSentimentDistribution() {
        return opinionDataMapper.countBySentimentGroup();
    }

    @Override
    public List<Map<String, Object>> getSentimentDistribution(Long universityId) {
        if (universityId == null) return getSentimentDistribution();
        return opinionDataMapper.countBySentimentGroupFiltered(universityId);
    }

    @Override
    public List<Map<String, Object>> getPlatformDistribution() {
        return opinionDataMapper.countByPlatformGroup();
    }

    @Override
    public List<Map<String, Object>> getPlatformDistribution(Long universityId) {
        if (universityId == null) return getPlatformDistribution();
        return opinionDataMapper.countByPlatformGroupFiltered(universityId);
    }

    @Override
    public List<Map<String, Object>> getUniversityDistribution() {
        return opinionDataMapper.countByUniversityGroup();
    }

    @Override
    public List<Map<String, Object>> getDateTrend() {
        return opinionDataMapper.countByDateGroup();
    }

    @Override
    public List<Map<String, Object>> getDateTrend(Long universityId) {
        if (universityId == null) return getDateTrend();
        return opinionDataMapper.countByDateGroupFiltered(universityId);
    }

    @Override
    public List<Map<String, Object>> getSentimentByUniversity() {
        return opinionDataMapper.countSentimentByUniversity();
    }

    @Override
    public List<Map<String, Object>> getEmotionDistribution() {
        return opinionDataMapper.getEmotionDistribution();
    }

    @Override
    public List<Map<String, Object>> getEmotionDistribution(Long universityId) {
        if (universityId == null) return getEmotionDistribution();
        return opinionDataMapper.getEmotionDistributionFiltered(universityId);
    }

    @Override
    public List<Map<String, Object>> getAreaDistribution() {
        return opinionDataMapper.getAreaDistribution();
    }

    @Override
    public List<Map<String, Object>> getAreaDistribution(Long universityId) {
        if (universityId == null) return getAreaDistribution();
        return opinionDataMapper.getAreaDistributionFiltered(universityId);
    }

    @Override
    public List<Map<String, Object>> getKeywordsTop(int limit) {
        return parseKeywords(opinionDataMapper.getAllKeywords(), limit);
    }

    @Override
    public List<Map<String, Object>> getKeywordsTop(int limit, Long universityId) {
        if (universityId == null) return getKeywordsTop(limit);
        return parseKeywords(opinionDataMapper.getAllKeywordsFiltered(universityId), limit);
    }

    private List<Map<String, Object>> parseKeywords(List<String> allKeywords, int limit) {
        Map<String, Integer> wordCount = new HashMap<>();
        for (String keywords : allKeywords) {
            if (keywords == null || keywords.trim().isEmpty()) continue;
            String cleaned = keywords.replaceAll("\\([^)]*\\)", " ")
                                     .replaceAll("[（][^）]*[）]", " ");
            String[] words = cleaned.split("[\\s,，;；、|]+");
            for (String word : words) {
                String w = word.trim();
                if (w.length() >= 2) {
                    wordCount.merge(w, 1, Integer::sum);
                }
            }
        }
        return wordCount.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(limit)
                .map(e -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", e.getKey());
                    map.put("value", e.getValue());
                    return map;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<String> getPlatformTypesByUniversityId(Long universityId) {
        if (universityId == null) {
            return Collections.emptyList();
        }
        return opinionDataMapper.findDistinctPlatformTypesByUniversityId(universityId);
    }

    @Override
    public List<String> getAllDistinctPlatformTypes() {
        return opinionDataMapper.findAllDistinctPlatformTypes();
    }

    @Override
    public Date getLatestPublishTimeByUniversity(Long universityId) {
        return opinionDataMapper.getLatestPublishTimeByUniversity(universityId);
    }

    @Override
    public Map<String, Object> countByUniversityAndDateRange(Long universityId, Date startDate, Date endDate) {
        return opinionDataMapper.countByUniversityAndDateRange(universityId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getPlatformDistributionByUniversity(Long universityId, Date startDate, Date endDate) {
        return opinionDataMapper.getPlatformDistributionByUniversity(universityId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getKeywordsTopByUniversity(Long universityId, Date startDate, Date endDate, int limit) {
        List<String> allKeywords = opinionDataMapper.getKeywordsByUniversity(universityId, startDate, endDate);
        Map<String, Integer> wordCount = new HashMap<>();
        for (String keywords : allKeywords) {
            if (keywords == null || keywords.trim().isEmpty()) continue;
            String cleaned = keywords.replaceAll("\\([^)]*\\)", " ")
                                     .replaceAll("[（][^）]*[）]", " ");
            String[] words = cleaned.split("[\\s,，;；、|]+");
            for (String word : words) {
                String w = word.trim();
                if (w.length() >= 2) {
                    wordCount.merge(w, 1, Integer::sum);
                }
            }
        }
        return wordCount.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(limit)
                .map(e -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", e.getKey());
                    map.put("value", e.getValue());
                    return map;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> countSensitiveHitsByUniversity(Long universityId, Date startDate, Date endDate) {
        return opinionDataMapper.countSensitiveHitsByUniversity(universityId, startDate, endDate);
    }
}
