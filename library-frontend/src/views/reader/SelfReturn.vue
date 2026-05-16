<template>
  <div class="reader-page">
    <div class="welcome-section">
      <div class="welcome-title">自助归还</div>
      <div class="welcome-subtitle">输入图书条码号进行自助归还</div>
    </div>
    <div class="content-body">
      <div class="info-box" style="margin-bottom: 24px;">
        <el-icon><InfoFilled /></el-icon>
        <div>
          <div style="font-weight: 600; color: #1f2937; margin-bottom: 4px;">自助归还说明</div>
          <div style="font-size: 13px; color: #374151; line-height: 1.6;">请在指定时间将图书放入自助归还柜，系统将自动处理归还手续。归还成功后会收到短信通知。</div>
        </div>
      </div>
      <div style="max-width: 500px;">
        <div class="form-group">
          <label class="form-label">图书条码</label>
          <input class="form-input" v-model="form.barcode" placeholder="请输入要归还图书的条码号" @keyup.enter="handleReturn" />
        </div>
        <button class="btn-success" @click="handleReturn">确认归还</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { selfReturn } from '../../api/borrow'
import { ElMessage } from 'element-plus'

const form = reactive({ barcode: '' })
const handleReturn = async () => {
  if (!form.barcode) { ElMessage.warning('请输入图书条码'); return }
  await selfReturn(form); ElMessage.success('自助归还成功'); form.barcode = ''
}
</script>

<style scoped>
.reader-page { background: white; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); overflow: hidden; }
.welcome-section { padding: 24px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }
.welcome-title { font-size: 22px; font-weight: 700; margin-bottom: 6px; }
.welcome-subtitle { font-size: 13px; opacity: 0.9; }
.content-body { padding: 24px; }
.form-group { margin-bottom: 20px; }
.form-label { display: block; font-size: 13px; font-weight: 600; color: #374151; margin-bottom: 6px; }
.form-input { width: 100%; padding: 10px 12px; border: 1px solid #e5e7eb; border-radius: 6px; font-size: 14px; font-family: inherit; transition: all 0.3s; box-sizing: border-box; }
.form-input:focus { outline: none; border-color: #667eea; box-shadow: 0 0 0 3px rgba(102,126,234,0.1); }
.btn-success { padding: 10px 24px; border: none; border-radius: 6px; background: linear-gradient(135deg, #10b981 0%, #059669 100%); color: white; font-size: 14px; font-weight: 500; cursor: pointer; font-family: inherit; transition: all 0.3s; }
.btn-success:hover { box-shadow: 0 4px 12px rgba(16,185,129,0.3); }
.info-box { display: flex; gap: 12px; background: #f0f4ff; border: 1px solid #bfdbfe; border-radius: 8px; padding: 16px; }
</style>
