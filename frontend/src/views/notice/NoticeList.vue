<template>
  <DataTable
    title="公告列表"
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
      <n-input v-model:value="keyword" placeholder="搜索公告标题" clearable style="width:200px" />
    </template>
  </DataTable>

  <n-modal v-model:show="showForm" :title="formTitle" preset="card" style="width:600px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-form-item label="公告标题" path="title">
        <n-input v-model:value="form.title" placeholder="请输入公告标题" />
      </n-form-item>
      <n-form-item label="发布部门">
        <n-input v-model:value="form.publisherDept" placeholder="请输入发布部门" />
      </n-form-item>
      <n-form-item label="公告内容" path="content">
        <n-input v-model:value="form.content" type="textarea" :rows="6" placeholder="请输入公告内容" />
      </n-form-item>
      <n-form-item label="置顶">
        <n-switch v-model:value="form.isTop" :checked-value="1" :unchecked-value="0" />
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
import { getNoticePage, saveNotice, updateNotice, deleteNotice } from '@/api/notice'
import DataTable from '@/components/DataTable.vue'

const message = useMessage()
const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref({ current: 1, pageSize: 10 }); const keyword = ref('')

const columns = [
  { title: '标题', key: 'title' }, { title: '发布部门', key: 'publisherDept' },
  { title: '发布人', key: 'publisherName' }, { title: '发布时间', key: 'publishTime', type: 'time' },
  { title: '置顶', key: 'isTop', type: 'tag', tagMap: { 1: { text: '是', type: 'info' }, 0: { text: '否', type: 'default' } } },
  { title: '状态', key: 'status', type: 'tag', tagMap: { '已发布': { text: '已发布', type: 'success' }, '草稿': { text: '草稿', type: 'warning' } } }
]

const showForm = ref(false); const formTitle = ref('发布公告'); const isEdit = ref(false); const submitting = ref(false)
const formRef = ref(null)
const form = ref({ title: '', content: '', publisherDept: '教务处', isTop: 0, status: '已发布' })
const rules = { title: [{ required: true, message: '请输入公告标题' }], content: [{ required: true, message: '请输入公告内容' }] }

async function fetchList() {
  loading.value = true
  try { const res = await getNoticePage({ current: page.value.current, pageSize: page.value.pageSize, keyword: keyword.value }); list.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
function handleSearch() { page.value.current = 1; fetchList() }
function handleAdd() { isEdit.value = false; formTitle.value = '发布公告'; form.value = { title: '', content: '', publisherDept: '教务处', isTop: 0, status: '已发布' }; showForm.value = true }
function handleEdit(row) { isEdit.value = true; formTitle.value = '编辑公告'; form.value = { ...row }; showForm.value = true }
async function handleDelete(row) { await deleteNotice(row.id); message.success('删除成功'); fetchList() }
async function handleSubmit() {
  try { await formRef.value?.validate() } catch { return }
  submitting.value = true
  try { if (isEdit.value) await updateNotice(form.value); else await saveNotice(form.value); message.success(isEdit.value ? '更新成功' : '发布成功'); showForm.value = false; fetchList() } finally { submitting.value = false }
}
function handlePageChange(p) { page.value.current = p; fetchList() }
onMounted(fetchList)
</script>
