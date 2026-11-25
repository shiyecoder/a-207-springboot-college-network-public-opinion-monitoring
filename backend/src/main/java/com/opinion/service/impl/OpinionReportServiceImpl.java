package com.opinion.service.impl;

import com.opinion.common.PageResult;
import com.opinion.entity.OpinionReport;
import com.opinion.entity.University;
import com.opinion.mapper.OpinionReportMapper;
import com.opinion.service.OpinionDataService;
import com.opinion.service.OpinionReportService;
import com.opinion.service.UniversityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 舆情报告服务实现类
 * 实现报告查询、增删改等业务逻辑
 */
@Service
public class OpinionReportServiceImpl implements OpinionReportService {

    @Autowired
    private OpinionReportMapper opinionReportMapper;

    @Autowired
    private OpinionDataService opinionDataService;

    @Autowired
    private UniversityService universityService;

    /**
     * 根据ID查询报告
     */
    @Override
    public OpinionReport findById(Long id) {
        return opinionReportMapper.findById(id);
    }

    /**
     * 条件分页查询报告列表
     */
    @Override
    public PageResult<OpinionReport> findList(String reportType, Long universityId, String status, boolean excludeDraft, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<OpinionReport> list = opinionReportMapper.findList(reportType, universityId, status, excludeDraft, offset, pageSize);
        long total = opinionReportMapper.count(reportType, universityId, status, excludeDraft);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    /**
     * 新增报告
     */
    @Override
    public int add(OpinionReport report) {
        report.setCreateTime(new Date());
        report.setUpdateTime(new Date());
        return opinionReportMapper.insert(report);
    }

    /**
     * 更新报告信息
     */
    @Override
    public int update(OpinionReport report) {
        report.setUpdateTime(new Date());
        return opinionReportMapper.update(report);
    }

    /**
     * 根据ID删除报告
     */
    @Override
    public int delete(Long id) {
        return opinionReportMapper.deleteById(id);
    }

    @Override
    public int publish(Long id) {
        OpinionReport report = opinionReportMapper.findById(id);
        if (report == null) {
            throw new RuntimeException("报告不存在");
        }
        if (!"草稿".equals(report.getStatus())) {
            throw new RuntimeException("只有草稿状态的报告才能发布");
        }
        OpinionReport update = new OpinionReport();
        update.setId(id);
        update.setStatus("已发布");
        update.setPublishTime(new Date());
        update.setUpdateTime(new Date());
        return opinionReportMapper.update(update);
    }

    @Override
    public int push(Long id) {
        OpinionReport report = opinionReportMapper.findById(id);
        if (report == null) {
            throw new RuntimeException("报告不存在");
        }
        if (!"已发布".equals(report.getStatus())) {
            throw new RuntimeException("只有已发布状态的报告才能推送");
        }
        OpinionReport update = new OpinionReport();
        update.setId(id);
        update.setStatus("已推送");
        update.setPushTime(new Date());
        update.setUpdateTime(new Date());
        return opinionReportMapper.update(update);
    }

    @Override
    public OpinionReport generateReport(Long universityId, String reportType, Long creatorId) {
        University university = universityService.findById(universityId);
        if (university == null) {
            throw new RuntimeException("高校不存在");
        }

        Date latestTime = opinionDataService.getLatestPublishTimeByUniversity(universityId);
        if (latestTime == null) {
            throw new RuntimeException("该高校暂无舆情数据，无法生成报告");
        }
        Date[] dateRange = calculateDateRange(reportType, latestTime);
        Date startDate = dateRange[0];
        Date endDate = dateRange[1];
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        Map<String, Object> stats = opinionDataService.countByUniversityAndDateRange(universityId, startDate, endDate);
        List<Map<String, Object>> platformDist = opinionDataService.getPlatformDistributionByUniversity(universityId, startDate, endDate);
        List<Map<String, Object>> keywordsTop = opinionDataService.getKeywordsTopByUniversity(universityId, startDate, endDate, 10);
        List<Map<String, Object>> sensitiveHits = opinionDataService.countSensitiveHitsByUniversity(universityId, startDate, endDate);

        long total = toLong(stats.get("total"));
        long positive = toLong(stats.get("positiveCount"));
        long neutral = toLong(stats.get("neutralCount"));
        long negative = toLong(stats.get("negativeCount"));

        String title = university.getName() + "舆情" + reportType
                + " (" + sdf.format(startDate) + " ~ " + sdf.format(endDate) + ")";

        StringBuilder content = new StringBuilder();

        content.append("一、概述\n\n");
        content.append("本报告统计时间段：").append(sdf.format(startDate)).append(" 至 ").append(sdf.format(endDate)).append("。\n");
        content.append("在此期间，").append(university.getName()).append("相关舆情数据共计 ").append(total).append(" 条。");
        if (total > 0) {
            content.append("其中正面舆情 ").append(positive).append(" 条（占比 ")
                    .append(String.format("%.1f", positive * 100.0 / total)).append("%），");
            content.append("中性舆情 ").append(neutral).append(" 条（占比 ")
                    .append(String.format("%.1f", neutral * 100.0 / total)).append("%），");
            content.append("负面舆情 ").append(negative).append(" 条（占比 ")
                    .append(String.format("%.1f", negative * 100.0 / total)).append("%）。");
        }
        content.append("\n\n");

        content.append("二、情感分析\n\n");
        if (total == 0) {
            content.append("该时间段内暂无舆情数据。\n\n");
        } else {
            content.append("正面舆情：").append(positive).append(" 条\n");
            content.append("中性舆情：").append(neutral).append(" 条\n");
            content.append("负面舆情：").append(negative).append(" 条\n");
            if (negative > 0 && total > 0) {
                double negRate = negative * 100.0 / total;
                if (negRate > 30) {
                    content.append("【注意】负面舆情占比较高，建议重点关注并及时应对。\n");
                }
            }
            content.append("\n");
        }

        content.append("三、平台分布\n\n");
        if (platformDist.isEmpty()) {
            content.append("暂无平台分布数据。\n\n");
        } else {
            for (int i = 0; i < platformDist.size(); i++) {
                Map<String, Object> item = platformDist.get(i);
                content.append(i + 1).append(". ").append(item.get("name"))
                        .append("：").append(item.get("value")).append(" 条\n");
            }
            content.append("\n");
        }

        content.append("四、热门关键词 TOP10\n\n");
        if (keywordsTop.isEmpty()) {
            content.append("暂无关键词数据。\n\n");
        } else {
            for (int i = 0; i < keywordsTop.size(); i++) {
                Map<String, Object> item = keywordsTop.get(i);
                content.append(i + 1).append(". ").append(item.get("name"))
                        .append("（出现 ").append(item.get("value")).append(" 次）\n");
            }
            content.append("\n");
        }

        content.append("五、敏感词预警\n\n");
        if (sensitiveHits.isEmpty()) {
            content.append("该时间段内未检测到敏感词命中。\n\n");
        } else {
            long totalHits = 0;
            for (Map<String, Object> item : sensitiveHits) {
                totalHits += toLong(item.get("value"));
            }
            content.append("共检测到 ").append(totalHits).append(" 条舆情数据命中敏感词，涉及以下敏感词：\n");
            for (Map<String, Object> item : sensitiveHits) {
                content.append("- ").append(item.get("name")).append("：命中 ")
                        .append(item.get("value")).append(" 条\n");
            }
            content.append("\n");
        }

        content.append("六、总结与建议\n\n");
        if (total == 0) {
            content.append("该时间段内暂无舆情数据，建议持续关注舆情动态。\n");
        } else if (negative == 0) {
            content.append("该时间段内未发现负面舆情，整体舆论环境良好。建议继续保持正面宣传，维护良好的网络形象。\n");
        } else if (negative * 100.0 / total <= 10) {
            content.append("负面舆情占比较低，整体舆论环境较好。建议关注负面舆情内容，及时回应公众关切。\n");
        } else if (negative * 100.0 / total <= 30) {
            content.append("存在一定比例的负面舆情，建议加强舆情监控，针对负面内容制定应对策略，及时发布正面信息引导舆论。\n");
        } else {
            content.append("负面舆情占比较高，建议立即启动舆情应急预案，组织专项调查并及时发布权威信息回应社会关切，同时加强正面宣传以改善舆论环境。\n");
        }

        OpinionReport report = new OpinionReport();
        report.setTitle(title);
        report.setReportType(reportType);
        report.setContent(content.toString());
        report.setUniversityId(universityId);
        report.setCreatorId(creatorId);
        report.setStatus("草稿");
        report.setCreateTime(new Date());
        report.setUpdateTime(new Date());
        opinionReportMapper.insert(report);

        return opinionReportMapper.findById(report.getId());
    }

    /**
     * 基于数据最新发布时间计算报告的统计时间范围
     * 日报：最新数据所在当天
     * 周报：最新数据所在周（周一至周日）
     * 月报：最新数据所在月
     */
    private Date[] calculateDateRange(String reportType, Date latestTime) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(latestTime);

        Calendar endCal = Calendar.getInstance();
        endCal.setTime(latestTime);

        switch (reportType) {
            case "日报":
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                endCal.set(Calendar.HOUR_OF_DAY, 23);
                endCal.set(Calendar.MINUTE, 59);
                endCal.set(Calendar.SECOND, 59);
                endCal.set(Calendar.MILLISECOND, 999);
                break;
            case "周报":
                cal.setFirstDayOfWeek(Calendar.MONDAY);
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                endCal.setTime(cal.getTime());
                endCal.add(Calendar.DAY_OF_MONTH, 6);
                endCal.set(Calendar.HOUR_OF_DAY, 23);
                endCal.set(Calendar.MINUTE, 59);
                endCal.set(Calendar.SECOND, 59);
                endCal.set(Calendar.MILLISECOND, 999);
                break;
            case "月报":
                cal.set(Calendar.DAY_OF_MONTH, 1);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                endCal.set(Calendar.DAY_OF_MONTH, endCal.getActualMaximum(Calendar.DAY_OF_MONTH));
                endCal.set(Calendar.HOUR_OF_DAY, 23);
                endCal.set(Calendar.MINUTE, 59);
                endCal.set(Calendar.SECOND, 59);
                endCal.set(Calendar.MILLISECOND, 999);
                break;
            default:
                throw new RuntimeException("不支持的报告类型：" + reportType);
        }
        return new Date[]{cal.getTime(), endCal.getTime()};
    }

    private long toLong(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Number) return ((Number) obj).longValue();
        try { return Long.parseLong(obj.toString()); } catch (Exception e) { return 0; }
    }
}
