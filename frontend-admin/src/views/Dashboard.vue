<template>
  <div>
    <div class="stat-grid">
      <div class="stat-card" v-for="c in statCards" :key="c.label">
        <div class="stat-icon" :style="{background:c.bg}"><i :class="c.icon" :style="{color:c.color}"></i></div>
        <div><div class="stat-val">{{c.value}}</div><div class="stat-lbl">{{c.label}}</div></div>
      </div>
    </div>
    <div class="panel-grid">
      <div class="panel">
        <div class="panel-h"><h3><i class="ri-server-line"></i> 服务器状态</h3></div>
        <div class="srv-info" v-if="serverStatus">
          <div class="info-row"><span>运行状态</span><el-tag :type="serverStatus.isOnline?'success':'danger'" size="small" round>{{serverStatus.isOnline?'在线':'离线'}}</el-tag></div>
          <div class="info-row"><span>服务器IP</span><span class="iv">{{serverStatus.serverIp}}</span></div>
          <div class="info-row"><span>游戏版本</span><span class="iv">{{serverStatus.version}}</span></div>
          <div class="info-row"><span>在线人数</span><span class="iv hl">{{serverStatus.onlinePlayers}}/{{serverStatus.maxPlayers}}</span></div>
        </div>
      </div>
      <div class="panel">
        <div class="panel-h"><h3><i class="ri-megaphone-line"></i> 最新公告</h3></div>
        <div v-for="a in announcements" :key="a.id" class="ann-item">
          <div class="ann-dot"></div>
          <div class="ann-row"><span class="ann-t">{{a.title}}</span><span class="ann-d">{{a.createdAt?.substring(0,10)}}</span></div>
        </div>
        <el-empty v-if="!announcements.length" description="暂无公告" :image-size="60"/>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { serverApi, announcementApi, userApi } from '../api'
const serverStatus=ref(null),announcements=ref([]),userCount=ref(0)
const statCards=computed(()=>[
  {icon:'ri-signal-tower-fill',label:'服务器状态',value:serverStatus.value?.isOnline?'在线':'离线',bg:'rgba(113,166,0,0.1)',color:'#71A600'},
  {icon:'ri-group-fill',label:'在线玩家',value:serverStatus.value?.onlinePlayers||0,bg:'rgba(74,237,217,0.1)',color:'#4AEDD9'},
  {icon:'ri-megaphone-fill',label:'公告数',value:announcements.value.length,bg:'rgba(252,219,5,0.1)',color:'#FCDB05'},
  {icon:'ri-user-heart-fill',label:'注册用户',value:userCount.value,bg:'rgba(255,107,107,0.1)',color:'#FF6B6B'}
])
onMounted(async()=>{try{const[s,a,u]=await Promise.all([serverApi.getStatus(),announcementApi.list({page:1,size:5}),userApi.list({page:1,size:1})]);serverStatus.value=s.data;announcements.value=a.data.records||[];userCount.value=u.data.total||0}catch{}})
</script>

<style lang="scss" scoped>
.stat-grid{display:grid;grid-template-columns:repeat(4,1fr);gap:20px;margin-bottom:24px}
.stat-card{background:var(--glass-bg);border:1px solid var(--glass-border);border-radius:var(--radius-md);padding:24px;display:flex;align-items:center;gap:16px;transition:all .2s;
  &:hover{border-color:rgba(113,166,0,0.15);transform:translateY(-2px);box-shadow:0 8px 24px rgba(0,0,0,0.2)}
}
.stat-icon{width:48px;height:48px;border-radius:12px;display:flex;align-items:center;justify-content:center;flex-shrink:0;i{font-size:22px}}
.stat-val{font-size:24px;font-weight:700;color:var(--text-primary)}
.stat-lbl{font-size:13px;color:var(--text-secondary);margin-top:2px}
.panel-grid{display:grid;grid-template-columns:repeat(2,1fr);gap:20px}
.panel{background:var(--glass-bg);border:1px solid var(--glass-border);border-radius:var(--radius-md);padding:24px}
.panel-h{margin-bottom:20px;h3{color:var(--text-primary);font-size:15px;font-weight:600;display:flex;align-items:center;gap:8px;i{color:var(--mc-green);font-size:18px}}}
.srv-info .info-row{display:flex;justify-content:space-between;align-items:center;padding:12px 0;border-bottom:1px solid rgba(255,255,255,0.03);color:var(--text-secondary);font-size:14px;&:last-child{border-bottom:none}}
.iv{color:var(--text-primary);font-weight:500}.hl{color:var(--mc-green);font-weight:700}
.ann-item{display:flex;align-items:flex-start;gap:12px;padding:12px 0;border-bottom:1px solid rgba(255,255,255,0.03);&:last-child{border-bottom:none}}
.ann-dot{width:8px;height:8px;border-radius:50%;background:var(--mc-green);margin-top:6px;flex-shrink:0}
.ann-row{display:flex;justify-content:space-between;flex:1;min-width:0}
.ann-t{color:var(--text-primary);font-size:14px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.ann-d{color:var(--text-muted);font-size:13px;flex-shrink:0;margin-left:12px}
@media(max-width:1024px){.stat-grid{grid-template-columns:repeat(2,1fr)}.panel-grid{grid-template-columns:1fr}}
</style>
