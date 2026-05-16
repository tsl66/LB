<template>
  <!-- Staff/HR Layout: Dark Sidebar -->
  <div v-if="userStore.role !== 'READER'" class="admin-layout">
    <div class="sidebar">
      <div class="sidebar-header">
        <div class="sidebar-icon"><el-icon :size="24"><Reading /></el-icon></div>
        <span class="sidebar-title">图书馆管理系统</span>
      </div>
      <div class="sidebar-menu">
        <template v-if="userStore.role === 'STAFF'">
          <div class="menu-item" :class="{ active: route.path === '/dashboard' }" @click="router.push('/dashboard')">
            <el-icon><House /></el-icon><span>仪表盘</span>
          </div>
          <div class="menu-group-title">借阅管理</div>
          <div class="menu-item" :class="{ active: route.path === '/staff/borrow' }" @click="router.push('/staff/borrow')">
            <el-icon><Document /></el-icon><span>借还书办理</span>
          </div>
          <div class="menu-item" :class="{ active: route.path === '/staff/borrow-query' }" @click="router.push('/staff/borrow-query')">
            <el-icon><List /></el-icon><span>借阅记录查询</span>
          </div>
          <div class="menu-item" :class="{ active: route.path === '/staff/violations' }" @click="router.push('/staff/violations')">
            <el-icon><Warning /></el-icon><span>违章管理</span>
          </div>
          <div class="menu-group-title">图书管理</div>
          <div class="menu-item" :class="{ active: route.path === '/staff/books' }" @click="router.push('/staff/books')">
            <el-icon><Notebook /></el-icon><span>图书信息管理</span>
          </div>
          <div class="menu-item" :class="{ active: route.path === '/staff/categories' }" @click="router.push('/staff/categories')">
            <el-icon><Collection /></el-icon><span>类型管理</span>
          </div>
          <div class="menu-group-title">其他</div>
          <div class="menu-item" :class="{ active: route.path === '/staff/readers' }" @click="router.push('/staff/readers')">
            <el-icon><User /></el-icon><span>读者管理</span>
          </div>
          <div class="menu-item" :class="{ active: route.path === '/staff/announcements' }" @click="router.push('/staff/announcements')">
            <el-icon><Bell /></el-icon><span>公告管理</span>
          </div>
        </template>
        <template v-else-if="userStore.role === 'HR'">
          <div class="menu-item" :class="{ active: route.path === '/dashboard' }" @click="router.push('/dashboard')">
            <el-icon><House /></el-icon><span>仪表盘</span>
          </div>
          <div class="menu-group-title">系统管理</div>
          <div class="menu-item" :class="{ active: route.path === '/hr/staff' }" @click="router.push('/hr/staff')">
            <el-icon><UserFilled /></el-icon><span>馆员管理</span>
          </div>
          <div class="menu-item" :class="{ active: route.path === '/hr/logs' }" @click="router.push('/hr/logs')">
            <el-icon><List /></el-icon><span>操作日志</span>
          </div>
          <div class="menu-item" :class="{ active: route.path === '/hr/rules' }" @click="router.push('/hr/rules')">
            <el-icon><Setting /></el-icon><span>系统规则</span>
          </div>
        </template>
      </div>
      <div class="sidebar-footer">智慧图书馆管理系统 v1.0</div>
    </div>
    <div class="main-content">
      <div class="top-bar">
        <div class="top-left">
          <button class="menu-toggle" @click="isCollapse = !isCollapse"><el-icon :size="20"><Fold /></el-icon></button>
          <div class="top-welcome">欢迎回来，<strong>{{ userStore.name }}</strong></div>
        </div>
        <div class="top-right">
          <span class="top-time">{{ currentTime }}</span>
          <div class="top-actions">
            <button class="top-btn logout-btn" @click="handleLogout"><el-icon><SwitchButton /></el-icon><span>退出</span></button>
          </div>
        </div>
      </div>
      <div class="content-area">
        <router-view />
      </div>
    </div>
  </div>

  <!-- Reader Layout: Top Bar -->
  <div v-else class="reader-layout">
    <div class="reader-top-bar">
      <div class="reader-top-left">
        <div class="reader-logo"><el-icon :size="24"><Reading /></el-icon></div>
        <span class="reader-title">图书管理系统</span>
      </div>
      <div class="reader-top-welcome">欢迎，<strong>{{ userStore.name }}</strong></div>
      <div class="reader-top-right">
        <button class="reader-top-btn logout-btn" @click="handleLogout"><el-icon><SwitchButton /></el-icon><span>退出</span></button>
      </div>
    </div>
    <div class="reader-main">
      <div class="reader-tab-nav">
        <router-link class="reader-tab" :class="{ active: route.path === '/reader/announcements' }" to="/reader/announcements">
          <el-icon><Bell /></el-icon> 馆内公告
        </router-link>
        <router-link class="reader-tab" :class="{ active: route.path === '/reader/my-borrow' }" to="/reader/my-borrow">
          <el-icon><Document /></el-icon> 我的借阅
        </router-link>
        <router-link class="reader-tab" :class="{ active: route.path === '/reader/self-return' }" to="/reader/self-return">
          <el-icon><Box /></el-icon> 自助归还
        </router-link>
        <router-link class="reader-tab" :class="{ active: route.path === '/reader/self-borrow' }" to="/reader/self-borrow">
          <el-icon><CirclePlus /></el-icon> 自助借书
        </router-link>
        <router-link class="reader-tab" :class="{ active: route.path === '/reader/search' }" to="/reader/search">
          <el-icon><Search /></el-icon> 图书查询
        </router-link>
      </div>
      <router-view />
    </div>
    <div class="reader-footer">智慧图书馆管理系统 | 读者服务中心</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)
const currentTime = ref('')

let timer = null
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

onMounted(() => { updateTime(); timer = setInterval(updateTime, 60000) })
onUnmounted(() => { clearInterval(timer) })

const goTo = (path) => router.push(path)

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    .then(() => { userStore.logout(); router.push('/login') })
    .catch(() => {})
}
</script>

<style scoped>
/* ========== Admin Layout ========== */
.admin-layout {
  display: flex;
  height: 100vh;
  width: 100%;
  font-family: 'Segoe UI', 'Microsoft YaHei', Tahoma, sans-serif;
}

.sidebar {
  width: 260px;
  background: linear-gradient(180deg, #1f2937 0%, #111827 100%);
  color: white;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  overflow-y: auto;
  flex-shrink: 0;
}

.sidebar-header {
  padding: 24px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  gap: 12px;
}

.sidebar-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 700;
}

.sidebar-menu {
  flex: 1;
  padding: 12px 0;
  overflow-y: auto;
}

.menu-group-title {
  padding: 16px 20px 6px;
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #6b7280;
  font-weight: 600;
}

.menu-item {
  padding: 11px 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 3px solid transparent;
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #bfcbd9;
}

.menu-item .el-icon {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.1);
  border-left-color: #667eea;
  color: white;
}

.menu-item.active {
  background: rgba(102, 126, 234, 0.2);
  border-left-color: #667eea;
  color: #88c9f9;
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  font-size: 12px;
  color: #6b7280;
  text-align: center;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-bar {
  background: white;
  padding: 14px 24px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  flex-shrink: 0;
}

.top-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.menu-toggle {
  background: none;
  border: none;
  cursor: pointer;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  transition: all 0.3s;
  color: #6b7280;
}

.menu-toggle:hover {
  background: #f3f4f6;
  color: #1f2937;
}

.top-welcome {
  font-size: 14px;
  color: #374151;
}

.top-welcome strong {
  color: #667eea;
  font-weight: 600;
}

.top-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.top-time {
  font-size: 13px;
  color: #9ca3af;
}

.top-actions {
  display: flex;
  gap: 12px;
}

.top-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 6px;
  transition: all 0.3s;
  color: #6b7280;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-family: inherit;
}

.top-btn:hover {
  background: #f3f4f6;
  color: #374151;
}

.top-btn .el-icon {
  width: 16px;
  height: 16px;
}

.logout-btn {
  color: #ef4444 !important;
}

.logout-btn:hover {
  background: #fee2e2 !important;
  color: #dc2626 !important;
}

.content-area {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background: #f5f7fa;
}

/* ========== Reader Layout ========== */
.reader-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100%;
  font-family: 'Segoe UI', 'Microsoft YaHei', Tahoma, sans-serif;
  background: linear-gradient(135deg, #f5f7fa 0%, #e9ecef 100%);
}

.reader-top-bar {
  background: linear-gradient(90deg, #ffffff 0%, #f8f9fa 100%);
  padding: 14px 24px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  flex-shrink: 0;
}

.reader-top-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.reader-logo {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.reader-title {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
}

.reader-top-welcome {
  font-size: 14px;
  color: #374151;
}

.reader-top-welcome strong {
  color: #667eea;
  font-weight: 600;
}

.reader-top-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.reader-top-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 6px;
  transition: all 0.3s;
  color: #6b7280;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-family: inherit;
}

.reader-top-btn:hover {
  background: #f3f4f6;
  color: #374151;
}

.reader-top-btn .el-icon {
  width: 16px;
  height: 16px;
}

.reader-main {
  flex: 1;
  padding: 0 24px 24px;
  overflow-y: auto;
}

.reader-tab-nav {
  display: flex;
  gap: 0;
  background: white;
  border-radius: 12px 12px 0 0;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}

.reader-tab {
  padding: 14px 18px;
  font-size: 13px;
  font-weight: 500;
  color: #6b7280;
  text-decoration: none;
  border-bottom: 3px solid transparent;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 6px;
  font-family: inherit;
}

.reader-tab .el-icon {
  width: 16px;
  height: 16px;
}

.reader-tab:hover {
  color: #374151;
  background: #f9fafb;
}

.reader-tab.active {
  color: #667eea;
  border-bottom-color: #667eea;
  background: white;
}

.reader-footer {
  background: white;
  border-top: 1px solid #e5e7eb;
  padding: 14px 24px;
  text-align: center;
  font-size: 12px;
  color: #9ca3af;
  flex-shrink: 0;
}
</style>
