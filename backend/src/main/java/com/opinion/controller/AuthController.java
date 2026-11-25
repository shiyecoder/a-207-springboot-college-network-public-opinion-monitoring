package com.opinion.controller;

import com.opinion.common.Result;
import com.opinion.entity.SysUser;
import com.opinion.service.SysLogService;
import com.opinion.service.SysUserService;
import com.opinion.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysLogService sysLogService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            String username = params.get("username");
            String password = params.get("password");
            if (username == null || password == null) {
                return Result.error("用户名和密码不能为空");
            }
            SysUser user = sysUserService.login(username, password);
            if (user == null) {
                return Result.error("用户名或密码错误");
            }
            if (user.getStatus() != null && user.getStatus() == 0) {
                return Result.error("账号已被停用，请联系管理员");
            }
            String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoleKey());
            String ip = getClientIp(request);
            sysLogService.log(user.getId(), user.getUsername(), "用户登录", "POST", "username=" + username, ip);
            user.setPassword(null);
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);
            return Result.success("登录成功", data);
        } catch (Exception e) {
            return Result.error("登录失败：" + e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<?> register() {
        return Result.error("系统不提供注册功能，请联系管理员");
    }

    @GetMapping("/info")
    public Result<?> getUserInfo(@RequestAttribute("userId") Long userId, @RequestAttribute("roleKey") String roleKey) {
        try {
            SysUser user = sysUserService.findById(userId, roleKey);
            if (user == null) {
                return Result.error("用户不存在");
            }
            user.setPassword(null);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("获取用户信息失败：" + e.getMessage());
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
