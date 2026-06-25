import { apiClient } from '../api/axiosClient'

export const expenseService = {
  async list({ category, keyword, startDate, endDate } = {}) {
    const params = {}
    if (category) params.category = category
    if (keyword) params.keyword = keyword
    if (startDate) params.startDate = startDate
    if (endDate) params.endDate = endDate
    const { data } = await apiClient.get('/expenses', { params })
    return data
  },

  async getById(expenseId) {
    const { data } = await apiClient.get(`/expenses/${expenseId}`)
    return data
  },

  async create(expense) {
    const { data } = await apiClient.post('/expenses', expense)
    return data
  },

  async update(expenseId, expense) {
    const { data } = await apiClient.put(`/expenses/${expenseId}`, expense)
    return data
  },

  async remove(expenseId) {
    await apiClient.delete(`/expenses/${expenseId}`)
  },

  async search(keyword) {
    const { data } = await apiClient.get('/expenses/search', { params: { keyword } })
    return data
  },

  async categorySummary() {
    const { data } = await apiClient.get('/expenses/category-summary')
    return data
  },

  async monthlySummary(year, month) {
    const { data } = await apiClient.get('/expenses/monthly-summary', { params: { year, month } })
    return data
  },

  async dashboard() {
    const { data } = await apiClient.get('/expenses/dashboard')
    return data
  },
}
