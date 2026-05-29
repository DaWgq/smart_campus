<template>
  <DataTable
    title="操作日志"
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
      <n-input v-model:value="keyword" placeholder="搜索用户/描述" clearable style="width:200px" />
    </template>
  </DataTable>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getLogPage } from '@/api/operationLog'
import DataTable from '@/components/DataTable.vue'

const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 }); const keyword = ref('')

const columns = [
  { title: '操作用户', key: 'username' }, { title: '操作模块', key: 'module' },
  { title: '操作类型', key: 'operation' }, { title: '描述', key: 'description' },
  { title: '请求URL', key: 'requestUrl' }, { title: 'IP地址', key: 'ip' },
  { title: '操作时间', key: 'createTime', type: 'time' }
]

async function fetchList() {
  loading.value = true
  try { const res = await getLogPage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value }); list.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
function handleSearch() { page.value.current = 1; fetchList() }
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
