import { login as loginApi, getUserInfo as getUserInfoApi } from '@/api/user'

const state = () => ({
  accessToken: localStorage.getItem('accessToken') || '',
  userInfo: null,
})

const getters = {
  accessToken: (state) => state.accessToken,
  userInfo: (state) => state.userInfo,
  isLoggedIn: (state) => !!state.accessToken,
}

const mutations = {
  setAccessToken(state, token) {
    state.accessToken = token
    localStorage.setItem('accessToken', token)
  },
  setUserInfo(state, info) {
    state.userInfo = info
  },
  clearAuth(state) {
    state.accessToken = ''
    state.userInfo = null
    localStorage.removeItem('accessToken')
  },
}

const actions = {
  async login({ commit }, loginForm) {
    const { data } = await loginApi(loginForm)
    const token = data.accessToken
    if (token) {
      commit('setAccessToken', token)
      return token
    } else {
      throw new Error('登录接口异常')
    }
  },
  async getUserInfo({ commit, state }) {
    if (!state.accessToken) return null
    const { data } = await getUserInfoApi(state.accessToken)
    if (data) {
      commit('setUserInfo', data)
      return data
    }
    return null
  },
  logout({ commit }) {
    commit('clearAuth')
  },
}

export default { namespaced: true, state, getters, mutations, actions }
