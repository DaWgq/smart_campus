<template>
  <n-card title="选课管理" :bordered="false" style="border-radius:12px">
    <n-grid :cols="2" :x-gap="16">
      <n-grid-item>
        <n-card title="课程列表" size="small" :bordered="false" style="background:#f9fafb">
          <n-input v-model:value="keyword" placeholder="搜索课程" clearable style="margin-bottom:12px;width:100%"
            @keyup.enter="fetchCourses" />
          <n-data-table :columns="courseCols" :data="courses" :loading="courseLoading" size="small" striped
            :row-key="(row) => row.id" max-height="400" />
        </n-card>
      </n-grid-item>
      <n-grid-item>
        <n-card title="已选课程" size="small" :bordered="false" style="background:#f9fafb">
          <n-data-table :columns="selectedCols" :data="selections" :loading="selectLoading" size="small" striped
            :row-key="(row) => row.id" max-height="400" />
        </n-card>
      </n-grid-item>
    </n-grid>
  </n-card>

  <n-modal v-model:show="showSelect" title="选课" preset="card" style="width:420px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-form-item label="课程"><n-input :value="form.courseName" disabled /></n-form-item>
      <n-form-item label="学生学号" path="studentNo"><n-input v-model:value="form.studentNo" placeholder="请输入学号" /></n-form-item>
      <n-form-item label="学生姓名" path="studentName"><n-input v-model:value="form.studentName" placeholder="请输入姓名" /></n-form-item>
    </n-form>
    <template #footer>
      <n-space justify="end">
        <n-button @click="showSelect = false">取消</n-button>
        <n-button type="primary" :loading="submitting" @click="handleSelect">确定选课</n-button>
      </n-space>
    </template>
  </n-modal>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { useMessage, NButton } from 'naive-ui'
import { getCoursePage } from '@/api/course'
import { getStudentPage } from '@/api/student'
import request from '@/api/request'

const message = useMessage()
const courses = ref([]); const courseLoading = ref(false)
const selections = ref([]); const selectLoading = ref(false)
const keyword = ref('')

const courseCols = [
  { title: '课程名称', key: 'courseName' }, { title: '教师', key: 'teacherName' },
  { title: '学分', key: 'credit' },
  { title: '名额', key: 'id', render: (row) => `${row.selectedCount || 0}/${row.maxStudents || 0}` },
  { title: '操作', key: 'actions', render: (row) => h(NButton, { size: 'tiny', type: 'primary', onClick: () => openSelect(row) }, { default: () => '选课' }) }
]

const selectedCols = [
  { title: '学号', key: 'studentNo' }, { title: '学生', key: 'studentName' },
  { title: '课程', key: 'courseName' },
  { title: '选课时间', key: 'selectTime', render: (row) => row.selectTime ? new Date(row.selectTime).toLocaleDateString() : '' },
  { title: '操作', key: 'actions', render: (row) => h(NButton, { size: 'tiny', type: 'error', onClick: () => cancelSelect(row) }, { default: () => '退课' }) }
]

const showSelect = ref(false); const submitting = ref(false)
const formRef = ref(null)
const form = ref({ courseId: null, courseName: '', studentNo: '', studentName: '' })
const rules = { studentNo: [{ required: true, message: '请输入学号' }], studentName: [{ required: true, message: '请输入姓名' }] }

function openSelect(course) {
  form.value = { courseId: course.id, courseName: course.courseName, studentNo: '', studentName: '' }
  showSelect.value = true
}

async function handleSelect() {
  try { await formRef.value?.validate() } catch { return }
  submitting.value = true
  try {
    const studentRes = await getStudentPage({ current: 1, pageSize: 1, keyword: form.value.studentNo })
    const students = studentRes.data.records
    if (!students || students.length === 0) {
      message.error('未找到该学生，请检查学号')
      return
    }
    const student = students[0]
    await request.post('/course-selection', {
      courseId: form.value.courseId,
      studentId: student.id,
      studentNo: student.studentNo,
      studentName: student.name,
      courseName: form.value.courseName
    })
    message.success('选课成功')
    showSelect.value = false
    fetchSelections()
    fetchCourses()
  } catch (e) {
    message.error(e.message || '选课失败')
  } finally { submitting.value = false }
}

async function cancelSelect(row) {
  await request.delete(`/course-selection/${row.id}`)
  message.success('退课成功')
  fetchSelections()
  fetchCourses()
}

async function fetchCourses() {
  courseLoading.value = true
  try {
    const res = await getCoursePage({ current: 1, pageSize: 50, keyword: keyword.value })
    courses.value = res.data.records
  } finally { courseLoading.value = false }
}

async function fetchSelections() {
  selectLoading.value = true
  try {
    const res = await request.get('/course-selection/page', { params: { current: 1, pageSize: 50 } })
    selections.value = res.data.records
  } finally { selectLoading.value = false }
}

onMounted(() => { fetchCourses(); fetchSelections() })
</script>
