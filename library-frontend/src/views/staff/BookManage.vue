<template>
  <div>
    <div class="page-header">
      <div class="page-title">图书信息管理</div>
      <div class="page-subtitle">管理图书标准信息和馆藏实体书</div>
    </div>
    <div class="panel">
      <div class="filter-bar">
        <input class="filter-input" v-model="query.title" placeholder="书名" @keyup.enter="loadSpu" />
        <input class="filter-input" v-model="query.author" placeholder="作者" @keyup.enter="loadSpu" />
        <select class="filter-select" v-model="query.categoryId" @change="loadSpu">
          <option value="">全部分类</option>
          <option v-for="c in categories" :key="c.categoryId" :value="c.categoryId">{{ c.categoryName }}</option>
        </select>
        <button class="btn-primary" @click="loadSpu">搜索</button>
        <button class="btn-success" @click="handleAddSpu">新增图书</button>
      </div>
      <div class="table-wrap">
        <table class="custom-table">
          <thead><tr><th>ISBN</th><th>书名</th><th>作者</th><th>出版社</th><th>价格</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="row in spuList" :key="row.isbn">
              <td>{{ row.isbn }}</td>
              <td>{{ row.title }}</td>
              <td>{{ row.author }}</td>
              <td>{{ row.publisher }}</td>
              <td>¥{{ row.price }}</td>
              <td>
                <button class="action-link" @click="showSkus(row.isbn)">馆藏</button>
                <button class="action-link" @click="handleEditSpu(row)">编辑</button>
                <button class="action-link danger" @click="handleDeleteSpu(row)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="pagination-wrap"><el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="spuTotal" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="loadSpu" /></div>
    </div>

    <el-dialog v-model="skuDialogVisible" title="馆藏管理" width="800px">
      <div style="margin-bottom:12px"><el-button type="success" size="small" @click="handleAddSku">新增实体书</el-button></div>
      <el-table :data="skuList" border stripe size="small">
        <el-table-column prop="barcode" label="条码号" width="120" />
        <el-table-column prop="locationZone" label="库区" width="80" />
        <el-table-column prop="locationShelf" label="架位" width="80" />
        <el-table-column prop="purchasePrice" label="采购价" width="80" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }"><el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="borrowCount" label="借阅次数" width="80" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }"><el-button size="small" @click="handleEditSku(row)">编辑</el-button><el-button size="small" type="danger" @click="handleDeleteSku(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap"><el-pagination v-model:current-page="skuQuery.page" v-model:page-size="skuQuery.size" :total="skuTotal" :page-sizes="[10,20]" layout="total,sizes,prev,pager,next" @change="loadSku" /></div>
    </el-dialog>

    <el-dialog v-model="spuDialogVisible" :title="isEditSpu ? '编辑图书' : '新增图书'" width="600px">
      <el-form ref="spuFormRef" :model="spuForm" :rules="spuRules" label-width="80px">
        <el-form-item label="ISBN" prop="isbn"><el-input v-model="spuForm.isbn" :disabled="isEditSpu" /></el-form-item>
        <el-form-item label="书名" prop="title"><el-input v-model="spuForm.title" /></el-form-item>
        <el-form-item label="作者" prop="author"><el-input v-model="spuForm.author" /></el-form-item>
        <el-form-item label="出版社" prop="publisher"><el-input v-model="spuForm.publisher" /></el-form-item>
        <el-form-item label="分类" prop="categoryId"><el-select v-model="spuForm.categoryId"><el-option v-for="c in categories" :key="c.categoryId" :label="c.categoryName" :value="c.categoryId" /></el-select></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="spuForm.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="副书名"><el-input v-model="spuForm.subtitle" /></el-form-item>
        <el-form-item label="摘要"><el-input v-model="spuForm.summary" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="spuDialogVisible=false">取消</el-button><el-button type="primary" @click="submitSpu">确定</el-button></template>
    </el-dialog>

    <el-dialog v-model="skuFormVisible" :title="isEditSku ? '编辑实体书' : '新增实体书'" width="500px">
      <el-form ref="skuFormRef" :model="skuForm" :rules="skuRules" label-width="80px">
        <el-form-item label="条码号" prop="barcode"><el-input v-model="skuForm.barcode" :disabled="isEditSku" /></el-form-item>
        <el-form-item label="库区"><el-input v-model="skuForm.locationZone" /></el-form-item>
        <el-form-item label="架位"><el-input v-model="skuForm.locationShelf" /></el-form-item>
        <el-form-item label="采购价"><el-input-number v-model="skuForm.purchasePrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="状态" v-if="isEditSku"><el-select v-model="skuForm.status"><el-option label="在馆可借" value="AVAILABLE" /><el-option label="仅阅览" value="REFERENCE_ONLY" /><el-option label="已借出" value="BORROWED" /><el-option label="预约保留" value="RESERVED" /><el-option label="遗失已赔偿" value="LOST_COMPENSATED" /><el-option label="损坏待修" value="DAMAGED_PENDING" /><el-option label="剔旧报废" value="WITHDRAWN" /></el-select></el-form-item>
      </el-form>
      <template #footer><el-button @click="skuFormVisible=false">取消</el-button><el-button type="primary" @click="submitSku">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getSpuList, addSpu, updateSpu, deleteSpu, getSkuList, addSku, updateSku, deleteSku } from '../../api/book'
import { getAllCategories } from '../../api/category'
import { ElMessage, ElMessageBox } from 'element-plus'

const categories = ref([])
const spuList = ref([]); const spuTotal = ref(0)
const query = reactive({ page: 1, size: 10, title: '', author: '', categoryId: null })
const spuDialogVisible = ref(false); const isEditSpu = ref(false); const spuFormRef = ref(null)
const spuForm = reactive({ isbn: '', title: '', author: '', publisher: '', categoryId: null, price: 0, subtitle: '', summary: '' })
const spuRules = { isbn: [{ required: true }], title: [{ required: true }], author: [{ required: true }], publisher: [{ required: true }], categoryId: [{ required: true }] }
const skuDialogVisible = ref(false); const currentIsbn = ref('')
const skuList = ref([]); const skuTotal = ref(0)
const skuQuery = reactive({ page: 1, size: 10, isbn: '' })
const skuFormVisible = ref(false); const isEditSku = ref(false); const skuFormRef = ref(null)
const skuForm = reactive({ barcode: '', isbn: '', locationZone: '', locationShelf: '', purchasePrice: 0, status: 'AVAILABLE' })
const skuRules = { barcode: [{ required: true }] }
const statusText = (s) => ({ AVAILABLE:'在馆', REFERENCE_ONLY:'仅阅览', BORROWED:'已借出', RESERVED:'预约中', LOST_COMPENSATED:'遗失', DAMAGED_PENDING:'损坏', WITHDRAWN:'报废' }[s] || s)
const statusType = (s) => ({ AVAILABLE:'success', BORROWED:'danger', DAMAGED_PENDING:'warning', WITHDRAWN:'info' }[s] || '')
const loadSpu = async () => { const r = await getSpuList(query); spuList.value = r.data.records; spuTotal.value = r.data.total }
const loadSku = async () => { const r = await getSkuList(skuQuery); skuList.value = r.data.records; skuTotal.value = r.data.total }
const showSkus = (isbn) => { currentIsbn.value = isbn; skuQuery.isbn = isbn; skuQuery.page = 1; loadSku(); skuDialogVisible.value = true }
const handleAddSpu = () => { isEditSpu.value = false; Object.assign(spuForm, { isbn:'', title:'', author:'', publisher:'', categoryId:null, price:0, subtitle:'', summary:'' }); spuDialogVisible.value = true }
const handleEditSpu = (row) => { isEditSpu.value = true; Object.assign(spuForm, { ...row }); spuDialogVisible.value = true }
const submitSpu = async () => { await spuFormRef.value.validate(); if (isEditSpu.value) { await updateSpu(spuForm.isbn, spuForm); ElMessage.success('修改成功') } else { await addSpu(spuForm); ElMessage.success('新增成功') }; spuDialogVisible.value = false; loadSpu() }
const handleDeleteSpu = (row) => { ElMessageBox.confirm('确认删除？','提示',{type:'warning'}).then(async () => { await deleteSpu(row.isbn); ElMessage.success('删除成功'); loadSpu() }).catch(()=>{}) }
const handleAddSku = () => { isEditSku.value = false; Object.assign(skuForm, { barcode:'', isbn:currentIsbn.value, locationZone:'', locationShelf:'', purchasePrice:0, status:'AVAILABLE' }); skuFormVisible.value = true }
const handleEditSku = (row) => { isEditSku.value = true; Object.assign(skuForm, { ...row }); skuFormVisible.value = true }
const submitSku = async () => { await skuFormRef.value.validate(); if (isEditSku.value) { await updateSku(skuForm.barcode, skuForm); ElMessage.success('修改成功') } else { await addSku(skuForm); ElMessage.success('新增成功') }; skuFormVisible.value = false; loadSku() }
const handleDeleteSku = (row) => { ElMessageBox.confirm('确认删除？','提示',{type:'warning'}).then(async () => { await deleteSku(row.barcode); ElMessage.success('删除成功'); loadSku() }).catch(()=>{}) }
onMounted(async () => { const r = await getAllCategories(); categories.value = r.data; loadSpu() })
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
.action-link { background: none; border: none; color: #667eea; cursor: pointer; font-size: 13px; font-family: inherit; margin-right: 8px; }
.action-link:hover { text-decoration: underline; }
.action-link.danger { color: #ef4444; }
.pagination-wrap { padding: 16px; display: flex; justify-content: flex-end; }
</style>
