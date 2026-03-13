<template>
  <div class="auth-page">
    <div class="auth-bg"><div class="auth-particles"><div v-for="i in 15" :key="i" class="particle" :style="ps(i)"></div></div></div>
    <div class="glass-card auth-card">
      <div class="auth-header">
        <div class="auth-logo"><i class="ri-key-2-fill"></i></div>
        <h2>重置密码</h2><p>验证邮箱以设置新密码</p>
      </div>
      <form @submit.prevent="handleReset">
        <div class="fg">
          <label><i class="ri-mail-line"></i> 邮箱</label>
          <div class="input-group">
            <input class="input-field" v-model="form.email" type="email" placeholder="请输入注册邮箱" required :disabled="step===2" />
            <button type="button" class="btn-code" :disabled="cd>0 || loading || step===2" @click="sendCode">
              {{cd>0 ? `${cd}s后重发` : '获取验证码'}}
            </button>
          </div>
        </div>
        
        <div class="fg" v-if="step===1">
           <p class="tip">验证码已发送，请查看控制台模拟输出</p>
        </div>

        <div class="fg">
          <label><i class="ri-shield-keyhole-line"></i> 验证码</label>
          <input class="input-field" v-model="form.code" placeholder="6位验证码" required />
        </div>
        
        <div class="fg">
          <label><i class="ri-lock-line"></i> 新密码</label>
          <input class="input-field" v-model="form.newPassword" type="password" placeholder="需包含大小写字母和数字" required />
        </div>

        <button class="btn btn-primary" style="width:100%" :disabled="loading" type="submit">
          <i :class="loading?'ri-loader-4-line spin':'ri-check-line'"></i>{{loading?'提交中...':'重置密码'}}
        </button>
      </form>
      <div class="auth-footer"><router-link to="/login"><i class="ri-arrow-left-line"></i> 返回登录</router-link></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../api'
import { showToast } from '../components/Toast.vue'

const router=useRouter(), loading=ref(false), step=ref(1), cd=ref(0)
const form=reactive({email:'', code:'', newPassword:''})
let timer=null

const ps=i=>({left:`${Math.random()*100}%`,top:`${Math.random()*100}%`,animationDelay:`${Math.random()*5}s`,animationDuration:`${3+Math.random()*4}s`,width:`${2+Math.random()*3}px`,height:`${2+Math.random()*3}px`})

async function sendCode() {
  if(!form.email) return showToast('请先输入邮箱','error')
  loading.value=true
  try {
    const res = await authApi.forgotPassword(form.email)
    showToast('验证码已发送(模拟环境请看F12控制台)')
    console.log('Mock Code:', res.data.code) // For demo
    startCd()
  } catch(e) {
    showToast(e.message||'发送失败','error')
  } finally {
    loading.value=false
  }
}

function startCd() {
  cd.value=60
  timer=setInterval(()=>{
    cd.value--
    if(cd.value<=0) clearInterval(timer)
  },1000)
}

async function handleReset() {
  if(!form.email||!form.code||!form.newPassword) return showToast('请填写完整信息','error')
  if(!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{6,}$/.test(form.newPassword)) return showToast('密码需包含大小写字母和数字，至少6位','error')
  
  loading.value=true
  try {
    await authApi.resetPassword(form)
    showToast('密码重置成功，请登录')
    router.push('/login')
  } catch(e) {
    showToast(e.message||'重置失败','error')
  } finally {
    loading.value=false
  }
}
</script>

<style lang="scss" scoped>
.auth-page{min-height:100vh;display:flex;align-items:center;justify-content:center;padding:80px 24px;position:relative}
.auth-bg{position:fixed;inset:0;background:linear-gradient(135deg,#0a0a14 0%,#0f1a08 50%,#0a0a14 100%)}
.auth-particles{position:absolute;inset:0;.particle{position:absolute;background:var(--mc-green);border-radius:1px;opacity:0.2;animation:float infinite ease-in-out}}
.auth-card{width:100%;max-width:420px;padding:48px 40px;position:relative;z-index:1}
.auth-header{text-align:center;margin-bottom:36px}
.auth-logo{width:56px;height:56px;margin:0 auto 16px;background:linear-gradient(135deg,var(--mc-green),var(--mc-green-dark));border-radius:14px;display:flex;align-items:center;justify-content:center;box-shadow:0 4px 20px rgba(113,166,0,0.3);i{color:#fff;font-size:24px}}
.auth-header h2{color:var(--mc-green);font-size:22px;margin-bottom:6px;font-weight:700}
.auth-header p{color:var(--text-secondary);font-size:14px}
.fg{margin-bottom:20px;label{display:flex;align-items:center;gap:6px;color:var(--text-secondary);font-size:13px;margin-bottom:8px;font-weight:500;i{font-size:14px;color:var(--mc-green)}}}
.input-group{display:flex;gap:10px}
.btn-code{padding:0 16px;background:rgba(113,166,0,0.1);border:1px solid rgba(113,166,0,0.2);color:var(--mc-green);border-radius:8px;cursor:pointer;font-size:13px;white-space:nowrap;transition:all .2s;
  &:hover:not(:disabled){background:var(--mc-green);color:#fff}
  &:disabled{opacity:0.5;cursor:not-allowed}
}
.tip{font-size:12px;color:var(--mc-green);margin-top:-10px;margin-bottom:16px}
.auth-footer{text-align:center;margin-top:28px;color:var(--text-secondary);font-size:14px;a{color:var(--mc-green);font-weight:600;display:inline-flex;align-items:center;gap:2px}}
.spin{animation:spin 1s linear infinite}
@keyframes spin{to{transform:rotate(360deg)}}
</style>
