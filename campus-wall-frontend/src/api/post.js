import request from './request.js'

export const publishPost = (data) => request.post('/api/posts/publish', data)
export const getLatestPosts = () => request.get('/api/posts/latest')
export const getHottestPosts = () => request.get('/api/posts/hottest')
export const getMyPosts = () => request.get('/api/posts/my-posts')
export const getMyFavorites = () => request.get('/api/posts/my-favorites')
export const toggleFavorite = (postId) =>
  request.post(`/api/posts/${postId}/favorite`)
export const isFavorited = (postId) =>
  request.get(`/api/posts/${postId}/favorite`)
export const getPostDetail = (id) =>
  request.get(`/api/posts/${id}`)
export const deletePost = (id) =>
  request.delete(`/api/posts/${id}`)
