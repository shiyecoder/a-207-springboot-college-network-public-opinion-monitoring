package com.opinion.mapper;

import com.opinion.entity.WarningRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 预警规则Mapper接口
 * 提供预警规则相关的数据库操作方法
 */
@Mapper
public interface WarningRuleMapper {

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
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 预警规则列表
     */
    List<WarningRule> findList(@Param("ruleName") String ruleName,
                               @Param("ruleType") String ruleType,
                               @Param("offset") int offset,
                               @Param("limit") int limit);

    /**
     * 条件查询预警规则总数
     * @param ruleName 规则名称（模糊查询）
     * @param ruleType 规则类型
     * @return 预警规则总数
     */
    long count(@Param("ruleName") String ruleName, @Param("ruleType") String ruleType);

    /**
     * 新增预警规则
     * @param rule 预警规则信息
     * @return 影响行数
     */
    int insert(WarningRule rule);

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
    int deleteById(Long id);

    /**
     * 查询所有启用状态的预警规则
     */
    List<WarningRule> findAllEnabled();
}
