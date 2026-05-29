<template>
  <n-card title="请假申请" :bordered="false" style="border-radius:12px">
    <n-button type="primary" size="small" style="margin-bottom:16px" @click="handleAdd">
      <template #icon><n-icon><AddOutline /></n-icon></template>
      新增请假
    </n-button>
    <n-data-table :columns="columns" :data="list" :loading="loading" :bordered="false" striped :row-key="(row) => row.id" />
    <div class="pagination-wrapper">
      <div class="page-info">共 {{ total }} 条记录</div>
      <n-pagination :page="page.current" :page-size="page.pageSize" :item-count="total" @update:page="p => { page.current = p; fetchList() }" />
    </div>
  </n-card>

  <n-modal v-model:show="showForm" title="请假申请" preset="card" style="width:520px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-grid :cols="2" :x-gap="16">
        <n-grid-item><n-form-item label="学号" path="studentNo"><n-input v-model:value="form.studentNo" placeholder="请输入学号" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="姓名" path="studentName"><n-input v-model:value="form.studentName" placeholder="请输入姓名" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="班级"><n-input v-model:value="form.className" placeholder="请输入班级" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="请假类型"><n-select v-model:value="form.leaveType" :options="[{label:'事假',value:'事假'},{label:'病假',value:'病假'},{label:'公假',value:'公假'},{label:'其他',value:'其他'}]" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="开始日期"><n-date-picker v-model:value="form.startDate" type="date" style="width:100%" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="结束日期"><n-date-picker v-model:value="form.endDate" type="date" style="width:100%" /></n-form-item></n-grid-item>
        <n-grid-item :span="2"><n-form-item label="请假天数"><n-input-number v-model:value="form.days" :min="1" /></n-form-item></n-grid-item>
      </n-grid>
      <n-form-item label="请假原因" path="reason"><n-input v-model:value="form.reason" type="textarea" placeholder="请输入请假原因" /></n-form-item>
    </n-form>
    <template #footer>
      <n-space justify="end">
        <n-button @click="showForm = false">取消</n-button>
        <n-button type="primary" :loading="submitting" @click="handleSubmit">提交申请</n-button>
      </n-space>
    </template>
  </n-modal>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useMessage } from 'naive-ui'
import { AddOutline } from '@vicons/ionicons5'
import { getLeavePage, saveLeave } from '@/api/leave'

const message = useMessage()
const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 })

const columns = [
  { title: '学号', key: 'studentNo' }, { title: '学生', key: 'studentName' },
  { title: '班级', key: 'className' }, { title: '请假类型', key: 'leaveType' },
  { title: '开始日期', key: 'startDate' }, { title: '结束日期', key: 'endDate' },
  { title: '天数', key: 'days' },
  { title: '审核状态', key: 'auditStatus', type: 'tag', tagMap: { '待审核': { text: '待审核', type: 'warning' }, '已通过': { text: '已通过', type: 'success' }, '已驳回': { text: '已驳回', type: 'error' } } }
]

const showForm = ref(false); const submitting = ref(false)
const formRef = ref(null)
const form = ref({ studentNo: '', studentName: '', className: '', leaveType: '事假', reason: '', startDate: Date.now(), endDate: Date.now(), days: 1 })
const rules = { studentNo: [{ required: true, message: '请输入学号' }], studentName: [{ required: true, message: '请输入姓名' }], reason: [{ required: true, message: '请输入请假原因' }] }

async function fetchList() {
  loading.value = true
  try { const res = await getLeavePage({ current: page.value.current, pageSize: page.value.pageSize }); list.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
function handleAdd() { form.value = { studentNo: '', studentName: '', className: '', leaveType: '事假', reason: '', startDate: Date.now(), endDate: Date.now(), days: 1 }; showForm.value = true }
async function handleSubmit() {
  try { await formRef.value?.validate() } catch { return }
  submitting.value = true
  try {
    const payload = {
      ...form.value,
      startDate: form.value.startDate ? new Date(form.value.startDate).toISOString().split('T')[0] : '',
      endDate: form.value.endDate ? new Date(form.value.endDate).toISOString().split('T')[0] : ''
    }
    await saveLeave(payload)
    message.success('提交成功'); showForm.value = false; fetchList()
  } finally { submitting.value = false }
}
onMounted(fetchList)
</script>

<style scoped>
.pagination-wrapper { display: flex; justify-content: space-between; align-items: center; margin-top: 16px; padding-top: 16px; border-top: 1px solid #f3f4f6; }
.page-info { font-size: 13px; color: #6b7280; }
</style>
