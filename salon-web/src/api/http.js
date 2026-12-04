import axios from 'axios'
import { useAuthStore } from '@/stores/auth'

export const API_BASE = import.meta.env.VITE_API_BASE || ''
export const API_PREFIX = '/api'

const http = axios.create({
  baseURL: API_BASE + API_PREFIX,
  timeout: 15000
})

http.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

http.interceptors.response.use(
  (res) => {
    const body = res.data
    if (body && typeof body.code !== 'undefined') {
      if (body.code === 200) return body.data
      const err = new Error(body.msg || '请求失败')
      err.code = body.code
      if (body.code === 401) {
        useAuthStore().clear()
        if (location.hash !== '#/login') {
          location.hash = '#/login'
        }
      }
      return Promise.reject(err)
    }
    return body
  },
  (error) => {
    const msg =
      error.response?.data?.msg ||
      (error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : '网络异常，请检查后端服务是否已启动')
    const err = new Error(msg)
    err.code = error.response?.status
    return Promise.reject(err)
  }
)

/** 拼接后端静态图片地址，例如 /images/stylist/kevin.jpg */
export function assetUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `${API_BASE}${API_PREFIX}${path}`
}

export default http
