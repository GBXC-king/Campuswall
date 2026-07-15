import request from './request.js'

export const register = (account, password) =>
  request.post('/api/auth/register', { account, password })

export const login = (account, password) =>
  request.post('/api/auth/login', { account, password })
