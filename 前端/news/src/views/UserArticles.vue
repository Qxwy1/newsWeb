<template>
  <div class="modern-user-articles">
    <!-- 页面头部 -->
    <div class="page-header glass-card">
      <div class="header-content">
        <h1 class="page-title">我的发布</h1>
        <p class="page-subtitle">管理您创建的所有文章，编辑或删除它们</p>
        <div class="header-stats">
          <div class="stat-item">
            <span class="stat-number">{{ articles.length }}</span>
            <span class="stat-label">总文章数</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">{{ totalLikes }}</span>
            <span class="stat-label">总获赞</span>
          </div>
        </div>
      </div>
      <button class="create-btn primary-btn" @click="goToWrite">
        <span class="btn-icon">✏️</span>
        <span>写新文章</span>
      </button>
    </div>

    <!-- 内容区域 -->
    <div class="content-area">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>正在加载您的文章...</p>
      </div>

      <!-- 空状态 -->
      <div v-else-if="articles.length === 0" class="empty-state glass-card">
        <div class="empty-illustration">
          <span class="empty-icon">📝</span>
        </div>
        <h3>还没有发布过文章</h3>
        <p>开始创作您的第一篇精彩内容吧！</p>
        <button class="primary-btn" @click="goToWrite">
          <span>开始创作</span>
        </button>
      </div>

      <!-- 文章列表 -->
      <div v-else class="articles-container">
        <div class="articles-grid">
          <article
              v-for="article in articles"
              :key="article.id"
              class="article-card glass-card fade-in-up"
              @click="viewArticle(article.id)"
          >
            <div class="article-image" v-if="article.image">

            </div>

            <div class="article-content">
              <div class="article-header">
                <div class="article-meta">
                  <span class="category-tag">{{ article.category || '未分类' }}</span>
                  <span class="publish-date">{{ formatTime(article.createdTime) }}</span>
                </div>
                <h3 class="article-title">{{ article.title }}</h3>
                <p class="article-excerpt">{{ getSummary(article.content) }}</p>
              </div>

              <div class="article-footer">
                <div class="article-stats">
                  <div class="stat">
                    <span class="stat-icon">❤️</span>
                    <span class="stat-count">{{ article.likeCount || 0 }}</span>
                  </div>
                  <div class="stat">
                    <span class="stat-icon">👁️</span>
                    <span class="stat-count">{{ article.viewCount || 0 }}</span>
                  </div>
                </div>

                <div class="article-actions">
                  <button
                      class="action-btn edit-btn"
                      @click.stop="editArticle(article.id)"
                      title="编辑文章"
                  >
                    <span>✏️</span>
                  </button>
                  <button
                      class="action-btn delete-btn"
                      @click.stop="deleteArticle(article.id)"
                      title="删除文章"
                  >
                    <span>🗑️</span>
                  </button>
                </div>
              </div>
            </div>
          </article>
        </div>
      </div>
    </div>

    <!-- 删除确认弹窗 -->
    <div v-if="showDeleteConfirm" class="modal-overlay">
      <div class="confirm-modal glass-card">
        <div class="modal-header">
          <h3>确认删除</h3>
        </div>
        <div class="modal-body">
          <p>确定要删除文章 "{{ deleteArticleTitle }}" 吗？此操作不可撤销。</p>
        </div>
        <div class="modal-actions">
          <button class="secondary-btn" @click="cancelDelete">取消</button>
          <button class="danger-btn" @click="confirmDelete">确认删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { newsAPI, likeAPI } from '@/api'
import { mapGetters } from 'vuex'

export default {
  name: 'ModernUserArticles',
  data() {
    return {
      articles: [],
      loading: true,
      likeLoading: false,
      showDeleteConfirm: false,
      deleteArticleId: null,
      deleteArticleTitle: ''
    }
  },
  computed: {
    ...mapGetters(['isAuthenticated', 'currentUser']),
    totalLikes() {
      return this.articles.reduce((total, article) => total + (article.likeCount || 0), 0)
    }
  },
  async mounted() {
    if (!this.isAuthenticated) {
      this.$toast('请先登录')
      this.$router.push('/login')
      return
    }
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
            likeCount: article.likeCount || 0,
            likeOrNot: article.likeOrNot || false
          }))
          console.log('用户文章加载成功:', this.articles)
        } else {
          console.error('加载用户文章失败:', result.msg)
          this.$toast(result.msg || '加载失败')
        }
      } catch (error) {
        console.error('加载用户文章失败:', error)
        this.$toast('加载失败，请重试')
      } finally {
        this.loading = false
      }
    },

    viewArticle(id) {
      this.$router.push(`/article/${id}`)
    },

    editArticle(id) {
      this.$router.push(`/edit/${id}`)
    },

    deleteArticle(id) {
      const article = this.articles.find(a => a.id === id)
      if (article) {
        this.deleteArticleId = id
        this.deleteArticleTitle = article.title
        this.showDeleteConfirm = true
      }
    },

    async confirmDelete() {
      try {
        const result = await newsAPI.delete(this.deleteArticleId)
        if (result.code === 200) {
          this.$toast('文章删除成功')
          this.articles = this.articles.filter(a => a.id !== this.deleteArticleId)
        } else {
          this.$toast(result.msg || '删除失败')
        }
      } catch (error) {
        console.error('删除文章失败:', error)
        this.$toast('删除失败')
      } finally {
        this.showDeleteConfirm = false
        this.deleteArticleId = null
        this.deleteArticleTitle = ''
      }
    },

    cancelDelete() {
      this.showDeleteConfirm = false
      this.deleteArticleId = null
      this.deleteArticleTitle = ''
    },

    goToWrite() {
      if (!this.isAuthenticated) {
        this.$toast('请先登录')
        this.$router.push('/login')
        return
      }
      this.$router.push('/write')
    },

    formatTime(time) {
      if (!time) return '未知时间'
      return new Date(time).toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
      })
    },

    getSummary(content) {
      if (!content) return '暂无内容'
      return content.length > 100 ? content.substring(0, 100) + '...' : content
    }
  }
}
</script>

<style scoped>
.modern-user-articles {
  min-height: 100vh;
  padding: 2rem 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 2.5rem;
  margin-bottom: 2rem;
  background: linear-gradient(135deg, rgba(255,255,255,0.95), rgba(248,250,252,0.95));
}

.header-content h1 {
  font-size: 2.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #2c3e50, #3498db);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 0.5rem;
}

.page-subtitle {
  color: #5a6c7d;
  font-size: 1.1rem;
  margin-bottom: 1.5rem;
}

.header-stats {
  display: flex;
  gap: 2rem;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 2rem;
  font-weight: 700;
  color: #3498db;
}

.stat-label {
  font-size: 0.9rem;
  color: #8a9fb0;
}

.create-btn {
  padding: 1rem 2rem;
  font-size: 1.1rem;
}

.btn-icon {
  font-size: 1.2rem;
}

.content-area {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}

.loading-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #5a6c7d;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #e3e8f0;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  margin: 2rem 0;
}

.empty-illustration {
  margin-bottom: 1.5rem;
}

.empty-icon {
  font-size: 4rem;
  opacity: 0.7;
}

.empty-state h3 {
  color: #2c3e50;
  margin-bottom: 1rem;
  font-size: 1.5rem;
}

.empty-state p {
  color: #5a6c7d;
  margin-bottom: 2rem;
  font-size: 1.1rem;
}

.articles-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 2rem;
}

.article-card {
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
}

.article-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.article-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.article-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.article-card:hover .article-image img {
  transform: scale(1.05);
}

.article-content {
  padding: 1.5rem;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.category-tag {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
  padding: 0.3rem 0.8rem;
  border-radius: 15px;
  font-size: 0.8rem;
  font-weight: 500;
}

.publish-date {
  color: #8a9fb0;
  font-size: 0.9rem;
}

.article-title {
  font-size: 1.3rem;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 1rem;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-excerpt {
  color: #5a6c7d;
  line-height: 1.6;
  margin-bottom: 1.5rem;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.article-stats {
  display: flex;
  gap: 1rem;
}

.stat {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  color: #8a9fb0;
  font-size: 0.9rem;
}

.article-actions {
  display: flex;
  gap: 0.5rem;
}

.action-btn {
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.1rem;
}

.edit-btn {
  background: rgba(52, 152, 219, 0.1);
  color: #3498db;
}

.edit-btn:hover {
  background: #3498db;
  color: white;
  transform: scale(1.1);
}

.delete-btn {
  background: rgba(231, 76, 60, 0.1);
  color: #e74c3c;
}

.delete-btn:hover {
  background: #e74c3c;
  color: white;
  transform: scale(1.1);
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
}

.confirm-modal {
  max-width: 400px;
  width: 100%;
  padding: 2rem;
  text-align: center;
}

.modal-header h3 {
  color: #2c3e50;
  margin-bottom: 1rem;
  font-size: 1.3rem;
}

.modal-body p {
  color: #5a6c7d;
  line-height: 1.6;
  margin-bottom: 2rem;
}

.modal-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
}

.danger-btn {
  background: linear-gradient(135deg, #e74c3c, #c0392b);
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.danger-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(231, 76, 60, 0.3);
}

/* 动画 */
@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.fade-in-up {
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    text-align: center;
    gap: 1.5rem;
    padding: 2rem 1.5rem;
  }

  .header-stats {
    justify-content: center;
  }

  .articles-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }

  .article-content {
    padding: 1.25rem;
  }

  .modal-actions {
    flex-direction: column;
  }

  .danger-btn, .secondary-btn {
    width: 100%;
  }
}
</style>