package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.SysLog;

/**
 * 系统日志服务接口
 * 提供日志查询、新增、便捷记录等业务操作
 */
public interface SysLogService {

    /**
     * 条件分页查询日志列表
     * @param username 操作用户名（模糊查询）
     * @param operation 操作类型（模糊查询）
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<SysLog> findList(String username, String operation, int pageNum, int pageSize);

    /**
     * 新增日志记录
     * @param log 日志信息
     * @return 影响行数
     */
    int add(SysLog log);

    /**
     * 便捷记录操作日志
     * @param userId 操作用户ID
     * @param username 操作用户名
     * @param operation 操作内容
     * @param method 请求方法
     * @param params 请求参数
     * @param ip 操作IP地址
     */
    void log(Long userId, String username, String operation, String method, String params, String ip);
}
