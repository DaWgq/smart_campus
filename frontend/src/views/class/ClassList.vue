<template>
  <DataTable
    title="班级列表"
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
      <n-input v-model:value="keyword" placeholder="搜索班级名称" clearable style="width:200px" />
    </template>
  </DataTable>

  <n-modal v-model:show="showForm" :title="formTitle" preset="card" style="width:520px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-grid :cols="2" :x-gap="16">
        <n-grid-item><n-form-item label="班级名称" path="className"><n-input v-model:value="form.className" placeholder="请输入班级名称" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="班级编号" path="classCode"><n-input v-model:value="form.classCode" placeholder="请输入班级编号" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="年级"><n-input v-model:value="form.grade" placeholder="请输入年级" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="院系"><n-input v-model:value="form.department" placeholder="请输入院系" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="专业"><n-input v-model:value="form.major" placeholder="请输入专业" /></n-form-item></n-grid-item>
        <n-grid-item><n-form-item label="学生人数"><n-input-number v-model:value="form.studentCount" :min="0" /></n-form-item></n-grid-item>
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
import { getClassPage, saveClass, updateClass, deleteClass } from '@/api/classInfo'
import DataTable from '@/components/DataTable.vue'

const message = useMessage()
const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 }); const keyword = ref('')

const columns = [
  { title: '班级名称', key: 'className' }, { title: '班级编号', key: 'classCode' },
  { title: '年级', key: 'grade' }, { title: '院系', key: 'department' },
  { title: '专业', key: 'major' }, { title: '学生人数', key: 'studentCount' }
]

const showForm = ref(false); const formTitle = ref('新增班级'); const isEdit = ref(false); const submitting = ref(false)
const formRef = ref(null)
const form = ref({ className: '', classCode: '', grade: '', department: '', major: '', studentCount: 0 })
const rules = { className: [{ required: true, message: '请输入班级名称' }], classCode: [{ required: true, message: '请输入班级编号' }] }

async function fetchList() {
  loading.value = true
  try { const res = await getClassPage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value }); list.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
function handleSearch() { page.value.current = 1; fetchList() }
function handleAdd() { isEdit.value = false; formTitle.value = '新增班级'; form.value = { className: '', classCode: '', grade: '', department: '', major: '', studentCount: 0 }; showForm.value = true }
function handleEdit(row) { isEdit.value = true; formTitle.value = '编辑班级'; form.value = { ...row }; showForm.value = true }
async function handleDelete(row) { await deleteClass(row.id); message.success('删除成功'); fetchList() }
async function handleSubmit() {
  try { await formRef.value?.validate() } catch { return }
  submitting.value = true
  try { if (isEdit.value) await updateClass(form.value); else await saveClass(form.value); message.success(isEdit.value ? '更新成功' : '新增成功'); showForm.value = false; fetchList() } finally { submitting.value = false }
}
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
