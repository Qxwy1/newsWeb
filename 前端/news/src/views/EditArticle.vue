<template>
  <div class="user-articles">
    <div class="page-header">
      <h1>我的发布</h1>
      <p>这里展示您发表的所有文章，您可以编辑或删除自己的文章</p>
    </div>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else class="articles-container">
      <div v-if="articles.length === 0" class="empty-state">
        <div class="empty-icon">📝</div>
        <h3>您还没有发布过文章</h3>
        <p>快去写第一篇文章吧！</p>
        <router-link to="/write" class="write-btn">写文章</router-link>
      </div>

      <div v-else class="articles-list">
        <div
            v-for="article in articles"
            :key="article.id"
            class="article-card"
            @click="viewArticle(article.id)"
        >
          <div class="article-header">
            <h3 class="article-title">{{ article.title }}</h3>
            <div class="article-actions" @click.stop>
              <button
                  class="like-btn"
                  :class="{ 'liked': article.isLiked }"
                  @click="toggleLike(article)"
                  :disabled="!isAuthenticated || likeLoading"
              >
                <span class="like-icon">{{ article.isLiked ? '❤️' : '🤍' }}</span>
                {{ article.like_count || 0 }}
                <span v-if="likeLoading" class="loading-dots">...</span>
              </button>
              <button @click="editArticle(article.id)" class="action-btn edit-btn">编辑</button>
              <button @click="deleteArticle(article.id)" class="action-btn delete-btn">删除</button>
            </div>
          </div>

          <div class="article-meta">
            <span class="category">{{ article.category }}</span>
            <span class="time">{{ formatTime(article.createdTime) }}</span>
            <span class="status" :class="getStatusClass(article)">{{ getStatusText(article) }}</span>
          </div>

          <div class="article-content-preview">
            {{ getSummary(article.content) }}
          </div>

          <div v-if="article.image" class="article-image-preview">
            <img :src="article.image" :alt="article.title">
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { newsAPI, likeAPI } from '@/api'
import { mapGetters } from 'vuex'

export default {
  name: 'UserArticles',
  data() {
    return {
      articles: [],
      loading: true,
      error: null,
      likeLoading: false
    }
  },
  computed: {
    ...mapGetters(['isAuthenticated', 'currentUser'])
  },
  async mounted() {
    await this.loadUserArticles()
  },
  methods: {
    async loadUserArticles() {
      try {
        this.loading = true
        console.log('开始加载用户文章...')
        const result = await newsAPI.getUserNews()
        console.log('用户文章接口响应:', result)

        if (result.code === 200) {
          this.articles = result.data.map(article => ({
            ...article,
            like_count: article.like_count || 0,
            isLiked: false
          }))
          console.log('用户文章加载成功:', this.articles)
        } else {
          this.error = result.msg || '加载失败'
          console.error('加载用户文章失败:', this.error)
        }
      } catch (error) {
        console.error('加载用户文章失败:', error)
        this.error = error.message
      } finally {
        this.loading = false
      }
    },

    async toggleLike(article) {
      if (!this.isAuthenticated) {
        alert('请先登录')
        this.$router.push('/login')
        return
      }

      this.likeLoading = true
      try {
        const likeData = {
          newsId: article.id,
          userAccount: this.currentUser.account,
          publisherAccount: article.authorAccount || this.currentUser.account
        }

        console.log('发送点赞请求:', likeData)

        const result = await likeAPI.likeOrCancel(likeData)
        if (result.code === 200) {
          // 根据后端返回的布尔值更新点赞状态
          // true = 点赞成功，false = 取消点赞成功
          const isLikedNow = result.data
          console.log('后端返回的点赞状态:', isLikedNow)

          // 更新文章点赞状态
          article.isLiked = isLikedNow

          // 更新点赞数量
          if (isLikedNow) {
            // 点赞成功，点赞数+1
            article.like_count = (article.like_count || 0) + 1
          } else {
            // 取消点赞成功，点赞数-1，但不能小于0
            article.like_count = Math.max(0, (article.like_count || 1) - 1)
          }

          console.log('点赞操作成功，当前状态:', article.isLiked ? '已点赞' : '未点赞')
        } else {
          console.error('点赞操作失败:', result.msg)
        }
      } catch (error) {
        console.error('点赞操作失败:', error)
      } finally {
        this.likeLoading = false
      }
    },

    viewArticle(id) {
      console.log('点击文章，跳转到详情页，文章ID:', id)
      this.$router.push(`/article/${id}`)
    },

    editArticle(id) {
      console.log('编辑文章，文章ID:', id)
      this.$router.push(`/edit/${id}`)
    },

    async deleteArticle(id) {
      if (!confirm('确定要删除这篇文章吗？此操作不可恢复。')) {
        return
      }

      try {
        console.log('删除文章，文章ID:', id)
        const result = await newsAPI.delete(id)
        if (result.code === 200) {
          alert('文章删除成功')
          // 重新加载文章列表
          await this.loadUserArticles()
        } else {
          alert(result.msg || '删除失败')
        }
      } catch (error) {
        console.error('删除文章失败:', error)
        alert('删除失败: ' + error.message)
      }
    },

    formatTime(time) {
      if (!time) return '未知时间'
      return new Date(time).toLocaleString('zh-CN', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    },

    getSummary(content) {
      if (!content) return ''
      return content.length > 150 ? content.substring(0, 150) + '...' : content
    },

    getStatusClass(article) {
      // 可以根据文章状态返回不同的样式类
      return 'published' // 默认都是已发布状态
    },

    getStatusText(article) {
      // 可以根据文章状态返回不同的文本
      return '已发布'
    }
  }
}
</script>

<style scoped>
.user-articles {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 1rem;
}

.page-header {
  text-align: center;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #ecf0f1;
}

.page-header h1 {
  color: #2c3e50;
  margin-bottom: 0.5rem;
  font-size: 2.2rem;
  font-weight: 600;
}

.page-header p {
  color: #7f8c8d;
  font-size: 1.1rem;
}

.loading {
  text-align: center;
  padding: 4rem 2rem;
  color: #7f8c8d;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #ecf0f1;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.empty-state h3 {
  color: #2c3e50;
  margin-bottom: 1rem;
}

.empty-state p {
  color: #7f8c8d;
  margin-bottom: 2rem;
}

.write-btn {
  display: inline-block;
  padding: 1rem 2rem;
  background: #3498db;
  color: white;
  text-decoration: none;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.write-btn:hover {
  background: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.3);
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
  transition: all 0.3s ease;
  border-left: 4px solid #3498db;
  cursor: pointer; /* 添加手型光标 */
}

.article-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 15px rgba(0,0,0,0.15);
  border-left-color: #e74c3c; /* 悬停时改变边框颜色 */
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
  line-height: 1.3;
  flex: 1;
  transition: color 0.3s ease;
}

.article-card:hover .article-title {
  color: #3498db; /* 悬停时标题变色 */
}

.article-actions {
  display: flex;
  gap: 0.5rem;
  flex-shrink: 0;
  align-items: center;
}

.like-btn {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  padding: 0.4rem 0.8rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.3rem;
  font-size: 0.8rem;
  position: relative;
}

.like-btn:hover:not(:disabled) {
  background: #e9ecef;
  transform: translateY(-1px);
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
  font-size: 0.9rem;
}

.loading-dots {
  display: inline-block;
  animation: pulse 1.5s infinite;
  margin-left: 0.1rem;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.action-btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 6px;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.edit-btn {
  background: #3498db;
  color: white;
}

.edit-btn:hover {
  background: #2980b9;
  transform: translateY(-1px);
}

.delete-btn {
  background: #e74c3c;
  color: white;
}

.delete-btn:hover {
  background: #c0392b;
  transform: translateY(-1px);
}

.article-meta {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
  align-items: center;
}

.category {
  background: #3498db;
  color: white;
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.time {
  color: #7f8c8d;
  font-size: 0.9rem;
}

.status {
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status.published {
  background: #27ae60;
  color: white;
}

.article-content-preview {
  color: #555;
  line-height: 1.6;
  margin-bottom: 1rem;
}

.article-image-preview {
  text-align: center;
}

.article-image-preview img {
  max-width: 200px;
  max-height: 150px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .article-header {
    flex-direction: column;
    gap: 0.5rem;
  }

  .article-actions {
    align-self: flex-end;
    flex-wrap: wrap;
    justify-content: flex-end;
  }

  .article-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }

  .article-card {
    padding: 1.5rem;
  }
}
</style>