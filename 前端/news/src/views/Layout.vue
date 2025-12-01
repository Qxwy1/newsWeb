<template>
  <div class="modern-layout">
    <!-- 现代导航栏 -->
    <nav class="modern-nav">
      <div class="nav-container">
        <div class="nav-brand">
          <div class="logo">
            <span class="logo-icon">📰</span>
            <span class="logo-text">NewsHub</span>
          </div>
        </div>

        <div class="nav-menu">
          <router-link to="/" class="nav-item" exact-active-class="active">
            <span class="nav-icon">🏠</span>
            <span class="nav-text">首页</span>
          </router-link>

          <a href="javascript:void(0)" class="nav-item" @click="handleWriteArticle">
            <span class="nav-icon">✏️</span>
            <span class="nav-text">写文章</span>
          </a>

          <a href="javascript:void(0)" class="nav-item" @click="handleMyArticles">
            <span class="nav-icon">📋</span>
            <span class="nav-text">我的发布</span>
          </a>

          <a href="javascript:void(0)" class="nav-item" @click="handleProfile">
            <span class="nav-icon">👤</span>
            <span class="nav-text">个人中心</span>
          </a>
        </div>

        <div class="nav-actions">
          <template v-if="!isAuthenticated">
            <router-link to="/login" class="auth-btn login-btn">
              <span>登录</span>
            </router-link>
            <router-link to="/register" class="auth-btn register-btn">
              <span>注册</span>
            </router-link>
          </template>
          <template v-else>
            <div class="user-info">
              <span class="user-avatar">👤</span>
              <span class="user-name">{{ currentUser?.username || '用户' }}</span>
            </div>
            <button class="logout-btn" @click="handleLogout">
              <span>退出</span>
            </button>
          </template>
        </div>
      </div>
    </nav>

    <!-- 主要内容区域 -->
    <main class="main-content">
      <router-view></router-view>
    </main>

    <!-- 浮动操作按钮 -->
    <button class="floating-action-btn" @click="scrollToTop" v-show="showScrollTop">
      <span>↑</span>
    </button>
  </div>
</template>

<script>
import { mapGetters, mapActions } from 'vuex'

export default {
  name: 'ModernLayout',
  data() {
    return {
      showScrollTop: false
    }
  },
  computed: {
    ...mapGetters(['isAuthenticated', 'currentUser'])
  },
  mounted() {
    window.addEventListener('scroll', this.handleScroll)
  },
  beforeDestroy() {
    window.removeEventListener('scroll', this.handleScroll)
  },
  methods: {
    ...mapActions(['logout']),

    handleScroll() {
      this.showScrollTop = window.pageYOffset > 300
    },

    scrollToTop() {
      window.scrollTo({
        top: 0,
        behavior: 'smooth'
      })
    },

    handleWriteArticle() {
      if (!this.isAuthenticated) {
        this.$toast('请先登录')
        this.$router.push('/login')
        return
      }
      this.$router.push('/write')
    },

    handleMyArticles() {
      if (!this.isAuthenticated) {
        this.$toast('请先登录')
        this.$router.push('/login')
        return
      }
      this.$router.push('/my-articles')
    },

    handleProfile() {
      if (!this.isAuthenticated) {
        this.$toast('请先登录')
        this.$router.push('/login')
        return
      }
      this.$router.push('/profile')
    },

    handleLogout() {
      this.logout()
      this.$toast('已退出登录')
      setTimeout(() => {
        this.$router.push('/')
      }, 1000)
    }
  }
}
</script>

<style scoped>
.modern-layout {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.modern-nav {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 2rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px;
}

.nav-brand .logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 700;
  font-size: 1.5rem;
  color: #2c3e50;
}

.logo-icon {
  font-size: 1.8rem;
}

.logo-text {
  background: linear-gradient(135deg, #3498db, #2980b9);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav-menu {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0.75rem 1.2rem;
  text-decoration: none;
  color: #5a6c7d;
  border-radius: 10px;
  transition: all 0.3s ease;
  font-weight: 500;
  position: relative;
  overflow: hidden;
}

.nav-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(52, 152, 219, 0.1), transparent);
  transition: left 0.5s;
}

.nav-item:hover::before {
  left: 100%;
}

.nav-item:hover {
  color: #3498db;
  background: rgba(52, 152, 219, 0.05);
  transform: translateY(-2px);
}

.nav-item.active {
  color: #3498db;
  background: rgba(52, 152, 219, 0.1);
  box-shadow: 0 2px 10px rgba(52, 152, 219, 0.2);
}

.nav-icon {
  font-size: 1.2rem;
}

.nav-actions {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.auth-btn {
  padding: 0.6rem 1.5rem;
  border-radius: 8px;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.login-btn {
  color: #3498db;
  border-color: #3498db;
}

.login-btn:hover {
  background: #3498db;
  color: white;
  transform: translateY(-2px);
}

.register-btn {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(52, 152, 219, 0.3);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: rgba(52, 152, 219, 0.1);
  border-radius: 20px;
  color: #3498db;
  font-weight: 500;
}

.user-avatar {
  font-size: 1.2rem;
}

.logout-btn {
  padding: 0.6rem 1.2rem;
  background: rgba(231, 76, 60, 0.1);
  color: #e74c3c;
  border: 2px solid #e74c3c;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
}

.logout-btn:hover {
  background: #e74c3c;
  color: white;
  transform: translateY(-2px);
}

.main-content {
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  min-height: calc(100vh - 70px);
}

.floating-action-btn {
  position: fixed;
  bottom: 2rem;
  right: 2rem;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
  border: none;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(52, 152, 219, 0.3);
  transition: all 0.3s ease;
  font-size: 1.2rem;
  z-index: 1000;
}

.floating-action-btn:hover {
  transform: translateY(-3px) scale(1.1);
  box-shadow: 0 6px 20px rgba(52, 152, 219, 0.4);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .nav-container {
    padding: 0 1rem;
    flex-direction: column;
    height: auto;
    padding: 1rem;
  }

  .nav-menu {
    order: 3;
    width: 100%;
    justify-content: center;
    margin: 1rem 0;
    flex-wrap: wrap;
  }

  .nav-actions {
    order: 2;
  }

  .nav-item {
    padding: 0.5rem 1rem;
    font-size: 0.9rem;
  }

  .main-content {
    padding: 1rem;
  }

  .floating-action-btn {
    bottom: 1rem;
    right: 1rem;
    width: 45px;
    height: 45px;
  }
}
</style>