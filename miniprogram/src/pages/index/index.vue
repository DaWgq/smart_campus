<script lang="ts" setup>
import type { IDashboardCharts, IDashboardStats } from '@/api/dashboard'
import type { INotice } from '@/api/notice'
import { getDashboardCharts, getDashboardStats } from '@/api/dashboard'
import { getLatestNotices } from '@/api/notice'
import { useTokenStore } from '@/store/token'
import { useUserStore } from '@/store'
import { computed, ref } from 'vue'
import { storeToRefs } from 'pinia'
import dayjs from 'dayjs'

definePage({
  type: 'home',
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '智校管系统',
  },
})

const userStore = useUserStore()
const tokenStore = useTokenStore()
const { userInfo } = storeToRefs(userStore)

const userName = computed(() => userInfo.value?.nickname || userInfo.value?.username || '系统管理员')

// ========== 统计卡片 ==========
const stats = ref([
  { label: '学生总数', value: '0', icon: '👨‍🎓', color: 'bg-blue-50 text-blue-500' },
  { label: '教师总数', value: '0', icon: '👩‍🏫', color: 'bg-green-50 text-green-500' },
  { label: '班级总数', value: '0', icon: '🏫', color: 'bg-purple-50 text-purple-500' },
  { label: '开设课程', value: '0', icon: '📚', color: 'bg-orange-50 text-orange-500' },
])

// ========== 快捷应用 ==========
const quickLinks = [
  { label: '学生管理', icon: '👨‍🎓', color: 'bg-blue-500' },
  { label: '教师管理', icon: '👩‍🏫', color: 'bg-emerald-500' },
  { label: '班级管理', icon: '🏫', color: 'bg-purple-500' },
  { label: '成绩管理', icon: '📊', color: 'bg-rose-500' },
  { label: '课程管理', icon: '📚', color: 'bg-amber-500' },
  { label: '考勤管理', icon: '📅', color: 'bg-cyan-500' },
  { label: '学籍信息', icon: '🎓', color: 'bg-indigo-500' },
  { label: '全部应用', icon: '📱', color: 'bg-gray-400' },
]

// ========== 性别分布 ==========
const totalStudents = ref(0)
const maleCount = ref(0)
const femaleCount = ref(0)
const malePercent = ref('0')
const femalePercent = ref('0')
const maleAngle = ref(0)
const femaleAngle = ref(0)

// ========== 班级分布 ==========
const classData = ref<{ name: string; value: number; percent: number }[]>([])

// ========== 公告 ==========
const notices = ref<(INotice & { isNew: boolean; timeStr: string })[]>([])
const hasNewNotice = computed(() => notices.value.some(n => n.isNew))

// ========== 图表引用 ==========
const canvasRef = ref()

// ========== 加载数据 ==========
async function loadData() {
  try {
    const [statsRes, chartsRes, noticesRes] = await Promise.all([
      getDashboardStats().catch(() => null),
      getDashboardCharts().catch(() => null),
      getLatestNotices().catch(() => null),
    ])

    if (statsRes) updateStats(statsRes)
    if (chartsRes) updateCharts(chartsRes)
    if (noticesRes) updateNotices(noticesRes as INotice[])
  }
  catch (e) {
    console.error('加载数据失败', e)
  }
}

function updateStats(data: IDashboardStats) {
  stats.value[0].value = String(data.studentCount || 0)
  stats.value[1].value = String(data.teacherCount || 0)
  stats.value[2].value = String(data.classCount || 0)
  stats.value[3].value = String(data.courseCount || 0)
}

function updateCharts(data: IDashboardCharts) {
  // 性别
  const males = data.genderData?.find(d => d.name === '男')?.value || 0
  const females = data.genderData?.find(d => d.name === '女')?.value || 0
  const total = males + females

  maleCount.value = males
  femaleCount.value = females
  totalStudents.value = total

  if (total > 0) {
    malePercent.value = ((males / total) * 100).toFixed(1)
    femalePercent.value = ((females / total) * 100).toFixed(1)
    femaleAngle.value = (females / total) * 360
    maleAngle.value = (males / total) * 360
  }
  else {
    malePercent.value = '0'
    femalePercent.value = '0'
    femaleAngle.value = 0
    maleAngle.value = 0
  }

  // 班级分布
  const maxVal = Math.max(...(data.classData || []).map(d => d.value || 0), 1)
  classData.value = (data.classData || []).map(item => ({
    name: item.name,
    value: item.value || 0,
    percent: Math.round(((item.value || 0) / maxVal) * 100),
  }))
}

function updateNotices(list: INotice[]) {
  const now = Date.now()
  notices.value = (list || []).map(item => {
    const publishTime = item.createTime || item.publishTime
    const isNew = publishTime ? (now - new Date(publishTime).getTime() < 24 * 60 * 60 * 1000) : false
    const timeStr = publishTime ? dayjs(publishTime).format('MM-DD HH:mm') : ''
    return { ...item, isNew, timeStr }
  })
}

// ========== 快捷链接 ==========
function onQuickLink(index: number) {
  uni.switchTab({ url: '/pages/apps/apps' })
}

// ========== 生命周期 ==========
onShow(() => {
  if (tokenStore.hasLogin) {
    loadData()
  }
})

onLoad(() => {
  // 检查登录状态，未登录则跳转登录页
  if (!tokenStore.hasLogin) {
    uni.redirectTo({ url: '/pages/auth/login' })
  }
})
</script>

<template>
  <view class="min-h-screen bg-gray-100 pb-35">
    <!-- ========== Header ========== -->
    <view class="sticky top-0 z-50 bg-white px-8 py-6 flex justify-between items-center shadow-sm">
      <view>
        <text class="text-5 font-bold text-gray-800 block">
          智校管系统
        </text>
        <text class="text-xs text-gray-400 mt-1">
          你好，{{ userName }}
        </text>
      </view>
      <view class="relative w-20 h-20 flex items-center justify-center bg-gray-100 rounded-full">
        <text class="text-5">
          🔔
        </text>
        <view
          v-if="hasNewNotice"
          class="absolute top-3 right-3 w-3.5 h-3.5 bg-red-500 rounded-full border-2 border-white"
        />
      </view>
    </view>

    <!-- ========== 数据统计网格 (2x2) ========== -->
    <view class="grid grid-cols-2 gap-3 p-4">
      <view
        v-for="stat in stats"
        :key="stat.label"
        class="bg-white rounded-3xl p-6 flex items-center justify-between shadow-sm"
      >
        <view>
          <text class="text-2xs text-gray-400">
            {{ stat.label }}
          </text>
          <text class="text-6 font-bold text-gray-800 block mt-1">
            {{ stat.value }}
          </text>
        </view>
        <view :class="stat.color" class="w-22 h-22 rounded-xl flex items-center justify-center">
          <text class="text-5">
            {{ stat.icon }}
          </text>
        </view>
      </view>
    </view>

    <!-- ========== 快捷应用金刚区 (4x2) ========== -->
    <view class="bg-white rounded-3xl mx-4 p-6 shadow-sm">
      <view class="grid grid-cols-4 gap-y-5 gap-x-2">
        <view
          v-for="(link, idx) in quickLinks"
          :key="link.label"
          class="flex flex-col items-center gap-2"
          @click="onQuickLink(idx)"
        >
          <view :class="link.color" class="w-12 h-12 rounded-2xl flex items-center justify-center text-white">
            <text class="text-5">
              {{ link.icon }}
            </text>
          </view>
          <text class="text-2xs text-gray-600 font-medium">
            {{ link.label }}
          </text>
        </view>
      </view>
    </view>

    <!-- ========== 性别分布 ========== -->
    <view class="bg-white rounded-3xl mx-4 mt-4 p-6 shadow-sm">
      <text class="text-4 font-bold text-gray-800">
        学生性别分布
      </text>
      <view class="flex items-center justify-around mt-6">
        <!-- SVG 环形图 -->
        <view class="relative w-32 h-32">
          <svg viewBox="0 0 36 36" class="w-full h-full -rotate-90">
            <!-- 女性部分 (粉色) -->
            <path
              v-if="femaleCount > 0"
              :stroke-dasharray="`${femaleAngle / 360 * 100}, 100`"
              d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831"
              fill="none"
              stroke="#F472B6"
              stroke-width="5"
            />
            <!-- 男性部分 (蓝色) -->
            <path
              v-if="maleCount > 0"
              :stroke-dasharray="`${maleAngle / 360 * 100}, 100`"
              :stroke-dashoffset="`${-femaleAngle / 360 * 100}`"
              d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831"
              fill="none"
              stroke="#3B82F6"
              stroke-width="6"
            />
            <!-- 空状态灰色圆环 -->
            <circle
              v-if="totalStudents === 0"
              cx="18" cy="18" r="15.9155"
              fill="none" stroke="#E5E7EB" stroke-width="5"
            />
          </svg>
          <view class="absolute inset-0 flex flex-col items-center justify-center">
            <text class="text-2xs text-gray-400">
              总计
            </text>
            <text class="text-5 font-bold text-gray-800">
              {{ totalStudents }}
            </text>
          </view>
        </view>
        <!-- 图例 -->
        <view class="flex flex-col gap-3">
          <view class="flex items-center gap-2">
            <view class="w-3 h-3 rounded-sm bg-blue-500" />
            <text class="text-sm text-gray-500">
              男
            </text>
            <text class="text-sm font-bold">
              {{ malePercent }}%
            </text>
          </view>
          <view class="flex items-center gap-2">
            <view class="w-3 h-3 rounded-sm bg-pink-400" />
            <text class="text-sm text-gray-500">
              女
            </text>
            <text class="text-sm font-bold">
              {{ femalePercent }}%
            </text>
          </view>
        </view>
      </view>
    </view>

    <!-- ========== 班级学生分布 ========== -->
    <view class="bg-white rounded-3xl mx-4 mt-4 p-6 shadow-sm">
      <view class="flex justify-between items-center mb-5">
        <text class="text-4 font-bold text-gray-800">
          班级学生分布
        </text>
        <text class="text-xs text-blue-500">
          查看更多 ›
        </text>
      </view>
      <view class="flex flex-col gap-4">
        <view
          v-for="item in classData"
          :key="item.name"
          class="flex items-center gap-3"
        >
          <text class="text-xs text-gray-500 w-10">
            {{ item.name }}
          </text>
          <view class="flex-1 h-3.5 bg-blue-50 rounded-full overflow-hidden">
            <view
              class="h-full bg-blue-500 rounded-full transition-all duration-500"
              :style="{ width: item.percent + '%' }"
            />
          </view>
          <text class="text-xs font-medium text-gray-600 w-6 text-right">
            {{ item.value }}
          </text>
        </view>
      </view>
      <!-- 空状态 -->
      <view v-if="classData.length === 0" class="flex justify-center py-8">
        <text class="text-sm text-gray-400">
          暂无数据
        </text>
      </view>
    </view>

    <!-- ========== 最新公告 ========== -->
    <view class="bg-white rounded-3xl mx-4 mt-4 p-6 shadow-sm mb-4">
      <view class="flex justify-between items-center mb-5">
        <text class="text-4 font-bold text-gray-800">
          最新公告
        </text>
        <text class="text-xs text-blue-500">
          查看全部 ›
        </text>
      </view>
      <view class="flex flex-col">
        <view
          v-for="item in notices"
          :key="item.id"
          class="flex gap-3 items-start py-4 border-b border-gray-50 last:border-0 last:pb-0"
        >
          <view
            class="w-2 h-2 rounded-full mt-1.5 flex-shrink-0"
            :class="item.isNew ? 'bg-red-500' : 'bg-blue-400'"
          />
          <view class="flex-1 min-w-0">
            <text class="text-sm text-gray-800 font-medium line-clamp-1">
              {{ item.title }}
            </text>
            <view class="text-2xs text-gray-400 flex gap-2 mt-1">
              <text>{{ item.publisherDept || '教务处' }}</text>
              <text>·</text>
              <text>{{ item.timeStr }}</text>
            </view>
          </view>
        </view>
      </view>
      <!-- 空状态 -->
      <view v-if="notices.length === 0" class="flex flex-col items-center py-8">
        <text class="text-4xl mb-2">
          📋
        </text>
        <text class="text-sm text-gray-400">
          暂无公告
        </text>
      </view>
    </view>
  </view>
</template>

<style scoped>
.line-clamp-1 {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>