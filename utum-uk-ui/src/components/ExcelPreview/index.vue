<template>
  <el-dialog
    v-model="visible"
    title="Excel预览"
    width="90%"
    :close-on-click-modal="false"
    :destroy-on-close="true"
    class="excel-preview-dialog"
  >
    <div class="excel-preview-container" v-loading="loading" element-loading-text="加载中...">
      <vue-office-excel
        v-if="fileUrl"
        :src="fileUrl"
        :options="excelOptions"
        @rendered="handleRendered"
        @error="handleError"
        style="height: calc(80vh - 100px); width: 100%;"
      />
      <el-empty v-else description="暂无文件" />
    </div>
    <template #footer>
      <el-button @click="visible = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import VueOfficeExcel from '@vue-office/excel'
import '@vue-office/excel/lib/index.css'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  url: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const loading = ref(true)

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

// 构建完整的文件URL
const fileUrl = computed(() => {
  if (!props.url) return ''
  // 如果已经是完整URL，直接返回
  if (props.url.startsWith('http://') || props.url.startsWith('https://')) {
    return props.url
  }
  // 如果是 /profile 开头的路径，直接使用（由 Vite 代理到文件服务器）
  if (props.url.startsWith('/profile')) {
    return props.url
  }
  // 否则拼接基础URL
  const baseUrl = import.meta.env.VITE_APP_BASE_API
  return baseUrl + props.url
})

// 判断是否是 .xls 格式（旧版Excel二进制格式）
const isXlsFormat = computed(() => {
  if (!props.url) return false
  // 提取文件扩展名并转小写
  const ext = props.url.split('.').pop()?.toLowerCase()
  return ext === 'xls'
})

// Excel 预览选项
// 注意：.xls 文件（旧版二进制格式）需要设置 xls: true
const excelOptions = computed(() => {
  return isXlsFormat.value ? { xls: true } : {}
})

watch(() => props.modelValue, (val) => {
  if (val) {
    loading.value = true
  }
})

function handleRendered() {
  loading.value = false
}

function handleError(e) {
  loading.value = false
  console.error('Excel预览失败:', e)
}
</script>

<style scoped>
.excel-preview-dialog :deep(.el-dialog__body) {
  padding: 10px 20px;
}

.excel-preview-container {
  min-height: 400px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
}
</style>

