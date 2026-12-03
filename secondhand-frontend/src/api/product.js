import request from './request'

// 公开分页列表
export const getProductPage = (params) => request.get('/product/page', { params })
export const getProductDetail = (id) => request.get(`/product/${id}`)
export const publishProduct = (data) => request.post('/product', data)
export const updateProduct = (id, data) => request.put(`/product/${id}`, data)
export const offShelfProduct = (id) => request.put(`/product/${id}/off-shelf`)
export const deleteProduct = (id) => request.delete(`/product/${id}`)
export const myProducts = (params) => request.get('/product/my', { params })
export const sellerProducts = (sellerId, params) => request.get(`/product/seller/${sellerId}`, { params })

// 收藏
export const toggleFavorite = (id) => request.post(`/product/${id}/favorite`)
export const myFavorites = (params) => request.get('/product/favorite/my', { params })

// 商品留言
export const getProductMessages = (productId) => request.get(`/message/product/${productId}`)
export const postProductMessage = (data) => request.post('/message/product', data)
