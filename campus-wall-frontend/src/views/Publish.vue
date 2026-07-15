<template>
  <div class="publish-page">
    <Navbar />
    <div class="container">
      <div class="publish-card">
        <h2>发布帖子</h2>
        <div class="form-group">
          <label>标题</label>
          <input v-model="form.title" type="text" placeholder="请输入标题" maxlength="100" />
        </div>
        <div class="form-group">
          <label>内容</label>
          <textarea v-model="form.content" rows="8" placeholder="分享你的校园生活..."></textarea>
        </div>
        <div v-if="errorMsg" class="error">{{ errorMsg }}</div>
        <div class="actions">
          <button class="submit-btn" @click="handlePublish">发布</button>
          <button class="cancel-btn" @click="$router.push('/')">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import Navbar from '../components/Navbar.vue'
import { publishPost } from '../api/post.js'

const router = useRouter()
const form = reactive({ title: '', content: '' })
const errorMsg = ref('')

const handlePublish = async () => {
  errorMsg.value = ''
  if (!form.title.trim() || !form.content.trim()) {
    errorMsg.value = '请填写标题和内容'
    return
  }
  try {
    const res = await publishPost({ title: form.title.trim(), content: form.content.trim() })
    if (res.code === 200) {
      router.push('/')
    } else {
      errorMsg.value = res.message || '发布失败'
    }
  } catch (e) {
    errorMsg.value = '网络错误，请稍后重试'
  }
}
</script>

<style scoped>
.publish-page {
  padding-top: 80px;
  min-height: 100vh;
}

.container {
  max-width: 700px;
  margin: 0 auto;
  padding: 0 20px;
}

.publish-card {
  background: #fff;
  padding: 32px;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.publish-card h2 {
  font-size: 22px;
  margin-bottom: 24px;
  color: #1e293b;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #475569;
  font-weight: 500;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 12px 14px;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  font-size: 15px;
  resize: vertical;
}

.form-group input:focus,
.form-group textarea:focus {
  border-color: #667eea;
}

.error {
  color: #ef4444;
  font-size: 13px;
  margin-bottom: 16px;
}

.actions {
  display: flex;
  gap: 12px;
}

.submit-btn {
  padding: 12px 28px;
  background: #667eea;
  color: #fff;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 500;
}

.cancel-btn {
  padding: 12px 28px;
  background: #f1f5f9;
  color: #64748b;
  border-radius: 8px;
  font-size: 15px;
}
</style>
