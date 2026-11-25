package com.opinion.mapper;

import com.opinion.entity.University;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 高校信息Mapper接口
 * 提供高校相关的数据库操作方法
 */
@Mapper
public interface UniversityMapper {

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
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 高校列表
     */
    List<University> findList(@Param("name") String name,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    /**
     * 条件查询高校总数
     * @param name 高校名称（模糊查询）
     * @return 高校总数
     */
    long count(@Param("name") String name);

    /**
     * 新增高校
     * @param university 高校信息
     * @return 影响行数
     */
    int insert(University university);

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
    int deleteById(Long id);
}
