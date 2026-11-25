package com.opinion.job;

import com.opinion.entity.OpinionWarning;
import com.opinion.entity.WarningRule;
import com.opinion.mapper.OpinionDataMapper;
import com.opinion.mapper.OpinionWarningMapper;
import com.opinion.mapper.WarningRuleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 预警规则触发定时任务
 * 每30分钟扫描一次所有启用的预警规则，
 * 根据近24小时的舆情数据判断是否触发，触发后自动生成预警记录。
 */
@Component
public class WarningTriggerJob {

    private static final Logger log = LoggerFactory.getLogger(WarningTriggerJob.class);

    @Autowired
    private WarningRuleMapper warningRuleMapper;

    @Autowired
    private OpinionDataMapper opinionDataMapper;

    @Autowired
    private OpinionWarningMapper opinionWarningMapper;

    @Scheduled(fixedRate = 30 * 60 * 1000, initialDelay = 60 * 1000)
    public void execute() {
        log.info("========== 预警规则触发扫描开始 ==========");
        List<WarningRule> rules = warningRuleMapper.findAllEnabled();
        if (rules == null || rules.isEmpty()) {
            log.info("当前无启用的预警规则，跳过扫描");
            return;
        }

        int triggerCount = 0;
        for (WarningRule rule : rules) {
            try {
                boolean triggered = evaluateRule(rule);
                if (triggered) {
                    triggerCount++;
                }
            } catch (Exception e) {
                log.error("评估规则[{}]时出错: {}", rule.getRuleName(), e.getMessage(), e);
            }
        }
        log.info("========== 预警规则触发扫描结束，共触发 {} 条预警 ==========", triggerCount);
    }

    private boolean evaluateRule(WarningRule rule) {
        Long universityId = rule.getUniversityId();
        double threshold = rule.getThreshold() != null ? rule.getThreshold() : 0;
        String ruleType = rule.getRuleType();

        switch (ruleType) {
            case "敏感词触发":
                return evaluateSensitiveWord(rule, universityId, threshold);
            case "负面比例":
                return evaluateNegativeRatio(rule, universityId, threshold);
            case "热度阈值":
                return evaluateHeatThreshold(rule, universityId, threshold);
            default:
                log.warn("未知的规则类型: {}", ruleType);
                return false;
        }
    }

    private String getUniversityLabel(WarningRule rule) {
        if (rule.getUniversityId() == null || rule.getUniversityId() == 0) {
            return "全部高校";
        }
        return rule.getUniversityName() != null ? rule.getUniversityName() : "高校";
    }

    /**
     * 敏感词触发：命中敏感词的舆情数量 >= 阈值时触发
     */
    private boolean evaluateSensitiveWord(WarningRule rule, Long universityId, double threshold) {
        int hitCount = opinionDataMapper.countSensitiveHitsRecent(universityId);
        if (hitCount >= threshold) {
            List<Map<String, Object>> details = opinionDataMapper.getSensitiveHitDetailsRecent(universityId);
            StringBuilder detailStr = new StringBuilder();
            for (Map<String, Object> item : details) {
                detailStr.append(item.get("name")).append("(").append(item.get("value")).append("条) ");
            }

            StringBuilder content = new StringBuilder();
            content.append(String.format(
                    "%s共有 %d 条舆情数据命中敏感词，超过预设阈值 %.0f 条。\n命中详情：%s",
                    getUniversityLabel(rule), hitCount, threshold, detailStr.toString().trim()
            ));

            List<Map<String, Object>> samples = opinionDataMapper.findSensitiveHitSamples(universityId);
            appendSamples(content, samples);

            createWarning(rule, "敏感词触发", determineLevel(hitCount, threshold), content.toString());
            log.info("规则[{}]触发 -> 敏感词命中 {} 条，阈值 {}", rule.getRuleName(), hitCount, threshold);
            return true;
        }
        return false;
    }

    /**
     * 负面比例：负面舆情占比 >= 阈值(百分比)时触发
     */
    private boolean evaluateNegativeRatio(WarningRule rule, Long universityId, double threshold) {
        Double ratio = opinionDataMapper.getNegativeRatioRecent(universityId);
        if (ratio == null) ratio = 0.0;

        if (ratio >= threshold) {
            StringBuilder content = new StringBuilder();
            content.append(String.format(
                    "%s负面舆情占比达 %.1f%%，超过预设阈值 %.1f%%。建议关注负面舆情内容并及时应对。",
                    getUniversityLabel(rule), ratio, threshold
            ));

            List<Map<String, Object>> samples = opinionDataMapper.findNegativeSamples(universityId);
            appendSamples(content, samples);

            createWarning(rule, "负面情绪异常", determineLevel(ratio, threshold), content.toString());
            log.info("规则[{}]触发 -> 负面比例 {}%，阈值 {}%", rule.getRuleName(), String.format("%.1f", ratio), threshold);
            return true;
        }
        return false;
    }

    /**
     * 热度阈值：单条舆情最高热度(阅读+点赞+评论+转发) >= 阈值时触发
     */
    private boolean evaluateHeatThreshold(WarningRule rule, Long universityId, double threshold) {
        Double maxHeat = opinionDataMapper.getMaxHeatRecent(universityId);
        if (maxHeat == null) maxHeat = 0.0;

        if (maxHeat >= threshold) {
            StringBuilder content = new StringBuilder();
            content.append(String.format(
                    "%s出现高热度舆情，最高热度值达 %.0f，超过预设阈值 %.0f。建议关注相关舆情走向。",
                    getUniversityLabel(rule), maxHeat, threshold
            ));

            List<Map<String, Object>> samples = opinionDataMapper.findHighHeatSamples(universityId);
            appendHeatSamples(content, samples);

            createWarning(rule, "热点异常增长", determineLevel(maxHeat, threshold), content.toString());
            log.info("规则[{}]触发 -> 最高热度 {}，阈值 {}", rule.getRuleName(), maxHeat, threshold);
            return true;
        }
        return false;
    }

    private void appendSamples(StringBuilder content, List<Map<String, Object>> samples) {
        if (samples == null || samples.isEmpty()) return;
        content.append("\n\n相关舆情数据：");
        int idx = 1;
        for (Map<String, Object> s : samples) {
            content.append("\n").append(idx++).append(". ");
            content.append(s.get("title"));
            if (s.get("platform") != null) {
                content.append("（").append(s.get("platform")).append("）");
            }
            if (s.get("publishTime") != null) {
                content.append(" - ").append(s.get("publishTime"));
            }
        }
    }

    private void appendHeatSamples(StringBuilder content, List<Map<String, Object>> samples) {
        if (samples == null || samples.isEmpty()) return;
        content.append("\n\n高热度舆情数据：");
        int idx = 1;
        for (Map<String, Object> s : samples) {
            content.append("\n").append(idx++).append(". ");
            content.append(s.get("title"));
            if (s.get("heat") != null) {
                content.append("（热度: ").append(s.get("heat")).append("）");
            }
            if (s.get("platform") != null) {
                content.append(" - ").append(s.get("platform"));
            }
            if (s.get("publishTime") != null) {
                content.append(" ").append(s.get("publishTime"));
            }
        }
    }

    private void createWarning(WarningRule rule, String warningType, String warningLevel, String content) {
        String title = String.format("【%s】%s - %s", warningLevel, getUniversityLabel(rule), warningType);

        OpinionWarning warning = new OpinionWarning();
        warning.setTitle(title);
        warning.setContent(content);
        warning.setWarningType(warningType);
        warning.setWarningLevel(warningLevel);
        warning.setUniversityId(rule.getUniversityId());
        warning.setStatus("未处理");
        warning.setCreateTime(new Date());
        warning.setUpdateTime(new Date());
        opinionWarningMapper.insert(warning);
    }

    /**
     * 根据实际值与阈值的比率确定预警级别
     */
    private String determineLevel(double actual, double threshold) {
        if (threshold <= 0) return "中";
        double ratio = actual / threshold;
        if (ratio >= 3) return "紧急";
        if (ratio >= 2) return "高";
        if (ratio >= 1.5) return "中";
        return "低";
    }
}
