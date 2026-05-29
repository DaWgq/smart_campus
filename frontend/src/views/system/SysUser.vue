<template>
  <DataTable
    title="用户管理"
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
      <n-input v-model:value="keyword" placeholder="搜索用户名/昵称" clearable style="width:200px" />
    </template>
  </DataTable>

  <n-modal v-model:show="showForm" :title="formTitle" preset="card" style="width:520px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-form-item label="用户名" path="username">
        <n-input v-model:value="form.username" :disabled="isEdit" placeholder="请输入用户名" />
      </n-form-item>
      <n-form-item label="昵称" path="nickname">
        <n-input v-model:value="form.nickname" placeholder="请输入昵称" />
      </n-form-item>
      <n-form-item v-if="!isEdit" label="密码" path="password">
        <n-input v-model:value="form.password" type="password" placeholder="请输入密码" />
      </n-form-item>
      <n-form-item label="邮箱">
        <n-input v-model:value="form.email" placeholder="请输入邮箱" />
      </n-form-item>
      <n-form-item label="手机号">
        <n-input v-model:value="form.phone" placeholder="请输入手机号" />
      </n-form-item>
      <n-form-item label="状态">
        <n-switch v-model:value="form.status" :checked-value="1" :unchecked-value="0" checked-text="正常" unchecked-text="禁用" />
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
import { getUserPage, saveUser, updateUser, deleteUser } from '@/api/sysUser'
import DataTable from '@/components/DataTable.vue'

const message = useMessage()
const list = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref({ current: 1, pageSize: 10 })
const keyword = ref('')

const columns = [
  { title: '用户名', key: 'username' },
  { title: '昵称', key: 'nickname' },
  { title: '邮箱', key: 'email' },
  { title: '手机号', key: 'phone' },
  { title: '状态', key: 'status', type: 'tag', tagMap: { 1: { text: '正常', type: 'success' }, 0: { text: '禁用', type: 'error' } } },
  { title: '创建时间', key: 'createTime', type: 'time' }
]

const showForm = ref(false)
const formTitle = ref('新增用户')
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = ref({ username: '', nickname: '', password: '', email: '', phone: '', status: 1 })
const rules = {
  username: [{ required: true, message: '请输入用户名' }],
  nickname: [{ required: true, message: '请输入昵称' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur', validator: (_, v) => isEdit.value || !!v }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getUserPage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value.current = 1
  fetchList()
}

function handleAdd() {
  isEdit.value = false
  formTitle.value = '新增用户'
  form.value = { username: '', nickname: '', password: '', email: '', phone: '', status: 1 }
  showForm.value = true
}

function handleEdit(row) {
  isEdit.value = true
  formTitle.value = '编辑用户'
  form.value = { ...row, password: '' }
  showForm.value = true
}

async function handleDelete(row) {
  await deleteUser(row.id)
  message.success('删除成功')
  fetchList()
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch { return }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateUser(form.value)
    } else {
      await saveUser(form.value)
    }
    message.success(isEdit.value ? '更新成功' : '新增成功')
    showForm.value = false
    fetchList()
  } finally {
    submitting.value = false
  }
}

function handlePageChange(p) {
  page.value.current = p
  fetchList()
}

onMounted(fetchList)
</script>
