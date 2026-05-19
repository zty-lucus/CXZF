import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getProfile } from '@/api/modules/auth'
import type { LoginForm, RegisterForm, TokenVO } from '@/api/modules/auth'
import router from '@/router'

export interface UserInfo extends TokenVO {
  avatar?: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)
  const isAdmin = computed(() => userInfo.value?.role === 'admin')

  // 页面刷新时，如果有 token 则自动恢复用户信息
  if (token.value) {
    getProfile().then(res => {
      const profile = res.data || res
      userInfo.value = {
        accessToken: token.value,
        tokenType: 'Bearer',
        expiresIn: 0,
        userId: profile.id,
        username: profile.username,
        nickname: profile.nickname,
        avatar: profile.avatar,
        role: profile.role || 'user',
      }
    }).catch(() => {
      // token 失效则清除
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
    })
  }

  async function login(loginForm: LoginForm) {
    const res = await loginApi(loginForm)
    const data = res.data
    token.value = data.accessToken
    userInfo.value = data
    localStorage.setItem('token', data.accessToken)
    // fetch profile to get avatar
    try {
      const profileRes = await getProfile()
      const profile = profileRes.data || profileRes
      if (profile.avatar) {
        userInfo.value = { ...userInfo.value, avatar: profile.avatar }
      }
    } catch (_) {
      // avatar fetch failure is non-critical
    }
    router.push('/')
  }

  async function register(registerForm: RegisterForm) {
    await registerApi(registerForm)
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    router.push('/login')
  }

  return { token, userInfo, isAdmin, login, register, logout }
})
