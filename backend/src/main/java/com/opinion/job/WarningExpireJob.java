package com.opinion.job;

import com.opinion.entity.OpinionWarning;
import com.opinion.entity.SysConfig;
import com.opinion.mapper.OpinionWarningMapper;
import com.opinion.mapper.SysConfigMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 预警超时处理定时任务
 * 定期检查"未处理"的预警，如果超过管理员配置的超时时间仍未被校内主管人员处理，
 * 则将原预警标记为"已过期"，并自动生成一条新的预警（重新发送）。
 */
@Component
public class WarningExpireJob {

    private static final Logger log = LoggerFactory.getLogger(WarningExpireJob.class);
    private static final int DEFAULT_TIMEOUT_HOURS = 24;

    @Autowired
    private OpinionWarningMapper opinionWarningMapper;

    @Autowired
    private SysConfigMapper sysConfigMapper;

    @Scheduled(fixedRate = 10 * 60 * 1000, initialDelay = 2 * 60 * 1000)
    public void execute() {
        int timeoutHours = getTimeoutHours();
        log.info("========== 预警超时检查开始（超时阈值: {}小时）==========", timeoutHours);

        List<OpinionWarning> expiredList = opinionWarningMapper.findExpiredUnhandled(timeoutHours);
        if (expiredList == null || expiredList.isEmpty()) {
            log.info("当前无超时未处理的预警，跳过");
            return;
        }

        log.info("发现 {} 条超时未处理的预警，开始处理", expiredList.size());

        List<Long> expiredIds = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (OpinionWarning old : expiredList) {
            expiredIds.add(old.getId());

            OpinionWarning resend = new OpinionWarning();
            resend.setTitle("【重发】" + old.getTitle());

            String resendContent = String.format(
                    "此预警为系统自动重发。原预警（创建于 %s）超过 %d 小时未处理，已标记为已过期。\n" +
                    "————————————————\n%s",
                    sdf.format(old.getCreateTime()), timeoutHours,
                    old.getContent() != null ? old.getContent() : ""
            );
            resend.setContent(resendContent);
            resend.setWarningType(old.getWarningType());
            resend.setWarningLevel(old.getWarningLevel());
            resend.setUniversityId(old.getUniversityId());
            resend.setStatus("未处理");
            resend.setCreateTime(new Date());
            resend.setUpdateTime(new Date());

            opinionWarningMapper.insert(resend);
            log.info("已重发预警: {} -> 新ID: {}", old.getTitle(), resend.getId());
        }

        opinionWarningMapper.batchUpdateStatus(expiredIds, "已过期");
        log.info("已将 {} 条预警标记为已过期", expiredIds.size());
        log.info("========== 预警超时检查结束 ==========");
    }

    private int getTimeoutHours() {
        try {
            SysConfig config = sysConfigMapper.findByKey("warning_timeout_hours");
            if (config != null && config.getConfigValue() != null) {
                return Integer.parseInt(config.getConfigValue().trim());
            }
        } catch (Exception e) {
            log.warn("读取预警超时配置失败，使用默认值 {}小时: {}", DEFAULT_TIMEOUT_HOURS, e.getMessage());
        }
        return DEFAULT_TIMEOUT_HOURS;
    }
}
