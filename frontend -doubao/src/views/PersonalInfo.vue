<template>
  <div class="personal-info">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>个人信息</h3>
          <el-button type="primary" @click="handleEdit" v-if="!isEditing">
            编辑
          </el-button>
        </div>
      </template>

      <el-form :model="form" label-width="120px" ref="formRef" v-if="isEditing">
        <el-form-item label="姓名" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>

        <el-form-item label="身份证号" prop="cardId">
          <el-input v-model="form.cardId" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>

        <el-form-item label="会员等级" prop="userLevel">
          <el-input v-model="form.userLevel" disabled />
        </el-form-item>

        <el-form-item label="注册日期" prop="registerDate">
          <el-input v-model="form.registerDate" disabled />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="loading">
            保存
          </el-button>
          <el-button @click="cancelEdit">
            取消
          </el-button>
        </el-form-item>
      </el-form>

      <div v-else class="info-display">
        <div class="info-item">
          <span class="label">姓名：</span>
          <span class="value">{{ userInfo.username }}</span>
        </div>
        <div class="info-item">
          <span class="label">身份证号：</span>
          <span class="value">{{ userInfo.cardId }}</span>
        </div>
        <div class="info-item">
          <span class="label">手机号：</span>
          <span class="value">{{ userInfo.phone }}</span>
        </div>
        <div class="info-item">
          <span class="label">邮箱：</span>
          <span class="value">{{ userInfo.email }}</span>
        </div>
        <div class="info-item">
          <span class="label">会员等级：</span>
          <span class="value">{{ userInfo.userLevel }}</span>
        </div>
        <div class="info-item">
          <span class="label">注册日期：</span>
          <span class="value">{{ userInfo.registerDate }}</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const formRef = ref(
    {
      rules: {
        username: [
          { required: true, message: '请输入姓名', trigger: 'blur' }
        ],
        cardId: [
          { required: true, message: '请输入身份证号', trigger: 'blur' }
        ],
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
            { type: 'number', message: '请输入正确的手机号', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
            { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
        ]
      }
    }
)
const isEditing = ref(false)
const loading = ref(false)

const userInfo = ref({
  username:"",
  cardId:"",
  phone:"",
  email:"",
  userLevel:"",
  registerDate:""
})
const form = reactive({
  username: '',
  cardId: '',
  phone: '',
  email: '',
  userLevel: '',
  registerDate: ''
})

const handleEdit = () => {
  isEditing.value = true
  Object.assign(form, userInfo.value)
}

const cancelEdit = () => {
  isEditing.value = false
}

const handleSave = async () => {
  loading.value = true
  try {
    userStore.updateUserInfo(form).then(res=>{
      if (res.code === 200) {
        ElMessage.success('更新成功')
        isEditing.value = false
        Object.assign(userInfo.value, form)
      } else {
        ElMessage.error(res.message)
      }
    })
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  userStore.fetchUserInfo().then(res=>{
    userInfo.value = res.data
  })
})
</script>

<style scoped>
.personal-info {
  max-width: 800px;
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

.info-display {
  padding: 10px 0;
}

.info-item {
  margin-bottom: 20px;
  font-size: 16px;
}

.info-item .label {
  display: inline-block;
  width: 120px;
  font-weight: bold;
  color: #606266;
}

.info-item .value {
  color: #303133;
}
</style>
