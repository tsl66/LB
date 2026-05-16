<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-left">
        <div class="login-brand">
          <div class="brand-icon">
            <el-icon :size="36"><Reading /></el-icon>
          </div>
          <h1>图书馆管理系统</h1>
          <p>Library Management System</p>
        </div>
        <div class="login-features">
          <div class="feature-item"><el-icon><Document /></el-icon><span>图书借阅管理</span></div>
          <div class="feature-item"><el-icon><User /></el-icon><span>读者档案管理</span></div>
          <div class="feature-item"><el-icon><DataAnalysis /></el-icon><span>数据统计分析</span></div>
        </div>
      </div>
      <div class="login-right">
        <h2>欢迎登录</h2>
        <p class="login-subtitle">请选择登录方式并输入账号密码</p>
        <div class="login-tabs">
          <button :class="{ active: loginType === 'staff' }" @click="loginType = 'staff'">馆员登录</button>
          <button :class="{ active: loginType === 'reader' }" @click="loginType = 'reader'">读者登录</button>
        </div>
        <div class="login-form">
          <div class="form-group">
            <label>{{ loginType === 'staff' ? '登录账号' : '校园卡号' }}</label>
            <div class="input-wrapper">
              <el-icon><User /></el-icon>
              <input v-model="loginForm.username" :placeholder="loginType === 'staff' ? '请输入登录账号' : '请输入校园卡号'" @keyup.enter="handleLogin" />
            </div>
          </div>
          <div class="form-group">
            <label>密码</label>
            <div class="input-wrapper">
              <el-icon><Lock /></el-icon>
              <input v-model="loginForm.password" type="password" placeholder="请输入密码" @keyup.enter="handleLogin" />
            </div>
          </div>
          <button class="login-btn" :class="{ loading }" @click="handleLogin" :disabled="loading">
            <span v-if="loading" class="spinner"></span>
            <span v-else>登 录</span>
          </button>
        </div>
        <div class="login-footer">
          <p v-if="loginType === 'staff'">管理员账号：hr_admin / admin123</p>
          <p v-else>读者账号：2024001 / admin123</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { staffLogin, readerLogin } from '../api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const loginType = ref('staff')
const loginForm = reactive({ username: '', password: '' })

const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请填写账号和密码')
    return
  }
  loading.value = true
  try {
    let res
    if (loginType.value === 'staff') {
      res = await staffLogin({ username: loginForm.username, password: loginForm.password })
    } else {
      res = await readerLogin({ account: loginForm.username, password: loginForm.password })
    }
    userStore.login(res.data)
    ElMessage.success('登录成功')
    if (res.data.role === 'READER') router.push('/reader/announcements')
    else router.push('/dashboard')
  } catch (e) {} finally { loading.value = false }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-family: 'Segoe UI', 'Microsoft YaHei', Tahoma, sans-serif;
}

.login-card {
  display: flex;
  width: 860px;
  min-height: 480px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  background: white;
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 48px 36px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  color: white;
}

.brand-icon {
  width: 64px;
  height: 64px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
}

.login-left h1 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
}

.login-left p {
  font-size: 14px;
  opacity: 0.8;
  margin-bottom: 40px;
}

.login-features {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  opacity: 0.9;
}

.feature-item .el-icon {
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-right {
  flex: 1;
  padding: 48px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-right h2 {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 6px;
}

.login-subtitle {
  font-size: 13px;
  color: #9ca3af;
  margin-bottom: 28px;
}

.login-tabs {
  display: flex;
  gap: 0;
  margin-bottom: 28px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  overflow: hidden;
}

.login-tabs button {
  flex: 1;
  padding: 10px;
  border: none;
  background: white;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
  color: #6b7280;
  font-weight: 500;
}

.login-tabs button.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 8px;
}

.input-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 0 14px;
  transition: all 0.3s;
  background: white;
}

.input-wrapper:focus-within {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.input-wrapper .el-icon {
  color: #9ca3af;
  flex-shrink: 0;
}

.input-wrapper input {
  flex: 1;
  border: none;
  outline: none;
  padding: 12px 0;
  font-size: 14px;
  font-family: inherit;
  color: #1f2937;
}

.input-wrapper input::placeholder {
  color: #d1d5db;
}

.login-btn {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  font-family: inherit;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.login-btn:hover {
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.4);
  transform: translateY(-1px);
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
}

.spinner {
  display: inline-block;
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.login-footer {
  margin-top: 24px;
  text-align: center;
}

.login-footer p {
  font-size: 12px;
  color: #9ca3af;
  background: #f9fafb;
  padding: 8px 12px;
  border-radius: 6px;
}

@media (max-width: 768px) {
  .login-card {
    flex-direction: column;
    width: 95%;
    min-height: auto;
  }
  .login-left {
    padding: 32px 24px;
  }
  .login-right {
    padding: 32px 24px;
  }
}
</style>
