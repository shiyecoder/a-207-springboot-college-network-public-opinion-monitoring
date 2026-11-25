package com.opinion.mapper;

import com.opinion.entity.OpinionReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 舆情报告Mapper接口
 * 提供舆情报告相关的数据库操作方法
 */
@Mapper
public interface OpinionReportMapper {

    /**
     * 根据ID查询报告
     * @param id 报告ID
     * @return 报告信息
     */
    OpinionReport findById(Long id);

    /**
     * 条件分页查询报告列表
     * @param reportType 报告类型
     * @param universityId 所属高校ID
     * @param status 报告状态
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 报告列表
     */
    List<OpinionReport> findList(@Param("reportType") String reportType,
                                 @Param("universityId") Long universityId,
                                 @Param("status") String status,
                                 @Param("excludeDraft") boolean excludeDraft,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    /**
     * 条件查询报告总数
     */
    long count(@Param("reportType") String reportType,
               @Param("universityId") Long universityId,
               @Param("status") String status,
               @Param("excludeDraft") boolean excludeDraft);

    /**
     * 新增报告
     * @param report 报告信息
     * @return 影响行数
     */
    int insert(OpinionReport report);

    /**
     * 更新报告信息
     * @param report 报告信息
     * @return 影响行数
     */
    int update(OpinionReport report);

    /**
     * 根据ID删除报告
     * @param id 报告ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
