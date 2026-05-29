<template>
  <DataTable
    title="学籍信息"
    :columns="columns"
    :data="list"
    :loading="loading"
    :total="total"
    :page="page"
    @search="handleSearch"
    @edit="handleEdit"
    @page-change="handlePageChange"
  >
    <template #search>
      <n-input v-model:value="keyword" placeholder="搜索学号/姓名" clearable style="width:200px" />
    </template>
  </DataTable>

  <n-modal v-model:show="showForm" title="编辑学籍信息" preset="card" style="width:560px">
    <n-form ref="formRef" :model="form" label-placement="left" label-width="80">
      <n-grid :cols="2" :x-gap="16">
        <n-grid-item><n-form-item label="学号"><n-input v-model:value="form.studentNo" disabled /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="姓名"><n-input v-model:value="form.name" disabled /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="性别"><n-input v-model:value="form.gender" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="年龄"><n-input-number v-model:value="form.age" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="身份证号"><n-input v-model:value="form.idCard" placeholder="请输入身份证号" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="班级"><n-input v-model:value="form.className" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="入学日期"><n-date-picker v-model:value="form.enrollDate" type="date" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="手机号"><n-input v-model:value="form.phone" /></n-form-item></n-grid-item>
      </n-grid>
      <n-form-item label="地址"><n-input v-model:value="form.address" /></n-form-item>
    </n-form>
    <template #footer>
      <n-space justify="end">
        <n-button @click="showForm = false">取消</n-button>
        <n-button type="primary" :loading="submitting" @click="handleSubmit">保存</n-button>
      </n-space>
    </template>
  </n-modal>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useMessage } from 'naive-ui'
import { getStudentPage, updateStudent } from '@/api/student'
import DataTable from '@/components/DataTable.vue'

const message = useMessage()
const list = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref({ current: 1, pageSize: 10 })
const keyword = ref('')

const columns = [
  { title: '学号', key: 'studentNo' },
  { title: '姓名', key: 'name' },
  { title: '性别', key: 'gender' },
  { title: '年龄', key: 'age' },
  { title: '身份证号', key: 'idCard' },
  { title: '班级', key: 'className' },
  { title: '入学日期', key: 'enrollDate' },
  { title: '状态', key: 'status', type: 'tag', tagMap: { '在读': { text: '在读', type: 'success' }, '休学': { text: '休学', type: 'warning' } } }
]

const showForm = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = ref({})

function handleEdit(row) { form.value = { ...row }; showForm.value = true }
async function handleSubmit() {
  submitting.value = true
  try {
    await updateStudent(form.value)
    message.success('保存成功')
    showForm.value = false; fetchList()
  } finally { submitting.value = false }
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getStudentPage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value })
    list.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function handleSearch() { page.value.current = 1; fetchList() }
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
