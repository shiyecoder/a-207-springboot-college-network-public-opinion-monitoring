package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.SysConfig;

import java.util.List;

/**
 * 系统配置服务接口
 * 提供系统配置查询、增删改等业务操作
 */
public interface SysConfigService {

    /**
     * 根据ID查询配置
     * @param id 配置ID
     * @return 配置信息
     */
    SysConfig findById(Long id);

    /**
     * 根据配置键查询配置
     * @param key 配置键
     * @return 配置信息
     */
    SysConfig findByKey(String key);

    /**
     * 查询所有配置
     * @return 配置列表
     */
    List<SysConfig> findAll();

    /**
     * 条件分页查询配置列表
     * @param configKey 配置键（模糊查询）
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<SysConfig> findList(String configKey, int pageNum, int pageSize);

    /**
     * 新增配置
     * @param config 配置信息
     * @return 影响行数
     */
    int add(SysConfig config);

    /**
     * 更新配置信息
     * @param config 配置信息
     * @return 影响行数
     */
    int update(SysConfig config);

    /**
     * 根据ID删除配置
     * @param id 配置ID
     * @return 影响行数
     */
    int delete(Long id);
}
