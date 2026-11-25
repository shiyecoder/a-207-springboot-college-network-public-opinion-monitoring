package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.University;

import java.util.List;

/**
 * 高校信息服务接口
 * 提供高校查询、增删改等业务操作
 */
public interface UniversityService {

    /**
     * 根据ID查询高校
     * @param id 高校ID
     * @return 高校信息
     */
    University findById(Long id);

    /**
     * 查询所有高校
     * @return 高校列表
     */
    List<University> findAll();

    /**
     * 条件分页查询高校列表
     * @param name 高校名称（模糊查询）
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<University> findList(String name, int pageNum, int pageSize);

    /**
     * 新增高校
     * @param university 高校信息
     * @return 影响行数
     */
    int add(University university);

    /**
     * 更新高校信息
     * @param university 高校信息
     * @return 影响行数
     */
    int update(University university);

    /**
     * 根据ID删除高校
     * @param id 高校ID
     * @return 影响行数
     */
    int delete(Long id);
}
