<template>
  <div class="payment-refund-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>缴退费管理</span>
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
          <el-form-item label="信息类型" class="search-item">
            <el-select v-model="searchForm.type" placeholder="请选择信息类型" clearable>
              <el-option label="收费详情" :value="1" />
              <el-option label="支付方式明细" :value="2" />
              <el-option label="退费信息明细" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="时间范围" class="search-item">
            <el-date-picker
              v-model="dateRange"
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
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格区域 -->
      <el-table :data="tableData" border style="width: 100%; table-layout: fixed;" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="cashierCode" label="收费员编号" width="120" />
        <el-table-column prop="patientName" label="患者姓名" width="120" />
        <el-table-column prop="windowCode" label="窗口编号" width="120" />
        <el-table-column prop="type" label="类型" width="140">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="总金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount ? scope.row.totalAmount.toFixed(2) : '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="remark" label="备注" width="150" />
        <el-table-column label="操作" min-width="1" width="*" class-name="flex-column">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleViewDetail(scope.row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.pageNum"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pagination.pageSize"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="缴退费详情"
      width="800px"
    >
      <div v-if="currentDetail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="收费员编号">{{ currentDetail.cashierCode }}</el-descriptions-item>
          <el-descriptions-item label="患者姓名">{{ currentDetail.patientName }}</el-descriptions-item>
          <el-descriptions-item label="窗口编号">{{ currentDetail.windowCode }}</el-descriptions-item>
          <el-descriptions-item label="类型">
            <el-tag :type="getTypeTagType(currentDetail.type)">
              {{ getTypeText(currentDetail.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="总金额">¥{{ currentDetail.totalAmount ? currentDetail.totalAmount.toFixed(2) : '0.00' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentDetail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ currentDetail.remark || '无' }}</el-descriptions-item>
        </el-descriptions>
        
        <!-- 详情信息 -->
        <div class="detail-info" v-if="detailInfo">
          <h4>{{ getTypeText(currentDetail.type) }}详情</h4>
          
          <!-- 收费详情 -->
          <div v-if="currentDetail.type === 1 && detailInfo.Detail">
            <el-table :data="detailInfo.Detail" border>
              <el-table-column prop="ItmDesc" label="项目描述" />
              <el-table-column prop="Qty" label="数量" />
              <el-table-column prop="Price" label="单价">
                <template #default="scope">
                  ¥{{ scope.row.Price ? scope.row.Price.toFixed(2) : '0.00' }}
                </template>
              </el-table-column>
              <el-table-column prop="Amount" label="金额">
                <template #default="scope">
                  ¥{{ scope.row.Amount ? scope.row.Amount.toFixed(2) : '0.00' }}
                </template>
              </el-table-column>
            </el-table>
          </div>
          
          <!-- 支付方式明细 -->
          <div v-else-if="currentDetail.type === 2">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="医保支付">
                ¥{{ (detailInfo.YbPayment || 0).toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="统筹支付">
                ¥{{ (detailInfo.TcPayment || 0).toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="微信支付">
                ¥{{ (detailInfo.WxPayment || 0).toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="支付宝支付">
                ¥{{ (detailInfo.ZfbPayment || 0).toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="银行卡支付">
                ¥{{ (detailInfo.YhkPayment || 0).toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="现金支付">
                ¥{{ (detailInfo.XjPayment || 0).toFixed(2) }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
          
          <!-- 退费信息明细 -->
          <div v-else-if="currentDetail.type === 3">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="医保退款">
                ¥{{ (detailInfo.YbPayment || 0).toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="统筹退款">
                ¥{{ (detailInfo.TcPayment || 0).toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="微信退款">
                ¥{{ (detailInfo.WxPayment || 0).toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="支付宝退款">
                ¥{{ (detailInfo.ZfbPayment || 0).toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="银行卡退款">
                ¥{{ (detailInfo.YhkPayment || 0).toFixed(2) }}
              </el-descriptions-item>
              <el-descriptions-item label="现金退款">
                ¥{{ (detailInfo.XjPayment || 0).toFixed(2) }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import axios from 'axios'

// 表格数据
const tableData = ref([])

// 选中的行
const selectedRows = ref([])

// 搜索表单
const searchForm = reactive({
  windowCode: '',
  cashierCode: '',
  patientName: '',
  type: null,
  startTime: null,
  endTime: null
})

// 日期范围
const dateRange = ref([])

// 分页信息
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

// 详情对话框
const detailDialogVisible = ref(false)
const currentDetail = ref(null)
const detailInfo = ref(null)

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

// 获取缴退费列表
const getPaymentRefundList = async () => {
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
    
    // 确保时间格式正确
    if (params.startTime) {
      params.startTime = formatDateTime(params.startTime)
    }
    if (params.endTime) {
      params.endTime = formatDateTime(params.endTime)
    }
    
    const response = await request.get('/payment-refund', { params })
    
    if (response.code === 200) {
      tableData.value = response.data.list
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.message || '获取缴退费列表失败')
    }
  } catch (error) {
    console.error('获取缴退费列表失败:', error)
    ElMessage.error('获取缴退费列表失败')
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNum = 1
  getPaymentRefundList()
}

// 重置搜索
const resetSearch = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = key === 'type' ? null : ''
  })
  dateRange.value = []
  pagination.pageNum = 1
  getPaymentRefundList()
}

// 日期范围变化
const handleDateRangeChange = (value) => {
  if (value && value.length === 2) {
    searchForm.startTime = value[0]
    searchForm.endTime = value[1]
  } else {
    searchForm.startTime = null
    searchForm.endTime = null
  }
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNum = 1
  getPaymentRefundList()
}

// 当前页改变
const handleCurrentChange = (page) => {
  pagination.pageNum = page
  getPaymentRefundList()
}

// 查看详情
const handleViewDetail = async (row) => {
  try {
    const response = await request.get(`/payment-refund/${row.id}`)
    
    if (response.code === 200) {
      currentDetail.value = response.data
      detailInfo.value = response.data.detailInfo ? JSON.parse(response.data.detailInfo) : null
      detailDialogVisible.value = true
    } else {
      ElMessage.error(response.message || '获取详情失败')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 导出Excel - 导出选中项
const handleExportSelected = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要导出的记录')
    return
  }
  
  await exportToFile(selectedRows.value.map(row => row.id))
}

// 导出Excel - 导出全部
const handleExportAll = async () => {
  await exportToFile()
}

// 通用导出函数
const exportToFile = async (ids = null) => {
  try {
    // 创建文件保存对话框
    const fileName = `缴退费信息_${new Date().toISOString().slice(0, 19).replace(/:/g, '')}.xlsx`
    
    // 获取token
    const token = localStorage.getItem('token')
    
    // 准备请求参数
    const params = ids ? { ids } : { ...searchForm }
    
    // 清除空值参数
    Object.keys(params).forEach(key => {
      if (params[key] === '' || params[key] === null) {
        delete params[key]
      }
    })
    
    // 确保时间格式正确
    if (params.startTime) {
      params.startTime = formatDateTime(params.startTime)
    }
    if (params.endTime) {
      params.endTime = formatDateTime(params.endTime)
    }
    
    // 使用原始axios请求，避免响应拦截器处理
    const response = await axios.get('/api/payment-refund/export', { 
      params,
      headers: {
        'Authorization': `Bearer ${token}`
      },
      responseType: 'blob'
    })
    
    // 创建下载链接并触发下载
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', fileName)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 表格选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 获取类型文本
const getTypeText = (type) => {
  const typeMap = {
    1: '收费详情',
    2: '支付方式明细',
    3: '退费信息明细'
  }
  return typeMap[type] || '未知'
}

// 获取类型标签颜色
const getTypeTagType = (type) => {
  const typeMap = {
    1: 'success',
    2: 'primary',
    3: 'warning'
  }
  return typeMap[type] || 'info'
}

// 页面加载时获取数据
onMounted(() => {
  getPaymentRefundList()
})
</script>

<style scoped>
.payment-refund-management {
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

/* 确保操作列按钮居中显示 */
:deep(.flex-column .cell) {
  display: flex;
  justify-content: center;
}

.detail-info {
  margin-top: 20px;
}

.detail-info h4 {
  margin-bottom: 10px;
  color: #409EFF;
}
</style>