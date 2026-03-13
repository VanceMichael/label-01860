<template>
  <div class="panel">
    <div class="panel-tb">
      <el-select v-model="module" placeholder="筛选模块" clearable style="width:220px" @change="loadData">
        <template #prefix><i class="ri-filter-3-line"></i></template>
        <el-option label="认证" value="认证"/><el-option label="用户管理" value="用户管理"/><el-option label="公告管理" value="公告管理"/><el-option label="FAQ管理" value="FAQ管理"/><el-option label="服务器管理" value="服务器管理"/>
      </el-select>
    </div>
    <el-table :data="list" style="width:100%">
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column prop="module" label="模块" width="120"><template #default="{row}"><el-tag size="small" round type="info">{{row.module}}</el-tag></template></el-table-column>
      <el-table-column prop="action" label="操作" width="120">
        <template #default="{row}"><span class="act-text"><i :class="actIcon(row.action)"></i>{{row.action}}</span></template>
      </el-table-column>
      <el-table-column prop="detail" label="详情" show-overflow-tooltip/>
      <el-table-column prop="ip" label="IP" width="140"><template #default="{row}"><span style="font-family:monospace;font-size:13px;color:var(--text-secondary)">{{row.ip}}</span></template></el-table-column>
      <el-table-column prop="createdAt" label="时间" width="180">
        <template #default="{row}"><span style="color:var(--text-secondary);font-size:13px"><i class="ri-time-line" style="margin-right:4px"></i>{{row.createdAt?.substring(0,16).replace('T',' ')}}</span></template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:20px;justify-content:flex-end" v-model:current-page="page" :page-size="20" :total="total" layout="total, prev, pager, next" @current-change="loadData"/>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { logApi } from '../api'
const list=ref([]),page=ref(1),total=ref(0),module=ref('')
const icons={'登录':'ri-login-box-line','创建':'ri-add-circle-line','更新':'ri-edit-line','删除':'ri-delete-bin-line'}
const actIcon=a=>icons[a]||'ri-settings-3-line'
async function loadData(){const r=await logApi.list({page:page.value,size:20,module:module.value||undefined});list.value=r.data.records;total.value=r.data.total}
onMounted(loadData)
</script>

<style lang="scss" scoped>
.panel{background:var(--glass-bg);border:1px solid var(--glass-border);border-radius:var(--radius-md);padding:24px}
.panel-tb{margin-bottom:20px}
.act-text{display:flex;align-items:center;gap:4px;color:var(--text-secondary);font-size:14px;i{font-size:15px;color:var(--mc-green)}}
</style>
