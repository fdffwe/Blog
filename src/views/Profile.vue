<template>
  <div class="profile">
    <div class="page-header">
      <h2>个人中心</h2>
    </div>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="profile-card">
          <div class="avatar-section">
            <el-avatar :size="100" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
            <h3>{{ userInfo?.nickname }}</h3>
            <p class="username">@{{ userInfo?.username }}</p>
          </div>
          
          <el-divider />
          
          <div class="info-section">
            <div class="info-item">
              <span class="label">角色：</span>
              <el-tag :type="userInfo?.role === 1 ? 'danger' : 'primary'">
                {{ userInfo?.role === 1 ? '管理员' : '普通用户' }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="label">状态：</span>
              <el-tag :type="userInfo?.status === 1 ? 'success' : 'danger'">
                {{ userInfo?.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>修改信息</span>
          </template>
          
          <el-form
            ref="formRef"
            :model="profileForm"
            :rules="formRules"
            label-width="100px"
          >
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="profileForm.oldPassword"
                type="password"
                placeholder="请输入原密码（修改密码时必填）"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="profileForm.newPassword"
                type="password"
                placeholder="请输入新密码（选填）"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="profileForm.confirmPassword"
                type="password"
                placeholder="请确认新密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="updateProfile" :loading="updating">
                保存修改
              </el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { updateProfile as updateProfileApi } from '@/api/auth'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref()

const updating = ref(false)
const userInfo = computed(() => authStore.userInfo)

const profileForm = reactive({
  nickname: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const formRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { max: 50, message: '昵称不能超过50个字符', trigger: 'blur' }
  ],
  oldPassword: [
    { validator: validateOldPassword, trigger: 'blur' }
  ],
  newPassword: [
    { validator: validateNewPassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

function validateOldPassword(rule: any, value: string, callback: any) {
  if ((profileForm.newPassword || profileForm.confirmPassword) && !value) {
    callback(new Error('修改密码时需要输入原密码'))
  } else {
    callback()
  }
}

function validateNewPassword(rule: any, value: string, callback: any) {
  if (profileForm.oldPassword && !value) {
    callback(new Error('请输入新密码'))
  } else if (value && value.length < 6) {
    callback(new Error('新密码至少6个字符'))
  } else {
    callback()
  }
}

function validateConfirmPassword(rule: any, value: string, callback: any) {
  if (profileForm.newPassword && !value) {
    callback(new Error('请确认新密码'))
  } else if (profileForm.newPassword !== value) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

onMounted(() => {
  if (userInfo.value) {
    profileForm.nickname = userInfo.value.nickname
  }
})

const updateProfile = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    updating.value = true

    // 调用后端 API 更新用户信息（昵称 + 可选改密码）
    await updateProfileApi({
      nickname: profileForm.nickname,
      oldPassword: profileForm.oldPassword,
      newPassword: profileForm.newPassword
    })

    // 更新本地用户信息
    if (authStore.userInfo) {
      authStore.userInfo.nickname = profileForm.nickname
      localStorage.setItem('userInfo', JSON.stringify(authStore.userInfo))
    }

    ElMessage.success('更新成功')

    // 清空密码字段
    profileForm.oldPassword = ''
    profileForm.newPassword = ''
    profileForm.confirmPassword = ''
  } catch (error) {
    console.error('更新个人信息失败:', error)
    ElMessage.error('更新个人信息失败')
  } finally {
    updating.value = false
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
  if (userInfo.value) {
    profileForm.nickname = userInfo.value.nickname
  }
}
</script>

<style scoped>
.profile {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #333;
}

.profile-card {
  text-align: center;
}

.avatar-section {
  padding: 20px 0;
}

.avatar-section h3 {
  margin: 16px 0 8px 0;
  color: #333;
}

.username {
  color: #666;
  font-size: 14px;
  margin: 0;
}

.info-section {
  padding: 0 20px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.info-item .label {
  color: #666;
}
</style>