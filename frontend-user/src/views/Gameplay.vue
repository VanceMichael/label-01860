<template>
  <div class="gameplay-page">
    <section class="page-hero"><div class="page-hero-bg"></div>
      <div class="container ph-content">
        <div class="ph-icon"><i class="ri-gamepad-line"></i></div>
        <h1>玩法内容</h1><p>探索 CraftWorld 的丰富游戏模式</p>
      </div>
    </section>
    <section class="section"><div class="container">
      <div class="mode-list">
        <div class="glass-card mode-card" v-for="m in modes" :key="m.title">
          <div class="mode-header">
            <div class="mode-icon"><i :class="m.icon"></i></div>
            <div><h3>{{m.title}}</h3><span class="mode-tag">{{m.tag}}</span></div>
          </div>
          <p class="mode-desc">{{m.desc}}</p>
          <div class="mode-feats"><span v-for="f in m.features" :key="f" class="feat-tag"><i class="ri-checkbox-circle-fill"></i>{{f}}</span></div>
        </div>
      </div>
      <div class="glass-card special-section">
        <h2 class="section-title"><i class="ri-star-fill"></i> 特色系统</h2>
        <div class="special-grid">
          <div class="special-item" v-for="s in specials" :key="s.title">
            <div class="sp-icon"><i :class="s.icon"></i></div>
            <div><h4>{{s.title}}</h4><p>{{s.desc}}</p></div>
          </div>
        </div>
      </div>
    </div></section>
  </div>
</template>

<script setup>
const modes=[
  {icon:'ri-sword-line',title:'生存模式',tag:'Survival',desc:'在充满挑战的世界中收集资源、建造庇护所、对抗怪物。体验最纯粹的 Minecraft 生存乐趣，与其他玩家组队探索未知领域。',features:['资源采集','怪物战斗','组队探索','地下城']},
  {icon:'ri-building-line',title:'创造模式',tag:'Creative',desc:'拥有无限资源和飞行能力，尽情释放你的建筑才华。独立的创造世界，不受生存模式影响，专注于建筑创作。',features:['无限资源','飞行模式','独立世界','建筑展示']},
  {icon:'ri-map-2-line',title:'冒险模式',tag:'Adventure',desc:'精心设计的冒险地图，包含丰富的剧情任务和Boss战。完成任务获得专属奖励和成就，体验不一样的 Minecraft。',features:['剧情任务','Boss战','专属奖励','成就系统']}
]
const specials=[
  {icon:'ri-coin-line',title:'经济系统',desc:'完善的游戏内经济，支持玩家间交易和商店系统'},
  {icon:'ri-home-heart-line',title:'领地保护',desc:'圈地保护你的建筑，防止被其他玩家破坏'},
  {icon:'ri-medal-line',title:'称号系统',desc:'通过完成成就和活动获得专属称号'},
  {icon:'ri-archive-line',title:'背包扩展',desc:'额外的存储空间，让你的冒险更加从容'},
  {icon:'ri-tools-line',title:'自定义合成',desc:'独特的合成配方，制作专属道具和装备'},
  {icon:'ri-calendar-event-line',title:'定期活动',desc:'每月举办主题活动，丰厚奖励等你来拿'}
]
</script>

<style lang="scss" scoped>
.page-hero{position:relative;padding:140px 0 80px;text-align:center;overflow:hidden}
.page-hero-bg{position:absolute;inset:0;background:linear-gradient(180deg,rgba(113,166,0,0.06) 0%,transparent 100%)}
.ph-content{position:relative;z-index:1}
.ph-icon{width:64px;height:64px;margin:0 auto 20px;background:rgba(113,166,0,0.1);border:1px solid rgba(113,166,0,0.2);border-radius:16px;display:flex;align-items:center;justify-content:center;i{font-size:28px;color:var(--mc-green)}}
.ph-content h1{font-family:var(--font-pixel);font-size:24px;color:var(--mc-green);margin-bottom:12px}
.ph-content p{color:var(--text-secondary);font-size:16px}
.mode-list{display:flex;flex-direction:column;gap:24px;margin-bottom:48px}
.mode-card{padding:36px;
  .mode-header{display:flex;align-items:center;gap:16px;margin-bottom:16px}
  .mode-icon{width:52px;height:52px;flex-shrink:0;background:rgba(113,166,0,0.1);border:1px solid rgba(113,166,0,0.15);border-radius:14px;display:flex;align-items:center;justify-content:center;i{font-size:24px;color:var(--mc-green)}}
  h3{color:var(--text-primary);font-size:20px;font-weight:600}
  .mode-tag{color:var(--mc-green);font-size:13px;font-weight:600;font-family:var(--font-pixel);letter-spacing:1px}
  .mode-desc{color:var(--text-secondary);font-size:14px;line-height:1.8;margin-bottom:16px}
}
.mode-feats{display:flex;gap:10px;flex-wrap:wrap}
.feat-tag{display:inline-flex;align-items:center;gap:4px;padding:6px 14px;background:rgba(113,166,0,0.08);border:1px solid rgba(113,166,0,0.12);color:var(--mc-green);border-radius:20px;font-size:13px;i{font-size:12px}}
.special-section{padding:48px}
.special-grid{display:grid;grid-template-columns:repeat(2,1fr);gap:28px}
.special-item{display:flex;gap:16px;align-items:flex-start;
  .sp-icon{width:44px;height:44px;flex-shrink:0;background:rgba(113,166,0,0.1);border-radius:10px;display:flex;align-items:center;justify-content:center;i{font-size:20px;color:var(--mc-green)}}
  h4{color:var(--text-primary);margin-bottom:4px;font-size:15px}
  p{color:var(--text-secondary);font-size:14px}
}
@media(max-width:768px){.special-grid{grid-template-columns:1fr}.mode-card{padding:24px}}
</style>
