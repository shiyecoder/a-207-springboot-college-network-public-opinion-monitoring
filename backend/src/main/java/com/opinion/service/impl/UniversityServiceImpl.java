package com.opinion.service.impl;

import com.opinion.common.PageResult;
import com.opinion.entity.University;
import com.opinion.mapper.UniversityMapper;
import com.opinion.service.UniversityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 高校信息服务实现类
 * 实现高校查询、增删改等业务逻辑
 */
@Service
public class UniversityServiceImpl implements UniversityService {

    @Autowired
    private UniversityMapper universityMapper;

    /**
     * 根据ID查询高校
     */
    @Override
    public University findById(Long id) {
        return universityMapper.findById(id);
    }

    /**
     * 查询所有高校
     */
    @Override
    public List<University> findAll() {
        return universityMapper.findAll();
    }

    /**
     * 条件分页查询高校列表
     */
    @Override
    public PageResult<University> findList(String name, int pageNum, int pageSize) {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<University> list = universityMapper.findList(name, offset, pageSize);
        // 查询总记录数
        long total = universityMapper.count(name);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    /**
     * 新增高校
     */
    @Override
    public int add(University university) {
        university.setCreateTime(new Date());
        university.setUpdateTime(new Date());
        return universityMapper.insert(university);
    }

    /**
     * 更新高校信息
     */
    @Override
    public int update(University university) {
        university.setUpdateTime(new Date());
        return universityMapper.update(university);
    }

    /**
     * 根据ID删除高校
     */
    @Override
    public int delete(Long id) {
        return universityMapper.deleteById(id);
    }
}
