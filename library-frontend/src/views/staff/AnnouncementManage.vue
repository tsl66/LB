<template>
  <div>
    <div class="page-header">
      <div class="page-title">公告管理</div>
      <div class="page-subtitle">发布和管理系统公告信息</div>
    </div>
    <div class="panel">
      <div class="filter-bar">
        <input class="filter-input" v-model="query.title" placeholder="公告标题" @keyup.enter="loadData" />
        <select class="filter-select" v-model="query.status" @change="loadData">
          <option value="">全部状态</option><option value="PUBLISHED">已发布</option><option value="DRAFT">草稿</option><option value="WITHDRAWN">已撤回</option>
        </select>
        <button class="btn-primary" @click="loadData">搜索</button>
        <button class="btn-success" @click="handleAdd">新增公告</button>
      </div>
      <div class="table-wrap">
        <table class="custom-table">
          <thead><tr><th>ID</th><th>标题</th><th>发布人</th><th>状态</th><th>发布时间</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="row in list" :key="row.id">
              <td>{{ row.id }}</td><td>{{ row.title }}</td><td>{{ row.publisherId }}</td>
              <td><span class="status-badge" :class="row.status==='PUBLISHED'?'status-borrowing':'status-returned'">{{ row.status==='PUBLISHED'?'已发布':row.status==='DRAFT'?'草稿':'已撤回' }}</span></td>
              <td>{{ formatTime(row.createTime) }}</td>
              <td><button class="action-link" @click="handleEdit(row)">编辑</button><button class="action-link danger" @click="handleDelete(row)">删除</button></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="pagination-wrap"><el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total" :page-sizes="[10,20]" layout="total,sizes,prev,pager,next" @change="loadData" /></div>
    </div>
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '新增公告'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容" prop="content"><el-input v-model="form.content" type="textarea" :rows="8" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="submitForm">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAnnouncementList, addAnnouncement, updateAnnouncement, deleteAnnouncement } from '../../api/announcement'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, title: '', status: '' })
const dialogVisible = ref(false); const isEdit = ref(false); const editId = ref(null); const formRef = ref(null)
const form = reactive({ title: '', content: '' })
const rules = { title: [{ required: true }], content: [{ required: true }] }
const formatTime = (t) => t ? new Date(t).toLocaleString('zh-CN') : ''
const loadData = async () => { const r = await getAnnouncementList(query); list.value = r.data.records; total.value = r.data.total }
const handleAdd = () => { isEdit.value = false; editId.value = null; Object.assign(form, { title: '', content: '' }); dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; editId.value = row.id; Object.assign(form, { title: row.title, content: row.content }); dialogVisible.value = true }
const submitForm = async () => { await formRef.value.validate(); if (isEdit.value) { await updateAnnouncement(editId.value, form); ElMessage.success('修改成功') } else { await addAnnouncement(form); ElMessage.success('发布成功') }; dialogVisible.value = false; loadData() }
const handleDelete = (row) => { ElMessageBox.confirm('确认删除？','提示',{type:'warning'}).then(async () => { await deleteAnnouncement(row.id); ElMessage.success('删除成功'); loadData() }).catch(()=>{}) }
onMounted(loadData)
</script>

<style scoped>
.page-header { margin-bottom: 24px; }
.page-title { font-size: 24px; font-weight: 700; color: #1f2937; margin-bottom: 8px; }
.page-subtitle { font-size: 13px; color: #9ca3af; }
.panel { background: white; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f0f0f0; overflow: hidden; }
.filter-bar { padding: 16px; display: flex; gap: 12px; border-bottom: 1px solid #e5e7eb; background: #fafbfc; }
.filter-input { padding: 8px 12px; border: 1px solid #e5e7eb; border-radius: 6px; font-size: 13px; width: 200px; font-family: inherit; }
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
