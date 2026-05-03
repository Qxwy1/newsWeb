<template>
  <div class="user-articles">
    <el-card>
      <h2>我的文章</h2>
      <el-table :data="list" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="likeCount" label="点赞数" width="80" />
        <el-table-column label="时间" width="180">
          <template #default="{ row }">{{ formatTime(row.createdTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="text" @click="$router.push('/edit/' + row.id)">编辑</el-button>
            <el-button type="text" @click="handleDelete(row.id)" style="color:#f56c6c">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="list.length === 0" description="还没有文章" />
    </el-card>
  </div>
</template>

<script>
import { getUserNews, deleteNews } from '@/api'

export default {
  name: 'UserArticles',
  data() {
    return { list: [] }
  },
  created() {
    this.fetchArticles()
  },
  methods: {
    async fetchArticles() {
      try {
        const res = await getUserNews()
        if (res.data.code === 200) this.list = res.data.data
      } catch { this.$message.error('加载失败') }
    },
    async handleDelete(id) {
      try {
        await this.$confirm('确定删除？', '提示', { type: 'warning' })
        const res = await deleteNews(id)
        if (res.data.code === 200) {
          this.$message.success('已删除')
          this.fetchArticles()
        } else {
          this.$message.error(res.data.msg)
        }
      } catch { /* 取消 */ }
    },
    formatTime(t) {
      return t ? t.replace('T', ' ').substring(0, 19) : ''
    }
  }
}
</script>
