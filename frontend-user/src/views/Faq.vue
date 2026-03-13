<template>
  <div class="faq-page">
    <section class="page-hero"><div class="page-hero-bg"></div>
      <div class="container ph-content">
        <div class="ph-icon"><i class="ri-question-answer-line"></i></div>
        <h1>Q & A</h1><p>常见问题与解答</p>
        <div class="search-box">
          <i class="ri-search-line"></i>
          <input class="input-field search-input" v-model="keyword" placeholder="搜索你想了解的问题..." @input="handleSearch" />
        </div>
      </div>
    </section>
    <section class="section"><div class="container">
      <div class="cat-tabs">
        <button class="tab-btn" :class="{active:!activeCategory}" @click="filterCategory(null)"><i class="ri-apps-line"></i> 全部</button>
        <button class="tab-btn" :class="{active:activeCategory===c}" v-for="c in categories" :key="c" @click="filterCategory(c)">{{c}}</button>
      </div>
      <transition name="fade" mode="out-in">
        <div class="faq-list" v-if="!loading && faqs.length" :key="'list'">
          <transition-group name="list">
            <div class="glass-card faq-item" v-for="f in faqs" :key="f.id" @click="toggle(f.id)">
              <div class="faq-q">
                <div class="faq-q-left"><i class="ri-question-line faq-qi"></i><span>{{f.question}}</span></div>
                <i class="ri-arrow-down-s-line faq-arrow" :class="{open:openId===f.id}"></i>
              </div>
              <div class="faq-a" v-show="openId===f.id"><p>{{f.answer}}</p></div>
            </div>
          </transition-group>
        </div>
        <div v-else-if="loading" class="loading" :key="'loading'"><i class="ri-loader-4-line spin"></i> 加载中...</div>
        <div v-else class="empty" :key="'empty'"><i class="ri-search-eye-line"></i><p>没有找到相关问题</p></div>
      </transition>
    </div></section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { publicApi } from '../api'

const faqs = ref([])
const allFaqs = ref([])
const keyword = ref('')
const activeCategory = ref(null)
const openId = ref(null)
const loading = ref(false)
let searchTimer = null

const categories = computed(() => [...new Set(allFaqs.value.map(f => f.category))])

async function loadFaqs() {
  loading.value = true
  const startTime = Date.now()
  try {
    const params = {}
    if (keyword.value) params.keyword = keyword.value
    if (activeCategory.value) params.category = activeCategory.value
    const res = await publicApi.getFaqs(params)
    faqs.value = res.data || []
    // 最小加载时间 200ms，避免快速闪烁
    const elapsed = Date.now() - startTime
    if (elapsed < 200) await new Promise(resolve => setTimeout(resolve, 200 - elapsed))
  } catch (e) {
    console.error('加载FAQ失败:', e)
  } finally {
    loading.value = false
  }
}

function filterCategory(c) {
  activeCategory.value = c
  loadFaqs()
}

function handleSearch() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    activeCategory.value = null
    loadFaqs()
  }, 300)
}

function toggle(id) {
  openId.value = openId.value === id ? null : id
}

onMounted(async () => {
  // 加载所有FAQ用于分类标签
  try {
    const res = await publicApi.getFaqs({})
    allFaqs.value = res.data || []
  } catch (e) {
    console.error('加载分类失败:', e)
  }
  // 加载显示的FAQ
  loadFaqs()
})
</script>

<style lang="scss" scoped>
.page-hero{position:relative;padding:140px 0 80px;text-align:center;overflow:hidden}
.page-hero-bg{position:absolute;inset:0;background:linear-gradient(180deg,rgba(113,166,0,0.06) 0%,transparent 100%)}
.ph-content{position:relative;z-index:1}
.ph-icon{width:64px;height:64px;margin:0 auto 20px;background:rgba(113,166,0,0.1);border:1px solid rgba(113,166,0,0.2);border-radius:16px;display:flex;align-items:center;justify-content:center;i{font-size:28px;color:var(--mc-green)}}
.ph-content h1{font-family:var(--font-pixel);font-size:24px;color:var(--mc-green);margin-bottom:12px}
.ph-content p{color:var(--text-secondary);font-size:16px;margin-bottom:28px}
.search-box{max-width:480px;margin:0 auto;position:relative;
  >i{position:absolute;left:16px;top:50%;transform:translateY(-50%);color:var(--text-muted);font-size:18px}
  .search-input{padding-left:44px;font-size:15px}
}
.cat-tabs{display:flex;justify-content:center;gap:10px;margin-bottom:36px;flex-wrap:wrap}
.tab-btn{display:inline-flex;align-items:center;gap:6px;padding:8px 20px;background:rgba(255,255,255,0.04);border:1px solid rgba(255,255,255,0.06);border-radius:24px;color:var(--text-secondary);font-size:14px;font-family:var(--font-body);cursor:pointer;transition:all .2s var(--ease);
  &:hover{border-color:rgba(113,166,0,0.3);color:var(--mc-green)}
  &.active{background:var(--mc-green);color:#fff;border-color:var(--mc-green)}
  i{font-size:15px}
}
.faq-list{max-width:800px;margin:0 auto;display:flex;flex-direction:column;gap:12px}
.faq-item{padding:20px 24px;cursor:pointer;&:hover{transform:none;box-shadow:var(--shadow-md)}}
.faq-q{display:flex;justify-content:space-between;align-items:center}
.faq-q-left{display:flex;align-items:center;gap:12px;color:var(--text-primary);font-size:15px;font-weight:500}
.faq-qi{color:var(--mc-green);font-size:18px;flex-shrink:0}
.faq-arrow{font-size:20px;color:var(--mc-green);transition:transform .3s;flex-shrink:0;&.open{transform:rotate(180deg)}}
.faq-a{margin-top:14px;padding-top:14px;border-top:1px solid rgba(255,255,255,0.04);p{color:var(--text-secondary);font-size:14px;line-height:1.9;padding-left:30px}}
.loading{text-align:center;padding:64px;color:var(--text-secondary);font-size:14px;display:flex;align-items:center;justify-content:center;gap:10px;i{font-size:20px}}
.empty{text-align:center;padding:64px;color:var(--text-muted);i{font-size:48px;margin-bottom:12px;display:block}}
.spin{animation:spin 1s linear infinite}
@keyframes spin{to{transform:rotate(360deg)}}
.fade-enter-active,.fade-leave-active{transition:opacity .3s ease}
.fade-enter-from,.fade-leave-to{opacity:0}
.list-move,.list-enter-active,.list-leave-active{transition:all .3s ease}
.list-enter-from{opacity:0;transform:translateY(10px)}
.list-leave-to{opacity:0;transform:translateY(-10px)}
.list-leave-active{position:absolute;width:100%}
</style>
