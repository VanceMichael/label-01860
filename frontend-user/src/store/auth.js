import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authApi } from '../api'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('mc_token') || sessionStorage.getItem('mc_token') || '')

  async function login(form) {
    const res = await authApi.login(form)
    token.value = res.data.token
    user.value = res.data.user
    if (form.rememberMe) {
      localStorage.setItem('mc_token', res.data.token)
      sessionStorage.removeItem('mc_token')
    } else {
      sessionStorage.setItem('mc_token', res.data.token)
      localStorage.removeItem('mc_token')
    }
    return res
  }

  async function register(form) {
    const res = await authApi.register(form)
    token.value = res.data.token
    user.value = res.data.user
    sessionStorage.setItem('mc_token', res.data.token)
    return res
  }

  async function fetchUser() {
    if (!token.value) return
    const res = await authApi.me()
    user.value = res.data
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('mc_token')
    sessionStorage.removeItem('mc_token')
  }

  return { user, token, login, register, fetchUser, logout }
})
