<template>
  <div class="reader-page">
    <div class="welcome-section">
      <div class="welcome-title">我的借阅</div>
      <div class="welcome-subtitle">查看和管理您的借阅记录</div>
    </div>
    <div class="content-body">
      <div class="overdue-alert" v-if="overdueCount > 0">
        <el-icon><Warning /></el-icon>
        <span>您有 <strong>{{ overdueCount }}</strong> 条记录逾期未还，请尽快归还以避免罚款！</span>
      </div>
      <div class="borrow-filters">
        <button class="filter-btn" :class="{ active: filter === 'all' }" @click="filter = 'all'; loadData()">全部</button>
        <button class="filter-btn" :class="{ active: filter === 'borrowing' }" @click="filter = 'borrowing'; loadData()">借阅中</button>
        <button class="filter-btn" :class="{ active: filter === 'returned' }" @click="filter = 'returned'; loadData()">历史记录</button>
      </div>
      <div class="borrows-container" v-if="list.length > 0">
        <table class="custom-table">
          <thead>
            <tr><th>图书条码</th><th>ISBN</th><th>借书时间</th><th>应还时间</th><th>归还时间</th><th>状态</th><th>操作</th></tr>
          </thead>
          <tbody>
            <tr v-for="row in list" :key="row.borrowId" :class="{ 'row-overdue': isOverdue(row) }">
              <td>{{ row.barcode }}</td>
              <td>{{ row.isbn }}</td>
              <td>{{ formatTime(row.borrowTime) }}</td>
              <td>{{ formatDate(row.dueDate) }}</td>
              <td>{{ row.returnDate ? formatTime(row.returnDate) : '-' }}</td>
              <td>
                <span v-if="row.status === 'BORROWED' && isOverdue(row)" class="status-badge status-overdue">逾期 {{ overdueDays(row) }} 天</span>
                <span v-else-if="row.status === 'BORROWED'" class="status-badge status-borrowing">借阅中</span>
                <span v-else class="status-badge status-returned">已归还</span>
              </td>
              <td>
                <button v-if="row.status === 'BORROWED'" class="action-link" @click="handleRenew(row)">续借</button>
                <span v-else>-</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="empty-state" v-else>
        <el-icon :size="48"><Document /></el-icon>
        <p>暂无借阅记录</p>
      </div>
      <div class="pagination-wrap" v-if="total > size">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20]" layout="total,sizes,prev,pager,next" @change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMyRecords, renewBorrow } from '../../api/borrow'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([]); const total = ref(0); const page = ref(1); const size = ref(10); const filter = ref('all')
const allList = ref([])
const loadData = async () => {
  const r = await getMyRecords({ page: 1, size: 100 })
  allList.value = r.data.records || []
  let filtered = allList.value
  if (filter.value === 'borrowing') filtered = filtered.filter(r => r.status === 'BORROWED')
  else if (filter.value === 'returned') filtered = filtered.filter(r => r.status !== 'BORROWED')
  total.value = filtered.length
  list.value = filtered.slice((page.value - 1) * size.value, page.value * size.value)
}
const isOverdue = (row) => row.status === 'BORROWED' && new Date() > new Date(row.dueDate)
const overdueDays = (row) => Math.floor((new Date() - new Date(row.dueDate)) / 86400000)
const overdueCount = computed(() => allList.value.filter(r => isOverdue(r)).length)
const formatTime = (t) => t ? new Date(t).toLocaleString('zh-CN') : ''
const formatDate = (d) => d ? new Date(d).toLocaleDateString('zh-CN') : ''
const handleRenew = (row) => {
  ElMessageBox.confirm('确认续借？', '提示', { type: 'info' }).then(async () => {
    await renewBorrow({ borrowId: row.borrowId }); ElMessage.success('续借成功'); loadData()
  }).catch(() => {})
}
onMounted(loadData)
</script>

<style scoped>
.reader-page { background: white; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); overflow: hidden; }
.welcome-section { padding: 24px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }
.welcome-title { font-size: 22px; font-weight: 700; margin-bottom: 6px; }
.welcome-subtitle { font-size: 13px; opacity: 0.9; }
.content-body { padding: 24px; }
.overdue-alert { background: #fee2e2; border: 1px solid #fca5a5; border-radius: 8px; padding: 12px; margin-bottom: 16px; display: flex; align-items: center; gap: 8px; color: #dc2626; font-size: 13px; }
.borrow-filters { display: flex; gap: 8px; margin-bottom: 16px; }
.filter-btn { padding: 6px 14px; border: 1px solid #e5e7eb; background: white; border-radius: 6px; cursor: pointer; font-size: 13px; transition: all 0.3s; color: #6b7280; font-family: inherit; }
.filter-btn:hover { border-color: #667eea; color: #667eea; }
.filter-btn.active { background: #667eea; color: white; border-color: #667eea; }
.borrows-container { overflow-x: auto; }
.custom-table { width: 100%; border-collapse: collapse; }
.custom-table th { background: #f9fafb; padding: 12px 16px; text-align: left; font-size: 12px; font-weight: 600; color: #6b7280; border-bottom: 1px solid #e5e7eb; }
.custom-table td { padding: 12px 16px; border-bottom: 1px solid #f0f0f0; font-size: 13px; color: #374151; }
.custom-table tr:hover { background: #fafbfc; }
.custom-table tr:last-child td { border-bottom: none; }
.row-overdue { background: #fffbeb !important; }
.status-badge { display: inline-block; padding: 4px 10px; border-radius: 12px; font-size: 11px; font-weight: 600; }
.status-borrowing { background: #dbeafe; color: #0369a1; }
.status-returned { background: #d1d5db; color: #4b5563; }
.status-overdue { background: #fee2e2; color: #dc2626; }
.action-link { background: none; border: none; color: #667eea; cursor: pointer; font-size: 13px; font-family: inherit; font-weight: 500; }
.action-link:hover { text-decoration: underline; }
.empty-state { text-align: center; padding: 60px 24px; color: #9ca3af; }
.empty-state .el-icon { margin-bottom: 16px; opacity: 0.3; }
.pagination-wrap { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
