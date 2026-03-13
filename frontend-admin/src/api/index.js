import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('admin_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  res => {
    if (res.data.code !== 200) {
      ElMessage.error(res.data.message || '请求失败')
      if (res.data.code === 401) {
        localStorage.removeItem('admin_token')
        router.push('/login')
      }
      return Promise.reject(res.data)
    }
    return res.data
  },
  err => {
    ElMessage.error(err.response?.data?.message || '网络错误')
    return Promise.reject(err)
  }
)

export const authApi = {
  login: data => api.post('/auth/login', data),
  me: () => api.get('/auth/me')
}

export const userApi = {
  list: params => api.get('/users', { params }),
  updateStatus: (id, status) => api.put(`/users/${id}/status`, null, { params: { status } })
}

export const announcementApi = {
  list: params => api.get('/announcements', { params }),
  create: data => api.post('/announcements', data),
  update: (id, data) => api.put(`/announcements/${id}`, data),
  delete: id => api.delete(`/announcements/${id}`)
}

export const faqApi = {
  listAll: () => api.get('/faqs/all'),
  create: data => api.post('/faqs', data),
  update: (id, data) => api.put(`/faqs/${id}`, data),
  delete: id => api.delete(`/faqs/${id}`)
}

export const serverApi = {
  getStatus: () => api.get('/server/status'),
  updateStatus: data => api.put('/server/status', data)
}

export const logApi = {
  list: params => api.get('/logs', { params })
}

export const feedbackApi = {
  list: params => api.get('/feedback', { params }),
  reply: (id, data) => api.put(`/feedback/${id}/reply`, data),
  delete: id => api.delete(`/feedback/${id}`)
}

export default api
