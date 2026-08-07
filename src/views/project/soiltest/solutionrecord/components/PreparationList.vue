<template>
  <div class="record-list">
    <el-form :model="queryParams" inline class="query-form" @submit.prevent>
      <el-form-item label="溶液名称">
        <el-input
          v-model="queryParams.solutionName"
          placeholder="请输入溶液名称"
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
      <el-form-item label="是否标定">
        <el-select v-model="queryParams.standardized" placeholder="全部" clearable>
          <el-option label="是" value="1" />
          <el-option label="否" value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        <el-button
          v-hasPermi="['soiltest:solution-preparation:add']"
          type="success"
          :icon="Plus"
          @click="openCreate"
        >新建记录</el-button>
        <el-button
          v-hasPermi="['soiltest:solution-preparation:export']"
          :icon="Download"
          :loading="exporting"
          @click="exportRecords"
        >按条件导出</el-button>
      </el-form-item>
    </el-form>

    <div class="table-wrap">
      <el-table v-loading="loading" :data="records" border stripe height="100%">
        <el-table-column prop="preparationDate" label="配制日期" width="118" align="center" />
        <el-table-column prop="solutionName" label="溶液名称" min-width="190" show-overflow-tooltip />
        <el-table-column label="配制浓度（mol/L）" min-width="150" align="center">
          <template #default="{ row }">{{ valueText(row.preparedConcentration) }}</template>
        </el-table-column>
        <el-table-column label="是否标定" width="98" align="center">
          <template #default="{ row }">
            <el-tag :type="String(row.standardized) === '1' ? 'success' : 'info'">
              {{ String(row.standardized) === '1' ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="标定浓度（mol/L）" min-width="150" align="center">
          <template #default="{ row }">{{ valueText(row.standardizedConcentration) }}</template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="120" align="center" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
        <el-table-column prop="updateTime" label="更新时间" width="160" align="center" />
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
              v-hasPermi="['soiltest:solution-preparation:edit']"
              link
              type="primary"
              :icon="Edit"
              @click="openEdit(row)"
            >编辑</el-button>
            <el-button
              v-hasPermi="['soiltest:solution-preparation:remove']"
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

    <el-dialog v-model="formVisible" :title="form.id ? '编辑溶液配制记录' : '新建溶液配制记录'" width="600px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="124px">
        <el-form-item label="配制日期" prop="preparationDate">
          <el-date-picker
            v-model="form.preparationDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择配制日期"
            class="form-control"
          />
        </el-form-item>
        <el-form-item label="溶液名称" prop="solutionName">
          <el-input v-model="form.solutionName" maxlength="100" placeholder="请输入溶液名称" />
        </el-form-item>
        <el-form-item label="配制浓度">
          <div class="number-with-unit">
            <el-input-number
              v-model="form.preparedConcentration"
              :controls="false"
              :min="0"
              :precision="10"
              placeholder="请输入配制浓度"
            />
            <span>mol/L</span>
          </div>
        </el-form-item>
        <el-form-item label="是否标定">
          <el-switch
            v-model="form.standardized"
            active-value="1"
            inactive-value="0"
            active-text="是"
            inactive-text="否"
            @change="handleStandardizedChange"
          />
        </el-form-item>
        <el-form-item v-if="form.standardized === '1'" label="标定浓度" prop="standardizedConcentration">
          <div class="number-with-unit">
            <el-input-number
              v-model="form.standardizedConcentration"
              :controls="false"
              :min="0"
              :precision="10"
              placeholder="请输入标定浓度"
            />
            <span>mol/L</span>
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveRecord">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { getCurrentInstance, onMounted, reactive, ref } from 'vue'
import { Delete, Download, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  addSolutionPreparation,
  deleteSolutionPreparation,
  exportSolutionPreparation,
  getSolutionPreparation,
  listSolutionPreparation,
  updateSolutionPreparation
} from '@/api/project/soiltest/solutionPreparation'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const saving = ref(false)
const exporting = ref(false)
const records = ref([])
const total = ref(0)
const formVisible = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  solutionName: '',
  standardized: '',
  startDate: '',
  endDate: ''
})

const form = reactive(defaultForm())
const rules = {
  preparationDate: [{ required: true, message: '请选择配制日期', trigger: 'change' }],
  solutionName: [{ required: true, message: '请输入溶液名称', trigger: 'blur' }],
  standardizedConcentration: [{ required: true, message: '请输入标定浓度', trigger: 'change' }]
}

onMounted(getList)

function defaultForm() {
  return {
    id: '',
    preparationDate: formatToday(),
    solutionName: '',
    preparedConcentration: null,
    standardized: '0',
    standardizedConcentration: null,
    remark: ''
  }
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
    solutionName: queryParams.solutionName || undefined,
    standardized: queryParams.standardized || undefined,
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
    const res = await listSolutionPreparation(buildQuery())
    records.value = res.rows || []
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
  queryParams.solutionName = ''
  queryParams.standardized = ''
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

function openCreate() {
  Object.assign(form, defaultForm())
  formVisible.value = true
  formRef.value?.clearValidate()
}

async function openEdit(row) {
  const res = await getSolutionPreparation(row.id)
  Object.assign(form, defaultForm(), res.data, {
    standardized: String(res.data?.standardized ?? '0')
  })
  formVisible.value = true
  formRef.value?.clearValidate()
}

function handleStandardizedChange(value) {
  if (value !== '1') form.standardizedConcentration = null
}

async function saveRecord() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const payload = { ...form }
    if (payload.standardized !== '1') payload.standardizedConcentration = null
    if (payload.id) {
      await updateSolutionPreparation(payload)
    } else {
      await addSolutionPreparation(payload)
    }
    formVisible.value = false
    await getList()
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

async function removeRecord(row) {
  try {
    await ElMessageBox.confirm(`确认删除“${row.solutionName}”的配制记录？`, '删除记录', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch (error) {
    return
  }
  await deleteSolutionPreparation(row.id)
  await getList()
  ElMessage.success('删除成功')
}

async function exportRecords() {
  if (!validateDateRange()) return
  exporting.value = true
  try {
    const res = await exportSolutionPreparation(buildQuery(false))
    proxy.$download.resource(res.data)
  } finally {
    exporting.value = false
  }
}

function valueText(value) {
  return value === null || value === undefined || value === '' ? '-' : value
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
  width: 120px;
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

.form-control,
.number-with-unit,
.number-with-unit :deep(.el-input-number) {
  width: 100%;
}

.number-with-unit {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 52px;
  align-items: center;
  gap: 8px;
}

.number-with-unit span {
  color: #909399;
}
</style>
