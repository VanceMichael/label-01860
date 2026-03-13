<template>
  <div class="panel">
    <div class="panel-hb"><h3><i class="ri-server-line"></i> 服务器状态管理</h3></div>
    <el-form :model="form" label-width="120px" v-if="loaded">
      <el-form-item label="服务器IP"><el-input v-model="form.serverIp" placeholder="play.mcserver.com"><template #prefix><i class="ri-global-line"></i></template></el-input></el-form-item>
      <el-form-item label="在线人数"><el-input-number v-model="form.onlinePlayers" :min="0"/></el-form-item>
      <el-form-item label="最大人数"><el-input-number v-model="form.maxPlayers" :min="1"/></el-form-item>
      <el-form-item label="游戏版本"><el-input v-model="form.version" placeholder="1.20.4"><template #prefix><i class="ri-gamepad-line"></i></template></el-input></el-form-item>
      <el-form-item label="MOTD"><el-input v-model="form.motd" placeholder="欢迎来到 CraftWorld"><template #prefix><i class="ri-chat-smile-2-line"></i></template></el-input></el-form-item>
      <el-form-item label="在线状态"><el-switch v-model="form.isOnline" active-text="在线" inactive-text="离线"/></el-form-item>
      <el-form-item><el-button type="primary" :loading="saving" @click="handleSave"><i class="ri-save-line" style="margin-right:6px" v-if="!saving"></i>保存设置</el-button></el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { serverApi } from '../api'
import { ElMessage } from 'element-plus'
const loaded=ref(false),saving=ref(false)
const form=reactive({serverIp:'',onlinePlayers:0,maxPlayers:100,version:'',motd:'',isOnline:false})
onMounted(async()=>{const r=await serverApi.getStatus();Object.assign(form,r.data);loaded.value=true})
async function handleSave(){saving.value=true;try{await serverApi.updateStatus(form);ElMessage.success('保存成功')}finally{saving.value=false}}
</script>

<style lang="scss" scoped>
.panel{background:var(--glass-bg);border:1px solid var(--glass-border);border-radius:var(--radius-md);padding:32px;max-width:640px}
.panel-hb{margin-bottom:28px;h3{color:var(--text-primary);font-size:16px;font-weight:600;display:flex;align-items:center;gap:8px;i{color:var(--mc-green);font-size:20px}}}
</style>
