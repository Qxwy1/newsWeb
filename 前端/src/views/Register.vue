<template>
  <div class="register-box">
    <h2>注册</h2>
    <el-form ref="form" :model="form" :rules="rules">
      <el-form-item prop="email">
        <el-input v-model="form.email" placeholder="邮箱" />
      </el-form-item>
      <el-form-item prop="username">
        <el-input v-model="form.username" placeholder="用户名" />
      </el-form-item>
      <el-form-item prop="password">
        <el-input v-model="form.password" type="password" placeholder="密码" show-password />
      </el-form-item>
      <el-form-item>
        <el-row :gutter="12">
          <el-col :span="14">
            <el-input v-model="form.code" placeholder="验证码" />
          </el-col>
          <el-col :span="10">
            <el-button @click="sendCode" :disabled="countdown > 0" style="width:100%">
              {{ countdown > 0 ? countdown + 's' : '获取验证码' }}
            </el-button>
          </el-col>
        </el-row>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleRegister" :loading="loading" style="width:100%">
          注册
        </el-button>
      </el-form-item>
    </el-form>
    <p class="tip">已有账号？<router-link to="/login">去登录</router-link></p>
  </div>
</template>

<script>
import { registry, getMailNumber } from '@/api'

export default {
  name: 'Register',
  data() {
    return {
      form: { email: '', username: '', password: '', code: '' },
      loading: false,
      countdown: 0,
      rules: {
        email: [{ required: true, message: '请输入邮箱' }],
        username: [{ required: true, message: '请输入用户名' }],
        password: [{ required: true, message: '请输入密码' }]
      }
    }
  },
  methods: {
    async sendCode() {
      if (!this.form.email) return this.$message.warning('请先输入邮箱')
      try {
        await getMailNumber(this.form.email)
        this.$message.success('验证码已发送')
        this.countdown = 60
        const timer = setInterval(() => {
          this.countdown--
          if (this.countdown <= 0) clearInterval(timer)
        }, 1000)
      } catch {
        this.$message.error('发送失败')
      }
    },
    async handleRegister() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const res = await registry(this.form)
          if (res.data.code === 200) {
            this.$message.success('注册成功')
            this.$router.push('/login')
          } else {
            this.$message.error(res.data.msg)
          }
        } catch {
          this.$message.error('注册失败')
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style scoped>
.register-box {
  width: 400px;
  margin: 80px auto;
  padding: 30px;
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 2px 12px rgba(0,0,0,.1);
}
h2 { text-align: center; margin-bottom: 24px; }
.tip { text-align: center; font-size: 13px; color: #999; }
</style>
