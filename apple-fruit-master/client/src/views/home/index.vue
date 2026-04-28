<template>
  <div class="home-page">
    <!-- Hero -->
    <section class="hero">
      <div class="hero-bg">
        <div class="hero-shape s1"></div>
        <div class="hero-shape s2"></div>
        <div class="hero-shape s3"></div>
      </div>
      <div class="hero-body">
        <div class="hero-text">
          <p class="hero-greeting">{{ greeting }}, {{ userInfo?.nickname || userInfo?.username || '朋友' }}</p>
          <h1 class="hero-title">今天想吃什么水果？</h1>
          <p class="hero-desc">新鲜采摘，产地直发，每一口都是自然的味道</p>
        </div>
        <div class="hero-emoji">🍎</div>
      </div>
    </section>

    <!-- 快捷入口 -->
    <section class="quick-grid">
      <button class="quick-card" v-for="item in quickLinks" :key="item.label" @click="item.action">
        <span class="quick-emoji">{{ item.emoji }}</span>
        <span class="quick-label">{{ item.label }}</span>
      </button>
    </section>

    <!-- 公告 + 信息 -->
    <div class="content-split">
      <div class="main-col">
        <div class="section-label">📢 最新动态</div>
        <div class="notice-list">
          <div class="notice-item" v-for="item in notices" :key="item.id">
            <span class="notice-dot" :style="{ background: item.color }"></span>
            <div class="notice-body">
              <p class="notice-text">{{ item.text }}</p>
              <span class="notice-date">{{ item.date }}</span>
            </div>
          </div>
        </div>
      </div>
      <div class="side-col">
        <div class="section-label">👤 我的</div>
        <div class="mini-profile">
          <el-avatar :size="48" :src="userInfo?.avatar || defaultAvatar" />
          <div class="mini-info">
            <p class="mini-name">{{ userInfo?.nickname || userInfo?.username || '用户' }}</p>
            <p class="mini-email">{{ userInfo?.email || '未设置邮箱' }}</p>
          </div>
        </div>
        <button class="profile-link" @click="$router.push('/profile')">
          编辑资料
          <span class="link-arrow">→</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'

const store = useStore()
const router = useRouter()
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const userInfo = computed(() => store.state.user.userInfo)

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 9) return '早上好'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const quickLinks = [
  { emoji: '🛒', label: '全部商品', action: () => {} },
  { emoji: '🔥', label: '限时特惠', action: () => {} },
  { emoji: '📦', label: '我的订单', action: () => {} },
  { emoji: '❤️', label: '我的收藏', action: () => {} },
]

const notices = [
  { id: 1, text: '春季水果节，全场 8 折优惠', date: '04-27', color: '#e74c3c' },
  { id: 2, text: '系统维护：4月30日 02:00–04:00', date: '04-26', color: '#f39c12' },
  { id: 3, text: '智利车厘子新鲜到货，限时抢购', date: '04-25', color: '#27ae60' },
  { id: 4, text: '会员积分系统升级完成', date: '04-24', color: '#3498db' },
]

onMounted(async () => {
  if (!userInfo.value) {
    try {
      await store.dispatch('user/getUserInfo')
    } catch (e) {
      console.error('获取用户信息失败', e)
    }
  }
})
</script>

<style lang="scss" scoped>
.home-page {
  max-width: 820px;
  margin: 0 auto;
  padding-bottom: 48px;
}

/* ========== Hero ========== */
.hero {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  margin-bottom: 24px;
  background: #f8f6f0;
}

.hero-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.hero-shape {
  position: absolute;
  border-radius: 50%;
}

.s1 {
  width: 360px;
  height: 360px;
  top: -120px;
  right: -60px;
  background: radial-gradient(circle, rgba(103, 194, 58, 0.2) 0%, transparent 70%);
}

.s2 {
  width: 200px;
  height: 200px;
  bottom: -60px;
  left: 20%;
  background: radial-gradient(circle, rgba(64, 158, 255, 0.12) 0%, transparent 70%);
}

.s3 {
  width: 100px;
  height: 100px;
  top: 30px;
  left: 40%;
  background: radial-gradient(circle, rgba(255, 193, 7, 0.1) 0%, transparent 70%);
}

.hero-body {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 40px 36px;
}

.hero-text {
  flex: 1;
  min-width: 0;
}

.hero-greeting {
  font-size: 13px;
  color: #999;
  margin: 0 0 6px;
  font-weight: 500;
}

.hero-title {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 10px;
  letter-spacing: -0.5px;
  line-height: 1.3;
}

.hero-desc {
  font-size: 14px;
  color: #aaa;
  margin: 0;
}

.hero-emoji {
  font-size: 64px;
  line-height: 1;
  flex-shrink: 0;
  margin-left: 24px;
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.06));
}

/* ========== 快捷入口 ========== */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 28px;
}

.quick-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 8px;
  background: #fff;
  border: none;
  border-radius: 14px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.07);
  }

  &:active {
    transform: translateY(-1px);
  }
}

.quick-emoji {
  font-size: 28px;
  line-height: 1;
}

.quick-label {
  font-size: 13px;
  font-weight: 500;
  color: #555;
}

/* ========== 内容区 ========== */
.content-split {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.main-col {
  flex: 1;
  min-width: 0;
}

.side-col {
  width: 220px;
  flex-shrink: 0;
}

.section-label {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 14px;
}

/* ========== 公告列表 ========== */
.notice-list {
  background: #fff;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.notice-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 18px;
  border-bottom: 1px solid #f5f5f5;

  &:last-child {
    border-bottom: none;
  }
}

.notice-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 6px;
}

.notice-body {
  flex: 1;
  min-width: 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.notice-text {
  font-size: 14px;
  color: #333;
  margin: 0;
  line-height: 1.4;
}

.notice-date {
  font-size: 12px;
  color: #bbb;
  white-space: nowrap;
  flex-shrink: 0;
}

/* ========== 侧边信息 ========== */
.mini-profile {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 18px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.mini-info {
  flex: 1;
  min-width: 0;
}

.mini-name {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 2px;
}

.mini-email {
  font-size: 12px;
  color: #bbb;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.profile-link {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  margin-top: 8px;
  padding: 10px 18px;
  border: none;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 500;
  color: #888;
  background: #fff;
  cursor: pointer;
  transition: color 0.2s, background 0.2s;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  &:hover {
    color: #1a1a1a;
    background: #fafafa;
  }
}

.link-arrow {
  font-size: 14px;
}

/* ========== 响应式 ========== */
@media screen and (max-width: 640px) {
  .hero-body {
    flex-direction: column;
    align-items: flex-start;
    padding: 28px 20px;
  }

  .hero-emoji {
    margin-left: 0;
    margin-top: 16px;
    font-size: 48px;
  }

  .quick-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .content-split {
    flex-direction: column;
  }

  .side-col {
    width: 100%;
  }
}
</style>
