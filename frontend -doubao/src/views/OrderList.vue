<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>车票订单</h3>
          <el-select v-model="filterStatus" placeholder="筛选状态" @change="filterOrders" clearable style="width: 120px;">
            <el-option label="全部" value="" />
            <el-option label="待支付" value="待支付" />
            <el-option label="已支付" value="已支付" />
            <el-option label="已完成" value="已完成" />
            <el-option label="已取消" value="已取消" />
          </el-select>
        </div>
      </template>

      <el-table :data="filteredOrders" style="width: 100%" :row-class-name="tableRowClassName" :max-height="600">
        <el-table-column prop="orderId" label="订单号" width="100" fixed="left" />
        <el-table-column prop="passengerName" label="乘车人" width="100" fixed="left" />
        <el-table-column label="车次信息" width="120">
          <template #default="{ row }">
            <div class="train-info">
              <div class="train-number">{{ row.trainNumber }}</div>
              <div class="seat-type">{{ row.seatType }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="行程" width="160">
          <template #default="{ row }">
            <div class="journey-info">
              <div class="stations">
                <span class="from-station">{{ row.departureStation }}</span>
                <el-icon><Right /></el-icon>
                <span class="to-station">{{ row.arrivalStation }}</span>
              </div>
              <div class="seat-info">{{ row.seatNumber }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="160">
          <template #default="{ row }">
            <div class="time-info">
              <div class="departure-time">出发：{{ formatTime(row.departureTime) }}</div>
              <div class="order-time">下单：{{ formatDateTime(row.orderTime) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="total_amount" label="金额" width="90">
          <template #default="{ row }">
            <div class="amount">￥{{ row.totalAmount }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="order_status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.orderStatus)" size="small">
              {{ row.orderStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button
                type="primary"
                size="small"
                @click="handlePay(row)"
                v-if="row.orderStatus === '待支付'"
              >
                支付
              </el-button>
              <el-button
                type="danger"
                size="small"
                @click="handleCancel(row)"
                v-if="row.orderStatus === '待支付'"
              >
                取消
              </el-button>
              <el-button
                type="info"
                size="small"
                @click="handleViewDetail(row)"
              >
                详情
              </el-button>
              <el-button
                type="warning"
                size="small"
                @click="handleDelete(row)"
                v-if="row.orderStatus === '待支付' || row.orderStatus === '已取消' || row.orderStatus === '已完成'"
              >
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="500px">
      <div class="order-detail" v-if="currentOrder">
        <div class="detail-section">
          <h4>订单信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">订单号：</span>
              <span class="value">{{ currentOrder.orderId }}</span>
            </div>
            <div class="detail-item">
              <span class="label">订单状态：</span>
              <span class="value">
                <el-tag :type="getStatusType(currentOrder.orderStatus)">
                  {{ currentOrder.orderStatus }}
                </el-tag>
              </span>
            </div>
            <div class="detail-item">
              <span class="label">下单时间：</span>
              <span class="value">{{ formatDateTime(currentOrder.orderTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">订单金额：</span>
              <span class="value">￥{{ currentOrder.totalAmount }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>车票信息</h4>
          <div class="journey-card">
            <div class="journey-header">
              <span class="train-number">{{ currentOrder.trainNumber }}</span>
              <span class="seat-type">{{ currentOrder.seatType }}</span>
            </div>
            <div class="journey-content">
              <div class="stations">
                <div class="station from-station">
                  <div class="station-name">{{ currentOrder.departureStation }}</div>
                  <div class="station-time">{{ formatTime(currentOrder.departureTime) }}</div>
                </div>
                <div class="journey-line">
                  <div class="line"></div>
                  <el-icon class="train-icon"><Promotion /></el-icon>
                </div>
                <div class="station to-station">
                  <div class="station-name">{{ currentOrder.arrivalStation }}</div>
                  <div class="station-time">{{ formatArrivalTime(currentOrder.departure_time, currentOrder.arrival_station) }}</div>
                </div>
              </div>
              <div class="seat-info">
                <span class="seat-label">座位：</span>
                <span class="seat-value">{{ currentOrder.seatNumber }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>乘客信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">乘车人：</span>
              <span class="value">{{ currentOrder.passengerName }}</span>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useOrderStore } from '../stores/order'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Right, Promotion } from '@element-plus/icons-vue'

const orderStore = useOrderStore()
const userStore = useUserStore()

const filterStatus = ref('')
const detailDialogVisible = ref(false)
const currentOrder = ref(null)

const orderList = ref( [])

const filteredOrders = computed(() => {
  if (!filterStatus.value) {
    return orderList.value
  }
  return orderList.value.filter(order => order.orderStatus === filterStatus.value)
})

const getStatusType = (status) => {
  const types = {
    '待支付': 'warning',
    '已支付': 'success',
    '已完成': 'info',
    '已取消': 'danger'
  }
  return types[status] || ''
}

// 格式化时间（只显示日期和时间）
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

// 格式化日期时间（完整显示）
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

// 模拟到达时间（实际应用中应该从数据获取）
const formatArrivalTime = (departureTime, arrivalStation) => {
  if (!departureTime) return ''
  const date = new Date(departureTime)
  // 根据到达站模拟一个到达时间
  const hoursToAdd = arrivalStation.includes('上海') ? 4.5 :
                    arrivalStation.includes('南京') ? 5.5 : 4
  date.setHours(date.getHours() + hoursToAdd)
  return date.toLocaleString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  })
}

// 表格斑马纹
const tableRowClassName = ({ rowIndex }) => {
  return rowIndex % 2 === 1 ? 'even-row' : 'odd-row'
}

const handlePay = async (order) => {
  ElMessageBox.confirm(
    `确定要支付订单 ${order.orderId} 吗？金额：￥${order.totalAmount}`,
    '确认支付',
    {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    // 调用store的方法更新订单状态
    orderStore.payOrderAction(order.orderId).then(res=>{
      if (res.code == 200){
        order.orderStatus='已支付'
        ElMessage.success('支付成功，车票已添加到"我的车票"')
      }else {
        ElMessage.error(res.message)
      }
    })
  })
}

const handleCancel = async (order) => {
  ElMessageBox.confirm(
    `确定要取消订单 ${order.orderId} 吗？`,
    '确认取消',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    orderStore.cancelOrderAction(order.orderId).then(res=>{
      if (res.code == 200){
        ElMessage.success('订单已取消')
      }else {
        ElMessage.error(res.message)
      }
    })
  })
}

const handleDelete = async (order) => {
  ElMessageBox.confirm(
    `确定要删除订单 ${order.orderId} 吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    orderStore.deleteOrder(order.orderId).then(res=>{
      if (res.code == 200){
        ElMessage.success('订单已删除')
      }else {
        ElMessage.error(res.message)
      }
    })
  })
}

const handleViewDetail = (order) => {
  currentOrder.value = order
  detailDialogVisible.value = true
}

onMounted(() => {
  orderStore.fetchOrderList().then(res=>{
    if (res.code == 200){
      orderList.value = res.data
    }else {
      ElMessage.error(res.message || '获取订单列表失败')
    }
  })

})
</script>


<style scoped>
.order-list {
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
}

.action-buttons {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

/* 车次信息样式 */
.train-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.train-number {
  font-weight: bold;
  color: #409eff;
  margin-bottom: 4px;
  font-size: 16px;
}

.seat-type {
  font-size: 12px;
  color: #909399;
  background-color: #f0f2f5;
  padding: 2px 6px;
  border-radius: 4px;
}

/* 行程信息样式 */
.journey-info {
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
}

.from-station {
  font-weight: bold;
  color: #303133;
  font-size: 14px;
}

.to-station {
  font-weight: bold;
  color: #303133;
  font-size: 14px;
}

.stations .el-icon {
  color: #909399;
  font-size: 12px;
}

.seat-info {
  font-size: 12px;
  color: #606266;
  background-color: #f0f9ff;
  padding: 2px 8px;
  border-radius: 4px;
  display: inline-block;
}

/* 时间信息样式 */
.time-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  gap: 4px;
}

.departure-time {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

.order-time {
  font-size: 12px;
  color: #909399;
}

/* 金额样式 */
.amount {
  font-weight: bold;
  color: #e6a23c;
  text-align: center;
}

/* 订单详情样式 */
.order-detail {
  padding: 10px 0;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section h4 {
  margin: 0 0 12px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #e4e7ed;
  color: #409eff;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.detail-item {
  font-size: 14px;
  display: flex;
  align-items: center;
}

.detail-item .label {
  display: inline-block;
  width: 80px;
  font-weight: bold;
  color: #606266;
  text-align: right;
  margin-right: 12px;
  flex-shrink: 0;
}

.detail-item .value {
  color: #303133;
  flex: 1;
  word-break: break-all;
}

/* 车票卡片样式 */
.journey-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.journey-header {
  background-color: #409eff;
  color: white;
  padding: 12px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.train-number {
  font-size: 18px;
  font-weight: bold;
}

.seat-type {
  background-color: rgba(255, 255, 255, 0.2);
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.journey-content {
  padding: 16px;
}

.stations {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.station {
  flex: 1;
}

.from-station {
  text-align: left;
}

.to-station {
  text-align: right;
}

.station-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.station-time {
  font-size: 14px;
  color: #606266;
}

.journey-line {
  position: relative;
  flex: 2;
  margin: 0 20px;
}

.line {
  height: 2px;
  background-color: #dcdfe6;
  position: relative;
}

.train-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #409eff;
  background-color: white;
  padding: 4px;
  border-radius: 50%;
  font-size: 16px;
}

.seat-info {
  padding: 8px;
  background-color: #f5f7fa;
  border-radius: 4px;
  font-size: 14px;
  text-align: center;
}

.seat-label {
  color: #909399;
}

.seat-value {
  font-weight: bold;
  color: #303133;
}

/* 表格斑马纹样式 */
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
}

@media (max-width: 768px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .journey-header {
    flex-direction: column;
    gap: 8px;
    align-items: flex-start;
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
