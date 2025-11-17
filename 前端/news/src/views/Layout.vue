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
          <router-link v-if="isAuthenticated" to="/write" class="nav-link" active-class="active">
            <span class="nav-icon">✏️</span>写文章
          </router-link>
          <router-link v-if="isAuthenticated" to="/my-articles" class="nav-link" active-class="active">
            <span class="nav-icon">📝</span>我的发布
          </router-link>
          <router-link v-if="isAuthenticated" to="/profile" class="nav-link" active-class="active">
            <span class="nav-icon">👤</span>个人中心
          </router-link>
          <router-link v-if="!isAuthenticated" to="/login" class="nav-link" active-class="active">
            <span class="nav-icon">🔑</span>登录
          </router-link>
          <router-link v-if="!isAuthenticated" to="/register" class="nav-link" active-class="active">
            <span class="nav-icon">📝</span>注册
          </router-link>
          <button v-if="isAuthenticated" @click="handleLogout" class="logout-btn">
            <span class="nav-icon">🚪</span>退出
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
    handleLogout() {
      if (confirm('确定要退出登录吗？')) {
        this.logout()
        this.$router.push('/login')
      }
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