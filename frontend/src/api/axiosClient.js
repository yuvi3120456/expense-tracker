import axios from 'axios'

const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

export const apiClient = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
})

// Attach the stored JWT to every outgoing request, if present.
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('expense_tracker_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Centralized response handling: unwrap the backend's ErrorResponse shape
// into a plain message string, and force a logout on 401 (expired/invalid token)
// so the UI never sits in a half-authenticated state.
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status
    const backendMessage = error.response?.data?.message

    if (status === 401) {
      localStorage.removeItem('expense_tracker_token')
      localStorage.removeItem('expense_tracker_user')
      // Full reload (not just react-router navigate) guarantees every bit of
      // in-memory auth state is wiped, since a stale token usually means
      // something is already inconsistent.
      if (!window.location.pathname.startsWith('/login')) {
        window.location.href = '/login?sessionExpired=1'
      }
    }

    const message =
      backendMessage ||
      (status ? `Request failed (HTTP ${status})` : 'Network error - is the backend running?')

    return Promise.reject({ status, message, validationErrors: error.response?.data?.validationErrors })
  }
)
