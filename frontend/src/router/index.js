import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/components/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页看板' }
      },
      {
        path: 'system/user',
        name: 'SysUser',
        component: () => import('@/views/system/SysUser.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'system/role',
        name: 'SysRole',
        component: () => import('@/views/system/SysRole.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'system/menu',
        name: 'SysMenu',
        component: () => import('@/views/system/SysMenu.vue'),
        meta: { title: '菜单管理' }
      },
      {
        path: 'student/list',
        name: 'StudentList',
        component: () => import('@/views/student/StudentList.vue'),
        meta: { title: '学生列表' }
      },
      {
        path: 'student/info',
        name: 'StudentInfo',
        component: () => import('@/views/student/StudentInfo.vue'),
        meta: { title: '学籍信息' }
      },
      {
        path: 'teacher/list',
        name: 'TeacherList',
        component: () => import('@/views/teacher/TeacherList.vue'),
        meta: { title: '教师列表' }
      },
      {
        path: 'class/list',
        name: 'ClassList',
        component: () => import('@/views/class/ClassList.vue'),
        meta: { title: '班级列表' }
      },
      {
        path: 'course/list',
        name: 'CourseList',
        component: () => import('@/views/course/CourseList.vue'),
        meta: { title: '课程列表' }
      },
      {
        path: 'course/select',
        name: 'CourseSelect',
        component: () => import('@/views/course/CourseSelect.vue'),
        meta: { title: '选课管理' }
      },
      {
        path: 'score/input',
        name: 'ScoreInput',
        component: () => import('@/views/score/ScoreInput.vue'),
        meta: { title: '成绩录入' }
      },
      {
        path: 'score/query',
        name: 'ScoreQuery',
        component: () => import('@/views/score/ScoreQuery.vue'),
        meta: { title: '成绩查询' }
      },
      {
        path: 'attendance/record',
        name: 'AttendanceRecord',
        component: () => import('@/views/attendance/AttendanceRecord.vue'),
        meta: { title: '考勤登记' }
      },
      {
        path: 'attendance/stat',
        name: 'AttendanceStat',
        component: () => import('@/views/attendance/AttendanceStat.vue'),
        meta: { title: '考勤统计' }
      },
      {
        path: 'leave/apply',
        name: 'LeaveApply',
        component: () => import('@/views/leave/LeaveApply.vue'),
        meta: { title: '请假申请' }
      },
      {
        path: 'leave/audit',
        name: 'LeaveAudit',
        component: () => import('@/views/leave/LeaveAudit.vue'),
        meta: { title: '请假审核' }
      },
      {
        path: 'notice/list',
        name: 'NoticeList',
        component: () => import('@/views/notice/NoticeList.vue'),
        meta: { title: '公告列表' }
      },
      {
        path: 'log/operate',
        name: 'OperateLog',
        component: () => import('@/views/log/OperateLog.vue'),
        meta: { title: '操作日志' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const whiteList = ['/login']
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (token) {
    if (to.path === '/login') {
      next({ path: '/' })
    } else {
      next()
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router
