<template>
  <DataTable
    title="课程列表"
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
      <n-input v-model:value="keyword" placeholder="搜索课程名称" clearable style="width:200px" />
    </template>
  </DataTable>

  <n-modal v-model:show="showForm" :title="formTitle" preset="card" style="width:520px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-grid :cols="2" :x-gap="16">
        <n-grid-item><n-form-item label="课程名称" path="courseName"><n-input v-model:value="form.courseName" placeholder="请输入课程名称" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="课程编号" path="courseCode"><n-input v-model:value="form.courseCode" placeholder="请输入课程编号" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="学分"><n-input-number v-model:value="form.credit" :min="0" :step="0.5" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="课时"><n-input-number v-model:value="form.hours" :min="0" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="授课教师"><n-input v-model:value="form.teacherName" placeholder="请输入教师姓名" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="学期"><n-input v-model:value="form.semester" placeholder="如: 2024-2025-1" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="最大人数"><n-input-number v-model:value="form.maxStudents" :min="0" /></n-form-item></n-grid-item>
      </n-grid>
      <n-form-item label="课程描述"><n-input v-model:value="form.description" type="textarea" placeholder="请输入课程描述" /></n-form-item>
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
import { getCoursePage, saveCourse, updateCourse, deleteCourse } from '@/api/course'
import DataTable from '@/components/DataTable.vue'

const message = useMessage()
const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 }); const keyword = ref('')

const columns = [
  { title: '课程名称', key: 'courseName' }, { title: '课程编号', key: 'courseCode' },
  { title: '学分', key: 'credit' }, { title: '课时', key: 'hours' },
  { title: '授课教师', key: 'teacherName' }, { title: '学期', key: 'semester' },
  { title: '已选/最大', key: 'id', render: (row) => `${row.selectedCount || 0}/${row.maxStudents || 0}` },
  { title: '创建时间', key: 'createTime', type: 'time' }
]

const showForm = ref(false); const formTitle = ref('新增课程'); const isEdit = ref(false); const submitting = ref(false)
const formRef = ref(null)
const form = ref({ courseName: '', courseCode: '', credit: 0, hours: 0, teacherName: '', semester: '', maxStudents: 50, description: '' })
const rules = { courseName: [{ required: true, message: '请输入课程名称' }], courseCode: [{ required: true, message: '请输入课程编号' }] }

async function fetchList() {
  loading.value = true
  try { const res = await getCoursePage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value }); list.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
function handleSearch() { page.value.current = 1; fetchList() }
function handleAdd() { isEdit.value = false; formTitle.value = '新增课程'; form.value = { courseName: '', courseCode: '', credit: 3, hours: 48, teacherName: '', semester: '', maxStudents: 50, description: '' }; showForm.value = true }
function handleEdit(row) { isEdit.value = true; formTitle.value = '编辑课程'; form.value = { ...row }; showForm.value = true }
async function handleDelete(row) { await deleteCourse(row.id); message.success('删除成功'); fetchList() }
async function handleSubmit() {
  try { await formRef.value?.validate() } catch { return }
  submitting.value = true
  try { if (isEdit.value) await updateCourse(form.value); else await saveCourse(form.value); message.success(isEdit.value ? '更新成功' : '新增成功'); showForm.value = false; fetchList() } finally { submitting.value = false }
}
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
