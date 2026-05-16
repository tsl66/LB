<template>
  <div>
    <div class="page-header">
      <div class="page-title">仪表盘</div>
      <div class="page-subtitle">欢迎回来，{{ userStore.name }}。以下是系统概况。</div>
    </div>
    <div class="stats-grid">
      <div class="stat-card blue">
        <div class="stat-card-header">
          <div class="stat-label">图书分类</div>
          <div class="stat-icon"><el-icon :size="20"><Collection /></el-icon></div>
        </div>
        <div class="stat-value">{{ stats.categories }}</div>
        <div class="stat-change up"><el-icon><Top /></el-icon> 管理中</div>
      </div>
      <div class="stat-card green">
        <div class="stat-card-header">
          <div class="stat-label">图书总数</div>
          <div class="stat-icon"><el-icon :size="20"><Notebook /></el-icon></div>
        </div>
        <div class="stat-value">{{ stats.books }}</div>
        <div class="stat-change up"><el-icon><Top /></el-icon> 馆藏丰富</div>
      </div>
      <div class="stat-card amber">
        <div class="stat-card-header">
          <div class="stat-label">读者总数</div>
          <div class="stat-icon"><el-icon :size="20"><User /></el-icon></div>
        </div>
        <div class="stat-value">{{ stats.readers }}</div>
        <div class="stat-change up"><el-icon><Top /></el-icon> 活跃读者</div>
      </div>
      <div class="stat-card red">
        <div class="stat-card-header">
          <div class="stat-label">公告数量</div>
          <div class="stat-icon"><el-icon :size="20"><Bell /></el-icon></div>
        </div>
        <div class="stat-value">{{ stats.announcements }}</div>
        <div class="stat-change"><el-icon><Document /></el-icon> 已发布</div>
      </div>
    </div>
    <div class="quick-actions">
      <div class="section-title">快捷操作</div>
      <div class="actions-grid">
        <div class="action-btn borrow" @click="router.push('/staff/borrow')">
          <div class="action-icon"><el-icon :size="20"><Document /></el-icon></div>
          <div class="action-text">借还书办理</div>
        </div>
        <div class="action-btn return" @click="router.push('/staff/books')">
          <div class="action-icon"><el-icon :size="20"><Notebook /></el-icon></div>
          <div class="action-text">图书管理</div>
        </div>
        <div class="action-btn add" @click="router.push('/staff/readers')">
          <div class="action-icon"><el-icon :size="20"><User /></el-icon></div>
          <div class="action-text">读者管理</div>
        </div>
        <div class="action-btn announce" @click="router.push('/staff/announcements')">
          <div class="action-icon"><el-icon :size="20"><Bell /></el-icon></div>
          <div class="action-text">发布公告</div>
        </div>
      </div>
    </div>
    <div class="todo-section">
      <div class="todo-header"><el-icon><Warning /></el-icon> 待办提醒</div>
      <div class="todo-list" v-if="stats.overdueCount > 0">
        <div class="todo-item">
          <div class="todo-text">有 <strong>{{ stats.overdueCount }}</strong> 条逾期未还记录需要处理</div>
          <div class="todo-badge">{{ stats.overdueCount }}</div>
        </div>
      </div>
      <div class="empty-state" v-else>
        <p style="font-size: 13px; color: #9ca3af;">暂无待办事项</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'
import { getCategoryList } from '../../api/category'
import { getSpuList } from '../../api/book'
import { getReaderList } from '../../api/reader'
import { getAnnouncementList } from '../../api/announcement'
import { getBorrowRecords } from '../../api/borrow'

const router = useRouter()
const userStore = useUserStore()
const stats = reactive({ categories: 0, books: 0, readers: 0, announcements: 0, overdueCount: 0 })

onMounted(async () => {
  try {
    const [c, b, r, a, borrows] = await Promise.all([
      getCategoryList({ page: 1, size: 1 }),
      getSpuList({ page: 1, size: 1 }),
      getReaderList({ page: 1, size: 1 }),
      getAnnouncementList({ page: 1, size: 1 }),
      getBorrowRecords({ page: 1, size: 100, status: 'BORROWED' })
    ])
    stats.categories = c.data?.total || 0
    stats.books = b.data?.total || 0
    stats.readers = r.data?.total || 0
    stats.announcements = a.data?.total || 0
    const records = borrows.data?.records || []
    stats.overdueCount = records.filter(rec => new Date() > new Date(rec.dueDate)).length
  } catch (e) {}
})
</script>

<style scoped>
.page-header { margin-bottom: 24px; }
.page-title { font-size: 24px; font-weight: 700; color: #1f2937; margin-bottom: 8px; }
.page-subtitle { font-size: 13px; color: #9ca3af; }
.stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; margin-bottom: 24px; }
.stat-card { background: white; border-radius: 12px; padding: 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f0f0f0; transition: all 0.3s; }
.stat-card:hover { box-shadow: 0 8px 16px rgba(0,0,0,0.08); transform: translateY(-2px); }
.stat-card-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; }
.stat-label { font-size: 13px; color: #9ca3af; font-weight: 500; }
.stat-icon { width: 40px; height: 40px; border-radius: 8px; display: flex; align-items: center; justify-content: center; color: white; }
.stat-card.blue .stat-icon { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-card.green .stat-icon { background: linear-gradient(135deg, #10b981 0%, #059669 100%); }
.stat-card.amber .stat-icon { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }
.stat-card.red .stat-icon { background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%); }
.stat-value { font-size: 28px; font-weight: 700; color: #1f2937; margin-bottom: 4px; }
.stat-change { font-size: 12px; display: flex; align-items: center; gap: 4px; color: #9ca3af; }
.stat-change.up { color: #10b981; }
.quick-actions { margin-bottom: 24px; }
.section-title { font-size: 16px; font-weight: 600; color: #1f2937; margin-bottom: 16px; }
.actions-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 12px; }
.action-btn { background: white; border: 1px solid #e5e7eb; border-radius: 10px; padding: 16px 12px; text-align: center; cursor: pointer; transition: all 0.3s; display: flex; flex-direction: column; align-items: center; gap: 8px; }
.action-btn:hover { border-color: #667eea; background: #f9fafb; box-shadow: 0 4px 12px rgba(102,126,234,0.15); }
.action-icon { width: 36px; height: 36px; border-radius: 8px; display: flex; align-items: center; justify-content: center; color: white; }
.action-btn.borrow .action-icon { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.action-btn.return .action-icon { background: linear-gradient(135deg, #10b981 0%, #059669 100%); }
.action-btn.add .action-icon { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }
.action-btn.announce .action-icon { background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%); }
.action-text { font-size: 13px; color: #374151; font-weight: 500; }
.action-btn:hover .action-text { color: #667eea; }
.todo-section { background: white; border-radius: 12px; padding: 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f0f0f0; }
.todo-header { display: flex; align-items: center; gap: 8px; margin-bottom: 16px; font-size: 15px; font-weight: 600; color: #1f2937; }
.todo-header .el-icon { color: #ef4444; }
.todo-list { display: flex; flex-direction: column; gap: 12px; }
.todo-item { padding: 12px 14px; background: #fef2f2; border-left: 3px solid #ef4444; border-radius: 6px; display: flex; justify-content: space-between; align-items: center; }
.todo-text { font-size: 13px; color: #374151; }
.todo-badge { background: #ef4444; color: white; padding: 2px 8px; border-radius: 12px; font-size: 11px; font-weight: 600; }
.empty-state { text-align: center; padding: 20px; }
</style>
