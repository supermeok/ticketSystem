<template>
  <div class="my-tickets">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>我的车票</h3>
          <el-select v-model="filterStatus" placeholder="筛选状态" clearable style="width: 120px;">
            <el-option label="全部" value="" />
            <el-option label="未使用" value="未使用" />
            <el-option label="已使用" value="已使用" />
            <el-option label="已退票" value="已退票" />
          </el-select>
        </div>
      </template>

      <el-table :data="filteredTickets" style="width: 100%" :row-class-name="tableRowClassName" :max-height="600">
        <el-table-column prop="ticketId" label="票号" width="100" fixed="left" />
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
              <div class="arrival-time">到达：{{ formatTime(row.arrivalTime) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="ticketPrice" label="票价" width="90" align="center">
          <template #default="{ row }">
            <div class="price">￥{{ row.ticketPrice }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="ticketStatus" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.ticketStatus)" size="small">
              {{ row.ticketStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button
                type="primary"
                size="small"
                @click="handleViewTicket(row)"
                v-if="row.ticketStatus === '未使用'"
              >
                查看车票
              </el-button>
              <el-button
                type="danger"
                size="small"
                @click="handleRefund(row)"
                v-if="row.ticketStatus === '未使用'"
              >
                退票
              </el-button>
              <el-button
                type="warning"
                size="small"
                @click="handleDeleteTicket(row)"
                v-if="row.ticketStatus === '已退票'"
              >
                删除
              </el-button>
              <el-button
                type="info"
                size="small"
                @click="handleViewTicket(row)"
                v-if="row.ticketStatus === '已使用' || row.ticketStatus === '已退票'"
              >
                查看详情
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 车票详情对话框 -->
    <el-dialog v-model="ticketDialogVisible" title="车票详情" width="500px">
      <div class="ticket-detail" v-if="currentTicket">
        <div class="ticket-header">
          <h3>铁路电子客票</h3>
          <div class="ticket-status">
            <el-tag :type="getStatusType(currentTicket.ticketStatus)" size="small">
              {{ currentTicket.ticketStatus }}
            </el-tag>
          </div>
        </div>
        <div class="ticket-content">
          <div class="journey-card">
            <div class="journey-header">
              <span class="train-number">{{ currentTicket.trainNumber }}</span>
              <span class="seat-type">{{ currentTicket.seatType }}</span>
            </div>
            <div class="journey-content">
              <div class="stations">
                <div class="station from-station">
                  <div class="station-name">{{ currentTicket.departureStation }}</div>
                  <div class="station-time">{{ formatTime(currentTicket.departureTime) }}</div>
                </div>
                <div class="journey-line">
                  <div class="line"></div>
                  <el-icon class="train-icon"><Promotion /></el-icon>
                </div>
                <div class="station to-station">
                  <div class="station-name">{{ currentTicket.arrivalStation }}</div>
                  <div class="station-time">{{ formatTime(currentTicket.arrivalTime) }}</div>
                </div>
              </div>
              <div class="seat-info">
                <span class="seat-label">座位：</span>
                <span class="seat-value">{{ currentTicket.seatNumber }}</span>
              </div>
            </div>
          </div>

          <div class="ticket-meta">
            <div class="meta-item">
              <span class="meta-label">票号：</span>
              <span class="meta-value">{{ currentTicket.ticketId }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">乘车人：</span>
              <span class="meta-value">{{ currentTicket.passengerName }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">票种：</span>
              <span class="meta-value">{{ currentTicket.ticketType }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">票价：</span>
              <span class="meta-value price">￥{{ currentTicket.ticketPrice }}</span>
            </div>
          </div>
        </div>
        <div class="ticket-footer" v-if="currentTicket.ticketStatus === '未使用'">
          <div class="ticket-qr">
            <div class="qr-placeholder">
              <div class="qr-text">电子票二维码</div>
              <div class="qr-hint">请向检票员出示</div>
            </div>
          </div>
          <div class="ticket-tips">
            <p>温馨提示：请提前30分钟到达车站，携带有效身份证件进站乘车。</p>
          </div>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="ticketDialogVisible = false">关闭</el-button>
          <el-button
            type="primary"
            @click="printTicket"
            v-if="currentTicket && currentTicket.ticketStatus === '未使用'"
          >
            打印车票
          </el-button>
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
import request from '../api/index.js'

const orderStore = useOrderStore()
const userStore = useUserStore()

const filterStatus = ref('')
const ticketDialogVisible = ref(false)
const currentTicket = ref(null)
const myTickets = ref([])

const filteredTickets = computed(() => {
  if (!filterStatus.value) {
    return myTickets.value
  }
  return myTickets.value.filter(ticket => ticket.ticketStatus === filterStatus.value)
})

const getStatusType = (status) => {
  const types = {
    '未使用': 'success',
    '已使用': 'info',
    '已退票': 'danger'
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

// 表格斑马纹
const tableRowClassName = ({ rowIndex }) => {
  return rowIndex % 2 === 1 ? 'even-row' : 'odd-row'
}

const handleViewTicket = (ticket) => {
  currentTicket.value = ticket
  ticketDialogVisible.value = true
}

const handleRefund = (ticket) => {
  ElMessageBox.confirm(
    `确定要退票吗？车次：${ticket.trainNumber}，票价：￥${ticket.ticketPrice}`,
    '确认退票',
    {
      confirmButtonText: '确认退票',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 调用后端退票接口
      const response = await request.post(`/tickets/${ticket.ticketId}/refund`)
      if (response && response.code === 200) {
        ElMessage.success('退票成功，退款将在3-7个工作日内退回原支付账户')
        // 重新加载车票列表
        await loadMyTickets()
      } else {
        ElMessage.error(response?.message || '退票失败')
      }
    } catch (error) {
      console.error('退票失败:', error)
      ElMessage.error('退票失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消退票
  })
}

const handleDeleteTicket = async (ticket) => {
  ElMessageBox.confirm(
    `确定要删除车票吗？车次：${ticket.trainNumber}`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 调用后端删除接口
      const response = await request.delete(`/tickets/${ticket.ticketId}`)
      if (response && response.code === 200) {
        ElMessage.success('车票删除成功')
        // 重新加载车票列表
        await loadMyTickets()
      } else {
        ElMessage.error(response?.message || '删除失败')
      }
    } catch (error) {
      console.error('删除车票失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消删除
  })
}

const printTicket = () => {
  ElMessage.success('车票打印指令已发送')
  // 这里可以添加实际的打印逻辑
}

// 加载我的车票列表
const loadMyTickets = async () => {
  try {
    const response = await request.get('/tickets/my')
    if (response && response.code === 200) {
      myTickets.value = response.data || []
    } else {
      ElMessage.error(response?.message || '获取车票列表失败')
    }
  } catch (error) {
    console.error('获取车票列表失败:', error)
    ElMessage.error('获取车票列表失败，请稍后重试')
  }
}

onMounted(() => {
  loadMyTickets()
})
</script>



<style scoped>
.my-tickets {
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

.arrival-time {
  font-size: 14px;
  color: #303133;
}

/* 票价样式 */
.price {
  font-weight: bold;
  color: #e6a23c;
}

/* 车票详情样式 */
.ticket-detail {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.ticket-header {
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: white;
  padding: 20px;
  text-align: center;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ticket-header h3 {
  margin: 0;
  font-size: 24px;
  font-weight: bold;
}

.ticket-status {
  background-color: rgba(255, 255, 255, 0.2);
  padding: 4px 12px;
  border-radius: 16px;
}

.ticket-content {
  padding: 20px;
  background-color: #fff;
}

/* 车票卡片样式 */
.journey-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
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

/* 车票元信息样式 */
.ticket-meta {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.meta-item {
  font-size: 14px;
  display: flex;
  align-items: center;
}

.meta-label {
  color: #606266;
  font-weight: 500;
  min-width: 60px;
}

.meta-value {
  color: #303133;
  flex: 1;
}

.meta-value.price {
  font-weight: bold;
  color: #e6a23c;
}

/* 车票底部样式 */
.ticket-footer {
  padding: 20px;
  background-color: #f5f7fa;
  text-align: center;
  border-top: 1px dashed #dcdfe6;
}

.ticket-qr {
  margin-bottom: 20px;
}

.qr-placeholder {
  width: 160px;
  height: 160px;
  background-color: #e4e7ed;
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #606266;
  border-radius: 8px;
  border: 1px dashed #c0c4cc;
}

.qr-text {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
}

.qr-hint {
  font-size: 12px;
  color: #909399;
}

.ticket-tips {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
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
  .action-buttons {
    flex-direction: column;
    gap: 4px;
  }

  .action-buttons .el-button {
    width: 100%;
  }

  .ticket-meta {
    grid-template-columns: 1fr;
  }

  .journey-header {
    flex-direction: column;
    gap: 8px;
    align-items: flex-start;
  }

  .stations {
    flex-direction: column;
    gap: 12px;
  }

  .journey-line {
    margin: 10px 0;
    width: 100%;
  }

  .line {
    width: 100%;
  }
}
</style>
