package com.opinion.service.impl;

import com.opinion.common.PageResult;
import com.opinion.entity.SysUser;
import com.opinion.mapper.SysUserMapper;
import com.opinion.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
public class SysUserServiceImpl implements SysUserService {

    private static final String[] TABLE_NAMES = {"admin_user", "supervisor_user", "analyst_user"};
    private static final String[] ROLE_KEYS = {"admin", "supervisor", "analyst"};

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public SysUser login(String username, String password) {
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes());
        for (int i = 0; i < TABLE_NAMES.length; i++) {
            SysUser user = sysUserMapper.findByUsername(TABLE_NAMES[i], username);
            if (user != null && md5Password.equals(user.getPassword())) {
                if (user.getStatus() != null && user.getStatus() == 0) {
                    return null;
                }
                user.setPassword(null);
                user.setRoleKey(ROLE_KEYS[i]);
                return user;
            }
        }
        return null;
    }

    @Override
    public SysUser findById(Long id, String roleKey) {
        String tableName = getTableName(roleKey);
        SysUser user = sysUserMapper.findById(tableName, id);
        if (user != null) {
            user.setRoleKey(roleKey);
        }
        return user;
    }

    @Override
    public PageResult<SysUser> findList(String roleKey, String username, String realName, Integer status, Long universityId, int pageNum, int pageSize) {
        String tableName = getTableName(roleKey);
        int offset = (pageNum - 1) * pageSize;
        List<SysUser> list = sysUserMapper.findList(tableName, username, realName, status, universityId, offset, pageSize);
        for (SysUser u : list) {
            u.setRoleKey(roleKey);
        }
        long total = sysUserMapper.count(tableName, username, realName, status, universityId);
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    @Override
    public int add(SysUser user, String roleKey) {
        String tableName = getTableName(roleKey);
        if (user.getPassword() != null) {
            user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes()));
        }
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        return sysUserMapper.insert(tableName, user);
    }

    @Override
    public int update(SysUser user, String roleKey) {
        String tableName = getTableName(roleKey);
        user.setUpdateTime(new Date());
        return sysUserMapper.update(tableName, user);
    }

    @Override
    public int delete(Long id, String roleKey) {
        String tableName = getTableName(roleKey);
        return sysUserMapper.deleteById(tableName, id);
    }

    @Override
    public int resetPassword(Long id, String password, String roleKey) {
        String tableName = getTableName(roleKey);
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes());
        return sysUserMapper.updatePassword(tableName, id, md5Password);
    }

    @Override
    public long countAll() {
        long total = 0;
        for (String tableName : TABLE_NAMES) {
            total += sysUserMapper.countAll(tableName);
        }
        return total;
    }

    @Override
    public String getTableName(String roleKey) {
        switch (roleKey) {
            case "admin": return "admin_user";
            case "supervisor": return "supervisor_user";
            case "analyst": return "analyst_user";
            default: throw new RuntimeException("未知的角色类型: " + roleKey);
        }
    }
}
