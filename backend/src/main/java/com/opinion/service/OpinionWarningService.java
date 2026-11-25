package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.OpinionWarning;

/**
 * 舆情预警服务接口
 * 提供预警查询、增删改、统计等业务操作
 */
public interface OpinionWarningService {

    /**
     * 根据ID查询预警信息
     * @param id 预警ID
     * @return 预警信息
     */
    OpinionWarning findById(Long id);

    /**
     * 条件分页查询预警列表
     * @param warningType 预警类型
     * @param warningLevel 预警级别
     * @param status 处理状态
     * @param universityId 所属高校ID
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<OpinionWarning> findList(String warningType, String warningLevel, String status, Long universityId, int pageNum, int pageSize);

    /**
     * 新增预警信息
     * @param warning 预警信息
     * @return 影响行数
     */
    int add(OpinionWarning warning);

    /**
     * 更新预警信息
     * @param warning 预警信息
     * @return 影响行数
     */
    int update(OpinionWarning warning);

    /**
     * 根据ID删除预警信息
     * @param id 预警ID
     * @return 影响行数
     */
    int delete(Long id);

    /**
     * 统计待处理预警数量
     * @return 待处理预警数量
     */
    long countPending();

    /**
     * 统计预警总数
     * @return 预警总数
     */
    long countAll();
}
