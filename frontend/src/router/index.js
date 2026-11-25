import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store'

/**
 * 路由配置
 * 定义系统所有页面的路由映射关系
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/home',
    children: [
      // ==================== 通用首页（根据角色自动跳转） ====================
      { path: 'home', name: 'Home', component: () => import('../views/Home.vue'), meta: { title: '首页' } },

      // ==================== 管理员模块 ====================
      { path: 'admin/dashboard', name: 'AdminDashboard', component: () => import('../views/admin/Dashboard.vue'), meta: { title: '首页' } },
      { path: 'admin/user/list', name: 'UserList', component: () => import('../views/admin/UserList.vue'), meta: { title: '用户列表' } },
      { path: 'admin/university/list', name: 'UniversityList', component: () => import('../views/admin/UniversityList.vue'), meta: { title: '高校列表' } },
      { path: 'admin/sensitive/list', name: 'SensitiveWordList', component: () => import('../views/admin/SensitiveWordList.vue'), meta: { title: '敏感词列表' } },
      { path: 'admin/warning-rule/list', name: 'WarningRuleList', component: () => import('../views/admin/WarningRuleList.vue'), meta: { title: '预警规则' } },
      { path: 'admin/config/list', name: 'SysConfigList', component: () => import('../views/admin/SysConfigList.vue'), meta: { title: '参数配置' } },
      { path: 'admin/log/list', name: 'SysLogList', component: () => import('../views/admin/SysLogList.vue'), meta: { title: '操作日志' } },

      // ==================== 舆情分析员模块 ====================
      { path: 'analyst/opinion/list', name: 'OpinionDataList', component: () => import('../views/analyst/OpinionDataList.vue'), meta: { title: '数据浏览' } },
      { path: 'analyst/sentiment/task', name: 'SentimentTaskList', component: () => import('../views/analyst/SentimentTaskList.vue'), meta: { title: '情感分析任务' } },
      { path: 'analyst/visual/charts', name: 'VisualCharts', component: () => import('../views/analyst/VisualCharts.vue'), meta: { title: '数据图表' } },
      { path: 'analyst/warning/list', name: 'AnalystWarningList', component: () => import('../views/analyst/WarningList.vue'), meta: { title: '预警管理' } },
      { path: 'analyst/report/list', name: 'ReportList', component: () => import('../views/analyst/ReportList.vue'), meta: { title: '报告管理' } },
      { path: 'analyst/compare/multi', name: 'CompareAnalysis', component: () => import('../views/analyst/CompareAnalysis.vue'), meta: { title: '多校对比' } },

      // ==================== 校内主管人员模块 ====================
      { path: 'supervisor/dashboard', name: 'SupervisorDashboard', component: () => import('../views/supervisor/Dashboard.vue'), meta: { title: '舆情概览' } },
      { path: 'supervisor/report/list', name: 'SupervisorReport', component: () => import('../views/supervisor/ReportView.vue'), meta: { title: '报告查看' } },
      { path: 'supervisor/warning/list', name: 'SupervisorWarning', component: () => import('../views/supervisor/WarningHandle.vue'), meta: { title: '预警处理' } },
      { path: 'supervisor/hot-event/list', name: 'SupervisorHotEvent', component: () => import('../views/supervisor/HotEventView.vue'), meta: { title: '热点跟踪' } },
      { path: 'supervisor/trend/view', name: 'TrendView', component: () => import('../views/supervisor/TrendView.vue'), meta: { title: '舆情趋势' } },
      { path: 'supervisor/opinion/monitor', name: 'OpinionMonitor', component: () => import('../views/supervisor/OpinionMonitor.vue'), meta: { title: '数据监测' } },
      { path: 'supervisor/compare/view', name: 'CompareView', component: () => import('../views/supervisor/CompareView.vue'), meta: { title: '高校对比' } },

    ]
  },
  {
    path: '/screen/overview',
    name: 'ScreenOverview',
    component: () => import('../views/screen/ScreenOverview.vue'),
    meta: { title: '舆情总览大屏' }
  },
  {
    path: '/screen/sentiment',
    name: 'ScreenSentiment',
    component: () => import('../views/screen/ScreenSentiment.vue'),
    meta: { title: '情感分析大屏' }
  },
  {
    path: '/screen/compare',
    name: 'ScreenCompare',
    component: () => import('../views/screen/ScreenCompare.vue'),
    meta: { title: '高校对比大屏' }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 全局路由守卫
 * 检查用户登录状态，未登录重定向到登录页
 */
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 高校网络舆情监控与情感分析系统` : '高校网络舆情监控与情感分析系统'

  if (to.meta.noAuth) {
    next()
  } else {
    const token = localStorage.getItem('token')
    if (!token) {
      next('/login')
    } else {
      next()
    }
  }
})

export default router
