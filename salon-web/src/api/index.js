import http from './http'

/* ---------------- 认证 ---------------- */
export const login = (data) => http.post('/auth/login', data)
export const register = (data) => http.post('/auth/register', data)

/* ---------------- 发型师 ---------------- */
export const getStylists = (params) => http.get('/stylists', { params })
export const getStylist = (id) => http.get(`/stylists/${id}`)

/* ---------------- 服务 ---------------- */
export const getCategories = () => http.get('/services/categories')
export const getServices = (params) => http.get('/services', { params })
export const getService = (id) => http.get(`/services/${id}`)

/* ---------------- 作品 ---------------- */
export const getPortfolios = (params) => http.get('/portfolios', { params })
export const getPortfolio = (id) => http.get(`/portfolios/${id}`)
export const likePortfolio = (id) => http.post(`/portfolios/${id}/like`)
export const createPortfolio = (data) => http.post('/my/portfolios', data)
export const getMyPortfolios = (params) => http.get('/my/portfolios', { params })
export const updatePortfolio = (id, data) => http.put(`/my/portfolios/${id}`, data)
export const deletePortfolio = (id) => http.delete(`/my/portfolios/${id}`)
export const uploadImage = (file) => {
  const form = new FormData()
  form.append('file', file)
  return http.post('/upload/image', form, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/* ---------------- 评价 ---------------- */
export const getReviewsByStylist = (stylistId, params) =>
  http.get(`/reviews/stylist/${stylistId}`, { params })
export const getMyReviews = (params) => http.get('/reviews/my', { params })
export const submitReview = (data) => http.post('/reviews', data)
export const replyReview = (id, reply) => http.put(`/reviews/${id}/reply`, { reply })

/* ---------------- 预约 ---------------- */
export const createAppointment = (data) => http.post('/appointments', data)
export const payAppointment = (id) => http.put(`/appointments/${id}/pay`)
export const cancelAppointment = (id, reason) =>
  http.put(`/appointments/${id}/cancel`, null, { params: { reason } })
export const confirmAppointment = (id) => http.put(`/appointments/${id}/confirm`)
export const completeAppointment = (id) => http.put(`/appointments/${id}/complete`)
export const getMyAppointments = (params) => http.get('/appointments/my', { params })
export const getStylistAppointments = (params) => http.get('/appointments/stylist', { params })
export const getAppointment = (id) => http.get(`/appointments/${id}`)

/* ---------------- 管理员后台 ---------------- */
export const getAdminStats = () => http.get('/admin/stats')
export const getStylistRank = (topN = 10) => http.get('/admin/stylist-rank', { params: { topN } })
export const getAllAppointments = (status) =>
  http.get('/admin/appointments', { params: status != null ? { status } : {} })
export const getAllUsers = () => http.get('/admin/users')
export const deleteAdminUser = (id) => http.delete(`/admin/users/${id}`)
export const getAllReviews = () => http.get('/admin/reviews')
export const deleteReview = (id) => http.delete(`/admin/reviews/${id}`)
export const getAdminPortfolios = (params) => http.get('/admin/portfolios', { params })
export const deleteAdminPortfolio = (id) => http.delete(`/admin/portfolios/${id}`)

/* ---------------- 排期 ---------------- */
export const getSchedules = (stylistId, date) =>
  http.get('/schedules', { params: { stylistId, date } })

/* ---------------- 推荐 ---------------- */
export const recommendStylists = (limit = 8) =>
  http.get('/recommend/stylists', { params: { limit } })
export const recommendPortfolios = (limit = 8) =>
  http.get('/recommend/portfolios', { params: { limit } })
export const getHot = () => http.get('/recommend/hot')

/* ---------------- 搜索（依赖 Elasticsearch） ---------------- */
export const searchAll = (keyword) => http.get('/search', { params: { keyword } })
