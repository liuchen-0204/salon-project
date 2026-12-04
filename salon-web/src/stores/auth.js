import { defineStore } from 'pinia'
import * as api from '@/api'

const STORAGE_KEY = 'salon_user'

function readStorage() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || 'null')
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => {
    const saved = readStorage()
    return {
      token: saved?.token || '',
      user: saved ? { ...saved, token: undefined } : null
    }
  },
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    nickname: (state) => state.user?.nickname || state.user?.username || '顾客',
    isStylist: (state) => state.user?.role === 1
  },
  actions: {
    async login(form) {
      const data = await api.login(form)
      this.token = data.token
      this.user = {
        userId: data.userId,
        username: data.username,
        nickname: data.nickname,
        avatar: data.avatar,
        role: data.role
      }
      localStorage.setItem(STORAGE_KEY, JSON.stringify({ ...this.user, token: this.token }))
      return data
    },
    async register(form) {
      await api.register(form)
      return this.login({ username: form.username, password: form.password })
    },
    clear() {
      this.token = ''
      this.user = null
      localStorage.removeItem(STORAGE_KEY)
    }
  }
})
