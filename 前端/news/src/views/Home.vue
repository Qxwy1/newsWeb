<template>
  <div class="home">
    <h1>新闻文章</h1>
    <div class="articles-list">
      <div
          v-for="article in articles"
          :key="article.id"
          class="article-card"
      >
        <div class="article-header">
          <h3 class="article-title" @click="viewArticle(article.id)">{{ article.title }}</h3>
          <span class="article-category">{{ article.category }}</span>
        </div>
        <div class="article-meta">
          <span>作者: {{ article.username || article.author || '未知' }}</span>
          <span>发布时间: {{ formatTime(article.createdTime) }}</span>
          <span>点赞: {{ article.likeCount || 0 }}</span>
        </div>
        <p class="article-summary" @click="viewArticle(article.id)">{{ getSummary(article.content) }}</p>

        <!-- 点赞按钮 -->
        <div class="article-actions" @click.stop>
          <button
              class="like-btn"
              :class="{ 'liked': article.likeOrNot }"
              @click="toggleLike(article)"
              :disabled="!isAuthenticated || likeLoading"
          >
            <span class="like-icon">{{ article.likeOrNot ? '❤️' : '🤍' }}</span>
            {{ article.likeOrNot ? '已点赞' : '点赞' }} ({{ article.likeCount || 0 }})
            <span v-if="likeLoading" class="loading-dots">...</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { newsAPI, likeAPI } from '@/api'
import { mapGetters } from 'vuex'

export default {
  name: 'HomePage',
  data() {
    return {
      articles: [],
      likeLoading: false
    }
  },
  computed: {
    ...mapGetters(['isAuthenticated', 'currentUser'])
  },
  async mounted() {
    await this.loadArticles()
  },
  methods: {
    async loadArticles() {
      try {
        // 如果用户已登录，传递 email 参数；如果未登录，不传递参数
        const email = this.isAuthenticated ? (this.currentUser.email || this.currentUser.account) : ''
        console.log('获取文章列表，用户邮箱:', email)

        const result = await newsAPI.getAll(email)
        console.log('文章列表响应:', result)

        if (result.code === 200) {
          this.articles = result.data.map(article => ({
            ...article,
            likeCount: article.likeCount || 0, // 修改为 likeCount
            // 使用后端返回的 likeOrNot 字段
            likeOrNot: article.likeOrNot || false
          }))
          console.log('文章数据:', this.articles)
        } else {
          console.error('加载文章失败:', result.msg)
        }
      } catch (error) {
        console.error('加载文章失败:', error)
      }
    },

    async toggleLike(article) {
      if (!this.isAuthenticated) {
        this.$toast('请先登录')
        return
      }

      this.likeLoading = true
      try {
        const likeData = {
          newsId: article.id,
          email: this.currentUser.email || this.currentUser.account
        }

        console.log('发送点赞请求:', likeData)

        const result = await likeAPI.likeOrCancel(likeData)
        if (result.code === 200) {
          const operationResult = result.data
          console.log('后端返回的操作结果:', operationResult)

          // 根据后端返回的布尔值显示相应提示
          // true: 取消点赞, false: 点赞成功
          if (operationResult) {
            this.$toast('取消点赞成功')
          } else {
            this.$toast('点赞成功')
          }

          // 重新加载文章列表，刷新点赞数和点赞状态
          await this.loadArticles()
        } else {
          console.error('点赞操作失败:', result.msg)
          this.$toast('操作失败: ' + result.msg)
        }
      } catch (error) {
        console.error('点赞操作失败:', error)
        this.$toast('操作失败，请重试')
      } finally {
        this.likeLoading = false
      }
    },

    viewArticle(id) {
      console.log('点击文章，跳转到详情页，文章ID:', id)
      this.$router.push(`/article/${id}`)
    },

    formatTime(time) {
      if (!time) return '未知时间'
      return new Date(time).toLocaleString()
    },

    getSummary(content) {
      if (!content) return ''
      return content.length > 100 ? content.substring(0, 100) + '...' : content
    }
  }
}
</script>

<style scoped>
.home {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 1rem;
}

.home h1 {
  text-align: center;
  color: #2c3e50;
  margin-bottom: 2rem;
  font-size: 2.5rem;
  font-weight: 300;
  border-bottom: 2px solid #3498db;
  padding-bottom: 1rem;
}

.articles-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.article-card {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 4px solid #3498db;
  position: relative;
  overflow: hidden;
}

.article-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(52, 152, 219, 0.05) 0%, rgba(231, 76, 60, 0.05) 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.article-card:hover::before {
  opacity: 1;
}

.article-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.15);
  border-left-color: #e74c3c;
}

.article-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
  gap: 1rem;
}

.article-title {
  margin: 0;
  color: #2c3e50;
  font-size: 1.4rem;
  font-weight: 600;
  line-height: 1.4;
  flex: 1;
}

.article-category {
  background: #3498db;
  color: white;
  padding: 0.4rem 0.8rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
  white-space: nowrap;
}

.article-meta {
  display: flex;
  gap: 1.5rem;
  color: #7f8c8d;
  font-size: 0.9rem;
  margin-bottom: 1rem;
  padding: 0.5rem 0;
  border-bottom: 1px solid #ecf0f1;
}

.article-meta span {
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.article-summary {
  color: #555;
  line-height: 1.6;
  font-size: 1rem;
  margin: 0;
}

.article-actions {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #ecf0f1;
  display: flex;
  justify-content: flex-end;
}

.like-btn {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.9rem;
  position: relative;
}

.like-btn:hover:not(:disabled) {
  background: #e9ecef;
  transform: translateY(-2px);
}

.like-btn.liked {
  background: #ffe6e6;
  border-color: #ff6b6b;
  color: #ff6b6b;
}

.like-btn:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.like-icon {
  font-size: 1.1rem;
}

.loading-dots {
  display: inline-block;
  animation: pulse 1.5s infinite;
  margin-left: 0.25rem;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 空状态样式 */
.articles-list:empty::after {
  content: '暂无文章';
  text-align: center;
  color: #7f8c8d;
  font-size: 1.2rem;
  padding: 3rem;
  display: block;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .home h1 {
    font-size: 2rem;
    margin-bottom: 1.5rem;
  }

  .article-card {
    padding: 1.5rem;
  }

  .article-header {
    flex-direction: column;
    gap: 0.5rem;
  }

  .article-title {
    font-size: 1.2rem;
  }

  .article-meta {
    flex-direction: column;
    gap: 0.5rem;
  }

  .like-btn {
    padding: 0.4rem 0.8rem;
    font-size: 0.8rem;
  }
}
</style>