<template>
  <div class="login-box">
    <h2>登录</h2>
    <el-form ref="form" :model="form" :rules="rules">
      <el-form-item prop="email">
        <el-input v-model="form.email" placeholder="邮箱" />
      </el-form-item>
      <el-form-item prop="password">
        <el-input v-model="form.password" type="password" placeholder="密码" show-password />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleLogin" :loading="loading" style="width:100%">
          登录
        </el-button>
      </el-form-item>
    </el-form>
    <p class="tip">还没有账号？<router-link to="/register">立即注册</router-link></p>
  </div>
</template>

<script>
import { login } from '@/api'

export default {
  name: 'Login',
  data() {
    return {
      form: { email: '', password: '' },
      loading: false,
      rules: {
        email: [{ required: true, message: '请输入邮箱' }],
        password: [{ required: true, message: '请输入密码' }]
      }
    }
  },
  methods: {
    async handleLogin() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const res = await login(this.form.email, this.form.password)
          if (res.data.code === 200) {
            this.$store.commit('SET_TOKEN', res.data.data)
            await this.$store.dispatch('fetchUser')
            this.$router.push('/')
          } else {
            this.$message.error(res.data.msg)
          }
        } catch {
          this.$message.error('登录失败')
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style scoped>
.login-box {
  width: 380px;
  margin: 100px auto;
  padding: 30px;
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 2px 12px rgba(0,0,0,.1);
}
h2 { text-align: center; margin-bottom: 24px; }
.tip { text-align: center; font-size: 13px; color: #999; }
</style>
