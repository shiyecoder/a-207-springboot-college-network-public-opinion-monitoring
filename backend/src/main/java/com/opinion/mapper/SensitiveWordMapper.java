package com.opinion.mapper;

import com.opinion.entity.SensitiveWord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 敏感词Mapper接口
 * 提供敏感词相关的数据库操作方法
 */
@Mapper
public interface SensitiveWordMapper {

    /**
     * 根据ID查询敏感词
     * @param id 敏感词ID
     * @return 敏感词信息
     */
    SensitiveWord findById(Long id);

    /**
     * 查询所有敏感词
     * @return 敏感词列表
     */
    List<SensitiveWord> findAll();

    /**
     * 条件分页查询敏感词列表
     * @param word 敏感词（模糊查询）
     * @param category 分类
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 敏感词列表
     */
    List<SensitiveWord> findList(@Param("word") String word,
                                 @Param("category") String category,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    /**
     * 条件查询敏感词总数
     * @param word 敏感词（模糊查询）
     * @param category 分类
     * @return 敏感词总数
     */
    long count(@Param("word") String word, @Param("category") String category);

    /**
     * 新增敏感词
     * @param word 敏感词信息
     * @return 影响行数
     */
    int insert(SensitiveWord word);

    /**
     * 更新敏感词信息
     * @param word 敏感词信息
     * @return 影响行数
     */
    int update(SensitiveWord word);

    /**
     * 根据ID删除敏感词
     * @param id 敏感词ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 批量新增敏感词
     * @param list 敏感词列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<SensitiveWord> list);
}
