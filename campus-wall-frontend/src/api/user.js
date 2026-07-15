import request from './request.js'

export const getUserInfo = () => request.get('/api/user/info')

export const updateNickname = (nickname) => {
  const formData = new FormData()
  formData.append('nickname', nickname)
  return request.post('/api/user/update', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
