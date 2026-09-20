<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()"
               title="标准溶液标定" right-icon="plusempty" @clickRight="showCreate" />

  <scroll-view scroll-y="true" class="scroll_y" refresher-enabled :refresher-triggered="refreshing"
               @refresherrefresh="refresh">
    <view class="list-card">
      <view class="list-view">
        <view class="query-row">
          <uni-easyinput v-model="query.recordName" prefix-icon="search" placeholder="请输入记录名称"
                         @confirm="loadRecords" />
          <picker class="status-picker" :range="statusOptions" range-key="label" @change="onStatusChange">
            <view class="status-picker-value">
              <text>{{ currentStatusLabel }}</text>
              <uni-icons type="down" size="14" color="#999" />
            </view>
          </picker>
        </view>
        <view class="date-query-row">
          <uni-datetime-picker v-model="query.startDate" type="date" placeholder="开始日期" />
          <text>至</text>
          <uni-datetime-picker v-model="query.endDate" type="date" placeholder="结束日期" />
        </view>
        <view class="query-actions">
          <button size="mini" class="query-button" @click="loadRecords">
            <uni-icons type="search" size="16" color="#fff" /> 查询
          </button>
          <button size="mini" class="select-button" :class="{ active: selectionMode }"
                  @click="toggleSelectionMode">
            <uni-icons type="checkbox" size="16" :color="selectionMode ? '#fff' : '#555'" />
            {{ selectionMode ? '取消选择' : '选择记录' }}
          </button>
          <button size="mini" class="export-button" @click="exportRecords">
            <uni-icons type="download" size="16" color="#F23F58" />
            {{ selectedIds.length ? `导出(${selectedIds.length})` : '导出' }}
          </button>
        </view>
      </view>
    </view>

    <view v-if="selectionMode && records.length" class="selection-toolbar">
      <text>已选择 {{ selectedIds.length }} 条</text>
      <text class="selection-action" @click="toggleSelectAll">
        {{ allVisibleSelected ? '取消全选' : '全选当前列表' }}
      </text>
    </view>

    <view v-if="!loading && records.length === 0" class="no-data">暂无数据</view>

    <uni-list v-else>
      <uni-list-item v-for="record in records" :key="record.id" clickable :show-arrow="!selectionMode"
                     @click="handleRecordClick(record)">
        <template #header>
          <view v-if="selectionMode" class="selection-indicator" @click.stop="toggleRecord(record.id)">
            <uni-icons :type="isSelected(record.id) ? 'checkbox-filled' : 'circle'" size="22"
                       :color="isSelected(record.id) ? '#F23F58' : '#b8bec8'" />
          </view>
          <view class="record-info">
            <view class="record-title-row">
              <text class="record-title">{{ record.recordName }}</text>
              <text class="status-tag" :class="'status-' + record.status">{{ statusText(record.status) }}</text>
            </view>
            <view class="mt-1 fs-6 text-black-50">
              {{ record.calibrationDate }}　操作人：{{ record.operatorName || '-' }}
            </view>
            <view v-if="Number(record.itemCount) <= 1" class="result-line text-black-50">
              标定结果 {{ formatResult(record.calibrationResult) }} mol/L
            </view>
            <view v-else class="result-line text-black-50">
              HCl {{ formatResult(record.hclResult) }}　 NaOH {{ formatResult(record.naohResult) }}
            </view>
            <view v-if="Number(record.itemCount) > 1" class="result-line text-black-50">
              EDTA {{ formatResult(record.edtaResult) }}　 AgNO₃ {{ formatResult(record.agno3Result) }}
            </view>
          </view>
        </template>
        <template #footer>
          <view class="progress-text">{{ record.completedCount || 0 }}/{{ record.itemCount || 0 }}</view>
        </template>
      </uni-list-item>
    </uni-list>

    <uni-load-more v-if="loading" status="loading" />
  </scroll-view>

  <uni-popup ref="createPopup" type="bottom" background-color="#fff">
    <view class="popup-form">
      <view class="popup-title">新建标定记录</view>
      <uni-forms ref="createFormRef" :model="createForm" :rules="createRules" validate-trigger="blur"
                 :label-width="100" border>
        <uni-forms-item required label="标定溶液" name="solutionDefinitionId">
          <picker class="solution-picker" mode="selector" :range="definitionOptions" range-key="solutionName"
                  @change="onDefinitionChange">
            <view class="solution-picker-value">
              <text :class="{ placeholder: !createForm.solutionDefinitionId }">{{ selectedDefinitionName }}</text>
              <uni-icons type="down" size="14" color="#999" />
            </view>
          </picker>
        </uni-forms-item>
        <view v-if="customDefinitions.length" class="definition-manage-entry" @click="showDefinitionManager">
          <uni-icons type="gear" size="17" color="#F23F58" />
          <text>管理自定义溶液</text>
          <uni-icons type="right" size="15" color="#b0b4bc" />
        </view>
        <uni-forms-item v-if="createForm.solutionDefinitionId === CUSTOM_SOLUTION"
                        required label="溶液名称" name="customSolutionName">
          <uni-easyinput v-model="createForm.customSolutionName" placeholder="请输入新溶液名称" />
        </uni-forms-item>
        <uni-forms-item required label="标定日期" name="calibrationDate">
          <uni-datetime-picker v-model="createForm.calibrationDate" type="date" />
        </uni-forms-item>
        <uni-forms-item label="备注" name="remark">
          <uni-easyinput v-model="createForm.remark" type="textarea" placeholder="请输入备注" />
        </uni-forms-item>
      </uni-forms>
      <button v-debounce class="primary-button" :loading="submitting" @click="createRecord">创建</button>
      <button class="cancel-button" @click="createPopup.close()">取消</button>
    </view>
  </uni-popup>

  <uni-popup ref="definitionPopup" type="bottom" background-color="#fff" :is-mask-click="false">
    <view class="definition-manager">
      <view class="popup-title">管理自定义溶液</view>
      <scroll-view scroll-y class="definition-list">
        <view v-if="!customDefinitions.length" class="definition-empty">暂无自定义溶液</view>
        <view v-for="definition in customDefinitions" :key="definition.id" class="definition-item">
          <text class="definition-name">{{ definition.solutionName }}</text>
          <button class="definition-delete" :loading="deletingDefinitionId === definition.id"
                  :disabled="Boolean(deletingDefinitionId)"
                  @click="confirmDeleteDefinition(definition)">
            <uni-icons type="trash" size="17" color="#F23F58" />
            <text>删除</text>
          </button>
        </view>
      </scroll-view>
      <view class="definition-tip">删除后仅从后续下拉选项中移除，已有标定记录仍会保留。</view>
      <button class="cancel-button" @click="backToCreate">返回新建</button>
    </view>
  </uni-popup>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useNavBar } from '@/public/hook/useNavBar'
import config from '@/config'
import {
  addSolutionCalibration,
  deleteCustomSolutionDefinition,
  exportSolutionCalibrations,
  getSolutionDefinitions,
  listSolutionCalibration
} from '@/api/soiltest/solutionCalibration'

const records = ref([])
const loading = ref(false)
const refreshing = ref(false)
const submitting = ref(false)
const createPopup = ref(null)
const definitionPopup = ref(null)
const createFormRef = ref(null)
const definitions = ref([])
const deletingDefinitionId = ref('')
const selectionMode = ref(false)
const selectedIds = ref([])
const CUSTOM_SOLUTION = '__CUSTOM__'
const statusOptions = [
  { label: '全部状态', value: '' },
  { label: '草稿', value: '0' },
  { label: '已完成', value: '1' },
  { label: '已作废', value: '2' }
]
const query = ref({ recordName: '', status: '', startDate: '', endDate: '', pageNum: 1, pageSize: 200 })
const createForm = ref(defaultCreateForm())
const createRules = {
  solutionDefinitionId: { rules: [{ required: true, errorMessage: '请选择标定溶液' }] },
  customSolutionName: { rules: [{ required: true, errorMessage: '请输入新溶液名称' }] },
  calibrationDate: { rules: [{ required: true, errorMessage: '请选择标定日期' }] }
}
const currentStatusLabel = computed(() => statusOptions.find(item => item.value === query.value.status)?.label || '全部状态')
const definitionOptions = computed(() => [
  ...definitions.value,
  { id: CUSTOM_SOLUTION, solutionName: '新建自定义溶液' }
])
const customDefinitions = computed(() => definitions.value
  .filter(definition => String(definition.builtIn) !== '1'))
const selectedDefinitionName = computed(() => definitionOptions.value
  .find(item => item.id === createForm.value.solutionDefinitionId)?.solutionName || '请选择标定溶液')
const selectedIdSet = computed(() => new Set(selectedIds.value))
const allVisibleSelected = computed(() => records.value.length > 0
  && records.value.every(record => selectedIdSet.value.has(String(record.id))))

onShow(loadRecords)

function today() {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}

function defaultCreateForm() {
  return { solutionDefinitionId: '', customSolutionName: '', calibrationDate: today(), remark: '' }
}

async function loadRecords() {
  if (!validDateRange()) return
  loading.value = true
  try {
    const res = await listSolutionCalibration(query.value)
    records.value = res.rows || []
    const visibleIds = new Set(records.value.map(record => String(record.id)))
    selectedIds.value = selectedIds.value.filter(id => visibleIds.has(id))
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function refresh() {
  refreshing.value = true
  loadRecords()
}

function onStatusChange(event) {
  query.value.status = statusOptions[Number(event.detail.value)].value
  loadRecords()
}

async function showCreate() {
  createForm.value = defaultCreateForm()
  await loadDefinitions()
  createPopup.value.open()
}

async function loadDefinitions() {
  const res = await getSolutionDefinitions()
  definitions.value = res.data || []
}

function showDefinitionManager() {
  createPopup.value.close()
  setTimeout(() => definitionPopup.value.open(), 200)
}

function backToCreate() {
  definitionPopup.value.close()
  setTimeout(() => createPopup.value.open(), 200)
}

function confirmDeleteDefinition(definition) {
  uni.showModal({
    title: '删除自定义溶液',
    content: `确认删除“${definition.solutionName}”？已有标定记录仍会保留。`,
    confirmText: '删除',
    confirmColor: '#F23F58',
    success: result => {
      if (result.confirm) removeCustomDefinition(definition)
    }
  })
}

async function removeCustomDefinition(definition) {
  if (deletingDefinitionId.value) return
  deletingDefinitionId.value = definition.id
  try {
    await deleteCustomSolutionDefinition(definition.id)
    if (createForm.value.solutionDefinitionId === definition.id) {
      createForm.value.solutionDefinitionId = ''
    }
    await loadDefinitions()
    uni.showToast({ title: '删除成功', icon: 'success' })
  } finally {
    deletingDefinitionId.value = ''
  }
}

function onDefinitionChange(event) {
  const definition = definitionOptions.value[Number(event.detail.value)]
  createForm.value.solutionDefinitionId = definition?.id || ''
  if (definition?.id !== CUSTOM_SOLUTION) createForm.value.customSolutionName = ''
}

async function createRecord() {
  try {
    await createFormRef.value.validate()
  } catch (error) {
    return
  }
  if (createForm.value.solutionDefinitionId === CUSTOM_SOLUTION
      && !createForm.value.customSolutionName.trim()) {
    uni.showToast({ title: '请输入新溶液名称', icon: 'none' })
    return
  }
  submitting.value = true
  try {
    const custom = createForm.value.solutionDefinitionId === CUSTOM_SOLUTION
    const res = await addSolutionCalibration({
      solutionDefinitionId: custom ? null : createForm.value.solutionDefinitionId,
      customSolutionName: custom ? createForm.value.customSolutionName.trim() : null,
      calibrationDate: createForm.value.calibrationDate,
      remark: createForm.value.remark
    })
    createPopup.value.close()
    openDetail(res.data.id)
  } finally {
    submitting.value = false
  }
}

function openDetail(id) {
  uni.navigateTo({ url: '/pages/soiltest/solutionCalibration/detail?id=' + id })
}

function toggleSelectionMode() {
  selectionMode.value = !selectionMode.value
  if (!selectionMode.value) selectedIds.value = []
}

function handleRecordClick(record) {
  if (selectionMode.value) {
    toggleRecord(record.id)
    return
  }
  openDetail(record.id)
}

function isSelected(id) {
  return selectedIdSet.value.has(String(id))
}

function toggleRecord(id) {
  const normalizedId = String(id)
  selectedIds.value = isSelected(normalizedId)
    ? selectedIds.value.filter(item => item !== normalizedId)
    : [...selectedIds.value, normalizedId]
}

function toggleSelectAll() {
  selectedIds.value = allVisibleSelected.value
    ? []
    : records.value.map(record => String(record.id))
}

function statusText(status) {
  return { '0': '草稿', '1': '已完成', '2': '已作废' }[String(status)] || '-'
}

function formatResult(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function validDateRange() {
  if (query.value.startDate && query.value.endDate && query.value.startDate > query.value.endDate) {
    uni.showToast({ title: '开始日期不能晚于结束日期', icon: 'none' })
    refreshing.value = false
    return false
  }
  return true
}

async function exportRecords() {
  if (!validDateRange()) return
  if (selectionMode.value && selectedIds.value.length === 0) {
    uni.showToast({ title: '请至少选择一条标定记录', icon: 'none' })
    return
  }
  uni.showLoading({ title: '正在生成...' })
  try {
    const payload = selectedIds.value.length
      ? { ids: selectedIds.value }
      : {
          recordName: query.value.recordName || null,
          status: query.value.status || null,
          startDate: query.value.startDate || null,
          endDate: query.value.endDate || null
        }
    const res = await exportSolutionCalibrations(payload)
    openFile(res.data)
  } finally {
    uni.hideLoading()
  }
}

function openFile(path) {
  const url = path?.startsWith('http') ? path : config.fileUrl + path
  // #ifdef APP-PLUS
  uni.downloadFile({
    url,
    success: result => {
      if (result.statusCode === 200) uni.openDocument({ filePath: result.tempFilePath, showMenu: true })
    },
    fail: () => uni.showToast({ title: '下载失败', icon: 'none' })
  })
  // #endif
  // #ifdef H5
  window.open(url)
  // #endif
}
</script>

<style scoped>
.query-row {
  width: 100%;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 110px;
  gap: 10px;
  align-items: center;
}

.date-query-row {
  width: 100%;
  margin-top: 10px;
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto minmax(0, 1fr);
  gap: 8px;
  align-items: center;
  color: #777;
  font-size: 13px;
}

.query-actions {
  width: 100%;
  margin-top: 10px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.query-actions button {
  width: 100%;
  min-width: 0;
  height: 34px;
  margin: 0;
  padding: 0 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  border-radius: 5px;
  font-size: 13px;
  line-height: 34px;
}

.query-actions button::after { border: 0; }
.query-button { color: #fff; background: #F23F58; }
.select-button { color: #555; background: #f5f6f8; border: 1px solid #e0e3e8; }
.select-button.active { color: #fff; background: #687386; border-color: #687386; }
.export-button { color: #F23F58; background: #fff; border: 1px solid #f1b9c1; }

.selection-toolbar {
  min-height: 42px;
  padding: 0 15px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-sizing: border-box;
  border-top: 1px solid #edf0f4;
  border-bottom: 1px solid #edf0f4;
  background: #fff;
  color: #555;
  font-size: 13px;
}

.selection-action {
  padding: 10px 0 10px 16px;
  color: #F23F58;
}

.status-picker {
  height: 35px;
  border: 1px solid #e5e5e5;
  border-radius: 4px;
}

.status-picker-value {
  width: 100%;
  height: 35px;
  padding: 0 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-sizing: border-box;
  color: #666;
  font-size: 13px;
}

.solution-picker {
  display: block;
  width: 100%;
  min-width: 0;
  height: 36px;
  max-height: 36px;
  box-sizing: border-box;
  overflow: hidden;
}

.solution-picker-value {
  width: 100%;
  height: 36px;
  padding: 0 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  box-sizing: border-box;
  overflow: hidden;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  color: #303133;
  font-size: 13px;
}

.solution-picker-value text {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.solution-picker-value .placeholder {
  color: #a8abb2;
}

.record-info {
  width: 560rpx;
}

.selection-indicator {
  width: 44rpx;
  min-width: 44rpx;
  margin-right: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.selection-indicator + .record-info {
  width: 504rpx;
}

.record-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.record-title {
  max-width: 430rpx;
  font-size: 15px;
  color: #333c4f;
  font-weight: 500;
  overflow-wrap: anywhere;
}

.status-tag {
  padding: 2px 7px;
  border-radius: 3px;
  font-size: 11px;
}

.status-0 { color: #d48500; background: #fff4dc; }
.status-1 { color: #159447; background: #e8f8ee; }
.status-2 { color: #888; background: #f0f0f0; }

.result-line {
  margin-top: 4px;
  font-size: 12px;
}

.progress-text {
  min-width: 34px;
  text-align: right;
  color: #999;
  font-size: 12px;
}

.no-data {
  padding-top: 30px;
  text-align: center;
  color: #999;
  font-size: 16px;
}

.popup-form {
  padding: 15px 15rpx calc(15px + env(safe-area-inset-bottom));
}

.popup-form :deep(.uni-forms-item__content) {
  min-width: 0;
}

.popup-form :deep(.uni-easyinput),
.popup-form :deep(.uni-date-editor) {
  width: 100%;
}

.popup-title {
  margin: 0 20rpx 15px;
  font-size: 16px;
  font-weight: 500;
  color: #333c4f;
}

.definition-manage-entry {
  min-height: 40px;
  margin: -5px 0 10px 100px;
  padding: 0 10px;
  display: flex;
  align-items: center;
  gap: 6px;
  box-sizing: border-box;
  color: #F23F58;
  font-size: 13px;
}

.definition-manage-entry text {
  flex: 1;
}

.definition-manager {
  padding: 15px 15px calc(15px + env(safe-area-inset-bottom));
}

.definition-list {
  max-height: 46vh;
  border-top: 1px solid #edf0f4;
  border-bottom: 1px solid #edf0f4;
}

.definition-item {
  min-height: 52px;
  padding: 0 4px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid #edf0f4;
}

.definition-item:last-child {
  border-bottom: 0;
}

.definition-name {
  flex: 1;
  min-width: 0;
  color: #333c4f;
  font-size: 14px;
  overflow-wrap: anywhere;
}

.definition-delete {
  width: 74px;
  height: 34px;
  margin: 0;
  padding: 0 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  border: 1px solid #f1b9c1;
  border-radius: 5px;
  background: #fff;
  color: #F23F58;
  font-size: 13px;
  line-height: 34px;
}

.definition-delete::after {
  border: 0;
}

.definition-empty {
  padding: 32px 0;
  text-align: center;
  color: #999;
  font-size: 14px;
}

.definition-tip {
  padding: 10px 4px 12px;
  color: #909399;
  font-size: 12px;
  line-height: 18px;
}
</style>
