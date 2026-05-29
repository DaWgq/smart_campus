<template>
  <DataTable
    title="成绩录入"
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
        <n-grid-item><n-form-item label="学号" path="studentNo"><n-input v-model:value="form.studentNo" placeholder="请输入学号" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="学生姓名" path="studentName"><n-input v-model:value="form.studentName" placeholder="请输入姓名" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="课程名称" path="courseName"><n-input v-model:value="form.courseName" placeholder="请输入课程" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="学期"><n-input v-model:value="form.semester" placeholder="请输入学期" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="平时成绩"><n-input-number v-model:value="form.regularScore" :min="0" :max="100" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="考试成绩"><n-input-number v-model:value="form.examScore" :min="0" :max="100" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="总成绩"><n-input-number v-model:value="form.totalScore" :min="0" :max="100" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="绩点"><n-input-number v-model:value="form.gradePoint" :min="0" :max="4" :step="0.1" /></n-form-item></n-grid-item>
      </n-grid>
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
import { getScorePage, saveScore, updateScore, deleteScore } from '@/api/score'
import DataTable from '@/components/DataTable.vue'

const message = useMessage()
const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 }); const keyword = ref('')

const columns = [
  { title: '学号', key: 'studentNo' }, { title: '学生', key: 'studentName' },
  { title: '课程', key: 'courseName' }, { title: '平时成绩', key: 'regularScore' },
  { title: '考试成绩', key: 'examScore' }, { title: '总成绩', key: 'totalScore' },
  { title: '绩点', key: 'gradePoint' }, { title: '学期', key: 'semester' }
]

const showForm = ref(false); const formTitle = ref('录入成绩'); const isEdit = ref(false); const submitting = ref(false)
const formRef = ref(null)
const form = ref({ studentNo: '', studentName: '', courseName: '', semester: '', regularScore: 0, examScore: 0, totalScore: 0, gradePoint: 0 })
const rules = { studentNo: [{ required: true, message: '请输入学号' }], courseName: [{ required: true, message: '请输入课程名称' }] }

async function fetchList() {
  loading.value = true
  try { const res = await getScorePage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value }); list.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
function handleSearch() { page.value.current = 1; fetchList() }
function handleAdd() { isEdit.value = false; formTitle.value = '录入成绩'; form.value = { studentNo: '', studentName: '', courseName: '', semester: '', regularScore: 0, examScore: 0, totalScore: 0, gradePoint: 0 }; showForm.value = true }
function handleEdit(row) { isEdit.value = true; formTitle.value = '编辑成绩'; form.value = { ...row }; showForm.value = true }
async function handleDelete(row) { await deleteScore(row.id); message.success('删除成功'); fetchList() }
async function handleSubmit() {
  try { await formRef.value?.validate() } catch { return }
  submitting.value = true
  try { if (isEdit.value) await updateScore(form.value); else await saveScore(form.value); message.success(isEdit.value ? '更新成功' : '录入成功'); showForm.value = false; fetchList() } finally { submitting.value = false }
}
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
