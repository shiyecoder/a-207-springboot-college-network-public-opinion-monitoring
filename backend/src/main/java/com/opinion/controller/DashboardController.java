package com.opinion.controller;

import com.opinion.common.Result;
import com.opinion.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘控制器
 * 提供管理员、分析师、监管员等不同角色的仪表盘数据接口
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private OpinionDataService opinionDataService;

    @Autowired
    private OpinionWarningService opinionWarningService;

    @Autowired
    private UniversityService universityService;

    @Autowired
    private HotEventService hotEventService;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Autowired
    private OpinionReportService opinionReportService;

    /**
     * 获取管理员仪表盘数据
     * 包含系统总体统计信息、情感分布、平台分布、日期趋势等
     * @return 管理员仪表盘数据
     */
    @GetMapping("/admin")
    public Result<?> getAdminDashboard() {
        try {
            Map<String, Object> dashboard = new HashMap<>();

            // 用户总数
            long totalUsers = sysUserService.countAll();
            dashboard.put("totalUsers", totalUsers);
            dashboard.put("userCount", totalUsers);

            // 舆情数据统计
            Map<String, Object> statistics = opinionDataService.getStatistics();
            dashboard.put("totalOpinions", statistics.get("total"));
            dashboard.put("totalOpinion", statistics.get("total"));
            dashboard.put("todayNew", statistics.get("todayNew"));

            // 预警统计
            long totalWarnings = opinionWarningService.countAll();
            long pendingWarnings = opinionWarningService.countPending();
            dashboard.put("totalWarnings", totalWarnings);
            dashboard.put("pendingWarnings", pendingWarnings);
            dashboard.put("pendingWarning", pendingWarnings);

            // 高校数据
            dashboard.put("universities", universityService.findAll());

            // 情感分布
            dashboard.put("sentimentDistribution", opinionDataService.getSentimentDistribution());

            // 平台分布
            dashboard.put("platformDistribution", opinionDataService.getPlatformDistribution());

            // 高校分布
            dashboard.put("universityDistribution", opinionDataService.getUniversityDistribution());

            // 日期趋势
            dashboard.put("dateTrend", opinionDataService.getDateTrend());

            // 按高校统计情感分布
            dashboard.put("sentimentByUniversity", opinionDataService.getSentimentByUniversity());

            // 情绪分布
            dashboard.put("emotionDistribution", opinionDataService.getEmotionDistribution());

            // 地区分布
            dashboard.put("areaDistribution", opinionDataService.getAreaDistribution());

            // 热门关键词
            dashboard.put("keywordsTop", opinionDataService.getKeywordsTop(20));

            return Result.success(dashboard);
        } catch (Exception e) {
            return Result.error("获取仪表盘数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取分析师仪表盘数据
     * 包含舆情分析相关的统计信息
     * @return 分析师仪表盘数据
     */
    @GetMapping("/analyst")
    public Result<?> getAnalystDashboard() {
        try {
            Map<String, Object> dashboard = new HashMap<>();

            // 舆情数据统计
            Map<String, Object> statistics = opinionDataService.getStatistics();
            dashboard.put("statistics", statistics);

            // 情感分布
            dashboard.put("sentimentDistribution", opinionDataService.getSentimentDistribution());

            // 平台分布
            dashboard.put("platformDistribution", opinionDataService.getPlatformDistribution());

            // 日期趋势
            dashboard.put("dateTrend", opinionDataService.getDateTrend());

            // 按高校统计情感
            dashboard.put("sentimentByUniversity", opinionDataService.getSentimentByUniversity());

            // 情绪分布
            dashboard.put("emotionDistribution", opinionDataService.getEmotionDistribution());

            // 地区分布
            dashboard.put("areaDistribution", opinionDataService.getAreaDistribution());

            // 热门关键词
            dashboard.put("keywordsTop", opinionDataService.getKeywordsTop(30));

            // 预警统计
            long pendingWarnings = opinionWarningService.countPending();
            dashboard.put("pendingWarnings", pendingWarnings);

            return Result.success(dashboard);
        } catch (Exception e) {
            return Result.error("获取分析师仪表盘数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取监管员仪表盘数据（指定高校）
     * 包含该高校的舆情统计、预警等信息
     * @param universityId 高校ID
     * @return 监管员仪表盘数据
     */
    @GetMapping("/supervisor/{universityId}")
    public Result<?> getSupervisorDashboard(@PathVariable Long universityId) {
        try {
            Map<String, Object> dashboard = new HashMap<>();

            // 高校信息
            dashboard.put("university", universityService.findById(universityId));

            // 该高校舆情数据统计
            Map<String, Object> statistics = opinionDataService.getStatistics();
            dashboard.put("statistics", statistics);
            dashboard.put("totalOpinion", statistics.get("total"));
            dashboard.put("positiveCount", statistics.get("positiveCount"));
            dashboard.put("negativeCount", statistics.get("negativeCount"));

            // 预警统计
            long pendingWarnings = opinionWarningService.countPending();
            dashboard.put("pendingWarnings", pendingWarnings);
            dashboard.put("pendingWarning", pendingWarnings);

            // 情感分布
            dashboard.put("sentimentDistribution", opinionDataService.getSentimentDistribution());

            // 平台分布
            dashboard.put("platformDistribution", opinionDataService.getPlatformDistribution());

            // 日期趋势
            dashboard.put("dateTrend", opinionDataService.getDateTrend());

            // 情绪词分布
            dashboard.put("emotionDistribution", opinionDataService.getEmotionDistribution());

            // 地区分布
            dashboard.put("areaDistribution", opinionDataService.getAreaDistribution());

            // 热门关键词
            dashboard.put("keywordsTop", opinionDataService.getKeywordsTop(15));

            return Result.success(dashboard);
        } catch (Exception e) {
            return Result.error("获取监管员仪表盘数据失败：" + e.getMessage());
        }
    }
}
