<template>
  <div class="layout">
    <el-header class="header">
      <router-link to="/" class="logo">新闻网站</router-link>
      <div class="nav">
        <router-link to="/">首页</router-link>
        <router-link to="/write">写文章</router-link>
        <router-link to="/my-articles">我的文章</router-link>
        <!-- 私信入口，显示未读消息+好友申请角标 -->
        <router-link to="/chat" class="chat-nav">
          私信
          <el-badge :value="totalBadge" :hidden="totalBadge === 0" class="nav-badge" />
        </router-link>
        <router-link to="/profile">个人中心</router-link>
        <a href="#" @click.prevent="logout">退出</a>
      </div>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
  </div>
</template>

<script>
export default {
  name: 'Layout',
  computed: {
    totalBadge() {
      return this.$store.state.totalUnread + this.$store.state.pendingRequestCount
    }
  },
  created() {
    /* 登录后拉取角标数据 */
    if (this.$store.state.token) {
      this.$store.dispatch('fetchBadgeCounts')
    }
  },
  methods: {
    logout() {
      this.$store.dispatch('logout')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #409eff;
  padding: 0 40px;
  height: 56px;
}
.logo {
  color: #fff;
  font-size: 20px;
  font-weight: bold;
  text-decoration: none;
}
.nav a {
  color: #e8f4ff;
  margin-left: 24px;
  text-decoration: none;
  font-size: 14px;
}
.nav a:hover {
  color: #fff;
}
.chat-nav {
  display: inline-flex;
  align-items: center;
}
.nav-badge {
  margin-left: 4px;
}
/* 覆盖element badge在导航中的样式 */
.nav-badge >>> .el-badge__content {
  border: none;
}
.main {
  max-width: 960px;
  margin: 20px auto;
  padding: 0 20px;
}
</style>
