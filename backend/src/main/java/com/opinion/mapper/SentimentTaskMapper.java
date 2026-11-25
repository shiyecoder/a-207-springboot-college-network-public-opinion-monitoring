package com.opinion.mapper;

import com.opinion.entity.SentimentTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 情感分析任务Mapper接口
 * 提供情感分析任务相关的数据库操作方法
 */
@Mapper
public interface SentimentTaskMapper {

    /**
     * 根据ID查询任务
     * @param id 任务ID
     * @return 任务信息
     */
    SentimentTask findById(Long id);

    /**
     * 条件分页查询任务列表
     * @param taskName 任务名称（模糊查询）
     * @param status 任务状态
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 任务列表
     */
    List<SentimentTask> findList(@Param("taskName") String taskName,
                                 @Param("status") String status,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    /**
     * 条件查询任务总数
     * @param taskName 任务名称（模糊查询）
     * @param status 任务状态
     * @return 任务总数
     */
    long count(@Param("taskName") String taskName, @Param("status") String status);

    /**
     * 新增任务
     * @param task 任务信息
     * @return 影响行数
     */
    int insert(SentimentTask task);

    /**
     * 更新任务信息
     * @param task 任务信息
     * @return 影响行数
     */
    int update(SentimentTask task);

    /**
     * 根据ID删除任务
     * @param id 任务ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
