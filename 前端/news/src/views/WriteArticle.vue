<template>
  <div class="write-article">
    <div class="page-header">
      <h1>写文章</h1>
      <p>分享你的见解和知识</p>
    </div>

    <form @submit.prevent="submitArticle" class="article-form">
      <div class="form-group">
        <label>文章标题:</label>
        <input
            v-model="form.title"
            type="text"
            placeholder="请输入文章标题"
            required
            maxlength="100"
        >
        <span class="char-count">{{ form.title.length }}/100</span>
      </div>

      <div class="form-row">
        <div class="form-group">
          <label>文章分类:</label>
          <select v-model="form.category" required>
            <option value="">请选择分类</option>
            <option value="科技">科技</option>
            <option value="体育">体育</option>
            <option value="娱乐">娱乐</option>
            <option value="财经">财经</option>
            <option value="生活">生活</option>
            <option value="教育">教育</option>
            <option value="健康">健康</option>
            <option value="其他">其他</option>
          </select>
        </div>

        <div class="form-group">
          <label>封面图片:</label>
          <div class="upload-area">
            <input
                type="file"
                @change="handleImageUpload"
                accept="image/*"
                ref="fileInput"
                class="file-input"
            >
            <div class="upload-placeholder" @click="$refs.fileInput.click()">
              <span v-if="!form.image">📷 点击上传封面图片</span>
              <div v-else class="image-preview">
                <img :src="form.image" alt="封面预览">
                <button type="button" @click.stop="removeImage" class="remove-btn">×</button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="form-group">
        <label>文章内容:</label>
        <textarea
            v-model="form.content"
            rows="15"
            placeholder="请输入文章内容..."
            required
            maxlength="10000"
        ></textarea>
        <span class="char-count">{{ form.content.length }}/10000</span>
      </div>

      <div class="form-actions">
        <button type="button" @click="cancel" class="cancel-btn">取消</button>
        <button type="submit" class="submit-btn" :disabled="submitting">
          {{ submitting ? '发布中...' : '发布文章' }}
        </button>
      </div>
    </form>
  </div>
</template>

<script>
import { newsAPI, uploadAPI } from '@/api'
import { mapGetters } from 'vuex'

export default {
  name: 'WriteArticle',
  data() {
    return {
      form: {
        title: '',
        content: '',
        category: '',
        image: '',
        email: ''
      },
      submitting: false
    }
  },
  computed: {
    ...mapGetters(['currentUser', 'isAuthenticated'])
  },
  mounted() {
    if (this.isAuthenticated && this.currentUser) {
      this.form.email = this.currentUser.email || this.currentUser.account
      console.log('设置用户 email:', this.form.email)
    } else {
      console.warn('用户未登录，无法获取 email')
      this.$router.push('/')
    }
  },
  methods: {
    async handleImageUpload(event) {
      const file = event.target.files[0]
      if (file) {
        if (!file.type.startsWith('image/')) {
          this.$toast('请上传图片文件')
          return
        }
        if (file.size > 5 * 1024 * 1024) {
          this.$toast('图片大小不能超过5MB')
          return
        }

        try {
          const result = await uploadAPI.uploadImage(file)
          if (result.code === 200) {
            this.form.image = result.data
            this.$toast('图片上传成功')
          }
        } catch (error) {
          this.$toast('图片上传失败')
        }
      }
    },

    removeImage() {
      this.form.image = ''
      this.$refs.fileInput.value = ''
    },

    async submitArticle() {
      if (this.submitting) return

      if (!this.form.title.trim()) {
        this.$toast('请输入文章标题')
        return
      }
      if (!this.form.category) {
        this.$toast('请选择文章分类')
        return
      }
      if (!this.form.content.trim()) {
        this.$toast('请输入文章内容')
        return
      }
      if (!this.form.email) {
        this.$toast('用户信息异常，请重新登录')
        return
      }

      this.submitting = true

      try {
        console.log('提交的数据:', this.form)

        const result = await newsAPI.create(this.form)
        if (result.code === 200) {
          this.$toast('文章发布成功！')
          this.$router.push('/')
        } else {
          this.$toast(result.msg || '发布失败')
        }
      } catch (error) {
        console.error('发布文章失败:', error)
        this.$toast('发布失败')
      } finally {
        this.submitting = false
      }
    },

    cancel() {
      if (this.form.title || this.form.content) {
        this.$router.push('/')
      } else {
        this.$router.push('/')
      }
    }
  }
}
</script>

<style scoped>
.write-article {
  max-width: 900px;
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
}

.page-header p {
  color: #7f8c8d;
  font-size: 1.1rem;
}

.article-form {
  background: white;
  padding: 2.5rem;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
}

.form-group {
  margin-bottom: 2rem;
  position: relative;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.8rem;
  font-weight: 600;
  color: #2c3e50;
  font-size: 1.1rem;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 1rem;
  border: 2px solid #ecf0f1;
  border-radius: 8px;
  font-size: 1rem;
  font-family: inherit;
  transition: border-color 0.3s ease;
  background: #fafbfc;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #3498db;
  background: white;
}

.form-group textarea {
  resize: vertical;
  min-height: 300px;
  line-height: 1.6;
}

.char-count {
  position: absolute;
  right: 0.5rem;
  bottom: -1.5rem;
  font-size: 0.8rem;
  color: #7f8c8d;
}

.upload-area {
  position: relative;
}

.file-input {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
}

.upload-placeholder {
  border: 2px dashed #bdc3c7;
  border-radius: 8px;
  padding: 2rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafbfc;
  min-height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-placeholder:hover {
  border-color: #3498db;
  background: #f0f8ff;
}

.image-preview {
  position: relative;
  display: inline-block;
}

.image-preview img {
  max-width: 200px;
  max-height: 150px;
  border-radius: 6px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.remove-btn {
  position: absolute;
  top: -8px;
  right: -8px;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  cursor: pointer;
  font-size: 16px;
  line-height: 1;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 1px solid #ecf0f1;
}

.cancel-btn {
  padding: 1rem 2rem;
  background: #95a5a6;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
  transition: background-color 0.3s;
}

.cancel-btn:hover {
  background: #7f8c8d;
}

.submit-btn {
  padding: 1rem 2.5rem;
  background: #27ae60;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 140px;
}

.submit-btn:hover:not(:disabled) {
  background: #219a52;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(39, 174, 96, 0.3);
}

.submit-btn:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
    gap: 1rem;
  }

  .article-form {
    padding: 1.5rem;
  }

  .form-actions {
    flex-direction: column;
  }

  .cancel-btn,
  .submit-btn {
    width: 100%;
  }
}
</style>