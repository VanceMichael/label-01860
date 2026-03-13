<template>
  <div class="home">
    <section class="hero">
      <div class="hero-bg">
        <div class="hero-particles"><div v-for="i in 25" :key="i" class="particle" :style="pStyle(i)"></div></div>
        <div class="hero-grid"></div>
      </div>
      <div class="container hero-content">
        <div class="hero-badge fade-in-up" :class="{'offline': serverStatus && !serverStatus.isOnline}"><i :class="serverStatus?.isOnline ? 'ri-signal-tower-fill' : (serverStatus ? 'ri-signal-tower-line' : 'ri-loader-4-line spin')"></i><span>{{serverStatus ? (serverStatus.isOnline ? '服务器在线' : '服务器离线') : '加载中...'}}</span></div>
        <h1 class="hero-title fade-in-up" style="animation-delay:.1s">CRAFT<span class="g">WORLD</span></h1>
        <p class="hero-sub fade-in-up" style="animation-delay:.2s">一个充满无限可能的 Minecraft 服务器 · 创造属于你的世界</p>
        <div class="hero-stats fade-in-up" style="animation-delay:.3s" v-if="serverStatus">
          <div class="chip" :class="{'chip-offline': !serverStatus.isOnline}"><i class="ri-group-line"></i>{{serverStatus.isOnline ? `${serverStatus.onlinePlayers}/${serverStatus.maxPlayers} 在线` : '维护中'}}</div>
          <div class="chip"><i class="ri-gamepad-line"></i>{{serverStatus.version}}</div>
        </div>
        <div class="hero-actions fade-in-up" style="animation-delay:.4s">
          <button class="btn btn-primary btn-lg" @click="copyIp"><i class="ri-file-copy-line"></i>复制服务器IP</button>
          <router-link to="/about" class="btn btn-outline btn-lg"><i class="ri-arrow-right-line"></i>了解更多</router-link>
        </div>
        <div class="ip-bar fade-in-up" style="animation-delay:.5s" v-if="serverStatus">
          <i class="ri-global-line"></i>
          <span class="ip-val">{{serverStatus.serverIp}}</span>
          <button class="ip-copy" @click="copyIp"><i class="ri-file-copy-line"></i></button>
        </div>
      </div>
      <div class="scroll-hint"><i class="ri-arrow-down-double-line"></i></div>
    </section>

    <section class="section">
      <h2 class="section-title"><i class="ri-sparkle-fill"></i> 服务器特色</h2>
      <div class="container">
        <div class="feat-grid">
          <div class="glass-card feat-card" v-for="f in features" :key="f.title">
            <div class="feat-icon"><i :class="f.icon"></i></div>
            <h3>{{f.title}}</h3><p>{{f.desc}}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="section section-alt">
      <h2 class="section-title"><i class="ri-megaphone-fill"></i> 最新公告</h2>
      <div class="container">
        <div class="ann-grid">
          <div class="glass-card ann-card" v-for="a in announcements" :key="a.id" @click="openAnn(a)">
            <div class="ann-date"><i class="ri-calendar-line"></i>{{a.createdAt?.substring(0,10)}}</div>
            <h3>{{a.title}}</h3>
            <p>{{a.content?.substring(0,80)}}...</p>
            <span class="ann-more">阅读全文 <i class="ri-arrow-right-s-line"></i></span>
          </div>
        </div>
        <div v-if="!announcements.length" class="empty"><i class="ri-inbox-line"></i><p>暂无公告</p></div>
      </div>
    </section>

    <Teleport to="body">
      <transition name="modal">
        <div class="modal-mask" v-if="showModal" @click.self="showModal=false">
          <div class="glass-card modal-box">
            <button class="modal-x" @click="showModal=false"><i class="ri-close-line"></i></button>
            <h2>{{curAnn.title}}</h2>
            <span class="modal-date"><i class="ri-calendar-line"></i>{{curAnn.createdAt?.substring(0,10)}}</span>
            <div class="modal-body">{{curAnn.content}}</div>
          </div>
        </div>
      </transition>
    </Teleport>

    <section class="section feedback-section">
      <h2 class="section-title"><i class="ri-feedback-fill"></i> 玩家留言板</h2>
      <div class="container">
        <div class="feedback-container">
          <div class="feedback-form glass-card" v-if="isLoggedIn">
            <h3>发表您的留言</h3>
            <textarea v-model="feedbackContent" placeholder="请输入您的建议或反馈..." maxlength="1000"></textarea>
            <div class="feedback-actions">
              <span class="char-count">{{feedbackContent.length}}/1000</span>
              <button class="btn btn-primary" @click="submitFeedback" :disabled="!feedbackContent.trim() || submitting">
                <i v-if="submitting" class="ri-loader-4-line spin"></i>
                <span v-else>提交留言</span>
              </button>
            </div>
          </div>
          <div class="feedback-login glass-card" v-else>
            <i class="ri-user-smile-line"></i>
            <p>登录后即可发表留言</p>
            <router-link to="/login" class="btn btn-primary">立即登录</router-link>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { publicApi, feedbackApi } from '../api'
import { showToast } from '../components/Toast.vue'
import { useAuthStore } from '../store/auth'

const authStore = useAuthStore()
const serverStatus=ref(null), announcements=ref([]), showModal=ref(false), curAnn=ref({})
const feedbackContent=ref(''), submitting=ref(false)
const isLoggedIn=ref(authStore.isLoggedIn)
const features=[
  {icon:'ri-sword-line',title:'生存冒险',desc:'原汁原味的生存体验，丰富的自然生态和地下城探索'},
  {icon:'ri-building-line',title:'创造天地',desc:'无限创造力释放，建造属于你的梦想世界'},
  {icon:'ri-compass-3-line',title:'冒险任务',desc:'精心设计的冒险地图和任务系统，挑战自我'},
  {icon:'ri-shield-check-line',title:'公平竞技',desc:'完善的反作弊系统，保障每位玩家的游戏体验'},
  {icon:'ri-earth-line',title:'多世界',desc:'主世界、末地、下界，多维度探索无限可能'},
  {icon:'ri-chat-smile-2-line',title:'活跃社区',desc:'友善的玩家社区，定期举办活动和比赛'}
]
function pStyle(i){return{left:`${Math.random()*100}%`,top:`${Math.random()*100}%`,animationDelay:`${Math.random()*6}s`,animationDuration:`${4+Math.random()*5}s`,width:`${2+Math.random()*3}px`,height:`${2+Math.random()*3}px`,opacity:0.15+Math.random()*0.25}}
function copyIp(){if(serverStatus.value){navigator.clipboard.writeText(serverStatus.value.serverIp);showToast('服务器IP已复制到剪贴板')}}
function openAnn(a){curAnn.value=a;showModal.value=true}
async function submitFeedback(){
  if(!feedbackContent.value.trim()||submitting.value)return
  submitting.value=true
  try{await feedbackApi.create({content:feedbackContent.value.trim()});feedbackContent.value='';showToast('留言提交成功，感谢您的反馈！')}
  catch(e){showToast(e.message||'提交失败，请重试')}
  finally{submitting.value=false}
}
onMounted(async()=>{try{const[s,a]=await Promise.all([publicApi.getServerStatus(),publicApi.getAnnouncements({page:1,size:6,status:1})]);serverStatus.value=s.data;announcements.value=a.data.records||[]}catch{}})
</script>

<style lang="scss" scoped>
.hero{position:relative;min-height:100vh;display:flex;align-items:center;justify-content:center;overflow:hidden}
.hero-bg{position:absolute;inset:0;background:linear-gradient(180deg,#0a0a14 0%,#0f1a08 40%,#0a0a14 100%)}
.hero-particles{position:absolute;inset:0;.particle{position:absolute;background:var(--mc-green);border-radius:1px;animation:float infinite ease-in-out}}
.hero-grid{position:absolute;inset:0;background-image:linear-gradient(rgba(113,166,0,0.03) 1px,transparent 1px),linear-gradient(90deg,rgba(113,166,0,0.03) 1px,transparent 1px);background-size:48px 48px}
.hero-content{position:relative;z-index:1;text-align:center;padding:120px 24px 80px}
.hero-badge{display:inline-flex;align-items:center;gap:8px;padding:8px 20px;background:rgba(113,166,0,0.1);border:1px solid rgba(113,166,0,0.2);border-radius:24px;font-size:13px;color:var(--mc-green);margin-bottom:32px;i{font-size:14px}
  &.offline{background:rgba(255,107,107,0.1);border-color:rgba(255,107,107,0.2);color:#FF6B6B}}
.hero-title{font-family:var(--font-pixel);font-size:52px;color:var(--text-primary);margin-bottom:20px;letter-spacing:6px;line-height:1.2;.g{color:var(--mc-green)}}
.hero-sub{color:var(--text-secondary);font-size:17px;margin-bottom:36px;max-width:500px;margin-left:auto;margin-right:auto}
.hero-stats{display:flex;justify-content:center;gap:12px;margin-bottom:36px;flex-wrap:wrap}
.chip{display:flex;align-items:center;gap:8px;padding:8px 20px;background:rgba(255,255,255,0.04);border:1px solid rgba(255,255,255,0.06);border-radius:24px;font-size:14px;color:var(--text-secondary);i{color:var(--mc-green);font-size:16px}
  &.chip-offline{border-color:rgba(255,107,107,0.15);i{color:#FF6B6B}}}
.hero-actions{display:flex;justify-content:center;gap:16px;margin-bottom:40px}
.btn-lg{padding:14px 32px;font-size:15px}
.ip-bar{display:inline-flex;align-items:center;gap:12px;padding:12px 20px;background:rgba(0,0,0,0.3);border:1px solid rgba(113,166,0,0.15);border-radius:var(--radius-sm);
  >i{color:var(--text-muted);font-size:16px}
  .ip-val{color:var(--mc-green);font-family:'Courier New',monospace;font-size:16px;font-weight:700;letter-spacing:1px}
  .ip-copy{background:rgba(113,166,0,0.15);border:none;color:var(--mc-green);width:32px;height:32px;border-radius:6px;cursor:pointer;display:flex;align-items:center;justify-content:center;transition:all .2s;&:hover{background:rgba(113,166,0,0.25)}}
}
.scroll-hint{position:absolute;bottom:32px;left:50%;transform:translateX(-50%);color:var(--text-muted);font-size:20px;animation:float 3s ease-in-out infinite}
.feat-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:24px}
.feat-card{padding:36px 28px;text-align:center;
  .feat-icon{width:56px;height:56px;margin:0 auto 20px;background:rgba(113,166,0,0.1);border:1px solid rgba(113,166,0,0.15);border-radius:14px;display:flex;align-items:center;justify-content:center;transition:all .3s;i{font-size:24px;color:var(--mc-green)}}
  &:hover .feat-icon{background:rgba(113,166,0,0.2);transform:scale(1.1);box-shadow:0 0 20px rgba(113,166,0,0.2)}
  h3{color:var(--text-primary);font-size:16px;margin-bottom:8px;font-weight:600}
  p{color:var(--text-secondary);font-size:14px;line-height:1.7}
}
.section-alt{background:rgba(255,255,255,0.01)}
.ann-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(340px,1fr));gap:24px}
.ann-card{padding:28px;cursor:pointer;
  .ann-date{color:var(--mc-green);font-size:12px;display:flex;align-items:center;gap:4px;margin-bottom:10px}
  h3{color:var(--text-primary);font-size:16px;margin-bottom:8px;font-weight:600}
  p{color:var(--text-secondary);font-size:14px;line-height:1.7}
  .ann-more{display:inline-flex;align-items:center;gap:4px;color:var(--mc-green);font-size:13px;margin-top:14px;font-weight:500;transition:gap .2s}
  &:hover .ann-more{gap:8px}
}
.empty{text-align:center;padding:64px;color:var(--text-muted);i{font-size:48px;margin-bottom:12px;display:block}}
.modal-mask{position:fixed;inset:0;background:rgba(0,0,0,0.7);backdrop-filter:blur(8px);display:flex;align-items:center;justify-content:center;z-index:2000;padding:24px}
.modal-box{width:100%;max-width:600px;padding:36px;max-height:80vh;overflow-y:auto;&:hover{transform:none}
  h2{color:var(--text-primary);font-size:20px;margin-bottom:8px;padding-right:40px}
  .modal-date{color:var(--mc-green);font-size:13px;display:flex;align-items:center;gap:4px}
  .modal-body{margin-top:20px;color:var(--text-secondary);line-height:1.9;white-space:pre-wrap;font-size:14px}
}
.modal-x{position:absolute;top:16px;right:16px;background:rgba(255,255,255,0.06);border:none;color:var(--text-secondary);width:36px;height:36px;border-radius:8px;cursor:pointer;display:flex;align-items:center;justify-content:center;font-size:20px;transition:all .2s;&:hover{background:rgba(255,255,255,0.1);color:var(--text-primary)}}
.modal-enter-active{animation:fadeIn .3s ease}.modal-leave-active{animation:fadeIn .2s ease reverse}
@media(max-width:768px){.hero-title{font-size:32px;letter-spacing:3px}.feat-grid{grid-template-columns:1fr}.hero-actions{flex-direction:column;align-items:center}.ann-grid{grid-template-columns:1fr}}
.spin{animation:spin 1s linear infinite}
@keyframes spin{to{transform:rotate(360deg)}}
</style>
