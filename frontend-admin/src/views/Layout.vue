<template>
  <el-container class="admin-layout">
    <el-aside width="240px" class="admin-sidebar">
      <div class="sidebar-header">
        <div class="sidebar-logo"><i class="ri-sword-fill"></i></div>
        <div class="sidebar-brand"><span class="brand-name">CraftWorld</span><span class="brand-sub">Admin Panel</span></div>
      </div>
      <el-menu :default-active="route.path" router background-color="transparent" text-color="#9CA3AF" active-text-color="#71A600">
        <el-menu-item index="/dashboard"><i class="ri-dashboard-3-line mi"></i><span>仪表盘</span></el-menu-item>
        <el-menu-item index="/users"><i class="ri-group-line mi"></i><span>用户管理</span></el-menu-item>
        <el-menu-item index="/announcements"><i class="ri-megaphone-line mi"></i><span>公告管理</span></el-menu-item>
        <el-menu-item index="/faqs"><i class="ri-question-answer-line mi"></i><span>FAQ管理</span></el-menu-item>
        <el-menu-item index="/feedbacks"><i class="ri-chat-3-line mi"></i><span>留言管理</span></el-menu-item>
        <el-menu-item index="/server"><i class="ri-server-line mi"></i><span>服务器状态</span></el-menu-item>
        <el-menu-item index="/logs"><i class="ri-file-list-3-line mi"></i><span>操作日志</span></el-menu-item>
      </el-menu>
      <div class="sidebar-footer"><span class="status-dot"></span><span>服务器运行中</span></div>
    </el-aside>
    <el-container class="admin-main">
      <el-header class="admin-header">
        <span class="page-title">{{pageTitle}}</span>
        <el-dropdown @command="handleCmd">
          <div class="user-info">
            <div class="user-av">{{authStore.user?.username?.charAt(0).toUpperCase()}}</div>
            <span>{{authStore.user?.username}}</span><i class="ri-arrow-down-s-line"></i>
          </div>
          <template #dropdown><el-dropdown-menu><el-dropdown-item command="logout"><i class="ri-logout-box-r-line"></i> 退出登录</el-dropdown-item></el-dropdown-menu></template>
        </el-dropdown>
      </el-header>
      <el-main class="admin-content">
        <router-view v-slot="{Component}"><transition name="fade" mode="out-in"><component :is="Component"/></transition></router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'
const route=useRoute(),router=useRouter(),authStore=useAuthStore()
const titles={'/dashboard':'仪表盘','/users':'用户管理','/announcements':'公告管理','/faqs':'FAQ管理','/feedbacks':'留言管理','/server':'服务器状态','/logs':'操作日志'}
const pageTitle=computed(()=>titles[route.path]||'管理后台')
onMounted(async()=>{if(authStore.token&&!authStore.user){try{await authStore.fetchUser()}catch{authStore.logout();router.push('/login')}}})
function handleCmd(c){if(c==='logout'){authStore.logout();router.push('/login')}}
</script>

<style lang="scss" scoped>
.admin-layout{min-height:100vh}
.admin-sidebar{background:var(--bg-sidebar);border-right:1px solid rgba(255,255,255,0.04);display:flex;flex-direction:column;overflow:hidden}
.sidebar-header{padding:20px;display:flex;align-items:center;gap:12px;border-bottom:1px solid rgba(255,255,255,0.04)}
.sidebar-logo{width:40px;height:40px;background:linear-gradient(135deg,var(--mc-green),var(--mc-green-dark));border-radius:10px;display:flex;align-items:center;justify-content:center;box-shadow:0 2px 12px rgba(113,166,0,0.3);flex-shrink:0;i{color:#fff;font-size:20px}}
.sidebar-brand{display:flex;flex-direction:column;.brand-name{font-family:var(--font-pixel);font-size:13px;color:var(--mc-green);letter-spacing:1px}.brand-sub{font-size:11px;color:var(--text-muted)}}
.mi{font-size:18px;margin-right:10px;width:20px;text-align:center}
:deep(.el-menu-item){height:48px;margin:2px 8px;border-radius:var(--radius-sm);font-size:14px;transition:all .2s;
  &:hover{background:rgba(113,166,0,0.06)!important}
  &.is-active{background:rgba(113,166,0,0.1)!important;.mi{color:var(--mc-green)}}
}
.sidebar-footer{margin-top:auto;padding:16px 20px;border-top:1px solid rgba(255,255,255,0.04);display:flex;align-items:center;gap:8px;font-size:12px;color:var(--text-muted)}
.status-dot{width:8px;height:8px;border-radius:50%;background:var(--mc-green);box-shadow:0 0 8px rgba(113,166,0,0.5)}
.admin-header{background:rgba(255,255,255,0.02);border-bottom:1px solid rgba(255,255,255,0.04);display:flex;align-items:center;justify-content:space-between;padding:0 24px;height:60px}
.page-title{color:var(--text-primary);font-size:16px;font-weight:600}
.user-info{display:flex;align-items:center;gap:10px;cursor:pointer;padding:6px 12px;border-radius:var(--radius-sm);transition:background .2s;&:hover{background:rgba(255,255,255,0.04)}span{color:var(--text-secondary);font-size:14px}}
.user-av{width:32px;height:32px;border-radius:8px;background:linear-gradient(135deg,var(--mc-green),var(--mc-green-dark));color:#fff;display:flex;align-items:center;justify-content:center;font-weight:700;font-size:13px}
.admin-content{background:var(--bg-dark);padding:24px}
.fade-enter-active{transition:opacity .3s,transform .3s}.fade-leave-active{transition:opacity .2s}.fade-enter-from{opacity:0;transform:translateY(10px)}.fade-leave-to{opacity:0}
</style>
