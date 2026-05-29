<template>
  <DataTable
    title="成绩查询"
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
    </template>
  </DataTable>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getScorePage } from '@/api/score'
import DataTable from '@/components/DataTable.vue'

const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 }); const keyword = ref('')

const columns = [
  { title: '学号', key: 'studentNo' }, { title: '学生', key: 'studentName' },
  { title: '课程', key: 'courseName' }, { title: '平时成绩', key: 'regularScore' },
  { title: '考试成绩', key: 'examScore' }, { title: '总成绩', key: 'totalScore' },
  { title: '绩点', key: 'gradePoint' }, { title: '学期', key: 'semester' }
]

async function fetchList() {
  loading.value = true
  try { const res = await getScorePage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value }); list.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
function handleSearch() { page.value.current = 1; fetchList() }
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
