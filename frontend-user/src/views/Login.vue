<template>
  <div class="auth-page">
    <div class="auth-bg"><div class="auth-particles"><div v-for="i in 15" :key="i" class="particle" :style="ps(i)"></div></div></div>
    <div class="glass-card auth-card">
      <div class="auth-header">
        <div class="auth-logo"><i class="ri-sword-fill"></i></div>
        <h2>欢迎回来</h2><p>登录你的 CraftWorld 账号</p>
      </div>
      <form @submit.prevent="handleLogin">
        <div class="fg"><label><i class="ri-user-line"></i> 用户名</label><input class="input-field" v-model="form.username" placeholder="请输入用户名" required /></div>
        <div class="fg"><label><i class="ri-lock-line"></i> 密码</label><input class="input-field" v-model="form.password" type="password" placeholder="请输入密码" required /></div>
     <div class="form-opts">
          <label class="ck-wrap"><input type="checkbox" v-model="form.rememberMe" /> 记住密码</label>
          <router-link to="/forgot-password" class="forgot">忘记密码？</router-link>
        </div>
        <button class="btn btn-primary" style="width:100%" :disabled="loading" type="submit">
          <i :class="loading?'ri-loader-4-line spin':'ri-login-box-line'"></i>{{loading?'登录中...':'登 录'}}
        </button>
      </form>
      <div class="auth-footer">还没有账号？<router-link to="/register">立即注册 <i class="ri-arrow-right-s-line"></i></router-link></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'
import { showToast } from '../components/Toast.vue'
const router=useRouter(),authStore=useAuthStore(),loading=ref(false)
const form=reactive({username:'',password:'',rememberMe:false})
const ps=i=>({left:`${Math.random()*100}%`,top:`${Math.random()*100}%`,animationDelay:`${Math.random()*5}s`,animationDuration:`${3+Math.random()*4}s`,width:`${2+Math.random()*3}px`,height:`${2+Math.random()*3}px`})
async function handleLogin(){
  if(!form.username||!form.password) return showToast('请填写完整信息','error')
  loading.value=true
  try{await authStore.login(form);showToast('登录成功');router.push('/')}
  catch(e){showToast(e.message||'登录失败','error')}
  finally{loading.value=false}
}
</script>

<style lang="scss" scoped>
.auth-page{min-height:100vh;display:flex;align-items:center;justify-content:center;padding:80px 24px;position:relative}
.auth-bg{position:fixed;inset:0;background:linear-gradient(135deg,#0a0a14 0%,#0f1a08 50%,#0a0a14 100%)}
.auth-particles{position:absolute;inset:0;.particle{position:absolute;background:var(--mc-green);border-radius:1px;opacity:0.2;animation:float infinite ease-in-out}}
.auth-card{width:100%;max-width:420px;padding:48px 40px;position:relative;z-index:1;&:hover{transform:none}}
.auth-header{text-align:center;margin-bottom:36px}
.auth-logo{width:56px;height:56px;margin:0 auto 16px;background:linear-gradient(135deg,var(--mc-green),var(--mc-green-dark));border-radius:14px;display:flex;align-items:center;justify-content:center;box-shadow:0 4px 20px rgba(113,166,0,0.3);i{color:#fff;font-size:24px}}
.auth-header h2{color:var(--mc-green);font-size:22px;margin-bottom:6px;font-weight:700}
.auth-header p{color:var(--text-secondary);font-size:14px}
.fg{margin-bottom:20px;label{display:flex;align-items:center;gap:6px;color:var(--text-secondary);font-size:13px;margin-bottom:8px;font-weight:500;i{font-size:14px;color:var(--mc-green)}}}
.form-opts{display:flex;justify-content:space-between;align-items:center;margin-bottom:24px;font-size:13px}
.ck-wrap{color:var(--text-secondary);display:flex;align-items:center;gap:8px;cursor:pointer;input{accent-color:var(--mc-green)}}
.forgot{color:var(--mc-green);font-size:13px;font-weight:500}
.auth-footer{text-align:center;margin-top:28px;color:var(--text-secondary);font-size:14px;a{color:var(--mc-green);font-weight:600;display:inline-flex;align-items:center;gap:2px}}
.spin{animation:spin 1s linear infinite}
@keyframes spin{to{transform:rotate(360deg)}}
</style>
