<template>
  <div class="edit-article">
    <el-card>
      <h2>编辑文章</h2>
      <el-form v-if="form" ref="form" :model="form" :rules="rules" label-width="60px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="文章标题" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category">
            <el-option label="科技" value="科技" />
            <el-option label="生活" value="生活" />
            <el-option label="财经" value="财经" />
            <el-option label="体育" value="体育" />
            <el-option label="娱乐" value="娱乐" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="封面图">
          <el-upload
            action=""
            :http-request="handleUpload"
            :show-file-list="false"
            accept="image/*"
          >
            <el-button size="small" type="primary">更换图片</el-button>
          </el-upload>
          <img v-if="form.image" :src="form.image" class="preview" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="12" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit" :loading="loading">保存</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { getNewsById, updateNews, uploadImage } from '@/api'

export default {
  name: 'EditArticle',
  props: ['id'],
  data() {
    return {
      form: null,
      loading: false,
      rules: {
        title: [{ required: true, message: '请输入标题' }],
        category: [{ required: true, message: '请选择分类' }],
        content: [{ required: true, message: '请输入内容' }]
      }
    }
  },
  created() {
    this.fetchArticle()
  },
  methods: {
    async fetchArticle() {
      try {
        const res = await getNewsById(this.id)
        if (res.data.code === 200) this.form = res.data.data
      } catch { this.$message.error('加载文章失败') }
    },
    async handleUpload({ file }) {
      try {
        const res = await uploadImage(file)
        if (res.data.code === 200) {
          this.form.image = res.data.data
          this.$message.success('上传成功')
        }
      } catch { this.$message.error('上传失败') }
    },
    async submit() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const payload = {
            title: this.form.title,
            content: this.form.content,
            image: this.form.image,
            category: this.form.category
          }
          const res = await updateNews(this.id, payload)
          if (res.data.code === 200) {
            this.$message.success('保存成功')
            this.$router.push('/my-articles')
          } else {
            this.$message.error(res.data.msg)
          }
        } catch { this.$message.error('保存失败') } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style scoped>
.edit-article { max-width: 800px; }
.preview { max-width: 200px; margin-top: 8px; border-radius: 4px; }
</style>
