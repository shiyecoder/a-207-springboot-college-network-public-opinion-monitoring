package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.WarningRule;
import com.opinion.job.WarningTriggerJob;
import com.opinion.service.WarningRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预警规则管理控制器
 * 提供预警规则的增删改查等接口
 */
@RestController
@RequestMapping("/warning-rule")
public class WarningRuleController {

    @Autowired
    private WarningRuleService warningRuleService;

    @Autowired
    private WarningTriggerJob warningTriggerJob;

    /**
     * 分页查询预警规则列表
     * @param ruleName 规则名称（模糊查询，可选）
     * @param ruleType 规则类型（可选）
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页预警规则列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String ruleName,
                          @RequestParam(required = false) String ruleType,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<WarningRule> pageResult = warningRuleService.findList(ruleName, ruleType, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有预警规则
     * @return 所有预警规则列表
     */
    @GetMapping("/all")
    public Result<?> findAll() {
        List<WarningRule> list = warningRuleService.findAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询预警规则详情
     * @param id 规则ID
     * @return 预警规则信息
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        WarningRule rule = warningRuleService.findById(id);
        if (rule == null) {
            return Result.error("预警规则不存在");
        }
        return Result.success(rule);
    }

    /**
     * 新增预警规则
     * @param rule 预警规则信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody WarningRule rule) {
        try {
            int rows = warningRuleService.add(rule);
            return rows > 0 ? Result.success("新增预警规则成功") : Result.error("新增预警规则失败");
        } catch (Exception e) {
            return Result.error("新增预警规则失败：" + e.getMessage());
        }
    }

    /**
     * 更新预警规则信息
     * @param rule 预警规则信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody WarningRule rule) {
        try {
            int rows = warningRuleService.update(rule);
            return rows > 0 ? Result.success("更新预警规则成功") : Result.error("更新预警规则失败");
        } catch (Exception e) {
            return Result.error("更新预警规则失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID删除预警规则
     * @param id 规则ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            int rows = warningRuleService.delete(id);
            return rows > 0 ? Result.success("删除预警规则成功") : Result.error("删除预警规则失败");
        } catch (Exception e) {
            return Result.error("删除预警规则失败：" + e.getMessage());
        }
    }

    /**
     * 手动触发预警规则扫描
     */
    @PostMapping("/trigger")
    public Result<?> trigger() {
        try {
            warningTriggerJob.execute();
            return Result.success("预警规则扫描完成");
        } catch (Exception e) {
            return Result.error("预警规则扫描失败：" + e.getMessage());
        }
    }
}
