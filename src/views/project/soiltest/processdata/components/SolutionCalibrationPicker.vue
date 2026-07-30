<template>
  <el-dialog
    v-model="visible"
    title="选择标准溶液标定浓度"
    width="min(960px, 92vw)"
    append-to-body
    destroy-on-close
    :close-on-click-modal="false"
    @closed="handleClosed"
  >
    <div class="picker-toolbar">
      <el-input
        v-model="queryParams.recordName"
        placeholder="请输入记录名称"
        clearable
        :prefix-icon="Search"
        @keyup.enter="handleQuery"
        @clear="handleQuery"
      />
      <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
      <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="records"
      border
      stripe
      highlight-current-row
      row-key="id"
      height="420"
      @current-change="handleCurrentChange"
      @row-dblclick="confirmSelection"
    >
      <el-table-column width="48" align="center">
        <template #default="{ row }">
          <el-radio v-model="selectedId" :label="row.id" @change="handleCurrentChange(row)"><span /></el-radio>
        </template>
      </el-table-column>
      <el-table-column prop="recordName" label="记录名称" min-width="160" show-overflow-tooltip />
      <el-table-column prop="calibrationDate" label="标定日期" width="112" align="center" />
      <el-table-column label="HCl" width="105" align="center">
        <template #default="{ row }">{{ resultText(row.hclResult) }}</template>
      </el-table-column>
      <el-table-column label="NaOH" width="105" align="center">
        <template #default="{ row }">{{ resultText(row.naohResult) }}</template>
      </el-table-column>
      <el-table-column label="EDTA二钠" width="112" align="center">
        <template #default="{ row }">{{ resultText(row.edtaResult) }}</template>
      </el-table-column>
      <el-table-column label="AgNO3" width="105" align="center">
        <template #default="{ row }">{{ resultText(row.agno3Result) }}</template>
      </el-table-column>
      <el-table-column prop="operatorName" label="操作人" width="105" align="center" show-overflow-tooltip />
    </el-table>

    <div class="picker-pagination">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        layout="total, prev, pager, next, jumper"
        :total="total"
        @current-change="handlePageChange"
      />
    </div>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :disabled="!selectedRecord" @click="confirmSelection">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import { listSolutionCalibration } from '@/api/project/soiltest/solutionCalibration'

const emit = defineEmits(['select'])

const visible = ref(false)
const loading = ref(false)
const records = ref([])
const total = ref(0)
const selectedId = ref('')
const selectedRecord = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  recordName: ''
})

function open() {
  visible.value = true
  queryParams.pageNum = 1
  queryParams.recordName = ''
  selectedId.value = ''
  selectedRecord.value = null
  loadRecords()
}

async function loadRecords() {
  loading.value = true
  try {
    const res = await listSolutionCalibration({
      ...queryParams,
      status: '1'
    })
    records.value = res.rows || []
    total.value = Number(res.total || 0)
  } catch (error) {
    console.error('获取标定记录失败:', error)
    ElMessage.error('获取标定记录失败')
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  queryParams.pageNum = 1
  selectedId.value = ''
  selectedRecord.value = null
  loadRecords()
}

function resetQuery() {
  queryParams.recordName = ''
  handleQuery()
}

function handlePageChange() {
  selectedId.value = ''
  selectedRecord.value = null
  loadRecords()
}

function handleCurrentChange(row) {
  selectedRecord.value = row || null
  selectedId.value = row?.id || ''
}

function confirmSelection(row) {
  const record = row?.id ? row : selectedRecord.value
  if (!record) return
  emit('select', { ...record })
  visible.value = false
}

function handleClosed() {
  records.value = []
  total.value = 0
  selectedId.value = ''
  selectedRecord.value = null
}

function resultText(value) {
  if (value === null || value === undefined || value === '') return '-'
  const number = Number(value)
  return Number.isFinite(number) ? number.toPrecision(4) : value
}

defineExpose({ open })
</script>

<style scoped>
.picker-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.picker-toolbar .el-input {
  width: 260px;
}

.picker-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}

:deep(.el-radio) {
  height: 20px;
  margin-right: 0;
}
</style>
