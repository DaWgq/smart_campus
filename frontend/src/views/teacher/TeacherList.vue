<template>
  <DataTable
    title="教师列表"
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
      <n-input v-model:value="keyword" placeholder="搜索教师编号/姓名" clearable style="width:200px" />
    </template>
  </DataTable>

  <n-modal v-model:show="showForm" :title="formTitle" preset="card" style="width:520px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-grid :cols="2" :x-gap="16">
        <n-grid-item><n-form-item label="教师编号" path="teacherNo"><n-input v-model:value="form.teacherNo" placeholder="请输入编号" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="姓名" path="name"><n-input v-model:value="form.name" placeholder="请输入姓名" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="性别"><n-select v-model:value="form.gender" :options="[{label:'男',value:'男'},{label:'女',value:'女'}]" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="年龄"><n-input-number v-model:value="form.age" :min="1" :max="99" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="职称"><n-input v-model:value="form.title" placeholder="请输入职称" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="院系"><n-input v-model:value="form.department" placeholder="请输入院系" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="手机号"><n-input v-model:value="form.phone" placeholder="请输入手机号" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="邮箱"><n-input v-model:value="form.email" placeholder="请输入邮箱" /></n-form-item></n-grid-item>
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
import { getTeacherPage, saveTeacher, updateTeacher, deleteTeacher } from '@/api/teacher'
import DataTable from '@/components/DataTable.vue'

const message = useMessage()
const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 }); const keyword = ref('')

const columns = [
  { title: '教师编号', key: 'teacherNo' }, { title: '姓名', key: 'name' },
  { title: '性别', key: 'gender' }, { title: '年龄', key: 'age' },
  { title: '职称', key: 'title' }, { title: '院系', key: 'department' },
  { title: '手机号', key: 'phone' }, { title: '邮箱', key: 'email' },
  { title: '状态', key: 'status', type: 'tag', tagMap: { '在职': { text: '在职', type: 'success' }, '离职': { text: '离职', type: 'error' } } }
]

const showForm = ref(false); const formTitle = ref('新增教师'); const isEdit = ref(false); const submitting = ref(false)
const formRef = ref(null)
const form = ref({ teacherNo: '', name: '', gender: '男', age: 30, title: '', department: '', phone: '', email: '', status: '在职' })
const rules = { teacherNo: [{ required: true, message: '请输入教师编号' }], name: [{ required: true, message: '请输入姓名' }] }

async function fetchList() {
  loading.value = true
  try { const res = await getTeacherPage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value }); list.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
function handleSearch() { page.value.current = 1; fetchList() }
function handleAdd() { isEdit.value = false; formTitle.value = '新增教师'; form.value = { teacherNo: '', name: '', gender: '男', age: 30, title: '', department: '', phone: '', email: '', status: '在职' }; showForm.value = true }
function handleEdit(row) { isEdit.value = true; formTitle.value = '编辑教师'; form.value = { ...row }; showForm.value = true }
async function handleDelete(row) { await deleteTeacher(row.id); message.success('删除成功'); fetchList() }
async function handleSubmit() {
  try { await formRef.value?.validate() } catch { return }
  submitting.value = true
  try { if (isEdit.value) await updateTeacher(form.value); else await saveTeacher(form.value); message.success(isEdit.value ? '更新成功' : '新增成功'); showForm.value = false; fetchList() } finally { submitting.value = false }
}
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
