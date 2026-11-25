package com.opinion.mapper;

import com.opinion.entity.OpinionData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 舆情数据Mapper接口
 * 提供舆情数据相关的数据库操作方法，包括统计分析
 */
@Mapper
public interface OpinionDataMapper {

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
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 舆情数据列表
     */
    List<OpinionData> findList(@Param("platformType") String platformType,
                               @Param("sentiment") String sentiment,
                               @Param("universityId") Long universityId,
                               @Param("keyword") String keyword,
                               @Param("sensitiveWord") String sensitiveWord,
                               @Param("offset") int offset,
                               @Param("limit") int limit);

    /**
     * 条件查询舆情数据总数
     * @param platformType 平台类型
     * @param sentiment 情感类型
     * @param universityId 所属高校ID
     * @param keyword 关键词（模糊查询）
     * @param sensitiveWord 敏感词筛选
     * @return 舆情数据总数
     */
    long count(@Param("platformType") String platformType,
               @Param("sentiment") String sentiment,
               @Param("universityId") Long universityId,
               @Param("keyword") String keyword,
               @Param("sensitiveWord") String sensitiveWord);

    /**
     * 新增舆情数据
     * @param data 舆情数据信息
     * @return 影响行数
     */
    int insert(OpinionData data);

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
    int deleteById(Long id);

    /**
     * 查询舆情数据总数
     * @return 舆情数据总数
     */
    long countAll();

    long countAllFiltered(@Param("universityId") Long universityId);

    /**
     * 根据高校ID统计舆情数据数量
     * @param universityId 高校ID
     * @return 数据数量
     */
    long countByUniversityId(Long universityId);

    /**
     * 根据情感类型统计舆情数据数量
     * @param sentiment 情感类型
     * @return 数据数量
     */
    long countBySentiment(String sentiment);

    long countBySentimentFiltered(@Param("sentiment") String sentiment, @Param("universityId") Long universityId);

    /**
     * 根据高校ID和情感类型统计数量
     */
    long countByUniversityAndSentiment(@Param("universityId") Long universityId, @Param("sentiment") String sentiment);

    /**
     * 根据平台类型统计舆情数据数量
     */
    long countByPlatformType(@Param("platformType") String platformType);

    /**
     * 根据高校ID和平台类型统计舆情数据数量
     */
    long countByUniversityAndPlatform(@Param("universityId") Long universityId, @Param("platformType") String platformType);

    /**
     * 根据平台类型和情感类型统计数量
     */
    long countByPlatformAndSentiment(@Param("platformType") String platformType, @Param("sentiment") String sentiment);

    /**
     * 根据高校ID、平台类型和情感类型统计数量
     */
    long countByUniversityPlatformAndSentiment(@Param("universityId") Long universityId,
                                               @Param("platformType") String platformType,
                                               @Param("sentiment") String sentiment);

    /**
     * 查询指定高校下存在舆情数据的平台列表
     */
    List<String> findDistinctPlatformTypesByUniversityId(@Param("universityId") Long universityId);

    List<String> findAllDistinctPlatformTypes();

    /**
     * 统计今日新增舆情数据数量
     * @return 今日新增数量
     */
    long countTodayNew();

    long countTodayNewFiltered(@Param("universityId") Long universityId);

    List<Map<String, Object>> countBySentimentGroup();

    List<Map<String, Object>> countBySentimentGroupFiltered(@Param("universityId") Long universityId);

    List<Map<String, Object>> countByPlatformGroup();

    List<Map<String, Object>> countByPlatformGroupFiltered(@Param("universityId") Long universityId);

    List<Map<String, Object>> countByUniversityGroup();

    List<Map<String, Object>> countByDateGroup();

    List<Map<String, Object>> countByDateGroupFiltered(@Param("universityId") Long universityId);

    List<Map<String, Object>> countSentimentByUniversity();

    List<Map<String, Object>> getEmotionDistribution();

    List<Map<String, Object>> getEmotionDistributionFiltered(@Param("universityId") Long universityId);

    List<Map<String, Object>> getAreaDistribution();

    List<Map<String, Object>> getAreaDistributionFiltered(@Param("universityId") Long universityId);

    List<String> getAllKeywords();

    List<String> getAllKeywordsFiltered(@Param("universityId") Long universityId);

    /**
     * 批量更新情感分析结果
     * @param ids 舆情数据ID列表
     * @param sentiment 情感类型
     * @return 影响行数
     */
    int batchUpdateSentiment(@Param("ids") List<Long> ids, @Param("sentiment") String sentiment);

    /**
     * 根据ID列表批量查询舆情数据
     * @param ids 舆情数据ID列表
     * @return 舆情数据列表
     */
    List<OpinionData> findByIds(@Param("ids") List<Long> ids);

    /**
     * 查询指定高校最新的发布时间
     */
    Date getLatestPublishTimeByUniversity(@Param("universityId") Long universityId);

    /**
     * 按高校和时间范围统计舆情数据（总量、各情感数量）
     */
    Map<String, Object> countByUniversityAndDateRange(@Param("universityId") Long universityId,
                                                       @Param("startDate") Date startDate,
                                                       @Param("endDate") Date endDate);

    /**
     * 按高校和时间范围统计平台分布
     */
    List<Map<String, Object>> getPlatformDistributionByUniversity(@Param("universityId") Long universityId,
                                                                   @Param("startDate") Date startDate,
                                                                   @Param("endDate") Date endDate);

    /**
     * 按高校和时间范围获取关键词原始数据
     */
    List<String> getKeywordsByUniversity(@Param("universityId") Long universityId,
                                         @Param("startDate") Date startDate,
                                         @Param("endDate") Date endDate);

    /**
     * 按高校和时间范围统计命中敏感词的舆情数量
     */
    List<Map<String, Object>> countSensitiveHitsByUniversity(@Param("universityId") Long universityId,
                                                              @Param("startDate") Date startDate,
                                                              @Param("endDate") Date endDate);

    int countSensitiveHitsRecent(@Param("universityId") Long universityId);

    Double getNegativeRatioRecent(@Param("universityId") Long universityId);

    Double getMaxHeatRecent(@Param("universityId") Long universityId);

    List<Map<String, Object>> getSensitiveHitDetailsRecent(@Param("universityId") Long universityId);

    List<Map<String, Object>> findSensitiveHitSamples(@Param("universityId") Long universityId);

    List<Map<String, Object>> findNegativeSamples(@Param("universityId") Long universityId);

    List<Map<String, Object>> findHighHeatSamples(@Param("universityId") Long universityId);

    /**
     * 查询待分析的舆情数据列表（仅返回 id, title, summary）
     */
    List<OpinionData> findListForAnalysis(@Param("universityId") Long universityId,
                                          @Param("platformType") String platformType);

    /**
     * 更新单条舆情数据的情感分析结果
     */
    int updateSentiment(@Param("id") Long id,
                        @Param("sentiment") String sentiment,
                        @Param("emotionWord") String emotionWord);
}
