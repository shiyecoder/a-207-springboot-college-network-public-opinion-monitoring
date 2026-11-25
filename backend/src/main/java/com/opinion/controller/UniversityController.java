package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.University;
import com.opinion.service.UniversityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 高校信息管理控制器
 * 提供高校的增删改查等接口
 */
@RestController
@RequestMapping("/university")
public class UniversityController {

    @Autowired
    private UniversityService universityService;

    /**
     * 分页查询高校列表
     * @param name 高校名称（模糊查询，可选）
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页高校列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String name,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<University> pageResult = universityService.findList(name, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有高校（用于下拉选择）
     * @return 所有高校列表
     */
    @GetMapping("/all")
    public Result<?> findAll() {
        List<University> list = universityService.findAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询高校详情
     * @param id 高校ID
     * @return 高校信息
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        University university = universityService.findById(id);
        if (university == null) {
            return Result.error("高校不存在");
        }
        return Result.success(university);
    }

    /**
     * 新增高校
     * @param university 高校信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody University university) {
        try {
            int rows = universityService.add(university);
            return rows > 0 ? Result.success("新增高校成功") : Result.error("新增高校失败");
        } catch (Exception e) {
            return Result.error("新增高校失败：" + e.getMessage());
        }
    }

    /**
     * 更新高校信息
     * @param university 高校信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody University university) {
        try {
            int rows = universityService.update(university);
            return rows > 0 ? Result.success("更新高校成功") : Result.error("更新高校失败");
        } catch (Exception e) {
            return Result.error("更新高校失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID删除高校
     * @param id 高校ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            int rows = universityService.delete(id);
            return rows > 0 ? Result.success("删除高校成功") : Result.error("删除高校失败");
        } catch (Exception e) {
            return Result.error("删除高校失败：" + e.getMessage());
        }
    }
}
