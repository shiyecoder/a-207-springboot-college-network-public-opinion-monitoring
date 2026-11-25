<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <div class="logo-icon">
          <el-icon :size="40"><DataAnalysis /></el-icon>
        </div>
        <h1 class="login-title">高校网络舆情监控与情感分析系统</h1>
        <h2 class="login-subtitle">与情感分析系统</h2>
      </div>

      <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" size="large" @keyup.enter="handleLogin" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password clearable />
        </el-form-item>
        <el-form-item>
          <div class="form-options">
            <el-checkbox v-model="rememberMe" class="remember-checkbox">记住我</el-checkbox>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <p>&copy; 2026 高校网络舆情监控与情感分析系统 · 智慧校园建设</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store'
import { login } from '../api/auth'
import { getMenuTreeByRole } from '../api/system'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

/**
 * 登录页面
 * 用户通过输入用户名和密码登录系统
 * 登录成功后根据角色跳转到对应的首页
 */
const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

/** 登录表单数据 */
const loginForm = ref({
  username: '',
  password: ''
})

/** 表单验证规则 */
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

/** 初始化：从本地存储恢复记住的账号 */
onMounted(() => {
  const saved = localStorage.getItem('rememberedUser')
  if (saved) {
    const { username, password } = JSON.parse(saved)
    loginForm.value.username = username
    loginForm.value.password = password
    rememberMe.value = true
  }
})

/**
 * 处理登录
 * 验证表单 → 调用登录接口 → 获取菜单 → 跳转首页
 */
async function handleLogin() {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(loginForm.value)
      if (res.code === 200) {
        const { token, user } = res.data
        userStore.setLogin(token, user)

        // 记住密码
        if (rememberMe.value) {
          localStorage.setItem('rememberedUser', JSON.stringify(loginForm.value))
        } else {
          localStorage.removeItem('rememberedUser')
        }

        // 加载用户菜单
        try {
          if (user.roleKey) {
            const menuRes = await getMenuTreeByRole(user.roleKey)
            if (menuRes.code === 200 && menuRes.data) {
              userStore.setMenus(menuRes.data)
            }
          }
        } catch (e) {
          console.warn('加载菜单失败', e)
        }

        ElMessage.success('登录成功')

        // 根据角色跳转到对应首页
        const roleKey = user.roleKey
        if (roleKey === 'admin') {
          router.push('/admin/dashboard')
        } else if (roleKey === 'analyst') {
          router.push('/analyst/opinion/list')
        } else if (roleKey === 'supervisor') {
          router.push('/supervisor/dashboard')
        } else {
          router.push('/home')
        }
      } else {
        ElMessage.error(res.message || '登录失败')
      }
    } catch (e) {
      ElMessage.error('网络异常，请稍后重试')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-image: url('../../assets/login-bg.png');
  background-color: #0f172a;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(15, 23, 42, 0.6);
  z-index: 1;
}

.login-box {
  position: relative;
  z-index: 2;
  width: 420px;
  padding: 40px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 72px;
  height: 72px;
  border-radius: 16px;
  background: linear-gradient(135deg, #3b82f6, #06b6d4);
  color: white;
  margin-bottom: 16px;
  box-shadow: 0 10px 25px -5px rgba(59, 130, 246, 0.5);
}

.login-title {
  font-size: 24px;
  font-weight: 700;
  color: #ffffff;
  margin: 0 0 8px 0;
  letter-spacing: 2px;
}

.login-subtitle {
  font-size: 16px;
  font-weight: 400;
  color: #94a3b8;
  margin: 0;
  letter-spacing: 1px;
}

.login-form {
  margin-top: 20px;
}

:deep(.el-input__wrapper) {
  background-color: rgba(255, 255, 255, 0.05) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  box-shadow: none !important;
  border-radius: 8px;
  height: 48px;
}

:deep(.el-input__wrapper.is-focus) {
  border-color: #3b82f6 !important;
  background-color: rgba(255, 255, 255, 0.1) !important;
}

:deep(.el-input__inner) {
  color: #ffffff !important;
}

:deep(.el-input__inner::placeholder) {
  color: #64748b !important;
}

.form-options {
  display: flex;
  justify-content: space-between;
  width: 100%;
}

.remember-checkbox {
  color: #cbd5e1;
}

:deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #3b82f6;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  border: none;
  border-radius: 8px;
  margin-top: 10px;
  transition: all 0.3s ease;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 20px -10px rgba(59, 130, 246, 0.7);
}

.login-footer {
  margin-top: 30px;
  text-align: center;
  color: #64748b;
  font-size: 12px;
}
</style>
