package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.OpinionData;
import com.opinion.service.OpinionDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 舆情数据管理控制器
 * 提供舆情数据的增删改查、统计分析等接口
 */
@RestController
@RequestMapping("/opinion/data")
public class OpinionDataController {

    @Autowired
    private OpinionDataService opinionDataService;

    /**
     * 分页查询舆情数据列表
     * @param platformType 平台类型（可选）
     * @param sentiment 情感倾向（可选）
     * @param universityId 所属高校ID（可选）
     * @param keyword 关键词（模糊查询，可选）
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页舆情数据列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String platformType,
                          @RequestParam(required = false) String sentiment,
                          @RequestParam(required = false) Long universityId,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String sensitiveWord,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<OpinionData> pageResult = opinionDataService.findList(platformType, sentiment, universityId, keyword, sensitiveWord, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询舆情数据详情
     * @param id 舆情数据ID
     * @return 舆情数据信息
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        OpinionData data = opinionDataService.findById(id);
        if (data == null) {
            return Result.error("舆情数据不存在");
        }
        return Result.success(data);
    }

    /**
     * 新增舆情数据
     * @param data 舆情数据信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody OpinionData data) {
        try {
            int rows = opinionDataService.add(data);
            return rows > 0 ? Result.success("新增舆情数据成功") : Result.error("新增舆情数据失败");
        } catch (Exception e) {
            return Result.error("新增舆情数据失败：" + e.getMessage());
        }
    }

    /**
     * 更新舆情数据
     * @param data 舆情数据信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody OpinionData data) {
        try {
            int rows = opinionDataService.update(data);
            return rows > 0 ? Result.success("更新舆情数据成功") : Result.error("更新舆情数据失败");
        } catch (Exception e) {
            return Result.error("更新舆情数据失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID删除舆情数据
     * @param id 舆情数据ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            int rows = opinionDataService.delete(id);
            return rows > 0 ? Result.success("删除舆情数据成功") : Result.error("删除舆情数据失败");
        } catch (Exception e) {
            return Result.error("删除舆情数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取舆情数据统计概览
     * @return 统计信息（总数、今日新增、各情感类型数量等）
     */
    @GetMapping("/statistics")
    public Result<?> getStatistics(@RequestParam(required = false) Long universityId) {
        try {
            Map<String, Object> statistics = opinionDataService.getStatistics(universityId);
            return Result.success(statistics);
        } catch (Exception e) {
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }

    @GetMapping("/sentiment-distribution")
    public Result<?> getSentimentDistribution(@RequestParam(required = false) Long universityId) {
        List<Map<String, Object>> data = opinionDataService.getSentimentDistribution(universityId);
        return Result.success(data);
    }

    @GetMapping("/platform-distribution")
    public Result<?> getPlatformDistribution(@RequestParam(required = false) Long universityId) {
        List<Map<String, Object>> data = opinionDataService.getPlatformDistribution(universityId);
        return Result.success(data);
    }

    @GetMapping("/university-distribution")
    public Result<?> getUniversityDistribution() {
        List<Map<String, Object>> data = opinionDataService.getUniversityDistribution();
        return Result.success(data);
    }

    @GetMapping("/date-trend")
    public Result<?> getDateTrend(@RequestParam(required = false) Long universityId) {
        List<Map<String, Object>> data = opinionDataService.getDateTrend(universityId);
        return Result.success(data);
    }

    @GetMapping("/sentiment-by-university")
    public Result<?> getSentimentByUniversity() {
        List<Map<String, Object>> data = opinionDataService.getSentimentByUniversity();
        return Result.success(data);
    }

    @GetMapping("/emotion-distribution")
    public Result<?> getEmotionDistribution(@RequestParam(required = false) Long universityId) {
        List<Map<String, Object>> data = opinionDataService.getEmotionDistribution(universityId);
        return Result.success(data);
    }

    @GetMapping("/area-distribution")
    public Result<?> getAreaDistribution(@RequestParam(required = false) Long universityId) {
        List<Map<String, Object>> data = opinionDataService.getAreaDistribution(universityId);
        return Result.success(data);
    }

    @GetMapping("/keywords-top")
    public Result<?> getKeywordsTop(@RequestParam(defaultValue = "20") int limit,
                                    @RequestParam(required = false) Long universityId) {
        List<Map<String, Object>> data = opinionDataService.getKeywordsTop(limit, universityId);
        return Result.success(data);
    }

    /**
     * 获取指定高校下可选平台列表（仅返回存在舆情数据的平台）
     * @param universityId 高校ID
     * @return 平台列表
     */
    @GetMapping("/platforms")
    public Result<?> getPlatformTypesByUniversity(@RequestParam(required = false) Long universityId) {
        List<String> data;
        if (universityId != null) {
            data = opinionDataService.getPlatformTypesByUniversityId(universityId);
        } else {
            data = opinionDataService.getAllDistinctPlatformTypes();
        }
        return Result.success(data);
    }
}
