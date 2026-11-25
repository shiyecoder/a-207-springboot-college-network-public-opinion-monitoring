package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.SentimentTask;

/**
 * 情感分析任务服务接口
 * 提供任务查询、增删改、执行等业务操作
 */
public interface SentimentTaskService {

    /**
     * 根据ID查询任务
     * @param id 任务ID
     * @return 任务信息
     */
    SentimentTask findById(Long id);

    /**
     * 条件分页查询任务列表
     * @param taskName 任务名称（模糊查询）
     * @param status 任务状态
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<SentimentTask> findList(String taskName, String status, int pageNum, int pageSize);

    /**
     * 新增任务
     * @param task 任务信息
     * @return 影响行数
     */
    int add(SentimentTask task);

    /**
     * 更新任务信息
     * @param task 任务信息
     * @return 影响行数
     */
    int update(SentimentTask task);

    /**
     * 根据ID删除任务
     * @param id 任务ID
     * @return 影响行数
     */
    int delete(Long id);

    /**
     * 执行情感分析任务（模拟分析过程，更新任务状态和统计数量）
     * @param taskId 任务ID
     */
    void executeTask(Long taskId);
}
