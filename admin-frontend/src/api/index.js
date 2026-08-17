import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { useAuthStore } from '../stores/auth'

const http = axios.create({
  baseURL: '/api/admin',
  timeout: 15000
})

// 请求拦截器
http.interceptors.request.use(config => {
  const authStore = useAuthStore()
  if (authStore.token) {
    config.headers.Authorization = authStore.token
  }
  return config
})

// 响应拦截器
http.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      const authStore = useAuthStore()
      authStore.clearAuth()
      router.push('/login')
      ElMessage.error('登录已过期，请重新登录')
    } else {
      ElMessage.error(error.response?.data?.message || '请求失败')
    }
    return Promise.reject(error)
  }
)

// ============ 登录 ============
export function login(username, password) {
  return http.post('/login', { username, password })
}

export function logout() {
  return http.post('/logout')
}

// ============ 仪表盘 ============
export function getDashboard() {
  return http.get('/dashboard')
}

// ============ 用户管理 ============
export function getUsers(params) {
  return http.get('/users', { params })
}

export function updateUserStatus(id, status) {
  return http.put(`/users/${id}/status`, { status })
}

export function updateUserBalance(id, balance) {
  return http.put(`/users/${id}/balance`, { balance })
}

// ============ 服务管理 ============
export function getServices(params) {
  return http.get('/services', { params })
}

export function createService(data) {
  return http.post('/services', data)
}

export function updateService(id, data) {
  return http.put(`/services/${id}`, data)
}

export function updateServiceStatus(id, status) {
  return http.put(`/services/${id}/status`, { status })
}

export function deleteService(id) {
  return http.delete(`/services/${id}`)
}

export function deleteBatchServices(ids) {
  return http.post('/services/batch-delete', { ids })
}

// 上传服务图片
export function uploadServiceImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return http.post('/upload/service-image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// ============ 支付设置 ============
export function getPayConfig() {
  return http.get('/pay-config')
}

export function savePayConfig(data) {
  return http.put('/pay-config', data)
}

// ============ 订单管理 ============
export function getOrders(params) {
  return http.get('/orders', { params })
}

export function getOrderDetail(id) {
  return http.get(`/orders/${id}`)
}

export default http
