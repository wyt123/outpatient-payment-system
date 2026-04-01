<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" class="profile-tabs">
        <!-- 基本信息标签页 -->
        <el-tab-pane label="基本信息" name="basic">
          <div class="basic-info">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="用户名">
                {{ userInfo.username }}
              </el-descriptions-item>
              <el-descriptions-item label="真实姓名">
                {{ userInfo.realName }}
              </el-descriptions-item>
              <el-descriptions-item label="手机号码">
                {{ userInfo.phone || '未设置' }}
              </el-descriptions-item>
              <el-descriptions-item label="电子邮箱">
                {{ userInfo.email || '未设置' }}
              </el-descriptions-item>
              <el-descriptions-item label="用户角色">
                <el-tag :type="userInfo.role === 'admin' ? 'warning' : 'info'">
                  {{ userInfo.role === 'admin' ? '管理员' : '普通用户' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="账户状态">
                <el-tag :type="userInfo.status === 1 ? 'success' : 'danger'">
                  {{ userInfo.status === 1 ? '正常' : '禁用' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="最后登录时间">
                {{ userInfo.lastLoginTime || '首次登录' }}
              </el-descriptions-item>
              <el-descriptions-item label="最后登录IP">
                {{ userInfo.lastLoginIp || '未知' }}
              </el-descriptions-item>
              <el-descriptions-item label="创建时间" :span="2">
                {{ userInfo.createTime }}
              </el-descriptions-item>
            </el-descriptions>
            
            <div class="action-buttons">
              <el-button type="primary" @click="showEditDialog = true">
                <el-icon><Edit /></el-icon>
                编辑信息
              </el-button>
            </div>
          </div>
        </el-tab-pane>
        
        <!-- 修改密码标签页 -->
        <el-tab-pane label="修改密码" name="password">
          <div class="password-form">
            <el-form 
              ref="passwordFormRef" 
              :model="passwordForm" 
              :rules="passwordRules" 
              label-width="120px"
              class="password-form-inner"
            >
              <el-form-item label="当前密码" prop="oldPassword">
                <el-input 
                  v-model="passwordForm.oldPassword" 
                  type="password" 
                  placeholder="请输入当前密码"
                  show-password
                />
              </el-form-item>
              
              <el-form-item label="新密码" prop="newPassword">
                <el-input 
                  v-model="passwordForm.newPassword" 
                  type="password" 
                  placeholder="请输入新密码"
                  show-password
                />
              </el-form-item>
              
              <el-form-item label="确认新密码" prop="confirmPassword">
                <el-input 
                  v-model="passwordForm.confirmPassword" 
                  type="password" 
                  placeholder="请再次输入新密码"
                  show-password
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="changePassword" :loading="passwordLoading">
                  <el-icon><Key /></el-icon>
                  修改密码
                </el-button>
                <el-button @click="resetPasswordForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 编辑信息对话框 -->
    <el-dialog 
      v-model="showEditDialog" 
      title="编辑个人信息" 
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="editFormRef" 
        :model="editForm" 
        :rules="editRules" 
        label-width="80px"
      >
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="editForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        
        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号码" />
        </el-form-item>
        
        <el-form-item label="电子邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入电子邮箱" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="updateProfile" :loading="editLoading">
            保存
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Edit, Key } from '@element-plus/icons-vue'
import request from '@/utils/request'

// 获取路由实例
const router = useRouter()

// 当前激活的标签页
const activeTab = ref('basic')

// 用户信息
const userInfo = ref({})

// 编辑信息对话框
const showEditDialog = ref(false)
const editFormRef = ref()
const editLoading = ref(false)

// 编辑表单
const editForm = reactive({
  realName: '',
  phone: '',
  email: ''
})

// 编辑表单验证规则
const editRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的电子邮箱', trigger: 'blur' }
  ]
}

// 修改密码表单
const passwordFormRef = ref()
const passwordLoading = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 密码表单验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 获取用户信息
const getUserInfo = async () => {
  try {
    const response = await request({
      url: '/users/profile',
      method: 'get'
    })
    
    if (response.code === 200) {
      userInfo.value = response.data
      
      // 更新本地存储的用户信息
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
      
      // 初始化编辑表单
      editForm.realName = userInfo.value.realName || ''
      editForm.phone = userInfo.value.phone || ''
      editForm.email = userInfo.value.email || ''
    } else {
      // 如果API调用失败，回退到使用本地存储的用户信息
      const storedUserInfo = localStorage.getItem('userInfo')
      if (storedUserInfo) {
        userInfo.value = JSON.parse(storedUserInfo)
        
        // 初始化编辑表单
        editForm.realName = userInfo.value.realName || ''
        editForm.phone = userInfo.value.phone || ''
        editForm.email = userInfo.value.email || ''
      }
    }
  } catch (error) {
    console.error('获取用户信息失败', error)
    // 如果API调用失败，回退到使用本地存储的用户信息
    const storedUserInfo = localStorage.getItem('userInfo')
    if (storedUserInfo) {
      userInfo.value = JSON.parse(storedUserInfo)
      
      // 初始化编辑表单
      editForm.realName = userInfo.value.realName || ''
      editForm.phone = userInfo.value.phone || ''
      editForm.email = userInfo.value.email || ''
    }
  }
}

// 更新个人信息
const updateProfile = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
    editLoading.value = true
    
    const response = await request({
      url: '/users/profile',
      method: 'put',
      data: editForm
    })
    
    if (response.code === 200) {
      ElMessage.success('个人信息更新成功')
      
      // 更新本地存储的用户信息
      const updatedUserInfo = { ...userInfo.value, ...editForm }
      localStorage.setItem('userInfo', JSON.stringify(updatedUserInfo))
      userInfo.value = updatedUserInfo
      
      showEditDialog.value = false
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('更新个人信息失败', error)
    ElMessage.error('更新失败，请重试')
  } finally {
    editLoading.value = false
  }
}

// 修改密码
const changePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    passwordLoading.value = true
    
    const response = await request({
      url: '/users/password',
      method: 'put',
      data: {
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      }
    })
    
    if (response.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      
      // 延迟1秒后跳转到登录页
      setTimeout(() => {
        // 清除本地存储
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        
        // 跳转到登录页
        router.push('/login')
      }, 1000)
    } else {
      ElMessage.error(response.message || '密码修改失败')
    }
  } catch (error) {
    console.error('修改密码失败', error)
    ElMessage.error('密码修改失败，请重试')
  } finally {
    passwordLoading.value = false
  }
}

// 重置密码表单
const resetPasswordForm = () => {
  if (passwordFormRef.value) {
    passwordFormRef.value.resetFields()
  }
}

onMounted(() => {
  getUserInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.profile-card {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  font-size: 16px;
}

.profile-tabs {
  margin-top: 20px;
}

.basic-info {
  padding: 20px 0;
}

.action-buttons {
  margin-top: 20px;
  text-align: center;
}

.password-form {
  max-width: 500px;
  margin: 0 auto;
  padding: 20px 0;
}

.password-form-inner {
  padding: 0 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}
</style>