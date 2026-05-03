<template>
  <div class="write-article">
    <el-card>
      <h2>写文章</h2>
      <el-form ref="form" :model="form" :rules="rules" label-width="60px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="文章标题" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="选择分类">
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
            <el-button size="small" type="primary">上传图片</el-button>
          </el-upload>
          <img v-if="form.image" :src="form.image" class="preview" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="12" placeholder="文章内容..." />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit" :loading="loading">发布</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { createNews, uploadImage } from '@/api'

export default {
  name: 'WriteArticle',
  data() {
    return {
      form: { title: '', category: '', image: '', content: '' },
      loading: false,
      rules: {
        title: [{ required: true, message: '请输入标题' }],
        category: [{ required: true, message: '请选择分类' }],
        content: [{ required: true, message: '请输入内容' }]
      }
    }
  },
  methods: {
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
          const res = await createNews(this.form)
          if (res.data.code === 200) {
            this.$message.success('发布成功')
            this.$router.push('/')
          } else {
            this.$message.error(res.data.msg)
          }
        } catch { this.$message.error('发布失败') } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style scoped>
.write-article { max-width: 800px; }
.preview { max-width: 200px; margin-top: 8px; border-radius: 4px; }
</style>
