<script lang="ts" setup>
import { storeToRefs } from 'pinia'
import { computed } from 'vue'
import { useUserStore } from '@/store'
import { useTokenStore } from '@/store/token'

definePage({
  style: {
    navigationBarTitleText: '个人中心',
  },
})

const userStore = useUserStore()
const tokenStore = useTokenStore()
const { userInfo } = storeToRefs(userStore)

const displayName = computed(() =>
  userInfo.value?.nickname || userInfo.value?.username || '系统管理员',
)

function onMenuTap(action: string) {
  const titles: Record<string, string> = {
    info: '个人信息',
    password: '修改密码',
    about: '关于系统',
  }
  uni.showToast({ title: `${titles[action]}功能开发中`, icon: 'none' })
}

function handleLogout() {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        tokenStore.logout()
        uni.redirectTo({ url: '/pages/auth/login' })
      }
    },
  })
}
</script>

<template>
  <view class="min-h-screen bg-gray-100 pb-35">
    <!-- 用户信息卡片 -->
    <view class="bg-gradient-to-br from-blue-600 to-blue-700 pt-12 pb-10 flex flex-col items-center gap-4">
      <view class="w-32 h-32 rounded-full bg-white/20 flex items-center justify-center border-4 border-white/40">
        <text class="text-7xl">
          👤
        </text>
      </view>
      <text class="text-4 font-bold text-white">
        {{ displayName }}
      </text>
      <text class="text-xs text-white/70 bg-white/15 px-4 py-1 rounded-full">
        管理员
      </text>
    </view>

    <!-- 菜单列表 -->
    <view class="mx-4 mt-4 bg-white rounded-3xl overflow-hidden shadow-sm">
      <view class="flex items-center px-8 py-7 border-b border-gray-50" @click="onMenuTap('info')">
        <text class="text-4 mr-4">
          📋
        </text>
        <text class="flex-1 text-4 font-medium text-gray-800">
          个人信息
        </text>
        <text class="text-4 text-gray-300">
          ›
        </text>
      </view>
      <view class="flex items-center px-8 py-7 border-b border-gray-50" @click="onMenuTap('password')">
        <text class="text-4 mr-4">
          🔒
        </text>
        <text class="flex-1 text-4 font-medium text-gray-800">
          修改密码
        </text>
        <text class="text-4 text-gray-300">
          ›
        </text>
      </view>
      <view class="flex items-center px-8 py-7" @click="onMenuTap('about')">
        <text class="text-4 mr-4">
          ℹ️
        </text>
        <text class="flex-1 text-4 font-medium text-gray-800">
          关于系统
        </text>
        <text class="text-4 text-gray-300">
          ›
        </text>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="mx-4 mt-10">
      <button class="w-full h-12 bg-white text-red-500 text-lg font-semibold rounded-3xl flex items-center justify-center" @click="handleLogout">
        退出登录
      </button>
    </view>
  </view>
</template>