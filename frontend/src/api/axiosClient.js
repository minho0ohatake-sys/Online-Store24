import axios from 'axios'
import {
  AUTH_UNAUTHORIZED_EVENT,
  clearAuthStorage,
  getToken,
} from '../utils/storage.js'

// Base URL lấy từ frontend/.env (VITE_API_URL), mặc định backend local
const axiosClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Gắn Bearer token vào mọi request nếu đã đăng nhập
axiosClient.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Nếu backend trả 401 (token hết hạn/bị thu hồi): xóa phiên và báo cho AuthContext
axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      clearAuthStorage()
      window.dispatchEvent(new Event(AUTH_UNAUTHORIZED_EVENT))
    }
    return Promise.reject(error)
  },
)

export default axiosClient
