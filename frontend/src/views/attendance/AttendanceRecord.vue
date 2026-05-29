<template>
  <DataTable
    title="考勤登记"
    :columns="columns"
    :data="list"
    :loading="loading"
    :total="total"
    :page="page"
    :showAdd="true"
    @search="handleSearch"
    @add="handleAdd"
    @edit="handleEdit"
    @delete="handleDelete"
    @page-change="handlePageChange"
  >
    <template #search>
      <n-input v-model:value="keyword" placeholder="搜索学号/姓名" clearable style="width:200px" />
    </template>
  </DataTable>

  <n-modal v-model:show="showForm" :title="formTitle" preset="card" style="width:500px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-grid :cols="2" :x-gap="16">
        <n-grid-item><n-form-item label="学生学号" path="studentNo"><n-input v-model:value="form.studentNo" placeholder="请输入学号" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="学生姓名" path="studentName"><n-input v-model:value="form.studentName" placeholder="请输入姓名" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="课程名称"><n-input v-model:value="form.courseName" placeholder="请输入课程" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="考勤日期" path="attendDate"><n-date-picker v-model:value="form.attendDate" type="date" style="width:100%" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="节次"><n-input v-model:value="form.period" placeholder="如: 第1-2节" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="状态"><n-select v-model:value="form.status" :options="statusOptions" /></n-form-item></n-grid-item>
      </n-grid>
      <n-form-item label="备注"><n-input v-model:value="form.remark" type="textarea" placeholder="请输入备注" /></n-form-item>
    </n-form>
    <template #footer>
      <n-space justify="end">
        <n-button @click="showForm = false">取消</n-button>
        <n-button type="primary" :loading="submitting" @click="handleSubmit">确定</n-button>
      </n-space>
    </template>
  </n-modal>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useMessage } from 'naive-ui'
import { getAttendancePage, saveAttendance, updateAttendance, deleteAttendance } from '@/api/attendance'
import DataTable from '@/components/DataTable.vue'

const message = useMessage()
const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 }); const keyword = ref('')

const statusOptions = [
  { label: '出勤', value: '出勤' }, { label: '迟到', value: '迟到' }, { label: '早退', value: '早退' },
  { label: '缺勤', value: '缺勤' }, { label: '请假', value: '请假' }
]

const columns = [
  { title: '学号', key: 'studentNo' }, { title: '学生', key: 'studentName' },
  { title: '课程', key: 'courseName' }, { title: '日期', key: 'attendDate' },
  { title: '节次', key: 'period' },
  { title: '状态', key: 'status', type: 'tag', tagMap: {
    '出勤': { text: '出勤', type: 'success' }, '迟到': { text: '迟到', type: 'warning' },
    '早退': { text: '早退', type: 'warning' }, '缺勤': { text: '缺勤', type: 'error' },
    '请假': { text: '请假', type: 'info' }
  }}
]

const showForm = ref(false); const formTitle = ref('新增考勤'); const isEdit = ref(false); const submitting = ref(false)
const formRef = ref(null)
const form = ref({ studentNo: '', studentName: '', courseName: '', attendDate: Date.now(), period: '', status: '出勤', remark: '' })
const rules = { studentNo: [{ required: true, message: '请输入学号' }], studentName: [{ required: true, message: '请输入姓名' }], attendDate: [{ required: true, message: '请选择日期' }] }

async function fetchList() {
  loading.value = true
  try { const res = await getAttendancePage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value }); list.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
function handleSearch() { page.value.current = 1; fetchList() }
function handleAdd() { isEdit.value = false; formTitle.value = '新增考勤'; form.value = { studentNo: '', studentName: '', courseName: '', attendDate: Date.now(), period: '', status: '出勤', remark: '' }; showForm.value = true }
function handleEdit(row) { isEdit.value = true; formTitle.value = '编辑考勤'; form.value = { ...row, attendDate: row.attendDate ? new Date(row.attendDate).getTime() : Date.now() }; showForm.value = true }
async function handleDelete(row) { await deleteAttendance(row.id); message.success('删除成功'); fetchList() }
async function handleSubmit() {
  try { await formRef.value?.validate() } catch { return }
  submitting.value = true
  try {
    const payload = { ...form.value, attendDate: form.value.attendDate ? new Date(form.value.attendDate).toISOString().split('T')[0] : '' }
    if (isEdit.value) await updateAttendance(payload); else await saveAttendance(payload)
    message.success(isEdit.value ? '更新成功' : '新增成功'); showForm.value = false; fetchList()
  } finally { submitting.value = false }
}
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
