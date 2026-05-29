<template>
  <n-layout class="layout" has-sider>
    <!-- 侧边栏 -->
    <n-layout-sider
      collapse-mode="width"
      :collapsed-width="64"
      :width="240"
      :collapsed="collapsed"
      :show-trigger="false"
      bordered
      class="sider"
    >
      <div class="logo-area" :class="{ collapsed }">
        <n-icon size="24" color="#fff" class="logo-icon">
          <SchoolOutline />
        </n-icon>
        <span v-if="!collapsed" class="logo-text">智校管系统</span>
      </div>
      <n-menu
        :value="activeKey"
        :collapsed="collapsed"
        :collapsed-width="64"
        :options="menuOptions"
        :expanded-keys="expandedKeys"
        @update:value="handleMenuClick"
        @update:expanded-keys="handleExpand"
      />
    </n-layout-sider>

    <!-- 右侧内容 -->
    <n-layout>
      <!-- 顶部导航 -->
      <n-layout-header bordered class="header">
        <div class="header-left">
          <n-button text @click="collapsed = !collapsed">
            <n-icon size="20"><MenuOutline /></n-icon>
          </n-button>
          <n-breadcrumb class="breadcrumb">
            <n-breadcrumb-item @click="$router.push('/dashboard')">首页</n-breadcrumb-item>
            <n-breadcrumb-item v-if="parentMenu">{{ parentMenu }}</n-breadcrumb-item>
            <n-breadcrumb-item v-if="currentMenu">{{ currentMenu }}</n-breadcrumb-item>
          </n-breadcrumb>
        </div>
        <div class="header-right">
          <n-badge dot :show="true">
            <n-button text>
              <n-icon size="20"><NotificationsOutline /></n-icon>
            </n-button>
          </n-badge>
          <n-dropdown :options="userDropdownOptions" @select="handleUserAction">
            <div class="user-info">
              <n-avatar size="small" :style="{ backgroundColor: '#3b82f6' }">
                <n-icon><PersonOutline /></n-icon>
              </n-avatar>
              <span class="user-name">系统管理员</span>
              <n-icon size="14"><ChevronDownOutline /></n-icon>
            </div>
          </n-dropdown>
        </div>
      </n-layout-header>

      <!-- 主内容区域 -->
      <n-layout-content class="content" :native-scrollbar="false">
        <router-view />
      </n-layout-content>
    </n-layout>
  </n-layout>
</template>

<script setup>
import { ref, computed, h, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NIcon } from 'naive-ui'
import {
  SchoolOutline, SettingsOutline, PeopleOutline, PersonOutline,
  BusinessOutline, BookOutline, TrophyOutline, TimeOutline,
  CalendarOutline, NotificationsOutline, DocumentTextOutline,
  HomeOutline, MenuOutline, ChevronDownOutline
} from '@vicons/ionicons5'

const router = useRouter()
const route = useRoute()
const collapsed = ref(false)

const iconMap = {
  HomeOutline, SettingsOutline, PeopleOutline, PersonOutline,
  BusinessOutline, BookOutline, TrophyOutline, TimeOutline,
  CalendarOutline, NotificationsOutline, DocumentTextOutline
}

const menuData = [
  { id: 'dashboard', name: '首页看板', icon: 'HomeOutline', path: '/dashboard' },
  {
    id: 'system', name: '系统管理', icon: 'SettingsOutline',
    children: [
      { id: 'sys_user', name: '用户管理', path: '/system/user' },
      { id: 'sys_role', name: '角色管理', path: '/system/role' },
      { id: 'sys_menu', name: '菜单管理', path: '/system/menu' }
    ]
  },
  {
    id: 'student', name: '学生管理', icon: 'PeopleOutline',
    children: [
      { id: 'student_list', name: '学生列表', path: '/student/list' },
      { id: 'student_info', name: '学籍信息', path: '/student/info' }
    ]
  },
  {
    id: 'teacher', name: '教师管理', icon: 'PersonOutline',
    children: [{ id: 'teacher_list', name: '教师列表', path: '/teacher/list' }]
  },
  {
    id: 'class', name: '班级管理', icon: 'BusinessOutline',
    children: [{ id: 'class_list', name: '班级列表', path: '/class/list' }]
  },
  {
    id: 'course', name: '课程管理', icon: 'BookOutline',
    children: [
      { id: 'course_list', name: '课程列表', path: '/course/list' },
      { id: 'course_select', name: '选课管理', path: '/course/select' }
    ]
  },
  {
    id: 'score', name: '成绩管理', icon: 'TrophyOutline',
    children: [
      { id: 'score_input', name: '成绩录入', path: '/score/input' },
      { id: 'score_query', name: '成绩查询', path: '/score/query' }
    ]
  },
  {
    id: 'attendance', name: '考勤管理', icon: 'TimeOutline',
    children: [
      { id: 'attend_record', name: '考勤登记', path: '/attendance/record' },
      { id: 'attend_stat', name: '考勤统计', path: '/attendance/stat' }
    ]
  },
  {
    id: 'leave', name: '请假管理', icon: 'CalendarOutline',
    children: [
      { id: 'leave_apply', name: '请假申请', path: '/leave/apply' },
      { id: 'leave_audit', name: '请假审核', path: '/leave/audit' }
    ]
  },
  {
    id: 'notice', name: '通知公告', icon: 'NotificationsOutline',
    children: [{ id: 'notice_list', name: '公告列表', path: '/notice/list' }]
  },
  {
    id: 'log', name: '系统日志', icon: 'DocumentTextOutline',
    children: [{ id: 'log_operate', name: '操作日志', path: '/log/operate' }]
  }
]

function renderIcon(iconName) {
  return () => h(NIcon, null, { default: () => h(iconMap[iconName]) })
}

function buildMenuOptions(items) {
  return items.map(item => {
    const opt = {
      label: item.name,
      key: item.path || item.id,
      icon: item.icon ? renderIcon(item.icon) : undefined
    }
    if (item.children) {
      opt.children = buildMenuOptions(item.children)
    }
    return opt
  })
}

const menuOptions = buildMenuOptions(menuData)
const expandedKeys = ref(['student'])

const activeKey = computed(() => {
  let matched = null
  function findMatch(items) {
    for (const item of items) {
      if (item.path === route.path) {
        matched = item.path
        return
      }
      if (item.children) findMatch(item.children)
    }
  }
  findMatch(menuData)
  return matched || null
})

const parentMenu = computed(() => {
  for (const m of menuData) {
    if (m.children) {
      for (const c of m.children) {
        if (c.path === route.path) return m.name
      }
    }
  }
  return null
})

const currentMenu = computed(() => route.meta.title || null)

function handleMenuClick(key) {
  if (key.startsWith('/')) {
    router.push(key)
  }
}

function handleExpand(keys) {
  expandedKeys.value = keys
}

const userDropdownOptions = [
  { label: '个人中心', key: 'profile' },
  { label: '修改密码', key: 'password' },
  { type: 'divider', key: 'd1' },
  { label: '退出登录', key: 'logout' }
]

function handleUserAction(key) {
  if (key === 'logout') {
    localStorage.removeItem('token')
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
}
.sider {
  background: #0f172a !important;
}
.sider :deep(.n-layout-sider-scroll-container) {
  background: #0f172a;
}
.logo-area {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid #1e293b;
  padding: 0 16px;
}
.logo-area.collapsed {
  justify-content: center;
  padding: 0;
}
.logo-icon {
  flex-shrink: 0;
}
.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  white-space: nowrap;
}
.header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #fff;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.breadcrumb {
  font-size: 14px;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding-left: 20px;
  border-left: 1px solid #e5e7eb;
}
.user-name {
  font-size: 14px;
  color: #374151;
}
.content {
  padding: 24px;
  background: #f3f4f6;
  height: calc(100vh - 64px);
  overflow-y: auto;
}

:deep(.n-menu) {
  background: #0f172a;
  --n-item-text-color: #fff;
  --n-item-text-color-hover: #fff;
  --n-item-text-color-active: #93c5fd;
  --n-item-icon-color: #fff;
  --n-item-icon-color-hover: #fff;
  --n-item-icon-color-active: #93c5fd;
  --n-group-text-color: #94a3b8;
  --n-arrow-color: #fff;
  --n-arrow-color-hover: #fff;
}
:deep(.n-menu .n-menu-item-content),
:deep(.n-menu .n-menu-item-content *),
:deep(.n-menu .n-submenu .n-submenu-children .n-menu-item-content),
:deep(.n-menu .n-submenu .n-submenu-children .n-menu-item-content *) {
  color: #fff !important;
}
:deep(.n-menu .n-menu-item-content--selected),
:deep(.n-menu .n-menu-item-content--selected *) {
  color: #93c5fd !important;
}
:deep(.n-menu .n-menu-item-content--selected) {
  background: rgba(59, 130, 246, 0.25);
}
:deep(.n-menu .n-menu-item-content:hover) {
  background: rgba(30, 41, 59, 0.8);
}
:deep(.n-menu .n-submenu .n-submenu-children .n-menu-item-content--selected),
:deep(.n-menu .n-submenu .n-submenu-children .n-menu-item-content--selected *) {
  color: #93c5fd !important;
  background: rgba(59, 130, 246, 0.25);
}
</style>
