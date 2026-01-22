import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器 - 添加token
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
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
    if (response.data.code === 200) {
      return response.data
    } else {
      ElMessage.error(response.data.message || '请求失败')
      return Promise.reject(new Error(response.data.message))
    }
  },
  error => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          ElMessage.error('登录已过期，请重新登录')
          localStorage.removeItem('token')
          window.location.href = '/login'
          break
        case 403:
          ElMessage.error('没有权限访问')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器错误')
          break
        default:
          ElMessage.error(`请求失败: ${error.response.status}`)
      }
    } else if (error.request) {
      ElMessage.error('网络错误，请检查网络连接')
    } else {
      ElMessage.error('请求配置错误')
    }
    return Promise.reject(error)
  }
)

// API接口函数
export const login = (data) => {
  return api.post('/auth/login', data)
}

export const getUserInfo = () => {
  return api.get('/user/info')
}

export const updateUserInfo = (data) => {
  return api.put('/user/info', data)
}

// 乘车人管理
export const getPassengerList = () => {
  return api.get('/passengers')
}

export const addPassenger = (data) => {
  return api.post('/passengers', data)
}

export const deletePassenger = (id) => {
  return api.delete(`/passengers/${id}`)
}

// 车站车次
export const getStations = () => {
  return api.get('/stations')
}

export const searchTickets = (params) => {

  return api.post('/tickets/query', params)

}

export const getTrainSchedule = (trainId) => {
  return api.get(`/tickets/schedule?trainId=${trainId}`)
}

// 订单管理
export const createOrder = (data) => {
  return api.post('/orders', data)
}

export const getOrderList = () => {
  return api.get('/orders')
}

export const getOrderDetail = (orderId) => {
  return api.get(`/orders/${orderId}`)
}

export const payOrder = (orderId) => {
  return api.post(`/orders/${orderId}/pay`)
}

export const cancelOrder = (orderId) => {
  return api.post(`/orders/${orderId}/cancel`)
}

export const deleteOrder = (orderId) => {
  return api.delete(`/orders/${orderId}`)
}

// 车票管理
export const getMyTickets = () => {
  return api.get('/tickets/my')
}

export const refundTicket = (ticketId) => {
  return api.post(`/tickets/${ticketId}/refund`)
}

export const deleteTicket = (ticketId) => {
  return api.delete(`/tickets/${ticketId}`)
}

export default api
