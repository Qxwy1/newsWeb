import axios from 'axios'

// 使用代理路径
const api = axios.create({
    baseURL: '/api',
    timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = token
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// 响应拦截器
api.interceptors.response.use(
    response => {
        const res = response.data
        if (res.code === 200) {
            return res
        } else {
            return Promise.reject(new Error(res.msg || '请求失败'))
        }
    },
    error => {
        return Promise.reject(error)
    }
)

export const userAPI = {
    login: (email, password) => api.post('/user/login', null, {
        params: { email, password }
    }),
    register: (data) => api.post('/user/registry', data),
    getProfile: (email) => api.get(`/user/${email}`),
    updateProfile: (data) => api.put('/user', data),
    getMailNumber: (email) => api.get('/user/number', { params: { email } })
}

export const newsAPI = {
    // 修改 getAll 方法，支持传递 email 参数
    getAll: (email = '') => api.get('/news', { params: { email } }),
    getById: (id) => api.get(`/news/${id}`),
    create: (data) => api.post('/news', data),
    update: (id, data) => api.put(`/news/${id}`, data),
    delete: (id) => api.delete(`/news/${id}`),
    getUserNews: () => api.get('/news/user')
}

export const likeAPI = {
    likeOrCancel: (data) => api.post('/like', data)
}

export const uploadAPI = {
    uploadImage: (file) => {
        const formData = new FormData()
        formData.append('file', file)
        return api.post('/upload/image', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })
    }
}

export default api