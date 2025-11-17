<template>
  <div class="article-detail">
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="article" class="article-content">
      <div class="article-header">
        <h1 class="article-title">{{ article.title }}</h1>
        <div class="article-meta">
          <div class="meta-item">
            <span class="label">分类:</span>
            <span class="category">{{ article.category }}</span>
          </div>
          <div class="meta-item">
            <span class="label">发布时间:</span>
            <span class="time">{{ formatTime(article.createdTime) }}</span>
          </div>
          <div class="meta-item">
            <span class="label">作者:</span>
            <span class="author">{{ article.author || '未知' }}</span>
          </div>
        </div>

        <!-- 点赞功能 -->
        <div class="like-section">
          <button
              class="like-btn"
              :class="{ 'liked': article.isLiked }"
              @click="toggleLike(article)"
              :disabled="!isAuthenticated || likeLoading"
          >
            <span class="like-icon">{{ article.isLiked ? '❤️' : '🤍' }}</span>
            {{ article.isLiked ? '已点赞' : '点赞' }} ({{ article.like_count || 0 }})
            <span v-if="likeLoading" class="loading-dots">...</span>
          </button>
        </div>

        <div v-if="isAuthor" class="article-actions">
          <button @click="editArticle" class="action-btn edit-btn">编辑文章</button>
          <button @click="deleteArticle" class="action-btn delete-btn">删除文章</button>
        </div>
      </div>

      <div v-if="article.image" class="article-image">
        <img :src="article.image" :alt="article.title">
      </div>

      <div class="article-body">
        <div class="content" v-html="formatContent(article.content)"></div>
      </div>

      <div class="article-footer">
        <router-link to="/" class="back-link">← 返回首页</router-link>
      </div>
    </div>

    <div v-else class="error">
      <h2>文章不存在</h2>
      <p>抱歉，您要查看的文章不存在或已被删除。</p>
      <router-link to="/" class="back-link">返回首页</router-link>
    </div>
  </div>
</template>

<script>
import { newsAPI, likeAPI } from '@/api'
import { mapGetters } from 'vuex'

export default {
  name: 'ArticleDetail',
  data() {
    return {
      article: null,
      loading: true,
      error: null,
      likeLoading: false
    }
  },
  computed: {
    ...mapGetters(['currentUser', 'isAuthenticated']),
    isAuthor() {
      // 根据您的后端逻辑调整作者判断
      // 如果后端没有返回userId，可以暂时不显示编辑删除按钮
      return false; // 暂时禁用，需要根据实际数据结构调整
    }
  },
  async mounted() {
    await this.loadArticle()
  },
  methods: {
    async loadArticle() {
      try {
        this.loading = true
        const articleId = this.$route.params.id
        console.log('开始加载文章详情，ID:', articleId)

        const result = await newsAPI.getById(articleId)
        console.log('文章详情接口响应:', result)

        if (result.code === 200 && result.data) {
          this.article = {
            ...result.data,
            like_count: result.data.like_count || 0,
            isLiked: false
          }
          console.log('文章数据加载成功:', this.article)
        } else {
          console.error('加载文章失败:', result.msg)
          this.error = result.msg || '文章加载失败'
        }
      } catch (error) {
        console.error('加载文章失败:', error)
        this.error = error.message || '网络请求失败'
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
        // 构建点赞数据 - 使用正确的字段名匹配后端实体类
        const likeData = {
          newsId: article.id,
          account: this.currentUser.account // 修正字段名：userAccount -> account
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
          alert('操作失败: ' + result.msg)
        }
      } catch (error) {
        console.error('点赞操作失败:', error)
        alert('操作失败，请重试')
      } finally {
        this.likeLoading = false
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

    formatContent(content) {
      if (!content) return ''
      // 将换行符转换为 HTML 换行
      return content.replace(/\n/g, '<br>')
    },

    editArticle() {
      this.$router.push(`/edit/${this.article.id}`)
    },

    async deleteArticle() {
      if (confirm('确定要删除这篇文章吗？此操作不可恢复。')) {
        try {
          await newsAPI.delete(this.article.id)
          alert('文章删除成功')
          this.$router.push('/')
        } catch (error) {
          alert('删除失败: ' + error.message)
        }
      }
    }
  },
  watch: {
    '$route.params.id': {
      handler: function(newId) {
        if (newId) {
          this.loadArticle()
        }
      },
      immediate: false
    }
  }
}
</script>

<style scoped>
.article-detail {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 1rem;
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

.article-content {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
  overflow: hidden;
}

.article-header {
  padding: 2.5rem 2.5rem 1.5rem;
  border-bottom: 1px solid #ecf0f1;
}

.article-title {
  color: #2c3e50;
  font-size: 2.2rem;
  line-height: 1.3;
  margin-bottom: 1.5rem;
  font-weight: 600;
}

.article-meta {
  display: flex;
  gap: 2rem;
  flex-wrap: wrap;
  margin-bottom: 1rem;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.label {
  color: #7f8c8d;
  font-weight: 500;
}

.category {
  background: #3498db;
  color: white;
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  font-size: 0.9rem;
}

.time, .author {
  color: #2c3e50;
  font-weight: 500;
}

.like-section {
  margin: 1.5rem 0;
}

.like-btn {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  padding: 0.6rem 1.2rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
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

.article-actions {
  display: flex;
  gap: 1rem;
  margin-top: 1.5rem;
}

.action-btn {
  padding: 0.6rem 1.2rem;
  border: none;
  border-radius: 6px;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.3s;
  font-weight: 500;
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

.article-image {
  padding: 0 2.5rem;
  margin: 2rem 0;
  text-align: center;
}

.article-image img {
  max-width: 100%;
  max-height: 400px;
  border-radius: 8px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.article-body {
  padding: 2rem 2.5rem;
}

.content {
  line-height: 1.8;
  color: #2c3e50;
  font-size: 1.1rem;
  white-space: pre-wrap;
}

.article-footer {
  padding: 1.5rem 2.5rem;
  border-top: 1px solid #ecf0f1;
  background: #f8f9fa;
}

.back-link {
  color: #3498db;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s;
}

.back-link:hover {
  color: #2980b9;
  text-decoration: underline;
}

.error {
  text-align: center;
  padding: 4rem 2rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
}

.error h2 {
  color: #e74c3c;
  margin-bottom: 1rem;
}

.error p {
  color: #7f8c8d;
  margin-bottom: 2rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .article-header {
    padding: 1.5rem 1.5rem 1rem;
  }

  .article-title {
    font-size: 1.8rem;
  }

  .article-meta {
    flex-direction: column;
    gap: 0.8rem;
  }

  .article-actions {
    flex-direction: column;
  }

  .article-image,
  .article-body {
    padding: 1rem 1.5rem;
  }

  .article-footer {
    padding: 1rem 1.5rem;
  }
}
</style>