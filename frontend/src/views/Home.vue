<template>
  <!-- 首页 - 根据用户角色自动重定向 -->
  <div class="home-page">
    <el-result icon="info" title="欢迎使用基于SpringBoot的高校网络舆情监控与情感分析系统" sub-title="系统正在为您加载，请稍候...">
      <template #extra>
        <el-button type="primary" @click="redirectByRole">进入系统</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store'

/**
 * 首页组件
 * 根据用户角色自动跳转到对应的功能首页
 */
const router = useRouter()
const userStore = useUserStore()

function redirectByRole() {
  const roleKey = userStore.roleKey
  if (roleKey === 'admin') {
    router.replace('/admin/dashboard')
  } else if (roleKey === 'analyst') {
    router.replace('/analyst/opinion/list')
  } else if (roleKey === 'supervisor') {
    router.replace('/supervisor/opinion/monitor')
  }
}

onMounted(() => {
  redirectByRole()
})
</script>

<style scoped>
.home-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}
</style>
