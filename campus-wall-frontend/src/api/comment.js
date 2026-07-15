import request from './request.js'

export const getComments = (postId) => request.get(`/api/comments/post/${postId}`)
export const publishComment = (data) => request.post('/api/comments/add', data)
