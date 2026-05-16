<template>
  <div>
    <div class="page-header">
      <div class="page-title">系统规则配置</div>
      <div class="page-subtitle">管理系统借阅规则和参数配置</div>
    </div>
    <div class="panel">
      <div class="table-wrap">
        <table class="custom-table">
          <thead><tr><th>规则键名</th><th>当前值</th><th>描述</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="row in rules" :key="row.ruleKey">
              <td style="font-weight: 500;">{{ row.ruleKey }}</td>
              <td>
                <template v-if="editingKey === row.ruleKey">
                  <input class="inline-input" v-model="editValue" />
                </template>
                <template v-else>{{ row.ruleValue }}</template>
              </td>
              <td>{{ row.description || '-' }}</td>
              <td>
                <template v-if="editingKey === row.ruleKey">
                  <button class="action-link" @click="saveRule(row)">保存</button>
                  <button class="action-link" style="color:#9ca3af" @click="editingKey = ''">取消</button>
                </template>
                <template v-else>
                  <button class="action-link" @click="startEdit(row)">编辑</button>
                </template>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSystemRules, updateSystemRule } from '../../api/staff'
import { ElMessage } from 'element-plus'

const rules = ref([]); const editingKey = ref(''); const editValue = ref('')
const loadData = async () => { const r = await getSystemRules(); rules.value = r.data }
const startEdit = (row) => { editingKey.value = row.ruleKey; editValue.value = row.ruleValue }
const saveRule = async (row) => { await updateSystemRule(row.ruleKey, { ruleValue: editValue.value }); ElMessage.success('更新成功'); editingKey.value = ''; loadData() }
onMounted(loadData)
</script>

<style scoped>
.page-header { margin-bottom: 24px; }
.page-title { font-size: 24px; font-weight: 700; color: #1f2937; margin-bottom: 8px; }
.page-subtitle { font-size: 13px; color: #9ca3af; }
.panel { background: white; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f0f0f0; overflow: hidden; }
.table-wrap { overflow-x: auto; }
.custom-table { width: 100%; border-collapse: collapse; }
.custom-table th { background: #f9fafb; padding: 12px 16px; text-align: left; font-size: 12px; font-weight: 600; color: #6b7280; border-bottom: 1px solid #e5e7eb; }
.custom-table td { padding: 12px 16px; border-bottom: 1px solid #f0f0f0; font-size: 13px; color: #374151; }
.custom-table tr:hover { background: #fafbfc; }
.inline-input { padding: 6px 10px; border: 1px solid #667eea; border-radius: 4px; font-size: 13px; width: 100px; font-family: inherit; }
.inline-input:focus { outline: none; box-shadow: 0 0 0 2px rgba(102,126,234,0.2); }
.action-link { background: none; border: none; color: #667eea; cursor: pointer; font-size: 13px; font-family: inherit; margin-right: 8px; }
.action-link:hover { text-decoration: underline; }
</style>
