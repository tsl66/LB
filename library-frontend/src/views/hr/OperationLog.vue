<template>
  <div>
    <div class="page-header">
      <div class="page-title">操作日志</div>
      <div class="page-subtitle">查看系统操作记录和审计日志</div>
    </div>
    <div class="panel">
      <div class="filter-bar">
        <input class="filter-input" v-model="query.operatorId" placeholder="操作人ID" @keyup.enter="loadData" />
        <input class="filter-input" v-model="query.moduleName" placeholder="模块名称" @keyup.enter="loadData" />
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" @change="onDateChange" />
        <button class="btn-primary" @click="loadData">搜索</button>
      </div>
      <div class="table-wrap">
        <table class="custom-table">
          <thead><tr><th>ID</th><th>操作人ID</th><th>操作人</th><th>模块</th><th>操作</th><th>结果</th><th>IP地址</th><th>时间</th></tr></thead>
          <tbody>
            <tr v-for="row in list" :key="row.logId">
              <td>{{ row.logId }}</td><td>{{ row.operatorId }}</td><td>{{ row.operatorName || '-' }}</td>
              <td>{{ row.moduleName }}</td><td>{{ row.action }}</td>
              <td><span class="status-badge" :class="row.result==='SUCCESS'?'status-borrowing':'status-overdue'">{{ row.result }}</span></td>
              <td>{{ row.ipAddress || '-' }}</td><td>{{ formatTime(row.createTime) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="pagination-wrap"><el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="loadData" /></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOperationLogs } from '../../api/staff'

const list = ref([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, operatorId: '', moduleName: '', startTime: '', endTime: '' })
const dateRange = ref(null)
const onDateChange = (val) => { query.startTime = val?.[0] || ''; query.endTime = val?.[1] || '' }
const formatTime = (t) => t ? new Date(t).toLocaleString('zh-CN') : ''
const loadData = async () => { const r = await getOperationLogs(query); list.value = r.data.records; total.value = r.data.total }
onMounted(loadData)
</script>

<style scoped>
.page-header { margin-bottom: 24px; }
.page-title { font-size: 24px; font-weight: 700; color: #1f2937; margin-bottom: 8px; }
.page-subtitle { font-size: 13px; color: #9ca3af; }
.panel { background: white; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f0f0f0; overflow: hidden; }
.filter-bar { padding: 16px; display: flex; gap: 12px; flex-wrap: wrap; border-bottom: 1px solid #e5e7eb; background: #fafbfc; align-items: center; }
.filter-input { padding: 8px 12px; border: 1px solid #e5e7eb; border-radius: 6px; font-size: 13px; width: 150px; font-family: inherit; }
.filter-input:focus { outline: none; border-color: #667eea; }
.btn-primary { padding: 8px 16px; border: none; border-radius: 6px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; font-size: 13px; cursor: pointer; font-family: inherit; }
.table-wrap { overflow-x: auto; }
.custom-table { width: 100%; border-collapse: collapse; }
.custom-table th { background: #f9fafb; padding: 12px 16px; text-align: left; font-size: 12px; font-weight: 600; color: #6b7280; border-bottom: 1px solid #e5e7eb; }
.custom-table td { padding: 12px 16px; border-bottom: 1px solid #f0f0f0; font-size: 13px; color: #374151; }
.custom-table tr:hover { background: #fafbfc; }
.status-badge { display: inline-block; padding: 4px 10px; border-radius: 12px; font-size: 11px; font-weight: 600; }
.status-borrowing { background: #dbeafe; color: #0369a1; }
.status-overdue { background: #fee2e2; color: #dc2626; }
.pagination-wrap { padding: 16px; display: flex; justify-content: flex-end; }
</style>
