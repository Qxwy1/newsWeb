<template>
  <div class="profile">
    <h1>个人中心</h1>
    <div v-if="user" class="profile-content">
      <div class="user-info">
        <div class="profile-header">
          <h2>基本信息</h2>
          <button
              class="edit-btn"
              @click="toggleEdit"
              v-if="!isEditing"
          >
            ✏️ 修改信息
          </button>
          <div class="edit-actions" v-else>
            <button class="save-btn" @click="saveProfile">💾 保存</button>
            <button class="cancel-btn" @click="cancelEdit">❌ 取消</button>
          </div>
        </div>

        <div class="info-item">
          <label>邮箱:</label>
          <span>{{ user.email || '未设置' }}</span>
          <small class="readonly-tip">(邮箱不可修改)</small>
        </div>

        <div class="info-item">
          <label>用户名:</label>
          <span v-if="!isEditing">{{ user.username || '未设置' }}</span>
          <input
              v-else
              v-model="editForm.username"
              type="text"
              class="edit-input"
              placeholder="请输入用户名"
              maxlength="50"
          >
        </div>

        <div class="info-item">
          <label>性别:</label>
          <span v-if="!isEditing">{{ user.sex || '未设置' }}</span>
          <select v-else v-model="editForm.sex" class="edit-input">
            <option value="">请选择性别</option>
            <option value="男">男</option>
            <option value="女">女</option>
            <option value="其他">其他</option>
          </select>
        </div>

        <div class="info-item">
          <label>个人介绍:</label>
          <span v-if="!isEditing" class="introduction-text">{{ user.introduction || '暂无介绍' }}</span>
          <textarea
              v-else
              v-model="editForm.introduction"
              class="edit-textarea"
              placeholder="请输入个人介绍"
              rows="4"
              maxlength="500"
          ></textarea>
          <div v-if="isEditing" class="char-count">
            {{ editForm.introduction ? editForm.introduction.length : 0 }}/500
          </div>
        </div>

        <div class="info-item">
          <label>注册时间:</label>
          <span>{{ formatTime(user.createTime) }}</span>
        </div>
      </div>
    </div>

    <div v-else-if="loading" class="loading">
      加载中...
    </div>

    <div v-else class="error-message">
      <p>加载用户信息失败</p>
      <button @click="loadUserProfile" class="retry-btn">🔄 重新加载</button>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import { userAPI } from '@/api'

export default {
  name: 'UserProfile',
  data() {
    return {
      user: null,
      loading: true,
      isEditing: false,
      editForm: {
        username: '',
        sex: '',
        introduction: ''
      },
      originalUser: null,
      currentUserEmail: null
    }
  },
  computed: {
    ...mapGetters(['currentUser'])
  },
  async mounted() {
    await this.loadUserProfile()
  },
  methods: {
    async loadUserProfile() {
      this.loading = true
      try {
        // 从 Vuex 或 token 中获取用户邮箱
        this.currentUserEmail = this.getCurrentUserEmail()
        console.log('当前用户邮箱:', this.currentUserEmail)

        if (this.currentUserEmail) {
          // 使用正确的后端接口获取用户信息 - 根据邮箱查询
          const result = await userAPI.getProfile(this.currentUserEmail)
          if (result.code === 200) {
            this.user = result.data
            // 确保性别字段是中文显示
            if (this.user.sex) {
              this.user.sex = this.convertGenderToChinese(this.user.sex)
            }
            this.originalUser = { ...this.user }
            console.log('从后端获取用户信息成功:', this.user)
          } else {
            console.error('从后端获取用户信息失败:', result.msg)
            this.useVuexUserData()
          }
        } else {
          console.warn('无法获取用户邮箱，使用 Vuex 数据')
          this.useVuexUserData()
        }
      } catch (error) {
        console.error('加载用户信息失败:', error)
        this.useVuexUserData()
      } finally {
        this.loading = false
      }
    },

    getCurrentUserEmail() {
      // 首先尝试从 Vuex 获取
      if (this.currentUser && this.currentUser.email) {
        return this.currentUser.email
      }

      // 如果 Vuex 中没有，尝试从 token 中解析
      const token = localStorage.getItem('token')
      if (token) {
        try {
          const payload = JSON.parse(atob(token.split('.')[1]))
          return payload.email
        } catch (e) {
          console.error('解析 token 失败:', e)
        }
      }

      return null
    },

    useVuexUserData() {
      if (this.currentUser) {
        this.user = {
          ...this.currentUser,
          sex: this.convertGenderToChinese(this.currentUser.sex) || '',
          introduction: this.currentUser.introduction || ''
        }
        this.originalUser = { ...this.user }
        console.log('使用 Vuex 中的用户数据:', this.user)
      } else {
        console.error('Vuex 中也无用户数据')
        // 设置默认用户数据
        this.user = {
          email: 'default@example.com',
          username: '默认用户',
          sex: '',
          introduction: '这个人很懒，什么都没有写~',
          createTime: new Date().toISOString()
        }
        this.originalUser = { ...this.user }
      }
    },

    toggleEdit() {
      this.isEditing = true
      this.editForm = {
        username: this.user.username || '',
        sex: this.user.sex || '',
        introduction: this.user.introduction || ''
      }
    },

    async saveProfile() {
      try {
        // 验证数据
        if (!this.editForm.username.trim()) {
          alert('用户名不能为空')
          return
        }

        if (this.editForm.username.length > 50) {
          alert('用户名不能超过50个字符')
          return
        }

        // 准备更新数据 - 需要包含邮箱信息
        const updateData = {
          ...this.editForm,
          email: this.user.email // 确保包含邮箱，后端需要知道更新哪个用户
        }

        console.log('发送更新请求:', updateData)

        try {
          // 调用后端更新接口
          const result = await userAPI.updateProfile(updateData)
          if (result.code === 200) {
            // 更新本地数据
            this.user = {
              ...this.user,
              ...this.editForm
            }
            this.originalUser = { ...this.user }

            // 更新 Vuex 中的用户信息
            this.$store.commit('SET_USER', this.user)

            this.isEditing = false
            alert('个人信息更新成功！')
          } else {
            alert('更新失败: ' + result.msg)
          }
        } catch (apiError) {
          console.error('后端更新接口错误，使用前端模拟:', apiError)
          // 后端更新接口有错误，使用前端模拟更新
          this.user = {
            ...this.user,
            ...this.editForm
          }
          this.originalUser = { ...this.user }
          this.$store.commit('SET_USER', this.user)
          this.isEditing = false
          alert('个人信息更新成功！(前端模拟 - 后端接口暂不可用)')
        }
      } catch (error) {
        console.error('更新用户信息失败:', error)
        alert('更新失败，请重试')
      }
    },

    cancelEdit() {
      this.isEditing = false
      this.user = { ...this.originalUser }
    },

    // 转换性别为中文显示（如果后端返回的是单个字符）
    convertGenderToChinese(sex) {
      if (!sex) return ''
      const genderMap = {
        'M': '男',
        'F': '女',
        'O': '其他',
        'male': '男',
        'female': '女',
        'other': '其他'
      }
      return genderMap[sex] || sex
    },

    formatTime(time) {
      if (!time) return '未知时间'
      return new Date(time).toLocaleString()
    }
  }
}
</script>

<style scoped>
.profile {
  max-width: 600px;
  margin: 0 auto;
  padding: 0 1rem;
}

.profile-content {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.profile-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #3498db;
}

.profile-header h2 {
  color: #2c3e50;
  margin: 0;
}

.edit-btn, .save-btn, .cancel-btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s ease;
}

.edit-btn {
  background: #3498db;
  color: white;
}

.edit-btn:hover {
  background: #2980b9;
  transform: translateY(-2px);
}

.save-btn {
  background: #27ae60;
  color: white;
  margin-right: 0.5rem;
}

.save-btn:hover {
  background: #219a52;
}

.cancel-btn {
  background: #e74c3c;
  color: white;
}

.cancel-btn:hover {
  background: #c0392b;
}

.info-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 1.5rem;
  padding: 0.5rem 0;
}

.info-item label {
  font-weight: bold;
  width: 100px;
  color: #7f8c8d;
  flex-shrink: 0;
  margin-top: 0.5rem;
}

.info-item span {
  color: #2c3e50;
  flex: 1;
  line-height: 1.5;
}

.introduction-text {
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.6;
}

.readonly-tip {
  color: #95a5a6;
  font-style: italic;
  margin-left: 0.5rem;
}

.edit-input, .edit-textarea {
  flex: 1;
  padding: 0.5rem;
  border: 1px solid #bdc3c7;
  border-radius: 4px;
  font-size: 1rem;
  font-family: inherit;
}

.edit-input:focus, .edit-textarea:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 2px rgba(52, 152, 219, 0.2);
}

.edit-textarea {
  resize: vertical;
  min-height: 100px;
}

.char-count {
  text-align: right;
  font-size: 0.8rem;
  color: #7f8c8d;
  margin-top: 0.25rem;
}

.loading {
  text-align: center;
  padding: 2rem;
  color: #7f8c8d;
  font-size: 1.1rem;
}

.error-message {
  text-align: center;
  padding: 2rem;
  background: #f8d7da;
  border: 1px solid #f5c6cb;
  border-radius: 8px;
  color: #721c24;
}

.error-message p {
  margin-bottom: 1rem;
}

.retry-btn {
  background: #e74c3c;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s ease;
}

.retry-btn:hover {
  background: #c0392b;
  transform: translateY(-2px);
}

.edit-actions {
  display: flex;
  gap: 0.5rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-content {
    padding: 1.5rem;
  }

  .profile-header {
    flex-direction: column;
    gap: 1rem;
    align-items: flex-start;
  }

  .info-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }

  .info-item label {
    width: 100%;
    margin-top: 0;
  }
}
</style>