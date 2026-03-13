<template>
  <div class="login-page">
    <div class="login-bg"><div class="login-particles"><div v-for="i in 20" :key="i" class="particle" :style="ps(i)"></div></div><div class="login-grid"></div></div>
    <div class="login-card">
      <div class="login-header">
        <div class="login-logo"><i class="ri-sword-fill"></i></div>
        <h2>CraftWorld</h2><p>管理后台控制面板</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" @submit.prevent="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="管理员用户名" size="large">
            <template #prefix><i class="ri-user-line" style="color:var(--text-muted)"></i></template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" placeholder="密码" type="password" show-password size="large">
            <template #prefix><i class="ri-lock-line" style="color:var(--text-muted)"></i></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleLogin" style="width:100%" size="large">
            <i class="ri-login-box-line" style="margin-right:6px" v-if="!loading"></i>{{loading?'登录中...':'登 录'}}
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-footer"><i class="ri-shield-check-line"></i> 仅限管理员访问</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'
import { ElMessage } from 'element-plus'
const router=useRouter(),authStore=useAuthStore(),formRef=ref(),loading=ref(false)
const form=reactive({username:'',password:''})
const rules={username:[{required:true,message:'请输入用户名',trigger:'blur'}],password:[{required:true,message:'请输入密码',trigger:'blur'}]}
const ps=i=>({left:`${Math.random()*100}%`,top:`${Math.random()*100}%`,animationDelay:`${Math.random()*5}s`,animationDuration:`${3+Math.random()*4}s`,width:`${2+Math.random()*3}px`,height:`${2+Math.random()*3}px`})
async function handleLogin(){
  await formRef.value?.validate();loading.value=true
  try{const res=await authStore.login(form);if(res.data.user.role!==1){authStore.logout();ElMessage.error('无管理员权限');return}ElMessage.success('登录成功');router.push('/dashboard')}catch{}
  finally{loading.value=false}
}
</script>

<style lang="scss" scoped>
.login-page{min-height:100vh;display:flex;align-items:center;justify-content:center;position:relative}
.login-bg{position:fixed;inset:0;background:linear-gradient(135deg,#0a0a14 0%,#0f1a08 50%,#0a0a14 100%)}
.login-particles{position:absolute;inset:0;.particle{position:absolute;background:var(--mc-green);border-radius:1px;opacity:0.2;animation:mcFloat infinite ease-in-out}}
.login-grid{position:absolute;inset:0;background-image:linear-gradient(rgba(113,166,0,0.02) 1px,transparent 1px),linear-gradient(90deg,rgba(113,166,0,0.02) 1px,transparent 1px);background-size:48px 48px}
@keyframes mcFloat{0%,100%{transform:translateY(0) rotate(0deg);opacity:0.2}50%{transform:translateY(-30px) rotate(180deg);opacity:0.5}}
.login-card{width:420px;padding:48px 40px;background:rgba(255,255,255,0.05);backdrop-filter:blur(24px);border-radius:20px;border:1px solid rgba(255,255,255,0.06);box-shadow:0 16px 48px rgba(0,0,0,0.4);position:relative;z-index:1;
  &::before{content:'';position:absolute;top:0;left:0;right:0;height:1px;background:linear-gradient(90deg,transparent,rgba(255,255,255,0.08),transparent)}
}
.login-header{text-align:center;margin-bottom:36px}
.login-logo{width:60px;height:60px;margin:0 auto 16px;background:linear-gradient(135deg,var(--mc-green),var(--mc-green-dark));border-radius:16px;display:flex;align-items:center;justify-content:center;box-shadow:0 4px 24px rgba(113,166,0,0.3);i{color:#fff;font-size:28px}}
.login-header h2{font-family:var(--font-pixel);color:var(--mc-green);font-size:20px;margin-bottom:6px;letter-spacing:2px}
.login-header p{color:var(--text-secondary);font-size:14px}
.login-footer{text-align:center;margin-top:20px;color:var(--text-muted);font-size:12px;display:flex;align-items:center;justify-content:center;gap:6px;i{font-size:14px}}
</style>
