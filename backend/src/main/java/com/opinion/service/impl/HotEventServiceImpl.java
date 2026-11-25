package com.opinion.service.impl;

import com.opinion.common.PageResult;
import com.opinion.entity.HotEvent;
import com.opinion.mapper.HotEventMapper;
import com.opinion.service.HotEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 热点事件服务实现类
 * 实现热点事件查询、增删改等业务逻辑
 */
@Service
public class HotEventServiceImpl implements HotEventService {

    @Autowired
    private HotEventMapper hotEventMapper;

    /**
     * 根据ID查询热点事件
     */
    @Override
    public HotEvent findById(Long id) {
        return hotEventMapper.findById(id);
    }

    /**
     * 条件分页查询热点事件列表
     */
    @Override
    public PageResult<HotEvent> findList(String title, Long universityId, String status, int pageNum, int pageSize) {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<HotEvent> list = hotEventMapper.findList(title, universityId, status, offset, pageSize);
        // 查询总记录数
        long total = hotEventMapper.count(title, universityId, status);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    /**
     * 新增热点事件
     */
    @Override
    public int add(HotEvent event) {
        event.setCreateTime(new Date());
        event.setUpdateTime(new Date());
        return hotEventMapper.insert(event);
    }

    /**
     * 更新热点事件信息
     */
    @Override
    public int update(HotEvent event) {
        event.setUpdateTime(new Date());
        return hotEventMapper.update(event);
    }

    /**
     * 根据ID删除热点事件
     */
    @Override
    public int delete(Long id) {
        return hotEventMapper.deleteById(id);
    }
}
