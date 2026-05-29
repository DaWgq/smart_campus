<template>
  <n-card title="菜单管理" :bordered="false" style="border-radius:12px">
    <n-space style="margin-bottom:16px">
      <n-button type="primary" size="small" @click="handleAdd(null)">
        <template #icon><n-icon><AddOutline /></n-icon></template>
        新增根菜单
      </n-button>
    </n-space>
    <n-data-table :columns="columns" :data="menuTree" :loading="loading" row-key="id"
      default-expand-all :bordered="false" />
  </n-card>

  <n-modal v-model:show="showForm" :title="formTitle" preset="card" style="width:500px">
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
      <n-form-item label="上级菜单">
        <n-tree-select :options="menuTreeOptions" :value="form.parentId"
          @update:value="v => form.parentId = v"
          label-field="label" key-field="value" children-field="children"
          placeholder="选择上级菜单(可选)" clearable />
      </n-form-item>
      <n-form-item label="菜单名称" path="menuName">
        <n-input v-model:value="form.menuName" placeholder="请输入菜单名称" />
      </n-form-item>
      <n-form-item label="图标">
        <n-input v-model:value="form.icon" placeholder="请输入图标名称" />
      </n-form-item>
      <n-form-item label="路由路径">
        <n-input v-model:value="form.path" placeholder="请输入路由路径" />
      </n-form-item>
      <n-form-item label="排序">
        <n-input-number v-model:value="form.sortOrder" :min="0" />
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
import { ref, onMounted, computed, h } from 'vue'
import { useMessage, NButton } from 'naive-ui'
import { AddOutline } from '@vicons/ionicons5'
import { getMenuTree, getMenuList, saveMenu, updateMenu, deleteMenu } from '@/api/sysMenu'

const message = useMessage()
const loading = ref(false)
const allMenus = ref([])
const menuTree = ref([])

const columns = [
  { title: '菜单名称', key: 'menuName', width: 180 },
  { title: '图标', key: 'icon', width: 120 },
  { title: '路由路径', key: 'path', width: 180 },
  { title: '排序', key: 'sortOrder', width: 70 },
  { title: '状态', key: 'status', width: 80, render: (row) => row.status === 1 ? '正常' : '禁用' },
  {
    title: '操作', key: 'actions', width: 220,
    render: (row) => h('span', { style: 'display:flex;gap:8px' }, [
      h(NButton, { text: true, type: 'primary', size: 'small', onClick: () => handleEdit(row) }, { default: () => '编辑' }),
      h(NButton, { text: true, type: 'info', size: 'small', onClick: () => handleAdd(row) }, { default: () => '新增子菜单' }),
      h(NButton, { text: true, type: 'error', size: 'small', onClick: () => handleDelete(row) }, { default: () => '删除' })
    ])
  }
]

function toTree(list, parentId = 0) {
  return list.filter(m => m.parentId === parentId).map(m => ({
    ...m, children: toTree(list, m.id) || []
  }))
}

async function fetchData() {
  loading.value = true
  try {
    const res1 = await getMenuList()
    allMenus.value = res1.data || []
    menuTree.value = toTree(allMenus.value)
  } finally { loading.value = false }
}

const menuTreeOptions = computed(() => {
  function build(items) {
    return items.map(m => ({ label: m.menuName, value: m.id, children: m.children ? build(m.children) : [] }))
  }
  return [{ label: '根节点', value: 0, children: build(menuTree.value) }]
})

const showForm = ref(false)
const formTitle = ref('新增菜单')
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = ref({ parentId: 0, menuName: '', icon: '', path: '', sortOrder: 0, status: 1, menuType: 'menu' })
const rules = { menuName: [{ required: true, message: '请输入菜单名称' }] }

function handleAdd(parent) {
  isEdit.value = false
  formTitle.value = parent ? `新增子菜单 (${parent.menuName})` : '新增菜单'
  form.value = { parentId: parent ? parent.id : 0, menuName: '', icon: '', path: '', sortOrder: 0, status: 1, menuType: 'menu' }
  showForm.value = true
}

function handleEdit(row) {
  isEdit.value = true
  formTitle.value = '编辑菜单'
  form.value = { ...row, parentId: row.parentId || 0 }
  showForm.value = true
}

async function handleDelete(row) {
  await deleteMenu(row.id)
  message.success('删除成功')
  fetchData()
}

async function handleSubmit() {
  try { await formRef.value?.validate() } catch { return }
  const payload = { ...form.value, parentId: form.value.parentId || 0 }
  submitting.value = true
  try {
    if (isEdit.value) await updateMenu(payload); else await saveMenu(payload)
    message.success(isEdit.value ? '更新成功' : '新增成功')
    showForm.value = false; fetchData()
  } finally { submitting.value = false }
}

onMounted(fetchData)
</script>
