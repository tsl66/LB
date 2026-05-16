<template>
  <div>
    <div class="page-header">
      <div class="page-title">馆员管理</div>
      <div class="page-subtitle">管理馆员和管理员账号</div>
    </div>
    <div class="panel">
      <div class="filter-bar">
        <input class="filter-input" v-model="query.staffId" placeholder="工号" @keyup.enter="loadData" />
        <input class="filter-input" v-model="query.name" placeholder="姓名" @keyup.enter="loadData" />
        <select class="filter-select" v-model="query.role" @change="loadData">
          <option value="">全部角色</option><option value="STAFF">馆员</option><option value="HR">人事管理岗</option>
        </select>
        <select class="filter-select" v-model="query.status" @change="loadData">
          <option value="">全部状态</option><option value="ACTIVE">正常</option><option value="DISABLED">停用</option><option value="CANCELLED">注销</option>
        </select>
        <button class="btn-primary" @click="loadData">搜索</button>
        <button class="btn-success" @click="handleAdd">新增馆员</button>
      </div>
      <div class="table-wrap">
        <table class="custom-table">
          <thead><tr><th>工号</th><th>姓名</th><th>角色</th><th>登录账号</th><th>状态</th><th>最近登录</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="row in list" :key="row.staffId">
              <td>{{ row.staffId }}</td><td>{{ row.name }}</td>
              <td><span class="status-badge status-borrowing">{{ row.role === 'HR' ? '人事管理岗' : '馆员' }}</span></td>
              <td>{{ row.loginAccount }}</td>
              <td><span class="status-badge" :class="row.status==='ACTIVE'?'status-borrowing':'status-returned'">{{ row.status==='ACTIVE'?'正常':'停用' }}</span></td>
              <td>{{ row.lastLogin || '-' }}</td>
              <td><button class="action-link" @click="handleEdit(row)">编辑</button><button class="action-link danger" @click="handleCancel(row)">注销</button></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="pagination-wrap"><el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total" :page-sizes="[10,20]" layout="total,sizes,prev,pager,next" @change="loadData" /></div>
    </div>
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑馆员' : '新增馆员'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="工号" prop="staffId"><el-input v-model="form.staffId" :disabled="isEdit" /></el-form-item>
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="角色" prop="role"><el-select v-model="form.role"><el-option label="馆员" value="STAFF" /><el-option label="人事管理岗" value="HR" /></el-select></el-form-item>
        <el-form-item label="登录账号" prop="loginAccount"><el-input v-model="form.loginAccount" :disabled="isEdit" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.passwordHash" type="password" :placeholder="isEdit ? '留空不修改' : '请设置密码'" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStaffList, addStaff, updateStaff, cancelStaff } from '../../api/staff'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, staffId: '', name: '', role: '', status: '' })
const dialogVisible = ref(false); const isEdit = ref(false); const formRef = ref(null)
const form = reactive({ staffId: '', name: '', role: 'STAFF', loginAccount: '', passwordHash: '', phone: '' })
const rules = { staffId: [{ required: true }], name: [{ required: true }], role: [{ required: true }], loginAccount: [{ required: true }] }
const loadData = async () => { const r = await getStaffList(query); list.value = r.data.records; total.value = r.data.total }
const handleAdd = () => { isEdit.value = false; Object.assign(form, { staffId:'', name:'', role:'STAFF', loginAccount:'', passwordHash:'', phone:'' }); dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; Object.assign(form, { ...row, passwordHash: '' }); dialogVisible.value = true }
const submitForm = async () => { await formRef.value.validate(); if (isEdit.value) { await updateStaff(form.staffId, form); ElMessage.success('修改成功') } else { await addStaff(form); ElMessage.success('新增成功') }; dialogVisible.value = false; loadData() }
const handleCancel = (row) => { ElMessageBox.confirm('确认注销该账号？','提示',{type:'warning'}).then(async () => { await cancelStaff(row.staffId); ElMessage.success('注销成功'); loadData() }).catch(()=>{}) }
onMounted(loadData)
</script>

<style scoped>
.page-header { margin-bottom: 24px; }
.page-title { font-size: 24px; font-weight: 700; color: #1f2937; margin-bottom: 8px; }
.page-subtitle { font-size: 13px; color: #9ca3af; }
.panel { background: white; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f0f0f0; overflow: hidden; }
.filter-bar { padding: 16px; display: flex; gap: 12px; flex-wrap: wrap; border-bottom: 1px solid #e5e7eb; background: #fafbfc; }
.filter-input { padding: 8px 12px; border: 1px solid #e5e7eb; border-radius: 6px; font-size: 13px; width: 120px; font-family: inherit; }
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
.action-link { background: none; border: none; color: #667eea; cursor: pointer; font-size: 13px; font-family: inherit; margin-right: 8px; }
.action-link:hover { text-decoration: underline; }
.action-link.danger { color: #ef4444; }
.pagination-wrap { padding: 16px; display: flex; justify-content: flex-end; }
</style>
