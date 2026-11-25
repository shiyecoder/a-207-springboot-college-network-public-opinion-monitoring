package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.SensitiveWord;

import java.util.List;

/**
 * 敏感词服务接口
 * 提供敏感词查询、增删改、批量导入等业务操作
 */
public interface SensitiveWordService {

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
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<SensitiveWord> findList(String word, String category, int pageNum, int pageSize);

    /**
     * 新增敏感词
     * @param word 敏感词信息
     * @return 影响行数
     */
    int add(SensitiveWord word);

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
    int delete(Long id);

    /**
     * 批量导入敏感词
     * @param list 敏感词列表
     * @return 影响行数
     */
    int batchImport(List<SensitiveWord> list);
}
