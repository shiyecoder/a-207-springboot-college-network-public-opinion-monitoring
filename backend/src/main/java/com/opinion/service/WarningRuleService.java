package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.WarningRule;

import java.util.List;

/**
 * 预警规则服务接口
 * 提供预警规则查询、增删改等业务操作
 */
public interface WarningRuleService {

    /**
     * 根据ID查询预警规则
     * @param id 规则ID
     * @return 预警规则信息
     */
    WarningRule findById(Long id);

    /**
     * 查询所有预警规则
     * @return 预警规则列表
     */
    List<WarningRule> findAll();

    /**
     * 条件分页查询预警规则列表
     * @param ruleName 规则名称（模糊查询）
     * @param ruleType 规则类型
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<WarningRule> findList(String ruleName, String ruleType, int pageNum, int pageSize);

    /**
     * 新增预警规则
     * @param rule 预警规则信息
     * @return 影响行数
     */
    int add(WarningRule rule);

    /**
     * 更新预警规则信息
     * @param rule 预警规则信息
     * @return 影响行数
     */
    int update(WarningRule rule);

    /**
     * 根据ID删除预警规则
     * @param id 规则ID
     * @return 影响行数
     */
    int delete(Long id);
}
