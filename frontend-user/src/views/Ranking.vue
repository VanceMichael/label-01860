<template>
  <div class="ranking-page">
    <section class="page-hero"><div class="page-hero-bg"></div>
      <div class="container ph-content">
        <div class="ph-icon"><i class="ri-trophy-line"></i></div>
        <h1>排行榜</h1><p>CraftWorld 最强玩家</p>
      </div>
    </section>
    <section class="section"><div class="container">
      <div class="sort-tabs">
        <button class="tab-btn" :class="{active:sortBy===s.key}" v-for="s in sortOpts" :key="s.key" @click="changeSortBy(s.key)">
          <i :class="s.icon"></i>{{s.label}}
        </button>
      </div>
      <div class="rank-list">
        <div class="glass-card rank-item" v-for="(p,i) in players" :key="p.id" :class="{'top-3':i<3}">
          <div class="rank-num" :class="'r-'+(i<3?i+1:'n')">
            <template v-if="i<3"><i :class="'ri-medal-fill m-'+(i+1)"></i></template>
            <template v-else>#{{i+1}}</template>
          </div>
          <div class="player-info">
            <div class="player-av" :class="'av-'+(i<3?i+1:'n')">{{p.playerName?.charAt(0).toUpperCase()}}</div>
            <div><h4>{{p.playerName}}</h4><span class="last-on"><i class="ri-time-line"></i>{{p.lastOnline?.substring(0,10)||'未知'}}</span></div>
          </div>
          <div class="player-stats">
            <div class="st"><span class="sv">{{fmtTime(p.playTimeMinutes)}}</span><span class="sl">时长</span></div>
            <div class="st"><span class="sv">{{p.achievements}}</span><span class="sl">成就</span></div>
            <div class="st"><span class="sv">{{fmtNum(p.blocksPlaced)}}</span><span class="sl">方块</span></div>
            <div class="st"><span class="sv">{{fmtNum(p.mobsKilled)}}</span><span class="sl">击杀</span></div>
          </div>
        </div>
      </div>
      <div v-if="!players.length" class="empty"><i class="ri-user-search-line"></i><p>暂无排行数据</p></div>
    </div></section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { publicApi } from '../api'
const players=ref([]),sortBy=ref('playTime')
const sortOpts=[{key:'playTime',label:'游戏时长',icon:'ri-timer-line'},{key:'achievements',label:'成就数',icon:'ri-medal-line'},{key:'blocks',label:'放置方块',icon:'ri-box-3-line'},{key:'mobs',label:'击杀怪物',icon:'ri-sword-line'}]
const fmtTime=m=>m?`${Math.floor(m/60)}h`:'0h'
const fmtNum=n=>n?(n>=1000?`${(n/1000).toFixed(1)}k`:n.toString()):'0'
async function loadData(){try{const r=await publicApi.getRanking({page:1,size:20,sortBy:sortBy.value});players.value=r.data.records||[]}catch{}}
function changeSortBy(s){sortBy.value=s;loadData()}
onMounted(loadData)
</script>

<style lang="scss" scoped>
.page-hero{position:relative;padding:140px 0 80px;text-align:center;overflow:hidden}
.page-hero-bg{position:absolute;inset:0;background:linear-gradient(180deg,rgba(113,166,0,0.06) 0%,transparent 100%)}
.ph-content{position:relative;z-index:1}
.ph-icon{width:64px;height:64px;margin:0 auto 20px;background:rgba(113,166,0,0.1);border:1px solid rgba(113,166,0,0.2);border-radius:16px;display:flex;align-items:center;justify-content:center;i{font-size:28px;color:var(--mc-green)}}
.ph-content h1{font-family:var(--font-pixel);font-size:24px;color:var(--mc-green);margin-bottom:12px}
.ph-content p{color:var(--text-secondary);font-size:16px}
.sort-tabs{display:flex;justify-content:center;gap:10px;margin-bottom:36px;flex-wrap:wrap}
.tab-btn{display:inline-flex;align-items:center;gap:6px;padding:8px 20px;background:rgba(255,255,255,0.04);border:1px solid rgba(255,255,255,0.06);border-radius:24px;color:var(--text-secondary);font-size:14px;font-family:var(--font-body);cursor:pointer;transition:all .2s;
  &:hover{border-color:rgba(113,166,0,0.3);color:var(--mc-green)}&.active{background:var(--mc-green);color:#fff;border-color:var(--mc-green)}i{font-size:16px}
}
.rank-list{max-width:860px;margin:0 auto;display:flex;flex-direction:column;gap:12px}
.rank-item{display:flex;align-items:center;padding:20px 28px;gap:20px;&.top-3{border-color:rgba(113,166,0,0.15)}&:hover{transform:translateY(-2px)}}
.rank-num{width:48px;text-align:center;font-weight:700;font-size:16px;color:var(--text-muted);flex-shrink:0;
  .ri-medal-fill{font-size:28px}
  .m-1{color:#FCDB05;filter:drop-shadow(0 0 6px rgba(252,219,5,0.4))}
  .m-2{color:#C0C0C0;filter:drop-shadow(0 0 6px rgba(192,192,192,0.3))}
  .m-3{color:#CD7F32;filter:drop-shadow(0 0 6px rgba(205,127,50,0.3))}
}
.player-info{display:flex;align-items:center;gap:14px;flex:1;min-width:0}
.player-av{width:42px;height:42px;border-radius:10px;display:flex;align-items:center;justify-content:center;font-weight:700;font-size:16px;flex-shrink:0;background:rgba(113,166,0,0.2);color:var(--mc-green);
  &.av-1{background:linear-gradient(135deg,#FCDB05,#E6A800);color:#fff}
  &.av-2{background:linear-gradient(135deg,#C0C0C0,#A0A0A0);color:#fff}
  &.av-3{background:linear-gradient(135deg,#CD7F32,#A0622A);color:#fff}
}
.player-info h4{color:var(--text-primary);font-size:15px;font-weight:600}
.last-on{color:var(--text-muted);font-size:12px;display:flex;align-items:center;gap:4px;i{font-size:12px}}
.player-stats{display:flex;gap:28px;.st{text-align:center}.sv{display:block;color:var(--mc-green);font-weight:700;font-size:15px}.sl{color:var(--text-muted);font-size:11px}}
.empty{text-align:center;padding:64px;color:var(--text-muted);i{font-size:48px;margin-bottom:12px;display:block}}
@media(max-width:768px){.rank-item{flex-wrap:wrap;padding:16px 20px}.player-stats{width:100%;justify-content:space-around;margin-top:12px;padding-top:12px;border-top:1px solid rgba(255,255,255,0.04)}}
</style>
