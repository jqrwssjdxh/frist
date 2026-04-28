<template>
  <div class="register-container">
    <div class="register-box">
      <div class="register-form-container">
        <div class="logo-container">
          <h2 class="welcome-text">创建账号</h2>
          <h3 class="system-title">Apple Fruit 用户注册</h3>
        </div>

        <el-form ref="registerFormRef" :model="form" :rules="rules" class="register-form">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password>
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="请确认密码" show-password>
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱（必填）">
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="nickname">
            <el-input v-model="form.nickname" placeholder="请输入昵称（选填）">
              <template #prefix>
                <el-icon><UserFilled /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号（选填）">
              <template #prefix>
                <el-icon><Phone /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="gender">
            <el-radio-group v-model="form.gender">
              <el-radio :value="1">男</el-radio>
              <el-radio :value="2">女</el-radio>
              <el-radio :value="0">保密</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-button
            :loading="loading"
            type="primary"
            class="register-button"
            @click="handleRegister"
          >
            注册
          </el-button>

          <div class="form-links">
            <router-link to="/login" class="link">已有账号？去登录</router-link>
          </div>
        </el-form>
      </div>

      <div class="register-image">
        <div class="overlay">
          <h2 class="slogan">加入我们</h2>
          <p class="description">注册即可享受专属优惠和个性化服务</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, Phone, Message } from '@element-plus/icons-vue'
import { register } from '@/api/user'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  nickname: '',
  phone: '',
  gender: 0,
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
  ],
}

const handleRegister = () => {
  registerFormRef.value?.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await register({
        username: form.username,
        password: form.password,
        email: form.email,
        nickname: form.nickname || undefined,
        phone: form.phone || undefined,
        gender: form.gender,
      })
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (error) {
      console.error('注册失败:', error)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
.register-container {
  height: 100vh;
  width: 100vw;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.register-box {
  width: 85%;
  max-width: 1100px;
  max-height: 90vh;
  overflow-y: auto;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  display: flex;
  background-color: #fff;
}

.register-form-container {
  width: 55%;
  padding: 40px;
  display: flex;
  flex-direction: column;
}

.logo-container {
  margin-bottom: 24px;
  text-align: center;

  .welcome-text {
    font-size: 26px;
    color: #333;
    margin-bottom: 8px;
    font-weight: 600;
  }

  .system-title {
    font-size: 16px;
    color: #666;
    font-weight: 400;
  }
}

.register-form {
  .el-form-item {
    margin-bottom: 18px;
  }

  .el-input {
    height: 44px;
  }
}

.register-button {
  width: 100%;
  height: 48px;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 500;
  background: linear-gradient(90deg, #67c23a 0%, #409eff 100%);
  border: none;

  &:hover {
    background: linear-gradient(90deg, #409eff 0%, #67c23a 100%);
  }
}

.form-links {
  text-align: center;
  margin-top: 16px;

  .link {
    color: #409eff;
    font-size: 14px;
    &:hover {
      color: #67c23a;
    }
  }
}

.register-image {
  width: 45%;
  position: relative;
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);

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
      font-size: 30px;
      font-weight: 600;
      margin-bottom: 16px;
    }

    .description {
      color: rgba(255, 255, 255, 0.9);
      font-size: 15px;
      text-align: center;
    }
  }
}

@media screen and (max-width: 768px) {
  .register-box {
    width: 95%;
    flex-direction: column;
  }

  .register-form-container,
  .register-image {
    width: 100%;
  }

  .register-image {
    height: 160px;
  }

  .register-form-container {
    padding: 24px;
  }
}
</style>
