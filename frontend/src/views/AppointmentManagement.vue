<template>
  <div class="appointment-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约管理</span>
          <div class="export-buttons">
            <el-button type="primary" @click="handleExportSelected" :disabled="selectedRows.length === 0">导出选中</el-button>
            <el-button type="success" @click="handleExportAll">导出全部</el-button>
          </div>
        </div>
      </template>

      <!-- 搜索区域 -->
      <div class="search-form">
        <el-form :inline="true" :model="searchForm" class="search-form-content">
          <el-form-item label="窗口编号" class="search-item">
            <el-input v-model="searchForm.windowCode" placeholder="请输入窗口编号" clearable />
          </el-form-item>
          <el-form-item label="收费员编号" class="search-item">
            <el-input v-model="searchForm.cashierCode" placeholder="请输入收费员编号" clearable />
          </el-form-item>
          <el-form-item label="患者姓名" class="search-item">
            <el-input v-model="searchForm.patientName" placeholder="请输入患者姓名" clearable />
          </el-form-item>
          <el-form-item label="预约时间" class="search-item">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DD HH:mm:ss"
              @change="handleDateRangeChange"
            />
          </el-form-item>
          <el-form-item class="search-buttons">
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格区域 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="cashierCode" label="收费员编号" width="120" />
        <el-table-column prop="patientName" label="患者姓名" width="120" />
        <el-table-column prop="windowCode" label="窗口编号" width="120" />
        <el-table-column prop="appointmentTime" label="预约时间" width="180" />
        <el-table-column prop="detailInfo" label="预约详情" min-width="300">
          <template #default="scope">
            <div class="detail-info">
              <el-button type="primary" size="small" @click="showAppointmentDetail(scope.row)">查看详情</el-button>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="remark" label="备注" width="200" />
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 预约详情弹窗 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="预约详情"
      width="600px"
      :close-on-click-modal="false"
    >
      <div class="appointment-detail" v-if="currentAppointment">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="预约项目">
            {{ currentAppointment.appointmentItem || '未设置' }}
          </el-descriptions-item>
          <el-descriptions-item label="预约地点">
            {{ currentAppointment.location || '未设置' }}
          </el-descriptions-item>
          <el-descriptions-item label="预约日期">
            {{ currentAppointment.appointmentDate || '未设置' }}
          </el-descriptions-item>
          <el-descriptions-item label="预约时间">
            {{ formatAppointmentTime(currentAppointment.appointmentTimeStart, currentAppointment.appointmentTimeEnd) }}
          </el-descriptions-item>
          <el-descriptions-item label="注意事项" :span="2">
            {{ currentAppointment.notes || '无' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <!-- 错误信息显示 -->
        <div class="error-message" v-if="currentAppointment.errorMessage">
          <el-alert
            title="提示"
            type="error"
            :description="currentAppointment.errorMessage"
            show-icon
            :closable="false"
          />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import axios from 'axios'

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const selectedRows = ref([])

// 预约详情相关
const detailDialogVisible = ref(false)
const currentAppointment = ref(null)

// 搜索表单
const searchForm = reactive({
  windowCode: '',
  cashierCode: '',
  patientName: '',
  dateRange: null,
  startTime: '',
  endTime: ''
})

// 分页数据
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

// 格式化日期时间
const formatDateTime = (date) => {
  if (!date) return null
  
  // 如果已经是字符串格式，尝试解析并重新格式化
  if (typeof date === 'string') {
    // 如果已经是正确的格式，直接返回
    if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/.test(date)) {
      return date
    }
    
    // 尝试解析各种可能的日期格式
    let parsedDate
    try {
      // 尝试直接解析
      parsedDate = new Date(date)
    } catch (e) {
      console.error('日期解析失败:', date, e)
      return null
    }
    
    // 检查解析是否成功
    if (isNaN(parsedDate.getTime())) {
      console.error('无效的日期格式:', date)
      return null
    }
    
    // 格式化为 yyyy-MM-dd HH:mm:ss
    const year = parsedDate.getFullYear()
    const month = String(parsedDate.getMonth() + 1).padStart(2, '0')
    const day = String(parsedDate.getDate()).padStart(2, '0')
    const hours = String(parsedDate.getHours()).padStart(2, '0')
    const minutes = String(parsedDate.getMinutes()).padStart(2, '0')
    const seconds = String(parsedDate.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  }
  
  // 如果是Date对象，格式化为 yyyy-MM-dd HH:mm:ss
  if (date instanceof Date) {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  }
  
  return null
}

// 处理日期范围变化
const handleDateRangeChange = (value) => {
  if (value && value.length === 2) {
    searchForm.startTime = value[0]
    searchForm.endTime = value[1]
  } else {
    searchForm.startTime = ''
    searchForm.endTime = ''
  }
}

// 显示预约详情
const showAppointmentDetail = (row) => {
  try {
    // 解析预约详情JSON
    const detailInfo = JSON.parse(row.detailInfo || '{}')
    
    // 设置当前预约详情
    currentAppointment.value = {
      appointmentItem: detailInfo.appointmentItem || '',
      appointmentDate: detailInfo.appointmentDate || '',
      appointmentTimeStart: detailInfo.appointmentTimeStart || '',
      appointmentTimeEnd: detailInfo.appointmentTimeEnd || '',
      location: detailInfo.location || '',
      notes: detailInfo.notes || '',
      errorMessage: detailInfo.errorMessage || null
    }
    
    // 显示详情弹窗
    detailDialogVisible.value = true
  } catch (error) {
    console.error('解析预约详情失败:', error)
    ElMessage.error('预约详情格式错误')
  }
}

// 格式化预约时间
const formatAppointmentTime = (startTime, endTime) => {
  if (!startTime && !endTime) return '未设置'
  if (!startTime) return `结束时间: ${endTime}`
  if (!endTime) return `开始时间: ${startTime}`
  return `${startTime} - ${endTime}`
}

// 格式化预约详情信息
const formatDetailInfo = (detailInfo) => {
  if (!detailInfo) return ''
  
  try {
    // 尝试解析JSON格式的详情信息
    const detail = JSON.parse(detailInfo)
    
    if (detail.tests && Array.isArray(detail.tests)) {
      return detail.tests.map(test => {
        return `${test.name || ''} (${test.specification || ''}) - 价格: ${(test.price || 0).toFixed(2)}元, 数量: ${test.quantity || 0}`
      }).join('\n')
    }
    
    return detailInfo
  } catch (e) {
    // 解析失败时返回原始字符串
    return detailInfo
  }
}

// 获取预约列表数据
const fetchAppointmentList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      orderBy: 'appointment_time',
      orderDirection: 'desc'
    }
    
    // 添加搜索条件
    if (searchForm.windowCode) {
      params.windowCode = searchForm.windowCode
    }
    if (searchForm.cashierCode) {
      params.cashierCode = searchForm.cashierCode
    }
    if (searchForm.patientName) {
      params.patientName = searchForm.patientName
    }
    if (searchForm.startTime) {
      params.startTime = formatDateTime(searchForm.startTime)
    }
    if (searchForm.endTime) {
      params.endTime = formatDateTime(searchForm.endTime)
    }
    
    const response = await request({
      url: '/appointment',
      method: 'get',
      params
    })
    
    if (response.code === 200) {
      tableData.value = response.data.list || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.message || '获取预约列表失败')
    }
  } catch (error) {
    console.error('获取预约列表失败:', error)
    ElMessage.error('获取预约列表失败')
  } finally {
    loading.value = false
  }
}

// 处理搜索
const handleSearch = () => {
  pagination.pageNum = 1
  fetchAppointmentList()
}

// 处理重置
const handleReset = () => {
  searchForm.windowCode = ''
  searchForm.cashierCode = ''
  searchForm.patientName = ''
  searchForm.dateRange = null
  searchForm.startTime = ''
  searchForm.endTime = ''
  pagination.pageNum = 1
  fetchAppointmentList()
}

// 处理表格选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 处理分页大小变化
const handleSizeChange = (val) => {
  pagination.pageSize = val
  pagination.pageNum = 1
  fetchAppointmentList()
}

// 处理当前页变化
const handleCurrentChange = (val) => {
  pagination.pageNum = val
  fetchAppointmentList()
}

// 导出选中的预约记录
const handleExportSelected = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要导出的记录')
    return
  }
  
  try {
    await ElMessageBox.confirm('确认导出选中的预约记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const ids = selectedRows.value.map(row => row.id).join(',')
    
    // 使用原生axios进行文件下载
    const token = localStorage.getItem('token')
    
    await axios({
      url: '/api/appointment/export',
      method: 'post',
      data: { ids },
      responseType: 'blob',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    }).then(response => {
      // 创建下载链接
      const url = window.URL.createObjectURL(new Blob([response.data]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', `预约信息_${new Date().toISOString().slice(0, 19).replace(/:/g, '-')}.xlsx`)
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
      
      ElMessage.success('导出成功')
    }).catch(error => {
      console.error('导出失败:', error)
      ElMessage.error('导出失败')
    })
  } catch (error) {
    if (error !== 'cancel') {
      console.error('导出失败:', error)
      ElMessage.error('导出失败')
    }
  }
}

// 导出全部预约记录
const handleExportAll = async () => {
  try {
    await ElMessageBox.confirm('确认导出全部预约记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 使用原生axios进行文件下载
    const token = localStorage.getItem('token')
    
    await axios({
      url: '/api/appointment/export',
      method: 'post',
      responseType: 'blob',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    }).then(response => {
      // 创建下载链接
      const url = window.URL.createObjectURL(new Blob([response.data]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', `预约信息_全部_${new Date().toISOString().slice(0, 19).replace(/:/g, '-')}.xlsx`)
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
      
      ElMessage.success('导出成功')
    }).catch(error => {
      console.error('导出失败:', error)
      ElMessage.error('导出失败')
    })
  } catch (error) {
    if (error !== 'cancel') {
      console.error('导出失败:', error)
      ElMessage.error('导出失败')
    }
  }
}

// 组件挂载时获取数据
onMounted(() => {
  fetchAppointmentList()
})
</script>

<style scoped>
.appointment-management {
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

.export-buttons {
  display: flex;
  gap: 10px;
}

.search-form {
  margin-bottom: 20px;
}

.search-form-content {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  width: 100%;
}

.search-form-content .search-item {
  flex: 1;
  min-width: 200px;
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
.search-form-content .el-select,
.search-form-content .el-date-picker {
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

.detail-info {
  white-space: pre-line;
  max-height: 100px;
  overflow-y: auto;
}

.appointment-detail {
  margin-bottom: 20px;
}

.error-message {
  margin-top: 20px;
}
</style>