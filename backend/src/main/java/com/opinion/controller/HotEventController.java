package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.HotEvent;
import com.opinion.service.HotEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 热点事件管理控制器
 * 提供热点事件的增删改查等接口
 */
@RestController
@RequestMapping("/hot-event")
public class HotEventController {

    @Autowired
    private HotEventService hotEventService;

    /**
     * 分页查询热点事件列表
     * @param title 事件标题（模糊查询，可选）
     * @param universityId 所属高校ID（可选）
     * @param status 事件状态（可选）
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页热点事件列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String title,
                          @RequestParam(required = false) Long universityId,
                          @RequestParam(required = false) String status,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<HotEvent> pageResult = hotEventService.findList(title, universityId, status, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询热点事件详情
     * @param id 热点事件ID
     * @return 热点事件信息
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        HotEvent event = hotEventService.findById(id);
        if (event == null) {
            return Result.error("热点事件不存在");
        }
        return Result.success(event);
    }

    /**
     * 新增热点事件
     * @param event 热点事件信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody HotEvent event) {
        try {
            int rows = hotEventService.add(event);
            return rows > 0 ? Result.success("新增热点事件成功") : Result.error("新增热点事件失败");
        } catch (Exception e) {
            return Result.error("新增热点事件失败：" + e.getMessage());
        }
    }

    /**
     * 更新热点事件信息
     * @param event 热点事件信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody HotEvent event) {
        try {
            int rows = hotEventService.update(event);
            return rows > 0 ? Result.success("更新热点事件成功") : Result.error("更新热点事件失败");
        } catch (Exception e) {
            return Result.error("更新热点事件失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID删除热点事件
     * @param id 热点事件ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            int rows = hotEventService.delete(id);
            return rows > 0 ? Result.success("删除热点事件成功") : Result.error("删除热点事件失败");
        } catch (Exception e) {
            return Result.error("删除热点事件失败：" + e.getMessage());
        }
    }
}
