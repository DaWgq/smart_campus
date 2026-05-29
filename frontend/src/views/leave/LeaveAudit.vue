<template>
  <n-card title="请假审核" :bordered="false" style="border-radius:12px">
    <!-- 搜索工具栏 -->
    <div class="toolbar">
      <n-space>
        <n-input v-model:value="keyword" placeholder="搜索学号/姓名" clearable style="width:200px" />
        <n-select v-model:value="auditStatus" placeholder="审核状态" clearable style="width:130px"
          :options="[{label:'待审核',value:'待审核'},{label:'已通过',value:'已通过'},{label:'已驳回',value:'已驳回'}]" />
        <n-button type="primary" ghost @click="handleSearch">查询</n-button>
      </n-space>
    </div>

    <!-- 表格 -->
    <n-data-table :columns="columns" :data="list" :loading="loading" :row-key="(row) => row.id" striped :bordered="false" />
    <div class="pagination-wrapper">
      <div class="page-info">共 {{ total }} 条记录</div>
      <n-pagination :page="page.current" :page-size="page.pageSize" :item-count="total"
        @update:page="p => { page.current = p; fetchList() }" />
    </div>
  </n-card>

  <!-- 审核弹窗 -->
  <n-modal v-model:show="showDetail" title="审核请假" preset="card" style="width:500px">
    <n-descriptions label-placement="left" :column="2" bordered>
      <n-descriptions-item label="学号">{{ currentItem.studentNo }}</n-descriptions-item>
      <n-descriptions-item label="姓名">{{ currentItem.studentName }}</n-descriptions-item>
      <n-descriptions-item label="班级">{{ currentItem.className }}</n-descriptions-item>
      <n-descriptions-item label="类型">{{ currentItem.leaveType }}</n-descriptions-item>
      <n-descriptions-item label="开始日期">{{ currentItem.startDate }}</n-descriptions-item>
      <n-descriptions-item label="结束日期">{{ currentItem.endDate }}</n-descriptions-item>
      <n-descriptions-item label="天数">{{ currentItem.days }}天</n-descriptions-item>
      <n-descriptions-item label="申请时间">{{ currentItem.createTime }}</n-descriptions-item>
      <n-descriptions-item label="请假原因" :span="2">{{ currentItem.reason }}</n-descriptions-item>
    </n-descriptions>
    <n-form style="margin-top:16px">
      <n-form-item label="审核意见">
        <n-input v-model:value="auditComment" type="textarea" placeholder="请输入审核意见" />
      </n-form-item>
    </n-form>
    <template #footer>
      <n-space justify="end">
        <n-button @click="showDetail = false">取消</n-button>
        <n-button type="error" @click="handleReject">驳回</n-button>
        <n-button type="primary" @click="handleApprove">通过</n-button>
      </n-space>
    </template>
  </n-modal>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { useMessage, NButton } from 'naive-ui'
import { getLeavePage, auditLeave } from '@/api/leave'

const message = useMessage()
const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 }); const keyword = ref(''); const auditStatus = ref('待审核')
const showDetail = ref(false); const auditComment = ref(''); const currentItem = ref({})

const columns = [
  { title: '学号', key: 'studentNo' }, { title: '学生', key: 'studentName' },
  { title: '班级', key: 'className' }, { title: '请假类型', key: 'leaveType' },
  { title: '开始日期', key: 'startDate' }, { title: '结束日期', key: 'endDate' },
  { title: '天数', key: 'days' },
  { title: '状态', key: 'auditStatus', type: 'tag', tagMap: { '待审核': { text: '待审核', type: 'warning' }, '已通过': { text: '已通过', type: 'success' }, '已驳回': { text: '已驳回', type: 'error' } } },
  { title: '操作', key: 'actions', render: (row) => row.auditStatus === '待审核' ?
      h(NButton, { size: 'tiny', type: 'primary', onClick: () => openDetail(row) }, { default: () => '审核' }) :
      h('span', { style: 'color:#9ca3af' }, '-') }
]

function openDetail(row) { currentItem.value = row; auditComment.value = ''; showDetail.value = true }

async function fetchList() {
  loading.value = true
  try { const res = await getLeavePage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value, auditStatus: auditStatus.value }); list.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}

async function handleApprove() {
  await auditLeave({ ...currentItem.value, auditStatus: '已通过', auditComment: auditComment.value })
  message.success('已通过'); showDetail.value = false; fetchList()
}
async function handleReject() {
  await auditLeave({ ...currentItem.value, auditStatus: '已驳回', auditComment: auditComment.value })
  message.success('已驳回'); showDetail.value = false; fetchList()
}

function handleSearch() { page.value.current = 1; fetchList() }
onMounted(fetchList)
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; padding-bottom: 16px; border-bottom: 1px solid #f3f4f6; }
.pagination-wrapper { display: flex; justify-content: space-between; align-items: center; margin-top: 16px; padding-top: 16px; border-top: 1px solid #f3f4f6; }
.page-info { font-size: 13px; color: #6b7280; }
</style>
