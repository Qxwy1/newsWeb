<template>
  <div class="login-container">
    <div class="login-form">
      <h2>登录</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>邮箱:</label>
          <input
              v-model="form.email"
              type="email"
              placeholder="请输入邮箱"
              required
              :class="{ 'error': emailError }"
              @input="clearEmailError"
          >
          <span v-if="emailError" class="error-text">{{ emailError }}</span>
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
        <button type="submit" class="submit-btn" :disabled="submitting">
          {{ submitting ? '登录中...' : '登录' }}
        </button>
        <div v-if="loginStatus" class="status-message" :class="loginStatusType">
          {{ loginStatus }}
        </div>
      </form>
      <p class="register-link">
        没有账号？<router-link to="/register">立即注册</router-link>
      </p>
    </div>
  </div>
</template>

<script>
import { userAPI } from '@/api'

export default {
  name: 'LoginPage',
  data() {
    return {
      form: {
        email: '',
        password: ''
      },
      submitting: false,
      emailError: '',
      loginStatus: '',
      loginStatusType: ''
    }
  },
  methods: {
    clearEmailError() {
      if (this.emailError) {
        this.emailError = ''
      }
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

      this.submitting = true
      this.loginStatus = '登录中...'
      this.loginStatusType = 'info'

      try {
        console.log('发送登录请求:', this.form)
        const result = await userAPI.login(this.form.email, this.form.password)
        console.log('完整的登录响应:', result)

        if (result.code === 200) {
          // 注意：后端直接返回 token 字符串，不是对象
          const token = result.data
          console.log('获取到的token:', token)

          if (token) {
            // 存储用户信息和 token
            this.$store.dispatch('login', {
              userData: { email: this.form.email },
              token: token
            })

            // 验证 token 是否存储成功
            console.log('存储后的token:', localStorage.getItem('token'))
            console.log('Vuex中的token:', this.$store.state.token)

            this.loginStatus = '登录成功，正在跳转...'
            this.loginStatusType = 'success'

            setTimeout(() => {
              this.$router.push('/')
            }, 1000)
          } else {
            console.error('登录成功，但未收到token')
            this.loginStatus = '登录成功，但未收到token'
            this.loginStatusType = 'error'
          }
        } else {
          this.loginStatus = result.msg || '登录失败'
          this.loginStatusType = 'error'
        }
      } catch (error) {
        console.error('完整错误:', error)
        if (error.response) {
          this.loginStatus = `登录失败: ${error.response.data?.msg || error.message}`
        } else {
          this.loginStatus = '登录失败: ' + error.message
        }
        this.loginStatusType = 'error'
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 2rem;
}

.login-form {
  background: white;
  padding: 3rem;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
  width: 100%;
  max-width: 400px;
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

.login-form h2 {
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

.submit-btn {
  width: 100%;
  padding: 1rem;
  background: #3498db;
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
  background: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(52, 152, 219, 0.3);
}

.submit-btn:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.status-message {
  margin-top: 0.5rem;
  padding: 0.75rem;
  border-radius: 8px;
  font-size: 0.9rem;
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

.register-link {
  text-align: center;
  margin-top: 2rem;
  color: #7f8c8d;
}

.register-link a {
  color: #3498db;
  text-decoration: none;
  font-weight: 500;
}

.register-link a:hover {
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-container {
    padding: 1rem;
  }

  .login-form {
    padding: 2rem;
  }

  .login-form h2 {
    font-size: 1.5rem;
  }
}
</style>