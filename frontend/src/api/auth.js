import api from './index'

export function login(data) {
  return api.post('/auth/login', data)
}

export function register(data) {
  return api.post('/auth/register', data)
}

// 获取用户信息
export function getUserInfo(userId) {
  return api.get(`/auth/${userId}`)
}

// 更新用户信息
export function updateUserInfo(data) {
  return api.put(`/auth/profile`, data)
}

// 更新密码
export function changePassword(data) {
  return api.put('/auth/password', data)
}

// 删除当前用户
export function deleteCurrentUser(userId) {
  return api.delete(`/auth/${userId}`)
}

// 更新头像
export function updateAvatar(data) {
  return api.post('/auth/avatar', data, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}