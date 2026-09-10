<template>
  <el-dialog v-model="visible" title="发起原始记录校核" class="original-approval-create-dialog" width="min(1120px, calc(100vw - 24px))" append-to-body destroy-on-close :close-on-click-modal="false" @closed="resetSelection">
    <div v-loading="loading" class="original-create">
      <el-alert v-if="metadata.configurationError" :title="metadata.configurationError" type="error" :closable="false" />
      <el-form :model="form" label-width="80px" class="filter-form" :class="{ 'has-entrust': form.businessType !== '3' }">
        <el-form-item label="试验类型"><el-select v-model="form.businessType" @change="changeType"><el-option v-for="item in originalTypes" :key="item.value" v-bind="item" /></el-select></el-form-item>
        <el-form-item v-if="form.businessType !== '3'" label="委托"><el-select v-model="filter.entrustId" clearable placeholder="请选择委托" @change="queryCandidates"><el-option v-for="item in entrusts" :key="item.value" v-bind="item" /></el-select></el-form-item>
        <el-form-item label="样品查询"><el-input v-model="filter.keyword" placeholder="孔号、试样编号或岩性" clearable @keyup.enter="queryCandidates" /></el-form-item>
        <div class="filter-actions"><el-button type="primary" :icon="Search" @click="queryCandidates">查询</el-button><el-button :icon="Refresh" @click="resetFilter">重置</el-button></div>
      </el-form>
      <div class="selection-bar">
        <span>共 {{ candidates.length }} 个，可提交 {{ available.length }} 个，已选 {{ selected.length }} 个</span>
        <div class="selection-actions"><el-button :icon="Select" @click="selectFiltered">全选筛选结果</el-button><el-button @click="selectProject">选择项目全部</el-button><el-button @click="resetSelection">清空选择</el-button></div>
      </div>
      <div class="candidate-table">
        <el-table ref="table" :data="pagedCandidates" row-key="sampleKey" border stripe height="100%" @selection-change="selectionChanged">
          <el-table-column type="selection" width="48" :reserve-selection="true" :selectable="row => row.selectable" />
          <el-table-column prop="boreholeCode" label="孔号" min-width="110" show-overflow-tooltip />
          <el-table-column prop="sampleNo" label="试样编号" min-width="140" show-overflow-tooltip />
          <el-table-column prop="sampleDepth" label="深度" width="115" />
          <el-table-column prop="updateTime" label="更新时间" width="165" />
          <el-table-column label="校核状态" width="130"><template #default="{ row }"><el-tag :type="originalStatusType(row.status)">{{ originalStatuses[row.status] || row.status }}</el-tag></template></el-table-column>
          <el-table-column prop="reason" label="说明" min-width="200" show-overflow-tooltip />
        </el-table>
      </div>
      <el-pagination v-model:current-page="page" :page-size="20" :total="candidates.length" layout="total, prev, pager, next" class="pagination" />
      <el-form label-width="95px" class="confirmation-form">
        <el-form-item label="所属项目"><span class="project-name">{{ metadata.projectName }}</span></el-form-item>
        <el-form-item label="批次名称"><el-input v-model="form.title" maxlength="200" /></el-form-item>
        <el-form-item label="试验者"><div class="signature-row"><span>{{ metadata.submitterName || '-' }}</span><el-image v-if="signatureUrl" :src="signatureUrl" fit="contain" class="signature" /><span v-else class="missing-sign">未配置签名</span></div></el-form-item>
        <el-form-item label="校核角色"><div class="reviewer-info"><span>{{ reviewerRoleText }}</span><span class="reviewer-candidates">候选人员：{{ reviewerCandidatesText }}</span></div></el-form-item>
        <template v-if="form.businessType === '3'">
          <el-form-item label="执行标准"><el-select v-model="form.executionStandard"><el-option v-for="item in rockStandards" :key="item.value" v-bind="item" /></el-select></el-form-item>
          <el-form-item label="导出选项"><div class="export-options"><el-checkbox v-model="form.instrumentChecked">勾选仪器设备</el-checkbox><el-checkbox v-model="form.includeWeatheringDegree">包含风化程度列</el-checkbox></div></el-form-item>
        </template>
      </el-form>
    </div>
    <template #footer><el-button @click="visible = false" :disabled="submitting">取消</el-button><el-button type="primary" :icon="Promotion" :loading="submitting" :disabled="!selected.length || !metadata.canSubmit || !!metadata.configurationError" @click="submit">确认并发起校核</el-button></template>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Select, Promotion } from '@element-plus/icons-vue'
import { listEntrust } from '@/api/project/soiltest/entrust'
import { originalApprovalMetadata, originalApprovalCandidates, preflightOriginalApproval, submitOriginalApproval, originalTypes, originalStatuses, originalStatusType, rockStandards } from '@/api/project/soiltest/originalApproval'
const emit = defineEmits(['submitted'])
const visible = ref(false), loading = ref(false), submitting = ref(false), metadata = ref({}), candidates = ref([]), selected = ref([]), entrusts = ref([]), page = ref(1), table = ref()
const filter = ref({ entrustId: '', keyword: '' })
const form = ref({}), requestKey = ref('')
const signatureUrl = computed(() => metadata.value.signature ? (metadata.value.signature.startsWith('http') ? metadata.value.signature : import.meta.env.VITE_APP_BASE_API + metadata.value.signature) : '')
const reviewerRoleText = computed(() => `${metadata.value.reviewerRoleName || '校核人员'}（${metadata.value.reviewerRoleKey || 'verification'}）`)
const reviewerCandidatesText = computed(() => (metadata.value.reviewerCandidates || []).map(item => item.userName).filter(Boolean).join('、') || '暂无可用人员')
const available = computed(() => candidates.value.filter(row => row.selectable))
const pagedCandidates = computed(() => candidates.value.slice((page.value - 1) * 20, page.value * 20))
let sequence = 0
async function open(projectId, businessType = '3', previous = null, conditions = {}) {
  visible.value = true
  form.value = { projectId, businessType, title: '', executionStandard: 'GB_T_50266_2013', instrumentChecked: true, includeWeatheringDegree: false, previousId: previous?.id }
  filter.value = { entrustId: conditions.entrustId || '', keyword: conditions.keyword || '' }
  requestKey.value = `${Date.now()}-${Math.random().toString(36).slice(2)}`
  metadata.value = {}; resetSelection(); loading.value = true
  try {
    const [meta, orders] = await Promise.all([originalApprovalMetadata(projectId), listEntrust({ projectId, pageNum: 1, pageSize: 99999 })])
    metadata.value = meta.data || {}
    form.value.executionStandard = metadata.value.exportDefaults?.executionStandard || 'GB_T_50266_2013'
    form.value.instrumentChecked = metadata.value.exportDefaults?.instrumentChecked !== false
    if (previous) {
      form.value.title = previous.title
      Object.assign(form.value, JSON.parse(previous.exportOptions || '{}'))
    }
    entrusts.value = (orders.rows || []).map(item => ({ value: item.id, label: [item.testType, item.entrustDate].filter(Boolean).join(' ') }))
    await queryCandidates()
    if (previous) {
      const keys = new Set((previous.items || []).map(item => item.sampleKey))
      setSelected(available.value.filter(item => keys.has(item.sampleKey)))
    }
  } finally { loading.value = false }
}
async function queryCandidates() {
  const current = ++sequence
  resetSelection(); page.value = 1; loading.value = true
  try {
    const res = await originalApprovalCandidates({ projectId: form.value.projectId, businessType: form.value.businessType, ...filter.value })
    if (current === sequence) candidates.value = res.data || []
  } finally { if (current === sequence) loading.value = false }
}
function resetSelection() { selected.value = []; table.value?.clearSelection() }
function selectionChanged(rows) { selected.value = rows }
async function setSelected(rows) {
  resetSelection(); await nextTick()
  rows.forEach(row => table.value?.toggleRowSelection(row, true))
}
function selectFiltered() { setSelected(available.value) }
async function selectProject() { filter.value = { entrustId: '', keyword: '' }; await queryCandidates(); selectFiltered() }
async function resetFilter() { filter.value = { entrustId: '', keyword: '' }; await queryCandidates() }
async function changeType() { form.value.previousId = null; await resetFilter() }
async function submit() {
  if (submitting.value) return
  submitting.value = true
  try {
    const payload = { ...form.value, sampleKeys: selected.value.map(row => row.sampleKey), requestKey: requestKey.value }
    const check = await preflightOriginalApproval(payload)
    if (check.existingId) { visible.value = false; emit('submitted', check.existingId); return }
    const items = check.data || []
    if (items.some(item => selected.value.find(row => row.sampleKey === item.sampleKey)?.dataHash !== item.dataHash)) {
      ElMessage.warning('选中样品数据已变化，请刷新后重新选择确认')
      await queryCandidates(); return
    }
    await ElMessageBox.confirm(`本次提交 ${items.length} 个样品，试验者为 ${metadata.value.submitterName}，交由${reviewerRoleText.value}校核，候选人员：${reviewerCandidatesText.value}。确认提交？`, '确认原始记录校核', { type: 'warning' })
    const result = await submitOriginalApproval({ ...payload, dataHashes: items.map(item => item.dataHash) })
    visible.value = false; ElMessage.success('已提交，正在生成试验者签名PDF')
    emit('submitted', result.data.id)
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') console.error('原始记录校核提交失败', error)
  } finally { submitting.value = false }
}
function close() { ++sequence; visible.value = false; resetSelection() }
defineExpose({ open, close })
</script>

<style>
/* The dialog is teleported to body; keep viewport constraints local to this dialog. */
.el-dialog.original-approval-create-dialog:not(.is-fullscreen) {
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  height: min(820px, calc(100vh - 48px));
  height: min(820px, calc(100dvh - 48px));
  margin: 24px auto !important;
  overflow: hidden;
}
.original-approval-create-dialog > .el-dialog__header,
.original-approval-create-dialog > .el-dialog__footer { flex-shrink: 0; }
.original-approval-create-dialog > .el-dialog__body {
  display: flex;
  flex: 1;
  min-height: 0;
  padding: 12px 20px;
  overflow: hidden;
}
.original-approval-create-dialog > .el-dialog__footer {
  padding: 12px 20px;
  border-top: 1px solid var(--el-border-color-lighter);
}
</style>

<style scoped>
.original-create {
  display: flex;
  flex-direction: column;
  flex: 1;
  gap: 12px;
  min-width: 0;
  min-height: 0;
  overflow: auto;
}
.original-create > :not(.candidate-table) { flex-shrink: 0; }
.filter-form {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr) auto;
  gap: 10px 12px;
}
.filter-form.has-entrust { grid-template-columns: 208px minmax(0, 1fr) minmax(0, 1fr) auto; }
.filter-form :deep(.el-form-item),
.confirmation-form :deep(.el-form-item) { min-width: 0; margin: 0; }
.filter-form :deep(.el-form-item__content),
.confirmation-form :deep(.el-form-item__content) { min-width: 0; }
.filter-form :deep(.el-select),
.confirmation-form :deep(.el-select) { width: 100%; }
.filter-actions, .selection-actions { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; }
.filter-actions :deep(.el-button),
.selection-actions :deep(.el-button) { margin: 0; }
.selection-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  color: var(--el-text-color-regular);
}
.candidate-table { flex: 1 1 310px; min-height: 180px; min-width: 0; }
.pagination { justify-content: flex-end; flex-wrap: wrap; gap: 4px; margin: 0; }
.confirmation-form {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px 24px;
  align-items: start;
  border-top: 1px solid var(--el-border-color-lighter);
  padding-top: 12px;
}
.project-name { overflow-wrap: anywhere; }
.signature-row { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; min-height: 38px; }
.signature { flex-shrink: 0; width: 90px; height: 38px; }
.missing-sign { color: var(--el-color-danger); }
.reviewer-info { display: flex; flex-direction: column; min-width: 0; line-height: 24px; overflow-wrap: anywhere; }
.reviewer-candidates { color: var(--el-text-color-secondary); }
.export-options { display: flex; flex-wrap: wrap; gap: 0 16px; }
.export-options :deep(.el-checkbox) { margin: 0; }
@media (max-width: 1050px) {
  .filter-form, .filter-form.has-entrust { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .filter-actions { justify-content: flex-end; }
}
@media (max-width: 640px) {
  .filter-form, .filter-form.has-entrust, .confirmation-form { grid-template-columns: minmax(0, 1fr); }
  .candidate-table { min-height: 220px; }
  .pagination { justify-content: flex-start; }
}
</style>
