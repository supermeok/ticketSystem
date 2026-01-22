<template>
  <div class="ticket-query">
    <TicketQueryForm @query="handleQuery" />

    <el-card v-if="searchResults.length > 0">
      <template #header>
        <div class="card-header">
          <h3>查询结果</h3>
          <div class="header-actions">
            <el-button
              type="primary"
              @click="showSchedule = !showSchedule"
              size="small"
            >
              <el-icon><Clock /></el-icon>
              {{ showSchedule ? '隐藏时刻表' : '查看时刻表' }}
            </el-button>
            <span class="total-count">共 {{ searchResults.length }} 个车次</span>
          </div>
        </div>
      </template>

      <!-- 列车时刻表 -->
      <el-collapse-transition>
        <div v-if="showSchedule" class="schedule-section">
          <h4><el-icon><Clock /></el-icon> 列车时刻表</h4>
          <el-table :data="trainSchedule" style="width: 100%; margin-bottom: 20px;" size="small">
            <el-table-column prop="stationName" label="车站" width="120" />
            <el-table-column prop="arrivalTime" label="到达时间" width="100">
              <template #default="{ row }">
                <span :class="{ 'gray-text': !row.arrivalTime }">
                  {{ row.arrivalTime || '始发站' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="departureTime" label="发车时间" width="100">
              <template #default="{ row }">
                <span :class="{ 'gray-text': !row.departureTime }">
                  {{ row.departureTime || '终点站' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="stopDuration" label="停靠" width="80">
              <template #default="{ row }">
                {{ row.stopDuration ? row.stopDuration + '分' : '-' }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-collapse-transition>

      <!-- 查询结果表格 -->
      <el-table :data="searchResults" style="width: 100%" :row-class-name="tableRowClassName" v-loading="loading">
        <el-table-column label="车次" width="100" fixed="left">
          <template #default="{ row }">
            <div class="train-cell">
              <div class="train-number" :class="getTrainClass(row.trainType)">
                {{ row.trainNumber }}
              </div>
              <div class="train-type">{{ row.trainType }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="行程" width="180">
          <template #default="{ row }">
            <div class="journey-cell">
              <div class="stations">
                <div class="from-station">{{ row.departureStation }}</div>
                <div class="arrow-icon">
                  <el-icon><Right /></el-icon>
                </div>
                <div class="to-station">{{ row.arrivalStation }}</div>
              </div>
              <div class="duration">{{ row.duration }}</div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="时间" width="180">
          <template #default="{ row }">
            <div class="time-cell">
              <div class="departure-time">
                <span class="time-label">出发</span>
                <span class="time-value">{{ formatTime(row.departureTime) }}</span>
              </div>
              <div class="arrival-time">
                <span class="time-label">到达</span>
                <span class="time-value">{{ formatTime(row.arrivalTime) }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="余票/票价" min-width="200">
          <template #default="{ row }">
            <div class="seat-info">
              <div v-for="seat in row.seatTypes" :key="seat.type" class="seat-item">
                <span class="seat-type">{{ seat.type }}</span>
                <span class="seat-count" :class="{ 'low-stock': seat.available <= 10, 'no-stock': seat.available === 0 }">
                  {{ seat.available }}张
                </span>
                <span class="seat-price">￥{{ seat.price }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.currentStatus)" size="small">
              {{ row.currentStatus }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-cell">
              <el-button
                type="primary"
                size="small"
                @click="handlePurchase(row)"
                :disabled="!hasAvailableTickets(row)"
              >
                购票
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 无数据提示 -->
    <el-card v-else-if="hasSearched && searchResults.length === 0" class="no-data-card">
      <el-empty description="未查询到符合条件的车次">
        <el-button type="primary" @click="handleReset">重新查询</el-button>
      </el-empty>
    </el-card>

    <!-- 购票对话框 -->
    <el-dialog v-model="purchaseDialogVisible" title="选择乘车人" width="500px">
      <div class="purchase-dialog">
        <div class="selected-train">
          <h4>{{ selectedTrain.trainNumber }} {{ selectedTrain.trainType }}</h4>
          <div class="train-route">
            {{ selectedTrain.departureStation }} → {{ selectedTrain.arrivalStation }}
          </div>
          <div class="train-time">
            {{ formatTime(selectedTrain.departureTime) }} - {{ formatTime(selectedTrain.arrivalTime) }}
          </div>
        </div>

        <el-form :model="purchaseForm" label-width="80px" class="purchase-form">
          <el-form-item label="席别" required>
            <el-select
              v-model="purchaseForm.seatType"
              placeholder="请选择席别"
              style="width: 100%"
              @change="handleSeatTypeChange"
            >
              <el-option
                v-for="seat in selectedTrain.seatTypes"
                :key="seat.type"
                :label="`${seat.type} (￥${seat.price}, 余${seat.available}张)`"
                :value="seat.type"
                :disabled="seat.available <= 0"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="乘车人" required>
            <el-select
              v-model="purchaseForm.passengerId"
              placeholder="请选择乘车人"
              style="width: 100%"
              filterable
            >
              <el-option
                v-for="passenger in passengerList"
                :key="passenger.id"
                :label="`${passenger.passengerName} (${passenger.idCard.slice(-4)})`"
                :value="passenger.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="座位偏好">
            <el-radio-group v-model="purchaseForm.seatPreference">
              <el-radio label="靠窗">靠窗</el-radio>
              <el-radio label="过道">过道</el-radio>
              <el-radio label="无">无偏好</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="票数">
            <el-input-number
              v-model="purchaseForm.ticketCount"
              :min="1"
              :max="5"
              controls-position="right"
              style="width: 120px;"
            />
          </el-form-item>

          <div class="price-summary" v-if="purchaseForm.seatType">
            <div class="price-item">
              <span class="label">单价：</span>
              <span class="value">￥{{ selectedSeatPrice }}</span>
            </div>
            <div class="price-item">
              <span class="label">数量：</span>
              <span class="value">{{ purchaseForm.ticketCount }}</span>
            </div>
            <div class="price-item total">
              <span class="label">总价：</span>
              <span class="value">￥{{ selectedSeatPrice * purchaseForm.ticketCount }}</span>
            </div>
          </div>
        </el-form>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="purchaseDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmPurchase" :loading="purchaseLoading" :disabled="!canPurchase">
            确认购票
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useTicketStore } from '../stores/ticket'
import { useUserStore } from '../stores/user'
import { useOrderStore } from '../stores/order'
import { ElMessage } from 'element-plus'
import TicketQueryForm from '../components/common/TicketQueryForm.vue'
import { Right, Clock } from '@element-plus/icons-vue'

const ticketStore = useTicketStore()
const userStore = useUserStore()
const orderStore = useOrderStore()

const searchResults = ref([])
const trainSchedule = ref([])
const showSchedule = ref(false)
const purchaseDialogVisible = ref(false)
const purchaseLoading = ref(false)
const selectedTrain = ref({})
const passengerList = ref([])
const hasSearched = ref(false)
const loading = ref(false)

const purchaseForm = ref({
  seatType: '',
  passengerId: '',
  seatPreference: '无',
  ticketCount: 1
})

// 计算属性
const selectedSeatPrice = computed(() => {
  if (!purchaseForm.value.seatType || !selectedTrain.value.seatTypes) return 0
  const seat = selectedTrain.value.seatTypes.find(s => s.type === purchaseForm.value.seatType)
  return seat ? seat.price : 0
})

const canPurchase = computed(() => {
  return purchaseForm.value.seatType && purchaseForm.value.passengerId
})

// 检查是否有余票
const hasAvailableTickets = (train) => {
  return train.seatTypes.some(seat => seat.available > 0)
}

// 获取车次类型对应的CSS类
const getTrainClass = (trainType) => {
  const classes = {
    '高铁': 'high-speed',
    '动车': 'bullet-train',
    '普通列车': 'regular-train'
  }
  return classes[trainType] || 'regular-train'
}

// 获取状态标签类型
const getStatusTag = (status) => {
  const types = {
    '运行中': 'success',
    '候补': 'warning',
    '停运': 'danger',
    '预售': 'info'
  }
  return types[status] || 'info'
}

// 格式化时间
const formatTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  }).replace(/\//g, '-')
}

// 格式化完整时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  }).replace(/\//g, '-')
}

// 生成随机座位号
const generateSeatNumber = (seatType) => {
  const carriage = Math.floor(Math.random() * 8) + 1
  const seatRow = Math.floor(Math.random() * 15) + 1
  const seatCol = seatType.includes('商务') || seatType.includes('一等') ? 'A' :
                  Math.random() > 0.5 ? 'B' : 'C'
  return `${String(carriage).padStart(2, '0')}车${String(seatRow).padStart(2, '0')}${seatCol}`
}

// 表格斑马纹
const tableRowClassName = ({ rowIndex }) => {
  return rowIndex % 2 === 1 ? 'even-row' : 'odd-row'
}

const handleQuery = async (params) => {
  loading.value = true
  hasSearched.value = true
  try {
    // 模拟搜索延迟
    await new Promise(resolve => setTimeout(resolve, 500))
    const result = await ticketStore.searchTicketsAction(params)
    if (result.success) {
      searchResults.value = result.data || ticketStore.searchResults

      // 如果有查询结果，获取第一个车次的时刻表
      if (searchResults.value && searchResults.value.length > 0) {
        const firstTrainId = searchResults.value[0].trainId
        ticketStore.fetchTrainSchedule(firstTrainId).then(res => {
          if (res.code === 200) {
            trainSchedule.value = res.data
          } else {
            ElMessage.error(res.message)
          }
        })
      }

    } else {
      ElMessage.error(result.message || '查询失败')
    }
  } catch (error) {
    ElMessage.error('查询过程中发生错误')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  hasSearched.value = false
  searchResults.value = []
  showSchedule.value = false
}

const handlePurchase = (train) => {
  selectedTrain.value = train
  userStore.fetchPassengerList().then(res=>{
    if (res.code === 200){
      passengerList.value = res.data
    }else{
      ElMessage.error(res.message)
    }
  })
  purchaseForm.value = {
    seatType: '',
    passengerId: '',
    seatPreference: '无',
    ticketCount: 1
  }
  purchaseDialogVisible.value = true
}

const handleSeatTypeChange = (seatType) => {
  // 重置票数为1
  purchaseForm.value.ticketCount = 1
}

//交互版本
const confirmPurchase = async () => {
  if (!canPurchase.value) {
    ElMessage.warning('请选择席别和乘车人')
    return
  }

  purchaseLoading.value = true
  try {
    //用户信息
    const passenger = passengerList.value.find(p => p.id === purchaseForm.value.passengerId)
    //选座信息
    const seat = selectedTrain.value.seatTypes.find(s => s.type === purchaseForm.value.seatType)

    if (seat.available < purchaseForm.value.ticketCount) {
      ElMessage.warning(`余票不足，当前仅剩${seat.available}张`)
      return
    }

    console.log(passenger)
    console.log(seat)
    //选中座位信息
    console.log(selectedTrain.value)
    const orderData = {
      trainId: selectedTrain.value.trainId,
      seatType: purchaseForm.value.seatType,
      passengerId: passenger.userId,
      ticketCount: purchaseForm.value.ticketCount,
      seatPreference: purchaseForm.value.seatPreference,
      trainNumber: selectedTrain.value.trainNumber ,
      arrivalStation: selectedTrain.value.arrivalStation,
      departureStation: selectedTrain.value.departureStation,
      departureTime: selectedTrain.value.departureTime,
      arrivalTime: selectedTrain.value.arrivalTime,
      totalAmount: selectedSeatPrice.value * purchaseForm.value.ticketCount,
      passengerName: passenger.passengerName,
      seatNumber: generateSeatNumber(purchaseForm.value.seatType),
    }

     orderStore.createOrderAction(orderData).then(res=>{
      if (res.code === 200){
        ElMessage.success(`购票成功!，请前往订单页面完成支付`)
        purchaseDialogVisible.value = false
      }else {
        ElMessage.error(result.message || '购票失败')
      }
    }
    )
  } catch (error) {
    ElMessage.error('购票过程中发生错误')
  } finally {
    purchaseLoading.value = false
  }
}

onMounted(() => {
  // 初始化加载数据
  passengerList.value = userStore.fetchPassengerList()
  // 时刻表会在查询成功后自动加载，不需要在这里预加载
})
</script>

<style scoped>
.ticket-query {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.total-count {
  font-size: 14px;
  color: #606266;
}

.schedule-section {
  margin-bottom: 20px;
  padding: 16px;
  background-color: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.schedule-section h4 {
  margin: 0 0 12px 0;
  color: #409eff;
  display: flex;
  align-items: center;
  gap: 8px;
}

.schedule-section h4 .el-icon {
  font-size: 18px;
}

.gray-text {
  color: #909399;
}

.no-data-card {
  text-align: center;
  margin-top: 20px;
}

/* 车次单元格样式 */
.train-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.train-number {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 4px;
  padding: 2px 8px;
  border-radius: 4px;
}

.train-number.high-speed {
  color: #f56c6c;
  background-color: #fef0f0;
}

.train-number.bullet-train {
  color: #e6a23c;
  background-color: #fdf6ec;
}

.train-number.regular-train {
  color: #409eff;
  background-color: #f0f9ff;
}

.train-type {
  font-size: 12px;
  color: #909399;
}

/* 行程单元格样式 */
.journey-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  gap: 8px;
}

.stations {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
}

.from-station, .to-station {
  flex: 1;
  font-weight: 500;
  color: #303133;
  font-size: 14px;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.from-station {
  text-align: right;
}

.to-station {
  text-align: left;
}

.arrow-icon {
  color: #409eff;
  font-size: 14px;
}

.duration {
  font-size: 12px;
  color: #909399;
  background-color: #f5f7fa;
  padding: 2px 6px;
  border-radius: 4px;
}

/* 时间单元格样式 */
.time-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  gap: 8px;
}

.departure-time, .arrival-time {
  display: flex;
  align-items: center;
  gap: 8px;
}

.time-label {
  font-size: 12px;
  color: #909399;
  min-width: 32px;
}

.time-value {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

/* 座位信息样式 */
.seat-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.seat-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px 8px;
  background-color: #f8f9fa;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}

.seat-type {
  font-size: 12px;
  color: #606266;
  min-width: 60px;
}

.seat-count {
  font-size: 12px;
  font-weight: 500;
}

.seat-count.low-stock {
  color: #e6a23c;
}

.seat-count.no-stock {
  color: #f56c6c;
  text-decoration: line-through;
}

.seat-price {
  font-size: 14px;
  font-weight: bold;
  color: #f56c6c;
  min-width: 60px;
  text-align: right;
}

/* 操作单元格样式 */
.action-cell {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

/* 购票对话框样式 */
.purchase-dialog {
  padding: 10px 0;
}

.selected-train {
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.selected-train h4 {
  margin: 0 0 8px 0;
  color: #409eff;
}

.train-route {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.train-time {
  font-size: 14px;
  color: #606266;
}

.purchase-form {
  margin-top: 20px;
}

.price-summary {
  padding: 16px;
  background-color: #f8f9fa;
  border-radius: 8px;
  margin-top: 20px;
}

.price-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
}

.price-item .label {
  color: #606266;
}

.price-item .value {
  color: #303133;
  font-weight: 500;
}

.price-item.total {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e4e7ed;
  font-size: 16px;
  font-weight: bold;
  color: #f56c6c;
}


:deep(.el-table .even-row) {
  background-color: #f8f9fa;
}

:deep(.el-table .odd-row) {
  background-color: #ffffff;
}

:deep(.el-table .cell) {
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
}

:deep(.el-table th > .cell) {
  justify-content: center;
  text-align: center;
  font-weight: 600;
  color: #303133;
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-actions {
    width: 100%;
    justify-content: space-between;
  }

  .stations {
    flex-direction: column;
    gap: 4px;
  }

  .from-station, .to-station {
    text-align: center;
    width: 100%;
  }

  .seat-item {
    flex-direction: column;
    gap: 4px;
    align-items: flex-start;
  }

  .seat-type, .seat-count, .seat-price {
    min-width: auto;
    text-align: left;
  }

  .action-buttons {
    flex-direction: column;
    gap: 4px;
  }

  .action-buttons .el-button {
    width: 100%;
  }
}
</style>