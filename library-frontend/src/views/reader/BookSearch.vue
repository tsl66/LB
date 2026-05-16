<template>
  <div class="reader-page">
    <div class="welcome-section">
      <div class="welcome-title">图书查询</div>
      <div class="welcome-subtitle">搜索图书馆馆藏图书信息</div>
    </div>
    <div class="content-body">
      <div class="filter-bar">
        <div class="filter-row">
          <input class="form-input" v-model="query.title" placeholder="输入书名搜索" @keyup.enter="loadData" />
          <button class="btn-primary" @click="loadData">搜索</button>
        </div>
      </div>
      <div class="borrows-container" v-if="list.length > 0">
        <table class="custom-table">
          <thead>
            <tr><th>ISBN</th><th>书名</th><th>作者</th><th>出版社</th><th>价格</th><th>简介</th></tr>
          </thead>
          <tbody>
            <tr v-for="row in list" :key="row.isbn">
              <td>{{ row.isbn }}</td>
              <td style="font-weight: 500;">{{ row.title }}</td>
              <td>{{ row.author }}</td>
              <td>{{ row.publisher }}</td>
              <td>¥{{ row.price }}</td>
              <td style="max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">{{ row.summary || '-' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="empty-state" v-else>
        <el-icon :size="48"><Search /></el-icon>
        <p>暂无搜索结果</p>
      </div>
      <div class="pagination-wrap" v-if="total > query.size">
        <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total" :page-sizes="[10,20]" layout="total,sizes,prev,pager,next" @change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAvailableBooks } from '../../api/book'

const list = ref([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, title: '' })
const loadData = async () => { const r = await getAvailableBooks(query); list.value = r.data.records; total.value = r.data.total }
onMounted(loadData)
</script>

<style scoped>
.reader-page { background: white; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); overflow: hidden; }
.welcome-section { padding: 24px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }
.welcome-title { font-size: 22px; font-weight: 700; margin-bottom: 6px; }
.welcome-subtitle { font-size: 13px; opacity: 0.9; }
.content-body { padding: 24px; }
.filter-bar { background: #f9fafb; border-radius: 8px; padding: 16px; margin-bottom: 20px; }
.filter-row { display: flex; gap: 12px; align-items: center; }
.form-input { padding: 10px 12px; border: 1px solid #e5e7eb; border-radius: 6px; font-size: 14px; font-family: inherit; transition: all 0.3s; flex: 1; max-width: 300px; }
.form-input:focus { outline: none; border-color: #667eea; box-shadow: 0 0 0 3px rgba(102,126,234,0.1); }
.btn-primary { padding: 10px 20px; border: none; border-radius: 6px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; font-size: 14px; font-weight: 500; cursor: pointer; font-family: inherit; transition: all 0.3s; white-space: nowrap; }
.btn-primary:hover { box-shadow: 0 4px 12px rgba(102,126,234,0.3); }
.borrows-container { overflow-x: auto; }
.custom-table { width: 100%; border-collapse: collapse; }
.custom-table th { background: #f9fafb; padding: 12px 16px; text-align: left; font-size: 12px; font-weight: 600; color: #6b7280; border-bottom: 1px solid #e5e7eb; }
.custom-table td { padding: 12px 16px; border-bottom: 1px solid #f0f0f0; font-size: 13px; color: #374151; }
.custom-table tr:hover { background: #fafbfc; }
.empty-state { text-align: center; padding: 60px 24px; color: #9ca3af; }
.empty-state .el-icon { margin-bottom: 16px; opacity: 0.3; }
.pagination-wrap { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
