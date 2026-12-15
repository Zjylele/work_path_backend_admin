<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="login-title">
        <el-icon :size="28"><Location /></el-icon>
        <h2>工作轨迹管理端</h2>
      </div>
      <p class="login-sub">{{ registering ? '注册后即可使用移动端，管理权限需另行申请' : '普通用户登录可申请管理权限或查看进度' }}</p>

      <el-form
        :key="registering"
        ref="formRef"
        :model="form"
        :rules="rules"
        size="large"
        @keyup.enter="handleLogin" @submit.prevent
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <template v-if="registering">
          <el-form-item prop="confirm">
            <el-input v-model="form.confirm" type="password" placeholder="确认密码" show-password />
          </el-form-item>
          <el-form-item prop="nickname">
            <el-input v-model="form.nickname" placeholder="昵称（选填）" maxlength="50" />
          </el-form-item>
        </template>
        <el-form-item>
          <el-button
            type="primary"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            {{ registering ? '注册账号' : '登录' }}
          </el-button>
        </el-form-item>
      </el-form>
      <el-button link type="primary" :disabled="loading" @click="switchMode">
        {{ registering ? '已有账号，返回登录' : '注册普通账号' }}
      </el-button>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '@/api/user'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const registering = ref(false)
function switchMode() {
  registering.value = !registering.value
  form.password = ''
  form.confirm = ''
  form.nickname = ''
}

const form = reactive({
  confirm: '',
  nickname: '',
  username: '',
  password: ''
})

const rules = {
  confirm: [{ validator: (_, value, done) => {
    done(value === form.password ? undefined : new Error('两次输入的密码不一致'))
  }, trigger: 'blur' }],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度为 3~50 位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 50, message: '密码长度为 6~50 位', trigger: 'blur' }
  ]
}

async function handleLogin() {
  if (loading.value) return
  form.username = form.username.trim()
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    if (registering.value) {
      if (form.password.trim() !== form.password || new TextEncoder().encode(form.password).length > 72) {
        ElMessage.error('密码首尾不能有空格且最多 72 字节')
        return
      }
      await request.post('/user/register', {
        username: form.username, password: form.password, nickname: form.nickname.trim()
      })
      switchMode()
      ElMessage.success('注册成功，可登录移动端或在此登录申请管理权限')
      return
    }
    const res = await login({
      username: form.username,
      password: form.password
    })
    const { user, token } = res.data
    if (user.role !== 'ADMIN') {
      form.password = ''
      if (user.adminRequest === 'PENDING') {
        ElMessage.info('管理权限申请待审核，通过后请重新登录。移动端可正常使用。')
        return
      }
      const prompt = user.adminRequest === 'REJECTED' ? '上次申请未通过，是否重新申请？' : '是否申请管理权限？'
      await ElMessageBox.confirm(prompt, '普通账号可直接使用移动端', {
        confirmButtonText: '提交申请', cancelButtonText: '暂不申请'
      })
      await request.post('/user/admin-request', null, { headers: { Authorization: 'Bearer ' + token } })
      ElMessage.success('申请已提交，请等待超级管理员审核')
      return
    }
    userStore.setAuth(token, user)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/dashboard')
  } catch (e) {
    // 错误提示已由响应拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ffffff 0%, #f7f8fa 100%);
  padding: 20px;
}

.login-card {
  width: min(100%, 400px);
  padding: 8px 8px 0;
}

.login-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #4b5969;
}

.login-title h2 {
  font-size: 20px;
  color: #303133;
}

.login-sub {
  text-align: center;
  color: #596579;
  font-size: 13px;
  margin: 8px 0 24px;
}

.login-btn {
  width: 100%;
}
</style>
