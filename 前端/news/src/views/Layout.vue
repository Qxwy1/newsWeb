<template>
  <div class="layout">
    <nav class="navbar">
      <div class="nav-container">
        <div class="nav-brand">
          <h1>新闻系统</h1>
        </div>
        <div class="nav-links">
          <router-link to="/" class="nav-link" exact-active-class="active">
            <span class="nav-icon">🏠</span>首页
          </router-link>
          <a href="javascript:void(0)" class="nav-link" @click="handleWriteArticle">
            <span class="nav-icon">✏️</span>写文章
          </a>
          <a href="javascript:void(0)" class="nav-link" @click="handleMyArticles">
            <span class="nav-icon">📝</span>我的发布
          </a>
          <a href="javascript:void(0)" class="nav-link" @click="handleProfile">
            <span class="nav-icon">👤</span>个人中心
          </a>
          <a v-if="!isAuthenticated" href="javascript:void(0)" class="nav-link" @click="goToLogin">
            <span class="nav-icon">🔑</span>登录
          </a>
          <button v-else @click="handleLogout" class="logout-btn">
            <span class="nav-icon">🚪</span>退出登录
          </button>
        </div>
      </div>
    </nav>
    <main class="main-content">
      <router-view></router-view>
    </main>
  </div>
</template>

<script>
import { mapGetters, mapActions } from 'vuex'

export default {
  name: 'MainLayout',
  computed: {
    ...mapGetters(['isAuthenticated'])
  },
  methods: {
    ...mapActions(['logout']),

    handleWriteArticle() {
      if (!this.isAuthenticated) {
        this.$toast('请先登录')
        return
      }
      // 检查是否已经在写文章页面
      if (this.$route.path === '/write') {
        return
      }
      this.$router.push('/write')
    },

    handleMyArticles() {
      if (!this.isAuthenticated) {
        this.$toast('请先登录')
        return
      }
      // 检查是否已经在我的发布页面
      if (this.$route.path === '/my-articles') {
        return
      }
      this.$router.push('/my-articles')
    },

    handleProfile() {
      if (!this.isAuthenticated) {
        this.$toast('请先登录')
        return
      }
      // 检查是否已经在个人中心页面
      if (this.$route.path === '/profile') {
        return
      }
      this.$router.push('/profile')
    },

    goToLogin() {
      // 检查是否已经在登录页面
      if (this.$route.path === '/login') {
        return
      }
      this.$router.push('/login')
    },

    handleLogout() {
      this.logout()
      this.$toast('已退出登录')
      // 退出后刷新页面回到首页
      setTimeout(() => {
        window.location.reload()
      }, 1000)
    }
  }
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.navbar {
  background: linear-gradient(135deg, #2c3e50, #3498db);
  color: white;
  padding: 0;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  position: sticky;
  top: 0;
  z-index: 1000;
  border-bottom: 3px solid #e74c3c;
}

.nav-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 2rem;
  height: 70px;
}

.nav-brand h1 {
  margin: 0;
  font-size: 1.8rem;
  font-weight: bold;
  color: white;
  text-shadow: 1px 1px 2px rgba(0,0,0,0.3);
}

.nav-links {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.nav-link {
  color: white;
  text-decoration: none;
  padding: 0.75rem 1.2rem;
  border-radius: 6px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-weight: 500;
  position: relative;
  overflow: hidden;
  cursor: pointer;
}

.nav-link::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.5s;
}

.nav-link:hover::before {
  left: 100%;
}

.nav-link:hover {
  background-color: rgba(255,255,255,0.15);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.nav-link.active {
  background-color: #e74c3c;
  box-shadow: 0 2px 8px rgba(231, 76, 60, 0.4);
}

.nav-icon {
  font-size: 1.1rem;
}

.logout-btn {
  background: rgba(231, 76, 60, 0.9);
  color: white;
  border: none;
  padding: 0.75rem 1.2rem;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-weight: 500;
  font-family: inherit;
  font-size: 1rem;
}

.logout-btn:hover {
  background: #c0392b;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(192, 57, 43, 0.4);
}

.main-content {
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  padding-top: 2.5rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .nav-container {
    padding: 0 1rem;
    flex-direction: column;
    height: auto;
    padding: 1rem;
  }

  .nav-brand h1 {
    font-size: 1.5rem;
    margin-bottom: 1rem;
  }

  .nav-links {
    flex-wrap: wrap;
    justify-content: center;
    gap: 0.3rem;
  }

  .nav-link {
    padding: 0.6rem 1rem;
    font-size: 0.9rem;
  }

  .main-content {
    padding: 1rem;
    padding-top: 2rem;
  }
}
</style>