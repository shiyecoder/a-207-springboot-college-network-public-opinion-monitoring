package com.opinion.service.impl;

import com.opinion.common.PageResult;
import com.opinion.entity.WarningRule;
import com.opinion.mapper.WarningRuleMapper;
import com.opinion.service.WarningRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 预警规则服务实现类
 * 实现预警规则查询、增删改等业务逻辑
 */
@Service
public class WarningRuleServiceImpl implements WarningRuleService {

    @Autowired
    private WarningRuleMapper warningRuleMapper;

    /**
     * 根据ID查询预警规则
     */
    @Override
    public WarningRule findById(Long id) {
        return warningRuleMapper.findById(id);
    }

    /**
     * 查询所有预警规则
     */
    @Override
    public List<WarningRule> findAll() {
        return warningRuleMapper.findAll();
    }

    /**
     * 条件分页查询预警规则列表
     */
    @Override
    public PageResult<WarningRule> findList(String ruleName, String ruleType, int pageNum, int pageSize) {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<WarningRule> list = warningRuleMapper.findList(ruleName, ruleType, offset, pageSize);
        // 查询总记录数
        long total = warningRuleMapper.count(ruleName, ruleType);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    /**
     * 新增预警规则
     */
    @Override
    public int add(WarningRule rule) {
        rule.setCreateTime(new Date());
        rule.setUpdateTime(new Date());
        return warningRuleMapper.insert(rule);
    }

    /**
     * 更新预警规则信息
     */
    @Override
    public int update(WarningRule rule) {
        rule.setUpdateTime(new Date());
        return warningRuleMapper.update(rule);
    }

    /**
     * 根据ID删除预警规则
     */
    @Override
    public int delete(Long id) {
        return warningRuleMapper.deleteById(id);
    }
}
