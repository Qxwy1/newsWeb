import Vue from 'vue'
import Vuex from 'vuex'
import { getUserInfo, getFriendsList, getReceivedRequests } from '@/api'

Vue.use(Vuex)

/* JWT使用Base64URL编码，atob只认标准Base64，需转换 */
function decodeJwtPayload(token) {
  const base64Url = token.split('.')[1]
  const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
  const json = decodeURIComponent(atob(base64).split('').map(c =>
    '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
  ).join(''))
  return JSON.parse(json)
}

export default new Vuex.Store({
  state: {
    user: null,
    token: localStorage.getItem('token') || '',
    /* 未读消息总数，用于导航栏角标 */
    totalUnread: 0,
    /* 好友申请未处理数量 */
    pendingRequestCount: 0
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user
    },
    SET_TOKEN(state, token) {
      state.token = token
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },
    CLEAR_USER(state) {
      state.user = null
      state.token = ''
      localStorage.removeItem('token')
    },
    SET_TOTAL_UNREAD(state, count) {
      state.totalUnread = count
    },
    SET_PENDING_REQUEST_COUNT(state, count) {
      state.pendingRequestCount = count
    }
  },
  actions: {
    async fetchUser({ commit }) {
      try {
        const token = localStorage.getItem('token')
        if (!token) return
        const payload = decodeJwtPayload(token)
        const email = payload.claims.email
        const res = await getUserInfo(email)
        if (res.data.code === 200) {
          commit('SET_USER', res.data.data)
        }
      } catch (e) {
        console.error('获取用户信息失败', e)
      }
    },
    /* 拉取未读消息总数和好友申请数，用于导航角标 */
    async fetchBadgeCounts({ commit }) {
      try {
        const [friendRes, reqRes] = await Promise.all([
          getFriendsList(),
          getReceivedRequests()
        ])
        if (friendRes.data.code === 200) {
          const total = friendRes.data.data.reduce((sum, f) => sum + (f.unreadCount || 0), 0)
          commit('SET_TOTAL_UNREAD', total)
        }
        if (reqRes.data.code === 200) {
          commit('SET_PENDING_REQUEST_COUNT', reqRes.data.data.length)
        }
      } catch (e) {
        // 静默失败，角标数据不是关键功能
      }
    },
    logout({ commit }) {
      commit('CLEAR_USER')
    }
  }
})
