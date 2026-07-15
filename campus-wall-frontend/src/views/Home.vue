<template>
  <div class="home">
    <Navbar />
    <div class="container">
      <div class="filter-bar">
        <button
          :class="['filter-btn', { active: sort === 'latest' }]"
          @click="sort = 'latest'"
        >最新</button>
        <button
          :class="['filter-btn', { active: sort === 'hottest' }]"
          @click="sort = 'hottest'"
        >最热</button>
      </div>

      <div class="post-list">
        <div v-for="post in posts" :key="post.id" class="post-card" @click="openPost(post)">
          <h3 class="post-title">{{ post.title }}</h3>
          <p class="post-content">{{ post.content }}</p>
          <div class="post-meta">
            <span class="meta-item author">👤 {{ post.nickname || '未知用户' }}</span>
            <span class="meta-item">👁 {{ post.viewCount || 0 }}</span>
            <span class="meta-item">⭐ {{ post.collectCount || 0 }}</span>
            <span class="meta-item">{{ formatTime(post.createTime) }}</span>
          </div>
        </div>
      </div>

      <div v-if="posts.length === 0" class="empty">暂无帖子</div>
    </div>

    <!-- 帖子详情弹窗 -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal">
        <h2>{{ currentPost.title }}</h2>
        <p class="modal-author">👤 发布人：{{ currentPost.nickname || '未知用户' }}</p>
        <p class="modal-content">{{ currentPost.content }}</p>
        <div class="modal-actions">
          <button class="action-btn" @click="handleFavorite">
            {{ currentPostFavorited ? '取消收藏' : '收藏' }} ({{ currentPost.collectCount || 0 }})
          </button>
        </div>

        <div class="comment-section">
          <h4>评论({{ comments.length }})</h4>
          <div class="comment-list">
            <div v-for="c in comments" :key="c.id" class="comment-item">
              <div class="comment-body">
                <div class="comment-name">{{ c.nickname }}</div>
                <div class="comment-text">{{ c.content }}</div>
              </div>
            </div>
            <div v-if="comments.length === 0" class="empty-comment">暂无评论</div>
          </div>
          <div class="comment-input-row">
            <input v-model="commentText" placeholder="写下你的评论..." @keyup.enter="submitComment" />
            <button @click="submitComment">发送</button>
          </div>
        </div>

        <button class="close-btn" @click="showModal = false">关闭</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import Navbar from '../components/Navbar.vue'
import { getLatestPosts, getHottestPosts, toggleFavorite, isFavorited, getPostDetail } from '../api/post.js'
import { getComments, publishComment } from '../api/comment.js'

const sort = ref('latest')
const posts = ref([])
const showModal = ref(false)
const currentPost = ref({})
const comments = ref([])
const commentText = ref('')
const currentPostFavorited = ref(false)

const fetchPosts = async () => {
  try {
    const res = sort.value === 'latest'
      ? await getLatestPosts()
      : await getHottestPosts()
    if (res.code === 200) posts.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

watch(sort, fetchPosts, { immediate: true })

const formatTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  return `${d.getMonth() + 1}月${d.getDate()}日 ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

const openPost = async (post) => {
  try {
    const res = await getPostDetail(post.id)
    if (res.code === 200) {
      currentPost.value = res.data
    } else {
      currentPost.value = post
    }
    showModal.value = true
    commentText.value = ''
    currentPostFavorited.value = false
    await loadComments(currentPost.value.id)
    const favRes = await isFavorited(currentPost.value.id)
    if (favRes.code === 200) currentPostFavorited.value = favRes.data
  } catch (e) {
    console.error(e)
  }
}

const loadComments = async (postId) => {
  try {
    const res = await getComments(postId)
    if (res.code === 200) comments.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleFavorite = async () => {
  try {
    const res = await toggleFavorite(currentPost.value.id)
    if (res.code === 200) {
      currentPostFavorited.value = res.data.favorited
      currentPost.value.collectCount += currentPostFavorited.value ? 1 : -1
      await fetchPosts()
    }
  } catch (e) {
    console.error(e)
  }
}

const submitComment = async () => {
  if (!commentText.value.trim()) return
  try {
    await publishComment({
      postId: currentPost.value.id,
      content: commentText.value.trim()
    })
    commentText.value = ''
    await loadComments(currentPost.value.id)
  } catch (e) {
    console.error(e)
  }
}
</script>

<style scoped>
.home {
  padding-top: 80px;
  min-height: 100vh;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.filter-btn {
  padding: 8px 20px;
  border-radius: 20px;
  background: #fff;
  color: #64748b;
  font-size: 14px;
  font-weight: 500;
  border: 1px solid #e2e8f0;
  transition: all 0.3s;
}

.filter-btn.active {
  background: #667eea;
  color: #fff;
  border-color: #667eea;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.post-card {
  background: #fff;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.post-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
}

.post-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 10px;
}

.post-content {
  font-size: 14px;
  color: #475569;
  line-height: 1.6;
  margin-bottom: 14px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #94a3b8;
}

.empty {
  text-align: center;
  padding: 60px 0;
  color: #94a3b8;
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 200;
  padding: 20px;
}

.modal {
  background: #fff;
  border-radius: 16px;
  width: 100%;
  max-width: 600px;
  max-height: 80vh;
  overflow-y: auto;
  padding: 32px;
}

.modal h2 {
  font-size: 22px;
  margin-bottom: 8px;
}

.modal-author {
  font-size: 13px;
  color: #64748b;
  margin-bottom: 12px;
}

.modal-content {
  font-size: 15px;
  color: #475569;
  line-height: 1.7;
  margin-bottom: 20px;
}

.modal-actions {
  margin-bottom: 24px;
}

.action-btn {
  padding: 10px 20px;
  border-radius: 8px;
  background: #f59e0b;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
}

.comment-section h4 {
  font-size: 16px;
  margin-bottom: 12px;
  color: #1e293b;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
  max-height: 300px;
  overflow-y: auto;
}

.comment-item {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.comment-body {
  flex: 1;
  background: #f8fafc;
  padding: 10px 12px;
  border-radius: 10px;
}

.comment-name {
  font-size: 13px;
  font-weight: 600;
  color: #334155;
  margin-bottom: 4px;
}

.comment-text {
  font-size: 14px;
  color: #475569;
}

.empty-comment {
  color: #94a3b8;
  font-size: 13px;
}

.comment-input-row {
  display: flex;
  gap: 10px;
}

.comment-input-row input {
  flex: 1;
  padding: 10px 14px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
}

.comment-input-row button {
  padding: 10px 18px;
  background: #667eea;
  color: #fff;
  border-radius: 8px;
  font-size: 14px;
}

.close-btn {
  margin-top: 20px;
  width: 100%;
  padding: 12px;
  background: #e2e8f0;
  color: #475569;
  border-radius: 8px;
  font-size: 14px;
}
</style>
