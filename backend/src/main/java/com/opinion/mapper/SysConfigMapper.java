package com.opinion.mapper;

import com.opinion.entity.SysConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统配置Mapper接口
 * 提供系统配置相关的数据库操作方法
 */
@Mapper
public interface SysConfigMapper {

    /**
     * 根据ID查询配置
     * @param id 配置ID
     * @return 配置信息
     */
    SysConfig findById(Long id);

    /**
     * 根据配置键查询配置
     * @param configKey 配置键
     * @return 配置信息
     */
    SysConfig findByKey(String configKey);

    /**
     * 查询所有配置
     * @return 配置列表
     */
    List<SysConfig> findAll();

    /**
     * 条件分页查询配置列表
     * @param configKey 配置键（模糊查询）
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 配置列表
     */
    List<SysConfig> findList(@Param("configKey") String configKey,
                             @Param("offset") int offset,
                             @Param("limit") int limit);

    /**
     * 条件查询配置总数
     * @param configKey 配置键（模糊查询）
     * @return 配置总数
     */
    long count(@Param("configKey") String configKey);

    /**
     * 新增配置
     * @param config 配置信息
     * @return 影响行数
     */
    int insert(SysConfig config);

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
    int deleteById(Long id);
}
