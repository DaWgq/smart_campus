<script lang="ts" setup>
definePage({
  style: {
    navigationBarTitleText: '应用中心',
  },
})

interface AppItem {
  name: string
  icon: string
  bgClass: string
}

interface AppModule {
  category: string
  categoryIcon: string
  items: AppItem[]
}

const modules: AppModule[] = [
  {
    category: '系统管理',
    categoryIcon: '⚙️',
    items: [
      { name: '用户管理', icon: '👤', bgClass: 'bg-gray-100' },
      { name: '角色管理', icon: '🛡️', bgClass: 'bg-gray-100' },
      { name: '菜单管理', icon: '📋', bgClass: 'bg-gray-100' },
    ],
  },
  {
    category: '学生管理',
    categoryIcon: '🎓',
    items: [
      { name: '学生列表', icon: '👨‍🎓', bgClass: 'bg-blue-50' },
      { name: '学籍信息', icon: '🪪', bgClass: 'bg-blue-50' },
    ],
  },
  {
    category: '教师管理',
    categoryIcon: '💼',
    items: [
      { name: '教师列表', icon: '👩‍🏫', bgClass: 'bg-emerald-50' },
    ],
  },
  {
    category: '班级管理',
    categoryIcon: '🏫',
    items: [
      { name: '班级列表', icon: '📦', bgClass: 'bg-purple-50' },
    ],
  },
  {
    category: '课程管理',
    categoryIcon: '📚',
    items: [
      { name: '课程列表', icon: '📖', bgClass: 'bg-amber-50' },
      { name: '选课管理', icon: '✅', bgClass: 'bg-amber-50' },
    ],
  },
  {
    category: '成绩管理',
    categoryIcon: '📈',
    items: [
      { name: '成绩录入', icon: '✏️', bgClass: 'bg-rose-50' },
      { name: '成绩查询', icon: '🔍', bgClass: 'bg-rose-50' },
    ],
  },
  {
    category: '考勤管理',
    categoryIcon: '📅',
    items: [
      { name: '考勤登记', icon: '📝', bgClass: 'bg-cyan-50' },
      { name: '考勤统计', icon: '📊', bgClass: 'bg-cyan-50' },
    ],
  },
  {
    category: '请假管理',
    categoryIcon: '⏰',
    items: [
      { name: '请假申请', icon: '📤', bgClass: 'bg-orange-50' },
      { name: '请假审核', icon: '✔️', bgClass: 'bg-orange-50' },
    ],
  },
  {
    category: '通知公告',
    categoryIcon: '🔔',
    items: [
      { name: '公告列表', icon: '💬', bgClass: 'bg-indigo-50' },
    ],
  },
  {
    category: '系统日志',
    categoryIcon: '🖥️',
    items: [
      { name: '操作日志', icon: '📜', bgClass: 'bg-slate-100' },
    ],
  },
]

function onAppTap(name: string) {
  uni.showToast({ title: `${name}功能开发中`, icon: 'none' })
}
</script>

<template>
  <view class="min-h-screen bg-gray-100 px-4 pt-4 pb-35">
    <!-- Header -->
    <view class="py-3 pl-2">
      <text class="text-5 font-bold text-gray-800 block mb-1">
        应用中心
      </text>
      <text class="text-xs text-gray-400">
        全部功能模块
      </text>
    </view>

    <!-- 应用分类列表 -->
    <view
      v-for="mod in modules"
      :key="mod.category"
      class="bg-white rounded-3xl p-6 mb-3 shadow-sm"
    >
      <view class="flex items-center gap-2 mb-5">
        <text class="text-4">
          {{ mod.categoryIcon }}
        </text>
        <text class="text-4 font-bold text-gray-800">
          {{ mod.category }}
        </text>
      </view>
      <view class="grid grid-cols-4 gap-y-6 gap-x-2">
        <view
          v-for="item in mod.items"
          :key="item.name"
          class="flex flex-col items-center gap-3"
          @click="onAppTap(item.name)"
        >
          <view :class="item.bgClass" class="w-12 h-12 rounded-2xl flex items-center justify-center">
            <text class="text-5">
              {{ item.icon }}
            </text>
          </view>
          <text class="text-2xs text-gray-600 font-medium text-center">
            {{ item.name }}
          </text>
        </view>
      </view>
    </view>
  </view>
</template>
