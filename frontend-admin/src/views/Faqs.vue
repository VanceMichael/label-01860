<template>
  <div class="panel">
    <div class="panel-tb">
      <el-button type="primary" @click="openDialog()">
        <i class="ri-add-line" style="margin-right:6px"></i>新建FAQ
      </el-button>
    </div>
    <el-table :data="list" style="width:100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="question" label="问题" min-width="200">
        <template #default="{ row }">
          <span class="cell-title">{{ row.question }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="category" label="分类" width="120">
        <template #default="{ row }">
          <el-tag size="small" round type="info">{{ row.category }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small" round>
            <i :class="row.status === 1 ? 'ri-eye-line' : 'ri-eye-off-line'" style="margin-right:4px"></i>
            {{ row.status === 1 ? '显示' : '隐藏' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <div class="action-row">
            <el-button size="small" text type="primary" @click="openDialog(row)">
              <i class="ri-edit-line"></i>编辑
            </el-button>
            <el-button size="small" text type="danger" @click="handleDelete(row.id)">
              <i class="ri-delete-bin-line"></i>删除
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dlgVis" :title="editId ? '编辑FAQ' : '新建FAQ'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="问题">
          <el-input v-model="form.question" placeholder="请输入问题" />
        </el-form-item>
        <el-form-item label="回答">
          <el-input v-model="form.answer" type="textarea" :rows="4" placeholder="请输入回答" />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="form.category" placeholder="如：入门指南" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0"><i class="ri-eye-off-line" style="margin-right:4px"></i>隐藏</el-radio>
            <el-radio :value="1"><i class="ri-eye-line" style="margin-right:4px"></i>显示</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dlgVis = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">
          <i class="ri-save-line" style="margin-right:6px" v-if="!saving"></i>保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { faqApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const dlgVis = ref(false)
const saving = ref(false)
const editId = ref(null)
const form = reactive({ question: '', answer: '', category: '', sortOrder: 0, status: 1 })

async function loadData() {
  const r = await faqApi.listAll()
  list.value = r.data
}

function openDialog(row) {
  editId.value = row?.id || null
  form.question = row?.question || ''
  form.answer = row?.answer || ''
  form.category = row?.category || ''
  form.sortOrder = row?.sortOrder ?? 0
  form.status = row?.status ?? 1
  dlgVis.value = true
}

async function handleSave() {
  saving.value = true
  try {
    if (editId.value) await faqApi.update(editId.value, form)
    else await faqApi.create(form)
    ElMessage.success('保存成功')
    dlgVis.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定删除该FAQ？', '提示')
  await faqApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<style lang="scss" scoped>
.panel {
  background: var(--glass-bg);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-md);
  padding: 24px;
}
.panel-tb { margin-bottom: 20px; }
.cell-title { font-weight: 500; color: var(--text-primary); }
.action-row {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
  .el-button {
    display: inline-flex;
    align-items: center;
    gap: 3px;
    i { font-size: 14px; }
  }
}
</style>
