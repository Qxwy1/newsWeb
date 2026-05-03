<template>
  <div class="home">
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索文章标题..." clearable
        @clear="onSearchClear" @input="onSearchInput" />
    </div>
    <div class="news-list">
      <div v-for="item in list" :key="item.id" class="news-card">
        <div class="news-img" v-if="item.image">
          <el-image :src="item.image" lazy fit="cover" style="width:140px;height:100px;border-radius:4px" />
        </div>
        <div class="news-body">
          <h3 class="news-title">
            <router-link :to="'/article/' + item.id">{{ item.title }}</router-link>
          </h3>
          <p class="news-meta">
            <span>{{ item.username }}</span>
            <span>{{ item.category }}</span>
            <span>{{ formatTime(item.createdTime) }}</span>
          </p>
          <p class="news-desc" v-if="item.content">{{ item.content.substring(0, 150) }}...</p>
          <div class="news-actions">
            <el-button
              :type="item.likeOrNot ? 'danger' : 'default'"
              size="small"
              icon="el-icon-star-off"
              @click="handleLike(item)"
            >{{ item.likeOrNot ? '已赞' : '点赞' }} {{ item.likeCount }}</el-button>
          </div>
        </div>
      </div>
      <el-empty v-if="list.length === 0" description="暂无文章" />
    </div>
    <div v-if="total > pageSize" class="pagination-wrap">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="currentPage"
        @current-change="onPageChange"
      />
    </div>
  </div>
</template>

<script>
import { getNewsWithLike, searchNews, toggleLike } from '@/api'

export default {
  name: 'Home',
  data() {
    return {
      list: [],
      keyword: '',
      total: 0,
      pageSize: 10,
      currentPage: 1,
      searchTimer: null
    }
  },
  created() {
    this.fetchNews()
  },
  methods: {
    async fetchNews() {
      try {
        const res = await getNewsWithLike(this.currentPage, this.pageSize)
        if (res.data.code === 200) {
          this.list = res.data.data.list
          this.total = res.data.data.total
        }
      } catch {
        this.$message.error('加载失败')
      }
    },
    /* 300ms防抖搜索 */
    onSearchInput() {
      clearTimeout(this.searchTimer)
      this.searchTimer = setTimeout(() => {
        this.currentPage = 1
        this.doSearch()
      }, 300)
    },
    onSearchClear() {
      clearTimeout(this.searchTimer)
      this.keyword = ''
      this.currentPage = 1
      this.fetchNews()
    },
    async doSearch() {
      try {
        if (!this.keyword.trim()) return this.fetchNews()
        const res = await searchNews(this.keyword, this.currentPage, this.pageSize)
        if (res.data.code === 200) {
          this.list = res.data.data.list
          this.total = res.data.data.total
        }
      } catch {
        this.$message.error('搜索失败')
      }
    },
    onPageChange(page) {
      this.currentPage = page
      if (this.keyword.trim()) {
        this.doSearch()
      } else {
        this.fetchNews()
      }
    },
    async handleLike(item) {
      try {
        const res = await toggleLike(item.id)
        if (res.data.code === 200) {
          this.fetchNews()
        }
      } catch {
        this.$message.error('操作失败')
      }
    },
    formatTime(t) {
      return t ? t.replace('T', ' ').substring(0, 19) : ''
    }
  }
}
</script>

<style scoped>
.search-bar {
  display: flex;
  margin-bottom: 20px;
}
.search-bar .el-input { max-width: 400px; }
.news-card {
  display: flex;
  background: #fff;
  border-radius: 6px;
  margin-bottom: 14px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.news-img { margin-right: 16px; flex-shrink: 0; }
.news-body { flex: 1; }
.news-title a {
  color: #333;
  font-size: 18px;
  text-decoration: none;
}
.news-title a:hover { color: #409eff; }
.news-meta { font-size: 12px; color: #999; margin: 6px 0; }
.news-meta span { margin-right: 16px; }
.news-desc { font-size: 14px; color: #666; line-height: 1.6; }
.news-actions { margin-top: 10px; }
.pagination-wrap { text-align: center; margin-top: 20px; }
</style>
