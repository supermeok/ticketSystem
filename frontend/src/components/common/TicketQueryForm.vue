<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <h3>车票查询</h3>
      </div>
    </template>
    
    <el-form :model="queryForm" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="出发站">
            <el-select
              v-model="queryForm.departureStation"
              placeholder="请选择出发站"
              filterable
              clearable
              style="width: 100%"
            >
              <el-option
                v-for="station in stations"
                :key="station.stationId"
                :label="station.stationName"
                :value="station.stationName"
              />
            </el-select>
          </el-form-item>
        </el-col>
        
        <el-col :span="8">
          <el-form-item label="到达站">
            <el-select
              v-model="queryForm.arrivalStation"
              placeholder="请选择到达站"
              filterable
              clearable
              style="width: 100%"
            >
              <el-option
                v-for="station in stations"
                :key="station.stationId"
                :label="station.stationName"
                :value="station.stationName"
              />
            </el-select>
          </el-form-item>
        </el-col>
        
        <el-col :span="8">
          <el-form-item label="出发日期">
            <el-date-picker
              v-model="queryForm.departureDate"
              type="date"
              placeholder="请选择出发日期"
              style="width: 100%"
              :disabled-date="disabledDate"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="车次类型">
            <el-select
              v-model="queryForm.trainType"
              placeholder="请选择车次类型"
              clearable
              style="width: 100%"
            >
              <el-option label="全部" value="" />
              <el-option label="高铁" value="高铁" />
              <el-option label="动车" value="动车" />
              <el-option label="普通列车" value="普通列车" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item>
        <el-button type="primary" @click="handleQuery" :loading="loading">
          查询
        </el-button>
        <el-button @click="handleReset">
          重置
        </el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useTicketStore } from '../../stores/ticket'

const emit = defineEmits(['query'])

const ticketStore = useTicketStore()
const queryForm = ref({
  departureStation: '',
  arrivalStation: '',
  departureDate: '',
  trainType: ''
})

const stations = ref([])
const loading = ref(false)

const disabledDate = (time) => {
  // 只能选择今天及以后的日期
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

const handleQuery = async () => {
  loading.value = true
  try {
    // 延迟一下，模拟网络请求
    setTimeout(() => {
      emit('query', { ...queryForm.value })
      loading.value = false
    }, 300)
  } catch (error) {
    console.error('查询失败:', error)
    loading.value = false
  }
}

const handleReset = () => {
  queryForm.value = {
    departureStation: '',
    arrivalStation: '',
    departureDate: '',
    trainType: ''
  }
  emit('query', { ...queryForm.value })
}

onMounted(() => {
  // 从store获取车站列表
  stations.value = ticketStore.fetchStations()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  color: #303133;
}
</style>