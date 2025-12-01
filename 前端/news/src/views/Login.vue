<template>
  <div class="modern-login">
    <div class="login-container">
      <!-- 左侧装饰 -->
      <div class="login-decoration">
        <div class="decoration-content">
          <div class="welcome-text">
            <h1>欢迎回来</h1>
            <p>分享知识，发现精彩</p>
          </div>
          <div class="decoration-graphics">
            <div class="graphic graphic-1">📚</div>
            <div class="graphic graphic-2">✍️</div>
            <div class="graphic graphic-3">🌟</div>
          </div>
        </div>
      </div>

      <!-- 登录表单 -->
      <div class="login-form-container glass-card">
        <div class="form-header">
          <h2>登录账户</h2>
          <p>输入您的账号信息</p>
        </div>

        <form @submit.prevent="handleLogin" class="login-form">
          <div class="form-group">
            <label for="email">邮箱地址</label>
            <div class="input-wrapper">
              <span class="input-icon">📧</span>
              <input
                  id="email"
                  v-model="form.email"
                  type="email"
                  placeholder="请输入您的邮箱"
                  class="clean-input"
                  :class="{ 'error': emailError }"
                  @input="clearEmailError"
                  required
              >
            </div>
            <span v-if="emailError" class="error-message">{{ emailError }}</span>
          </div>

          <div class="form-group">
            <label for="password">密码</label>
            <div class="input-wrapper">
              <span class="input-icon">🔒</span>
              <input
                  id="password"
                  v-model="form.password"
                  :type="showPassword ? 'text' : 'password'"
                  placeholder="请输入密码"
                  class="clean-input"
                  required
              >
              <button type="button" class="password-toggle" @click="togglePasswordVisibility">
                <span>{{ showPassword ? '👁️' : '👁️‍🗨️' }}</span>
              </button>
            </div>
          </div>

          <div class="form-options">
            <label class="remember-me">
              <input type="checkbox" v-model="rememberMe">
              <span class="checkmark"></span>
              记住我
            </label>
            <a href="#" class="forgot-password">忘记密码？</a>
          </div>

          <button type="submit" class="submit-btn primary-btn" :disabled="submitting">
            <span v-if="submitting" class="loading-spinner-small"></span>
            <span>{{ submitting ? '登录中...' : '登录' }}</span>
          </button>

          <div class="form-footer">
            <p>还没有账户？ <router-link to="/register" class="link">立即注册</router-link></p>
          </div>
        </form>

        <!-- 社交登录 -->
        <div class="social-login">
          <div class="divider">
            <span>或使用其他方式登录</span>
          </div>
          <div class="social-buttons">
            <button class="social-btn wechat">
              <span>💬</span>
              <span>微信</span>
            </button>
            <button class="social-btn qq">
              <span>👤</span>
              <span>QQ</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 状态消息 -->
    <div v-if="loginStatus" class="status-message" :class="loginStatusType">
      {{ loginStatus }}
    </div>
  </div>
</template>

<script>
import { userAPI } from '@/api'

export default {
  name: 'ModernLogin',
  data() {
    return {
      form: {
        email: '',
        password: ''
      },
      submitting: false,
      emailError: '',
      loginStatus: '',
      loginStatusType: '',
      rememberMe: false,
      showPassword: false
    }
  },
  mounted() {
    // 检查是否有保存的登录信息
    const savedEmail = localStorage.getItem('rememberedEmail')
    if (savedEmail) {
      this.form.email = savedEmail
      this.rememberMe = true
    }
  },
  methods: {
    clearEmailError() {
      this.emailError = ''
    },

    togglePasswordVisibility() {
      this.showPassword = !this.showPassword
    },

    async handleLogin() {
      if (this.submitting) return

      // 基本验证
      if (!this.form.email) {
        this.emailError = '请输入邮箱'
        return
      }
      if (!this.form.password) {
        this.loginStatus = '请输入密码'
        this.loginStatusType = 'error'
        return
      }

      // 保存记住我设置
      if (this.rememberMe) {
        localStorage.setItem('rememberedEmail', this.form.email)
      } else {
        localStorage.removeItem('rememberedEmail')
      }

      this.submitting = true
      this.loginStatus = '登录中...'
      this.loginStatusType = 'info'

      try {
        console.log('发送登录请求:', this.form)
        const result = await userAPI.login(this.form.email, this.form.password)
        console.log('登录响应:', result)

        if (result.code === 200) {
          const token = result.data
          console.log('获取到的token:', token)

          if (token) {
            this.$store.dispatch('login', {
              userData: { email: this.form.email },
              token: token
            })

            this.loginStatus = '登录成功！正在跳转...'
            this.loginStatusType = 'success'

            setTimeout(() => {
              this.$router.push('/')
            }, 1000)
          } else {
            this.loginStatus = '登录成功，但未收到token'
            this.loginStatusType = 'error'
          }
        } else {
          this.loginStatus = result.msg || '登录失败'
          this.loginStatusType = 'error'
        }
      } catch (error) {
        console.error('登录错误:', error)
        this.loginStatus = '登录失败，请检查网络连接'
        this.loginStatusType = 'error'
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.modern-login {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 2rem 1rem;
  position: relative;
}

.modern-login::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><defs><pattern id="grid" width="10" height="10" patternUnits="userSpaceOnUse"><path d="M 10 0 L 0 0 0 10" fill="none" stroke="rgba(255,255,255,0.1)" stroke-width="1"/></pattern></defs><rect width="100" height="100" fill="url(%23grid)"/></svg>');
}

.login-container {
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

.login-decoration {
  background: linear-gradient(135deg, rgba(52, 152, 219, 0.9), rgba(41, 128, 185, 0.9));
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

.login-form-container {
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

.login-form {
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
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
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
  color: #3498db;
}

.error-message {
  color: #e74c3c;
  font-size: 0.875rem;
  margin-top: 0.5rem;
  display: block;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.remember-me {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #5a6c7d;
  font-size: 0.9rem;
}

.remember-me input {
  display: none;
}

.checkmark {
  width: 18px;
  height: 18px;
  border: 2px solid #bdc3c7;
  border-radius: 4px;
  margin-right: 0.5rem;
  position: relative;
  transition: all 0.3s ease;
}

.remember-me input:checked + .checkmark {
  background: #3498db;
  border-color: #3498db;
}

.remember-me input:checked + .checkmark::after {
  content: '✓';
  position: absolute;
  color: white;
  font-size: 12px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.forgot-password {
  color: #3498db;
  text-decoration: none;
  font-size: 0.9rem;
  transition: color 0.3s ease;
}

.forgot-password:hover {
  color: #2980b9;
  text-decoration: underline;
}

.submit-btn {
  width: 100%;
  padding: 1rem;
  margin-bottom: 1.5rem;
  font-size: 1.1rem;
  position: relative;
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
  color: #3498db;
  text-decoration: none;
  font-weight: 600;
  transition: color 0.3s ease;
}

.link:hover {
  color: #2980b9;
  text-decoration: underline;
}

.social-login {
  margin-top: 2rem;
}

.divider {
  position: relative;
  text-align: center;
  margin-bottom: 1.5rem;
  color: #8a9fb0;
  font-size: 0.9rem;
}

.divider::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
  background: #e3e8f0;
  z-index: 1;
}

.divider span {
  background: rgba(255, 255, 255, 0.95);
  padding: 0 1rem;
  position: relative;
  z-index: 2;
}

.social-buttons {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

.social-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  border: 2px solid #e3e8f0;
  border-radius: 8px;
  background: transparent;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.social-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.social-btn.wechat:hover {
  border-color: #07c160;
  color: #07c160;
}

.social-btn.qq:hover {
  border-color: #12b7f5;
  color: #12b7f5;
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
  .login-container {
    grid-template-columns: 1fr;
    max-width: 400px;
  }

  .login-decoration {
    display: none;
  }

  .login-form-container {
    padding: 2rem 1.5rem;
  }

  .form-header h2 {
    font-size: 1.7rem;
  }

  .social-buttons {
    flex-direction: column;
  }
}
</style>