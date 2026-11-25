package com.opinion.service.impl;

import com.opinion.algorithm.SentimentAnalyzer;
import com.opinion.algorithm.SentimentResult;
import com.opinion.common.PageResult;
import com.opinion.entity.OpinionData;
import com.opinion.entity.SentimentTask;
import com.opinion.mapper.OpinionDataMapper;
import com.opinion.mapper.SentimentTaskMapper;
import com.opinion.service.SentimentTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class SentimentTaskServiceImpl implements SentimentTaskService {

    private static final Logger log = LoggerFactory.getLogger(SentimentTaskServiceImpl.class);

    /** 每处理多少条更新一次进度 */
    private static final int PROGRESS_BATCH = 50;

    @Autowired
    private SentimentTaskMapper sentimentTaskMapper;

    @Autowired
    private OpinionDataMapper opinionDataMapper;

    @Autowired
    private SentimentAnalyzer sentimentAnalyzer;

    @Override
    public SentimentTask findById(Long id) {
        return sentimentTaskMapper.findById(id);
    }

    @Override
    public PageResult<SentimentTask> findList(String taskName, String status, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<SentimentTask> list = sentimentTaskMapper.findList(taskName, status, offset, pageSize);
        long total = sentimentTaskMapper.count(taskName, status);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    @Override
    public int add(SentimentTask task) {
        task.setCreateTime(new Date());
        if (task.getStatus() == null) {
            task.setStatus("待执行");
        }
        if (task.getPlatformType() != null && task.getPlatformType().trim().isEmpty()) {
            task.setPlatformType(null);
        }
        if (task.getTotalCount() == null || task.getTotalCount() <= 0) {
            Long uniId = task.getUniversityId();
            String platformType = task.getPlatformType();
            task.setTotalCount((int) countTotal(uniId, platformType));
        }
        if (task.getProcessedCount() == null) task.setProcessedCount(0);
        if (task.getPositiveCount() == null) task.setPositiveCount(0);
        if (task.getNeutralCount() == null) task.setNeutralCount(0);
        if (task.getNegativeCount() == null) task.setNegativeCount(0);
        return sentimentTaskMapper.insert(task);
    }

    @Override
    public int update(SentimentTask task) {
        return sentimentTaskMapper.update(task);
    }

    @Override
    public int delete(Long id) {
        return sentimentTaskMapper.deleteById(id);
    }

    /**
     * 执行情感分析任务（异步执行）
     * 基于情感词典算法对 opinion_data 文本进行真实情感分析，
     * 逐条分析并更新 sentiment 和 emotion_word 字段，实时上报进度
     */
    @Async
    @Override
    public void executeTask(Long taskId) {
        SentimentTask task = sentimentTaskMapper.findById(taskId);
        if (task == null) return;

        try {
            Long uniId = task.getUniversityId();
            String platformType = task.getPlatformType();

            List<OpinionData> dataList = opinionDataMapper.findListForAnalysis(uniId, platformType);
            int totalCount = dataList.size();

            log.info("情感分析任务[{}]开始，共{}条数据", task.getTaskName(), totalCount);

            task.setStatus("执行中");
            task.setStartTime(new Date());
            task.setTotalCount(totalCount);
            task.setProcessedCount(0);
            task.setPositiveCount(0);
            task.setNeutralCount(0);
            task.setNegativeCount(0);
            sentimentTaskMapper.update(task);

            int positiveCount = 0;
            int neutralCount = 0;
            int negativeCount = 0;

            for (int i = 0; i < dataList.size(); i++) {
                OpinionData data = dataList.get(i);

                try {
                    String text = buildAnalysisText(data);
                    SentimentResult result = sentimentAnalyzer.analyze(text);

                    opinionDataMapper.updateSentiment(data.getId(), result.getSentiment(), result.getEmotionWordStr());

                    switch (result.getSentiment()) {
                        case "正面": positiveCount++; break;
                        case "负面": negativeCount++; break;
                        default: neutralCount++; break;
                    }
                } catch (Exception e) {
                    log.warn("分析第{}条数据(id={})时出错，跳过: {}", i + 1, data.getId(), e.getMessage());
                    neutralCount++;
                }

                if ((i + 1) % PROGRESS_BATCH == 0 || i == dataList.size() - 1) {
                    task.setProcessedCount(i + 1);
                    task.setPositiveCount(positiveCount);
                    task.setNeutralCount(neutralCount);
                    task.setNegativeCount(negativeCount);
                    sentimentTaskMapper.update(task);
                }
            }

            task.setProcessedCount(totalCount);
            task.setPositiveCount(positiveCount);
            task.setNeutralCount(neutralCount);
            task.setNegativeCount(negativeCount);
            task.setStatus("已完成");
            task.setEndTime(new Date());
            sentimentTaskMapper.update(task);

            log.info("情感分析任务[{}]完成：正面{}，中性{}，负面{}",
                    task.getTaskName(), positiveCount, neutralCount, negativeCount);

        } catch (Exception e) {
            log.error("情感分析任务执行失败", e);
            task.setStatus("失败");
            task.setEndTime(new Date());
            sentimentTaskMapper.update(task);
        }
    }

    private String buildAnalysisText(OpinionData data) {
        StringBuilder sb = new StringBuilder();
        if (data.getTitle() != null) {
            sb.append(data.getTitle());
        }
        if (data.getSummary() != null) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(data.getSummary());
        }
        return sb.toString();
    }

    private long countTotal(Long universityId, String platformType) {
        if (universityId != null && platformType != null && !platformType.trim().isEmpty()) {
            return opinionDataMapper.countByUniversityAndPlatform(universityId, platformType);
        }
        if (universityId != null) {
            return opinionDataMapper.countByUniversityId(universityId);
        }
        if (platformType != null && !platformType.trim().isEmpty()) {
            return opinionDataMapper.countByPlatformType(platformType);
        }
        return opinionDataMapper.countAll();
    }
}
