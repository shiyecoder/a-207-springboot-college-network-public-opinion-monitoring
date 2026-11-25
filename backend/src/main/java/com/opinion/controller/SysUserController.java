package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.SysUser;
import com.opinion.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @GetMapping("/list")
    public Result<?> list(@RequestParam String roleKey,
                          @RequestParam(required = false) String username,
                          @RequestParam(required = false) String realName,
                          @RequestParam(required = false) Integer status,
                          @RequestParam(required = false) Long universityId,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<SysUser> pageResult = sysUserService.findList(roleKey, username, realName, status, universityId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id, @RequestParam String roleKey) {
        SysUser user = sysUserService.findById(id, roleKey);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping
    public Result<?> add(@RequestBody Map<String, Object> params) {
        try {
            String roleKey = (String) params.get("roleKey");
            SysUser user = new SysUser();
            user.setUsername((String) params.get("username"));
            user.setPassword((String) params.get("password"));
            user.setRealName((String) params.get("realName"));
            user.setPhone((String) params.get("phone"));
            user.setEmail((String) params.get("email"));
            user.setAvatar((String) params.get("avatar"));
            if (params.get("universityId") != null) {
                user.setUniversityId(Long.valueOf(params.get("universityId").toString()));
            }
            if (params.get("status") != null) {
                user.setStatus(Integer.valueOf(params.get("status").toString()));
            }
            int rows = sysUserService.add(user, roleKey);
            return rows > 0 ? Result.success("新增用户成功") : Result.error("新增用户失败");
        } catch (Exception e) {
            return Result.error("新增用户失败：" + e.getMessage());
        }
    }

    @PutMapping
    public Result<?> update(@RequestBody Map<String, Object> params) {
        try {
            String roleKey = (String) params.get("roleKey");
            SysUser user = new SysUser();
            user.setId(Long.valueOf(params.get("id").toString()));
            if (params.get("username") != null) user.setUsername((String) params.get("username"));
            if (params.get("realName") != null) user.setRealName((String) params.get("realName"));
            if (params.get("phone") != null) user.setPhone((String) params.get("phone"));
            if (params.get("email") != null) user.setEmail((String) params.get("email"));
            if (params.get("avatar") != null) user.setAvatar((String) params.get("avatar"));
            if (params.get("universityId") != null) {
                user.setUniversityId(Long.valueOf(params.get("universityId").toString()));
            }
            if (params.get("status") != null) {
                user.setStatus(Integer.valueOf(params.get("status").toString()));
            }
            int rows = sysUserService.update(user, roleKey);
            return rows > 0 ? Result.success("更新用户成功") : Result.error("更新用户失败");
        } catch (Exception e) {
            return Result.error("更新用户失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, @RequestParam String roleKey) {
        try {
            int rows = sysUserService.delete(id, roleKey);
            return rows > 0 ? Result.success("删除用户成功") : Result.error("删除用户失败");
        } catch (Exception e) {
            return Result.error("删除用户失败：" + e.getMessage());
        }
    }

    @PutMapping("/resetPassword")
    public Result<?> resetPassword(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String password = params.get("password") != null ? params.get("password").toString() : "123456";
            String roleKey = (String) params.get("roleKey");
            int rows = sysUserService.resetPassword(id, password, roleKey);
            return rows > 0 ? Result.success("密码重置成功") : Result.error("密码重置失败");
        } catch (Exception e) {
            return Result.error("密码重置失败：" + e.getMessage());
        }
    }

    @GetMapping("/count")
    public Result<?> count() {
        long total = sysUserService.countAll();
        return Result.success(total);
    }
}
