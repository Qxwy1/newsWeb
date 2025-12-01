<template>
  <div class="home-container">
    <!-- 导航栏 -->
    <nav class="navbar">
      <div class="logo">新闻资讯平台</div>
      <div class="nav-actions">
        <button v-if="!isLogin" @click="showLoginModal = true">登录</button>
        <button v-if="!isLogin" @click="showRegisterModal = true">注册</button>
        <div v-else class="user-info">
          <span>{{ userInfo.username }}</span>
          <button @click="handleLogout">退出</button>
          <button @click="goToPublish">发布文章</button>
        </div>
      </div>
    </nav>

    <!-- 新闻列表 -->
    <div class="news-list">
      <div class="news-item" v-for="news in newsList" :key="news.id">
        <div class="news-header">
          <h3 class="news-title">{{ news.title }}</h3>
          <span class="news-category">{{ news.category }}</span>
        </div>

        <div class="news-content">
          <p>{{ news.content.substring(0, 100) }}...</p>
          <img v-if="news.image" :src="getImageUrl(news.image)" class="news-image" />
        </div>

        <div class="news-footer">
          <span class="news-author">作者: {{ news.username }}</span>
          <span class="news-time">{{ formatTime(news.createdTime) }}</span>
          <div class="news-like">
            <button
                @click="handleLike(news.id)"
                :class="{ 'liked': news.likeOrNot }"
            >
              <span class="like-icon">{{ news.likeOrNot ? '❤' : '♡' }}</span>
              <span class="like-count">{{ news.likeCount }}</span>
            </button>
          </div>
          <button class="view-detail" @click="goToDetail(news.id)">查看详情</button>
        </div>
      </div>
    </div>

    <!-- 登录模态框 -->
    <LoginModal
        v-if="showLoginModal"
        @close="showLoginModal = false"
        @loginSuccess="handleLoginSuccess"
    />

    <!-- 注册模态框 -->
    <RegisterModal
        v-if="showRegisterModal"
        @close="showRegisterModal = false"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import axios from 'axios';
import LoginModal from './components/LoginModal.vue';
import RegisterModal from './components/RegisterModal.vue';
import { useRouter } from 'vue-router';

// 状态管理
const newsList = ref([]);
const isLogin = ref(false);
const userInfo = ref({});
const showLoginModal = ref(false);
const showRegisterModal = ref(false);
const router = useRouter();

// 初始化页面
onMounted(() => {
  checkLoginStatus();
  fetchNewsList();
});

// 检查登录状态
const checkLoginStatus = () => {
  const token = localStorage.getItem('token');
  if (token) {
    isLogin.value = true;
    // 从token解析用户信息或从接口获取
    const user = JSON.parse(localStorage.getItem('userInfo') || '{}');
    userInfo.value = user;
    axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
  }
};

// 获取新闻列表
const fetchNewsList = async () => {
  try {
    let url = '/api/news';
    if (isLogin.value) {
      url += `?email=${userInfo.value.email}`;
    }
    const res = await axios.get(url);
    newsList.value = res.data.data;
  } catch (err) {
    console.error('获取新闻失败:', err);
  }
};

// 处理点赞
const handleLike = async (newsId) => {
  if (!isLogin.value) {
    showLoginModal.value = true;
    return;
  }

  try {
    const res = await axios.post('/api/like', {
      email: userInfo.value.email,
      newsId: newsId
    });

    // 更新点赞状态
    const news = newsList.value.find(item => item.id === newsId);
    if (news) {
      news.likeOrNot = !news.likeOrNot;
      news.likeCount += news.likeOrNot ? 1 : -1;
    }
  } catch (err) {
    console.error('点赞失败:', err);
  }
};

// 处理登录成功
const handleLoginSuccess = (userData) => {
  isLogin.value = true;
  userInfo.value = userData;
  localStorage.setItem('token', userData.token);
  localStorage.setItem('userInfo', JSON.stringify(userData));
  fetchNewsList(); // 重新获取带点赞状态的新闻
};

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('userInfo');
  delete axios.defaults.headers.common['Authorization'];
  isLogin.value = false;
  userInfo.value = {};
  fetchNewsList(); // 获取未登录状态的新闻
};

// 工具函数
const getImageUrl = (imagePath) => {
  // 拼接图片访问路径（对应后端application.yml配置）
  return imagePath ? `/images/${imagePath}` : '';
};

const formatTime = (timeStr) => {
  return new Date(timeStr).toLocaleString();
};

// 路由跳转
const goToDetail = (id) => {
  router.push(`/detail/${id}`);
};

const goToPublish = () => {
  router.push('/publish');
};
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;
  border-bottom: 1px solid #eee;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.nav-actions button {
  margin-left: 15px;
  padding: 8px 16px;
  border: none;
  background: #007bff;
  color: white;
  border-radius: 4px;
  cursor: pointer;
}

.nav-actions button:hover {
  background: #0056b3;
}

.user-info {
  display: flex;
  align-items: center;
}

.user-info span {
  margin-right: 15px;
}

.news-list {
  margin-top: 30px;
}

.news-item {
  padding: 20px;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 20px;
  transition: box-shadow 0.3s;
}

.news-item:hover {
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

.news-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.news-title {
  margin: 0;
  font-size: 18px;
}

.news-category {
  background: #f0f0f0;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.news-content {
  margin-bottom: 15px;
}

.news-image {
  max-width: 300px;
  margin-top: 10px;
  border-radius: 4px;
}

.news-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #666;
  font-size: 14px;
}

.news-like button {
  display: flex;
  align-items: center;
  background: transparent;
  border: none;
  color: #666;
  cursor: pointer;
}

.liked .like-icon {
  color: red;
}

.like-icon {
  margin-right: 5px;
  font-size: 16px;
}

.view-detail {
  padding: 6px 12px;
  background: #28a745;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
</style>