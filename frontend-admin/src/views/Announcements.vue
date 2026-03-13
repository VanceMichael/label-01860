<template>
  <div class="panel">
    <div class="panel-tb">
      <el-button type="primary" @click="openDialog()">
        <i class="ri-add-line" style="margin-right:6px"></i>新建公告
      </el-button>
    </div>
    <el-table :data="list" style="width:100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="200">
        <template #default="{ row }">
          <span class="cell-title">{{ row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small" round>
            <i :class="row.status === 1 ? 'ri-eye-line' : 'ri-eye-off-line'" style="margin-right:4px"></i>
            {{ row.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="170">
        <template #default="{ row }">
          <span class="cell-time">
            <i class="ri-time-line"></i>{{ row.createdAt?.substring(0, 16).replace('T', ' ') }}
          </span>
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
    <el-pagination
      style="margin-top:20px;justify-content:flex-end"
      v-model:current-page="page"
      :page-size="10"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="loadData"
    />

    <el-dialog v-model="dlgVis" :title="editId ? '编辑公告' : '新建公告'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入公告内容" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0"><i class="ri-draft-line" style="margin-right:4px"></i>草稿</el-radio>
            <el-radio :value="1"><i class="ri-send-plane-line" style="margin-right:4px"></i>发布</el-radio>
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
import { announcementApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const page = ref(1)
const total = ref(0)
const dlgVis = ref(false)
const saving = ref(false)
const editId = ref(null)
const form = reactive({ title: '', content: '', status: 0 })

async function loadData() {
  const r = await announcementApi.list({ page: page.value, size: 10 })
  list.value = r.data.records
  total.value = r.data.total
}

function openDialog(row) {
  editId.value = row?.id || null
  form.title = row?.title || ''
  form.content = row?.content || ''
  form.status = row?.status ?? 0
  dlgVis.value = true
}

async function handleSave() {
  saving.value = true
  try {
    if (editId.value) await announcementApi.update(editId.value, form)
    else await announcementApi.create(form)
    ElMessage.success('保存成功')
    dlgVis.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定删除该公告？', '提示')
  await announcementApi.delete(id)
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
.cell-time {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--text-secondary);
  font-size: 13px;
}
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
