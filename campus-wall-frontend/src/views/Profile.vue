<template>
  <div class="profile-page">
    <Navbar />
    <div class="container">
      <!-- 个人信息卡片 -->
      <div class="profile-card">
        <div class="info-section">
          <div class="info-row">
            <label>账号</label>
            <span>{{ userInfo.account }}</span>
          </div>
          <div class="info-row">
            <label>昵称</label>
            <div v-if="!editingNickname" class="nickname-row">
              <span>{{ userInfo.nickname }}</span>
              <button class="small-btn" @click="startEditNickname">修改</button>
            </div>
            <div v-else class="nickname-edit">
              <input v-model="newNickname" maxlength="20" />
              <button class="small-btn primary" @click="saveNickname">保存</button>
              <button class="small-btn" @click="cancelEditNickname">取消</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 标签切换 -->
      <div class="tabs">
        <button :class="['tab-btn', { active: activeTab === 'posts' }]" @click="activeTab = 'posts'">
          我的帖子
        </button>
        <button :class="['tab-btn', { active: activeTab === 'favorites' }]" @click="activeTab = 'favorites'">
          我的收藏
        </button>
      </div>

      <!-- 列表 -->
      <div class="list">
        <div v-for="post in listData" :key="post.id" class="post-card" @click="openPost(post)">
          <h4>{{ post.title }}</h4>
          <p>{{ post.content }}</p>
          <div class="post-meta">
            <span>⭐ {{ post.collectCount || 0 }}</span>
            <span>{{ formatTime(post.createTime) }}</span>
          </div>
        </div>
        <div v-if="listData.length === 0" class="empty">暂无内容</div>
      </div>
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
          <button v-if="canDelete" class="delete-btn" @click="handleDelete">删除帖子</button>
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
import { ref, computed, watch } from 'vue'
import Navbar from '../components/Navbar.vue'
import { getUserInfo, updateNickname } from '../api/user.js'
import { getMyPosts, getMyFavorites, toggleFavorite, isFavorited as checkFavorited, getPostDetail, deletePost } from '../api/post.js'
import { getComments, publishComment } from '../api/comment.js'

const userInfo = ref({})
const activeTab = ref('posts')
const myPosts = ref([])
const myFavorites = ref([])
const editingNickname = ref(false)
const newNickname = ref('')

const showModal = ref(false)
const currentPost = ref({})
const comments = ref([])
const commentText = ref('')
const currentPostFavorited = ref(false)

const currentUserId = computed(() => {
  try {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    console.log('当前用户ID:', user.id, '用户对象:', user)
    return user.id
  } catch { return null }
})

const canDelete = computed(() => {
  return currentPost.value.userId === currentUserId.value
})

const listData = computed(() =>
  activeTab.value === 'posts' ? myPosts.value : myFavorites.value
)

const fetchUser = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) userInfo.value = res.data
  } catch (e) { console.error(e) }
}

const fetchMyPosts = async () => {
  try {
    const res = await getMyPosts()
    console.log('我的帖子:', res)
    if (res.code === 200) myPosts.value = res.data || []
  } catch (e) { console.error(e) }
}

const fetchMyFavorites = async () => {
  try {
    const res = await getMyFavorites()
    console.log('我的收藏:', res)
    if (res.code === 200) myFavorites.value = res.data || []
  } catch (e) { console.error(e) }
}

watch(activeTab, (val) => {
  if (val === 'posts') fetchMyPosts()
  else fetchMyFavorites()
}, { immediate: true })

fetchUser()

const startEditNickname = () => {
  newNickname.value = userInfo.value.nickname || ''
  editingNickname.value = true
}

const cancelEditNickname = () => {
  editingNickname.value = false
  newNickname.value = ''
}

const saveNickname = async () => {
  if (!newNickname.value.trim()) return
  try {
    const res = await updateNickname(newNickname.value.trim())
    if (res.code === 200) {
      userInfo.value.nickname = res.data.nickname
      editingNickname.value = false
      const u = JSON.parse(localStorage.getItem('user') || '{}')
      u.nickname = res.data.nickname
      localStorage.setItem('user', JSON.stringify(u))
    }
  } catch (e) { console.error(e) }
}

const openPost = async (post) => {
  try {
    console.log('点击帖子:', post)
    const res = await getPostDetail(post.id)
    console.log('帖子详情:', res)
    if (res.code === 200) {
      currentPost.value = res.data
    } else {
      currentPost.value = post
    }
    console.log('currentPost.userId:', currentPost.value.userId, 'currentUserId:', currentUserId.value)
    showModal.value = true
    commentText.value = ''
    comments.value = []
    currentPostFavorited.value = false
    await loadComments(currentPost.value.id)
    const favRes = await checkFavorited(currentPost.value.id)
    console.log('收藏状态:', favRes)
    if (favRes.code === 200) currentPostFavorited.value = favRes.data
  } catch (e) {
    console.error('openPost error:', e)
  }
}

const loadComments = async (postId) => {
  try {
    const res = await getComments(postId)
    if (res.code === 200) comments.value = res.data || []
  } catch (e) { console.error(e) }
}

const handleFavorite = async () => {
  try {
    const res = await toggleFavorite(currentPost.value.id)
    if (res.code === 200) {
      currentPostFavorited.value = res.data.favorited
      currentPost.value.collectCount += currentPostFavorited.value ? 1 : -1
      if (activeTab.value === 'favorites' && !currentPostFavorited.value) {
        myFavorites.value = myFavorites.value.filter(p => p.id !== currentPost.value.id)
      }
      if (activeTab.value === 'posts') await fetchMyPosts()
    }
  } catch (e) { console.error(e) }
}

const handleDelete = async () => {
  if (!confirm('确定要删除这个帖子吗？')) return
  try {
    const res = await deletePost(currentPost.value.id)
    if (res.code === 200) {
      showModal.value = false
      if (activeTab.value === 'posts') await fetchMyPosts()
      else await fetchMyFavorites()
    } else {
      alert(res.message || '删除失败')
    }
  } catch (e) { console.error(e) }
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
  } catch (e) { console.error(e) }
}

const formatTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
</script>

<style scoped>
.profile-page {
  padding-top: 80px;
  min-height: 100vh;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

.profile-card {
  background: #fff;
  padding: 32px;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  margin-bottom: 24px;
}

.info-section {
  flex: 1;
}

.info-row {
  margin-bottom: 16px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-row label {
  display: block;
  font-size: 13px;
  color: #94a3b8;
  margin-bottom: 4px;
}

.info-row span {
  font-size: 16px;
  color: #1e293b;
  font-weight: 500;
}

.nickname-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.nickname-edit {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nickname-edit input {
  padding: 6px 10px;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  font-size: 14px;
}

.small-btn {
  padding: 6px 14px;
  border-radius: 6px;
  background: #f1f5f9;
  color: #475569;
  font-size: 13px;
  transition: background 0.2s;
}

.small-btn.primary {
  background: #667eea;
  color: #fff;
}

.tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.tab-btn {
  padding: 10px 24px;
  border-radius: 8px;
  background: #fff;
  color: #64748b;
  font-size: 14px;
  font-weight: 500;
  border: 1px solid #e2e8f0;
}

.tab-btn.active {
  background: #667eea;
  color: #fff;
  border-color: #667eea;
}

.list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.post-card {
  background: #fff;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.post-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
}

.post-card h4 {
  font-size: 16px;
  margin-bottom: 8px;
  color: #1e293b;
}

.post-card p {
  font-size: 14px;
  color: #475569;
  line-height: 1.5;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-meta {
  display: flex;
  gap: 14px;
  font-size: 13px;
  color: #94a3b8;
}

.empty {
  text-align: center;
  padding: 50px 0;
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
  display: flex;
  gap: 10px;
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

.delete-btn {
  padding: 10px 20px;
  border-radius: 8px;
  background: #ef4444;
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
