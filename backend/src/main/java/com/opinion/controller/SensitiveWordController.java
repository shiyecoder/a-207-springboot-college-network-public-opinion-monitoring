package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.SensitiveWord;
import com.opinion.service.SensitiveWordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 敏感词管理控制器
 * 提供敏感词的增删改查、批量导入等接口
 */
@RestController
@RequestMapping("/sensitive")
public class SensitiveWordController {

    @Autowired
    private SensitiveWordService sensitiveWordService;

    /**
     * 分页查询敏感词列表
     * @param word 敏感词（模糊查询，可选）
     * @param category 分类（可选）
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页敏感词列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String word,
                          @RequestParam(required = false) String category,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<SensitiveWord> pageResult = sensitiveWordService.findList(word, category, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有敏感词
     * @return 所有敏感词列表
     */
    @GetMapping("/all")
    public Result<?> findAll() {
        List<SensitiveWord> list = sensitiveWordService.findAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询敏感词详情
     * @param id 敏感词ID
     * @return 敏感词信息
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        SensitiveWord word = sensitiveWordService.findById(id);
        if (word == null) {
            return Result.error("敏感词不存在");
        }
        return Result.success(word);
    }

    /**
     * 新增敏感词
     * @param word 敏感词信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody SensitiveWord word) {
        try {
            int rows = sensitiveWordService.add(word);
            return rows > 0 ? Result.success("新增敏感词成功") : Result.error("新增敏感词失败");
        } catch (Exception e) {
            return Result.error("新增敏感词失败：" + e.getMessage());
        }
    }

    /**
     * 更新敏感词信息
     * @param word 敏感词信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody SensitiveWord word) {
        try {
            int rows = sensitiveWordService.update(word);
            return rows > 0 ? Result.success("更新敏感词成功") : Result.error("更新敏感词失败");
        } catch (Exception e) {
            return Result.error("更新敏感词失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID删除敏感词
     * @param id 敏感词ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            int rows = sensitiveWordService.delete(id);
            return rows > 0 ? Result.success("删除敏感词成功") : Result.error("删除敏感词失败");
        } catch (Exception e) {
            return Result.error("删除敏感词失败：" + e.getMessage());
        }
    }

    /**
     * 批量导入敏感词
     * @param list 敏感词列表
     * @return 操作结果
     */
    @PostMapping("/batch-import")
    public Result<?> batchImport(@RequestBody List<SensitiveWord> list) {
        try {
            if (list == null || list.isEmpty()) {
                return Result.error("导入数据不能为空");
            }
            int rows = sensitiveWordService.batchImport(list);
            return Result.success("成功导入" + rows + "条敏感词");
        } catch (Exception e) {
            return Result.error("批量导入失败：" + e.getMessage());
        }
    }
}
