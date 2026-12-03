import request from './request'

export const getCategoryList = () => request.get('/category/list')
export const getCategoryPage = (params) => request.get('/category/page', { params })
export const createCategory = (data) => request.post('/category', data)
export const updateCategory = (data) => request.put('/category', data)
export const deleteCategory = (id) => request.delete(`/category/${id}`)
