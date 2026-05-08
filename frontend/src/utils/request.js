/**
 * Axios 封装：统一 baseURL、JWT 请求头与业务 code 错误提示。
 */

import axios from 'axios'
import { Message } from 'element-ui'
import router from '@/router'

// 创建axios实例
const service = axios.create({
  baseURL: '/',
  timeout: 30000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 从localStorage获取token并添加到请求头
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    // FormData 必须由浏览器自动带 boundary；手动写 multipart/form-data 会导致后端收不到文件
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type']
    }
    return config
  },
  error => {
    console.error('请求错误', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 如果返回的状态码不是200，说明有错误
    if (res.code !== 200) {
      Message.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    } else {
      return res
    }
  },
  error => {
    console.error('响应错误', error)
    
    // HTTP 403：无权限（与业务体内 code=403 由上方 success 分支统一提示）
    if (error.response && error.response.status === 403) {
      const body = error.response.data
      const msg = body && typeof body.message === 'string' ? body.message : '暂无权限执行该操作'
      Message.warning(msg)
      return Promise.reject(error)
    }

    // 处理401未授权错误
    if (error.response && error.response.status === 401) {
      Message.error('登录已过期，请重新登录')
      // 清除token和用户信息
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      // 跳转到登录页
      router.push('/login')
    } else {
      Message.error(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

export default service

