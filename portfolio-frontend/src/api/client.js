import axios from 'axios'

/**
 * Axios instance pre-configured for the Spring Boot API.
 * Laravel equivalent: Http::baseUrl(config('app.api_url'))
 *
 * Using '/api' as baseURL so Vite's proxy forwards it to localhost:8088 in dev.
 * In production, this hits https://api.phannaty.com/api directly.
 */
const client = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' },
})

// Request interceptor — attach JWT token to every request automatically
// Laravel equivalent: Http::withToken(session('token'))
client.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Response interceptor — redirect to login on 401
client.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default client
