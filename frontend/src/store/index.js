import { defineStore } from 'pinia'

/**
 * 用户状态管理Store
 * 管理用户登录信息、令牌、菜单权限等全局状态
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    /** 用户信息 */
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    /** JWT令牌 */
    token: localStorage.getItem('token') || '',
    /** 用户菜单列表 */
    menus: JSON.parse(localStorage.getItem('menus') || '[]')
  }),

  getters: {
    /** 是否已登录 */
    isLoggedIn: (state) => !!state.token,
    /** 当前用户角色标识 */
    roleKey: (state) => state.user?.roleKey || '',
    /** 当前用户所属高校ID */
    universityId: (state) => state.user?.universityId || null,
    /** 用户显示名称 */
    displayName: (state) => state.user?.realName || state.user?.username || '未知用户'
  },

  actions: {
    /**
     * 设置登录信息
     * 将token和用户信息存入localStorage
     */
    setLogin(token, user) {
      this.token = token
      this.user = user
      localStorage.setItem('token', token)
      localStorage.setItem('user', JSON.stringify(user))
    },

    /**
     * 设置菜单列表
     */
    setMenus(menus) {
      this.menus = menus
      localStorage.setItem('menus', JSON.stringify(menus))
    },

    /**
     * 退出登录
     * 清除所有本地存储的登录状态
     */
    logout() {
      this.token = ''
      this.user = null
      this.menus = []
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      localStorage.removeItem('menus')
    }
  }
})
