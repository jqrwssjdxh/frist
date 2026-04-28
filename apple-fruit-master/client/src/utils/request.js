import axios from 'axios'
import { ElMessage } from 'element-plus'
import store from '@/store'
import router from '@/router'

const instance = axios.create({
  baseURL: '/vab-mock-server',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8',
  },
})

instance.interceptors.request.use(
  (config) => {
    const token = store.state.user.accessToken
    if (token) {
      config.headers['accessToken'] = token
    }
    return config
  },
  (error) => Promise.reject(error)
)

instance.interceptors.response.use(
  (response) => {
    const { data } = response
    if (data.code === 200) {
      return data
    } else if (data.code === 402) {
      store.dispatch('user/logout')
      router.push('/login')
      ElMessage.error(data.msg || '登录已失效，请重新登录')
      return Promise.reject(data)
    } else {
      ElMessage.error(data.msg || '请求异常')
      return Promise.reject(data)
    }
  },
  (error) => {
    const msg = error?.response?.data?.msg || error.message || '网络异常'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default instance
