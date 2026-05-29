<script lang="ts" setup>
import { useTokenStore } from '@/store/token'
import { computed, ref } from 'vue'

definePage({
  style: {
    navigationBarTitleText: '登录',
    navigationBarBackgroundColor: '#2563EB',
    navigationBarTextStyle: 'white',
  },
  excludeLoginPath: true,
})

const tokenStore = useTokenStore()

const username = ref('')
const password = ref('')
const loading = ref(false)

const canLogin = computed(() => username.value.trim() && password.value.trim())

async function doLogin() {
  if (!canLogin.value || loading.value) return

  loading.value = true
  try {
    await tokenStore.login({
      username: username.value.trim(),
      password: password.value.trim(),
    })
    // 登录成功后跳转到首页
    uni.switchTab({ url: '/pages/index/index' })
  }
  catch {
    // tokenStore.login 已处理错误提示
  }
  finally {
    loading.value = false
  }
}
</script>

<template>
  <view class="min-h-screen flex flex-col items-center px-8 bg-gradient-to-b from-blue-600 to-blue-700">
    <!-- Logo -->
    <view class="mt-45 flex flex-col items-center">
      <view class="w-40 h-40 rounded-3xl bg-white/20 flex items-center justify-center backdrop-blur-sm">
        <text class="text-5xl">
          🏫
        </text>
      </view>
      <text class="mt-4 text-6 font-bold text-white">
        智校管系统
      </text>
      <text class="mt-2 text-sm text-white/70">
        智慧校园管理平台
      </text>
    </view>

    <!-- 登录表单 -->
    <view class="mt-10 w-full">
      <view class="flex items-center h-12 px-4 mb-3 rounded-xl bg-white/15 border-2 border-white/20">
        <text class="text-xl mr-3">
          👤
        </text>
        <input
          v-model="username"
          class="flex-1 h-full text-white text-base"
          type="text"
          placeholder="请输入用户名"
          placeholder-style="color: rgba(255,255,255,0.5)"
        />
      </view>

      <view class="flex items-center h-12 px-4 mb-3 rounded-xl bg-white/15 border-2 border-white/20">
        <text class="text-xl mr-3">
          🔒
        </text>
        <input
          v-model="password"
          class="flex-1 h-full text-white text-base"
          type="password"
          password
          placeholder="请输入密码"
          placeholder-style="color: rgba(255,255,255,0.5)"
        />
      </view>

      <button
        class="mt-4 w-full h-12 bg-white text-blue-600 text-lg font-bold rounded-xl flex items-center justify-center"
        :disabled="!canLogin || loading"
        :loading="loading"
        @click="doLogin"
      >
        登 录
      </button>
    </view>

    <!-- 底部提示 -->
    <view class="absolute bottom-30">
      <text class="text-xs text-white/50">
        首次使用请联系管理员获取账号
      </text>
    </view>
  </view>
</template>
