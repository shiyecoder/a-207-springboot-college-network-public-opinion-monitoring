package com.opinion.mapper;

import com.opinion.entity.SysLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统日志Mapper接口
 * 提供系统操作日志相关的数据库操作方法
 */
@Mapper
public interface SysLogMapper {

    /**
     * 条件分页查询日志列表
     * @param username 操作用户名（模糊查询）
     * @param operation 操作类型（模糊查询）
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 日志列表
     */
    List<SysLog> findList(@Param("username") String username,
                          @Param("operation") String operation,
                          @Param("offset") int offset,
                          @Param("limit") int limit);

    /**
     * 条件查询日志总数
     * @param username 操作用户名（模糊查询）
     * @param operation 操作类型（模糊查询）
     * @return 日志总数
     */
    long count(@Param("username") String username, @Param("operation") String operation);

    /**
     * 新增日志记录
     * @param log 日志信息
     * @return 影响行数
     */
    int insert(SysLog log);
}
