import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as authApi from '../api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('admin_userInfo') || 'null'))

  const isLoggedIn = ref(!!token.value)

  async function login(loginData) {
    const res = await authApi.login(loginData)
    token.value = res.data.token
    userInfo.value = res.data
    isLoggedIn.value = true
    localStorage.setItem('admin_token', res.data.token)
    localStorage.setItem('admin_userInfo', JSON.stringify(res.data))
    return res
  }

  async function fetchUserInfo() {
    const res = await authApi.getUserInfo()
    userInfo.value = res.data
    localStorage.setItem('admin_userInfo', JSON.stringify(res.data))
    return res
  }

  async function logout() {
    try {
      await authApi.logout()
    } finally {
      token.value = ''
      userInfo.value = null
      isLoggedIn.value = false
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_userInfo')
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    login,
    fetchUserInfo,
    logout
  }
})