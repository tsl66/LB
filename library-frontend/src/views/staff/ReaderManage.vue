<template>
  <div>
    <div class="page-header">
      <div class="page-title">读者管理</div>
      <div class="page-subtitle">管理读者档案和证件状态</div>
    </div>
    <div class="panel">
      <div class="filter-bar">
        <input class="filter-input" v-model="query.readerId" placeholder="读者卡号" @keyup.enter="loadData" />
        <input class="filter-input" v-model="query.name" placeholder="姓名" @keyup.enter="loadData" />
        <input class="filter-input" v-model="query.department" placeholder="院系" @keyup.enter="loadData" />
        <select class="filter-select" v-model="query.status" @change="loadData">
          <option value="">全部状态</option><option value="NORMAL">正常</option><option value="LOST">挂失</option><option value="FROZEN">冻结</option><option value="CANCELLED">注销</option><option value="OWED">欠费</option>
        </select>
        <button class="btn-primary" @click="loadData">搜索</button>
        <button class="btn-success" @click="handleAdd">新增读者</button>
      </div>
      <div class="table-wrap">
        <table class="custom-table">
          <thead><tr><th>读者卡号</th><th>姓名</th><th>性别</th><th>院系</th><th>年级</th><th>电话</th><th>在借</th><th>额度</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="row in list" :key="row.readerId">
              <td>{{ row.readerId }}</td><td>{{ row.name }}</td><td>{{ row.gender }}</td><td>{{ row.department }}</td><td>{{ row.grade }}</td><td>{{ row.phone }}</td>
              <td>{{ row.currentBorrowed }}</td><td>{{ row.remainingQuota }}</td>
              <td><span class="status-badge" :class="row.status==='NORMAL'?'status-borrowing':row.status==='CANCELLED'?'status-returned':'status-overdue'">{{ statusText(row.status) }}</span></td>
              <td>
                <button class="action-link" @click="handleEdit(row)">编辑</button>
                <button class="action-link" @click="handleStatus(row)" style="color:#f59e0b">状态</button>
                <button class="action-link danger" @click="handleCancel(row)">注销</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="pagination-wrap"><el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="loadData" /></div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑读者' : '新增读者'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="读者卡号" prop="readerId"><el-input v-model="form.readerId" :disabled="isEdit" /></el-form-item>
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别"><el-select v-model="form.gender"><el-option label="男" value="男" /><el-option label="女" value="女" /></el-select></el-form-item>
        <el-form-item label="院系"><el-input v-model="form.department" /></el-form-item>
        <el-form-item label="年级"><el-input v-model="form.grade" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="有效期止"><el-date-picker v-model="form.expiryDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>

    <el-dialog v-model="statusDialogVisible" title="变更证件状态" width="400px">
      <el-form label-width="80px">
        <el-form-item label="当前状态"><el-tag>{{ statusText(currentStatus) }}</el-tag></el-form-item>
        <el-form-item label="目标状态"><el-select v-model="targetStatus"><el-option label="正常" value="NORMAL" /><el-option label="挂失" value="LOST" /><el-option label="冻结" value="FROZEN" /><el-option label="注销" value="CANCELLED" /><el-option label="欠费" value="OWED" /></el-select></el-form-item>
      </el-form>
      <template #footer><el-button @click="statusDialogVisible=false">取消</el-button><el-button type="primary" @click="submitStatus">确认变更</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getReaderList, addReader, updateReader, deleteReader, updateReaderStatus } from '../../api/reader'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, readerId: '', name: '', department: '', status: '' })
const dialogVisible = ref(false); const isEdit = ref(false); const formRef = ref(null)
const form = reactive({ readerId: '', name: '', gender: '男', department: '', grade: '', phone: '', email: '', expiryDate: '' })
const rules = { readerId: [{ required: true }], name: [{ required: true }] }
const statusDialogVisible = ref(false); const statusReaderId = ref(''); const currentStatus = ref(''); const targetStatus = ref('')
const statusText = (s) => ({ NORMAL:'正常', LOST:'挂失', FROZEN:'冻结', CANCELLED:'注销', OWED:'欠费' }[s] || s)
const loadData = async () => { const r = await getReaderList(query); list.value = r.data.records; total.value = r.data.total }
const handleAdd = () => { isEdit.value = false; Object.assign(form, { readerId:'', name:'', gender:'男', department:'', grade:'', phone:'', email:'', expiryDate:'' }); dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; Object.assign(form, { ...row }); dialogVisible.value = true }
const submitForm = async () => { await formRef.value.validate(); if (isEdit.value) { await updateReader(form.readerId, form); ElMessage.success('修改成功') } else { await addReader(form); ElMessage.success('新增成功') }; dialogVisible.value = false; loadData() }
const handleCancel = (row) => { ElMessageBox.confirm('确认注销该读者？','提示',{type:'warning'}).then(async () => { await deleteReader(row.readerId); ElMessage.success('注销成功'); loadData() }).catch(()=>{}) }
const handleStatus = (row) => { statusReaderId.value = row.readerId; currentStatus.value = row.status; targetStatus.value = row.status; statusDialogVisible.value = true }
const submitStatus = async () => { await updateReaderStatus(statusReaderId.value, { status: targetStatus.value }); ElMessage.success('状态更新成功'); statusDialogVisible.value = false; loadData() }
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
.btn-primary { padding: 8px 16px; border: none; border-radius: 6px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; font-size: 13px; cursor: pointer; font-family: inherit; }
.btn-success { padding: 8px 16px; border: none; border-radius: 6px; background: linear-gradient(135deg, #10b981 0%, #059669 100%); color: white; font-size: 13px; cursor: pointer; font-family: inherit; }
.table-wrap { overflow-x: auto; }
.custom-table { width: 100%; border-collapse: collapse; }
.custom-table th { background: #f9fafb; padding: 12px 16px; text-align: left; font-size: 12px; font-weight: 600; color: #6b7280; border-bottom: 1px solid #e5e7eb; }
.custom-table td { padding: 12px 16px; border-bottom: 1px solid #f0f0f0; font-size: 13px; color: #374151; }
.custom-table tr:hover { background: #fafbfc; }
.status-badge { display: inline-block; padding: 4px 10px; border-radius: 12px; font-size: 11px; font-weight: 600; }
.status-borrowing { background: #dbeafe; color: #0369a1; }
.status-returned { background: #d1d5db; color: #4b5563; }
.status-overdue { background: #fee2e2; color: #dc2626; }
.action-link { background: none; border: none; color: #667eea; cursor: pointer; font-size: 13px; font-family: inherit; margin-right: 8px; }
.action-link:hover { text-decoration: underline; }
.action-link.danger { color: #ef4444; }
.pagination-wrap { padding: 16px; display: flex; justify-content: flex-end; }
</style>
