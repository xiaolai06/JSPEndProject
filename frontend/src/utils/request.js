import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截：自动附带 Token
request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截：统一处理后端 Result<T>
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      const err = new Error(res.message || '请求失败')
      err.code = res.code
      throw err
    }
    return res.data
  },
  (error) => {
    if (error?.response?.status === 401) {
      localStorage.removeItem('token')
    }
    return Promise.reject(error)
  }
)

export default request
