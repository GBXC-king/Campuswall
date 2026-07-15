<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="title">校园表白墙</h1>
      <p class="subtitle">Campus Wall</p>

      <div class="tabs">
        <button
          :class="['tab-btn', { active: mode === 'login' }]"
          @click="mode = 'login'"
        >登录</button>
        <button
          :class="['tab-btn', { active: mode === 'register' }]"
          @click="mode = 'register'"
        >注册</button>
      </div>

      <form>
        <div class="form-group">
          <label>账号</label>
          <input
            v-model="form.account"
            type="text"
            placeholder="只能输入数字"
            maxlength="20"
          />
          <span class="hint">账号只能为数字</span>
        </div>

        <div class="form-group">
          <label>密码</label>
          <input
            v-model="form.password"
            type="password"
            placeholder="数字和字母组合，至少6位"
            maxlength="20"
          />
          <span class="hint">密码只能为数字和字母的组合</span>
        </div>

        <div v-if="errorMsg" class="error">{{ errorMsg }}</div>

        <button type="button" class="submit-btn" @click="handleSubmit">
          {{ mode === 'login' ? '登录' : '注册' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { login, register } from '../api/auth.js'

const router = useRouter()
const mode = ref('login')
const errorMsg = ref('')
const form = reactive({ account: '', password: '' })

const accountRegex = /^\d+$/
const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,}$/

const handleSubmit = async () => {
  errorMsg.value = ''

  if (!form.account || !form.password) {
    errorMsg.value = '请填写完整信息'
    return
  }

  if (!accountRegex.test(form.account)) {
    errorMsg.value = '账号只能为数字'
    return
  }

  if (!passwordRegex.test(form.password)) {
    errorMsg.value = '密码必须为数字和字母组合，且至少6位'
    return
  }

  try {
    let res
    if (mode.value === 'login') {
      res = await login(form.account, form.password)
    } else {
      res = await register(form.account, form.password)
      if (res.code === 200) {
        errorMsg.value = '注册成功，请登录'
        mode.value = 'login'
        return
      }
    }

    if (res.code === 200 && mode.value === 'login') {
      console.log('登录返回数据:', res)
      console.log('user对象:', res.data.user)
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('user', JSON.stringify(res.data.user))
      router.push('/')
    } else {
      errorMsg.value = res.message || '操作失败'
    }
  } catch (e) {
    errorMsg.value = '网络错误，请稍后重试'
  }
}

onMounted(() => {
  const btn = document.querySelector('.submit-btn')
  if (btn) {
    btn.addEventListener('click', (e) => {
      e.preventDefault()
      e.stopPropagation()
      handleSubmit()
    })
  }
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  background: #fff;
  padding: 48px 40px;
  border-radius: 16px;
  width: 420px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}

.title {
  font-family: 'ZCOOL XiaoWei', serif;
  font-size: 32px;
  text-align: center;
  color: #2c3e50;
  margin-bottom: 4px;
}

.subtitle {
  text-align: center;
  color: #94a3b8;
  font-size: 14px;
  margin-bottom: 32px;
  letter-spacing: 2px;
}

.tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.tab-btn {
  flex: 1;
  padding: 12px;
  border-radius: 8px;
  background: #f1f5f9;
  color: #64748b;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.3s;
}

.tab-btn.active {
  background: #667eea;
  color: #fff;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 14px;
  color: #475569;
  font-weight: 500;
}

.form-group input {
  width: 100%;
  padding: 12px 14px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 15px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  border-color: #667eea;
}

.hint {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: #94a3b8;
}

.error {
  color: #ef4444;
  font-size: 13px;
  margin-bottom: 16px;
  text-align: center;
}

.submit-btn {
  width: 100%;
  padding: 14px;
  border-radius: 8px;
  background: #667eea;
  color: #fff;
  font-size: 16px;
  font-weight: 500;
  transition: background 0.3s;
}

.submit-btn:hover {
  background: #5a67d8;
}
</style>
