<template>
  <div class="article-detail">
    <el-card v-if="article" class="article-card">
      <h1>{{ article.title }}</h1>
      <p class="info">
        <!-- 作者名可点击展开个人信息卡片 -->
        <span class="author-link" @click="toggleAuthorCard">作者：{{ article.username }}</span>
        <span>分类：{{ article.category }}</span>
        <span>{{ formatTime(article.createdTime) }}</span>
        <span>{{ article.likeCount }} 赞</span>
      </p>
      <!-- 作者个人信息卡片 -->
      <div v-if="authorExpanded && authorInfo" class="author-card">
        <div class="author-card-header">
          <span class="author-avatar">{{ authorInfo.username ? authorInfo.username.charAt(0) : '?' }}</span>
          <div>
            <div class="author-name">{{ authorInfo.username }}</div>
            <div class="author-extra">
              {{ authorInfo.sex || '性别未设置' }} &middot; {{ authorInfo.introduction || '暂无简介' }}
            </div>
          </div>
        </div>
        <el-button v-if="myUserId && authorInfo.id !== myUserId"
          type="primary" size="small" @click="handleAddFriendFromArticle"
          :loading="addingFriend">
          添加好友
        </el-button>
        <span v-if="myUserId && authorInfo.id === myUserId" class="self-tag">这是我</span>
      </div>
      <img v-if="article.image" :src="article.image" class="cover" />
      <div class="content" v-html="article.content"></div>
    </el-card>

    <!-- 评论区 -->
    <el-card class="comment-card">
      <h3>评论 ({{ commentList.length }})</h3>
      <div class="comment-input">
        <el-input v-model="commentText" type="textarea" :rows="2" placeholder="写评论..." />
        <el-button type="primary" @click="submitComment(null, null)" style="margin-top:8px">
          发表评论
        </el-button>
      </div>
      <div v-for="c in commentList" :key="c.id" class="comment-item">
        <div class="comment-header">
          <strong>{{ c.username }}</strong>
          <span class="time">{{ formatTime(c.createdTime) }}</span>
          <el-button type="text" size="mini" @click="replyTo = c.id; replyText = ''">回复</el-button>
          <el-button type="text" size="mini" @click="handleDeleteComment(c.id)" v-if="c.userId === myUserId">
            删除
          </el-button>
        </div>
        <p class="comment-content">{{ c.content }}</p>
        <!-- 回复框 -->
        <div v-if="replyTo === c.id" class="reply-input">
          <el-input v-model="replyText" type="textarea" :rows="2" placeholder="写回复..." />
          <el-button type="primary" size="small" @click="submitComment(c.id, c.rootId || c.id)" style="margin-top:4px">
            回复
          </el-button>
        </div>
        <!-- 子评论 -->
        <div v-if="c.replies && c.replies.length" class="sub-comments">
          <div v-for="sub in c.replies" :key="sub.id" class="sub-item">
            <strong>{{ sub.username }}</strong>
            <span v-if="sub.parentId !== c.id"> 回复 {{ getReplyTarget(sub) }}</span>
            ：{{ sub.content }}
            <span class="time">{{ formatTime(sub.createdTime) }}</span>
            <el-button type="text" size="mini" @click="handleDeleteComment(sub.id)" v-if="sub.userId === myUserId">
              删除
            </el-button>
          </div>
        </div>
      </div>
    </el-card>

    <el-button @click="$router.back()" style="margin-top:16px">返回</el-button>
  </div>
</template>

<script>
import { getNewsById, getComments, addComment, deleteComment, getUserById, sendFriendRequest } from '@/api'

export default {
  name: 'ArticleDetail',
  props: ['id'],
  data() {
    return {
      article: null,
      commentList: [],
      commentText: '',
      replyTo: null,
      replyText: '',
      myUserId: null,
      /* 作者信息卡片 */
      authorInfo: null,
      authorExpanded: false,
      addingFriend: false
    }
  },
  created() {
    this.fetchArticle()
    this.fetchComments()
    const user = this.$store.state.user
    if (user) this.myUserId = user.id
  },
  methods: {
    async fetchArticle() {
      try {
        const res = await getNewsById(this.id)
        if (res.data.code === 200) {
          this.article = res.data.data
          /* 文章加载后异步拉取作者信息，用于个人信息卡片 */
          this.fetchAuthorInfo(res.data.data.userId)
        }
      } catch { this.$message.error('加载文章失败') }
    },
    async fetchAuthorInfo(userId) {
      if (!userId) return
      try {
        const res = await getUserById(userId)
        if (res.data.code === 200) this.authorInfo = res.data.data
      } catch { /* 静默 */ }
    },
    toggleAuthorCard() {
      this.authorExpanded = !this.authorExpanded
      /* 如果还没拉取过作者信息，点击时触发拉取 */
      if (this.authorExpanded && !this.authorInfo && this.article) {
        this.fetchAuthorInfo(this.article.userId)
      }
    },
    async handleAddFriendFromArticle() {
      if (!this.authorInfo) return
      this.addingFriend = true
      try {
        const res = await sendFriendRequest(this.authorInfo.id)
        if (res.data.code === 200) {
          this.$message.success('好友申请已发送')
        } else {
          this.$message.error(res.data.msg)
        }
      } catch { this.$message.error('发送失败') }
      this.addingFriend = false
    },
    async fetchComments() {
      try {
        const res = await getComments(this.id)
        if (res.data.code === 200) this.commentList = res.data.data
      } catch { this.$message.error('加载评论失败') }
    },
    async submitComment(parentId, rootId) {
      const content = parentId ? this.replyText : this.commentText
      if (!content.trim()) return this.$message.warning('请输入内容')
      try {
        await addComment({
          newsId: Number(this.id),
          parentId: parentId || null,
          rootId: rootId || null,
          content
        })
        this.$message.success('评论成功')
        this.commentText = ''
        this.replyText = ''
        this.replyTo = null
        this.fetchComments()
      } catch { this.$message.error('评论失败') }
    },
    async handleDeleteComment(commentId) {
      try {
        await this.$confirm('确定删除这条评论？', '提示', { type: 'warning' })
        const res = await deleteComment(commentId)
        if (res.data.code === 200) {
          this.$message.success('已删除')
          this.fetchComments()
        } else {
          this.$message.error(res.data.msg)
        }
      } catch { /* 取消 */ }
    },
    getReplyTarget(sub) {
      const parent = this.commentList.find(c => c.id === sub.parentId)
      return parent ? parent.username : ''
    },
    formatTime(t) {
      return t ? t.replace('T', ' ').substring(0, 19) : ''
    }
  }
}
</script>

<style scoped>
.article-card { margin-bottom: 16px; }
.article-card h1 { font-size: 24px; margin-bottom: 12px; }
.info { font-size: 13px; color: #999; }
.info span { margin-right: 16px; }
.author-link { color: #409eff; cursor: pointer; }
.author-link:hover { text-decoration: underline; }
/* 作者信息卡片 */
.author-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 12px 0;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
}
.author-card-header {
  display: flex;
  align-items: center;
  gap: 12px;
}
.author-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: bold;
}
.author-name { font-size: 14px; font-weight: bold; color: #333; }
.author-extra { font-size: 12px; color: #999; margin-top: 2px; }
.self-tag { font-size: 12px; color: #999; }
.cover { max-width: 100%; margin: 16px 0; border-radius: 4px; }
.content { line-height: 1.8; font-size: 15px; }
.comment-card { margin-bottom: 16px; }
.comment-input { margin-bottom: 20px; }
.comment-item { border-top: 1px solid #eee; padding: 12px 0; }
.comment-header strong { margin-right: 10px; }
.time { font-size: 12px; color: #bbb; margin: 0 8px; }
.comment-content { margin: 6px 0; }
.reply-input { margin: 8px 0 8px 20px; }
.sub-comments { margin-left: 24px; padding: 8px 0; }
.sub-item { padding: 6px 0; color: #555; font-size: 14px; }
</style>
