import request from './request'

export const getDashboard = () => request.get('/admin/dashboard')
export const getUserPage = (params) => request.get('/admin/user/page', { params })
export const changeUserStatus = (id, status) => request.put(`/admin/user/${id}/status`, { status })
export const getAuditPage = (params) => request.get('/admin/product/audit/page', { params })
export const auditProduct = (id, data) => request.put(`/admin/product/${id}/audit`, data)
export const offShelfAdmin = (id) => request.put(`/admin/product/${id}/off-shelf`)
