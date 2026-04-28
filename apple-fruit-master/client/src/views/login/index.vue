<template>
  <div class="login-container">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle c1"></div>
      <div class="circle c2"></div>
      <div class="circle c3"></div>
    </div>

    <div class="login-card">
      <!-- Logo 区域 -->
      <div class="logo-section">
        <div class="logo-icon">
          <span class="logo-emoji">🍎</span>
        </div>
        <h1 class="brand-title">Apple Fruit</h1>
        <p class="brand-subtitle">新鲜 · 健康 · 美味</p>
      </div>

      <!-- 表单区域 -->
      <div class="form-section">
        <el-form ref="loginFormRef" :model="form" :rules="rules" class="login-form">
          <el-form-item prop="username">
            <div class="input-wrapper">
              <el-icon class="input-icon"><User /></el-icon>
              <el-input
                v-model="form.username"
                placeholder="用户名"
                tabindex="1"
                :maxlength="20"
              />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Lock /></el-icon>
              <el-input
                v-model="form.password"
                type="password"
                placeholder="密码"
                tabindex="2"
                show-password
                @keyup.enter="handleLogin"
              />
            </div>
          </el-form-item>

          <el-button
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            <span v-if="!loading">登 录</span>
          </el-button>
        </el-form>

        <div class="bottom-links">
          <router-link to="/forgot-password" class="link">忘记密码？</router-link>
          <span class="divider">·</span>
          <router-link to="/register" class="link">注册账号</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const store = useStore()

const loginFormRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' },
  ],
}

const handleLogin = () => {
  loginFormRef.value?.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await store.dispatch('user/login', form)
      await store.dispatch('user/getUserInfo')
      ElMessage.success('登录成功，欢迎回来！')
      const redirect = route.query.redirect || '/'
      router.replace(redirect)
    } catch (error) {
      console.error('登录失败:', error)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
.login-container {
  position: relative;
  min-height: 100vh;
  width: 100vw;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #fafafa;
  overflow: hidden;
}

/* ---- 背景装饰 ---- */
.bg-decoration {
  position: fixed;
  inset: 0;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
}

.c1 {
  width: 520px;
  height: 520px;
  top: -160px;
  right: -120px;
  background: radial-gradient(circle, rgba(103, 194, 58, 0.15) 0%, transparent 70%);
}

.c2 {
  width: 400px;
  height: 400px;
  bottom: -100px;
  left: -100px;
  background: radial-gradient(circle, rgba(64, 158, 255, 0.12) 0%, transparent 70%);
}

.c3 {
  width: 200px;
  height: 200px;
  top: 40%;
  left: 10%;
  background: radial-gradient(circle, rgba(255, 193, 7, 0.08) 0%, transparent 70%);
}

/* ---- 卡片 ---- */
.login-card {
  position: relative;
  z-index: 1;
  width: 400px;
  padding: 48px 40px 36px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow:
    0 2px 12px rgba(0, 0, 0, 0.04),
    0 8px 40px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow:
      0 4px 20px rgba(0, 0, 0, 0.06),
      0 12px 48px rgba(0, 0, 0, 0.08);
  }
}

/* ---- Logo ---- */
.logo-section {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #67c23a 0%, #409eff 100%);
  border-radius: 18px;
  box-shadow: 0 4px 16px rgba(103, 194, 58, 0.25);

  .logo-emoji {
    font-size: 32px;
    line-height: 1;
    filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.1));
  }
}

.brand-title {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 6px;
  letter-spacing: -0.3px;
}

.brand-subtitle {
  font-size: 14px;
  color: #999;
  margin: 0;
  font-weight: 400;
  letter-spacing: 0.3px;
}

/* ---- 表单 ---- */
.form-section {
  width: 100%;
}

.login-form {
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }

  /* 去掉 el-form-item 默认的 error 空间占位 */
  :deep(.el-form-item__content) {
    flex-wrap: nowrap;
  }

  :deep(.el-form-item__error) {
    padding-top: 2px;
    font-size: 12px;
  }
}

.input-wrapper {
  position: relative;
  width: 100%;

  .input-icon {
    position: absolute;
    left: 14px;
    top: 50%;
    transform: translateY(-50%);
    z-index: 2;
    font-size: 16px;
    color: #bbb;
    pointer-events: none;
    transition: color 0.25s;
  }

  :deep(.el-input) {
    .el-input__wrapper {
      padding-left: 42px;
      height: 48px;
      background: #f5f5f5;
      border: none;
      border-radius: 12px;
      box-shadow: none !important;
      transition: background 0.25s, box-shadow 0.25s;
    }

    .el-input__inner {
      font-size: 14px;
      color: #333;
      &::placeholder {
        color: #bbb;
      }
    }

    /* 聚焦态 */
    .el-input__wrapper.is-focus {
      background: #fff;
      box-shadow: 0 0 0 1.5px #67c23a inset !important;
    }

    .el-input__wrapper.is-focus ~ .input-icon,
    .input-wrapper:focus-within .input-icon {
      color: #67c23a;
    }
  }
}

/* 聚焦时图标变色 — 用兄弟选择器兜底 */
.input-wrapper:focus-within .input-icon {
  color: #67c23a;
}

/* ---- 登录按钮 ---- */
.login-btn {
  width: 100%;
  height: 48px;
  margin-top: 4px;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 2px;
  color: #fff;
  background: linear-gradient(135deg, #67c23a 0%, #409eff 100%);
  transition: transform 0.2s, box-shadow 0.25s;
  cursor: pointer;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 6px 20px rgba(103, 194, 58, 0.35);
  }

  &:active {
    transform: translateY(0);
  }
}

/* ---- 底部链接 ---- */
.bottom-links {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  margin-top: 24px;

  .link {
    font-size: 13px;
    color: #999;
    text-decoration: none;
    transition: color 0.2s;

    &:hover {
      color: #67c23a;
    }
  }

  .divider {
    color: #ddd;
    font-size: 13px;
  }
}
</style>
