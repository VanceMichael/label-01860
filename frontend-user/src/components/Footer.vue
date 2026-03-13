<template>
  <footer class="mc-footer">
    <div class="footer-glow"></div>
    <div class="container">
      <div class="footer-grid">
        <div class="footer-brand">
          <div class="brand-row"><div class="logo-block"><i class="ri-sword-fill"></i></div><span>CraftWorld</span></div>
          <p>一个充满创造力的 Minecraft 服务器社区，在这里释放你的无限想象。</p>
          <div class="social-links">
            <button @click="handleSocial('QQ群: 123456789')" aria-label="QQ"><i class="ri-qq-fill"></i></button>
            <button @click="handleSocial('Discord: CraftWorld')" aria-label="Discord"><i class="ri-discord-fill"></i></button>
            <button @click="handleSocial('Bilibili: CraftWorld官方')" aria-label="Bilibili"><i class="ri-bilibili-fill"></i></button>
          </div>
        </div>
        <div class="footer-links">
          <h4><i class="ri-compass-3-line"></i> 快速导航</h4>
          <router-link to="/">首页</router-link>
          <router-link to="/about">服务器介绍</router-link>
          <router-link to="/gameplay">玩法内容</router-link>
          <router-link to="/ranking">排行榜</router-link>
          <router-link to="/faq">常见问题</router-link>
        </div>
        <div class="footer-links">
          <h4><i class="ri-contacts-line"></i> 联系我们</h4>
          <span><i class="ri-qq-line"></i> QQ群: 123456789</span>
          <span><i class="ri-discord-line"></i> Discord: CraftWorld</span>
          <span><i class="ri-mail-line"></i> admin@mcserver.com</span>
        </div>
      </div>
      <div class="footer-bottom">
        <span>© 2024 CraftWorld. Crafted with <i class="ri-heart-fill" style="color:var(--mc-green)"></i></span>
        <span class="footer-mc">NOT AN OFFICIAL MINECRAFT PRODUCT</span>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { showToast } from './Toast.vue'

function handleSocial(info) {
  showToast(`社交平台暂未开放，请通过以下方式联系：${info}`, 'success', 4000)
}
</script>

<style lang="scss" scoped>
.mc-footer{position:relative;background:rgba(0,0,0,0.4);border-top:1px solid rgba(255,255,255,0.04);padding:56px 0 24px}
.footer-glow{position:absolute;top:0;left:50%;transform:translateX(-50%);width:400px;height:1px;background:linear-gradient(90deg,transparent,var(--mc-green),transparent)}
.footer-grid{display:grid;grid-template-columns:2fr 1fr 1fr;gap:48px;margin-bottom:40px}
.footer-brand{
  .brand-row{display:flex;align-items:center;gap:10px;margin-bottom:16px;
    .logo-block{width:32px;height:32px;background:linear-gradient(135deg,var(--mc-green),var(--mc-green-dark));border-radius:8px;display:flex;align-items:center;justify-content:center;i{color:#fff;font-size:16px}}
    span{font-family:var(--font-pixel);font-size:13px;color:var(--mc-green)}
  }
  p{color:var(--text-secondary);font-size:14px;line-height:1.8;max-width:320px}
}
.social-links{display:flex;gap:12px;margin-top:20px;
  button{width:36px;height:36px;border-radius:8px;background:rgba(255,255,255,0.06);border:1px solid rgba(255,255,255,0.06);display:flex;align-items:center;justify-content:center;color:var(--text-secondary);transition:all .2s var(--ease);cursor:pointer;
    &:hover{background:rgba(113,166,0,0.15);border-color:rgba(113,166,0,0.3);color:var(--mc-green);transform:translateY(-2px)}
    i{font-size:18px}
  }
}
.footer-links{display:flex;flex-direction:column;gap:12px;
  h4{color:var(--text-primary);font-size:14px;font-weight:600;margin-bottom:4px;display:flex;align-items:center;gap:6px;i{color:var(--mc-green);font-size:16px}}
  a,span{color:var(--text-secondary);font-size:13px;text-decoration:none;display:flex;align-items:center;gap:6px;transition:color .2s;i{font-size:14px}}
  a:hover{color:var(--mc-green)}
}
.footer-bottom{border-top:1px solid rgba(255,255,255,0.04);padding-top:20px;display:flex;justify-content:space-between;align-items:center;color:var(--text-muted);font-size:13px}
.footer-mc{font-family:var(--font-pixel);font-size:8px;letter-spacing:1px;opacity:0.5}
@media(max-width:768px){.footer-grid{grid-template-columns:1fr;gap:32px}.footer-bottom{flex-direction:column;gap:8px;text-align:center}}
</style>
