import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../api/index.js'

export const useTicketStore = defineStore('ticket', () => {
  // 查询条件
  const queryParams = ref({
    departureStation: '',
    arrivalStation: '',
    departureDate: '',
    trainType: ''
  })

  // 查询结果
  const searchResults = ref([
    {
      train_id: 1,
      train_number: 'G101',
      train_type: '高铁',
      departure_station: '北京南',
      arrival_station: '上海虹桥',
      departure_time: '2024-01-15 08:00:00',
      arrival_time: '2024-01-15 12:30:00',
      duration: '4小时30分',
      seat_types: [
        { type: '商务座', price: 1748, available: 10 },
        { type: '一等座', price: 933, available: 20 },
        { type: '二等座', price: 553, available: 50 }
      ],
      max_capacity: 500,
      current_status: '运行中'
    },
    {
      train_id: 2,
      train_number: 'G102',
      train_type: '高铁',
      departure_station: '北京南',
      arrival_station: '上海虹桥',
      departure_time: '2024-01-15 09:00:00',
      arrival_time: '2024-01-15 13:30:00',
      duration: '4小时30分',
      seat_types: [
        { type: '商务座', price: 1748, available: 5 },
        { type: '一等座', price: 933, available: 15 },
        { type: '二等座', price: 553, available: 30 }
      ],
      max_capacity: 500,
      current_status: '运行中'
    },
    {
      train_id: 3,
      train_number: 'D301',
      train_type: '动车',
      departure_station: '北京',
      arrival_station: '南京南',
      departure_time: '2024-01-15 10:30:00',
      arrival_time: '2024-01-15 16:00:00',
      duration: '5小时30分',
      seat_types: [
        { type: '一等座', price: 433, available: 25 },
        { type: '二等座', price: 263, available: 60 }
      ],
      max_capacity: 400,
      current_status: '运行中'
    }
  ])

  // 列车时刻表
  const trainSchedule = ref([
    {
      schedule_id: 1,
      train_id: 1,
      station_name: '北京南',
      arrival_time: null,
      departure_time: '08:00',
      stop_duration: 0,
      station_order: 1
    },
    {
      schedule_id: 2,
      train_id: 1,
      station_name: '济南西',
      arrival_time: '09:30',
      departure_time: '09:33',
      stop_duration: 3,
      station_order: 2
    },
    {
      schedule_id: 3,
      train_id: 1,
      station_name: '南京南',
      arrival_time: '11:30',
      departure_time: '11:33',
      stop_duration: 3,
      station_order: 3
    },
    {
      schedule_id: 4,
      train_id: 1,
      station_name: '上海虹桥',
      arrival_time: '12:30',
      departure_time: null,
      stop_duration: 0,
      station_order: 4
    }
  ])

  // 当前选中的车票
  const selectedTicket = ref(null)

  // 车站列表
  const stations = ref([
    { stationId: 1, stationName: '北京南', city: '北京' },
    { stationId: 2, stationName: '北京', city: '北京' },
    { stationId: 3, stationName: '上海虹桥', city: '上海' },
    { stationId: 4, stationName: '上海', city: '上海' },
    { stationId: 5, stationName: '南京南', city: '南京' },
    { stationId: 6, stationName: '南京', city: '南京' },
    { stationId: 7, stationName: '济南西', city: '济南' },
    { stationId: 8, stationName: '济南', city: '济南' },
    { stationId: 9, stationName: '广州南', city: '广州' },
    { stationId: 10, stationName: '深圳北', city: '深圳' },
    { stationId: 11, stationName: '深圳', city: '深圳' },
    { stationId: 4, stationName: '上海市', city: '上海' },
    { stationId: 13, stationName: '东莞', city: '东莞' },
    { stationId: 14, stationName: '深圳', city: '深圳' },
    { stationId: 15, stationName: '中山', city: '中山' },
    { stationId: 16, stationName: '成都市', city: '成都' },
  ])

  // 搜索车票
  const searchTicketsAction = async (params) => {
    queryParams.value = { ...params }
    try {
      const response = await request.post('/tickets/query', params)
      if (response && response.data) {
        searchResults.value = response.data
        return { success: true, data: response.data }
      }
      return { success: false, message: '查询失败' }
    } catch (error) {
      console.error('搜索车票失败:', error)
      return { success: false, message: error.message || '查询过程中发生错误' }
    }
  }

  // 获取列车时刻表
  const fetchTrainSchedule = async (trainId) => {
    if (!trainId) {
      console.warn('获取列车时刻表需要trainId参数')
      return { code: 400, message: '缺少trainId参数', data: [] }
    }
    try {
      const response = await request.get(`/tickets/schedule?trainId=${trainId}`)
      if (response && response.data) {
        trainSchedule.value = response.data
        return { code: 200, data: response.data }
      }
      return { code: 500, message: '获取时刻表失败', data: [] }
    } catch (error) {
      console.error('获取列车时刻表失败:', error)
      return { code: 500, message: error.message || '获取时刻表过程中发生错误', data: [] }
    }
  }

  // 获取车站列表
  const fetchStations = () => {
    return stations.value
  }

  // 获取车票详情
  const fetchTicketInfo = (ticketId) => {
    const ticket = searchResults.value.find(t => t.train_id === ticketId)
    selectedTicket.value = ticket
    return ticket
  }

  // 购票
  const purchaseTicketAction = (ticketData) => {
    // 模拟购票成功
    console.log('购票数据:', ticketData)
    return { success: true, data: ticketData }
  }

  return {
    queryParams,
    searchResults,
    trainSchedule,
    selectedTicket,
    stations,
    searchTicketsAction,
    fetchTrainSchedule,
    fetchStations,
    fetchTicketInfo,
    purchaseTicketAction
  }
})