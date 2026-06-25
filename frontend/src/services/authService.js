import { apiClient } from '../api/axiosClient'

export const authService = {
  async register({ fullName, email, password }) {
    const { data } = await apiClient.post('/auth/register', { fullName, email, password })
    return data // AuthResponse: { token, tokenType, user }
  },

  async login({ email, password }) {
    const { data } = await apiClient.post('/auth/login', { email, password })
    return data
  },
}
