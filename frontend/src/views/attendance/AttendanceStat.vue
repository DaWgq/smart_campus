<template>
  <DataTable
    title="考勤统计"
    :columns="columns"
    :data="list"
    :loading="loading"
    :total="total"
    :page="page"
    :showActions="false"
    @search="handleSearch"
    @page-change="handlePageChange"
  >
    <template #search>
      <n-input v-model:value="keyword" placeholder="搜索学号/姓名" clearable style="width:200px" />
      <n-date-picker v-model:value="attendDate" type="date" clearable placeholder="选择日期" style="width:160px" />
    </template>
  </DataTable>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAttendancePage } from '@/api/attendance'
import DataTable from '@/components/DataTable.vue'

const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 }); const keyword = ref(''); const attendDate = ref(null)

const columns = [
  { title: '学号', key: 'studentNo' }, { title: '学生', key: 'studentName' },
  { title: '课程', key: 'courseName' }, { title: '日期', key: 'attendDate' },
  { title: '节次', key: 'period' },
  { title: '状态', key: 'status', type: 'tag', tagMap: {
    '出勤': { text: '出勤', type: 'success' }, '迟到': { text: '迟到', type: 'warning' },
    '早退': { text: '早退', type: 'warning' }, '缺勤': { text: '缺勤', type: 'error' },
    '请假': { text: '请假', type: 'info' }
  }},
  { title: '备注', key: 'remark' }
]

async function fetchList() {
  loading.value = true
  try {
    const params = { current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value }
    if (attendDate.value) params.attendDate = new Date(attendDate.value).toISOString().split('T')[0]
    const res = await getAttendancePage(params); list.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}
function handleSearch() { page.value.current = 1; fetchList() }
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
