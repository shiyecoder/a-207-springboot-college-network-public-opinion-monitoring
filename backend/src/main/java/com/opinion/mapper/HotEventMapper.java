package com.opinion.mapper;

import com.opinion.entity.HotEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 热点事件Mapper接口
 * 提供热点事件相关的数据库操作方法
 */
@Mapper
public interface HotEventMapper {

    /**
     * 根据ID查询热点事件
     * @param id 热点事件ID
     * @return 热点事件信息
     */
    HotEvent findById(Long id);

    /**
     * 条件分页查询热点事件列表
     * @param title 事件标题（模糊查询）
     * @param universityId 所属高校ID
     * @param status 事件状态
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 热点事件列表
     */
    List<HotEvent> findList(@Param("title") String title,
                            @Param("universityId") Long universityId,
                            @Param("status") String status,
                            @Param("offset") int offset,
                            @Param("limit") int limit);

    /**
     * 条件查询热点事件总数
     * @param title 事件标题（模糊查询）
     * @param universityId 所属高校ID
     * @param status 事件状态
     * @return 热点事件总数
     */
    long count(@Param("title") String title,
               @Param("universityId") Long universityId,
               @Param("status") String status);

    /**
     * 新增热点事件
     * @param event 热点事件信息
     * @return 影响行数
     */
    int insert(HotEvent event);

    /**
     * 更新热点事件信息
     * @param event 热点事件信息
     * @return 影响行数
     */
    int update(HotEvent event);

    /**
     * 根据ID删除热点事件
     * @param id 热点事件ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
