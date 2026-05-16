<template>
  <div class="reader-page">
    <div class="welcome-section">
      <div class="welcome-title">馆内公告</div>
      <div class="welcome-subtitle">查看图书馆最新通知和公告信息</div>
    </div>
    <div class="content-body">
      <div class="announces-list" v-if="list.length > 0">
        <div class="announce-card" v-for="item in list" :key="item.id" @click="showDetail(item)">
          <div class="announce-card-header">
            <div class="announce-title">{{ item.title }}</div>
            <div class="announce-badges">
              <span v-if="item.isTop" class="announce-badge badge-top">置顶</span>
              <span v-if="isNew(item)" class="announce-badge badge-new">新</span>
            </div>
          </div>
          <div class="announce-meta">
            <span>{{ formatTime(item.createTime) }}</span>
            <span>发布人：{{ item.publisherId }}</span>
          </div>
          <div class="announce-content">{{ item.content }}</div>
        </div>
      </div>
      <div class="empty-state" v-else>
        <el-icon :size="48"><Bell /></el-icon>
        <p>暂无公告</p>
      </div>
      <div class="pagination-wrap" v-if="total > size">
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[5,10,20]" layout="total,sizes,prev,pager,next" @change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPublishedAnnouncements } from '../../api/announcement'

const list = ref([]); const total = ref(0); const page = ref(1); const size = ref(10)
const loadData = async () => { const r = await getPublishedAnnouncements({ page: page.value, size: size.value }); list.value = r.data.records; total.value = r.data.total }
const formatTime = (t) => t ? new Date(t).toLocaleDateString('zh-CN') : ''
const isNew = (item) => { if (!item.createTime) return false; return (Date.now() - new Date(item.createTime).getTime()) < 3 * 86400000 }
const showDetail = (item) => {
  // simple detail display
  alert(`${item.title}\n\n${item.content}`)
}
onMounted(loadData)
</script>

<style scoped>
.reader-page { background: white; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); overflow: hidden; }
.welcome-section { padding: 24px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }
.welcome-title { font-size: 22px; font-weight: 700; margin-bottom: 6px; }
.welcome-subtitle { font-size: 13px; opacity: 0.9; }
.content-body { padding: 24px; }
.announces-list { display: flex; flex-direction: column; gap: 12px; }
.announce-card { background: white; border: 1px solid #e5e7eb; border-radius: 8px; padding: 16px; cursor: pointer; transition: all 0.3s; }
.announce-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.08); border-color: #667eea; transform: translateY(-2px); }
.announce-card-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 8px; }
.announce-title { font-size: 14px; font-weight: 600; color: #1f2937; flex: 1; margin-right: 12px; }
.announce-badges { display: flex; gap: 6px; }
.announce-badge { padding: 2px 8px; border-radius: 12px; font-size: 11px; font-weight: 600; white-space: nowrap; }
.badge-top { background: #fbbf24; color: #92400e; }
.badge-new { background: #ef4444; color: white; }
.announce-meta { display: flex; gap: 12px; font-size: 12px; color: #9ca3af; margin-bottom: 8px; }
.announce-content { font-size: 13px; color: #374151; line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.empty-state { text-align: center; padding: 60px 24px; color: #9ca3af; }
.empty-state .el-icon { margin-bottom: 16px; opacity: 0.3; }
.pagination-wrap { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
