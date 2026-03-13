<template>
  <div class="panel">
    <div class="panel-tb">
      <el-select v-model="statusFilter" placeholder="筛选状态" style="width:140px" clearable @change="loadData">
        <el-option label="待处理" :value="0"/>
        <el-option label="已回复" :value="1"/>
        <el-option label="已忽略" :value="2"/>
      </el-select>
      <el-input v-model="keyword" placeholder="搜索用户名 / 内容" style="width:280px;margin-left:12px" clearable @clear="loadData" @keyup.enter="loadData">
        <template #prefix><i class="ri-search-line"></i></template>
      </el-input>
    </div>
    <el-table :data="list" style="width:100%" class="feedback-table">
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column label="用户" width="180">
        <template #default="{row}">
          <div class="u-cell">
            <img :src="row.avatar || ''" :alt="row.username" class="u-av" @error="e=>e.target.src='data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 40 40%22><rect fill=%22%2371A600%22 width=%2240%22 height=%2240%22 rx=%228%22/><text x=%2220%22 y=%2226%22 text-anchor=%22middle%22 fill=%22white%22 font-size=%2216%22>'+(row.username?.charAt(0).toUpperCase()||'U')+'</text></svg>'">
            <div>
              <div class="username">{{row.username}}</div>
              <div class="contact" v-if="row.contact">{{row.contact}}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="留言内容" min-width="250" show-overflow-tooltip>
        <template #default="{row}">
          <div class="content-cell">{{row.content}}</div>
        </template>
      </el-table-column>
      <el-table-column label="回复" min-width="200" show-overflow-tooltip>
        <template #default="{row}">
          <div v-if="row.reply" class="reply-cell">
            <div class="reply-content">{{row.reply}}</div>
            <div class="reply-info">— {{row.replyAdminName || '管理员'}} · {{row.replyAt?.substring(0,16)}}</div>
          </div>
          <el-tag size="small" type="info" v-else>暂无回复</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{row}">
          <el-tag :type="row.status===0?'warning':row.status===1?'success':'info'" size="small" round>
            {{row.status===0?'待处理':row.status===1?'已回复':'已忽略'}}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="时间" width="160">
        <template #default="{row}">{{row.createdAt?.substring(0,16)}}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <div class="action-row">
            <el-button size="small" type="primary" text @click="openReply(row)">
              <i class="ri-reply-line"></i> {{row.reply ? '修改回复' : '回复'}}
            </el-button>
            <el-button size="small" type="danger" text @click="delFeedback(row)">
              <i class="ri-delete-bin-line"></i> 删除
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:20px;justify-content:flex-end" v-model:current-page="page" :page-size="10" :total="total" layout="total, prev, pager, next" @current-change="loadData"/>
  </div>

  <el-dialog v-model="replyDialogVisible" title="回复留言" width="560">
    <div class="reply-form">
      <div class="feedback-preview">
        <div class="preview-label">留言内容：</div>
        <div class="preview-content">{{currentFeedback?.content}}</div>
      </div>
      <el-form-item label="回复内容" required>
        <el-input v-model="replyForm.reply" type="textarea" :rows="4" placeholder="请输入回复内容" maxlength="1000" show-word-limit/>
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="replyForm.status">
          <el-radio :value="1">已回复</el-radio>
          <el-radio :value="2">已忽略</el-radio>
        </el-radio-group>
      </el-form-item>
    </div>
    <template #footer>
      <el-button @click="replyDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitReply" :loading="submitting">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { feedbackApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const page = ref(1)
const total = ref(0)
const keyword = ref('')
const statusFilter = ref(null)
const replyDialogVisible = ref(false)
const currentFeedback = ref(null)
const submitting = ref(false)

const replyForm = ref({
  reply: '',
  status: 1
})

async function loadData() {
  const r = await feedbackApi.list({
    page: page.value,
    size: 10,
    keyword: keyword.value,
    status: statusFilter.value
  })
  list.value = r.data.records
  total.value = r.data.total
}

function openReply(row) {
  currentFeedback.value = row
  replyForm.value = {
    reply: row.reply || '',
    status: row.reply ? row.status : 1
  }
  replyDialogVisible.value = true
}

async function submitReply() {
  if (!replyForm.value.reply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  submitting.value = true
  try {
    await feedbackApi.reply(currentFeedback.value.id, replyForm.value)
    ElMessage.success('回复成功')
    replyDialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function delFeedback(row) {
  await ElMessageBox.confirm('确定删除该留言？', '提示', { type: 'warning' })
  await feedbackApi.delete(row.id)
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

.panel-tb {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.u-cell {
  display: flex;
  align-items: center;
  gap: 10px;

  .u-av {
    width: 32px;
    height: 32px;
    border-radius: 8px;
    object-fit: cover;
    flex-shrink: 0;
  }

  .username {
    color: var(--text-primary);
    font-size: 13px;
    font-weight: 500;
  }

  .contact {
    color: var(--text-muted);
    font-size: 11px;
  }
}

.content-cell {
  color: var(--text-secondary);
  font-size: 13px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.reply-cell {
  .reply-content {
    color: var(--mc-green);
    font-size: 13px;
    line-height: 1.5;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .reply-info {
    color: var(--text-muted);
    font-size: 11px;
    margin-top: 4px;
  }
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

    i {
      font-size: 14px;
    }
  }
}

.reply-form {
  .feedback-preview {
    margin-bottom: 20px;
    padding: 16px;
    background: rgba(113, 166, 0, 0.05);
    border-radius: 8px;
    border-left: 3px solid var(--mc-green);
  }

  .preview-label {
    color: var(--text-muted);
    font-size: 12px;
    margin-bottom: 4px;
  }

  .preview-content {
    color: var(--text-primary);
    line-height: 1.6;
  }
}

.feedback-table {
  :deep(.el-table-cell) {
    padding-top: 12px;
    padding-bottom: 12px;
  }
}
</style>
