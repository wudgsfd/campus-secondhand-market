import request from './request'

export const getNoticeList = () => request.get('/notice/list')
export const getNoticePage = (params) => request.get('/notice/page', { params })
export const createNotice = (data) => request.post('/notice', data)
export const updateNotice = (data) => request.put('/notice', data)
export const deleteNotice = (id) => request.delete(`/notice/${id}`)
