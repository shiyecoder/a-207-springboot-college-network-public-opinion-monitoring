package com.opinion.mapper;

import com.opinion.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserMapper {

    SysUser findByUsername(@Param("tableName") String tableName, @Param("username") String username);

    SysUser findById(@Param("tableName") String tableName, @Param("id") Long id);

    List<SysUser> findList(@Param("tableName") String tableName,
                           @Param("username") String username,
                           @Param("realName") String realName,
                           @Param("status") Integer status,
                           @Param("universityId") Long universityId,
                           @Param("offset") int offset,
                           @Param("limit") int limit);

    long count(@Param("tableName") String tableName,
               @Param("username") String username,
               @Param("realName") String realName,
               @Param("status") Integer status,
               @Param("universityId") Long universityId);

    int insert(@Param("tableName") String tableName, @Param("user") SysUser user);

    int update(@Param("tableName") String tableName, @Param("user") SysUser user);

    int deleteById(@Param("tableName") String tableName, @Param("id") Long id);

    int updatePassword(@Param("tableName") String tableName, @Param("id") Long id, @Param("password") String password);

    long countAll(@Param("tableName") String tableName);
}
