package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.OpinionWarning;
import com.opinion.service.OpinionWarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 舆情预警管理控制器
 * 提供预警信息的增删改查、待处理统计等接口
 */
@RestController
@RequestMapping("/warning")
public class OpinionWarningController {

    @Autowired
    private OpinionWarningService opinionWarningService;

    /**
     * 分页查询预警列表
     * @param warningType 预警类型（可选）
     * @param warningLevel 预警级别（可选）
     * @param status 处理状态（可选）
     * @param universityId 所属高校ID（可选）
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页预警列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String warningType,
                          @RequestParam(required = false) String warningLevel,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false) Long universityId,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<OpinionWarning> pageResult = opinionWarningService.findList(warningType, warningLevel, status, universityId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询预警详情
     * @param id 预警ID
     * @return 预警信息
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        OpinionWarning warning = opinionWarningService.findById(id);
        if (warning == null) {
            return Result.error("预警信息不存在");
        }
        return Result.success(warning);
    }

    /**
     * 新增预警信息
     * @param warning 预警信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody OpinionWarning warning) {
        try {
            int rows = opinionWarningService.add(warning);
            return rows > 0 ? Result.success("新增预警成功") : Result.error("新增预警失败");
        } catch (Exception e) {
            return Result.error("新增预警失败：" + e.getMessage());
        }
    }

    /**
     * 更新预警信息（包括状态更新和处理）
     * @param warning 预警信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody OpinionWarning warning) {
        try {
            int rows = opinionWarningService.update(warning);
            return rows > 0 ? Result.success("更新预警成功") : Result.error("更新预警失败");
        } catch (Exception e) {
            return Result.error("更新预警失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID删除预警信息
     * @param id 预警ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            int rows = opinionWarningService.delete(id);
            return rows > 0 ? Result.success("删除预警成功") : Result.error("删除预警失败");
        } catch (Exception e) {
            return Result.error("删除预警失败：" + e.getMessage());
        }
    }

    /**
     * 统计待处理预警数量
     * @return 待处理预警数量
     */
    @GetMapping("/pending-count")
    public Result<?> countPending() {
        long count = opinionWarningService.countPending();
        return Result.success(count);
    }
}
