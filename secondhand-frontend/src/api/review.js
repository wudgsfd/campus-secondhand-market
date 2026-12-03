import request from './request'

export const submitReview = (data) => request.post('/review', data)
export const getUserReviews = (userId, params) => request.get(`/review/user/${userId}`, { params })
