import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const menuCollapsed = ref(false)

  async function login(credentials) {
    const res = await loginApi(credentials)
    token.value = res.data.token
    localStorage.setItem('token', res.data.token)
    await fetchUserInfo()
  }

  async function fetchUserInfo() {
    const res = await getUserInfo()
    userInfo.value = res.data
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  function toggleMenu() {
    menuCollapsed.value = !menuCollapsed.value
  }

  return { token, userInfo, menuCollapsed, login, fetchUserInfo, logout, toggleMenu }
})
