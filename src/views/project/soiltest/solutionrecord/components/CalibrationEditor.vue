<template>
  <el-dialog
    v-model="visible"
    :title="dialogTitle"
    width="1280px"
    class="calibration-editor-dialog"
    :close-on-click-modal="false"
    destroy-on-close
    draggable
  >
    <div v-loading="loading" class="editor-body">
      <template v-if="record">
        <div class="record-heading">
          <el-form :model="record" inline label-width="82px" class="record-form">
            <el-form-item label="标定溶液" required>
              <el-input v-model="record.recordName" :disabled="!editable || singleSolutionRecord" maxlength="200" />
            </el-form-item>
            <el-form-item label="标定日期" required>
              <el-date-picker
                v-model="record.calibrationDate"
                type="date"
                value-format="YYYY-MM-DD"
                :disabled="!editable"
              />
            </el-form-item>
            <el-form-item label="记录状态">
              <el-tag :type="statusType(record.status)">{{ statusText(record.status) }}</el-tag>
            </el-form-item>
            <el-form-item label="操作人">
              <span>{{ record.operatorName || '-' }}</span>
            </el-form-item>
          </el-form>
          <el-form :model="record" label-width="82px">
            <el-form-item label="备注">
              <el-input
                v-model="record.remark"
                type="textarea"
                :rows="2"
                maxlength="500"
                show-word-limit
                :disabled="!editable"
              />
            </el-form-item>
          </el-form>
        </div>

        <div v-if="editable" class="sheet-toolbar">
          <div v-if="naohItem" class="reference-control">
            <span class="control-label">NaOH C基</span>
            <el-switch
              v-model="naohItem.referenceConcentrationOverridden"
              active-value="1"
              inactive-value="0"
              active-text="手工"
              inactive-text="自动"
              @change="value => toggleOverride(naohItem, value)"
            />
            <el-input-number
              v-if="naohItem.referenceConcentrationOverridden === '1'"
              v-model="naohItem.referenceConcentration"
              :controls="false"
              :min="0.0000000001"
              :precision="10"
              class="reference-input"
              @update:model-value="renderSheet"
            />
            <span v-else :key="calculationRevision" class="auto-reference">
              {{ referenceDisplay(naohItem) }} mol/L
            </span>
          </div>
          <div v-if="customItem" class="custom-factor-control">
            <span class="control-label">计算系数</span>
            <el-input-number v-model="customItem.formulaFactor" :disabled="!editable" :controls="false"
                             :min="0.0000000001" :precision="10" class="reference-input"
                             @update:model-value="renderSheet" />
          </div>
        </div>

        <div class="excel-sheet" :style="{ height: `${hotHeight}px` }">
          <HotTable ref="hotRef" :settings="hotSettings" />
        </div>
      </template>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <div>
          <el-button
            v-hasPermi="['soiltest:solution-calibration:export']"
            :icon="Download"
            :loading="exporting"
            @click="exportRecord"
          >导出记录</el-button>
        </div>
        <div class="footer-primary-actions">
          <el-button @click="visible = false">关闭</el-button>
          <el-button
            v-if="record?.status === '1'"
            v-hasPermi="['soiltest:solution-calibration:reopen']"
            type="warning"
            :icon="EditPen"
            :loading="reopening"
            @click="reopenRecord"
          >重新编辑</el-button>
          <el-button
            v-if="record?.status === '2'"
            v-hasPermi="['soiltest:solution-calibration:restore']"
            type="success"
            :icon="RefreshLeft"
            :loading="restoring"
            @click="restoreRecord"
          >恢复有效并编辑</el-button>
          <el-button
            v-if="editable"
            v-hasPermi="['soiltest:solution-calibration:edit']"
            type="primary"
            :icon="DocumentChecked"
            :loading="saving"
            @click="saveRecord()"
          >保存</el-button>
          <el-button
            v-if="editable"
            v-hasPermi="['soiltest:solution-calibration:complete']"
            type="success"
            :icon="CircleCheck"
            :loading="completing"
            @click="finishRecord"
          >完成标定</el-button>
        </div>
      </div>
    </template>
  </el-dialog>

</template>

<script setup>
import { computed, getCurrentInstance, nextTick, ref, watch } from 'vue'
import { HotTable } from '@handsontable/vue3'
import Handsontable from 'handsontable'
import 'handsontable/dist/handsontable.full.css'
import { registerAllModules } from 'handsontable/registry'
import { registerLanguageDictionary, zhCN } from 'handsontable/i18n'
import {
  CircleCheck,
  DocumentChecked,
  Download,
  EditPen,
  RefreshLeft
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  completeSolutionCalibration,
  exportSolutionCalibration,
  getSolutionCalibration,
  reopenSolutionCalibration,
  restoreSolutionCalibration,
  updateSolutionCalibration
} from '@/api/project/soiltest/solutionCalibration'

registerAllModules()
registerLanguageDictionary(zhCN)

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  recordId: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue', 'changed'])
const { proxy } = getCurrentInstance()

const record = ref(null)
const loading = ref(false)
const saving = ref(false)
const completing = ref(false)
const reopening = ref(false)
const restoring = ref(false)
const exporting = ref(false)
const hotRef = ref(null)
const hotRows = ref([])
const calculationRevision = ref(0)

const visible = computed({
  get: () => props.modelValue,
  set: value => emit('update:modelValue', value)
})
const editable = computed(() => record.value?.status === '0')
const dialogTitle = computed(() => editable.value ? '标定记录录入' : '标定记录详情')
const naohItem = computed(() => record.value?.items?.find(item => item.solutionCode === 'NAOH') || null)
const customItems = computed(() => record.value?.items?.filter(item => item.builtIn !== '1') || [])
const customItem = computed(() => customItems.value[0] || null)
const singleSolutionRecord = computed(() => Number(record.value?.itemCount || 0) === 1)
const hotHeight = computed(() => Math.min(500, Math.max(250, hotRows.value.length * 36 + 78)))
const mergeRanges = computed(() => (record.value?.items || []).map((item, index) => ({
  row: index * 3,
  col: 8,
  rowspan: 3,
  colspan: 1
})))

const hotSettings = computed(() => ({
  data: hotRows.value,
  language: 'zh-CN',
  licenseKey: 'non-commercial-and-evaluation',
  rowHeaders: false,
  colHeaders: true,
  width: '100%',
  height: hotHeight.value,
  stretchH: 'all',
  fixedColumnsStart: 1,
  manualColumnResize: true,
  contextMenu: false,
  outsideClickDeselects: false,
  rowHeights: 36,
  columnHeaderHeight: [34, 38],
  nestedHeaders: [
    [
      '日期',
      { label: '标准溶液', colspan: 2 },
      { label: '基准溶液', colspan: 2 },
      'V标',
      'V基',
      'C标=k×C基×V基/V标',
      '平均结果',
      '操作人',
      '备注'
    ],
    ['', '名称', 'C标 mol/L', '名称', 'C基 mol/L', 'ml', 'ml', 'mol/L', 'C̄标 mol/L', '', '']
  ],
  mergeCells: mergeRanges.value,
  columns: [
    { data: 'displayDate', width: 104, renderer: dateRenderer },
    { data: 'solutionName', width: 105, renderer: solutionRenderer },
    { data: 'nominalConcentration', width: 92, type: 'numeric', allowInvalid: false,
      validator: volumeValidator, renderer: nominalRenderer },
    { data: 'referenceSolutionName', width: 105, renderer: referenceNameRenderer },
    { data: 'referenceConcentration', width: 112, type: 'numeric', allowInvalid: false,
      validator: volumeValidator, renderer: referenceRenderer },
    {
      data: 'standardVolume',
      width: 88,
      type: 'numeric',
      allowInvalid: false,
      validator: volumeValidator,
      renderer: volumeRenderer
    },
    { data: 'referenceVolume', width: 78, type: 'numeric', allowInvalid: false,
      validator: volumeValidator, renderer: referenceVolumeRenderer },
    { data: 'trialResult', width: 148, renderer: trialResultRenderer },
    { data: 'averageResult', width: 108, renderer: averageRenderer },
    { data: 'operatorName', width: 90, renderer: operatorRenderer },
    { data: 'remark', width: 145, renderer: remarkRenderer }
  ],
  cells(row, col) {
    const item = hotRows.value[row]?.item
    const customNameEditable = item?.builtIn !== '1' && [1, 3].includes(col)
    const concentrationEditable = col === 2 || (col === 4
      && (item?.solutionCode !== 'NAOH' || item?.referenceConcentrationOverridden === '1'))
    const parameterEditable = customNameEditable || concentrationEditable || col === 6
    const volumeEditable = col === 5
    const properties = {
      readOnly: !editable.value || (!parameterEditable && !volumeEditable),
      className: 'htCenter htMiddle solution-sheet-cell'
    }
    if (volumeEditable && editable.value) properties.className += ' solution-input-cell'
    if (parameterEditable && editable.value) properties.className += ' solution-parameter-cell'
    if (col === 7) properties.className += ' solution-result-cell'
    if (col === 8) properties.className += ' solution-average-cell'
    if (row % 3 === 2) properties.className += ' solution-group-end'
    return properties
  },
  afterChange: handleHotChange
}))

watch(() => props.modelValue, open => {
  if (open && props.recordId) loadDetail()
})

async function loadDetail() {
  loading.value = true
  try {
    const res = await getSolutionCalibration(props.recordId)
    setRecord(res.data)
  } finally {
    loading.value = false
  }
}

function setRecord(data) {
  record.value = normalizeRecord(data)
  hotRows.value = (record.value.items || []).flatMap(item => item.trials.map((trial, rowInGroup) => ({
    item,
    trial,
    rowInGroup,
    solutionName: item.solutionName,
    nominalConcentration: item.nominalConcentration,
    referenceSolutionName: item.referenceSolutionName,
    referenceConcentration: item.referenceConcentration,
    standardVolume: trial.standardVolume,
    referenceVolume: item.referenceVolume
  })))
}

function normalizeRecord(data) {
  const normalized = data || {}
  normalized.status = String(normalized.status ?? '0')
  normalized.items = (normalized.items || []).map(item => ({
    ...item,
    builtIn: String(item.builtIn ?? '0'),
    referenceConcentrationOverridden: String(item.referenceConcentrationOverridden ?? '0'),
    trials: (item.trials || []).sort((a, b) => Number(a.trialNo) - Number(b.trialNo))
  }))
  return normalized
}

function findHcl() {
  return record.value?.items?.find(item => item.solutionCode === 'HCL')
}

function referenceValue(item) {
  if (item.solutionCode === 'NAOH' && item.referenceConcentrationOverridden !== '1') {
    if ((record.value?.items || []).length > 1) return rawAverage(findHcl())
    return positiveNumber(item.referenceConcentrationAuto ?? item.referenceConcentration)
  }
  return positiveNumber(item.referenceConcentration)
}

function rawTrialResult(item, trial) {
  const standardVolume = positiveNumber(trial?.standardVolume)
  const referenceConcentration = referenceValue(item)
  const referenceVolume = positiveNumber(item.referenceVolume)
  const factor = positiveNumber(item.formulaFactor)
  if (!standardVolume || !referenceConcentration || !referenceVolume || !factor) return null
  return factor * referenceConcentration * referenceVolume / standardVolume
}

function rawAverage(item) {
  if (!item || item.trials?.length !== 3) return null
  const values = item.trials.map(trial => rawTrialResult(item, trial))
  if (values.some(value => value === null)) return null
  return values.reduce((sum, value) => sum + value, 0) / 3
}

function significant(value) {
  if (value === null || value === undefined || !Number.isFinite(Number(value))) return '-'
  return Number(value).toPrecision(4)
}

function trialResultDisplay(item, trial) {
  return significant(rawTrialResult(item, trial))
}

function averageDisplay(item) {
  return significant(rawAverage(item))
}

function referenceDisplay(item) {
  return significant(referenceValue(item))
}

function positiveNumber(value) {
  const number = Number(value)
  return Number.isFinite(number) && number > 0 ? number : null
}

function valueOrDash(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function toggleOverride(item, value) {
  if (value !== '1') {
    item.referenceConcentration = (record.value?.items || []).length > 1
      ? rawAverage(findHcl())
      : item.referenceConcentrationAuto
  }
  renderSheet()
}

function renderSheet() {
  const item = naohItem.value
  if (item && item.referenceConcentrationOverridden !== '1') {
    item.referenceConcentration = (record.value?.items || []).length > 1
      ? rawAverage(findHcl())
      : item.referenceConcentrationAuto
  }
  calculationRevision.value += 1
  nextTick(() => hotRef.value?.hotInstance?.render())
}

function handleHotChange(changes, source) {
  if (!changes || source === 'loadData') return
  for (const [row, property, oldValue, newValue] of changes) {
    const sourceRow = hotRows.value[row]
    if (!sourceRow) continue
    if (property === 'standardVolume') {
      if (newValue === null || newValue === '') {
        sourceRow.trial.standardVolume = null
        sourceRow.standardVolume = null
      } else {
        const number = Number(newValue)
        sourceRow.trial.standardVolume = Number.isFinite(number) ? number : oldValue
        sourceRow.standardVolume = sourceRow.trial.standardVolume
      }
      continue
    }
    const customNameProperty = sourceRow.item?.builtIn !== '1'
      && ['solutionName', 'referenceSolutionName'].includes(property)
    const concentrationProperty = ['nominalConcentration', 'referenceVolume'].includes(property)
      || (property === 'referenceConcentration'
        && (sourceRow.item?.solutionCode !== 'NAOH'
          || sourceRow.item?.referenceConcentrationOverridden === '1'))
    if (!customNameProperty && !concentrationProperty) continue
    if (['nominalConcentration', 'referenceConcentration', 'referenceVolume'].includes(property)) {
      const number = Number(newValue)
      sourceRow.item[property] = newValue === null || newValue === ''
        ? null
        : (Number.isFinite(number) ? number : oldValue)
    } else {
      sourceRow.item[property] = newValue == null ? '' : String(newValue)
      if (property === 'solutionName' && singleSolutionRecord.value) {
        record.value.recordName = sourceRow.item.solutionName
      }
    }
    hotRows.value.filter(candidate => candidate.item?.id === sourceRow.item.id)
      .forEach(candidate => { candidate[property] = sourceRow.item[property] })
  }
  renderSheet()
}

function volumeValidator(value, callback) {
  if (value === null || value === '') {
    callback(true)
    return
  }
  const number = Number(value)
  callback(Number.isFinite(number) && number > 0)
}

function sourceRow(instance, row) {
  return instance.getSourceDataAtRow(row) || {}
}

function textRenderer(instance, td, row, col, prop, value, cellProperties, displayValue) {
  Handsontable.renderers.TextRenderer(instance, td, row, col, prop, value, cellProperties)
  td.textContent = displayValue ?? ''
}

function dateRenderer(instance, td, row, col, prop, value, cellProperties) {
  const data = sourceRow(instance, row)
  textRenderer(instance, td, row, col, prop, value, cellProperties,
    data.rowInGroup === 0 ? record.value?.calibrationDate || '' : '')
}

function solutionRenderer(instance, td, row, col, prop, value, cellProperties) {
  const data = sourceRow(instance, row)
  textRenderer(instance, td, row, col, prop, value, cellProperties, data.item?.solutionName || '')
}

function nominalRenderer(instance, td, row, col, prop, value, cellProperties) {
  const data = sourceRow(instance, row)
  textRenderer(instance, td, row, col, prop, value, cellProperties, compactNumber(data.item?.nominalConcentration))
}

function referenceNameRenderer(instance, td, row, col, prop, value, cellProperties) {
  const data = sourceRow(instance, row)
  textRenderer(instance, td, row, col, prop, value, cellProperties, data.item?.referenceSolutionName || '')
}

function referenceRenderer(instance, td, row, col, prop, value, cellProperties) {
  const data = sourceRow(instance, row)
  const item = data.item
  const reference = referenceValue(item)
  const displayValue = item?.solutionCode === 'NAOH' && item.referenceConcentrationOverridden !== '1'
    ? significant(reference)
    : compactNumber(reference)
  textRenderer(instance, td, row, col, prop, value, cellProperties, displayValue)
}

function volumeRenderer(instance, td, row, col, prop, value, cellProperties) {
  textRenderer(instance, td, row, col, prop, value, cellProperties, formatVolume(value))
}

function referenceVolumeRenderer(instance, td, row, col, prop, value, cellProperties) {
  const data = sourceRow(instance, row)
  textRenderer(instance, td, row, col, prop, value, cellProperties, compactNumber(data.item?.referenceVolume))
}

function trialResultRenderer(instance, td, row, col, prop, value, cellProperties) {
  const data = sourceRow(instance, row)
  textRenderer(instance, td, row, col, prop, value, cellProperties, significant(rawTrialResult(data.item, data.trial)))
}

function averageRenderer(instance, td, row, col, prop, value, cellProperties) {
  const data = sourceRow(instance, row)
  textRenderer(instance, td, row, col, prop, value, cellProperties, significant(rawAverage(data.item)))
}

function operatorRenderer(instance, td, row, col, prop, value, cellProperties) {
  const data = sourceRow(instance, row)
  textRenderer(instance, td, row, col, prop, value, cellProperties,
    data.rowInGroup === 0 ? record.value?.operatorName || '' : '')
}

function remarkRenderer(instance, td, row, col, prop, value, cellProperties) {
  const data = sourceRow(instance, row)
  textRenderer(instance, td, row, col, prop, value, cellProperties,
    data.rowInGroup === 0 ? record.value?.remark || '' : '')
}

function compactNumber(value) {
  if (value === null || value === undefined || value === '') return ''
  const number = Number(value)
  if (!Number.isFinite(number)) return value
  return number.toFixed(10).replace(/0+$/, '').replace(/\.$/, '')
}

function formatVolume(value) {
  if (value === null || value === undefined || value === '') return ''
  const number = Number(value)
  if (!Number.isFinite(number)) return value
  return number.toFixed(4).replace(/0$/, '')
}

function preparePayload() {
  const payload = JSON.parse(JSON.stringify(record.value))
  const hclAverage = rawAverage(findHcl())
  payload.items.forEach(item => {
    if (payload.items.length > 1 && item.solutionCode === 'NAOH'
        && item.referenceConcentrationOverridden !== '1') {
      item.referenceConcentration = hclAverage
    }
  })
  return payload
}

function validateHeader() {
  if (!record.value?.calibrationDate) {
    ElMessage.warning('请选择标定日期')
    return false
  }
  return true
}

async function saveRecord(showMessage = true) {
  if (!validateHeader()) return false
  saving.value = true
  try {
    const res = await updateSolutionCalibration(preparePayload())
    setRecord(res.data)
    emit('changed')
    if (showMessage) ElMessage.success('保存成功')
    return true
  } finally {
    saving.value = false
  }
}

async function finishRecord() {
  if (!validateRecordConcentrations()) return
  if (!validateCustomItems()) return
  if (!record.value.items.every(item => rawAverage(item) !== null)) {
    ElMessage.warning('请完整录入每种溶液的3个平行样')
    return
  }
  completing.value = true
  try {
    const saved = await saveRecord(false)
    if (!saved) return
    const res = await completeSolutionCalibration(props.recordId)
    setRecord(res.data)
    emit('changed')
    ElMessage.success('标定已完成')
  } finally {
    completing.value = false
  }
}

async function reopenRecord() {
  await ElMessageBox.confirm('重新编辑后记录将恢复为草稿，修改完成后需要再次完成标定。', '重新编辑', {
    type: 'warning',
    confirmButtonText: '重新编辑',
    cancelButtonText: '取消'
  })
  reopening.value = true
  try {
    const res = await reopenSolutionCalibration(props.recordId)
    setRecord(res.data)
    emit('changed')
    ElMessage.success('已恢复为草稿')
  } finally {
    reopening.value = false
  }
}

async function restoreRecord() {
  await ElMessageBox.confirm('恢复后记录将变为草稿，并在当前页面继续编辑。', '恢复有效', {
    type: 'warning',
    confirmButtonText: '恢复并编辑',
    cancelButtonText: '取消'
  })
  restoring.value = true
  try {
    const res = await restoreSolutionCalibration(props.recordId)
    setRecord(res.data)
    emit('changed')
    ElMessage.success('已恢复为草稿，可继续编辑')
  } finally {
    restoring.value = false
  }
}

function validateCustomItems() {
  for (const item of customItems.value) {
    if (!item.solutionName?.trim() || !item.referenceSolutionName?.trim()) {
      ElMessage.warning('请完整填写自定义溶液名称和基准溶液名称')
      return false
    }
    if (positiveNumber(item.formulaFactor) === null) {
      ElMessage.warning('自定义溶液计算系数必须大于0')
      return false
    }
  }
  return true
}

function validateRecordConcentrations() {
  for (const item of record.value.items) {
    if (positiveNumber(item.nominalConcentration) === null) {
      ElMessage.warning(`${item.solutionName || '标定溶液'}的C标必须大于0`)
      return false
    }
    if (referenceValue(item) === null) {
      ElMessage.warning(`${item.solutionName || '标定溶液'}的C基必须大于0`)
      return false
    }
    if (positiveNumber(item.referenceVolume) === null) {
      ElMessage.warning(`${item.solutionName || '标定溶液'}的V基必须大于0`)
      return false
    }
  }
  return true
}

async function exportRecord() {
  if (editable.value) {
    const saved = await saveRecord(false)
    if (!saved) return
  }
  exporting.value = true
  try {
    const res = await exportSolutionCalibration(props.recordId)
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
</script>

<style lang="scss" scoped>
.editor-body {
  min-height: 320px;
}

.record-heading {
  padding: 14px 16px 2px;
  margin-bottom: 14px;
  background: #f8f9fb;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.record-form {
  display: grid;
  grid-template-columns: minmax(280px, 1.4fr) 300px 180px minmax(160px, 0.8fr);
  gap: 0 12px;
}

.record-form :deep(.el-form-item) {
  margin-right: 0;
}

.record-form :deep(.el-form-item__content),
.record-form :deep(.el-input),
.record-form :deep(.el-date-editor) {
  min-width: 0;
  width: 100%;
}

.sheet-toolbar {
  min-height: 46px;
  padding: 7px 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  background: #f8f9fb;
  border: 1px solid #dfe3e8;
  border-bottom: 0;
}

.reference-control,
.custom-factor-control {
  display: flex;
  align-items: center;
  gap: 10px;
}

.control-label {
  color: #4b5563;
  font-size: 13px;
  font-weight: 600;
}

.reference-input {
  width: 150px;
}

.auto-reference {
  color: #23784c;
  font-size: 13px;
  font-variant-numeric: tabular-nums;
}

.excel-sheet {
  width: 100%;
  min-height: 250px;
  overflow: hidden;
  border: 1px solid #b8bec7;
  background: #fff;
}

.sheet-toolbar + .excel-sheet {
  border-top: 0;
}

.excel-sheet :deep(.handsontable) {
  color: #3f4752;
  font-size: 12px;
}

.excel-sheet :deep(.handsontable th) {
  color: #374151;
  background: #eef1f5;
  border-color: #adb5c0;
  font-weight: 600;
  vertical-align: middle;
}

.excel-sheet :deep(.handsontable th .colHeader) {
  white-space: normal;
  line-height: 16px;
}

.excel-sheet :deep(.handsontable td) {
  padding: 0 7px;
  background: #fff;
  border-color: #cfd5dd;
  font-variant-numeric: tabular-nums;
}

.excel-sheet :deep(.handsontable td.solution-input-cell) {
  color: #7a5b16;
  background: #fff4cc;
  box-shadow: inset 0 0 0 1px #f0d98a;
}

.excel-sheet :deep(.handsontable td.solution-parameter-cell) {
  color: #245b70;
  background: #dff2f7;
  box-shadow: inset 0 0 0 1px #a9d7e2;
}

.excel-sheet :deep(.handsontable td.solution-result-cell) {
  color: #23784c;
  background: #f8fbf9;
}

.excel-sheet :deep(.handsontable td.solution-average-cell) {
  color: #08783d;
  background: #eef8f2;
  font-weight: 700;
}

.excel-sheet :deep(.handsontable td.solution-group-end) {
  border-bottom: 2px solid #9ea7b3;
}

.excel-sheet :deep(.handsontable td.htDimmed) {
  color: inherit;
}

.excel-sheet :deep(.handsontable .wtBorder) {
  background-color: var(--el-color-primary) !important;
}

.dialog-footer {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.footer-primary-actions {
  display: flex;
  gap: 8px;
}

@media (max-width: 1100px) {
  .record-form {
    grid-template-columns: 1fr 1fr;
  }
}
</style>

<style lang="scss">
.calibration-editor-dialog {
  max-width: calc(100vw - 40px);
}

.calibration-editor-dialog .el-dialog__body {
  padding-top: 10px;
}
</style>
