<template>
  <div class="modern-register">
    <div class="register-container">
      <!-- 左侧装饰 -->
      <div class="register-decoration">
        <div class="decoration-content">
          <div class="welcome-text">
            <h1>加入我们</h1>
            <p>开启您的创作之旅</p>
          </div>
          <div class="decoration-graphics">
            <div class="graphic graphic-1">🚀</div>
            <div class="graphic graphic-2">✨</div>
            <div class="graphic graphic-3">📖</div>
          </div>
        </div>
      </div>

      <!-- 注册表单 -->
      <div class="register-form-container glass-card">
        <div class="form-header">
          <h2>创建账户</h2>
          <p>填写基本信息完成注册</p>
        </div>

        <form @submit.prevent="handleRegister" class="register-form">
          <div class="form-group">
            <label for="email">邮箱地址</label>
            <div class="input-wrapper">
              <span class="input-icon">📧</span>
              <input
                  id="email"
                  v-model="form.email"
                  type="email"
                  placeholder="请输入QQ邮箱"
                  class="clean-input"
                  :class="{ 'error': emailError }"
                  @blur="validateEmail"
                  @input="clearEmailError"
                  required
              >
            </div>
            <span v-if="emailError" class="error-message">{{ emailError }}</span>
          </div>

          <div class="form-group">
            <label for="username">用户名</label>
            <div class="input-wrapper">
              <span class="input-icon">👤</span>
              <input
                  id="username"
                  v-model="form.username"
                  type="text"
                  placeholder="请输入用户名"
                  class="clean-input"
                  required
              >
            </div>
          </div>

          <div class="form-group">
            <label for="password">密码</label>
            <div class="input-wrapper">
              <span class="input-icon">🔒</span>
              <input
                  id="password"
                  v-model="form.password"
                  :type="showPassword ? 'text' : 'password'"
                  placeholder="请输入密码（至少6位）"
                  class="clean-input"
                  required
              >
              <button type="button" class="password-toggle" @click="togglePasswordVisibility">
                <span>{{ showPassword ? '👁️' : '👁️‍🗨️' }}</span>
              </button>
            </div>
            <div class="password-strength" v-if="form.password">
              <div class="strength-bar" :class="getPasswordStrength"></div>
              <span class="strength-text">{{ getPasswordStrengthText }}</span>
            </div>
          </div>

          <div class="form-group verification-group">
            <label for="code">验证码</label>
            <div class="verification-input">
              <div class="input-wrapper">
                <span class="input-icon">🔢</span>
                <input
                    id="code"
                    v-model="form.code"
                    type="text"
                    placeholder="请输入验证码"
                    class="clean-input"
                    required
                    maxlength="6"
                >
              </div>
              <button
                  type="button"
                  class="send-code-btn"
                  @click="sendVerificationCode"
                  :disabled="isSending || !isEmailValid"
              >
                {{ sendBtnText }}
              </button>
            </div>
            <div v-if="sendStatus" class="status-message-small" :class="sendStatusType">
              {{ sendStatus }}
            </div>
          </div>

          <div class="form-agreement">
            <label class="agreement-check">
              <input type="checkbox" v-model="agreement" required>
              <span class="checkmark"></span>
              我已阅读并同意 <a href="#" class="agreement-link">用户协议</a> 和 <a href="#" class="agreement-link">隐私政策</a>
            </label>
          </div>

          <button type="submit" class="submit-btn primary-btn" :disabled="submitting || !agreement">
            <span v-if="submitting" class="loading-spinner-small"></span>
            <span>{{ submitting ? '注册中...' : '创建账户' }}</span>
          </button>

          <div class="form-footer">
            <p>已有账户？ <router-link to="/login" class="link">立即登录</router-link></p>
          </div>
        </form>
      </div>
    </div>

    <!-- 状态消息 -->
    <div v-if="registerStatus" class="status-message" :class="registerStatusType">
      {{ registerStatus }}
    </div>
  </div>
</template>

<script>
import { userAPI } from '@/api'

export default {
  name: 'ModernRegister',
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
      registerStatusType: '',
      agreement: false,
      showPassword: false
    }
  },
  computed: {
    isEmailValid() {
      const qqEmailRegex = /^[a-zA-Z0-9._-]{3,18}@qq\.com$/i
      return qqEmailRegex.test(this.form.email)
    },
    sendBtnText() {
      if (this.countdown > 0) {
        return `${this.countdown}秒后重发`
      }
      return this.isSending ? '发送中...' : '发送验证码'
    },
    getPasswordStrength() {
      if (!this.form.password) return 'weak'
      if (this.form.password.length < 6) return 'weak'
      if (this.form.password.length < 8) return 'medium'
      return 'strong'
    },
    getPasswordStrengthText() {
      const strengthMap = {
        weak: '弱',
        medium: '中',
        strong: '强'
      }
      return strengthMap[this.getPasswordStrength]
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
    togglePasswordVisibility() {
      this.showPassword = !this.showPassword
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
        await userAPI.getMailNumber(this.form.email)
        this.sendStatus = '验证码已发送'
        this.sendStatusType = 'success'
        this.startCountdown()
      } catch (error) {
        console.error('发送验证码错误:', error)
        this.sendStatus = '验证码发送失败，请重试'
        this.sendStatusType = 'error'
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
          this.sendStatus = ''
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
      if (!this.agreement) {
        this.registerStatus = '请同意用户协议和隐私政策'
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
        this.registerStatus = '注册失败，请重试'
        this.registerStatusType = 'error'
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.modern-register {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 2rem 1rem;
  position: relative;
}

.modern-register::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><defs><pattern id="grid" width="10" height="10" patternUnits="userSpaceOnUse"><path d="M 10 0 L 0 0 0 10" fill="none" stroke="rgba(255,255,255,0.1)" stroke-width="1"/></pattern></defs><rect width="100" height="100" fill="url(%23grid)"/></svg>');
}

.register-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  max-width: 1000px;
  width: 100%;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.register-decoration {
  background: linear-gradient(135deg, rgba(155, 89, 182, 0.9), rgba(142, 68, 173, 0.9));
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 3rem;
}

.decoration-content {
  text-align: center;
}

.welcome-text h1 {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
  opacity: 0.9;
}

.welcome-text p {
  font-size: 1.2rem;
  opacity: 0.8;
  margin-bottom: 3rem;
}

.decoration-graphics {
  display: flex;
  justify-content: center;
  gap: 2rem;
}

.graphic {
  font-size: 3rem;
  opacity: 0.7;
  animation: float 3s ease-in-out infinite;
}

.graphic-1 {
  animation-delay: 0s;
}

.graphic-2 {
  animation-delay: 1s;
}

.graphic-3 {
  animation-delay: 2s;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
}

.register-form-container {
  padding: 3rem;
  background: rgba(255, 255, 255, 0.95);
}

.form-header {
  text-align: center;
  margin-bottom: 2rem;
}

.form-header h2 {
  font-size: 2rem;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 0.5rem;
}

.form-header p {
  color: #5a6c7d;
  font-size: 1.1rem;
}

.register-form {
  margin-bottom: 2rem;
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

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 1rem;
  font-size: 1.2rem;
  z-index: 1;
  color: #5a6c7d;
}

.clean-input {
  width: 100%;
  padding: 1rem 1rem 1rem 3rem;
  border: 2px solid #e3e8f0;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.9);
}

.clean-input:focus {
  outline: none;
  border-color: #9b59b6;
  box-shadow: 0 0 0 3px rgba(155, 89, 182, 0.1);
}

.clean-input.error {
  border-color: #e74c3c;
}

.password-toggle {
  position: absolute;
  right: 1rem;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 1.2rem;
  color: #5a6c7d;
  transition: color 0.3s ease;
}

.password-toggle:hover {
  color: #9b59b6;
}

.error-message {
  color: #e74c3c;
  font-size: 0.875rem;
  margin-top: 0.5rem;
  display: block;
}

.password-strength {
  margin-top: 0.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.strength-bar {
  height: 6px;
  border-radius: 3px;
  flex: 1;
  transition: all 0.3s ease;
}

.strength-bar.weak {
  background: #e74c3c;
  width: 33%;
}

.strength-bar.medium {
  background: #f39c12;
  width: 66%;
}

.strength-bar.strong {
  background: #27ae60;
  width: 100%;
}

.strength-text {
  font-size: 0.8rem;
  color: #5a6c7d;
  min-width: 20px;
}

.verification-group {
  margin-bottom: 1.5rem;
}

.verification-input {
  display: flex;
  gap: 1rem;
}

.send-code-btn {
  padding: 1rem 1.5rem;
  background: linear-gradient(135deg, #9b59b6, #8e44ad);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
  min-width: 120px;
}

.send-code-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(155, 89, 182, 0.3);
}

.send-code-btn:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.status-message-small {
  font-size: 0.8rem;
  margin-top: 0.5rem;
  padding: 0.5rem;
  border-radius: 4px;
}

.status-message-small.info {
  background: #e3f2fd;
  color: #1976d2;
  border: 1px solid #bbdefb;
}

.status-message-small.success {
  background: #e8f5e8;
  color: #2e7d32;
  border: 1px solid #c8e6c9;
}

.status-message-small.error {
  background: #ffebee;
  color: #c62828;
  border: 1px solid #ffcdd2;
}

.form-agreement {
  margin: 1.5rem 0;
}

.agreement-check {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #5a6c7d;
  font-size: 0.9rem;
  line-height: 1.4;
}

.agreement-check input {
  display: none;
}

.agreement-check .checkmark {
  width: 18px;
  height: 18px;
  border: 2px solid #bdc3c7;
  border-radius: 4px;
  margin-right: 0.5rem;
  position: relative;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.agreement-check input:checked + .checkmark {
  background: #9b59b6;
  border-color: #9b59b6;
}

.agreement-check input:checked + .checkmark::after {
  content: '✓';
  position: absolute;
  color: white;
  font-size: 12px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.agreement-link {
  color: #9b59b6;
  text-decoration: none;
  transition: color 0.3s ease;
}

.agreement-link:hover {
  color: #8e44ad;
  text-decoration: underline;
}

.submit-btn {
  width: 100%;
  padding: 1rem;
  margin-bottom: 1.5rem;
  font-size: 1.1rem;
  position: relative;
  background: linear-gradient(135deg, #9b59b6, #8e44ad);
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(155, 89, 182, 0.3);
}

.submit-btn:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.loading-spinner-small {
  width: 16px;
  height: 16px;
  border: 2px solid transparent;
  border-top: 2px solid currentColor;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-right: 0.5rem;
}

.form-footer {
  text-align: center;
}

.form-footer p {
  color: #5a6c7d;
  font-size: 0.9rem;
}

.link {
  color: #9b59b6;
  text-decoration: none;
  font-weight: 600;
  transition: color 0.3s ease;
}

.link:hover {
  color: #8e44ad;
  text-decoration: underline;
}

.status-message {
  position: fixed;
  top: 2rem;
  left: 50%;
  transform: translateX(-50%);
  padding: 1rem 2rem;
  border-radius: 8px;
  font-weight: 500;
  z-index: 1000;
  animation: slideDown 0.3s ease;
}

.status-message.info {
  background: #e3f2fd;
  color: #1976d2;
  border: 1px solid #bbdefb;
}

.status-message.success {
  background: #e8f5e8;
  color: #2e7d32;
  border: 1px solid #c8e6c9;
}

.status-message.error {
  background: #ffebee;
  color: #c62828;
  border: 1px solid #ffcdd2;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-container {
    grid-template-columns: 1fr;
    max-width: 400px;
  }

  .register-decoration {
    display: none;
  }

  .register-form-container {
    padding: 2rem 1.5rem;
  }

  .form-header h2 {
    font-size: 1.7rem;
  }

  .verification-input {
    flex-direction: column;
  }

  .send-code-btn {
    width: 100%;
  }
}
</style>