<template>
  <DataTable
    title="角色管理"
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
      <n-input v-model:value="keyword" placeholder="搜索角色名称" clearable style="width:200px" />
    </template>
  </DataTable>

  <n-modal v-model:show="showForm" :title="formTitle" preset="card" style="width:500px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-form-item label="角色名称" path="roleName">
        <n-input v-model:value="form.roleName" placeholder="请输入角色名称" />
      </n-form-item>
      <n-form-item label="角色编码" path="roleCode">
        <n-input v-model:value="form.roleCode" :disabled="isEdit" placeholder="请输入角色编码" />
      </n-form-item>
      <n-form-item label="描述">
        <n-input v-model:value="form.description" type="textarea" placeholder="请输入描述" />
      </n-form-item>
      <n-form-item label="状态">
        <n-switch v-model:value="form.status" :checked-value="1" :unchecked-value="0" />
      </n-form-item>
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
import { getRolePage, saveRole, updateRole, deleteRole } from '@/api/sysRole'
import DataTable from '@/components/DataTable.vue'

const message = useMessage()
const list = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref({ current: 1, pageSize: 10 })
const keyword = ref('')

const columns = [
  { title: '角色名称', key: 'roleName' },
  { title: '角色编码', key: 'roleCode' },
  { title: '描述', key: 'description' },
  { title: '状态', key: 'status', type: 'tag', tagMap: { 1: { text: '正常', type: 'success' }, 0: { text: '禁用', type: 'error' } } },
  { title: '创建时间', key: 'createTime', type: 'time' }
]

const showForm = ref(false)
const formTitle = ref('新增角色')
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = ref({ roleName: '', roleCode: '', description: '', status: 1 })
const rules = {
  roleName: [{ required: true, message: '请输入角色名称' }],
  roleCode: [{ required: true, message: '请输入角色编码' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getRolePage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value })
    list.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function handleSearch() { page.value.current = 1; fetchList() }
function handleAdd() { isEdit.value = false; formTitle.value = '新增角色'; form.value = { roleName: '', roleCode: '', description: '', status: 1 }; showForm.value = true }
function handleEdit(row) { isEdit.value = true; formTitle.value = '编辑角色'; form.value = { ...row }; showForm.value = true }
async function handleDelete(row) { await deleteRole(row.id); message.success('删除成功'); fetchList() }
async function handleSubmit() {
  try { await formRef.value?.validate() } catch { return }
  submitting.value = true
  try {
    if (isEdit.value) await updateRole(form.value); else await saveRole(form.value)
    message.success(isEdit.value ? '更新成功' : '新增成功')
    showForm.value = false; fetchList()
  } finally { submitting.value = false }
}
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
