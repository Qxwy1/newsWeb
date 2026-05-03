<template>
  <div class="chat-container">
    <!-- 左侧面板 -->
    <div class="chat-sidebar">
      <!-- 添加好友区域 -->
      <div class="search-section">
        <el-input v-model="searchId" placeholder="输入用户ID添加好友" size="small"
          @keyup.enter.native="searchUser" clearable />
        <el-button type="primary" size="small" @click="searchUser" style="margin-top:6px;width:100%">
          查找
        </el-button>
        <div v-if="searchResult" class="search-result">
          <span>{{ searchResult.username }} (ID: {{ searchResult.id }})</span>
          <el-button type="primary" size="mini" @click="handleAddFriend(searchResult.id)"
            :loading="addingFriend">
            添加好友
          </el-button>
        </div>
        <div v-if="searchNotFound" class="search-result">用户不存在</div>
      </div>

      <!-- 好友申请通知 -->
      <div v-if="requests.length" class="request-section">
        <div class="section-title">好友申请 ({{ requests.length }})</div>
        <div v-for="req in requests" :key="req.id" class="request-item">
          <span>{{ req.senderName }}</span>
          <div class="request-actions">
            <el-button type="success" size="mini" @click="handleAccept(req.id)">同意</el-button>
            <el-button type="danger" size="mini" @click="handleReject(req.id)">拒绝</el-button>
          </div>
        </div>
      </div>

      <!-- 好友列表 -->
      <div class="friend-section">
        <div class="section-title">好友列表 ({{ friends.length }})</div>
        <div v-if="friends.length === 0" class="empty-hint">暂无好友</div>
        <div v-for="f in friends" :key="f.friendId"
          :class="['friend-item', { active: selectedFriend && selectedFriend.friendId === f.friendId }]"
          @click="selectFriend(f)">
          <el-badge :value="f.unreadCount" :hidden="!f.unreadCount" class="friend-badge">
            <span class="friend-name">{{ f.friendName }}</span>
          </el-badge>
        </div>
      </div>
    </div>

    <!-- 右侧聊天区域 -->
    <div class="chat-main">
      <template v-if="selectedFriend">
        <div class="chat-header">
          <span>{{ selectedFriend.friendName }}</span>
          <el-button type="danger" size="mini" plain @click="handleDeleteFriend">删除好友</el-button>
        </div>
        <div class="chat-messages" ref="msgContainer" @scroll="handleScroll">
          <div v-if="hasMore" class="load-more">
            <el-button type="text" :loading="loadingMore" @click="loadMoreMessages">
              加载更多
            </el-button>
          </div>
          <div v-for="msg in messages" :key="msg.id"
            :class="['message-item', msg.senderId === myUserId ? 'message-mine' : 'message-other']">
            <div class="message-bubble">
              <div class="message-sender">{{ msg.senderName }}</div>
              <div class="message-text">{{ msg.content }}</div>
              <div class="message-time">
                {{ formatTime(msg.createdTime) }}
                <span v-if="msg.senderId === myUserId && msg.isRead" class="read-tag">已读</span>
              </div>
            </div>
          </div>
          <div v-if="messages.length === 0 && !loadingMore" class="empty-chat">暂无消息，开始聊天吧</div>
        </div>
        <div class="chat-input">
          <el-input v-model="inputText" type="textarea" :rows="3" placeholder="输入消息..."
            @keyup.enter.native="send" />
          <el-button type="primary" @click="send" :disabled="!inputText.trim()" style="margin-top:6px">
            发送
          </el-button>
        </div>
      </template>
      <div v-else class="chat-placeholder">
        <span>选择一个好友开始聊天</span>
      </div>
    </div>
  </div>
</template>

<script>
import {
  getUserById, sendFriendRequest, getReceivedRequests,
  acceptFriendRequest, rejectFriendRequest, getFriendsList,
  deleteFriend, sendMessage, getMessages, getMessagesBefore
} from '@/api'

export default {
  name: 'Chat',
  data() {
    return {
      searchId: '',
      searchResult: null,
      searchNotFound: false,
      addingFriend: false,
      friends: [],
      requests: [],
      selectedFriend: null,
      messages: [],
      inputText: '',
      myUserId: null,
      myUsername: '',
      ws: null,
      hasMore: false,
      loadingMore: false,
      scrollLocked: false
    }
  },
  created() {
    const user = this.$store.state.user
    if (user) {
      this.myUserId = user.id
      this.myUsername = user.username
    } else {
      /* store未加载时从JWT直接解析userId兜底，防止消息左右对齐错误 */
      const token = localStorage.getItem('token')
      if (token) {
        try {
          const base64Url = token.split('.')[1]
          const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
          const json = decodeURIComponent(atob(base64).split('').map(c =>
            '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
          ).join(''))
          const payload = JSON.parse(json)
          this.myUserId = payload.claims && payload.claims.userId
          this.myUsername = (payload.claims && payload.claims.username) || ''
        } catch { /* 静默 */ }
      }
    }
    this.fetchFriends()
    this.fetchRequests()
    this.connectWebSocket()
  },
  beforeDestroy() {
    if (this.ws) this.ws.close()
  },
  methods: {
    /* 通过ID查找用户 */
    async searchUser() {
      this.searchResult = null
      this.searchNotFound = false
      const id = Number(this.searchId.trim())
      if (!id || id === this.myUserId) {
        this.$message.warning('请输入有效的用户ID')
        return
      }
      try {
        const res = await getUserById(id)
        if (res.data.code === 200) {
          this.searchResult = res.data.data
        } else {
          this.searchNotFound = true
        }
      } catch {
        this.searchNotFound = true
      }
    },
    /* 发送好友申请 */
    async handleAddFriend(receiverId) {
      this.addingFriend = true
      try {
        const res = await sendFriendRequest(receiverId)
        if (res.data.code === 200) {
          this.$message.success('好友申请已发送')
          this.searchResult = null
          this.searchId = ''
        } else {
          this.$message.error(res.data.msg)
        }
      } catch {
        this.$message.error('发送失败')
      }
      this.addingFriend = false
    },
    /* 获取好友列表 */
    async fetchFriends() {
      try {
        const res = await getFriendsList()
        if (res.data.code === 200) {
          this.friends = res.data.data
          this.$store.dispatch('fetchBadgeCounts')
        }
      } catch { /* 静默 */ }
    },
    /* 获取好友申请 */
    async fetchRequests() {
      try {
        const res = await getReceivedRequests()
        if (res.data.code === 200) {
          this.requests = res.data.data
          this.$store.dispatch('fetchBadgeCounts')
        }
      } catch { /* 静默 */ }
    },
    /* 同意申请 */
    async handleAccept(id) {
      try {
        const res = await acceptFriendRequest(id)
        if (res.data.code === 200) {
          this.$message.success('已添加好友')
          this.fetchRequests()
          this.fetchFriends()
        } else {
          this.$message.error(res.data.msg)
        }
      } catch { this.$message.error('操作失败') }
    },
    /* 拒绝申请 */
    async handleReject(id) {
      try {
        const res = await rejectFriendRequest(id)
        if (res.data.code === 200) {
          this.$message.success('已拒绝')
          this.fetchRequests()
        } else {
          this.$message.error(res.data.msg)
        }
      } catch { this.$message.error('操作失败') }
    },
    /* 选择好友进入聊天 */
    async selectFriend(friend) {
      this.selectedFriend = friend
      this.messages = []
      this.hasMore = false
      try {
        const res = await getMessages(friend.friendId)
        if (res.data.code === 200) {
          this.messages = res.data.data
          this.hasMore = this.messages.length >= 20
          this.$nextTick(() => this.scrollToBottom())
          /* 清除该好友的未读数 */
          friend.unreadCount = 0
          this.$store.dispatch('fetchBadgeCounts')
        }
      } catch { this.$message.error('加载消息失败') }
    },
    /* 加载更早的消息 */
    async loadMoreMessages() {
      if (!this.messages.length) return
      this.loadingMore = true
      const firstId = this.messages[0].id
      try {
        const res = await getMessagesBefore(this.selectedFriend.friendId, firstId)
        if (res.data.code === 200) {
          const older = res.data.data
          if (older.length < 20) this.hasMore = false
          this.messages = [...older, ...this.messages]
        }
      } catch { /* 静默 */ }
      this.loadingMore = false
    },
    /* 发送消息 */
    async send() {
      const content = this.inputText.trim()
      if (!content) return
      this.inputText = ''
      try {
        const res = await sendMessage({ receiverId: this.selectedFriend.friendId, content })
        if (res.data.code === 200) {
          /* 本地追加消息（WebSocket会推给对方，这里本地显示） */
          this.messages.push({
            id: Date.now(),
            senderId: this.myUserId,
            senderName: this.myUsername,
            receiverId: this.selectedFriend.friendId,
            receiverName: this.selectedFriend.friendName,
            content,
            createdTime: new Date().toISOString().replace('T', ' ').substring(0, 19)
          })
          this.$nextTick(() => this.scrollToBottom())
        } else {
          this.$message.error(res.data.msg)
        }
      } catch { this.$message.error('发送失败') }
    },
    /* 删除好友 */
    async handleDeleteFriend() {
      try {
        await this.$confirm('确定删除该好友？聊天记录将被清空', '提示', { type: 'warning' })
        const res = await deleteFriend(this.selectedFriend.friendId)
        if (res.data.code === 200) {
          this.$message.success('已删除好友')
          this.selectedFriend = null
          this.messages = []
          this.fetchFriends()
        } else {
          this.$message.error(res.data.msg)
        }
      } catch { /* 取消 */ }
    },
    /* WebSocket连接 */
    connectWebSocket() {
      const token = localStorage.getItem('token')
      if (!token) return
      const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:'
      /* 开发时通过vue.config.js代理(/ws -> localhost:8088)，生产环境直连同host */
      const host = location.host
      const wsUrl = `${protocol}//${host}/ws/chat?token=${encodeURIComponent(token)}`
      this.ws = new WebSocket(wsUrl)
      this.ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          this.handleWsMessage(data)
        } catch { /* 忽略解析失败 */ }
      }
      this.ws.onclose = () => {
        /* 断线5秒后重连 */
        setTimeout(() => { if (!this._destroyed) this.connectWebSocket() }, 5000)
      }
    },
    handleWsMessage(data) {
      if (data.type === 'new_message') {
        /* 如果当前正在与该好友聊天，追加消息 */
        if (this.selectedFriend && this.selectedFriend.friendId === data.senderId) {
          this.messages.push({
            id: Date.now(),
            senderId: data.senderId,
            senderName: data.senderName,
            content: data.content,
            createdTime: data.time
          })
          this.$nextTick(() => this.scrollToBottom())
        } else {
          /* 更新好友列表中的未读数 */
          const friend = this.friends.find(f => f.friendId === data.senderId)
          if (friend) {
            if (!friend.unreadCount) friend.unreadCount = 0
            friend.unreadCount++
          }
        }
        this.$store.dispatch('fetchBadgeCounts')
      } else if (data.type === 'friend_request') {
        this.$notify({
          title: '新好友申请',
          message: `${data.senderName} 请求添加您为好友`,
          type: 'info'
        })
        this.fetchRequests()
        this.$store.dispatch('fetchBadgeCounts')
      }
    },
    handleScroll() {
      /* 滚动到顶部时显示"加载更多"按钮 */
    },
    scrollToBottom() {
      const el = this.$refs.msgContainer
      if (el) {
        this.$nextTick(() => { el.scrollTop = el.scrollHeight })
      }
    },
    formatTime(t) {
      return t ? t.replace('T', ' ').substring(0, 19) : ''
    }
  },
  beforeDestroy() {
    this._destroyed = true
    if (this.ws) this.ws.close()
  }
}
</script>

<style scoped>
.chat-container {
  display: flex;
  height: calc(100vh - 136px);
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  background: #fff;
  overflow: hidden;
}

/* 左侧面板 */
.chat-sidebar {
  width: 280px;
  border-right: 1px solid #eee;
  display: flex;
  flex-direction: column;
  background: #fafafa;
}
.search-section {
  padding: 12px;
  border-bottom: 1px solid #eee;
}
.search-result {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px;
  margin-top: 8px;
  background: #e8f4ff;
  border-radius: 4px;
  font-size: 13px;
}
.request-section {
  padding: 12px;
  border-bottom: 1px solid #eee;
  max-height: 180px;
  overflow-y: auto;
}
.section-title {
  font-size: 13px;
  font-weight: bold;
  color: #666;
  margin-bottom: 8px;
}
.request-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 13px;
}
.request-actions { display: flex; gap: 4px; }
.friend-section {
  flex: 1;
  padding: 12px;
  overflow-y: auto;
}
.empty-hint {
  text-align: center;
  color: #bbb;
  font-size: 13px;
  margin-top: 40px;
}
.friend-item {
  padding: 10px 8px;
  cursor: pointer;
  border-radius: 4px;
  margin-bottom: 2px;
  font-size: 14px;
}
.friend-item:hover { background: #e8f4ff; }
.friend-item.active { background: #d0e8ff; }
.friend-badge { display: block; }
.friend-name { color: #333; }

/* 右侧聊天区 */
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid #eee;
  font-size: 16px;
  font-weight: bold;
}
.chat-messages {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  background: #f9f9f9;
}
.load-more {
  text-align: center;
  margin-bottom: 8px;
}
.message-item {
  margin-bottom: 12px;
  display: flex;
}
.message-mine { justify-content: flex-end; }
.message-other { justify-content: flex-start; }
.message-bubble {
  max-width: 60%;
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 14px;
  word-break: break-all;
}
.message-mine .message-bubble {
  background: #409eff;
  color: #fff;
}
.message-other .message-bubble {
  background: #fff;
  border: 1px solid #e8e8e8;
}
.message-other .message-sender {
  font-size: 12px;
  color: #999;
  margin-bottom: 2px;
}
.message-mine .message-sender { display: none; }
.message-text { line-height: 1.5; }
.message-time {
  font-size: 11px;
  color: #bbb;
  margin-top: 4px;
  text-align: right;
}
.message-mine .message-time { color: rgba(255,255,255,0.7); }
.read-tag { font-size: 10px; margin-left: 6px; opacity: 0.8; }
.empty-chat {
  text-align: center;
  color: #bbb;
  margin-top: 100px;
}

/* 发送区域 */
.chat-input {
  padding: 12px 16px;
  border-top: 1px solid #eee;
}
.chat-placeholder {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #bbb;
  font-size: 15px;
}
</style>
