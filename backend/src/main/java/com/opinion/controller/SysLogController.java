package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.SysLog;
import com.opinion.service.SysLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统日志管理控制器
 * 提供操作日志的分页查询接口
 */
@RestController
@RequestMapping("/log")
public class SysLogController {

    @Autowired
    private SysLogService sysLogService;

    /**
     * 分页查询日志列表
     * @param username 操作用户名（模糊查询，可选）
     * @param operation 操作类型（模糊查询，可选）
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页日志列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String username,
                          @RequestParam(required = false) String operation,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<SysLog> pageResult = sysLogService.findList(username, operation, pageNum, pageSize);
        return Result.success(pageResult);
    }
}
