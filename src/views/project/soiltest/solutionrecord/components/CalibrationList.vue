<template>
  <div class="record-list">
    <el-form :model="queryParams" inline class="query-form" @submit.prevent>
      <el-form-item label="记录名称">
        <el-input
          v-model="queryParams.recordName"
          placeholder="请输入记录名称"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="开始日期">
        <el-date-picker
          v-model="queryParams.startDate"
          type="date"
          placeholder="请选择开始日期"
          value-format="YYYY-MM-DD"
          clearable
          class="query-date-picker"
        />
      </el-form-item>
      <el-form-item label="结束日期">
        <el-date-picker
          v-model="queryParams.endDate"
          type="date"
          placeholder="请选择结束日期"
          value-format="YYYY-MM-DD"
          clearable
          class="query-date-picker"
        />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" placeholder="全部状态" clearable>
          <el-option label="草稿" value="0" />
          <el-option label="已完成" value="1" />
          <el-option label="已作废" value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        <el-button
          v-hasPermi="['soiltest:solution-calibration:add']"
          type="success"
          :icon="Plus"
          @click="openCreate"
        >新建记录</el-button>
        <el-button
          v-hasPermi="['soiltest:solution-calibration:export']"
          :icon="Download"
          :loading="exporting"
          @click="exportRecords"
        >{{ selectedIds.length ? `导出选中（${selectedIds.length}）` : '按条件导出' }}</el-button>
      </el-form-item>
    </el-form>

    <div class="table-wrap">
      <el-table v-loading="loading" :data="records" border stripe height="100%"
                @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="46" align="center" />
        <el-table-column prop="recordName" label="标定溶液" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.recordName }}</span>
            <el-tag v-if="Number(row.itemCount) > 1" class="legacy-tag" type="info" size="small">历史组合</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="calibrationDate" label="标定日期" width="112" align="center" />
        <el-table-column label="标定结果（mol/L）" min-width="190" align="center">
          <template #default="{ row }">{{ recordResultText(row) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="92" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="完成进度" width="124" align="center">
          <template #default="{ row }">
            <div class="progress-cell">
              <el-progress
                :percentage="progress(row)"
                :stroke-width="8"
                :show-text="false"
                :status="progress(row) === 100 ? 'success' : undefined"
              />
              <span>{{ Number(row.completedCount || 0) }}/{{ Number(row.itemCount || 0) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="110" align="center" show-overflow-tooltip />
        <el-table-column prop="updateTime" label="更新时间" width="160" align="center" />
        <el-table-column label="操作" width="310" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="row.status === '0' ? Edit : View" @click="openEditor(row)">
              {{ row.status === '0' ? '录入' : '查看' }}
            </el-button>
            <el-button
              v-hasPermi="['soiltest:solution-calibration:export']"
              link
              type="primary"
              :icon="Download"
              @click="exportRecord(row)"
            >导出</el-button>
            <el-button
              v-if="String(row.status) === '1'"
              v-hasPermi="['soiltest:solution-calibration:reopen']"
              link
              type="warning"
              :icon="EditPen"
              @click="reopenRecord(row)"
            >重新编辑</el-button>
            <el-button
              v-if="String(row.status) === '1'"
              v-hasPermi="['soiltest:solution-calibration:void']"
              link
              type="danger"
              :icon="CircleClose"
              @click="voidRecord(row)"
            >作废</el-button>
            <el-button
              v-if="String(row.status) === '2'"
              v-hasPermi="['soiltest:solution-calibration:restore']"
              link
              type="success"
              :icon="RefreshLeft"
              @click="restoreRecord(row)"
            >恢复有效</el-button>
            <el-button
              v-if="String(row.status) !== '1'"
              v-hasPermi="['soiltest:solution-calibration:remove']"
              link
              type="danger"
              :icon="Delete"
              @click="removeRecord(row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </div>

    <el-dialog v-model="createVisible" title="新建标准溶液标定记录" width="560px" :close-on-click-modal="false">
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="96px">
        <el-form-item label="标定溶液" prop="solutionSelection">
          <div class="definition-field">
            <el-select v-model="createForm.solutionSelection" placeholder="请选择标定溶液" class="form-control">
              <el-option v-for="definition in definitions" :key="definition.id"
                         :label="definition.solutionName" :value="definition.id" />
              <el-option label="新建自定义溶液" :value="CUSTOM_SOLUTION" />
            </el-select>
            <el-button v-if="customDefinitions.length" link type="primary" :icon="Delete"
                       @click="definitionManagerVisible = true">
              管理自定义溶液
            </el-button>
          </div>
        </el-form-item>
        <el-form-item v-if="createForm.solutionSelection === CUSTOM_SOLUTION"
                      label="溶液名称" prop="customSolutionName">
          <el-input v-model="createForm.customSolutionName" maxlength="100" placeholder="请输入新溶液名称" />
        </el-form-item>
        <el-form-item label="标定日期" prop="calibrationDate">
          <el-date-picker
            v-model="createForm.calibrationDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择标定日期"
            class="form-control"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="createRecord">创建并录入</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="definitionManagerVisible" title="管理自定义溶液" width="520px"
               append-to-body :close-on-click-modal="false">
      <el-table v-if="customDefinitions.length" :data="customDefinitions" border>
        <el-table-column prop="solutionName" label="溶液名称" min-width="260" show-overflow-tooltip />
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button link type="danger" :icon="Delete"
                       :loading="deletingDefinitionId === row.id"
                       :disabled="Boolean(deletingDefinitionId)"
                       @click="removeCustomDefinition(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无自定义溶液" :image-size="72" />
      <template #footer>
        <el-button @click="definitionManagerVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <CalibrationEditor
      v-model="editorVisible"
      :record-id="currentRecordId"
      @changed="getList"
    />
  </div>
</template>

<script setup>
import { computed, getCurrentInstance, onMounted, reactive, ref } from 'vue'
import {
  CircleClose,
  Delete,
  Download,
  Edit,
  EditPen,
  Plus,
  Refresh,
  RefreshLeft,
  Search,
  View
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  addSolutionCalibration,
  deleteCustomSolutionDefinition,
  deleteSolutionCalibration,
  exportSolutionCalibrations,
  exportSolutionCalibration,
  getSolutionDefinitions,
  listSolutionCalibration,
  reopenSolutionCalibration,
  restoreSolutionCalibration,
  voidSolutionCalibration
} from '@/api/project/soiltest/solutionCalibration'
import CalibrationEditor from './CalibrationEditor.vue'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const creating = ref(false)
const exporting = ref(false)
const records = ref([])
const definitions = ref([])
const selectedIds = ref([])
const total = ref(0)
const createVisible = ref(false)
const definitionManagerVisible = ref(false)
const editorVisible = ref(false)
const currentRecordId = ref('')
const createFormRef = ref(null)
const deletingDefinitionId = ref('')
const CUSTOM_SOLUTION = '__CUSTOM__'
const customDefinitions = computed(() => definitions.value
  .filter(definition => String(definition.builtIn) !== '1'))

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  recordName: '',
  status: '',
  startDate: '',
  endDate: ''
})

const createForm = reactive(defaultCreateForm())
const createRules = {
  solutionSelection: [{ required: true, message: '请选择标定溶液', trigger: 'change' }],
  customSolutionName: [{ required: true, message: '请输入新溶液名称', trigger: 'blur' }],
  calibrationDate: [{ required: true, message: '请选择标定日期', trigger: 'change' }]
}

onMounted(getList)

function defaultCreateForm() {
  return { solutionSelection: '', customSolutionName: '', calibrationDate: formatToday(), remark: '' }
}

function formatToday() {
  const date = new Date()
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function buildQuery(includePaging = true) {
  const query = {
    recordName: queryParams.recordName || undefined,
    status: queryParams.status || undefined,
    startDate: queryParams.startDate || undefined,
    endDate: queryParams.endDate || undefined
  }
  if (includePaging) {
    query.pageNum = queryParams.pageNum
    query.pageSize = queryParams.pageSize
  }
  return query
}

async function getList() {
  if (!validateDateRange()) return
  loading.value = true
  try {
    const res = await listSolutionCalibration(buildQuery())
    records.value = (res.rows || []).map(row => ({ ...row, status: String(row.status ?? '0') }))
    total.value = Number(res.total || 0)
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.recordName = ''
  queryParams.status = ''
  queryParams.startDate = ''
  queryParams.endDate = ''
  handleQuery()
}

function validateDateRange() {
  if (queryParams.startDate && queryParams.endDate && queryParams.startDate > queryParams.endDate) {
    ElMessage.warning('开始日期不能晚于结束日期')
    return false
  }
  return true
}

async function openCreate() {
  Object.assign(createForm, defaultCreateForm())
  await loadDefinitions()
  createVisible.value = true
  createFormRef.value?.clearValidate()
}

async function loadDefinitions() {
  const res = await getSolutionDefinitions()
  definitions.value = res.data || []
}

async function removeCustomDefinition(definition) {
  if (deletingDefinitionId.value) return
  try {
    await ElMessageBox.confirm(
      `确认删除自定义溶液“${definition.solutionName}”？删除后仅从后续下拉选项中移除，已有标定记录仍会保留。`,
      '删除自定义溶液',
      {
        type: 'warning',
        confirmButtonText: '确认删除',
        cancelButtonText: '取消'
      }
    )
  } catch (error) {
    return
  }
  deletingDefinitionId.value = definition.id
  try {
    await deleteCustomSolutionDefinition(definition.id)
    if (createForm.solutionSelection === definition.id) {
      createForm.solutionSelection = ''
    }
    await loadDefinitions()
    ElMessage.success('删除成功')
  } finally {
    deletingDefinitionId.value = ''
  }
}

async function createRecord() {
  const valid = await createFormRef.value?.validate().catch(() => false)
  if (!valid) return
  if (createForm.solutionSelection === CUSTOM_SOLUTION && !createForm.customSolutionName.trim()) {
    ElMessage.warning('请输入新溶液名称')
    return
  }
  creating.value = true
  try {
    const custom = createForm.solutionSelection === CUSTOM_SOLUTION
    const res = await addSolutionCalibration({
      solutionDefinitionId: custom ? undefined : createForm.solutionSelection,
      customSolutionName: custom ? createForm.customSolutionName.trim() : undefined,
      calibrationDate: createForm.calibrationDate,
      remark: createForm.remark
    })
    createVisible.value = false
    currentRecordId.value = res.data.id
    editorVisible.value = true
    await getList()
    ElMessage.success('创建成功')
  } finally {
    creating.value = false
  }
}

function openEditor(row) {
  currentRecordId.value = row.id
  editorVisible.value = true
}

async function reopenRecord(row) {
  try {
    await ElMessageBox.confirm('重新编辑后记录将恢复为草稿，修改完成后需要再次完成标定。', '重新编辑', {
      type: 'warning',
      confirmButtonText: '重新编辑',
      cancelButtonText: '取消'
    })
  } catch (error) {
    return
  }
  await reopenSolutionCalibration(row.id)
  await getList()
  currentRecordId.value = row.id
  editorVisible.value = true
  ElMessage.success('已恢复为草稿')
}

async function voidRecord(row) {
  try {
    await ElMessageBox.confirm(`确认作废“${row.recordName}”？作废后可恢复为草稿继续编辑。`, '作废记录', {
      type: 'warning',
      confirmButtonText: '确认作废',
      cancelButtonText: '取消'
    })
  } catch (error) {
    return
  }
  await voidSolutionCalibration(row.id)
  await getList()
  ElMessage.success('记录已作废')
}

async function restoreRecord(row) {
  try {
    await ElMessageBox.confirm(`确认恢复“${row.recordName}”？恢复后记录将变为草稿并可继续编辑。`, '恢复有效', {
      type: 'warning',
      confirmButtonText: '恢复并编辑',
      cancelButtonText: '取消'
    })
  } catch (error) {
    return
  }
  await restoreSolutionCalibration(row.id)
  await getList()
  currentRecordId.value = row.id
  editorVisible.value = true
  ElMessage.success('已恢复为草稿，可继续编辑')
}

async function removeRecord(row) {
  try {
    await ElMessageBox.confirm(`确认删除“${row.recordName}”？`, '删除记录', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (error) {
    return
  }
  await deleteSolutionCalibration(row.id)
  await getList()
  ElMessage.success('删除成功')
}

async function exportRecord(row) {
  const res = await exportSolutionCalibration(row.id)
  proxy.$download.resource(res.data)
}

function handleSelectionChange(rows) {
  selectedIds.value = rows.map(row => row.id)
}

async function exportRecords() {
  if (!validateDateRange()) return
  exporting.value = true
  try {
    const payload = selectedIds.value.length
      ? { ids: selectedIds.value }
      : buildQuery(false)
    const res = await exportSolutionCalibrations(payload)
    proxy.$download.resource(res.data)
  } finally {
    exporting.value = false
  }
}

function statusText(status) {
  return { '0': '草稿', '1': '已完成', '2': '已作废' }[String(status)] || '-'
}

function statusType(status) {
  return { '0': 'warning', '1': 'success', '2': 'info' }[String(status)] || 'info'
}

function progress(row) {
  const totalCount = Number(row.itemCount || 0)
  if (!totalCount) return 0
  return Math.min(100, Math.round(Number(row.completedCount || 0) * 100 / totalCount))
}

function resultText(value) {
  if (value === null || value === undefined || value === '') return '-'
  const number = Number(value)
  return Number.isFinite(number) ? number.toPrecision(4) : value
}

function recordResultText(row) {
  if (Number(row.itemCount) <= 1) return resultText(row.calibrationResult)
  const results = [
    ['HCl', row.hclResult],
    ['NaOH', row.naohResult],
    ['EDTA', row.edtaResult],
    ['AgNO3', row.agno3Result]
  ].filter(([, value]) => value !== null && value !== undefined && value !== '')
  return results.length ? results.map(([name, value]) => `${name} ${resultText(value)}`).join('；') : '-'
}
</script>

<style lang="scss" scoped>
.record-list {
  display: flex;
  flex-direction: column;
  min-height: 0;
  height: 100%;
}

.query-form {
  flex: 0 0 auto;
  padding: 15px 15px 0;
  border-bottom: 1px solid #ebeef5;
}

.query-form :deep(.el-input) {
  width: 190px;
}

.query-form :deep(.el-select) {
  width: 130px;
}

.query-form :deep(.query-date-picker) {
  width: 155px;
}

.table-wrap {
  flex: 1;
  min-height: 300px;
  padding: 14px 15px 0;
}

.pagination-wrap {
  flex: 0 0 auto;
  min-height: 52px;
  padding: 0 15px;
}

.progress-cell {
  display: grid;
  grid-template-columns: minmax(56px, 1fr) 34px;
  align-items: center;
  gap: 8px;
}

.progress-cell span {
  color: #606266;
  font-size: 12px;
  font-variant-numeric: tabular-nums;
}

.form-control {
  width: 100%;
}

.definition-field {
  width: 100%;
}

.definition-field .el-button {
  margin-top: 4px;
  padding-left: 0;
}

.legacy-tag {
  margin-left: 8px;
}
</style>
