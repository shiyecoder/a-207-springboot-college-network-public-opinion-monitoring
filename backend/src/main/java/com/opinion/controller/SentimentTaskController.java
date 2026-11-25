package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.SentimentTask;
import com.opinion.service.SentimentTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 情感分析任务管理控制器
 * 提供任务的增删改查、执行等接口
 */
@RestController
@RequestMapping("/sentiment/task")
public class SentimentTaskController {

    @Autowired
    private SentimentTaskService sentimentTaskService;

    /**
     * 分页查询任务列表
     * @param taskName 任务名称（模糊查询，可选）
     * @param status 任务状态（可选）
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页任务列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String taskName,
                          @RequestParam(required = false) String status,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<SentimentTask> pageResult = sentimentTaskService.findList(taskName, status, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询任务详情
     * @param id 任务ID
     * @return 任务信息
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        SentimentTask task = sentimentTaskService.findById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        return Result.success(task);
    }

    /**
     * 新增任务
     * @param task 任务信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody SentimentTask task, HttpServletRequest request) {
        try {
            Object userIdObj = request.getAttribute("userId");
            if (userIdObj != null) {
                task.setCreatorId(Long.valueOf(userIdObj.toString()));
            }
            int rows = sentimentTaskService.add(task);
            return rows > 0 ? Result.success("新增任务成功") : Result.error("新增任务失败");
        } catch (Exception e) {
            return Result.error("新增任务失败：" + e.getMessage());
        }
    }

    /**
     * 更新任务信息
     * @param task 任务信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody SentimentTask task) {
        try {
            int rows = sentimentTaskService.update(task);
            return rows > 0 ? Result.success("更新任务成功") : Result.error("更新任务失败");
        } catch (Exception e) {
            return Result.error("更新任务失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID删除任务
     * @param id 任务ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            int rows = sentimentTaskService.delete(id);
            return rows > 0 ? Result.success("删除任务成功") : Result.error("删除任务失败");
        } catch (Exception e) {
            return Result.error("删除任务失败：" + e.getMessage());
        }
    }

    /**
     * 执行情感分析任务
     * @param id 任务ID
     * @return 操作结果
     */
    @PostMapping("/execute/{id}")
    public Result<?> executeTask(@PathVariable Long id) {
        try {
            SentimentTask task = sentimentTaskService.findById(id);
            if (task == null) {
                return Result.error("任务不存在");
            }
            sentimentTaskService.executeTask(id);
            return Result.success("任务已开始执行");
        } catch (Exception e) {
            return Result.error("任务执行失败：" + e.getMessage());
        }
    }
}
