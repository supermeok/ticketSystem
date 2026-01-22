import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../api/index.js';

export const useOrderStore = defineStore('order', () => {
  // 订单列表
  const orderList = ref([
    {
      order_id: 1,
      passenger_id: 1,
      train_number: 'G101',
      departure_station: '北京南',
      arrival_station: '上海虹桥',
      departure_time: '2024-01-15 08:00:00',
      order_time: '2024-01-10 14:30:00',
      order_status: '已支付',
      total_amount: 553,
      passenger_name: '张三',
      seat_number: '05车12A',
      seat_type: '二等座'
    },
    {
      order_id: 2,
      passenger_id: 1,
      train_number: 'G102',
      departure_station: '北京南',
      arrival_station: '上海虹桥',
      departure_time: '2024-01-16 09:00:00',
      order_time: '2024-01-11 10:15:00',
      order_status: '待支付',
      total_amount: 933,
      passenger_name: '李四',
      seat_number: '03车08B',
      seat_type: '一等座'
    },
    {
      order_id: 3,
      passenger_id: 1,
      train_number: 'D301',
      departure_station: '北京',
      arrival_station: '南京南',
      departure_time: '2024-01-17 10:30:00',
      order_time: '2024-01-12 16:45:00',
      order_status: '已完成',
      total_amount: 433,
      passenger_name: '王五',
      seat_number: '02车05C',
      seat_type: '一等座'
    }
  ])

  // 我的车票列表
  const myTickets = ref([
    {
      ticketId: 1,
      trainNumber: 'G101',
      departureStation: '北京南',
      arrivalStation: '上海虹桥',
      departureTime: '2024-01-15 08:00:00',
      arrivalTime: '2024-01-15 12:30:00',
      passengerName: '张三',
      seatNumber: '05车12A',
      seatType: '二等座',
      ticketPrice: 553,
      ticketStatus: '已使用',
      ticketType: '成人票'
    },
    {
      ticketId: 2,
      trainNumber: 'G102',
      departureStation: '北京南',
      arrivalStation: '上海虹桥',
      departureTime: '2024-01-20 09:00:00',
      arrivalTime: '2024-01-20 13:30:00',
      passengerName: '张三',
      seatNumber: '06车15B',
      seatType: '一等座',
      ticketPrice: 933,
      ticketStatus: '未使用',
      ticketType: '成人票'
    },
    {
      ticketId: 3,
      trainNumber: 'D301',
      departureStation: '北京',
      arrivalStation: '南京南',
      departureTime: '2024-01-25 10:30:00',
      arrivalTime: '2024-01-25 16:00:00',
      passengerName: '李四',
      seatNumber: '03车08A',
      seatType: '二等座',
      ticketPrice: 263,
      ticketStatus: '未使用',
      ticketType: '学生票'
    }
  ])

  // 当前选中的订单
  const selectedOrder = ref(null)

  // 获取订单列表
  const fetchOrderList = () => {
    return request.get('/orders')
  }

  // 添加新订单
  const addOrder = (newOrder) => {
    orderList.value.unshift(newOrder) // 添加到开头，最新订单显示在最前面
    return { success: true, data: newOrder }
  }

  // 获取订单详情
  const fetchOrderDetail = (orderId) => {
    return request.get(`/orders/${orderId}`)
  }

  // 取消订单
  const cancelOrderAction = (orderId) => {
    return request.post(`/orders/${orderId}/cancel`)
  }

  // 更新订单状态
  const updateOrderStatus = (orderId, newStatus) => {
  }
  //支付订单
  const payOrderAction = (orderId) => {
    return request.post(`/orders/${orderId}/pay`)
  }
  //取消订单
  const cancelOrder = (orderId) => {
    return request.post(`/orders/${orderId}/cancel`)
  }

  // 删除订单（只有特定状态的订单可以删除）
  const deleteOrder = (orderId) => {
    return request.delete(`/orders/${orderId}`)
  }

  // 添加新车票
  const addTicket = (newTicket) => {
    myTickets.value.unshift(newTicket) // 添加到开头，最新车票显示在最前面
    return { success: true, data: newTicket }
  }


  // 删除车票（只有特定状态的车票可以删除）
  const deleteTicket = (ticketId) => {
   return request.delete(`/tickets/${ticketId}`)
  }

  // 获取我的车票
  const fetchMyTickets = () => {
    return request.get('/tickets/my')
  }

  // 创建订单（购票）
  const createOrderAction = async (orderData) => {
    return request.post('/orders', orderData)
  }

  return {
    orderList,
    myTickets,
    selectedOrder,
    fetchOrderList,
    addOrder,
    addTicket,
    fetchOrderDetail,
    cancelOrderAction,
    updateOrderStatus,
    deleteOrder,
    deleteTicket,
    fetchMyTickets,
    payOrderAction,
    cancelOrder,
    createOrderAction
  }
})
