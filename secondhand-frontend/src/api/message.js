import request from './request'

export const getPrivateSessions = () => request.get('/message/private/sessions')
export const getPrivateMessages = (userId) => request.get(`/message/private/${userId}`)
export const sendPrivateMessage = (data) => request.post('/message/private', data)
