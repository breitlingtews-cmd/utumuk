<template>
  <el-dialog v-model="visible" title="原始记录校核" class="original-approval-list-dialog" width="min(1280px, calc(100vw - 24px))" append-to-body destroy-on-close :close-on-click-modal="false">
    <div class="approval-toolbar">
      <el-button type="primary" :icon="Plus" @click="createNew">发起原始记录校核</el-button>
      <div class="approval-filters">
        <el-select v-model="query.businessType" clearable placeholder="试验类型" @change="load"><el-option v-for="item in originalTypes" :key="item.value" v-bind="item" /></el-select>
        <el-select v-model="query.scope" @change="load"><el-option label="全部批次" value="" /><el-option label="我发起的" value="mine" /><el-option label="待我校核" value="todo" /><el-option label="已完成" value="done" /></el-select>
        <el-select v-model="query.status" clearable placeholder="校核状态" @change="load"><el-option v-for="key in ['GENERATING','PENDING','APPROVED','REJECTED','WITHDRAWN']" :key="key" :value="key" :label="originalStatuses[key]" /></el-select>
        <el-input v-model="query.keyword" placeholder="批次或发起人" clearable @keyup.enter="load" />
        <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" start-placeholder="提交开始" end-placeholder="提交结束" @change="load" />
        <el-button type="primary" :icon="Search" @click="load">查询</el-button><el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>
    </div>
    <div class="approval-table">
      <el-table v-loading="loading" :data="pagedRows" stripe border height="100%">
        <el-table-column prop="title" label="校核批次" min-width="200" show-overflow-tooltip />
        <el-table-column label="试验类型" width="120"><template #default="{ row }">{{ originalTypes.find(item => item.value === row.businessType)?.label }}</template></el-table-column>
        <el-table-column label="校核状态" width="130"><template #default="{ row }"><el-tag :type="originalStatusType(row.status)">{{ row.fileStatus === 'FAILED' && ['GENERATING', 'PENDING'].includes(row.status) ? '文件生成失败' : originalStatuses[row.status] }}</el-tag></template></el-table-column>
        <el-table-column prop="sampleCount" label="样品数" width="80" align="center" /><el-table-column prop="submitterName" label="试验者" width="100" /><el-table-column label="校核者 / 角色" width="140" show-overflow-tooltip><template #default="{ row }">{{ row.reviewerName || row.reviewerRoleName || '校核人员' }}</template></el-table-column>
        <el-table-column prop="version" label="版本" width="70" /><el-table-column prop="createTime" label="提交时间" width="165" />
        <el-table-column label="操作" width="220" align="center" fixed="right"><template #default="{ row }"><div class="row-actions"><el-button type="primary" link :icon="View" @click="openDetail(row.id)">查看 / 校核</el-button><el-button v-if="row.canDelete" type="danger" link :icon="Delete" :loading="deletingId === row.id" :disabled="!!deletingId" @click="remove(row)">删除</el-button></div></template></el-table-column>
      </el-table>
    </div>
    <OriginalApprovalCreate ref="createRef" @submitted="submitted" />
    <el-dialog v-model="detailVisible" title="原始记录校核详情" class="original-approval-detail-dialog" width="min(1100px, calc(100vw - 24px))" append-to-body destroy-on-close :close-on-click-modal="false"><OriginalApprovalDetail v-if="detailVisible" :id="detailId" :preview-file="previewFile" :close-preview="closePreview" @changed="load" @resubmit="resubmit" /></el-dialog>
    <template #footer>
      <el-pagination v-model:current-page="page" :page-size="15" :pager-count="5" :total="rows.length" layout="total, prev, pager, next" class="pagination" />
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, View, Delete } from '@element-plus/icons-vue'
import { deleteOriginalApproval, listOriginalApprovals, originalTypes, originalStatuses, originalStatusType } from '@/api/project/soiltest/originalApproval'
import OriginalApprovalCreate from './OriginalApprovalCreate.vue'
import OriginalApprovalDetail from './OriginalApprovalDetail.vue'
const props = defineProps({ previewFile: { type: Function, required: true }, closePreview: Function })
const visible = ref(false), projectId = ref(''), businessType = ref('3'), rows = ref([]), loading = ref(false), page = ref(1), dateRange = ref([])
const conditions = ref({})
const query = ref({ businessType: '', status: '', scope: '', keyword: '' })
const createRef = ref(), detailVisible = ref(false), detailId = ref(''), deletingId = ref('')
const pagedRows = computed(() => rows.value.slice((page.value - 1) * 15, page.value * 15))
let sequence = 0, timer
function open(id, type, initialConditions = {}) { projectId.value = id; businessType.value = type || '3'; conditions.value = initialConditions; visible.value = true; reset() }
async function load() {
  const current = ++sequence; loading.value = true; clearTimeout(timer)
  try {
    const res = await listOriginalApprovals({ projectId: projectId.value, ...query.value, beginDate: dateRange.value?.[0], endDate: dateRange.value?.[1] })
    if (current !== sequence) return
    rows.value = res.data || []
    page.value = Math.min(page.value, Math.max(1, Math.ceil(rows.value.length / 15)))
    if (visible.value && rows.value.some(row => ['QUEUED', 'RUNNING'].includes(row.fileStatus))) timer = setTimeout(load, 7000)
  } finally { if (current === sequence) loading.value = false }
}
function reset() { query.value = { businessType: '', status: '', scope: '', keyword: '' }; dateRange.value = []; page.value = 1; load() }
function createNew() {
  const type = query.value.businessType || businessType.value
  createRef.value.open(projectId.value, type, null, type === businessType.value ? conditions.value : {})
}
function openDetail(id) { detailId.value = id; detailVisible.value = true }
async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除“${row.title}”吗？该流程的签名文件、原始记录快照及生成的 PDF 将同时删除，且不可恢复。`, '删除校核记录', {
      type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消'
    })
  } catch (error) { return }
  deletingId.value = row.id
  try {
    await deleteOriginalApproval(row.id)
    if (detailId.value === row.id) {
      props.closePreview?.()
      detailVisible.value = false
      detailId.value = ''
    }
    ElMessage.success('删除成功')
    await load()
  } finally { deletingId.value = '' }
}
function submitted(id) { load(); openDetail(id) }
function resubmit(record) { detailVisible.value = false; createRef.value.open(projectId.value, record.businessType, record) }
watch(visible, value => { if (!value) { ++sequence; clearTimeout(timer); detailVisible.value = false } })
onBeforeUnmount(() => clearTimeout(timer))
function close() { createRef.value?.close(); visible.value = false; detailVisible.value = false }
defineExpose({ open, close })
</script>

<style>
.el-dialog.original-approval-list-dialog:not(.is-fullscreen) {
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  height: min(780px, calc(100vh - 48px));
  height: min(780px, calc(100dvh - 48px));
  margin: 24px auto !important;
  overflow: hidden;
}
.original-approval-list-dialog > .el-dialog__header,
.original-approval-list-dialog > .el-dialog__footer { flex-shrink: 0; }
.original-approval-list-dialog > .el-dialog__body {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  padding: 12px 20px;
  overflow: hidden;
}
.original-approval-list-dialog > .el-dialog__footer {
  box-sizing: border-box;
  height: 57px;
  padding: 12px 20px;
  border-top: 1px solid var(--el-border-color-lighter);
}
.el-dialog.original-approval-detail-dialog:not(.is-fullscreen) {
  display: flex;
  flex-direction: column;
  max-height: calc(100vh - 48px);
  max-height: calc(100dvh - 48px);
  margin: 24px auto !important;
}
.original-approval-detail-dialog > .el-dialog__header { flex-shrink: 0; }
.original-approval-detail-dialog > .el-dialog__body { min-height: 0; overflow: auto; padding: 16px 20px; }
</style>

<style scoped>
.approval-toolbar { display: flex; flex-shrink: 0; justify-content: space-between; align-items: flex-start; gap: 18px; margin-bottom: 12px; max-height: 160px; overflow: auto; }
.approval-toolbar > .el-button { flex-shrink: 0; }
.approval-filters { display: flex; min-width: 0; justify-content: flex-end; flex-wrap: wrap; gap: 10px; }
.approval-filters .el-select { width: 140px; }
.approval-filters .el-input { width: 180px; }
.approval-filters :deep(.el-date-editor) { width: 250px; flex: none; }
.approval-filters .el-button { margin-left: 0; }
.approval-table { flex: 1; min-width: 0; min-height: 0; }
.row-actions { display: flex; align-items: center; justify-content: center; white-space: nowrap; }
.row-actions .el-button + .el-button { margin-left: 12px; }
.pagination { margin: 0; justify-content: flex-end; flex-wrap: nowrap; gap: 4px; }
@media (max-width: 900px) { .approval-toolbar { flex-direction: column; } .approval-filters { justify-content: flex-start; } }
@media (max-width: 640px) {
  .pagination { justify-content: flex-start; height: 48px; overflow-x: auto; }
  :global(.original-approval-list-dialog > .el-dialog__footer) { height: 73px; }
}
</style>
