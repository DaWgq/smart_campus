<template>
  <DataTable
    title="学生列表"
    :columns="columns"
    :data="list"
    :loading="loading"
    :total="total"
    :page="page"
    :showAdd="true"
    :showImport="true"
    @search="handleSearch"
    @add="handleAdd"
    @edit="handleEdit"
    @delete="handleDelete"
    @page-change="handlePageChange"
  >
    <template #search>
      <n-input v-model:value="keyword" placeholder="搜索学号/姓名" clearable style="width:200px" />
      <n-select v-model:value="classId" placeholder="全部班级" clearable style="width:160px"
        :options="classOptions" />
      <n-select v-model:value="statusFilter" placeholder="全部状态" clearable style="width:120px"
        :options="[{label:'在读',value:'在读'},{label:'休学',value:'休学'},{label:'毕业',value:'毕业'}]" />
    </template>
  </DataTable>

  <n-modal v-model:show="showForm" :title="formTitle" preset="card" style="width:560px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-grid :cols="2" :x-gap="16">
        <n-grid-item><n-form-item label="学号" path="studentNo"><n-input v-model:value="form.studentNo" placeholder="请输入学号" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="姓名" path="name"><n-input v-model:value="form.name" placeholder="请输入姓名" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="性别"><n-select v-model:value="form.gender" :options="[{label:'男',value:'男'},{label:'女',value:'女'}]" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="年龄"><n-input-number v-model:value="form.age" :min="1" :max="99" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="班级"><n-input v-model:value="form.className" placeholder="请输入班级名称" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="手机号"><n-input v-model:value="form.phone" placeholder="请输入手机号" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="邮箱"><n-input v-model:value="form.email" placeholder="请输入邮箱" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="状态"><n-select v-model:value="form.status" :options="[{label:'在读',value:'在读'},{label:'休学',value:'休学'},{label:'毕业',value:'毕业'}]" /></n-form-item></n-grid-item>
      </n-grid>
      <n-form-item label="地址"><n-input v-model:value="form.address" placeholder="请输入地址" /></n-form-item>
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
import { getStudentPage, saveStudent, updateStudent, deleteStudent } from '@/api/student'
import { getClassList } from '@/api/classInfo'
import DataTable from '@/components/DataTable.vue'

const message = useMessage()
const list = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref({ current: 1, pageSize: 10 })
const keyword = ref('')
const classId = ref(null)
const statusFilter = ref(null)
const classOptions = ref([])

const columns = [
  { title: '学号', key: 'studentNo' },
  { title: '姓名', key: 'name' },
  { title: '性别', key: 'gender' },
  { title: '年龄', key: 'age' },
  { title: '所在班级', key: 'className' },
  { title: '手机号', key: 'phone' },
  { title: '状态', key: 'status', type: 'tag', tagMap: { '在读': { text: '在读', type: 'success' }, '休学': { text: '休学', type: 'warning' }, '毕业': { text: '毕业', type: 'default' } } },
  { title: '创建时间', key: 'createTime', type: 'time' }
]

const showForm = ref(false)
const formTitle = ref('新增学生')
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = ref({ studentNo: '', name: '', gender: '男', age: 18, className: '', phone: '', email: '', address: '', status: '在读' })
const rules = {
  studentNo: [{ required: true, message: '请输入学号' }],
  name: [{ required: true, message: '请输入姓名' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getStudentPage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value, classId: classId.value, status: statusFilter.value })
    list.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

async function loadClassOptions() {
  try {
    const res = await getClassList()
    classOptions.value = (res.data || []).map(c => ({ label: c.className, value: c.id }))
  } catch {}
}

function handleSearch() { page.value.current = 1; fetchList() }
function handleAdd() { isEdit.value = false; formTitle.value = '新增学生'; form.value = { studentNo: '', name: '', gender: '男', age: 18, className: '', phone: '', email: '', address: '', status: '在读' }; showForm.value = true }
function handleEdit(row) { isEdit.value = true; formTitle.value = '编辑学生'; form.value = { ...row }; showForm.value = true }
async function handleDelete(row) { await deleteStudent(row.id); message.success('删除成功'); fetchList() }
async function handleSubmit() {
  try { await formRef.value?.validate() } catch { return }
  submitting.value = true
  try {
    if (isEdit.value) await updateStudent(form.value); else await saveStudent(form.value)
    message.success(isEdit.value ? '更新成功' : '新增成功')
    showForm.value = false; fetchList()
  } finally { submitting.value = false }
}
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(() => { fetchList(); loadClassOptions() })
</script>
