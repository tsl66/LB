import { defineStore } from 'pinia'
import { getToken, setToken, getUser, setUser, removeToken, removeUser } from '../utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    userInfo: getUser() || {}
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    role: (state) => state.userInfo?.role || '',
    userId: (state) => state.userInfo?.userId || '',
    name: (state) => state.userInfo?.name || ''
  },
  actions: {
    login(data) {
      this.token = data.token
      this.userInfo = { userId: data.userId, name: data.name, role: data.role }
      setToken(data.token)
      setUser(this.userInfo)
    },
    logout() {
      this.token = ''
      this.userInfo = {}
      removeToken()
      removeUser()
    }
  }
})
