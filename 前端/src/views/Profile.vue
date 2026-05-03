<template>
  <div class="profile">
    <el-card>
      <h2>个人中心</h2>
      <el-form v-if="form" :model="form" label-width="80px" style="max-width:500px">
        <el-form-item label="邮箱">
          <el-input v-model="form.email" disabled />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.sex">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.introduction" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save" :loading="loading">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { getUserInfo, updateUser } from '@/api'

export default {
  name: 'Profile',
  data() {
    return { form: null, loading: false }
  },
  created() {
    this.fetchProfile()
  },
  methods: {
    async fetchProfile() {
      try {
        let email = this.$store.state.user ? this.$store.state.user.email : null
        /* store中user为null时（刷新页面后），从JWT解析email兜底 */
        if (!email) {
          const token = localStorage.getItem('token')
          if (token) {
            try {
              /* JWT使用Base64URL编码（含-和_），atob只认标准Base64，需转换 */
              const base64Url = token.split('.')[1]
              const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
              const json = decodeURIComponent(atob(base64).split('').map(c =>
                '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
              ).join(''))
              const payload = JSON.parse(json)
              email = payload.claims && payload.claims.email
            } catch { /* ignore */ }
          }
        }
        if (!email) {
          this.$message.warning('请重新登录')
          return
        }
        const res = await getUserInfo(email)
        if (res.data.code === 200) this.form = res.data.data
      } catch { this.$message.error('加载个人信息失败') }
    },
    async save() {
      this.loading = true
      try {
        const res = await updateUser(this.form)
        if (res.data.code === 200) {
          this.$message.success('保存成功')
          this.$store.dispatch('fetchUser')
        } else {
          this.$message.error(res.data.msg)
        }
      } catch { this.$message.error('保存失败') } finally {
        this.loading = false
      }
    }
  }
}
</script>
