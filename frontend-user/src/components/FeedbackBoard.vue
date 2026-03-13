<template>
  <section class="section feedback-section">
    <h2 class="section-title"><i class="ri-chat-3-fill"></i> 玩家留言板</h2>
    <div class="container">
      <div class="feedback-grid">
        <!-- 留言表单 -->
        <div class="glass-card feedback-form-card">
          <h3><i class="ri-edit-line"></i> 发表留言</h3>
          <form @submit.prevent="submitFeedback" v-if="isLoggedIn">
            <div class="form-group">
              <textarea 
                v-model="form.content" 
                class="form-control" 
                rows="4" 
                placeholder="请输入您的留言内容（最多1000字）"
                maxlength="1000"
                required
              ></textarea>
              <div class="char-count">{{form.content.length}}/1000</div>
            </div>
            <div class="form-group">
              <input 
                v-model="form.contact" 
                type="text" 
                class="form-control" 
                placeholder="联系方式（选填，方便我们联系您）"
                maxlength="200"
              >
            </div>
            <button type="submit" class="btn btn-primary" :disabled="submitting">
              <i v-if="submitting" class="ri-loader-4-line spin"></i>
              <span v-else><i class="ri-send-plane-line"></i> 提交留言</span>
            </button>
          </form>
          <div class="login-hint" v-else>
            <i class="ri-login-box-line"></i>
            <p>请先 <router-link to="/login">登录</router-link> 后发表留言</p>
          </div>
        </div>

        <!-- 留言列表 -->
        <div class="feedback-list">
          <div class="glass-card feedback-item" v-for="fb in feedbacks" :key="fb.id">
            <div class="feedback-header">
              <div class="feedback-author">
                <img :src="fb.avatar || '/default-avatar.png'" :alt="fb.username" class="avatar" @error="e=>e.target.src='data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 40 40%22><rect fill=%22%2371A600%22 width=%2240%22 height=%2240%22 rx=%228%22/><text x=%2220%22 y=%2226%22 text-anchor=%22middle%22 fill=%22white%22 font-size=%2216%22>'+fb.username?.charAt(0).toUpperCase()+'</text></svg>'">
                <div>
                  <span class="username">{{fb.username}}</span>
                  <span class="date">{{fb.createdAt?.substring(0,16)}}</span>
                </div>
              </div>
              <span class="status-badge" :class="'status-' + fb.status">
                {{fb.status === 0 ? '待处理' : fb.status === 1 ? '已回复' : '已处理'}}
              </span>
            </div>
            <div class="feedback-content">{{fb.content}}</div>
            <div class="feedback-reply" v-if="fb.reply">
              <div class="reply-header">
                <i class="ri-customer-service-2-line"></i>
                <span>管理员回复 {{fb.replyAdminName || '管理员'}} · {{fb.replyAt?.substring(0,16)}}</span>
              </div>
              <div class="reply-content">{{fb.reply}}</div>
            </div>
          </div>
          <div v-if="!feedbacks.length && !loading" class="empty">
            <i class="ri-chat-3-line"></i>
            <p>暂无公开留言</p>
          </div>
          <div v-if="loading" class="loading">
            <i class="ri-loader-4-line spin"></i> 加载中...
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useAuthStore } from '../store/auth'
import { publicApi, feedbackApi } from '../api'
import { showToast } from './Toast.vue'

const authStore = useAuthStore()
const feedbacks = ref([])
const loading = ref(false)
const submitting = ref(false)

const form = ref({
  content: '',
  contact: ''
})

const isLoggedIn = computed(() => !!authStore.user)

async function loadFeedbacks() {
  loading.value = true
  try {
    const res = await publicApi.getPublicFeedbacks(20)
    feedbacks.value = res.data || []
  } catch (e) {
    showToast(e.message || '加载留言失败', 'error')
  } finally {
    loading.value = false
  }
}

async function submitFeedback() {
  if (!form.value.content.trim()) {
    showToast('请输入留言内容', 'warning')
    return
  }
  submitting.value = true
  try {
    await feedbackApi.create(form.value)
    showToast('留言提交成功，感谢您的反馈！', 'success')
    form.value = { content: '', contact: '' }
    loadFeedbacks()
  } catch (e) {
    showToast(e.message || '提交失败', 'error')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadFeedbacks()
})
</script>

<style lang="scss" scoped>
.feedback-section {
  background: rgba(255, 255, 255, 0.01);
}

.feedback-grid {
  display: grid;
  grid-template-columns: 400px 1fr;
  gap: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.feedback-form-card {
  padding: 28px;
  position: sticky;
  top: 100px;
  height: fit-content;

  h3 {
    color: var(--text-primary);
    font-size: 18px;
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    gap: 8px;

    i {
      color: var(--mc-green);
    }
  }

  .form-group {
    margin-bottom: 16px;
    position: relative;
  }

  .char-count {
    position: absolute;
    right: 12px;
    bottom: 10px;
    font-size: 12px;
    color: var(--text-muted);
  }

  .login-hint {
    text-align: center;
    padding: 40px 20px;
    color: var(--text-secondary);

    i {
      font-size: 48px;
      color: var(--text-muted);
      display: block;
      margin-bottom: 12px;
    }

    a {
      color: var(--mc-green);
      text-decoration: none;

      &:hover {
        text-decoration: underline;
      }
    }
  }
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feedback-item {
  padding: 24px;

  &:hover {
    transform: none;
  }
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.feedback-author {
  display: flex;
  align-items: center;
  gap: 12px;

  .avatar {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    object-fit: cover;
    background: var(--mc-green);
  }

  .username {
    color: var(--text-primary);
    font-weight: 600;
    display: block;
    font-size: 14px;
  }

  .date {
    color: var(--text-muted);
    font-size: 12px;
  }
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;

  &.status-0 {
    background: rgba(255, 193, 7, 0.1);
    color: #ffc107;
  }

  &.status-1 {
    background: rgba(113, 166, 0, 0.1);
    color: var(--mc-green);
  }

  &.status-2 {
    background: rgba(108, 117, 125, 0.1);
    color: #6c757d;
  }
}

.feedback-content {
  color: var(--text-secondary);
  line-height: 1.7;
  font-size: 14px;
  margin-bottom: 16px;
  white-space: pre-wrap;
}

.feedback-reply {
  background: rgba(113, 166, 0, 0.05);
  border-left: 3px solid var(--mc-green);
  padding: 16px;
  border-radius: 0 8px 8px 0;

  .reply-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    color: var(--mc-green);
    font-size: 13px;
    font-weight: 600;

    i {
      font-size: 16px;
    }
  }

  .reply-content {
    color: var(--text-secondary);
    font-size: 14px;
    line-height: 1.6;
    white-space: pre-wrap;
  }
}

.loading, .empty {
  text-align: center;
  padding: 40px;
  color: var(--text-muted);

  i {
    font-size: 32px;
    display: block;
    margin-bottom: 12px;
  }
}

@media (max-width: 900px) {
  .feedback-grid {
    grid-template-columns: 1fr;
  }

  .feedback-form-card {
    position: static;
  }
}
</style>
