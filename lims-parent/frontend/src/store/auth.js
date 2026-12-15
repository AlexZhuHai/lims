import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { loginApi, logoutApi, getUserInfoApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const menus = ref(JSON.parse(localStorage.getItem('menus') || '[]'))
  const permissions = ref(JSON.parse(localStorage.getItem('permissions') || '[]'))

  const isLoggedIn = computed(() => !!token.value)

  async function login(username, password) {
    const res = await loginApi(username, password)
    token.value = res.data.token
    user.value = res.data.user
    menus.value = res.data.menus || []
    permissions.value = res.data.permissions || []

    localStorage.setItem('token', token.value)
    localStorage.setItem('user', JSON.stringify(user.value))
    localStorage.setItem('menus', JSON.stringify(menus.value))
    localStorage.setItem('permissions', JSON.stringify(permissions.value))

    return res.data
  }

  async function logout() {
    try {
      await logoutApi()
    } catch (e) {
      // ignore
    }
    resetState()
  }

  async function fetchUserInfo() {
    const res = await getUserInfoApi()
    user.value = res.data.user
    menus.value = res.data.menus || []
    permissions.value = res.data.permissions || []

    localStorage.setItem('user', JSON.stringify(user.value))
    localStorage.setItem('menus', JSON.stringify(menus.value))
    localStorage.setItem('permissions', JSON.stringify(permissions.value))
  }

  function hasPermission(perm) {
    return permissions.value.includes(perm) || permissions.value.includes('admin')
  }

  function resetState() {
    token.value = ''
    user.value = null
    menus.value = []
    permissions.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    localStorage.removeItem('menus')
    localStorage.removeItem('permissions')
  }

  return {
    token,
    user,
    menus,
    permissions,
    isLoggedIn,
    login,
    logout,
    fetchUserInfo,
    hasPermission,
    resetState,
  }
})