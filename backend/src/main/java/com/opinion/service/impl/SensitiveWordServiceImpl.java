package com.opinion.service.impl;

import com.opinion.common.PageResult;
import com.opinion.entity.SensitiveWord;
import com.opinion.mapper.SensitiveWordMapper;
import com.opinion.service.SensitiveWordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 敏感词服务实现类
 * 实现敏感词查询、增删改、批量导入等业务逻辑
 */
@Service
public class SensitiveWordServiceImpl implements SensitiveWordService {

    @Autowired
    private SensitiveWordMapper sensitiveWordMapper;

    /**
     * 根据ID查询敏感词
     */
    @Override
    public SensitiveWord findById(Long id) {
        return sensitiveWordMapper.findById(id);
    }

    /**
     * 查询所有敏感词
     */
    @Override
    public List<SensitiveWord> findAll() {
        return sensitiveWordMapper.findAll();
    }

    /**
     * 条件分页查询敏感词列表
     */
    @Override
    public PageResult<SensitiveWord> findList(String word, String category, int pageNum, int pageSize) {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<SensitiveWord> list = sensitiveWordMapper.findList(word, category, offset, pageSize);
        // 查询总记录数
        long total = sensitiveWordMapper.count(word, category);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    /**
     * 新增敏感词
     */
    @Override
    public int add(SensitiveWord word) {
        word.setCreateTime(new Date());
        word.setUpdateTime(new Date());
        return sensitiveWordMapper.insert(word);
    }

    /**
     * 更新敏感词信息
     */
    @Override
    public int update(SensitiveWord word) {
        word.setUpdateTime(new Date());
        return sensitiveWordMapper.update(word);
    }

    /**
     * 根据ID删除敏感词
     */
    @Override
    public int delete(Long id) {
        return sensitiveWordMapper.deleteById(id);
    }

    /**
     * 批量导入敏感词
     */
    @Override
    public int batchImport(List<SensitiveWord> list) {
        // 为每条记录设置创建时间和更新时间
        Date now = new Date();
        for (SensitiveWord word : list) {
            word.setCreateTime(now);
            word.setUpdateTime(now);
        }
        return sensitiveWordMapper.batchInsert(list);
    }
}
