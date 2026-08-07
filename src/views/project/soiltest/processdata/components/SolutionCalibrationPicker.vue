<template>
  <el-dialog
    v-model="visible"
    title="选择标准溶液标定浓度"
    width="min(880px, 92vw)"
    append-to-body
    destroy-on-close
    :close-on-click-modal="false"
    @closed="handleClosed"
  >
    <el-table v-loading="loading" :data="solutionRows" border stripe>
      <el-table-column prop="name" label="标准溶液" width="130" />
      <el-table-column label="标定日期" width="130" align="center">
        <template #default="{ row }">{{ selectedResult(row.code)?.calibrationDate || '-' }}</template>
      </el-table-column>
      <el-table-column label="标定浓度（mol/L）" min-width="180" align="center">
        <template #default="{ row }">{{ resultText(selectedResult(row.code)?.averageResult) }}</template>
      </el-table-column>
      <el-table-column label="操作人" width="130" align="center">
        <template #default="{ row }">{{ selectedResult(row.code)?.operatorName || '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template #default="{ row }">
          <el-button link type="primary" :icon="List" @click="chooseHistory(row)">选择历史</el-button>
        </template>
      </el-table-column>
    </el-table>

    <template v-if="choosingSolution">
      <el-divider content-position="left">{{ choosingSolution.name }}历史标定结果</el-divider>
      <el-table v-loading="historyLoading" :data="historyResults" border stripe height="260"
                highlight-current-row @row-dblclick="applyHistoryResult">
        <el-table-column width="50" align="center">
          <template #default="{ row }">
            <el-radio :model-value="selectedResult(choosingSolution.code)?.itemId" :label="row.itemId"
                      @change="applyHistoryResult(row)"><span /></el-radio>
          </template>
        </el-table-column>
        <el-table-column prop="calibrationDate" label="标定日期" width="130" align="center" />
        <el-table-column label="标定浓度（mol/L）" min-width="180" align="center">
          <template #default="{ row }">{{ resultText(row.averageResult) }}</template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="130" align="center" />
        <el-table-column prop="recordName" label="记录名称" min-width="180" show-overflow-tooltip />
      </el-table>
    </template>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="confirmSelection">填入所选浓度</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { List } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import {
  getLatestSolutionCalibrationResults,
  listSolutionCalibrationResults
} from '@/api/project/soiltest/solutionCalibration'

const emit = defineEmits(['select'])
const solutionRows = [
  { code: 'HCL', name: 'HCl' },
  { code: 'NAOH', name: 'NaOH' },
  { code: 'EDTA_2NA', name: 'EDTA二钠' },
  { code: 'AGNO3', name: 'AgNO3' }
]

const visible = ref(false)
const loading = ref(false)
const historyLoading = ref(false)
const historyResults = ref([])
const choosingCode = ref('')
const selections = reactive({})
const choosingSolution = computed(() => solutionRows.find(item => item.code === choosingCode.value) || null)

async function open() {
  visible.value = true
  loading.value = true
  try {
    const res = await getLatestSolutionCalibrationResults()
    solutionRows.forEach(item => { selections[item.code] = null })
    ;(res.data || []).forEach(item => { selections[item.solutionCode] = item })
  } finally {
    loading.value = false
  }
}

function selectedResult(code) {
  return selections[code] || null
}

async function chooseHistory(solution) {
  choosingCode.value = solution.code
  historyLoading.value = true
  try {
    const res = await listSolutionCalibrationResults({ solutionCode: solution.code })
    historyResults.value = res.data || []
  } finally {
    historyLoading.value = false
  }
}

function applyHistoryResult(result) {
  if (!choosingCode.value || !result) return
  selections[choosingCode.value] = { ...result }
}

function confirmSelection() {
  const selected = solutionRows.filter(item => selections[item.code])
  if (!selected.length) {
    ElMessage.warning('没有可用的标定浓度')
    return
  }
  emit('select', {
    hclResult: selections.HCL?.averageResult,
    naohResult: selections.NAOH?.averageResult,
    edtaResult: selections.EDTA_2NA?.averageResult,
    agno3Result: selections.AGNO3?.averageResult
  })
  visible.value = false
}

function handleClosed() {
  choosingCode.value = ''
  historyResults.value = []
}

function resultText(value) {
  if (value === null || value === undefined || value === '') return '-'
  const number = Number(value)
  return Number.isFinite(number) ? number.toPrecision(4) : value
}

defineExpose({ open })
</script>
