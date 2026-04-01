<template>
  <div class="dashboard-container">
    <!-- 日期选择区域 -->
    <el-card class="date-selector-card">
      <div class="date-selector-content">
        <div class="date-selector-left">
          <span class="date-label">统计日期：</span>
          <el-date-picker
            v-model="selectedDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :clearable="true"
            :editable="false"
            size="default"
            style="width: 200px"
            @change="handleDateChange"
          />
          <el-button
            type="primary"
            :icon="Calendar"
            size="default"
            @click="selectToday"
            style="margin-left: 10px"
          >
            今日
          </el-button>
        </div>
        <div class="date-selector-right">
          <el-tag v-if="selectedDate" type="info" size="large">
            <el-icon style="margin-right: 5px"><Clock /></el-icon>
            {{ formatDateDisplay(selectedDate) }}
          </el-tag>
          <el-tag v-else type="success" size="large">
            <el-icon style="margin-right: 5px"><Clock /></el-icon>
            今日数据
          </el-tag>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon payment-icon">
              <el-icon size="40"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatAmount(statistics.todayPaymentAmount) }}</div>
              <div class="stat-label">{{ selectedDate ? '缴费总额' : '今日缴费总额' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon refund-icon">
              <el-icon size="40"><RefreshLeft /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todayRefundCount || 0 }}</div>
              <div class="stat-label">{{ selectedDate ? '退费笔数' : '今日退费笔数' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon payment-count-icon">
              <el-icon size="40"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todayPaymentCount || 0 }}</div>
              <div class="stat-label">{{ selectedDate ? '缴费笔数' : '今日缴费笔数' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon appointment-icon">
              <el-icon size="40"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todayAppointmentCount || 0 }}</div>
              <div class="stat-label">{{ selectedDate ? '预约检测' : '今日预约检测' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card class="cashier-stat-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><DataAnalysis /></el-icon>
                收费员业务量统计
              </span>
              <el-button type="primary" size="small" @click="refreshData">
                <el-icon><Refresh /></el-icon>
                刷新数据
              </el-button>
            </div>
          </template>
          <el-table 
            :data="statistics.cashierStatistics" 
            class="cashier-table"
            v-loading="loading"
            :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: '600' }"
            :cell-style="{ padding: '12px 0' }"
            stripe
            border
          >
            <el-table-column 
              prop="cashierCode" 
              label="收费员编码" 
              min-width="110"
              align="center"
              show-overflow-tooltip
            />
            <el-table-column 
              prop="cashierName" 
              label="收费员姓名" 
              min-width="110"
              align="center"
              show-overflow-tooltip
            />
            <el-table-column 
              prop="paymentCount" 
              label="缴费笔数" 
              min-width="100"
              align="right"
            >
              <template #default="scope">
                <span class="number-cell">{{ scope.row.paymentCount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column 
              prop="paymentAmount" 
              label="缴费金额" 
              min-width="140"
              align="right"
            >
              <template #default="scope">
                <span class="amount-cell">{{ formatAmount(scope.row.paymentAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column 
              prop="refundCount" 
              label="退费笔数" 
              min-width="100"
              align="right"
            >
              <template #default="scope">
                <span class="number-cell">{{ scope.row.refundCount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column 
              prop="refundAmount" 
              label="退费金额" 
              min-width="140"
              align="right"
            >
              <template #default="scope">
                <span class="amount-cell">{{ formatAmount(scope.row.refundAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column 
              prop="appointmentCount" 
              label="预约检测笔数" 
              min-width="120"
              align="right"
            >
              <template #default="scope">
                <span class="number-cell">{{ scope.row.appointmentCount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column 
              prop="totalBusinessCount" 
              label="总业务量" 
              min-width="100"
              align="right"
              fixed="right"
            >
              <template #default="scope">
                <span class="total-cell">{{ scope.row.totalBusinessCount || 0 }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Money, Document, RefreshLeft, Calendar, Refresh, Clock, DataAnalysis } from '@element-plus/icons-vue'
import { getDashboardStatistics } from '@/api/dashboard'

// 响应式数据
const loading = ref(false)
const selectedDate = ref('')
const statistics = ref({
  todayPaymentCount: 0,
  todayPaymentAmount: 0,
  todayRefundCount: 0,
  todayRefundAmount: 0,
  todayAppointmentCount: 0,
  cashierStatistics: []
})

// 格式化金额显示
const formatAmount = (amount) => {
  if (!amount) return '¥ 0.00'
  return `¥ ${Number(amount).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`
}

// 格式化日期显示
const formatDateDisplay = (date) => {
  if (!date) return '今日数据'
  const dateObj = new Date(date)
  const today = new Date()
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)
  
  if (dateObj.toDateString() === today.toDateString()) {
    return '今日'
  } else if (dateObj.toDateString() === yesterday.toDateString()) {
    return '昨日'
  } else {
    return date
  }
}

// 处理日期变化
const handleDateChange = (value) => {
  selectedDate.value = value
  fetchDashboardData()
}

// 选择今日
const selectToday = () => {
  selectedDate.value = ''
  fetchDashboardData()
}

// 获取仪表盘统计数据
const fetchDashboardData = async () => {
  loading.value = true
  try {
    const response = await getDashboardStatistics(selectedDate.value)
    if (response.code === 200) {
      statistics.value = response.data
    } else {
      ElMessage.error(response.message || '获取统计数据失败')
    }
  } catch (error) {
    console.error('获取仪表盘数据失败:', error)
    ElMessage.error('获取统计数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 刷新数据
const refreshData = () => {
  fetchDashboardData()
}

// 页面加载时获取数据
onMounted(() => {
  fetchDashboardData()
})
</script>

<style scoped>
.dashboard-container {
  width: 100%;
}

/* 日期选择卡片样式 */
.date-selector-card {
  margin-bottom: 20px;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.date-selector-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.date-selector-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.date-selector-left {
  display: flex;
  align-items: center;
}

.date-label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
  margin-right: 8px;
}

.date-selector-right {
  display: flex;
  align-items: center;
}

.stat-card {
  margin-bottom: 20px;
  transition: all 0.3s ease;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  margin-right: 15px;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.payment-icon {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.refund-icon {
  background-color: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.payment-count-icon {
  background-color: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.appointment-icon {
  background-color: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  display: flex;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.card-title .el-icon {
  margin-right: 8px;
  font-size: 18px;
  color: #409eff;
}

/* 收费员统计卡片样式 */
.cashier-stat-card {
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.cashier-stat-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 表格样式 */
.cashier-table {
  width: 100%;
}

.cashier-table :deep(.el-table__header-wrapper) {
  border-radius: 4px 4px 0 0;
}

.cashier-table :deep(.el-table__body-wrapper) {
  border-radius: 0 0 4px 4px;
}

.cashier-table :deep(.el-table__header th) {
  padding: 16px 0;
  font-size: 14px;
  font-weight: 600;
  color: #606266;
  background: #f5f7fa;
  border-bottom: 2px solid #e4e7ed;
}

.cashier-table :deep(.el-table__body td) {
  padding: 14px 0;
  font-size: 14px;
  color: #606266;
  border-bottom: 1px solid #ebeef5;
}

.cashier-table :deep(.el-table__row:hover) {
  background-color: #f5f7fa;
}

.cashier-table :deep(.el-table__row--striped) {
  background-color: #fafafa;
}

.cashier-table :deep(.el-table__row--striped:hover) {
  background-color: #f5f7fa;
}

/* 数字单元格样式 */
.number-cell {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

/* 金额单元格样式 */
.amount-cell {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 14px;
  color: #67c23a;
  font-weight: 600;
}

/* 总计单元格样式 */
.total-cell {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 15px;
  color: #409eff;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 响应式布局 */
@media screen and (max-width: 1400px) {
  .cashier-table :deep(.el-table__header th),
  .cashier-table :deep(.el-table__body td) {
    padding: 12px 0;
    font-size: 13px;
  }
  
  .number-cell,
  .amount-cell,
  .total-cell {
    font-size: 13px;
  }
}

@media screen and (max-width: 1200px) {
  .cashier-table :deep(.el-table__header th),
  .cashier-table :deep(.el-table__body td) {
    padding: 10px 0;
    font-size: 12px;
  }
  
  .number-cell,
  .amount-cell,
  .total-cell {
    font-size: 12px;
  }
  
  .card-title {
    font-size: 15px;
  }
}

@media screen and (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .card-title {
    font-size: 14px;
  }
  
  .cashier-table :deep(.el-table__header th),
  .cashier-table :deep(.el-table__body td) {
    padding: 8px 0;
    font-size: 11px;
  }
  
  .number-cell,
  .amount-cell,
  .total-cell {
    font-size: 11px;
  }
}

.chart-container {
  height: 300px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.chart-placeholder {
  text-align: center;
  color: #999;
}
</style>