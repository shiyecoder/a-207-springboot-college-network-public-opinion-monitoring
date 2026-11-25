package com.opinion.service;

import com.opinion.common.PageResult;
import com.opinion.entity.SysUser;

public interface SysUserService {

    SysUser login(String username, String password);

    SysUser findById(Long id, String roleKey);

    PageResult<SysUser> findList(String roleKey, String username, String realName, Integer status, Long universityId, int pageNum, int pageSize);

    int add(SysUser user, String roleKey);

    int update(SysUser user, String roleKey);

    int delete(Long id, String roleKey);

    int resetPassword(Long id, String password, String roleKey);

    long countAll();

    /**
     * 根据 roleKey 获取对应的数据库表名
     */
    String getTableName(String roleKey);
}
