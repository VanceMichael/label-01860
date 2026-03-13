import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authApi } from '../api'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('admin_token') || '')

  async function login(form) {
    const res = await authApi.login(form)
    token.value = res.data.token
    user.value = res.data.user
    localStorage.setItem('admin_token', res.data.token)
    return res
  }

  async function fetchUser() {
    const res = await authApi.me()
    user.value = res.data
    return res.data
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('admin_token')
  }

  return { user, token, login, fetchUser, logout }
})
