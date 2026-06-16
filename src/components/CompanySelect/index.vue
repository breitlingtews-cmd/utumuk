<template>
  <el-select
    :model-value="modelValue"
    filterable
    allow-create
    default-first-option
    clearable
    :placeholder="placeholder"
    :loading="loading"
    @update:model-value="emit('update:modelValue', $event)"
    @focus="ensureCompanyOptions"
    @visible-change="handleVisibleChange"
  >
    <el-option
      v-for="item in companyOptions"
      :key="item.value"
      :label="item.label"
      :value="item.value"
    />
  </el-select>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { listCompanies } from '@/api/home/businessmanage/outsourcingcompanies'

defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: '请选择或输入单位'
  }
})

const emit = defineEmits(['update:modelValue'])

const loading = ref(false)
const loaded = ref(false)
const companyOptions = ref([])

function normalizeCompanyOptions(rows = []) {
  const names = new Set()
  rows.forEach(item => {
    const name = (item.companyName || '').trim()
    if (name) {
      names.add(name)
    }
  })
  return Array.from(names)
    .sort((a, b) => a.localeCompare(b, 'zh-Hans-CN'))
    .map(name => ({
      label: name,
      value: name
    }))
}

function loadCompanyOptions(force = false) {
  if (loading.value || (loaded.value && !force)) {
    return Promise.resolve()
  }
  loading.value = true
  return listCompanies({
    companyName: '',
    pageNum: 1,
    pageSize: 99999
  }).then(response => {
    companyOptions.value = normalizeCompanyOptions(response.rows)
    loaded.value = true
  }).finally(() => {
    loading.value = false
  })
}

function ensureCompanyOptions() {
  return loadCompanyOptions()
}

function handleVisibleChange(visible) {
  if (visible) {
    ensureCompanyOptions()
  }
}

onMounted(() => {
  ensureCompanyOptions()
})
</script>
