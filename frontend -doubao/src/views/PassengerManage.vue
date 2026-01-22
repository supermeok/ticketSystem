<template>
  <div class="passenger-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>乘车人管理</h3>
          <el-button type="primary" @click="handleAdd">
            添加乘车人
          </el-button>
        </div>
      </template>

      <el-table :data="passengerList" style="width: 100%" :row-class-name="tableRowClassName">
        <el-table-column prop="passengerName" label="姓名" />
        <el-table-column prop="idCard" label="身份证号" >
          <template #default="{ row }">
            {{ desensitizeIdCard(row.idCard) }}
          </template>
        </el-table-column>
        <el-table-column prop="passengerPhone" label="手机号">
          <template #default="{ row }">
            {{ desensitizePhone(row.passengerPhone) }}
          </template>
        </el-table-column>
        <el-table-column prop="passengerEmail" label="邮箱" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑乘车人对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="100px" ref="formRef" :rules="rules">
        <el-form-item label="姓名" prop="passengerName" required>
          <el-input v-model="form.passengerName" />
        </el-form-item>

        <el-form-item label="身份证号" prop="idCard" required>
          <el-input v-model="form.idCard" maxlength="18" show-word-limit />
        </el-form-item>

        <el-form-item label="手机号" prop="passengerPhone" required>
          <el-input v-model="form.passengerPhone" maxlength="11" show-word-limit />
        </el-form-item>

        <el-form-item label="邮箱" prop="passengerEmail">
          <el-input v-model="form.passengerEmail" type="email" />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            确认
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()

const passengerList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const loading = ref(false)
const isEditing = ref(false)
const currentPassengerId = ref(null)

const form = reactive({
  passengerName: '',
  idCard: '',
  passengerPhone: '',
  passengerEmail: ''
})

const formRef = ref(null)

// 身份证脱敏显示
const desensitizeIdCard = (idCard) => {
  if (!idCard || idCard.length < 15) return idCard
  return idCard.substring(0, 3) + '************' + idCard.substring(idCard.length - 4)
}

// 手机号脱敏显示
const desensitizePhone = (phone) => {
  if (!phone || phone.length < 7) return phone
  return phone.substring(0, 3) + '****' + phone.substring(phone.length - 4)
}

// 表单验证规则
const rules = {
  passengerName: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '长度在 2 到 10 个字符', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '身份证号格式不正确', trigger: 'blur' }
  ],
  passengerPhone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  passengerEmail: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

// 给表格行添加类名
const tableRowClassName = ({ rowIndex }) => {
  return rowIndex % 2 === 1 ? 'even-row' : 'odd-row'
}

const handleAdd = () => {
  dialogTitle.value = '添加乘车人'
  isEditing.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑乘车人'
  isEditing.value = true
  currentPassengerId.value = row.id
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除乘车人"${row.passenger_name}"吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    const result = await userStore.deletePassengerInfo(row.id)
    if (result.success) {
      ElMessage.success('删除成功')
      passengerList.value = userStore.passengerList
    } else {
      ElMessage.error(result.message || '删除失败')
    }
  })
}

const handleSubmit = async () => {
  // 验证表单
  if (!formRef.value) return

  const valid = await formRef.value.validate()
  if (!valid) return

  loading.value = true
  try {
    if (isEditing.value) {
      // 编辑逻辑
      userStore.updatePassengerInfo(form).then(res=>{
        if (res.code === 200) {
          ElMessage.success('更新成功')
          dialogVisible.value = false
           userStore.fetchPassengerList().then(res=>{
    passengerList.value = res.data
  })
        } else {
          ElMessage.error(res.message)
        }
      })
    } else {
      // 添加逻辑
      userStore.addPassengerInfo(form).then(res=>{
        if (res.code === 200) {
          ElMessage.success('添加成功')
          dialogVisible.value = false
           userStore.fetchPassengerList().then(res=>{
    passengerList.value = res.data
  })
        } else {
          ElMessage.error(res.message)
        }
      })

    }
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.passengerName = ''
  form.idCard = ''
  form.passengerPhone = ''
  form.passengerEmail = ''
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

onMounted(() => {
  userStore.fetchPassengerList().then(res=>{
    passengerList.value = res.data
  })
})
</script>

<style scoped>
.passenger-manage {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
}

/* 表格斑马纹样式 */
:deep(.el-table .even-row) {
  background-color: #f8f9fa;
}

:deep(.el-table .odd-row) {
  background-color: #ffffff;
}
</style>