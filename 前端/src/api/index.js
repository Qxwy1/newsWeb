import axios from 'axios'
import router from '@/router'

const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：携带 token
http.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = token
  }
  return config
})

// 响应拦截器：401 跳转登录
http.interceptors.response.use(
  res => res,
  err => {
    if (err.response && err.response.status === 401) {
      localStorage.removeItem('token')
      router.push('/login')
    }
    return Promise.reject(err)
  }
)

// ============ 用户 ============
export const login = (email, password) =>
  http.post('/user/login', null, { params: { email, password } })

export const registry = (data) =>
  http.post('/user/registry', data)

export const getMailNumber = (email) =>
  http.get('/user/number', { params: { email } })

export const getUserInfo = (email) =>
  http.get(`/user/${email}`)

export const updateUser = (data) =>
  http.put('/user', data)

// ============ 新闻 ============
export const getNewsNoLogin = (page = 1, pageSize = 10) =>
  http.get('/news/noLogin', { params: { page, pageSize } })

export const getNewsWithLike = (page = 1, pageSize = 10) =>
  http.get('/news', { params: { page, pageSize } })

export const getNewsById = (id) =>
  http.get(`/news/${id}`)

export const createNews = (data) =>
  http.post('/news', data)

export const getUserNews = () =>
  http.get('/news/user')

export const deleteNews = (id) =>
  http.delete(`/news/${id}`)

export const updateNews = (id, data) =>
  http.put(`/news/${id}`, data)

export const searchNews = (title, page = 1, pageSize = 10) =>
  http.get(`/news/search/${title}`, { params: { page, pageSize } })

// ============ 点赞 ============
export const toggleLike = (newsId) =>
  http.post('/like', { newsId })

// ============ 评论 ============
export const addComment = (data) =>
  http.post('/comment', data)

export const getComments = (newsId) =>
  http.get(`/comment/${newsId}`)

export const deleteComment = (commentId) =>
  http.delete(`/comment/${commentId}`)

// ============ 图片上传 ============
export const uploadImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return http.post('/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// ============ 用户查找 ============
export const getUserById = (id) =>
  http.get(`/user/id/${id}`)

// ============ 好友 ============
export const sendFriendRequest = (receiverId) =>
  http.post('/friend/request', { receiverId })

export const getReceivedRequests = () =>
  http.get('/friend/requests/received')

export const getSentRequests = () =>
  http.get('/friend/requests/sent')

export const acceptFriendRequest = (id) =>
  http.put(`/friend/request/${id}/accept`)

export const rejectFriendRequest = (id) =>
  http.put(`/friend/request/${id}/reject`)

export const getFriendsList = () =>
  http.get('/friend/list')

export const deleteFriend = (friendId) =>
  http.delete(`/friend/${friendId}`)

// ============ 私信 ============
export const sendMessage = (data) =>
  http.post('/chat/send', data)

export const getMessages = (friendId) =>
  http.get(`/chat/${friendId}`)

export const getMessagesBefore = (friendId, beforeId) =>
  http.get(`/chat/${friendId}/before/${beforeId}`)

