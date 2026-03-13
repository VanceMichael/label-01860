import axios from 'axios'

const api = axios.create({ baseURL: '/api', timeout: 10000 })

api.interceptors.request.use(config => {
  const token = localStorage.getItem('mc_token') || sessionStorage.getItem('mc_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  res => res.data.code === 200 ? res.data : Promise.reject(res.data),
  err => Promise.reject(err)
)

export const authApi = {
  login: data => api.post('/auth/login', data),
  register: data => api.post('/auth/register', data),
  sendEmailCode: email => api.post('/auth/send-email-code', null, { params: { email } }),
  forgotPassword: email => api.post('/auth/forgot-password', null, { params: { email } }),
  resetPassword: data => api.post('/auth/reset-password', data),
  me: () => api.get('/auth/me')
}

export const publicApi = {
  getServerStatus: () => api.get('/server/status'),
  getAnnouncements: params => api.get('/announcements', { params }),
  getFaqs: params => api.get('/faqs', { params }),
  getRanking: params => api.get('/players/ranking', { params }),
  getPlayerStats: () => api.get('/players/stats'),
  getPublicFeedbacks: limit => api.get('/feedback/public', { params: { limit } })
}

export const feedbackApi = {
  create: data => api.post('/feedback', data),
  getMyFeedbacks: params => api.get('/feedback/my', { params })
}

export default api
