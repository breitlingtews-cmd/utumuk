<template>
  <view class="approval-page">
    <view class="status-bar" :style="{ height: statusBarHeight + 'px' }" />
    <view class="nav-bar" :style="{ height: navBarHeight + 'px' }">
      <view class="nav-left" @click="useNavBar().back()">
        <uni-icons type="left" size="22" color="#333" />
      </view>
      <view class="nav-title">原始记录校核</view>
      <view class="nav-right" />
    </view>

    <view class="tab-bar">
      <view v-for="item in tabs" :key="item.value" class="tab-item" :class="{ active: scope === item.value }" @click="changeTab(item.value)">
        <text class="tab-text">{{ item.text }}</text>
        <view v-if="item.value === 'todo' && pendingCount > 0" class="tab-badge">
          {{ pendingCount > 99 ? '99+' : pendingCount }}
        </view>
        <view v-if="scope === item.value" class="tab-indicator" />
      </view>
    </view>

    <view class="filter-bar">
      <scroll-view scroll-x class="filter-scroll" :show-scrollbar="false">
        <view class="filter-items">
          <view v-for="item in statusOptions" :key="item.value" class="filter-tag" :class="{ active: status === item.value }" @click="changeStatus(item.value)">
            <text>{{ item.text }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <view class="list-toolbar">
      <text class="record-count">共 {{ rows.length }} 条</text>
      <view class="toolbar-actions">
        <button class="filter-button" :class="{ active: filtersExpanded || hasAdvancedFilters }" :aria-expanded="filtersExpanded" @click="filtersExpanded = !filtersExpanded">
          <uni-icons type="tune" size="16" :color="filtersExpanded || hasAdvancedFilters ? '#409eff' : '#666'" />
          <text>筛选</text>
          <view v-if="hasAdvancedFilters" class="filter-dot" />
        </button>
        <button v-if="hasFilters" class="reset-button" title="重置筛选" aria-label="重置筛选" @click="resetFilters">
          <uni-icons type="reload" size="17" color="#909399" />
        </button>
      </view>
    </view>

    <view v-if="filtersExpanded" class="advanced-filters">
      <view class="search-row">
        <uni-easyinput v-model="keyword" prefix-icon="search" placeholder="批次、项目或发起人" confirm-type="search" @confirm="changeFilters" @clear="clearKeyword" />
        <button class="query-button" title="查询" aria-label="查询" @click="changeFilters">
          <uni-icons type="search" size="18" color="#409eff" />
        </button>
      </view>
      <view class="filter-row">
        <uni-data-select :model-value="projectId" :localdata="projectOptions" placeholder="全部项目" :clear="true" @change="changeProject" />
        <uni-data-select :model-value="businessType" :localdata="originalTypes" placeholder="全部试验类型" :clear="true" @change="changeBusinessType" />
      </view>
    </view>

    <scroll-view scroll-y class="approval-list" :scroll-top="scrollTop" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="refresh" @scrolltolower="loadMore" @scroll="recordScroll">
      <view v-if="loading && !rows.length" class="loading-state">
        <uni-load-more status="loading" :contentText="loadMoreText" />
      </view>
      <view v-else-if="error && !rows.length" class="empty-state">
        <uni-icons type="info" size="48" color="#f56c6c" />
        <text class="error-text">{{ error }}</text>
        <button size="mini" @click="refresh">重新加载</button>
      </view>
      <view v-else-if="!rows.length" class="empty-state">
        <image src="/static/images/home/scan.png" class="empty-icon" mode="aspectFit" />
        <text class="empty-text">{{ emptyText }}</text>
        <button v-if="hasFilters" size="mini" @click="resetFilters">清除筛选</button>
      </view>
      <view v-else class="list-content">
        <view v-for="row in visibleRows" :key="row.id" class="approval-card" @click="openDetail(row.id)">
          <view class="card-header">
            <view class="status-tag" :class="displayStatus(row)"><text class="status-text">{{ statusText(row) }}</text></view>
            <text class="submit-time">{{ formatTime(row.createTime) }}</text>
          </view>
          <view class="card-project">
            <uni-icons type="flag" size="14" color="#909399" />
            <text class="project-name">{{ row.projectName || '项目名称未填写' }}</text>
          </view>
          <text v-if="row.title" class="batch-title">{{ row.title }}</text>
          <view class="card-person">
            <uni-icons type="person" size="14" color="#909399" />
            <text class="person-name">试验者：{{ row.submitterName || '-' }}</text>
          </view>
          <view class="card-person">
            <uni-icons type="person" size="14" color="#909399" />
            <text class="person-name">{{ row.reviewerName ? '校核者' : '校核角色' }}：{{ row.reviewerName || row.reviewerRoleName || '校核人员' }}</text>
          </view>
          <view class="card-types">
            <view class="biz-tag" :class="'biz-' + row.businessType"><text class="biz-tag-text">{{ typeName(row.businessType) }}</text></view>
            <text class="record-meta">{{ row.sampleCount }} 个样品</text>
            <text class="record-meta">V{{ row.version }}</text>
          </view>
          <view class="card-progress">
            <view class="progress-steps">
              <view v-for="(step, index) in progressSteps" :key="step.key" class="progress-step">
                <view class="step-dot" :class="getStepClass(row, index)" />
                <text class="step-label" :class="getStepClass(row, index)">{{ step.label }}</text>
                <view v-if="index < progressSteps.length - 1" class="step-line" :class="getStepLineClass(row, index)" />
              </view>
            </view>
          </view>
        </view>
        <uni-load-more :status="loading ? 'loading' : visibleRows.length < rows.length ? 'more' : 'noMore'" :contentText="loadMoreText" @clickLoadMore="loadMore" />
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { computed, nextTick, ref } from 'vue'
import { onLoad, onShow, onHide, onUnload } from '@dcloudio/uni-app'
import store from '@/store'
import { useNavBar } from '@/public/hook/useNavBar'
import { getOriginalApprovalPendingCount, listOriginalApprovals } from '@/api/soiltest/originalApproval'
import { originalTypes, originalStatuses } from '@/utils/originalApproval'

const tabs = [{ value: '', text: '全部' }, { value: 'todo', text: '待我校核' }, { value: 'done', text: '已校核' }]
const statusBarHeight = computed(() => store.getters.statusbar || 0)
const navBarHeight = computed(() => (store.getters.custombar || 0) - statusBarHeight.value || 44)
const statusOptions = [{ value: '', text: '全部状态' }, ...['GENERATING', 'PENDING', 'APPROVED', 'REJECTED', 'WITHDRAWN'].map(value => ({ value, text: originalStatuses[value] }))]
const progressSteps = [
  { key: 'submit', label: '提交记录' },
  { key: 'review', label: '校核确认' },
  { key: 'archive', label: '完成归档' }
]
const loadMoreText = { contentdown: '上拉加载更多', contentrefresh: '加载中...', contentnomore: '没有更多了' }
const filtersExpanded = ref(false)
const projectId = ref(''), businessType = ref(''), keyword = ref(''), status = ref(''), scope = ref('')
const loading = ref(false), refreshing = ref(false), rows = ref([]), error = ref(''), projectCatalog = ref([])
const pendingCount = ref(0)
const visibleCount = ref(20), scrollTop = ref(0), navigating = ref(false)
const visibleRows = computed(() => rows.value.slice(0, visibleCount.value))
const hasFilters = computed(() => Boolean(projectId.value || businessType.value || status.value || keyword.value.trim()))
const hasAdvancedFilters = computed(() => Boolean(projectId.value || businessType.value || keyword.value.trim()))
const projectOptions = computed(() => {
  const options = new Map(projectCatalog.value.map(item => [String(item.value), item]))
  rows.value.forEach(item => { if (item.projectId) options.set(String(item.projectId), { value: String(item.projectId), text: item.projectName }) })
  if (projectId.value && !options.has(projectId.value)) options.set(projectId.value, { value: projectId.value, text: '指定项目' })
  return [...options.values()]
})
const emptyText = computed(() => hasFilters.value ? '没有符合条件的校核记录' : scope.value === 'todo' ? '暂无待我校核记录' : scope.value === 'done' ? '暂无已校核记录' : '暂无原始记录校核记录')
let timer, sequence = 0, pendingSequence = 0, catalogSequence = 0, shown = false, unloaded = false, catalogLoaded = false, catalogLoading = false, lastScrollTop = 0

onLoad(options => {
  projectId.value = options.projectId ? String(options.projectId) : ''
  businessType.value = originalTypes.some(item => item.value === options.businessType) ? options.businessType : ''
  scope.value = tabs.some(item => item.value === options.scope) ? options.scope : ''
  filtersExpanded.value = hasAdvancedFilters.value
})
onShow(() => { shown = true; navigating.value = false; load(); loadPendingCount() })
onHide(() => { shown = false; ++sequence; ++pendingSequence; clearTimeout(timer); loading.value = false; refreshing.value = false })
onUnload(() => { unloaded = true; shown = false; ++sequence; ++pendingSequence; ++catalogSequence; clearTimeout(timer) })

function rememberProjects(records) {
  const map = new Map(projectCatalog.value.map(item => [item.value, item]))
  records.forEach(item => { if (item.projectId) map.set(String(item.projectId), { value: String(item.projectId), text: item.projectName }) })
  projectCatalog.value = [...map.values()]
}
async function loadProjectCatalog() {
  if (catalogLoaded || catalogLoading || unloaded) return
  catalogLoading = true
  const current = ++catalogSequence
  try {
    // 校核角色可以查看非本人参与项目的待办。
    const res = await listOriginalApprovals({})
    if (current === catalogSequence && !unloaded) { rememberProjects(res.data || []); catalogLoaded = true }
  } catch (failure) { console.warn('校核项目筛选项加载失败', failure) }
  finally { if (current === catalogSequence) catalogLoading = false }
}
async function load(quiet = false) {
  if (!shown) return
  const current = ++sequence
  clearTimeout(timer); if (!quiet) loading.value = true
  error.value = ''
  const query = {}
  if (projectId.value) query.projectId = projectId.value
  if (businessType.value) query.businessType = businessType.value
  if (keyword.value.trim()) query.keyword = keyword.value.trim()
  if (status.value) query.status = status.value
  if (scope.value) query.scope = scope.value
  try {
    const res = await listOriginalApprovals(query)
    if (current !== sequence || !shown) return
    rows.value = res.data || []
    rememberProjects(rows.value)
    if (!Object.keys(query).length) catalogLoaded = true
    else loadProjectCatalog()
    visibleCount.value = Math.max(20, Math.min(visibleCount.value, rows.value.length))
    if (rows.value.some(row => ['QUEUED', 'RUNNING'].includes(row.fileStatus))) timer = setTimeout(() => load(true), 7000)
  } catch (failure) {
    if (current === sequence) error.value = failure?.message || '校核记录加载失败，请重试'
  } finally { if (current === sequence) { loading.value = false; refreshing.value = false } }
}
async function loadPendingCount() {
  const current = ++pendingSequence
  try {
    const res = await getOriginalApprovalPendingCount()
    if (current === pendingSequence && shown) pendingCount.value = Math.max(0, Number(res.data?.total || 0))
  } catch (failure) { console.warn('待校核数量加载失败', failure) }
}
function changeFilters() {
  rows.value = []; visibleCount.value = 20; scrollTop.value = lastScrollTop
  nextTick(() => { scrollTop.value = 0 })
  load()
}
function changeProject(value) {
  value = value ? String(value) : ''
  if (projectId.value === value) return
  projectId.value = value; changeFilters()
}
function changeBusinessType(value) {
  value = value || ''
  if (businessType.value === value) return
  businessType.value = value; changeFilters()
}
function changeStatus(value) {
  value = value || ''
  if (status.value === value) return
  status.value = value; changeFilters()
}
function changeTab(value) { if (scope.value !== value) { scope.value = value; status.value = ''; changeFilters() } }
function clearKeyword() { keyword.value = ''; changeFilters() }
function resetFilters() { projectId.value = ''; businessType.value = ''; keyword.value = ''; status.value = ''; changeFilters() }
function refresh() { refreshing.value = true; load(); loadPendingCount() }
function recordScroll(event) { lastScrollTop = event.detail.scrollTop }
function loadMore() { visibleCount.value = Math.min(rows.value.length, visibleCount.value + 20) }
function openDetail(id) {
  if (navigating.value) return
  navigating.value = true
  uni.navigateTo({ url: '/pages/soiltest/originalApproval/detail?id=' + encodeURIComponent(id), fail: () => { navigating.value = false; uni.showToast({ title: '打开校核详情失败', icon: 'none' }) } })
}
function typeName(type) { return originalTypes.find(item => item.value === type)?.text || type }
function formatTime(time) { return time ? String(time).substring(0, 10) : '' }
function displayStatus(row) { return row.fileStatus === 'FAILED' && ['GENERATING', 'PENDING'].includes(row.status) ? 'FAILED' : row.status }
function statusText(row) { return displayStatus(row) === 'FAILED' ? '文件生成失败' : originalStatuses[row.status] || row.status }
function getStepClass(row, index) {
  const current = displayStatus(row)
  if (['FAILED', 'REJECTED', 'INVALID'].includes(current)) return 'step-danger'
  if (current === 'APPROVED') return 'step-done'
  if (current === 'PENDING') return index === 0 ? 'step-done' : index === 1 ? 'step-current' : 'step-pending'
  if (current === 'GENERATING') return index === 0 ? 'step-current' : 'step-pending'
  return 'step-pending'
}
function getStepLineClass(row, index) {
  const current = displayStatus(row)
  if (['FAILED', 'REJECTED', 'INVALID'].includes(current)) return 'line-danger'
  if (current === 'APPROVED' || (current === 'PENDING' && index === 0)) return 'line-done'
  return 'line-pending'
}
</script>

<style scoped>
.approval-page { display: flex; flex-direction: column; height: 100vh; overflow: hidden; background: #f5f6fa; }
.status-bar, .nav-bar, .tab-bar, .filter-bar { flex-shrink: 0; background: #fff; }
.nav-bar { display: flex; align-items: center; justify-content: space-between; padding: 0 12px; border-bottom: 1rpx solid #f0f0f0; box-sizing: border-box; }
.nav-left, .nav-right { display: flex; align-items: center; flex-shrink: 0; width: 60rpx; height: 100%; }
.nav-title { min-width: 0; font-size: 17px; font-weight: 600; color: #333; }
.tab-bar { display: flex; height: 44px; border-bottom: 1rpx solid #eee; box-sizing: border-box; }
.tab-item { position: relative; display: flex; flex: 1; align-items: center; justify-content: center; min-width: 0; }
.tab-text { font-size: 14px; color: #666; }
.tab-item.active .tab-text { color: #409eff; font-weight: 600; }
.tab-badge { position: absolute; top: 4px; right: 20%; box-sizing: border-box; min-width: 16px; height: 16px; padding: 0 4px; border-radius: 8px; color: #fff; background: #f56c6c; font-size: 10px; line-height: 16px; text-align: center; }
.tab-indicator { position: absolute; bottom: 0; left: 50%; transform: translateX(-50%); width: 24px; height: 3px; background: #409eff; border-radius: 2px; }
.filter-bar { padding: 8px 0; border-bottom: 1rpx solid #f0f0f0; }
.filter-scroll { white-space: nowrap; }
.filter-items { display: flex; gap: 8px; padding: 0 12px; }
.filter-tag { display: inline-flex; align-items: center; flex-shrink: 0; padding: 4px 12px; border-radius: 16px; background: #f4f5f7; font-size: 12px; line-height: 16px; color: #666; }
.filter-tag.active { background: #ecf5ff; color: #409eff; font-weight: 500; }
.list-toolbar { display: flex; align-items: center; justify-content: space-between; flex-shrink: 0; gap: 8px; padding: 10px 12px 0; }
.record-count { flex-shrink: 0; color: #909399; font-size: 12px; }
.toolbar-actions { display: flex; align-items: center; gap: 8px; }
.toolbar-actions button, .query-button { display: flex; align-items: center; justify-content: center; flex-shrink: 0; gap: 4px; height: 32px; line-height: 32px; padding: 0 10px; margin: 0; font-size: 12px; border-radius: 4px; background: transparent; color: #666; }
.toolbar-actions button::after, .query-button::after, .empty-state button::after { border: none; }
.toolbar-actions .filter-button { position: relative; }
.toolbar-actions .filter-button.active { background: #ecf5ff; color: #409eff; }
.filter-dot { position: absolute; top: 3px; right: 3px; width: 5px; height: 5px; border-radius: 50%; background: #409eff; }
.toolbar-actions .reset-button { width: 32px; padding: 0; }
.advanced-filters { position: relative; z-index: 2; flex-shrink: 0; display: flex; flex-direction: column; gap: 10px; padding: 12px; margin-top: 10px; background: #fff; border-bottom: 1rpx solid #f0f0f0; }
.search-row, .filter-row { display: flex; align-items: center; gap: 8px; min-width: 0; }
.search-row :deep(.uni-easyinput), .filter-row :deep(.uni-stat__select) { flex: 1; min-width: 0; }
.filter-row :deep(.uni-select__input-text) { min-width: 0; }
.search-row .query-button { width: 36px; height: 36px; padding: 0; color: #409eff; background: #ecf5ff; }
.approval-list { flex: 1; min-height: 0; height: 0; padding-bottom: env(safe-area-inset-bottom); box-sizing: border-box; }
.list-content { padding: 12px; }
.approval-card { margin-bottom: 10px; padding: 14px 16px; background: #fff; border-radius: 12px; box-shadow: 0 1px 4px rgba(0, 0, 0, .04); }
.card-header { display: flex; align-items: center; justify-content: space-between; gap: 8px; margin-bottom: 10px; }
.status-tag { display: inline-flex; align-items: center; flex-shrink: 0; padding: 2px 10px; border-radius: 4px; color: #909399; background: #f4f5f7; }
.status-text { font-size: 12px; font-weight: 500; }
.status-tag.GENERATING { color: #409eff; background: #ecf5ff; }
.status-tag.PENDING { color: #e6a23c; background: #fdf6ec; }
.status-tag.APPROVED { color: #67c23a; background: #f0f9eb; }
.status-tag.REJECTED, .status-tag.FAILED { color: #f56c6c; background: #fef0f0; }
.submit-time { color: #c0c4cc; font-size: 12px; text-align: right; }
.card-project, .card-person { display: flex; align-items: center; gap: 6px; margin-bottom: 6px; }
.card-project :deep(.uni-icons), .card-person :deep(.uni-icons) { flex-shrink: 0; }
.project-name { flex: 1; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-size: 14px; font-weight: 500; color: #333; }
.batch-title { display: block; margin: 0 0 8px 20px; font-size: 13px; line-height: 1.5; color: #666; overflow-wrap: anywhere; }
.person-name { flex: 1; min-width: 0; font-size: 13px; line-height: 1.5; color: #666; overflow-wrap: anywhere; }
.card-types { display: flex; align-items: center; flex-wrap: wrap; gap: 6px; margin-top: 8px; }
.biz-tag { padding: 2px 8px; border-radius: 4px; background: #ecf5ff; color: #409eff; font-size: 11px; }
.biz-tag-text { font-size: 11px; }
.biz-3 { color: #909399; background: #f4f5f7; }
.biz-4 { color: #e6a23c; background: #fdf6ec; }
.biz-5 { color: #f56c6c; background: #fef0f0; }
.record-meta { margin-left: 4px; color: #909399; font-size: 11px; }
.card-progress { margin: 10px 0 2px; }
.progress-steps { display: flex; align-items: center; }
.progress-step { display: flex; align-items: center; flex: 1; min-width: 0; }
.step-dot { width: 8px; height: 8px; border-radius: 50%; flex-shrink: 0; }
.step-label { flex-shrink: 0; margin-left: 4px; font-size: 11px; }
.step-line { flex: 1; min-width: 6px; height: 1px; margin: 0 4px; }
.step-done.step-dot { background: #67c23a; }
.step-done { color: #67c23a; }
.step-current.step-dot { background: #409eff; }
.step-current { color: #409eff; font-weight: 600; }
.step-pending.step-dot { background: #dcdfe6; }
.step-pending { color: #c0c4cc; }
.step-danger.step-dot { background: #f56c6c; }
.step-danger { color: #f56c6c; }
.line-done { background: #67c23a; }
.line-pending { background: #dcdfe6; }
.line-danger { background: #f56c6c; }
.loading-state, .empty-state { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 120px 12px; }
.empty-icon { width: 80px; height: 80px; opacity: .3; margin-bottom: 12px; }
.empty-text { font-size: 14px; color: #c0c4cc; text-align: center; }
.error-text { margin-top: 12px; font-size: 14px; color: #f56c6c; text-align: center; overflow-wrap: anywhere; }
.empty-state button { margin: 16px 0 0; padding: 0 16px; font-size: 12px; color: #409eff; background: #ecf5ff; border-radius: 4px; }
</style>
