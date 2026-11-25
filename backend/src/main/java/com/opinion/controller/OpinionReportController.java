package com.opinion.controller;

import com.opinion.common.PageResult;
import com.opinion.common.Result;
import com.opinion.entity.OpinionReport;
import com.opinion.service.OpinionReportService;
import com.opinion.service.SysLogService;
import com.opinion.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 舆情报告管理控制器
 * 提供报告的增删改查等接口
 */
@RestController
@RequestMapping("/report")
public class OpinionReportController {

    @Autowired
    private OpinionReportService opinionReportService;

    @Autowired
    private SysLogService sysLogService;

    /**
     * 分页查询报告列表
     * @param reportType 报告类型（可选）
     * @param universityId 所属高校ID（可选）
     * @param status 报告状态（可选）
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页报告列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String reportType,
                          @RequestParam(required = false) Long universityId,
                          @RequestParam(required = false) String status,
                          @RequestParam(defaultValue = "false") boolean excludeDraft,
                          @RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<OpinionReport> pageResult = opinionReportService.findList(reportType, universityId, status, excludeDraft, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询报告详情
     * @param id 报告ID
     * @return 报告信息
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        OpinionReport report = opinionReportService.findById(id);
        if (report == null) {
            return Result.error("报告不存在");
        }
        return Result.success(report);
    }

    /**
     * 新增报告
     * @param report 报告信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> add(@RequestBody OpinionReport report) {
        try {
            int rows = opinionReportService.add(report);
            return rows > 0 ? Result.success("新增报告成功") : Result.error("新增报告失败");
        } catch (Exception e) {
            return Result.error("新增报告失败：" + e.getMessage());
        }
    }

    /**
     * 更新报告信息
     * @param report 报告信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody OpinionReport report) {
        try {
            int rows = opinionReportService.update(report);
            return rows > 0 ? Result.success("更新报告成功") : Result.error("更新报告失败");
        } catch (Exception e) {
            return Result.error("更新报告失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID删除报告
     * @param id 报告ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            int rows = opinionReportService.delete(id);
            return rows > 0 ? Result.success("删除报告成功") : Result.error("删除报告失败");
        } catch (Exception e) {
            return Result.error("删除报告失败：" + e.getMessage());
        }
    }

    /**
     * 自动生成舆情报告
     * @param params 包含 universityId 和 reportType
     * @return 生成的报告对象
     */
    @PostMapping("/generate")
    public Result<?> generate(@RequestBody java.util.Map<String, Object> params, HttpServletRequest request) {
        try {
            Long universityId = Long.valueOf(params.get("universityId").toString());
            String reportType = params.get("reportType").toString();
            Long creatorId = getCurrentUserId(request);
            OpinionReport report = opinionReportService.generateReport(universityId, reportType, creatorId);
            return Result.success(report);
        } catch (Exception e) {
            return Result.error("生成报告失败：" + e.getMessage());
        }
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return JwtUtil.getUserId(token);
    }

    /**
     * 发布报告（草稿 → 已发布）
     */
    @PostMapping("/publish/{id}")
    public Result<?> publish(@PathVariable Long id, HttpServletRequest request) {
        try {
            int rows = opinionReportService.publish(id);
            if (rows > 0) {
                logOperation(request, "发布报告", "reportId=" + id);
                return Result.success("报告发布成功");
            }
            return Result.error("发布失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 推送报告（已发布 → 已推送）
     */
    @PostMapping("/push/{id}")
    public Result<?> push(@PathVariable Long id, HttpServletRequest request) {
        try {
            int rows = opinionReportService.push(id);
            if (rows > 0) {
                logOperation(request, "推送报告", "reportId=" + id);
                return Result.success("报告推送成功");
            }
            return Result.error("推送失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private void logOperation(HttpServletRequest request, String operation, String params) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = JwtUtil.getUserId(token);
            String username = JwtUtil.getUsername(token);
            String ip = getClientIp(request);
            sysLogService.log(userId, username, operation, request.getRequestURI(), params, ip);
        } catch (Exception ignored) {
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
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
