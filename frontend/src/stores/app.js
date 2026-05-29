import { defineStore } from 'pinia'
import { ref } from 'vue'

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
    children: [
      { id: 'teacher_list', name: '教师列表', path: '/teacher/list' }
    ]
  },
  {
    id: 'class', name: '班级管理', icon: 'BusinessOutline',
    children: [
      { id: 'class_list', name: '班级列表', path: '/class/list' }
    ]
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
    children: [
      { id: 'notice_list', name: '公告列表', path: '/notice/list' }
    ]
  },
  {
    id: 'log', name: '系统日志', icon: 'DocumentTextOutline',
    children: [
      { id: 'log_operate', name: '操作日志', path: '/log/operate' }
    ]
  }
]

export const useAppStore = defineStore('app', () => {
  const expandedMenus = ref(['student'])
  const activeMenu = ref('dashboard')

  function toggleSubMenu(id) {
    const idx = expandedMenus.value.indexOf(id)
    if (idx > -1) {
      expandedMenus.value.splice(idx, 1)
    } else {
      expandedMenus.value.push(id)
    }
  }

  function setActiveMenu(id) {
    activeMenu.value = id
  }

  return { menuData, expandedMenus, activeMenu, toggleSubMenu, setActiveMenu }
})
