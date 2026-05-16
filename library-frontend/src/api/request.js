import axios from 'axios'
import { getToken, removeToken, removeUser } from '../utils/auth'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({ baseURL: '/api', timeout: 10000 })

request.interceptors.request.use(config => {
  const token = getToken()
  if (token) config.headers['Authorization'] = `Bearer ${token}`
  return config
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) { ElMessage.error(res.message || '请求失败'); return Promise.reject(new Error(res.message)) }
    return res
  },
  error => {
    if (error.response) {
      if (error.response.status === 401) { removeToken(); removeUser(); router.push('/login'); ElMessage.error('登录已过期') }
      else if (error.response.status === 403) ElMessage.error('无权限访问')
      else ElMessage.error(error.response.data?.message || '服务器错误')
    } else ElMessage.error('网络连接失败')
    return Promise.reject(error)
  }
)

export default request
