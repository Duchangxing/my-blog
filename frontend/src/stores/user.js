import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register, getUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => user.value?.username)
  const role = computed(() => user.value?.role)

  async function loginUser(credentials) {
    try {
      const response = await login(credentials)
      // 直接使用返回的 token
      const tokenStr = response
      // 保存 token
      token.value = tokenStr
      localStorage.setItem('token', tokenStr)
      
      // 解析 token 中的用户信息
      const base64Url = tokenStr.split('.')[1]
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
      const payload = JSON.parse(atob(base64))
      
      // 获取用户详细信息
      const userId = payload.id || payload.userId || payload.sub
      if (!userId) {
        throw new Error('无法从 token 中获取用户 ID')
      }
      
      const userInfo = await getUserInfo(userId)
      user.value = userInfo
      
      return userInfo
    } catch (error) {
      token.value = ''
      localStorage.removeItem('token')
      user.value = null
      throw error
    }
  }

  async function registerUser(userData) {
    try {
      const response = await register(userData)
      return response
    } catch (error) {
      if (error.response?.data?.message) {
        throw new Error(error.response.data.message)
      }
      throw error
    }
  }

  async function fetchUserInfo() {
    if (token.value) {
      try {
        // 从 token 中解析用户 ID
        const base64Url = token.value.split('.')[1]
        const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
        const payload = JSON.parse(atob(base64))
        
        const userId = payload.id || payload.userId || payload.sub
        if (!userId) {
          throw new Error('无法从 token 中获取用户 ID')
        }
        
        const userInfo = await getUserInfo(userId)
        user.value = userInfo
        return userInfo
      } catch (error) {
        console.error('Failed to fetch user info:', error)
        token.value = ''
        localStorage.removeItem('token')
        user.value = null
        throw error
      }
    }
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
  }

  return {
    token,
    user,
    isLoggedIn,
    username,
    role,
    loginUser,
    registerUser,
    fetchUserInfo,
    logout
  }
})