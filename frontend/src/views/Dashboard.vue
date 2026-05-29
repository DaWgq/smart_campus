<template>
  <div class="dashboard">
    <!-- 数据卡片 -->
    <n-grid :cols="4" :x-gap="20" :y-gap="20" responsive="screen">
      <n-grid-item>
        <n-card class="stat-card" :bordered="false">
          <div class="stat-content">
            <div>
              <p class="stat-label">学生总数</p>
              <h3 class="stat-value">{{ stats.studentCount || 0 }}</h3>
            </div>
            <div class="stat-icon bg-blue">
              <n-icon size="24"><PeopleOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-grid-item>
      <n-grid-item>
        <n-card class="stat-card" :bordered="false">
          <div class="stat-content">
            <div>
              <p class="stat-label">教师总数</p>
              <h3 class="stat-value">{{ stats.teacherCount || 0 }}</h3>
            </div>
            <div class="stat-icon bg-green">
              <n-icon size="24"><PersonOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-grid-item>
      <n-grid-item>
        <n-card class="stat-card" :bordered="false">
          <div class="stat-content">
            <div>
              <p class="stat-label">班级总数</p>
              <h3 class="stat-value">{{ stats.classCount || 0 }}</h3>
            </div>
            <div class="stat-icon bg-purple">
              <n-icon size="24"><BusinessOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-grid-item>
      <n-grid-item>
        <n-card class="stat-card" :bordered="false">
          <div class="stat-content">
            <div>
              <p class="stat-label">开设课程</p>
              <h3 class="stat-value">{{ stats.courseCount || 0 }}</h3>
            </div>
            <div class="stat-icon bg-orange">
              <n-icon size="24"><BookOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-grid-item>
    </n-grid>

    <!-- 图表区域 -->
    <n-grid :cols="3" :x-gap="20" :y-gap="20" style="margin-top: 20px">
      <!-- 学生性别分布 - 饼图 -->
      <n-grid-item :span="1">
        <n-card title="学生性别分布" :bordered="false" class="chart-card">
          <div ref="genderChartRef" class="chart-box"></div>
        </n-card>
      </n-grid-item>

      <!-- 班级学生分布 - 柱状图 -->
      <n-grid-item :span="2">
        <n-card title="班级学生分布" :bordered="false" class="chart-card">
          <div ref="classChartRef" class="chart-box"></div>
        </n-card>
      </n-grid-item>
    </n-grid>

    <n-grid :cols="2" :x-gap="20" :y-gap="20" style="margin-top: 20px">
      <!-- 课程选课情况 -->
      <n-grid-item :span="1">
        <n-card title="课程选课情况" :bordered="false" class="chart-card">
          <div ref="courseChartRef" class="chart-box"></div>
        </n-card>
      </n-grid-item>

      <!-- 最新公告 -->
      <n-grid-item :span="1">
        <n-card :bordered="false" class="chart-card">
          <template #header>
            <div class="notice-header">
              <span>最新公告</span>
              <n-button text type="primary" size="small" @click="$router.push('/notice/list')">查看全部</n-button>
            </div>
          </template>
          <div v-if="notices.length === 0" class="empty-text">暂无公告</div>
          <div v-for="(item, idx) in notices" :key="idx" class="notice-item">
            <span class="notice-dot" :class="['bg-red', 'bg-blue', 'bg-gray', 'bg-green'][idx % 4]"></span>
            <div>
              <p class="notice-title">{{ item.title }}</p>
              <p class="notice-meta">{{ item.publisherDept || '教务处' }} · {{ formatTime(item.createTime) }}</p>
            </div>
          </div>
        </n-card>
      </n-grid-item>
    </n-grid>

    <!-- 考勤趋势 -->
    <n-grid :cols="1" :x-gap="20" :y-gap="20" style="margin-top: 20px">
      <n-grid-item>
        <n-card title="近期考勤趋势" :bordered="false" class="chart-card">
          <div ref="attendChartRef" class="chart-box-large"></div>
        </n-card>
      </n-grid-item>
    </n-grid>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { PeopleOutline, PersonOutline, BusinessOutline, BookOutline } from '@vicons/ionicons5'
import { getDashboardStats } from '@/api/dashboard'
import { getDashboardCharts } from '@/api/dashboard'
import { getNoticeLatest } from '@/api/notice'
import dayjs from 'dayjs'
import * as echarts from 'echarts'

const stats = ref({})
const notices = ref([])
const chartData = ref({})

const genderChartRef = ref(null)
const classChartRef = ref(null)
const courseChartRef = ref(null)
const attendChartRef = ref(null)

let genderChart = null
let classChart = null
let courseChart = null
let attendChart = null

function formatTime(t) {
  return t ? dayjs(t).format('MM-DD HH:mm') : ''
}

function initGenderChart() {
  if (!genderChartRef.value) return
  if (genderChart) genderChart.dispose()
  genderChart = echarts.init(genderChartRef.value)
  const data = chartData.value.genderData || []
  genderChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}\n{d}%' },
      data: data.map(d => ({ name: d.name, value: d.value }))
    }],
    color: ['#3b82f6', '#f472b6']
  })
}

function initClassChart() {
  if (!classChartRef.value) return
  if (classChart) classChart.dispose()
  classChart = echarts.init(classChartRef.value)
  const data = chartData.value.classData || []
  classChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 20, right: 30, top: 10, bottom: 10 },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: data.map(d => d.name).reverse(), axisLabel: { fontSize: 11 } },
    series: [{
      type: 'bar',
      data: data.map(d => d.value).reverse(),
      itemStyle: { borderRadius: [0, 4, 4, 0], color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
        { offset: 0, color: '#60a5fa' }, { offset: 1, color: '#3b82f6' }
      ]) },
      barWidth: 16
    }]
  })
}

function initCourseChart() {
  if (!courseChartRef.value) return
  if (courseChart) courseChart.dispose()
  courseChart = echarts.init(courseChartRef.value)
  const data = chartData.value.courseData || []
  courseChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['已选', '上限'], bottom: 0 },
    grid: { left: 20, right: 30, top: 10, bottom: 30 },
    xAxis: { type: 'category', data: data.map(d => d.name), axisLabel: { rotate: 30, fontSize: 10 } },
    yAxis: { type: 'value' },
    series: [
      { name: '已选', type: 'bar', data: data.map(d => d.selected), itemStyle: { color: '#3b82f6', borderRadius: [4, 4, 0, 0] }, barWidth: 14, barGap: '20%' },
      { name: '上限', type: 'bar', data: data.map(d => d.max), itemStyle: { color: '#e2e8f0', borderRadius: [4, 4, 0, 0] }, barWidth: 14 }
    ]
  })
}

function initAttendChart() {
  if (!attendChartRef.value) return
  if (attendChart) attendChart.dispose()
  attendChart = echarts.init(attendChartRef.value)
  const data = chartData.value.attendTrend || []
  attendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['出勤', '迟到/早退', '缺勤', '请假'], bottom: 0 },
    grid: { left: 20, right: 30, top: 10, bottom: 30 },
    xAxis: { type: 'category', data: data.map(d => d.date), axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value' },
    series: [
      { name: '出勤', type: 'line', data: data.map(d => d.normal || 0), smooth: true, itemStyle: { color: '#22c55e' }, areaStyle: { color: 'rgba(34,197,94,0.1)' } },
      { name: '迟到/早退', type: 'line', data: data.map(d => d.late || 0), smooth: true, itemStyle: { color: '#f59e0b' } },
      { name: '缺勤', type: 'line', data: data.map(d => d.absent || 0), smooth: true, itemStyle: { color: '#ef4444' } },
      { name: '请假', type: 'line', data: data.map(d => d.leave || 0), smooth: true, itemStyle: { color: '#8b5cf6' } }
    ]
  })
}

function initAllCharts() {
  initGenderChart()
  initClassChart()
  initCourseChart()
  initAttendChart()
}

function resizeCharts() {
  genderChart?.resize()
  classChart?.resize()
  courseChart?.resize()
  attendChart?.resize()
}

onMounted(async () => {
  // 加载统计数据
  try {
    const res = await getDashboardStats()
    stats.value = res.data
  } catch {}
  // 加载图表数据
  try {
    const res = await getDashboardCharts()
    chartData.value = res.data
  } catch {}
  // 加载公告
  try {
    const res = await getNoticeLatest()
    notices.value = res.data || []
  } catch {}
  // 初始化图表
  await nextTick()
  initAllCharts()
  window.addEventListener('resize', resizeCharts)
})

onUnmounted(() => {
  window.removeEventListener('resize', resizeCharts)
  genderChart?.dispose()
  classChart?.dispose()
  courseChart?.dispose()
  attendChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  width: 100%;
}
.stat-card {
  border-radius: 12px;
}
.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.stat-label {
  font-size: 14px;
  color: #6b7280;
  margin: 0 0 4px;
}
.stat-value {
  font-size: 30px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}
.stat-icon {
  padding: 12px;
  border-radius: 10px;
}
.stat-icon.bg-blue { background: #eff6ff; color: #3b82f6; }
.stat-icon.bg-green { background: #ecfdf5; color: #10b981; }
.stat-icon.bg-purple { background: #f5f3ff; color: #8b5cf6; }
.stat-icon.bg-orange { background: #fff7ed; color: #f97316; }

.chart-card {
  border-radius: 12px;
}
.chart-box {
  width: 100%;
  height: 280px;
}
.chart-box-large {
  width: 100%;
  height: 320px;
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  font-weight: 600;
}
.notice-item {
  display: flex;
  gap: 12px;
  margin-bottom: 14px;
}
.notice-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-top: 6px;
  flex-shrink: 0;
}
.notice-dot.bg-red { background: #ef4444; }
.notice-dot.bg-blue { background: #3b82f6; }
.notice-dot.bg-gray { background: #d1d5db; }
.notice-dot.bg-green { background: #22c55e; }
.notice-title {
  font-size: 14px;
  color: #1f2937;
  margin: 0 0 4px;
  cursor: pointer;
}
.notice-title:hover { color: #3b82f6; }
.notice-meta {
  font-size: 12px;
  color: #9ca3af;
  margin: 0;
}
.empty-text {
  text-align: center;
  color: #9ca3af;
  padding: 40px 0;
}
</style>
