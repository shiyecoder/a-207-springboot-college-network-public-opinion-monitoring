package com.opinion.service.impl;

import com.opinion.common.PageResult;
import com.opinion.entity.SysConfig;
import com.opinion.mapper.SysConfigMapper;
import com.opinion.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 系统配置服务实现类
 * 实现系统配置查询、增删改等业务逻辑
 */
@Service
public class SysConfigServiceImpl implements SysConfigService {

    @Autowired
    private SysConfigMapper sysConfigMapper;

    /**
     * 根据ID查询配置
     */
    @Override
    public SysConfig findById(Long id) {
        return sysConfigMapper.findById(id);
    }

    /**
     * 根据配置键查询配置
     */
    @Override
    public SysConfig findByKey(String key) {
        return sysConfigMapper.findByKey(key);
    }

    /**
     * 查询所有配置
     */
    @Override
    public List<SysConfig> findAll() {
        return sysConfigMapper.findAll();
    }

    /**
     * 条件分页查询配置列表
     */
    @Override
    public PageResult<SysConfig> findList(String configKey, int pageNum, int pageSize) {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<SysConfig> list = sysConfigMapper.findList(configKey, offset, pageSize);
        // 查询总记录数
        long total = sysConfigMapper.count(configKey);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    /**
     * 新增配置
     */
    @Override
    public int add(SysConfig config) {
        config.setCreateTime(new Date());
        config.setUpdateTime(new Date());
        return sysConfigMapper.insert(config);
    }

    /**
     * 更新配置信息
     */
    @Override
    public int update(SysConfig config) {
        config.setUpdateTime(new Date());
        return sysConfigMapper.update(config);
    }

    /**
     * 根据ID删除配置
     */
    @Override
    public int delete(Long id) {
        return sysConfigMapper.deleteById(id);
    }
}
