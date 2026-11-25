package com.opinion.mapper;

import com.opinion.entity.OpinionWarning;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 舆情预警Mapper接口
 * 提供舆情预警相关的数据库操作方法
 */
@Mapper
public interface OpinionWarningMapper {

    /**
     * 根据ID查询预警信息
     * @param id 预警ID
     * @return 预警信息
     */
    OpinionWarning findById(Long id);

    /**
     * 条件分页查询预警列表
     * @param warningType 预警类型
     * @param warningLevel 预警级别
     * @param status 处理状态
     * @param universityId 所属高校ID
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 预警列表
     */
    List<OpinionWarning> findList(@Param("warningType") String warningType,
                                  @Param("warningLevel") String warningLevel,
                                  @Param("status") String status,
                                  @Param("universityId") Long universityId,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit);

    /**
     * 条件查询预警总数
     * @param warningType 预警类型
     * @param warningLevel 预警级别
     * @param status 处理状态
     * @param universityId 所属高校ID
     * @return 预警总数
     */
    long count(@Param("warningType") String warningType,
               @Param("warningLevel") String warningLevel,
               @Param("status") String status,
               @Param("universityId") Long universityId);

    /**
     * 新增预警信息
     * @param warning 预警信息
     * @return 影响行数
     */
    int insert(OpinionWarning warning);

    /**
     * 更新预警信息
     * @param warning 预警信息
     * @return 影响行数
     */
    int update(OpinionWarning warning);

    /**
     * 根据ID删除预警信息
     * @param id 预警ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 根据处理状态统计预警数量
     * @param status 处理状态
     * @return 预警数量
     */
    long countByStatus(String status);

    /**
     * 查询预警总数
     * @return 预警总数
     */
    long countAll();

    /**
     * 查询超时未处理的预警（状态为"未处理"且创建时间距今超过指定小时数）
     * @param timeoutHours 超时小时数
     * @return 超时未处理的预警列表
     */
    List<OpinionWarning> findExpiredUnhandled(@Param("timeoutHours") int timeoutHours);

    /**
     * 批量更新预警状态
     * @param ids 预警ID列表
     * @param status 新状态
     * @return 影响行数
     */
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") String status);
}
