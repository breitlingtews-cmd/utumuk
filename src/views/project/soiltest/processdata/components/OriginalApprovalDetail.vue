<template>
  <div v-loading="loading" class="original-detail">
    <template v-if="record">
      <el-descriptions :column="2" border class="record-summary">
        <el-descriptions-item label="批次">{{ record.title }}</el-descriptions-item><el-descriptions-item label="状态"><el-tag :type="displayStatusType">{{ displayStatusText }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="项目">{{ record.projectName }}</el-descriptions-item><el-descriptions-item label="版本">V{{ record.version }}</el-descriptions-item>
        <el-descriptions-item label="试验者">{{ record.submitterName }}</el-descriptions-item><el-descriptions-item :label="record.reviewerId ? '校核者' : '校核角色'"><template v-if="record.reviewerId">{{ record.reviewerName }}</template><template v-else><div>{{ record.reviewerRoleName || '校核人员' }}（{{ record.reviewerRoleKey || 'verification' }}）</div><div v-if="reviewerCandidatesText" class="reviewer-candidates">候选人员：{{ reviewerCandidatesText }}</div></template></el-descriptions-item>
      </el-descriptions>
      <el-alert v-if="record.sourceChanged" title="部分样品数据或表头已修改，当前PDF仍为提交时版本。新的数据需要重新提交校核。" type="warning" :closable="false" class="notice" />
      <el-alert v-if="record.errorMessage" :title="record.errorMessage" type="error" :closable="false" class="notice" />
      <el-alert v-if="busy" title="正在生成签名PDF" type="info" :closable="false" class="notice" />
      <div class="detail-actions">
        <el-button v-if="record.canReview" type="success" :icon="Check" :disabled="record.sourceChanged" :loading="acting" @click="act('approve')">校核通过</el-button>
        <el-button v-if="record.canReview" type="danger" :icon="Close" :disabled="acting" @click="act('reject')">退回</el-button>
        <el-button v-if="record.canWithdraw" :disabled="acting" @click="act('withdraw')">撤回</el-button>
        <el-button v-if="record.canRetry" :icon="Refresh" :disabled="acting" @click="act('retry')">重试文件生成</el-button>
        <el-button v-if="record.canResubmit" type="primary" :disabled="acting" @click="emit('resubmit', record)">重新提交</el-button>
        <el-button v-if="record.canNotify" :icon="Bell" :loading="notifying" @click="notify">重新通知</el-button>
        <el-button :icon="Refresh" @click="load()">刷新</el-button>
      </div>
      <div class="approval-progress" aria-label="原始记录校核流程">
        <div class="progress-steps">
          <div v-for="(step, index) in progressSteps" :key="step.key" class="progress-step">
            <span class="step-dot" :class="getStepClass(index)" />
            <span class="step-label" :class="getStepClass(index)">{{ step.label }}</span>
            <span v-if="index < progressSteps.length - 1" class="step-line" :class="getStepLineClass(index)" />
          </div>
        </div>
      </div>
      <el-tabs v-model="tab" class="detail-tabs">
        <el-tab-pane label="原始记录文件" name="files">
          <div class="file-toolbar">
            <el-radio-group v-model="fileType" size="small" @change="filePage = 1">
              <el-radio-button label="all">全部</el-radio-button>
              <el-radio-button label="pdf">PDF</el-radio-button>
              <el-radio-button label="excel">Excel</el-radio-button>
            </el-radio-group>
            <span class="file-count">共 {{ filteredFiles.length }} 个文件</span>
          </div>
          <el-table :data="pagedFiles" row-key="key" border stripe max-height="360">
            <el-table-column prop="name" label="文件名称" min-width="240" show-overflow-tooltip />
            <el-table-column label="格式" width="80" align="center"><template #default="{ row }"><el-tag :type="row.type === 'excel' ? 'success' : 'info'" size="small">{{ row.type === 'excel' ? 'Excel' : 'PDF' }}</el-tag></template></el-table-column>
            <el-table-column prop="sample" label="样品" min-width="180" show-overflow-tooltip />
            <el-table-column prop="description" label="文件版本" width="130" />
            <el-table-column label="操作" width="175" fixed="right"><template #default="{ row }">
              <el-button type="primary" link :icon="View" :loading="fileAction === `preview:${row.key}`" :disabled="!!fileAction && fileAction !== `preview:${row.key}`" @click="openFile(row)">预览</el-button>
              <el-button type="primary" link :icon="Download" :loading="fileAction === `download:${row.key}`" :disabled="!!fileAction && fileAction !== `download:${row.key}`" @click="openFile(row, true)">下载</el-button>
            </template></el-table-column>
            <template #empty><el-empty :image-size="56" :description="fileType === 'pdf' && busy ? '签名PDF生成中' : '暂无归档文件'" /></template>
          </el-table>
          <el-pagination v-if="filteredFiles.length > 10" v-model:current-page="filePage" :page-size="10" :total="filteredFiles.length" layout="total, prev, pager, next" class="file-pagination" />
        </el-tab-pane>
        <el-tab-pane :label="`样品清单（${record.sampleCount}）`" name="items"><el-table :data="record.items" border max-height="430"><el-table-column prop="sortOrder" label="序号" width="65" /><el-table-column prop="boreholeCode" label="孔号" /><el-table-column prop="sampleNo" label="试样编号" /><el-table-column prop="sampleDepth" label="深度" /><el-table-column label="数据版本"><template #default="{ row }"><el-tag :type="row.sourceChanged ? 'warning' : 'info'">{{ row.sourceChanged ? '已修改' : '与提交一致' }}</el-tag></template></el-table-column></el-table></el-tab-pane>
        <el-tab-pane label="操作记录" name="history"><el-scrollbar max-height="360px"><el-timeline class="action-history"><el-timeline-item v-for="action in record.actions" :key="action.id" :timestamp="action.createTime"><strong>{{ actionLabels[action.action] || action.action }}</strong> {{ action.userName }}<div>{{ action.opinion }}</div></el-timeline-item></el-timeline></el-scrollbar></el-tab-pane>
      </el-tabs>
    </template>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, Download, Check, Close, Refresh, Bell } from '@element-plus/icons-vue'
import { getOriginalApproval, operateOriginalApproval, notifyOriginalApproval, originalPdfBlob, originalExcelBlob, originalStatuses, originalStatusType } from '@/api/project/soiltest/originalApproval'
const props = defineProps({ id: String, previewFile: { type: Function, required: true }, closePreview: Function })
const emit = defineEmits(['changed', 'resubmit'])
const record = ref(null), loading = ref(false), acting = ref(false), notifying = ref(false), tab = ref('files')
const fileType = ref('all'), filePage = ref(1), fileAction = ref('')
const progressSteps = [
  { key: 'submit', label: '提交记录' },
  { key: 'review', label: '校核确认' },
  { key: 'archive', label: '完成归档' }
]
const busy = computed(() => ['QUEUED', 'RUNNING'].includes(record.value?.fileStatus))
const displayStatusCode = computed(() => record.value?.fileStatus === 'FAILED' && ['GENERATING', 'PENDING'].includes(record.value?.status) ? 'FAILED' : record.value?.status)
const displayStatusText = computed(() => displayStatusCode.value === 'FAILED' ? '文件生成失败' : originalStatuses[displayStatusCode.value] || displayStatusCode.value)
const displayStatusType = computed(() => displayStatusCode.value === 'FAILED' ? 'danger' : originalStatusType(displayStatusCode.value))
const reviewerCandidatesText = computed(() => (record.value?.reviewerCandidates || []).map(item => item.userName).filter(Boolean).join('、'))
const files = computed(() => {
  const current = record.value
  if (!current) return []
  const rows = []
  const title = current.title || '原始记录'
  const version = `V${current.version}`
  const sample = `全部样品（${current.sampleCount}）`
  if (current.hasFinalFile) rows.push({ key: 'final', type: 'pdf', kind: 'final', name: `${title}_${version}_双签名.pdf`, sample, description: '双签名归档' })
  if (current.hasPendingFile) rows.push({ key: 'pending', type: 'pdf', kind: 'pending', name: `${title}_${version}_试验者签名.pdf`, sample, description: '试验者签名' })
  for (const item of current.items || []) {
    const label = [item.boreholeCode, item.sampleNo].filter(Boolean).join(' / ') || `样品${item.sortOrder}`
    rows.push({ key: item.id, itemId: item.id, type: 'excel', name: `${item.sortOrder}_${item.sampleNo || item.boreholeCode || '样品'}_原始记录_${version}.xls`, sample: label, description: '提交时快照' })
  }
  return rows
})
const filteredFiles = computed(() => files.value.filter(file => fileType.value === 'all' || file.type === fileType.value))
const pagedFiles = computed(() => filteredFiles.value.slice((filePage.value - 1) * 10, filePage.value * 10))
const actionLabels = { SUBMIT: '发起校核', PDF_READY: '试验者签名PDF已生成', APPROVE: '校核确认', APPROVED: '校核通过', REJECT: '退回', WITHDRAW: '撤回', RETRY: '重试文件生成', FILE_FAILED: '文件生成失败', NOTICE: '发送通知', NOTICE_FAILED: '通知失败' }
function getStepClass(index) {
  const current = displayStatusCode.value
  if (['FAILED', 'REJECTED', 'INVALID'].includes(current)) return 'step-danger'
  if (current === 'APPROVED') return 'step-done'
  if (current === 'PENDING') return index === 0 ? 'step-done' : index === 1 ? 'step-current' : 'step-pending'
  if (current === 'GENERATING') return index === 0 ? 'step-current' : 'step-pending'
  return 'step-pending'
}
function getStepLineClass(index) {
  const current = displayStatusCode.value
  if (['FAILED', 'REJECTED', 'INVALID'].includes(current)) return 'line-danger'
  if (current === 'APPROVED' || (current === 'PENDING' && index === 0)) return 'line-done'
  return 'line-pending'
}
let timer, loadSequence = 0, fileSequence = 0
async function load(quiet = false) {
  if (!props.id) return
  const sequence = ++loadSequence
  clearTimeout(timer); if (!quiet) loading.value = true
  try {
    const res = await getOriginalApproval(props.id)
    if (sequence !== loadSequence) return
    record.value = res.data
    filePage.value = Math.min(filePage.value, Math.max(1, Math.ceil(filteredFiles.value.length / 10)))
    if (busy.value) timer = setTimeout(() => load(true), 5000)
  } finally { if (sequence === loadSequence) loading.value = false }
}
async function openFile(row, download = false) {
  if (fileAction.value) return
  const sequence = ++fileSequence, id = props.id
  fileAction.value = `${download ? 'download' : 'preview'}:${row.key}`
  try {
    const blob = row.type === 'excel' ? await originalExcelBlob(id, row.itemId) : await originalPdfBlob(id, row.kind)
    if (sequence !== fileSequence || props.id !== id) return
    const name = row.name.replace(/[\\/:*?"<>|\u0000-\u001f]/g, '_')
    if (download) {
      const url = URL.createObjectURL(blob), link = document.createElement('a')
      link.href = url; link.download = name
      document.body.appendChild(link); link.click(); link.remove()
      setTimeout(() => URL.revokeObjectURL(url), 1000)
    } else {
      await props.previewFile(new File([blob], name, { type: blob.type }))
    }
  } catch (error) {
    if (sequence === fileSequence) ElMessage.error(error.message || (download ? '文件下载失败' : '文件预览失败'))
  } finally { if (sequence === fileSequence) fileAction.value = '' }
}
async function act(operation) {
  if (acting.value) return
  let opinion = ''
  try {
    if (operation === 'reject') {
      const res = await ElMessageBox.prompt('请填写退回原因', '退回原始记录', { inputType: 'textarea', inputValidator: value => !!value?.trim() && value.length <= 1000 || '请填写1至1000字的退回原因' })
      opinion = res.value.trim()
    } else await ElMessageBox.confirm({ approve: '确认校核通过，并使用本人签名生成最终PDF？', withdraw: '确认撤回此批次？', retry: '重新生成此版本的签名PDF？' }[operation], '原始记录校核', { type: 'warning' })
    acting.value = true
    await operateOriginalApproval(props.id, operation, { version: record.value.version, opinion })
    ElMessage.success('操作成功'); emit('changed'); await load()
  } catch (error) { if (error !== 'cancel' && error !== 'close') console.error(error) }
  finally { acting.value = false }
}
async function notify() {
  if (notifying.value) return
  notifying.value = true
  try { await notifyOriginalApproval(props.id); ElMessage.success('已请求发送通知'); await load() }
  finally { notifying.value = false }
}
watch(() => props.id, () => {
  ++loadSequence; clearTimeout(timer); loading.value = false
  ++fileSequence; fileAction.value = ''; props.closePreview?.()
  record.value = null; tab.value = 'files'; fileType.value = 'all'; filePage.value = 1; load()
}, { immediate: true })
onBeforeUnmount(() => { ++loadSequence; ++fileSequence; clearTimeout(timer); props.closePreview?.() })
</script>

<style scoped>
.original-detail { min-height: 300px; }
.record-summary :deep(.el-descriptions__table) { table-layout: fixed; }
.record-summary :deep(.el-descriptions__label) { width: 90px; white-space: nowrap; }
.record-summary :deep(.el-descriptions__content) { overflow-wrap: anywhere; }
.reviewer-candidates { color: var(--el-text-color-secondary); }
.notice { margin-top: 12px; }
.detail-actions { display: flex; flex-wrap: wrap; gap: 10px; margin: 16px 0; }
.detail-actions .el-button { margin-left: 0; }
.approval-progress { padding: 2px 4px 16px; }
.progress-steps { display: flex; align-items: center; width: min(100%, 520px); }
.progress-step { display: flex; flex: 1; align-items: center; min-width: 0; }
.progress-step:last-child { flex: 0 0 auto; }
.step-dot { width: 9px; height: 9px; flex-shrink: 0; border-radius: 50%; }
.step-label { flex-shrink: 0; margin-left: 6px; font-size: 13px; line-height: 20px; }
.step-line { flex: 1; min-width: 24px; height: 1px; margin: 0 12px; }
.step-done.step-dot { background: var(--el-color-success); }
.step-done { color: var(--el-color-success); }
.step-current.step-dot { background: var(--el-color-primary); }
.step-current { color: var(--el-color-primary); font-weight: 600; }
.step-pending.step-dot { background: var(--el-border-color); }
.step-pending { color: var(--el-text-color-placeholder); }
.step-danger.step-dot { background: var(--el-color-danger); }
.step-danger { color: var(--el-color-danger); }
.line-done { background: var(--el-color-success); }
.line-pending { background: var(--el-border-color); }
.line-danger { background: var(--el-color-danger); }
.file-toolbar { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px; margin-bottom: 12px; }
.file-count { color: var(--el-text-color-secondary); }
.file-pagination { justify-content: flex-end; flex-wrap: wrap; margin-top: 12px; }
.action-history { padding: 8px 12px 0 4px; overflow-wrap: anywhere; }
@media (max-width: 640px) {
  .record-summary :deep(.el-descriptions__label) { width: 60px; }
  .step-label { font-size: 12px; }
  .step-line { min-width: 6px; margin: 0 6px; }
  .file-pagination { justify-content: flex-start; }
}
</style>
