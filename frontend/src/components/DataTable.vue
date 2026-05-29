<template>
  <n-card :title="title" :bordered="false" style="border-radius:12px" class="data-table-card">
    <template #header-extra v-if="$slots.extra">
      <slot name="extra" />
    </template>

    <div class="toolbar">
      <div class="toolbar-left">
        <slot name="search" />
        <n-button type="primary" size="small" ghost @click="$emit('search')">查询</n-button>
      </div>
      <n-space>
        <n-button v-if="showImport" size="small" @click="$emit('import')">批量导入</n-button>
        <n-button v-if="showAdd" type="primary" size="small" @click="$emit('add')">
          <template #icon><n-icon><AddOutline /></n-icon></template>
          新增
        </n-button>
      </n-space>
    </div>

    <n-data-table
      :columns="tableColumns"
      :data="data"
      :loading="loading"
      :bordered="false"
      :single-line="false"
      :row-key="(row) => row.id"
      striped
    />

    <div class="pagination-wrapper">
      <div class="page-info">共 {{ total }} 条记录 第 {{ page.current }} / {{ maxPage }} 页</div>
      <n-pagination
        :page="page.current"
        :page-size="page.pageSize"
        :item-count="total"
        :page-slot="5"
        @update:page="p => $emit('page-change', p)"
      />
    </div>
  </n-card>
</template>

<script setup>
import { computed, h } from 'vue'
import { NButton, NTag, NIcon } from 'naive-ui'
import { AddOutline } from '@vicons/ionicons5'
import dayjs from 'dayjs'

const props = defineProps({
  title: String,
  columns: Array,
  data: Array,
  loading: Boolean,
  total: { type: Number, default: 0 },
  page: { type: Object, default: () => ({ current: 1, pageSize: 10 }) },
  showAdd: Boolean,
  showImport: Boolean,
  showActions: { type: Boolean, default: true },
  hideDelete: Boolean
})

const emit = defineEmits(['search', 'add', 'edit', 'delete', 'page-change', 'import'])

const maxPage = computed(() => Math.ceil(props.total / props.page.pageSize) || 1)

const tableColumns = computed(() => {
  const cols = props.columns.map(col => {
    const c = { title: col.title, key: col.key, width: col.width, align: col.align }
    if (col.type === 'tag') {
      c.render = (row) => {
        const map = col.tagMap[row[col.key]] || { text: row[col.key], type: 'default' }
        return h(NTag, { type: map.type, size: 'small', bordered: false }, { default: () => map.text })
      }
    } else if (col.type === 'time') {
      c.render = (row) => row[col.key] ? dayjs(row[col.key]).format('YYYY-MM-DD HH:mm') : '-'
    } else if (col.type === 'date') {
      c.render = (row) => row[col.key] ? dayjs(row[col.key]).format('YYYY-MM-DD') : '-'
    }
    if (col.render) c.render = (row) => col.render(row)
    return c
  })

  if (props.showActions) {
    const actions = []
    actions.push(
      h(NButton, { text: true, type: 'primary', size: 'tiny', onClick: () => {} }, { default: () => '编辑' })
    )
    if (!props.hideDelete) {
      actions.push(
        h(NButton, { text: true, type: 'error', size: 'tiny', onClick: () => {} }, { default: () => '删除' })
      )
    }
    cols.push({
      title: '操作',
      key: 'actions',
      align: 'right',
      render: (row) => h('span', { style: 'display:flex;gap:12px;justify-content:flex-end' }, [
        h(NButton, { text: true, type: 'primary', size: 'tiny', onClick: () => emit('edit', row) }, { default: () => '编辑' }),
        ...(props.hideDelete ? [] : [h(NButton, { text: true, type: 'error', size: 'tiny', onClick: () => emit('delete', row) }, { default: () => '删除' })])
      ])
    })
  }
  return cols
})
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f3f4f6;
}
.toolbar-left {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.pagination-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f3f4f6;
}
.page-info {
  font-size: 13px;
  color: #6b7280;
}
</style>
