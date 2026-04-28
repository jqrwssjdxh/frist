<template>
  <div class="forgot-container">
    <div class="forgot-box">
      <div class="forgot-form-container">
        <div class="logo-container">
          <h2 class="welcome-text">重置密码</h2>
          <h3 class="system-title">通过邮箱验证码验证身份</h3>
        </div>

        <el-steps :active="step" finish-status="success" simple class="step-bar">
          <el-step title="验证身份" />
          <el-step title="设置新密码" />
          <el-step title="完成" />
        </el-steps>

        <div v-if="step === 0" class="step-content">
          <el-form ref="verifyFormRef" :model="verifyForm" :rules="verifyRules" class="forgot-form">
            <el-form-item prop="username">
              <el-input v-model="verifyForm.username" placeholder="请输入用户名">
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="email">
              <el-input v-model="verifyForm.email" placeholder="请输入注册时的邮箱">
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item>
              <div class="code-row">
                <el-input v-model="verifyForm.code" placeholder="请输入验证码">
                  <template #prefix>
                    <el-icon><Key /></el-icon>
                  </template>
                </el-input>
                <el-button
                  :loading="sending"
                  :disabled="countdown > 0"
                  type="primary"
                  @click.prevent="handleSendCode"
                >
                  {{ countdown > 0 ? `${countdown}s后重发` : '获取验证码' }}
                </el-button>
              </div>
            </el-form-item>

            <el-button
              :loading="verifying"
              type="primary"
              class="submit-button"
              @click="handleVerify"
            >
              下一步
            </el-button>
          </el-form>
        </div>

        <div v-else-if="step === 1" class="step-content">
          <el-form ref="resetFormRef" :model="resetForm" :rules="resetRules" class="forgot-form">
            <el-form-item prop="newPassword">
              <el-input v-model="resetForm.newPassword" type="password" placeholder="请输入新密码" show-password>
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="confirmPassword">
              <el-input v-model="resetForm.confirmPassword" type="password" placeholder="请确认新密码" show-password>
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-button
              :loading="resetting"
              type="primary"
              class="submit-button"
              @click="handleReset"
            >
              重置密码
            </el-button>
          </el-form>
        </div>

        <div v-else class="step-content success-content">
          <el-result icon="success" title="密码重置成功" sub-title="请使用新密码登录">
            <template #extra>
              <el-button type="primary" @click="$router.push('/login')">去登录</el-button>
            </template>
          </el-result>
        </div>

        <div class="form-links" v-if="step < 2">
          <router-link to="/login" class="link">返回登录</router-link>
        </div>
      </div>

      <div class="forgot-image">
        <div class="overlay">
          <h2 class="slogan">安全可靠</h2>
          <p class="description">通过邮箱验证码验证身份，快速重置您的密码</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, Key } from '@element-plus/icons-vue'
import { forgotPassword, sendCode, verifyCode } from '@/api/user'

const step = ref(0)
const sending = ref(false)
const resetting = ref(false)
const countdown = ref(0)
let timer = null

const verifyFormRef = ref(null)
const resetFormRef = ref(null)

const verifyForm = reactive({
  username: '',
  email: '',
  code: '',
})

const resetForm = reactive({
  newPassword: '',
  confirmPassword: '',
})

const verifyRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
  ],
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== resetForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const resetRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' },
  ],
}

const handleSendCode = async () => {
  if (!verifyFormRef.value) return
  try {
    await verifyFormRef.value.validateField('email')
  } catch {
    return
  }
  if (sending.value || countdown.value > 0) return
  sending.value = true
  try {
    await sendCode({ email: verifyForm.email })
    ElMessage.success('验证码已发送到您的邮箱')
    countdown.value = 60
    if (timer) clearInterval(timer)
    timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
        timer = null
      }
    }, 1000)
  } catch (error) {
    console.error('发送验证码失败:', error)
  } finally {
    sending.value = false
  }
}

const verifying = ref(false)

const handleVerify = () => {
  if (!verifyForm.code) {
    ElMessage.warning('请输入验证码')
    return
  }
  verifyFormRef.value?.validate(async (valid) => {
    if (!valid) return
    verifying.value = true
    try {
      await verifyCode({ email: verifyForm.email, code: verifyForm.code })
      step.value = 1
    } catch (error) {
      console.error('验证码校验失败:', error)
    } finally {
      verifying.value = false
    }
  })
}

const handleReset = () => {
  resetFormRef.value?.validate(async (valid) => {
    if (!valid) return
    resetting.value = true
    try {
      await forgotPassword({
        username: verifyForm.username,
        email: verifyForm.email,
        code: verifyForm.code,
        newPassword: resetForm.newPassword,
      })
      step.value = 2
    } catch (error) {
      console.error('重置密码失败:', error)
    } finally {
      resetting.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
.forgot-container {
  height: 100vh;
  width: 100vw;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.forgot-box {
  width: 80%;
  max-width: 1000px;
  min-height: 520px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  display: flex;
  background-color: #fff;
}

.forgot-form-container {
  width: 50%;
  padding: 40px;
  display: flex;
  flex-direction: column;
}

.logo-container {
  margin-bottom: 20px;
  text-align: center;

  .welcome-text {
    font-size: 28px;
    color: #333;
    margin-bottom: 8px;
    font-weight: 600;
  }

  .system-title {
    font-size: 15px;
    color: #666;
    font-weight: 400;
  }
}

.step-bar {
  margin-bottom: 24px;
}

.step-content {
  flex: 1;
}

.forgot-form {
  .el-form-item {
    margin-bottom: 20px;
  }

  .el-input {
    height: 46px;
  }
}

.code-row {
  display: flex;
  gap: 12px;
  width: 100%;

  .el-input {
    flex: 1;
  }

  .el-button {
    height: 46px;
    white-space: nowrap;
    min-width: 120px;
  }
}

.submit-button {
  width: 100%;
  height: 46px;
  border-radius: 23px;
  font-size: 16px;
  font-weight: 500;
  background: linear-gradient(90deg, #e6a23c 0%, #409eff 100%);
  border: none;

  &:hover {
    background: linear-gradient(90deg, #409eff 0%, #e6a23c 100%);
  }
}

.success-content {
  display: flex;
  justify-content: center;
  align-items: center;
}

.form-links {
  text-align: center;
  margin-top: 16px;

  .link {
    color: #409eff;
    font-size: 14px;
    &:hover {
      color: #e6a23c;
    }
  }
}

.forgot-image {
  width: 50%;
  position: relative;
  background: linear-gradient(135deg, #e6a23c 0%, #409eff 100%);

  .overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    padding: 40px;

    .slogan {
      color: #fff;
      font-size: 32px;
      font-weight: 600;
      margin-bottom: 20px;
    }

    .description {
      color: rgba(255, 255, 255, 0.9);
      font-size: 16px;
      text-align: center;
    }
  }
}

@media screen and (max-width: 768px) {
  .forgot-box {
    width: 95%;
    flex-direction: column;
    min-height: auto;
  }

  .forgot-form-container,
  .forgot-image {
    width: 100%;
  }

  .forgot-image {
    height: 160px;
  }

  .forgot-form-container {
    padding: 24px;
  }
}
</style>
