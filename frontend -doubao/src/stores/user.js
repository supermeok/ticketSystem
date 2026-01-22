import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../api/index.js'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  // 当前用户信息
  const userInfo = ref({
    passenger_id: 1,
    passenger_name: '张三',
    id_card: '110101199001011234',
    passenger_phone: '13800138000',
    passenger_email: 'zhangsan@example.com',
    register_date: '2023-01-01',
    passenger_level: '普通会员'
  })

  // 是否已认证
  const isAuthenticated = ref(false)

  // 乘车人列表
  const passengerList = ref([
    {
      id: 1,
      passenger_id: 1,
      passenger_name: '张三',
      id_card: '110101199001011234',
      passenger_phone: '13800138000',
      passenger_email: 'zhangsan@example.com',
      register_date: '2023-01-01',
      passenger_level: '普通会员'
    },
    {
      id: 2,
      passenger_id: 1,
      passenger_name: '李四',
      id_card: '110101199002021235',
      passenger_phone: '13800138001',
      passenger_email: 'lisi@example.com',
      register_date: '2023-02-01',
      passenger_level: '普通会员'
    },
    {
      id: 3,
      passenger_id: 1,
      passenger_name: '王五',
      id_card: '110101199003031236',
      passenger_phone: '13800138002',
      passenger_email: 'wangwu@example.com',
      register_date: '2023-03-01',
      passenger_level: '普通会员'
    }
  ])

  // 初始化用户信息
  const initUser = async () => {
    try {
      // 获取当前用户信息
      const response = await request.get('/user/info')
      if (response.code === 200) {
        userInfo.value = response.data
        isAuthenticated.value = true
      } else {
        throw new Error(response.message)
      }
    } catch (error) {
      console.error('初始化用户失败:', error)
      isAuthenticated.value = false
      throw error
    }
  }

  // 登录接口
  const login = async (data) => {
    try {
      const response = await request.post('/auth/login', data)
      return response
    } catch (error) {
      console.error('登录请求失败:', error)
      throw error
    }
  }

  // 注册接口
  const register = async (data) => {
    try {
      const response = await request.post('/auth/register', data)
      return response
    } catch (error) {
      console.error('注册请求失败:', error)
      throw error
    }
  }

  // 获取当前用户信息
  const fetchUserInfo = () => {
    return request.get('/user/info')
  }

  // 更新用户信息
  const updateUserInfo = (newInfo) => {
    return request.put('/user/info', newInfo)
  }

  // 获取乘车人列表
  const fetchPassengerList = () => {
    return request.get('/passengers')
  }

  // 添加乘车人
  const addPassengerInfo = (passenger) => {
    return request.post('/passengers', passenger)
  }

  // 删除乘车人
  const deletePassengerInfo = (passengerId) => {
    return request.delete(`/passengers/${passengerId}`)
  }
  //修改乘车人
  const updatePassengerInfo = (passenger) => {
    return request.put(`/passengers`, passenger)
  }

  // 退出登录
  const logout = () => {
    localStorage.removeItem('token')
    isAuthenticated.value = false
    userInfo.value = {
      passenger_id: 1,
      passenger_name: '张三',
      id_card: '110101199001011234',
      passenger_phone: '13800138000',
      passenger_email: 'zhangsan@example.com',
      register_date: '2023-01-01',
      passenger_level: '普通会员'
    }
  }

  return {
    userInfo,
    isAuthenticated,
    passengerList,
    initUser,
    login,
    register,
    fetchUserInfo,
    updateUserInfo,
    fetchPassengerList,
    addPassengerInfo,
    deletePassengerInfo,
    updatePassengerInfo,
    logout
  }
})