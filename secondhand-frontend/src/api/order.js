import request from './request'

export const createOrder = (data) => request.post('/order', data)
export const myBuyOrders = (params) => request.get('/order/my/buy', { params })
export const mySellOrders = (params) => request.get('/order/my/sell', { params })
export const getOrderDetail = (id) => request.get(`/order/${id}`)
export const payOrder = (id) => request.put(`/order/${id}/pay`)
export const confirmOrder = (id) => request.put(`/order/${id}/confirm`)
export const cancelOrder = (id) => request.put(`/order/${id}/cancel`)
