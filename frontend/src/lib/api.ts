
import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
})

api.interceptors.request.use((config) => {
  const accessToken = localStorage.getItem('accessToken')
  const activeBusinessId = localStorage.getItem('activeBusinessId')

  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }

  // Auth endpoints are not scoped to a business.
  if (activeBusinessId && !config.url?.startsWith('/auth/')) {
    config.headers['X-Business-Id'] = activeBusinessId
  }

  return config
})

export default api
