<template>
  <div class="auth-page">
    <div class="auth-bg"><div class="auth-particles"><div v-for="i in 15" :key="i" class="particle" :style="ps(i)"></div></div></div>
    <div class="glass-card auth-card">
      <div class="auth-header">
        <div class="auth-logo"><i class="ri-sword-fill"></i></div>
        <h2>加入 CraftWorld</h2><p>创建你的账号，开始冒险之旅</p>
      </div>
      <form @submit.prevent="handleRegister">
        <div class="fg"><label><i class="ri-user-line"></i> 用户名</label><input class="input-field" v-model="form.username" placeholder="3-20位字符" required /></div>
        
        <div class="fg">
          <label><i class="ri-mail-line"></i> 邮箱</label>
          <div class="input-group">
            <input class="input-field" v-model="form.email" type="email" placeholder="请输入邮箱" required />
            <button type="button" class="btn-code" :disabled="cd>0 || sending" @click="sendCode">
              {{cd>0 ? `${cd}s` : '获取验证码'}}
            </button>
          </div>
        </div>

        <div class="fg">
          <label><i class="ri-shield-keyhole-line"></i> 验证码</label>
          <input class="input-field" v-model="form.emailCode" placeholder="请输入验证码" required />
        </div>

        <div class="fg">
          <label><i class="ri-lock-line"></i> 密码</label><input class="input-field" v-model="form.password" type="password" placeholder="需包含大小写字母和数字" required />
          <div class="str-wrap"><div class="str-bar" :class="strClass" :style="{width:strPct+'%'}"></div></div>
          <span class="str-text" v-if="form.password"><i :class="strIcon"></i> 密码强度: {{strLabel}}</span>
        </div>
        <div class="fg"><label><i class="ri-lock-check-line"></i> 确认密码</label><input class="input-field" v-model="confirmPwd" type="password" placeholder="再次输入密码" required /></div>
        <button class="btn btn-primary" style="width:100%" :disabled="loading" type="submit">
          <i :class="loading?'ri-loader-4-line spin':'ri-user-add-line'"></i>{{loading?'注册中...':'注 册'}}
        </button>
      </form>
      <div class="auth-footer">已有账号？<router-link to="/login">立即登录 <i class="ri-arrow-right-s-line"></i></router-link></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'
import { authApi } from '../api'
import { showToast } from '../components/Toast.vue'
const router=useRouter(),authStore=useAuthStore(),loading=ref(false),confirmPwd=ref(''),sending=ref(false),cd=ref(0)
const form=reactive({username:'',email:'',password:'',emailCode:''})
let timer=null

const ps=i=>({left:`${Math.random()*100}%`,top:`${Math.random()*100}%`,animationDelay:`${Math.random()*5}s`,animationDuration:`${3+Math.random()*4}s`,width:`${2+Math.random()*3}px`,height:`${2+Math.random()*3}px`})
const str=computed(()=>{const p=form.password;if(!p)return 0;let s=0;if(p.length>=6)s++;if(/[a-z]/.test(p))s++;if(/[A-Z]/.test(p))s++;if(/\d/.test(p))s++;if(/[^a-zA-Z0-9]/.test(p))s++;return s})
const strPct=computed(()=>(str.value/5)*100)
const strClass=computed(()=>str.value<=2?'weak':str.value<=3?'medium':'strong')
const strLabel=computed(()=>!form.password?'':str.value<=2?'弱':str.value<=3?'中':'强')
const strIcon=computed(()=>str.value<=2?'ri-shield-line':str.value<=3?'ri-shield-check-line':'ri-shield-star-line')

async function sendCode() {
  if(!form.email) return showToast('请先输入邮箱','error')
  sending.value=true
  try {
    const res = await authApi.sendEmailCode(form.email)
    showToast('验证码已发送(模拟环境请看F12控制台)')
    console.log('Mock Code:', res.data.code)
    cd.value=60
    timer=setInterval(()=>{
      cd.value--
      if(cd.value<=0) clearInterval(timer)
    },1000)
  } catch(e) {
    showToast(e.message||'发送失败','error')
  } finally {
    sending.value=false
  }
}

async function handleRegister(){
  if(!form.username||!form.email||!form.password||!form.emailCode) return showToast('请填写完整信息','error')
  if(form.password!==confirmPwd.value) return showToast('两次密码不一致','error')
  if(!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{6,}$/.test(form.password)) return showToast('密码需包含大小写字母和数字，至少6位','error')
  loading.value=true
  try{await authStore.register(form);showToast('注册成功');router.push('/')}
  catch(e){showToast(e.message||'注册失败','error')}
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
.input-group{display:flex;gap:10px}
.btn-code{padding:0 16px;background:rgba(113,166,0,0.1);border:1px solid rgba(113,166,0,0.2);color:var(--mc-green);border-radius:8px;cursor:pointer;font-size:13px;white-space:nowrap;transition:all .2s;
  &:hover:not(:disabled){background:var(--mc-green);color:#fff}
  &:disabled{opacity:0.5;cursor:not-allowed}
}
.str-wrap{height:4px;background:rgba(255,255,255,0.06);border-radius:2px;margin-top:10px;overflow:hidden}
.str-bar{height:100%;border-radius:2px;transition:width .3s,background .3s;
  &.weak{background:linear-gradient(90deg,#f44336,#ff5722)}&.medium{background:linear-gradient(90deg,#ff9800,#ffc107)}&.strong{background:linear-gradient(90deg,#4caf50,var(--mc-green))}
}
.str-text{font-size:12px;color:var(--text-muted);margin-top:6px;display:flex;align-items:center;gap:4px;i{font-size:13px}}
.auth-footer{text-align:center;margin-top:28px;color:var(--text-secondary);font-size:14px;a{color:var(--mc-green);font-weight:600;display:inline-flex;align-items:center;gap:2px}}
.spin{animation:spin 1s linear infinite}
@keyframes spin{to{transform:rotate(360deg)}}
</style>
