<template>
  <div class="panel">
    <div class="panel-tb">
      <el-input v-model="keyword" placeholder="搜索用户名 / 邮箱" style="width:280px" clearable @clear="loadData" @keyup.enter="loadData">
        <template #prefix><i class="ri-search-line"></i></template>
      </el-input>
    </div>
    <el-table :data="list" style="width:100%">
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column prop="username" label="用户名">
        <template #default="{row}"><div class="u-cell"><div class="u-av">{{row.username?.charAt(0).toUpperCase()}}</div><span>{{row.username}}</span></div></template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱"/>
      <el-table-column prop="role" label="角色" width="110">
        <template #default="{row}"><el-tag :type="row.role===1?'warning':'info'" size="small" round><i :class="row.role===1?'ri-shield-star-line':'ri-user-line'" style="margin-right:4px"></i>{{row.role===1?'管理员':'用户'}}</el-tag></template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small" round>{{row.status===1?'正常':'禁用'}}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <div class="action-row">
            <el-button size="small" :type="row.status === 1 ? 'danger' : 'success'" text @click="toggleStatus(row)">
              <i :class="row.status === 1 ? 'ri-forbid-line' : 'ri-checkbox-circle-line'"></i>
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:20px;justify-content:flex-end" v-model:current-page="page" :page-size="10" :total="total" layout="total, prev, pager, next" @current-change="loadData"/>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
const list=ref([]),page=ref(1),total=ref(0),keyword=ref('')
async function loadData(){const r=await userApi.list({page:page.value,size:10,keyword:keyword.value});list.value=r.data.records;total.value=r.data.total}
async function toggleStatus(row){await ElMessageBox.confirm(`确定${row.status===1?'禁用':'启用'}该用户？`,'提示');await userApi.updateStatus(row.id,row.status===1?0:1);ElMessage.success('操作成功');loadData()}
onMounted(loadData)
</script>

<style lang="scss" scoped>
.panel{background:var(--glass-bg);border:1px solid var(--glass-border);border-radius:var(--radius-md);padding:24px}
.panel-tb{margin-bottom:20px}
.u-cell{display:flex;align-items:center;gap:10px}
.u-av{width:32px;height:32px;border-radius:8px;background:rgba(113,166,0,0.15);color:var(--mc-green);display:flex;align-items:center;justify-content:center;font-weight:700;font-size:13px;flex-shrink:0}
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
