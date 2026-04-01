<template>
  <div class="window-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>窗口管理</span>
          <el-button type="primary" @click="handleAdd">新增窗口</el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <div class="search-form">
        <el-form :inline="true" :model="searchForm" class="search-form-content">
          <el-form-item label="窗口编号" class="search-item">
            <el-input v-model="searchForm.windowCode" placeholder="请输入窗口编号" clearable />
          </el-form-item>
          <el-form-item label="窗口名称" class="search-item">
            <el-input v-model="searchForm.windowName" placeholder="请输入窗口名称" clearable />
          </el-form-item>
          <el-form-item label="收费窗口IP" class="search-item">
            <el-input v-model="searchForm.cashierIpAddress" placeholder="请输入收费窗口IP" clearable />
          </el-form-item>
          <el-form-item label="显示屏IP" class="search-item">
            <el-input v-model="searchForm.displayIpAddress" placeholder="请输入显示屏IP" clearable />
          </el-form-item>
          <el-form-item label="在线状态" class="search-item">
            <el-select v-model="searchForm.onlineStatus" placeholder="请选择在线状态" clearable>
              <el-option label="离线" :value="0" />
              <el-option label="在线" :value="1" />
            </el-select>
          </el-form-item>
          <el-form-item class="search-buttons">
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格区域 -->
      <el-table :data="tableData" border style="width: 100%; table-layout: fixed;">
        <el-table-column prop="windowCode" label="窗口编号" width="120" />
        <el-table-column prop="windowName" label="窗口名称" width="150" />
        <el-table-column prop="location" label="窗口位置" width="150" />
        <el-table-column prop="cashierIpAddress" label="收费窗口IP" width="140" />
        <el-table-column prop="displayIpAddress" label="显示屏IP" width="140" />
        <el-table-column prop="onlineStatus" label="在线状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.onlineStatus === 1 ? 'success' : 'danger'">
              {{ scope.row.onlineStatus === 1 ? '在线' : '离线' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="remark" label="备注" width="200" />
        <el-table-column label="操作" min-width="1" width="*" class-name="flex-column">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="success" size="small" @click="handleRefresh(scope.row)" :loading="scope.row.refreshing">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页区域 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        style="max-width: 500px"
      >
        <el-form-item label="窗口编号" prop="windowCode">
          <el-input v-model="form.windowCode" placeholder="请输入窗口编号" />
        </el-form-item>
        <el-form-item label="窗口名称" prop="windowName">
          <el-input v-model="form.windowName" placeholder="请输入窗口名称" />
        </el-form-item>
        <el-form-item label="窗口位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入窗口位置" />
        </el-form-item>
        <el-form-item label="收费窗口IP" prop="cashierIpAddress">
          <el-input v-model="form.cashierIpAddress" placeholder="请输入收费窗口IP地址" />
        </el-form-item>
        <el-form-item label="显示屏IP" prop="displayIpAddress">
          <el-input v-model="form.displayIpAddress" placeholder="请输入显示屏IP地址" />
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'

// 表格数据
const tableData = ref([])

// 搜索表单
const searchForm = reactive({
  windowCode: '',
  windowName: '',
  cashierIpAddress: '',
  displayIpAddress: '',
  onlineStatus: null
})

// 分页信息
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const currentId = ref(null)

// 表单引用
const formRef = ref()

// 表单数据
const form = reactive({
  windowCode: '',
  windowName: '',
  location: '',
  cashierIpAddress: '',
  displayIpAddress: '',
  remark: ''
})

// 表单验证规则
const rules = {
  windowCode: [
    { required: true, message: '请输入窗口编号', trigger: 'blur' }
  ],
  cashierIpAddress: [
    { required: true, message: '请输入收费窗口IP地址', trigger: 'blur' },
    { pattern: /^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/, message: 'IP地址格式不正确', trigger: 'blur' }
  ],
  displayIpAddress: [
    { required: true, message: '请输入显示屏IP地址', trigger: 'blur' },
    { pattern: /^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/, message: 'IP地址格式不正确', trigger: 'blur' }
  ]
}

// 获取窗口列表
const getWindowList = async () => {
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    
    // 清除空值参数
    Object.keys(params).forEach(key => {
      if (params[key] === '' || params[key] === null) {
        delete params[key]
      }
    })
    
    const response = await request.get('/windows', { params })
    
    if (response.code === 200) {
      tableData.value = response.data.list
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.message || '获取窗口列表失败')
    }
  } catch (error) {
    console.error('获取窗口列表失败:', error)
    ElMessage.error('获取窗口列表失败')
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNum = 1
  getWindowList()
}

// 重置搜索
const resetSearch = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = key === 'onlineStatus' ? null : ''
  })
  pagination.pageNum = 1
  getWindowList()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNum = 1
  getWindowList()
}

// 当前页改变
const handleCurrentChange = (page) => {
  pagination.pageNum = page
  getWindowList()
}

// 新增窗口
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增窗口'
  dialogVisible.value = true
  resetForm()
}

// 编辑窗口
const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑窗口'
  dialogVisible.value = true
  currentId.value = row.id
  
  // 填充表单数据
  Object.keys(form).forEach(key => {
    form[key] = row[key] !== undefined ? row[key] : ''
  })
}

// 刷新窗口在线状态
const handleRefresh = async (row) => {
  try {
    // 设置刷新状态
    row.refreshing = true
    
    const response = await request.post(`/window-online-status/check/${row.id}`)
    
    if (response.code === 200) {
      const isOnline = response.data
      ElMessage.success(`窗口"${row.windowName}"状态已更新为：${isOnline ? '在线' : '离线'}`)
      
      // 刷新列表数据
      getWindowList()
    } else {
      ElMessage.error(response.message || '刷新失败')
    }
  } catch (error) {
    console.error('刷新窗口在线状态失败:', error)
    ElMessage.error('刷新窗口在线状态失败')
  } finally {
    // 清除刷新状态
    if (row.refreshing !== undefined) {
      row.refreshing = false
    }
  }
}


// 删除窗口
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除窗口"${row.windowName}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.delete(`/windows/${row.id}`)
      
      if (response.code === 200) {
          ElMessage.success('删除成功')
          getWindowList()
        } else {
          ElMessage.error(response.message || '删除失败')
        }
    } catch (error) {
      console.error('删除窗口失败:', error)
      ElMessage.error('删除窗口失败')
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let response
        
        if (isEdit.value) {
          // 更新窗口
          response = await request.put(`/windows/${currentId.value}`, form)
        } else {
          // 新增窗口
          response = await request.post('/windows', form)
        }
        
        if (response.code === 200) {
          ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
          dialogVisible.value = false
          getWindowList()
        } else {
          ElMessage.error(response.message || (isEdit.value ? '更新失败' : '新增失败'))
        }
      } catch (error) {
        console.error(isEdit.value ? '更新窗口失败:' : '新增窗口失败:', error)
        ElMessage.error(isEdit.value ? '更新窗口失败' : '新增窗口失败')
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.keys(form).forEach(key => {
    form[key] = ''
  })
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 对话框关闭事件
const handleDialogClose = () => {
  resetForm()
}

// 页面加载时获取数据
onMounted(() => {
  getWindowList()
})
</script>

<style scoped>
.window-management {
  padding: 20px;
  height: calc(100vh - 140px);
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.search-form-content {
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
  width: 100%;
}

.search-form-content .search-item {
  flex: 1;
  margin-bottom: 0;
  margin-right: 16px;
}

.search-form-content .search-buttons {
  flex: 0 0 auto;
  margin-bottom: 0;
  margin-left: 10px;
  white-space: nowrap;
}

.search-form-content .el-form-item__label {
  min-width: 80px;
}

.search-form-content .el-input,
.search-form-content .el-select {
  width: 100%;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.el-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

:deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

:deep(.el-table) {
  flex: 1;
}

:deep(.el-pagination) {
  justify-content: center;
}

/* 让操作列填充剩余空间 */
:deep(.flex-column .cell) {
  display: flex;
  justify-content: center;
}
</style>