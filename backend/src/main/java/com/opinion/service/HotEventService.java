package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.HotEvent;

/**
 * 热点事件服务接口
 * 提供热点事件查询、增删改等业务操作
 */
public interface HotEventService {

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
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<HotEvent> findList(String title, Long universityId, String status, int pageNum, int pageSize);

    /**
     * 新增热点事件
     * @param event 热点事件信息
     * @return 影响行数
     */
    int add(HotEvent event);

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
    int delete(Long id);
}
