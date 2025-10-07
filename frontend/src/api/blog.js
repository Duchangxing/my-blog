import api from './index'

export function getPosts(params, signal) {
  return api.get('/posts', { 
    params,
    signal 
  }).then(data => {
    // 确保返回统一的数据格式
    if (Array.isArray(data)) {
      return {
        content: data,
        totalElements: data.length
      }
    }
    return data
  })
}

export function getPost(id) {
  return api.get(`/posts/${id}`)
}

export function createPost(data) {
  return api.post('/posts', data)
}

export function updatePost(id, data) {
  return api.put(`/posts/${id}`, data)
}

export function deletePost(id) {
  return api.delete(`/posts/${id}`)
}

export function likePost(id) {
  return api.post(`/posts/${id}/like`)
}

export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return api.post('/images/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}