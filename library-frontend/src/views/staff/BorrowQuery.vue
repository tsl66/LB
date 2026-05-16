<template>
  <div>
    <div class="page-header">
      <div class="page-title">借阅记录查询</div>
      <div class="page-subtitle">查询和管理所有借阅记录</div>
    </div>
    <div class="panel">
      <div class="filter-bar">
        <input class="filter-input" v-model="query.readerId" placeholder="读者卡号" @keyup.enter="loadData" />
        <select class="filter-select" v-model="query.status" @change="loadData">
          <option value="">全部状态</option>
          <option value="BORROWED">借阅中</option>
          <option value="RETURNED">已归还</option>
        </select>
        <button class="btn-primary" @click="loadData">搜索</button>
      </div>
      <div class="table-wrap">
        <table class="custom-table">
          <thead><tr><th>流水号</th><th>读者卡号</th><th>图书条码</th><th>ISBN</th><th>借出时间</th><th>应还日期</th><th>归还时间</th><th>状态</th></tr></thead>
          <tbody>
            <tr v-for="row in list" :key="row.borrowId">
              <td>{{ row.borrowId }}</td>
              <td>{{ row.readerId }}</td>
              <td>{{ row.barcode }}</td>
              <td>{{ row.isbn }}</td>
              <td>{{ formatTime(row.borrowTime) }}</td>
              <td>{{ formatDate(row.dueDate) }}</td>
              <td>{{ row.returnDate ? formatTime(row.returnDate) : '-' }}</td>
              <td><span class="status-badge" :class="row.status === 'BORROWED' ? 'status-borrowing' : 'status-returned'">{{ row.status === 'BORROWED' ? '借阅中' : '已归还' }}</span></td>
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
import { getBorrowRecords } from '../../api/borrow'

const list = ref([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, readerId: '', status: '' })
const loadData = async () => { const r = await getBorrowRecords(query); list.value = r.data.records; total.value = r.data.total }
const formatTime = (t) => t ? new Date(t).toLocaleString('zh-CN') : ''
const formatDate = (d) => d ? new Date(d).toLocaleDateString('zh-CN') : ''
onMounted(loadData)
</script>

<style scoped>
.page-header { margin-bottom: 24px; }
.page-title { font-size: 24px; font-weight: 700; color: #1f2937; margin-bottom: 8px; }
.page-subtitle { font-size: 13px; color: #9ca3af; }
.panel { background: white; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f0f0f0; overflow: hidden; }
.filter-bar { padding: 16px; display: flex; gap: 12px; flex-wrap: wrap; border-bottom: 1px solid #e5e7eb; background: #fafbfc; }
.filter-input { padding: 8px 12px; border: 1px solid #e5e7eb; border-radius: 6px; font-size: 13px; width: 150px; font-family: inherit; }
.filter-input:focus { outline: none; border-color: #667eea; }
.filter-select { padding: 8px 12px; border: 1px solid #e5e7eb; border-radius: 6px; font-size: 13px; width: 120px; font-family: inherit; background: white; }
.filter-select:focus { outline: none; border-color: #667eea; }
.btn-primary { padding: 8px 16px; border: none; border-radius: 6px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; font-size: 13px; cursor: pointer; font-family: inherit; }
.btn-primary:hover { box-shadow: 0 2px 8px rgba(102,126,234,0.3); }
.table-wrap { overflow-x: auto; }
.custom-table { width: 100%; border-collapse: collapse; }
.custom-table th { background: #f9fafb; padding: 12px 16px; text-align: left; font-size: 12px; font-weight: 600; color: #6b7280; border-bottom: 1px solid #e5e7eb; }
.custom-table td { padding: 12px 16px; border-bottom: 1px solid #f0f0f0; font-size: 13px; color: #374151; }
.custom-table tr:hover { background: #fafbfc; }
.status-badge { display: inline-block; padding: 4px 10px; border-radius: 12px; font-size: 11px; font-weight: 600; }
.status-borrowing { background: #dbeafe; color: #0369a1; }
.status-returned { background: #d1d5db; color: #4b5563; }
.pagination-wrap { padding: 16px; display: flex; justify-content: flex-end; }
</style>
