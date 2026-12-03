import request from './request'

export const register = (data) => request.post('/auth/register', data)
export const login = (data) => request.post('/auth/login', data)
export const logout = () => request.post('/auth/logout')
export const getMe = () => request.get('/auth/me')
export const updateProfile = (data) => request.put('/auth/profile', data)
export const updatePassword = (data) => request.put('/auth/password', data)

export function uploadImage(file) {
  const form = new FormData()
  form.append('file', file)
  return request.post('/auth/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
