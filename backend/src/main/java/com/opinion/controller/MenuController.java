package com.opinion.controller;

import com.opinion.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 菜单控制器
 * 按角色返回硬编码的菜单树，不依赖数据库
 */
@RestController
@RequestMapping("/menu")
public class MenuController {

    @GetMapping("/treeByRole/{roleKey}")
    public Result<?> getTreeByRole(@PathVariable String roleKey) {
        List<Map<String, Object>> tree;
        switch (roleKey) {
            case "admin":
                tree = buildAdminMenu();
                break;
            case "analyst":
                tree = buildAnalystMenu();
                break;
            case "supervisor":
                tree = buildSupervisorMenu();
                break;
            default:
                tree = new ArrayList<>();
        }
        return Result.success(tree);
    }

    // ==================== 管理员菜单 ====================
    private List<Map<String, Object>> buildAdminMenu() {
        List<Map<String, Object>> tree = new ArrayList<>();

        tree.add(menuItem("首页", "/admin/dashboard", "Odometer", null));

        tree.add(menuItem("系统管理", null, "Setting", Arrays.asList(
                menuItem("用户管理", "/admin/user/list", "User", null),
                menuItem("高校列表", "/admin/university/list", "OfficeBuilding", null)
        )));

        tree.add(menuItem("参数管理", null, "Operation", Arrays.asList(
                menuItem("敏感词管理", "/admin/sensitive/list", "Warning", null),
                menuItem("预警规则管理", "/admin/warning-rule/list", "Bell", null),
                menuItem("参数配置", "/admin/config/list", "Tools", null)
        )));

        tree.add(menuItem("舆情数据浏览", "/analyst/opinion/list", "DataAnalysis", null));

        tree.add(menuItem("操作日志", "/admin/log/list", "Document", null));

        tree.add(menuItem("数据大屏", null, "DataBoard", Arrays.asList(
                menuItem("舆情总览大屏", "/screen/overview", "Monitor", null),
                menuItem("情感分析大屏", "/screen/sentiment", "TrendCharts", null),
                menuItem("高校对比大屏", "/screen/compare", "Histogram", null)
        )));

        return tree;
    }

    // ==================== 舆情分析员菜单 ====================
    private List<Map<String, Object>> buildAnalystMenu() {
        List<Map<String, Object>> tree = new ArrayList<>();

        tree.add(menuItem("舆情数据", null, "DataAnalysis", Arrays.asList(
                menuItem("数据浏览", "/analyst/opinion/list", "Document", null),
                menuItem("情感分析", "/analyst/sentiment/task", "TrendCharts", null)
        )));

        tree.add(menuItem("舆情管理", null, "Notebook", Arrays.asList(
                menuItem("预警管理", "/analyst/warning/list", "Bell", null),
                menuItem("报告管理", "/analyst/report/list", "Reading", null),
                menuItem("多校对比", "/analyst/compare/multi", "Histogram", null)
        )));

        tree.add(menuItem("数据大屏", null, "DataBoard", Arrays.asList(
                menuItem("舆情总览大屏", "/screen/overview", "Monitor", null),
                menuItem("情感分析大屏", "/screen/sentiment", "TrendCharts", null),
                menuItem("高校对比大屏", "/screen/compare", "Histogram", null)
        )));

        return tree;
    }

    // ==================== 校内主管人员菜单 ====================
    private List<Map<String, Object>> buildSupervisorMenu() {
        List<Map<String, Object>> tree = new ArrayList<>();

        tree.add(menuItem("舆情监控", null, "DataAnalysis", Arrays.asList(
                menuItem("校内舆情", "/supervisor/opinion/monitor", "Monitor", null),
                menuItem("舆情趋势", "/supervisor/trend/view", "TrendCharts", null),
                menuItem("热点跟踪", "/supervisor/hot-event/list", "Flame", null)
        )));

        tree.add(menuItem("舆情处置", null, "Notebook", Arrays.asList(
                menuItem("预警处理", "/supervisor/warning/list", "Bell", null),
                menuItem("报告查看", "/supervisor/report/list", "Reading", null),
                menuItem("高校对比", "/supervisor/compare/view", "Histogram", null)
        )));

        tree.add(menuItem("数据大屏", null, "DataBoard", Arrays.asList(
                menuItem("舆情总览大屏", "/screen/overview", "Monitor", null),
                menuItem("情感分析大屏", "/screen/sentiment", "TrendCharts", null),
                menuItem("高校对比大屏", "/screen/compare", "Histogram", null)
        )));

        return tree;
    }

    private Map<String, Object> menuItem(String menuName, String path, String icon, List<Map<String, Object>> children) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("menuName", menuName);
        item.put("path", path);
        item.put("icon", icon);
        item.put("children", children != null ? children : Collections.emptyList());
        return item;
    }
}
