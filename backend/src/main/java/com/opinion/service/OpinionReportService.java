package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.OpinionReport;

/**
 * 舆情报告服务接口
 * 提供报告查询、增删改等业务操作
 */
public interface OpinionReportService {

    /**
     * 根据ID查询报告
     * @param id 报告ID
     * @return 报告信息
     */
    OpinionReport findById(Long id);

    /**
     * 条件分页查询报告列表
     * @param reportType 报告类型
     * @param universityId 所属高校ID
     * @param status 报告状态
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<OpinionReport> findList(String reportType, Long universityId, String status, boolean excludeDraft, int pageNum, int pageSize);

    /**
     * 新增报告
     * @param report 报告信息
     * @return 影响行数
     */
    int add(OpinionReport report);

    /**
     * 更新报告信息
     * @param report 报告信息
     * @return 影响行数
     */
    int update(OpinionReport report);

    /**
     * 根据ID删除报告
     * @param id 报告ID
     * @return 影响行数
     */
    int delete(Long id);

    /**
     * 发布报告（草稿 → 已发布）
     * @param id 报告ID
     * @return 影响行数
     */
    int publish(Long id);

    /**
     * 推送报告（已发布 → 已推送）
     * @param id 报告ID
     * @return 影响行数
     */
    int push(Long id);

    /**
     * 根据高校和报告类型自动生成舆情报告
     * @param universityId 高校ID
     * @param reportType 报告类型（日报/周报/月报）
     * @return 生成的报告对象
     */
    OpinionReport generateReport(Long universityId, String reportType, Long creatorId);
}
