package com.opinion.service.impl;

import com.opinion.common.PageResult;
import com.opinion.entity.OpinionWarning;
import com.opinion.mapper.OpinionWarningMapper;
import com.opinion.service.OpinionWarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 舆情预警服务实现类
 * 实现预警查询、增删改、统计等业务逻辑
 */
@Service
public class OpinionWarningServiceImpl implements OpinionWarningService {

    @Autowired
    private OpinionWarningMapper opinionWarningMapper;

    /**
     * 根据ID查询预警信息
     */
    @Override
    public OpinionWarning findById(Long id) {
        return opinionWarningMapper.findById(id);
    }

    /**
     * 条件分页查询预警列表
     */
    @Override
    public PageResult<OpinionWarning> findList(String warningType, String warningLevel, String status, Long universityId, int pageNum, int pageSize) {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<OpinionWarning> list = opinionWarningMapper.findList(warningType, warningLevel, status, universityId, offset, pageSize);
        // 查询总记录数
        long total = opinionWarningMapper.count(warningType, warningLevel, status, universityId);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    /**
     * 新增预警信息
     */
    @Override
    public int add(OpinionWarning warning) {
        warning.setCreateTime(new Date());
        warning.setUpdateTime(new Date());
        return opinionWarningMapper.insert(warning);
    }

    /**
     * 更新预警信息
     */
    @Override
    public int update(OpinionWarning warning) {
        warning.setUpdateTime(new Date());
        return opinionWarningMapper.update(warning);
    }

    /**
     * 根据ID删除预警信息
     */
    @Override
    public int delete(Long id) {
        return opinionWarningMapper.deleteById(id);
    }

    /**
     * 统计待处理预警数量
     */
    @Override
    public long countPending() {
        return opinionWarningMapper.countByStatus("待处理");
    }

    /**
     * 统计预警总数
     */
    @Override
    public long countAll() {
        return opinionWarningMapper.countAll();
    }
}
