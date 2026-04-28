<template>
  <div class="profile-page">
    <!-- 顶部用户卡 -->
    <div class="hero-card">
      <div class="hero-bg">
        <div class="hero-dot dot-1"></div>
        <div class="hero-dot dot-2"></div>
        <div class="hero-dot dot-3"></div>
      </div>
      <div class="hero-body">
        <el-avatar :size="72" :src="userInfo?.avatar || defaultAvatar" class="hero-avatar" />
        <div class="hero-info">
          <h1 class="hero-name">{{ userInfo?.nickname || userInfo?.username || '用户' }}</h1>
          <p class="hero-tag">@{{ userInfo?.username }}</p>
        </div>
        <div class="hero-meta">
          <div class="meta-item">
            <span class="meta-num">{{ userInfo?.phone ? '已绑定' : '未绑定' }}</span>
            <span class="meta-label">手机</span>
          </div>
          <div class="meta-divider"></div>
          <div class="meta-item">
            <span class="meta-num">{{ userInfo?.email ? '已绑定' : '未绑定' }}</span>
            <span class="meta-label">邮箱</span>
          </div>
          <div class="meta-divider"></div>
          <div class="meta-item">
            <span class="meta-num">{{ genderText }}</span>
            <span class="meta-label">性别</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 内容区 -->
    <div class="content-grid">
      <!-- 编辑资料 -->
      <div class="panel">
        <div class="panel-title">
          <span class="panel-icon">✎</span>
          编辑资料
        </div>
        <div class="custom-form">
          <div class="form-row">
            <div class="form-cell">
              <label class="cell-label">昵称</label>
              <input v-model="profileForm.nickname" class="cell-input" placeholder="你的昵称" />
            </div>
            <div class="form-cell">
              <label class="cell-label">手机号</label>
              <input v-model="profileForm.phone" class="cell-input" placeholder="手机号码" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-cell">
              <label class="cell-label">邮箱</label>
              <input v-model="profileForm.email" class="cell-input" placeholder="邮箱地址" />
            </div>
            <div class="form-cell">
              <label class="cell-label">性别</label>
              <div class="gender-tabs">
                <button
                  v-for="g in genderOptions"
                  :key="g.value"
                  type="button"
                  :class="['gender-btn', { active: profileForm.gender === g.value }]"
                  @click="profileForm.gender = g.value"
                >{{ g.label }}</button>
              </div>
            </div>
          </div>
          <div class="form-row">
            <div class="form-cell full">
              <label class="cell-label">头像链接</label>
              <input v-model="profileForm.avatar" class="cell-input" placeholder="粘贴头像图片地址" />
            </div>
          </div>
          <div class="form-footer">
            <button class="btn-save" :disabled="saving" @click="handleSaveProfile">
              {{ saving ? '保存中…' : '保存修改' }}
            </button>
          </div>
        </div>
      </div>

      <!-- 修改密码 -->
      <div class="panel">
        <div class="panel-title">
          <span class="panel-icon">🔒</span>
          修改密码
        </div>
        <div class="custom-form">
          <div class="form-row">
            <div class="form-cell">
              <label class="cell-label">旧密码</label>
              <input v-model="passwordForm.oldPassword" type="password" class="cell-input" placeholder="输入旧密码" />
            </div>
            <div class="form-cell">
              <label class="cell-label">新密码</label>
              <input v-model="passwordForm.newPassword" type="password" class="cell-input" placeholder="至少6位" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-cell full">
              <label class="cell-label">确认新密码</label>
              <input v-model="passwordForm.confirmPassword" type="password" class="cell-input" placeholder="再次输入新密码" />
            </div>
          </div>
          <div v-if="passwordError" class="form-error">{{ passwordError }}</div>
          <div class="form-footer">
            <button class="btn-outline" :disabled="changingPassword" @click="handleChangePassword">
              {{ changingPassword ? '处理中…' : '更新密码' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { updateProfile, changePassword } from '@/api/user'

const store = useStore()
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const userInfo = computed(() => store.state.user.userInfo)

const saving = ref(false)
const changingPassword = ref(false)
const passwordError = ref('')

const genderOptions = [
  { label: '保密', value: 0 },
  { label: '男', value: 1 },
  { label: '女', value: 2 },
]

const profileForm = reactive({
  nickname: '',
  avatar: '',
  phone: '',
  email: '',
  gender: 0,
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const genderText = computed(() => {
  const g = userInfo.value?.gender
  if (g === 1) return '男'
  if (g === 2) return '女'
  return '保密'
})

const initForm = () => {
  if (userInfo.value) {
    profileForm.nickname = userInfo.value.nickname || ''
    profileForm.avatar = userInfo.value.avatar || ''
    profileForm.phone = userInfo.value.phone || ''
    profileForm.email = userInfo.value.email || ''
    profileForm.gender = userInfo.value.gender || 0
  }
}

const handleSaveProfile = async () => {
  saving.value = true
  try {
    await updateProfile(profileForm)
    ElMessage.success('个人信息更新成功')
    await store.dispatch('user/getUserInfo')
    initForm()
  } catch (error) {
    console.error('更新失败:', error)
  } finally {
    saving.value = false
  }
}

const handleChangePassword = () => {
  passwordError.value = ''
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    passwordError.value = '请填写所有密码字段'
    return
  }
  if (passwordForm.newPassword.length < 6) {
    passwordError.value = '新密码长度不能少于6位'
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    passwordError.value = '两次输入的密码不一致'
    return
  }
  changingPassword.value = true
  changePassword({
    oldPassword: passwordForm.oldPassword,
    newPassword: passwordForm.newPassword,
  })
    .then(() => {
      ElMessage.success('密码修改成功，请重新登录')
      store.dispatch('user/logout')
      window.location.href = '/login'
    })
    .catch((err) => {
      passwordError.value = err.message || '修改失败'
    })
    .finally(() => {
      changingPassword.value = false
    })
}

onMounted(async () => {
  if (!userInfo.value) {
    try {
      await store.dispatch('user/getUserInfo')
    } catch (e) {
      console.error('获取用户信息失败', e)
    }
  }
  initForm()
})
</script>

<style lang="scss" scoped>
.profile-page {
  max-width: 820px;
  margin: 0 auto;
  padding-bottom: 48px;
}

/* ========== 顶部用户卡 ========== */
.hero-card {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  margin-bottom: 28px;
  background: #1a1a2e;
}

.hero-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.hero-dot {
  position: absolute;
  border-radius: 50%;
  opacity: 0.15;
}

.dot-1 {
  width: 300px;
  height: 300px;
  top: -80px;
  right: -60px;
  background: radial-gradient(circle, #67c23a 0%, transparent 70%);
}

.dot-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: 30%;
  background: radial-gradient(circle, #409eff 0%, transparent 70%);
}

.dot-3 {
  width: 120px;
  height: 120px;
  top: 20px;
  left: -30px;
  background: radial-gradient(circle, #7c3aed 0%, transparent 70%);
}

.hero-body {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 32px 36px;
}

.hero-avatar {
  border: 3px solid rgba(255, 255, 255, 0.25);
  flex-shrink: 0;
}

.hero-info {
  flex: 1;
  min-width: 0;
}

.hero-name {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 2px;
  letter-spacing: -0.3px;
}

.hero-tag {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.55);
  margin: 0;
}

.hero-meta {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-shrink: 0;
}

.meta-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.meta-num {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
}

.meta-label {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.45);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.meta-divider {
  width: 1px;
  height: 32px;
  background: rgba(255, 255, 255, 0.12);
}

/* ========== 内容网格 ========== */
.content-grid {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ========== 面板 ========== */
.panel {
  background: #fff;
  border-radius: 16px;
  padding: 28px 32px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel-icon {
  font-size: 16px;
  line-height: 1;
}

/* ========== 自定义表单 ========== */
.custom-form {
  width: 100%;
}

.form-row {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.form-cell {
  flex: 1;
  min-width: 0;

  &.full {
    flex: none;
    width: 100%;
  }
}

.cell-label {
  display: block;
  font-size: 12px;
  font-weight: 500;
  color: #888;
  margin-bottom: 6px;
  letter-spacing: 0.3px;
}

.cell-input {
  display: block;
  width: 100%;
  height: 44px;
  padding: 0 14px;
  font-size: 14px;
  color: #1a1a1a;
  background: #f5f5f5;
  border: none;
  border-radius: 10px;
  outline: none;
  transition: background 0.2s, box-shadow 0.2s;
  box-sizing: border-box;

  &::placeholder {
    color: #bbb;
  }

  &:focus {
    background: #fff;
    box-shadow: 0 0 0 1.5px #1a1a2e inset;
  }
}

/* 性别按钮组 */
.gender-tabs {
  display: flex;
  gap: 6px;
}

.gender-btn {
  flex: 1;
  height: 44px;
  border: none;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 500;
  color: #888;
  background: #f5f5f5;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background: #eee;
    color: #555;
  }

  &.active {
    background: #1a1a2e;
    color: #fff;
  }
}

/* 错误提示 */
.form-error {
  font-size: 13px;
  color: #e74c3c;
  margin-bottom: 12px;
  padding: 8px 12px;
  background: #fef2f2;
  border-radius: 8px;
}

/* 按钮区 */
.form-footer {
  margin-top: 8px;
}

.btn-save {
  height: 44px;
  padding: 0 32px;
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: #1a1a2e;
  cursor: pointer;
  transition: opacity 0.2s, transform 0.15s;

  &:hover:not(:disabled) {
    opacity: 0.9;
    transform: translateY(-1px);
  }

  &:active:not(:disabled) {
    transform: translateY(0);
  }

  &:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }
}

.btn-outline {
  height: 44px;
  padding: 0 32px;
  border: 1.5px solid #ddd;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #555;
  background: #fff;
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s;

  &:hover:not(:disabled) {
    border-color: #1a1a2e;
    color: #1a1a2e;
  }

  &:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }
}

/* ========== 响应式 ========== */
@media screen and (max-width: 640px) {
  .hero-body {
    flex-direction: column;
    align-items: flex-start;
    padding: 24px 20px;
  }

  .hero-meta {
    width: 100%;
    justify-content: space-around;
    margin-top: 8px;
  }

  .form-row {
    flex-direction: column;
    gap: 12px;
  }

  .panel {
    padding: 20px;
  }
}
</style>
