<template>
  <div class="about-page">
    <section class="page-hero"><div class="page-hero-bg"></div>
      <div class="container ph-content">
        <div class="ph-icon"><i class="ri-server-line"></i></div>
        <h1>服务器介绍</h1><p>了解 CraftWorld 的一切</p>
      </div>
    </section>
    <section class="section"><div class="container">
      <div class="info-grid">
        <div class="glass-card info-card" v-for="c in infoCards" :key="c.label">
          <div class="info-icon"><i :class="c.icon"></i></div>
          <h3>{{c.label}}</h3><p class="info-val">{{c.value}}</p>
        </div>
      </div>
      <div class="glass-card tl-section">
        <h2 class="section-title"><i class="ri-time-line"></i> 开服时间线</h2>
        <div class="timeline">
          <div class="tl-item" v-for="t in timeline" :key="t.date">
            <div class="tl-dot"><div class="dot-inner"></div></div>
            <div class="tl-content">
              <span class="tl-date">{{t.date}}</span><h4>{{t.title}}</h4><p>{{t.desc}}</p>
            </div>
          </div>
        </div>
      </div>
    </div></section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { publicApi } from '../api'
const serverStatus=ref(null)
const infoCards=computed(()=>[
  {icon:'ri-global-line',label:'服务器地址',value:serverStatus.value?.serverIp||'play.mcserver.com'},
  {icon:'ri-gamepad-line',label:'游戏版本',value:serverStatus.value?.version||'1.20.4'},
  {icon:'ri-group-line',label:'最大人数',value:(serverStatus.value?.maxPlayers||100)+' 人'},
  {icon:'ri-cpu-line',label:'硬件配置',value:'Intel Xeon / 32GB RAM'}
])
const timeline=[
  {date:'2023-01',title:'服务器创建',desc:'CraftWorld 正式立项，开始搭建服务器基础设施'},
  {date:'2023-06',title:'内测开启',desc:'邀请首批50名玩家参与内测，收集反馈优化体验'},
  {date:'2023-12',title:'正式公测',desc:'服务器正式对外开放，上线生存和创造模式'},
  {date:'2024-03',title:'冒险模式上线',desc:'全新冒险地图和任务系统正式上线'},
  {date:'2024-06',title:'社区活动',desc:'首届建筑大赛成功举办，参与玩家超过200人'}
]
onMounted(async()=>{try{serverStatus.value=(await publicApi.getServerStatus()).data}catch{}})
</script>

<style lang="scss" scoped>
.page-hero{position:relative;padding:140px 0 80px;text-align:center;overflow:hidden}
.page-hero-bg{position:absolute;inset:0;background:linear-gradient(180deg,rgba(113,166,0,0.06) 0%,transparent 100%)}
.ph-content{position:relative;z-index:1}
.ph-icon{width:64px;height:64px;margin:0 auto 20px;background:rgba(113,166,0,0.1);border:1px solid rgba(113,166,0,0.2);border-radius:16px;display:flex;align-items:center;justify-content:center;i{font-size:28px;color:var(--mc-green)}}
.ph-content h1{font-family:var(--font-pixel);font-size:24px;color:var(--mc-green);margin-bottom:12px;letter-spacing:2px}
.ph-content p{color:var(--text-secondary);font-size:16px}
.info-grid{display:grid;grid-template-columns:repeat(4,1fr);gap:20px;margin-bottom:48px}
.info-card{padding:32px 24px;text-align:center;
  .info-icon{width:48px;height:48px;margin:0 auto 14px;background:rgba(113,166,0,0.1);border-radius:12px;display:flex;align-items:center;justify-content:center;i{font-size:22px;color:var(--mc-green)}}
  h3{color:var(--text-secondary);font-size:13px;margin-bottom:8px;font-weight:400}
  .info-val{color:var(--mc-green);font-size:18px;font-weight:700}
}
.tl-section{padding:48px}
.timeline{position:relative;padding-left:40px;
  &::before{content:'';position:absolute;left:11px;top:8px;bottom:8px;width:2px;background:linear-gradient(180deg,var(--mc-green),rgba(113,166,0,0.1));border-radius:1px}
}
.tl-item{position:relative;margin-bottom:36px;&:last-child{margin-bottom:0}}
.tl-dot{position:absolute;left:-36px;top:4px;width:16px;height:16px;border-radius:50%;background:rgba(113,166,0,0.2);display:flex;align-items:center;justify-content:center;
  .dot-inner{width:8px;height:8px;border-radius:50%;background:var(--mc-green);box-shadow:0 0 10px rgba(113,166,0,0.5)}
}
.tl-content{
  .tl-date{font-family:var(--font-pixel);color:var(--mc-green);font-size:11px;letter-spacing:1px}
  h4{color:var(--text-primary);margin:6px 0 4px;font-size:16px}
  p{color:var(--text-secondary);font-size:14px}
}
@media(max-width:768px){.info-grid{grid-template-columns:repeat(2,1fr)}.tl-section{padding:28px}}
</style>
