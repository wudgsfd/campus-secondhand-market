import request from './request'

export const submitReport = (data) => request.post('/report', data)
export const getReportPage = (params) => request.get('/report/page', { params })
export const handleReport = (id, data) => request.put(`/report/${id}/handle`, data)
