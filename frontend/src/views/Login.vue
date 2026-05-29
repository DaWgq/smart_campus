<template>
  <div class="login-wrapper">
    <n-card class="login-card" :bordered="false">
      <div class="login-header">
        <n-icon size="36" color="#3b82f6">
          <SchoolOutline />
        </n-icon>
        <h2>智校管系统</h2>
        <p>智慧校园管理平台</p>
      </div>
      <n-form ref="formRef" :model="form" :rules="rules" size="large">
        <n-form-item path="username">
          <n-input v-model:value="form.username" placeholder="请输入用户名" clearable>
            <template #prefix>
              <n-icon><PersonOutline /></n-icon>
            </template>
          </n-input>
        </n-form-item>
        <n-form-item path="password">
          <n-input v-model:value="form.password" type="password" show-password-on="click"
            placeholder="请输入密码" @keyup.enter="handleLogin">
            <template #prefix>
              <n-icon><LockClosedOutline /></n-icon>
            </template>
          </n-input>
        </n-form-item>
        <n-form-item>
          <n-button type="primary" block :loading="loading" @click="handleLogin">
            登 录
          </n-button>
        </n-form-item>
      </n-form>
      <p class="login-tip">默认账号: admin / 123456</p>
    </n-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage } from 'naive-ui'
import { SchoolOutline, PersonOutline, LockClosedOutline } from '@vicons/ionicons5'
import { login } from '@/api/auth'

const router = useRouter()
const message = useMessage()

const formRef = ref(null)
const loading = ref(false)
const form = ref({ username: 'admin', password: '123456' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const res = await login(form.value)
    localStorage.setItem('token', res.data.token)
    message.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    message.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrapper {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%);
}
.login-card {
  width: 400px;
  border-radius: 16px;
  padding: 20px 0;
}
.login-header {
  text-align: center;
  margin-bottom: 32px;
}
.login-header h2 {
  margin: 12px 0 4px;
  font-size: 24px;
  color: #1e293b;
}
.login-header p {
  color: #94a3b8;
  font-size: 14px;
  margin: 0;
}
.login-tip {
  text-align: center;
  color: #94a3b8;
  font-size: 12px;
  margin-top: 8px;
}
</style>
