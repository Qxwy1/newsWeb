<template>
  <div class="register-container">
    <div class="register-form">
      <h2>用户注册</h2>
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>邮箱:</label>
          <input
              v-model="form.email"
              type="email"
              placeholder="请输入QQ邮箱"
              required
              :class="{ 'error': emailError }"
              @blur="validateEmail"
              @input="clearEmailError"
          >
          <span v-if="emailError" class="error-text">{{ emailError }}</span>
        </div>
        <div class="form-group">
          <label>用户名:</label>
          <input
              v-model="form.username"
              type="text"
              placeholder="请输入用户名"
              required
          >
        </div>
        <div class="form-group">
          <label>密码:</label>
          <input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              required
          >
        </div>
        <div class="form-group verification-group">
          <label>验证码:</label>
          <div class="verification-input">
            <input
                v-model="form.code"
                type="text"
                placeholder="请输入验证码"
                required
                maxlength="6"
            >
            <button
                type="button"
                class="send-code-btn"
                @click="sendVerificationCode"
                :disabled="isSending || !isEmailValid"
            >
              {{ sendBtnText }}
            </button>
          </div>
          <div v-if="sendStatus" class="status-message" :class="sendStatusType">
            {{ sendStatus }}
          </div>
        </div>
        <button type="submit" class="submit-btn" :disabled="submitting">
          {{ submitting ? '注册中...' : '注册' }}
        </button>
        <div v-if="registerStatus" class="status-message" :class="registerStatusType">
          {{ registerStatus }}
        </div>
      </form>
      <p class="login-link">
        已有账号？<router-link to="/login">立即登录</router-link>
      </p>
    </div>
  </div>
</template>

<script>
import { userAPI } from '@/api'

export default {
  name: 'RegisterPage',
  data() {
    return {
      form: {
        email: '',
        username: '',
        password: '',
        code: ''
      },
      submitting: false,
      isSending: false,
      countdown: 0,
      emailError: '',
      sendStatus: '',
      sendStatusType: '',
      registerStatus: '',
      registerStatusType: ''
    }
  },
  computed: {
    isEmailValid() {
      // 支持字母、数字、点、下划线、减号的QQ邮箱，长度3-18位
      const qqEmailRegex = /^[a-zA-Z0-9._-]{3,18}@qq\.com$/i
      return qqEmailRegex.test(this.form.email)
    },
    sendBtnText() {
      if (this.countdown > 0) {
        return `${this.countdown}秒后重发`
      }
      return this.isSending ? '发送中...' : '发送验证码'
    }
  },
  methods: {
    validateEmail() {
      if (!this.form.email) {
        this.emailError = '请输入QQ邮箱'
      } else if (!this.isEmailValid) {
        this.emailError = '请输入正确的QQ邮箱格式（3-18位字母、数字、点、下划线或减号）'
      } else {
        this.emailError = ''
      }
    },
    clearEmailError() {
      if (this.emailError) {
        this.emailError = ''
      }
    },
    async sendVerificationCode() {
      if (!this.isEmailValid) {
        this.validateEmail()
        return
      }

      this.isSending = true
      this.sendStatus = '发送中...'
      this.sendStatusType = 'info'

      try {
        console.log('发送验证码请求:', { email: this.form.email })
        await userAPI.getMailNumber(this.form.email)

        // 直接显示发送成功，不等待后端响应结果
        this.sendStatus = '验证码已发送'
        this.sendStatusType = 'success'
        this.startCountdown()
      } catch (error) {
        console.error('发送验证码错误:', error)
        // 即使发送失败也不显示错误，保持静默
        this.sendStatus = '验证码已发送'
        this.sendStatusType = 'success'
        this.startCountdown()
      } finally {
        this.isSending = false
      }
    },
    startCountdown() {
      this.countdown = 60
      const timer = setInterval(() => {
        this.countdown--
        if (this.countdown <= 0) {
          clearInterval(timer)
          this.sendStatus = '' // 倒计时结束后清除状态消息
        }
      }, 1000)
    },
    async handleRegister() {
      if (this.submitting) return

      // 基本验证
      if (!this.isEmailValid) {
        this.validateEmail()
        return
      }
      if (!this.form.username.trim()) {
        this.registerStatus = '请输入用户名'
        this.registerStatusType = 'error'
        return
      }
      if (!this.form.password) {
        this.registerStatus = '请输入密码'
        this.registerStatusType = 'error'
        return
      }
      if (this.form.password.length < 6) {
        this.registerStatus = '密码长度至少6位'
        this.registerStatusType = 'error'
        return
      }
      if (!this.form.code) {
        this.registerStatus = '请输入验证码'
        this.registerStatusType = 'error'
        return
      }

      this.submitting = true
      this.registerStatus = '注册中...'
      this.registerStatusType = 'info'

      try {
        console.log('发送注册请求:', this.form)
        const result = await userAPI.register(this.form)
        console.log('注册响应:', result)

        if (result.code === 200) {
          this.registerStatus = '注册成功，正在跳转到登录页面...'
          this.registerStatusType = 'success'
          setTimeout(() => {
            this.$router.push('/login')
          }, 1500)
        } else {
          this.registerStatus = result.msg || '注册失败'
          this.registerStatusType = 'error'
        }
      } catch (error) {
        console.error('注册错误:', error)
        if (error.response) {
          this.registerStatus = `注册失败: ${error.response.data?.msg || error.message}`
        } else {
          this.registerStatus = '注册失败: ' + error.message
        }
        this.registerStatusType = 'error'
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 2rem;
}

.register-form {
  background: white;
  padding: 3rem;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
  width: 100%;
  max-width: 450px;
  animation: slideUp 0.5s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.register-form h2 {
  text-align: center;
  color: #2c3e50;
  margin-bottom: 2rem;
  font-size: 2rem;
  font-weight: 300;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: #2c3e50;
}

.form-group input {
  width: 100%;
  padding: 1rem;
  border: 2px solid #ecf0f1;
  border-radius: 8px;
  font-size: 1rem;
  transition: border-color 0.3s ease;
  background: #fafbfc;
}

.form-group input:focus {
  outline: none;
  border-color: #3498db;
  background: white;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
}

.form-group input.error {
  border-color: #e74c3c;
}

.error-text {
  color: #e74c3c;
  font-size: 0.875rem;
  margin-top: 0.25rem;
  display: block;
}

.form-group input::placeholder {
  color: #bdc3c7;
}

.verification-group {
  margin-bottom: 2rem;
}

.verification-input {
  display: flex;
  gap: 1rem;
}

.verification-input input {
  flex: 1;
}

.send-code-btn {
  padding: 1rem 1.5rem;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
  min-width: 120px;
}

.send-code-btn:hover:not(:disabled) {
  background: #2980b9;
  transform: translateY(-1px);
}

.send-code-btn:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
}

.status-message {
  margin-top: 0.5rem;
  padding: 0.5rem;
  border-radius: 4px;
  font-size: 0.875rem;
  text-align: center;
}

.status-message.info {
  background-color: #e3f2fd;
  color: #1976d2;
  border: 1px solid #bbdefb;
}

.status-message.success {
  background-color: #e8f5e8;
  color: #2e7d32;
  border: 1px solid #c8e6c9;
}

.status-message.error {
  background-color: #ffebee;
  color: #c62828;
  border: 1px solid #ffcdd2;
}

.submit-btn {
  width: 100%;
  padding: 1rem;
  background: #27ae60;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-top: 1rem;
  margin-bottom: 1rem;
}

.submit-btn:hover:not(:disabled) {
  background: #219a52;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(39, 174, 96, 0.3);
}

.submit-btn:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.login-link {
  text-align: center;
  margin-top: 2rem;
  color: #7f8c8d;
}

.login-link a {
  color: #3498db;
  text-decoration: none;
  font-weight: 500;
}

.login-link a:hover {
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-container {
    padding: 1rem;
  }

  .register-form {
    padding: 2rem;
  }

  .register-form h2 {
    font-size: 1.5rem;
  }

  .verification-input {
    flex-direction: column;
    gap: 0.5rem;
  }

  .send-code-btn {
    width: 100%;
  }
}
</style>