package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.OpinionData;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 舆情数据服务接口
 * 提供舆情数据查询、增删改、统计分析等业务操作
 */
public interface OpinionDataService {

    /**
     * 根据ID查询舆情数据
     * @param id 舆情数据ID
     * @return 舆情数据信息
     */
    OpinionData findById(Long id);

    /**
     * 条件分页查询舆情数据列表
     * @param platformType 平台类型
     * @param sentiment 情感类型
     * @param universityId 所属高校ID
     * @param keyword 关键词（模糊查询）
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<OpinionData> findList(String platformType, String sentiment, Long universityId, String keyword, String sensitiveWord, int pageNum, int pageSize);

    /**
     * 新增舆情数据
     * @param data 舆情数据信息
     * @return 影响行数
     */
    int add(OpinionData data);

    /**
     * 更新舆情数据
     * @param data 舆情数据信息
     * @return 影响行数
     */
    int update(OpinionData data);

    /**
     * 根据ID删除舆情数据
     * @param id 舆情数据ID
     * @return 影响行数
     */
    int delete(Long id);

    /**
     * 获取舆情数据统计信息（总数、今日新增、各情感类型数量等）
     * @return 统计信息Map
     */
    Map<String, Object> getStatistics();

    Map<String, Object> getStatistics(Long universityId);

    List<Map<String, Object>> getSentimentDistribution();

    List<Map<String, Object>> getSentimentDistribution(Long universityId);

    List<Map<String, Object>> getPlatformDistribution();

    List<Map<String, Object>> getPlatformDistribution(Long universityId);

    List<Map<String, Object>> getUniversityDistribution();

    List<Map<String, Object>> getDateTrend();

    List<Map<String, Object>> getDateTrend(Long universityId);

    List<Map<String, Object>> getSentimentByUniversity();

    List<Map<String, Object>> getEmotionDistribution();

    List<Map<String, Object>> getEmotionDistribution(Long universityId);

    List<Map<String, Object>> getAreaDistribution();

    List<Map<String, Object>> getAreaDistribution(Long universityId);

    List<Map<String, Object>> getKeywordsTop(int limit);

    List<Map<String, Object>> getKeywordsTop(int limit, Long universityId);

    /**
     * 获取指定高校下可选平台列表（仅返回有数据的平台）
     * @param universityId 高校ID
     * @return 平台类型列表
     */
    List<String> getPlatformTypesByUniversityId(Long universityId);

    List<String> getAllDistinctPlatformTypes();

    /**
     * 查询指定高校最新的发布时间
     */
    Date getLatestPublishTimeByUniversity(Long universityId);

    /**
     * 按高校和时间范围统计舆情数据（用于报告生成）
     */
    Map<String, Object> countByUniversityAndDateRange(Long universityId, Date startDate, Date endDate);

    /**
     * 按高校和时间范围统计平台分布
     */
    List<Map<String, Object>> getPlatformDistributionByUniversity(Long universityId, Date startDate, Date endDate);

    /**
     * 按高校和时间范围获取热词TOP
     */
    List<Map<String, Object>> getKeywordsTopByUniversity(Long universityId, Date startDate, Date endDate, int limit);

    /**
     * 按高校和时间范围统计敏感词命中
     */
    List<Map<String, Object>> countSensitiveHitsByUniversity(Long universityId, Date startDate, Date endDate);
}
