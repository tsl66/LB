<template>
  <div>
    <div class="page-header">
      <div class="page-title">借还书办理</div>
      <div class="page-subtitle">为读者办理图书借阅和归还业务</div>
    </div>
    <div class="two-col">
      <div class="panel">
        <div class="panel-header"><el-icon><Document /></el-icon> 办理借书</div>
        <div class="panel-body">
          <div class="form-group"><label class="form-label">读者卡号</label><input class="form-input" v-model="borrowForm.readerId" placeholder="请输入读者校园卡号" /></div>
          <div class="form-group"><label class="form-label">图书条码</label><input class="form-input" v-model="borrowForm.barcode" placeholder="请输入图书条码号" /></div>
          <button class="btn-primary" @click="handleBorrow">确认借阅</button>
        </div>
      </div>
      <div class="panel">
        <div class="panel-header"><el-icon><CircleClose /></el-icon> 办理还书</div>
        <div class="panel-body">
          <div class="form-group"><label class="form-label">图书条码</label><input class="form-input" v-model="returnForm.barcode" placeholder="请输入图书条码号" /></div>
          <div style="display: flex; gap: 8px;">
            <button class="btn-success" @click="handleReturn">正常归还</button>
            <button class="btn-warning" @click="abnormalDialog = true">异常归还</button>
          </div>
        </div>
      </div>
    </div>
    <el-dialog v-model="abnormalDialog" title="异常还书" width="500px">
      <el-form :model="abnormalForm" label-width="80px">
        <el-form-item label="图书条码"><el-input v-model="abnormalForm.barcode" /></el-form-item>
        <el-form-item label="异常类型">
          <el-select v-model="abnormalForm.type">
            <el-option label="逾期" value="OVERDUE" /><el-option label="损坏" value="DAMAGED" /><el-option label="丢失" value="LOST" />
          </el-select>
        </el-form-item>
        <el-form-item label="异常说明"><el-input v-model="abnormalForm.detail" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="abnormalDialog = false">取消</el-button><el-button type="primary" @click="handleAbnormalReturn">确认</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { staffBorrow, staffReturn, abnormalReturn } from '../../api/borrow'
import { ElMessage } from 'element-plus'

const borrowForm = reactive({ readerId: '', barcode: '' })
const returnForm = reactive({ barcode: '' })
const abnormalDialog = ref(false)
const abnormalForm = reactive({ barcode: '', type: 'OVERDUE', detail: '' })

const handleBorrow = async () => {
  if (!borrowForm.readerId || !borrowForm.barcode) { ElMessage.warning('请填写完整信息'); return }
  await staffBorrow(borrowForm); ElMessage.success('借阅成功'); borrowForm.readerId = ''; borrowForm.barcode = ''
}
const handleReturn = async () => {
  if (!returnForm.barcode) { ElMessage.warning('请输入图书条码'); return }
  await staffReturn(returnForm); ElMessage.success('归还成功'); returnForm.barcode = ''
}
const handleAbnormalReturn = async () => {
  if (!abnormalForm.barcode) { ElMessage.warning('请输入图书条码'); return }
  await abnormalReturn(abnormalForm); ElMessage.success('异常归还处理完成'); abnormalDialog.value = false; abnormalForm.barcode = ''; abnormalForm.detail = ''
}
</script>

<style scoped>
.page-header { margin-bottom: 24px; }
.page-title { font-size: 24px; font-weight: 700; color: #1f2937; margin-bottom: 8px; }
.page-subtitle { font-size: 13px; color: #9ca3af; }
.two-col { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
.panel { background: white; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f0f0f0; overflow: hidden; }
.panel-header { padding: 16px 20px; font-size: 15px; font-weight: 600; color: #1f2937; border-bottom: 1px solid #e5e7eb; display: flex; align-items: center; gap: 8px; background: #fafbfc; }
.panel-body { padding: 20px; }
.form-group { margin-bottom: 16px; }
.form-label { display: block; font-size: 13px; font-weight: 600; color: #374151; margin-bottom: 6px; }
.form-input { width: 100%; padding: 10px 12px; border: 1px solid #e5e7eb; border-radius: 6px; font-size: 14px; font-family: inherit; transition: all 0.3s; box-sizing: border-box; }
.form-input:focus { outline: none; border-color: #667eea; box-shadow: 0 0 0 3px rgba(102,126,234,0.1); }
.btn-primary { padding: 10px 24px; border: none; border-radius: 6px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; font-size: 14px; font-weight: 500; cursor: pointer; font-family: inherit; transition: all 0.3s; }
.btn-primary:hover { box-shadow: 0 4px 12px rgba(102,126,234,0.3); }
.btn-success { padding: 10px 24px; border: none; border-radius: 6px; background: linear-gradient(135deg, #10b981 0%, #059669 100%); color: white; font-size: 14px; font-weight: 500; cursor: pointer; font-family: inherit; transition: all 0.3s; }
.btn-success:hover { box-shadow: 0 4px 12px rgba(16,185,129,0.3); }
.btn-warning { padding: 10px 24px; border: none; border-radius: 6px; background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); color: white; font-size: 14px; font-weight: 500; cursor: pointer; font-family: inherit; transition: all 0.3s; }
.btn-warning:hover { box-shadow: 0 4px 12px rgba(245,158,11,0.3); }
</style>
