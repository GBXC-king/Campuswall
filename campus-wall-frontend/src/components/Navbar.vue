<template>
  <nav class="navbar">
    <div class="nav-left">
      <router-link to="/" class="nav-brand">首页</router-link>
    </div>
    <div class="nav-center">
      <span class="site-title">校园表白墙</span>
    </div>
    <div class="nav-right">
      <router-link to="/publish" class="publish-btn">发布帖子</router-link>
      <div class="user-menu" @mouseenter="showDropdown = true" @mouseleave="showDropdown = false">
        <span class="nickname">{{ nickname }}</span>
        <span class="arrow">▼</span>
        <transition name="fade">
          <div v-if="showDropdown" class="dropdown">
            <router-link to="/profile" class="dropdown-item">个人中心</router-link>
            <div class="dropdown-item" @click="logout">退出登录</div>
          </div>
        </transition>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const showDropdown = ref(false)

const user = computed(() => {
  try {
    return JSON.parse(localStorage.getItem('user')) || {}
  } catch {
    return {}
  }
})

const nickname = computed(() => user.value.nickname || '用户')

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  z-index: 100;
}

.nav-left .nav-brand {
  font-size: 16px;
  font-weight: 500;
  color: #667eea;
  padding: 6px 14px;
  border-radius: 6px;
  transition: background 0.3s;
}

.nav-left .nav-brand:hover {
  background: #f1f5f9;
}

.nav-center .site-title {
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 22px;
  color: #2c3e50;
  letter-spacing: 2px;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.publish-btn {
  padding: 8px 18px;
  background: #667eea;
  color: #fff;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  transition: background 0.3s;
}

.publish-btn:hover {
  background: #5a67d8;
}

.user-menu {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.3s;
}

.user-menu:hover {
  background: #f1f5f9;
}

.nickname {
  font-size: 14px;
  color: #475569;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.arrow {
  font-size: 10px;
  color: #94a3b8;
}

.dropdown {
  position: absolute;
  top: 48px;
  right: 0;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.08);
  min-width: 140px;
  overflow: hidden;
}

.dropdown-item {
  display: block;
  padding: 12px 16px;
  font-size: 14px;
  color: #475569;
  transition: background 0.2s;
}

.dropdown-item:hover {
  background: #f8fafc;
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.2s;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>
