import { defineStore } from 'pinia'

const TOKEN_KEY = 'secondhand_token'
const USER_KEY = 'secondhand_user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  }),
  getters: {
    isLogin: (s) => !!s.token,
    role: (s) => (s.user ? s.user.role : ''),
    isAdmin: (s) => (s.user ? s.user.role === 'ADMIN' : false),
    nickname: (s) => (s.user ? s.user.nickname : ''),
    avatar: (s) => (s.user ? s.user.avatar : '')
  },
  actions: {
    setLogin(token, user) {
      this.token = token
      this.user = user
      localStorage.setItem(TOKEN_KEY, token)
      localStorage.setItem(USER_KEY, JSON.stringify(user))
    },
    setUser(user) {
      this.user = user
      localStorage.setItem(USER_KEY, JSON.stringify(user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  }
})
