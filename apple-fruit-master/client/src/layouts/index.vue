<template>
  <div class="app-layout">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <h1 class="app-title" @click="$router.push('/home')">🍎 Apple Fruit</h1>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userInfo?.avatar || defaultAvatar" />
              <span class="username">{{ userInfo?.nickname || userInfo?.username || '用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人首页</el-dropdown-item>
                <el-dropdown-item command="home">首页</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const store = useStore()
const router = useRouter()

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const userInfo = computed(() => store.state.user.userInfo)

const handleCommand = (command) => {
  if (command === 'logout') {
    store.dispatch('user/logout')
    ElMessage.success('已退出登录')
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'home') {
    router.push('/home')
  }
}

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
.app-layout {
  min-height: 100vh;
  background: #f5f7fa;
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  padding: 0 24px;
  height: 60px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  .app-title {
    font-size: 20px;
    color: #333;
    cursor: pointer;
    user-select: none;
    &:hover {
      color: #409eff;
    }
  }
}

.header-right {
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    color: #333;
    &:hover {
      color: #409eff;
    }
  }
  .username {
    font-size: 14px;
  }
}

.app-main {
  padding: 24px;
  min-height: calc(100vh - 60px);
}
</style>
