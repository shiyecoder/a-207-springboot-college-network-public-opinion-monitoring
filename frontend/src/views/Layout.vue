<template>
  <!-- 后台管理布局组件 -->
  <el-container class="layout-container">
    <!-- 左侧菜单栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <!-- 系统Logo和标题 -->
      <div class="logo-area">
        <el-icon :size="28" color="#fff"><DataAnalysis /></el-icon>
        <span v-show="!isCollapse" class="logo-title">舆情监控与情感分析</span>
      </div>
      <!-- 导航菜单 -->
      <el-scrollbar>
        <el-menu
          :default-active="$route.path"
          :collapse="isCollapse"
          background-color="#1d2b3a"
          text-color="#a8b5c5"
          active-text-color="#409EFF"
          :collapse-transition="false"
          @select="handleMenuSelect"
        >
          <template v-for="menu in menuTree" :key="menu.id">
            <!-- 有子菜单的目录 -->
            <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path">
              <template #title>
                <el-icon><component :is="menu.icon || 'Folder'" /></el-icon>
                <span>{{ menu.menuName }}</span>
              </template>
              <el-menu-item
                v-for="child in menu.children"
                :key="child.id"
                :index="child.path"
              >
                <el-icon><component :is="child.icon || 'Document'" /></el-icon>
                <span>{{ child.menuName }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 无子菜单的页面 -->
            <el-menu-item v-else :index="menu.path">
              <el-icon><component :is="menu.icon || 'Document'" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 右侧主区域 -->
    <el-container class="layout-main">
      <!-- 顶部导航栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <!-- 折叠/展开按钮 -->
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse" :size="20">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <!-- 用户信息下拉菜单 -->
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="user?.avatar ? '/api/file/download/' + user.avatar : ''">
                {{ displayName?.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ displayName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="layout-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuTreeByRole } from '../api/system'

/**
 * 后台管理布局组件
 * 包含左侧菜单栏、顶部导航栏和内容区域
 */
const router = useRouter()
const userStore = useUserStore()

/** 菜单折叠状态 */
const isCollapse = ref(false)
/** 菜单树 */
const menuTree = ref([])

/** 当前用户信息 */
const user = computed(() => userStore.user)
/** 用户显示名称 */
const displayName = computed(() => userStore.displayName)

/**
 * 加载用户菜单
 * 根据用户角色获取对应的菜单树
 */
onMounted(async () => {
  try {
    if (user.value && user.value.roleKey) {
      const res = await getMenuTreeByRole(user.value.roleKey)
      if (res.code === 200 && res.data) {
        menuTree.value = res.data
        userStore.setMenus(res.data)
      }
    }
  } catch (e) {
    console.error('获取菜单失败', e)
  }
})

/**
 * 下拉菜单命令处理
 */
function handleCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}

function handleMenuSelect(index) {
  if (!index) return
  if (index.startsWith('/screen/')) {
    window.open(index, '_blank')
    return
  }
  if (router.currentRoute.value.path !== index) {
    router.push(index)
  }
}
</script>

<style scoped>
/* 整体布局 */
.layout-container {
  height: 100vh;
  width: 100%;
}

/* 左侧菜单栏 */
.layout-aside {
  background-color: #1d2b3a;
  transition: width 0.3s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
.layout-aside :deep(.el-scrollbar) {
  flex: 1;
  overflow: hidden;
}

/* Logo区域 */
.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background-color: #162231;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}
.logo-title {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
  letter-spacing: 1px;
}

/* 菜单样式覆盖 */
.layout-aside :deep(.el-menu) {
  border-right: none;
}
.layout-aside :deep(.el-menu-item.is-active) {
  background-color: rgba(64, 158, 255, 0.15) !important;
  border-right: 3px solid #409EFF;
}
.layout-aside :deep(.el-menu-item:hover),
.layout-aside :deep(.el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.05) !important;
}

/* 右侧主区域 */
.layout-main {
  background-color: #f0f2f5;
}

/* 顶部导航栏 */
.layout-header {
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  z-index: 10;
  height: 60px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}
.collapse-btn {
  cursor: pointer;
  color: #606266;
  transition: color 0.3s;
}
.collapse-btn:hover {
  color: #409EFF;
}
.header-right {
  display: flex;
  align-items: center;
}

/* 用户信息 */
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #606266;
}
.user-name {
  font-size: 14px;
}

/* 内容区域 */
.layout-content {
  padding: 0 !important;
  overflow-y: auto;
}
</style>
