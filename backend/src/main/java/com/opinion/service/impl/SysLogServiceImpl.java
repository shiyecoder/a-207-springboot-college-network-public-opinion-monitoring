package com.opinion.service.impl;

import com.opinion.common.PageResult;
import com.opinion.entity.SysLog;
import com.opinion.mapper.SysLogMapper;
import com.opinion.service.SysLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 系统日志服务实现类
 * 实现日志查询、新增、便捷记录等业务逻辑
 */
@Service
public class SysLogServiceImpl implements SysLogService {

    @Autowired
    private SysLogMapper sysLogMapper;

    /**
     * 条件分页查询日志列表
     */
    @Override
    public PageResult<SysLog> findList(String username, String operation, int pageNum, int pageSize) {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<SysLog> list = sysLogMapper.findList(username, operation, offset, pageSize);
        // 查询总记录数
        long total = sysLogMapper.count(username, operation);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    /**
     * 新增日志记录
     */
    @Override
    public int add(SysLog log) {
        log.setCreateTime(new Date());
        return sysLogMapper.insert(log);
    }

    /**
     * 便捷记录操作日志
     * 通过传入各参数快速构建日志对象并保存
     */
    @Override
    public void log(Long userId, String username, String operation, String method, String params, String ip) {
        SysLog sysLog = new SysLog();
        sysLog.setUserId(userId);
        sysLog.setUsername(username);
        sysLog.setOperation(operation);
        sysLog.setMethod(method);
        sysLog.setParams(params);
        sysLog.setIp(ip);
        sysLog.setCreateTime(new Date());
        sysLogMapper.insert(sysLog);
    }
}
