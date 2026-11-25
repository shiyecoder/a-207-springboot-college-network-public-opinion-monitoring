package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.SysConfig;
import com.opinion.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统配置管理控制器
 * 提供系统配置的增删改查等接口
 */
@RestController
@RequestMapping("/config")
public class SysConfigController {

    @Autowired
    private SysConfigService sysConfigService;

    /**
     * 分页查询配置列表
     * @param configKey 配置键（模糊查询，可选）
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页配置列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String configKey,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<SysConfig> pageResult = sysConfigService.findList(configKey, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有配置
     * @return 所有配置列表
     */
    @GetMapping("/all")
    public Result<?> findAll() {
        List<SysConfig> list = sysConfigService.findAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询配置详情
     * @param id 配置ID
     * @return 配置信息
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        SysConfig config = sysConfigService.findById(id);
        if (config == null) {
            return Result.error("配置不存在");
        }
        return Result.success(config);
    }

    /**
     * 根据配置键查询配置
     * @param key 配置键
     * @return 配置信息
     */
    @GetMapping("/key/{key}")
    public Result<?> findByKey(@PathVariable String key) {
        SysConfig config = sysConfigService.findByKey(key);
        if (config == null) {
            return Result.error("配置不存在");
        }
        return Result.success(config);
    }

    /**
     * 新增配置
     * @param config 配置信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody SysConfig config) {
        try {
            int rows = sysConfigService.add(config);
            return rows > 0 ? Result.success("新增配置成功") : Result.error("新增配置失败");
        } catch (Exception e) {
            return Result.error("新增配置失败：" + e.getMessage());
        }
    }

    /**
     * 更新配置信息
     * @param config 配置信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody SysConfig config) {
        try {
            int rows = sysConfigService.update(config);
            return rows > 0 ? Result.success("更新配置成功") : Result.error("更新配置失败");
        } catch (Exception e) {
            return Result.error("更新配置失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID删除配置
     * @param id 配置ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            int rows = sysConfigService.delete(id);
            return rows > 0 ? Result.success("删除配置成功") : Result.error("删除配置失败");
        } catch (Exception e) {
            return Result.error("删除配置失败：" + e.getMessage());
        }
    }
}
