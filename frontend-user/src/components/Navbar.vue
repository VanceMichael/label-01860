<template>
  <nav class="mc-nav" :class="{ scrolled }">
    <div class="container nav-inner">
      <router-link to="/" class="nav-logo" @click="mobileOpen=false">
        <div class="logo-block"><i class="ri-sword-fill"></i></div>
        <span class="logo-text">CraftWorld</span>
      </router-link>
      <button class="nav-toggle" @click="mobileOpen=!mobileOpen" :aria-label="mobileOpen?'关闭':'菜单'">
        <i :class="mobileOpen?'ri-close-line':'ri-menu-3-line'"></i>
      </button>
      <div class="nav-center" :class="{open:mobileOpen}">
        <router-link v-for="l in links" :key="l.to" :to="l.to" class="nav-link" @click="mobileOpen=false">
          <i :class="l.icon"></i><span>{{l.label}}</span>
        </router-link>
      </div>
      <div class="nav-right">
        <template v-if="authStore.user">
          <div class="user-badge">
            <div class="user-av">{{authStore.user.username?.charAt(0).toUpperCase()}}</div>
            <span>{{authStore.user.username}}</span>
          </div>
          <button class="btn btn-outline btn-sm" @click="authStore.logout()"><i class="ri-logout-box-r-line"></i>退出</button>
        </template>
        <template v-else>
          <router-link to="/login" class="btn btn-outline btn-sm"><i class="ri-user-line"></i>登录</router-link>
          <router-link to="/register" class="btn btn-primary btn-sm"><i class="ri-user-add-line"></i>注册</router-link>
        </template>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useAuthStore } from '../store/auth'
const authStore = useAuthStore()
const scrolled = ref(false)
const mobileOpen = ref(false)
const links = [
  {to:'/',label:'首页',icon:'ri-home-4-line'},
  {to:'/about',label:'服务器',icon:'ri-server-line'},
  {to:'/gameplay',label:'玩法',icon:'ri-gamepad-line'},
  {to:'/ranking',label:'排行榜',icon:'ri-trophy-line'},
  {to:'/faq',label:'Q&A',icon:'ri-question-answer-line'}
]
const onScroll=()=>{scrolled.value=window.scrollY>30}
onMounted(()=>{window.addEventListener('scroll',onScroll);authStore.fetchUser()})
onUnmounted(()=>window.removeEventListener('scroll',onScroll))
</script>

<style lang="scss" scoped>
.mc-nav{position:fixed;top:0;left:0;right:0;z-index:1000;padding:16px 0;transition:all .3s var(--ease);
  &.scrolled{padding:8px 0;background:rgba(10,10,20,0.85);backdrop-filter:blur(24px);border-bottom:1px solid rgba(255,255,255,0.04);box-shadow:0 4px 24px rgba(0,0,0,0.3);}
}
.nav-inner{display:flex;align-items:center;justify-content:space-between;gap:24px}
.nav-logo{display:flex;align-items:center;gap:10px;text-decoration:none;flex-shrink:0;
  .logo-block{width:36px;height:36px;background:linear-gradient(135deg,var(--mc-green),var(--mc-green-dark));border-radius:8px;display:flex;align-items:center;justify-content:center;box-shadow:0 2px 12px rgba(113,166,0,0.3);i{color:#fff;font-size:18px}}
  .logo-text{font-family:var(--font-pixel);font-size:14px;color:var(--mc-green);letter-spacing:1px}
}
.nav-center{display:flex;align-items:center;gap:4px}
.nav-link{display:flex;align-items:center;gap:6px;padding:8px 16px;color:var(--text-secondary);font-size:14px;font-weight:500;text-decoration:none;border-radius:var(--radius-sm);transition:all .2s var(--ease);
  i{font-size:16px}
  &:hover{color:var(--mc-green);background:rgba(113,166,0,0.08)}
  &.router-link-exact-active{color:var(--mc-green);background:rgba(113,166,0,0.12)}
}
.nav-right{display:flex;align-items:center;gap:10px;flex-shrink:0}
.user-badge{display:flex;align-items:center;gap:8px;span{color:var(--text-primary);font-size:14px}}
.user-av{width:32px;height:32px;border-radius:8px;background:linear-gradient(135deg,var(--mc-green),var(--mc-green-dark));color:#fff;display:flex;align-items:center;justify-content:center;font-weight:700;font-size:13px}
.btn-sm{padding:7px 16px;font-size:13px;i{font-size:15px}}
.nav-toggle{display:none;background:none;border:none;color:var(--text-primary);font-size:24px;cursor:pointer;padding:4px}
@media(max-width:768px){
  .nav-toggle{display:flex}
  .nav-center{display:none;&.open{display:flex;flex-direction:column;position:absolute;top:100%;left:0;right:0;background:rgba(10,10,20,0.95);backdrop-filter:blur(24px);padding:16px;gap:4px;border-bottom:1px solid rgba(255,255,255,0.06)}}
  .nav-right{display:none}
}
</style>
