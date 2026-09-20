<template>
  <uni-popup ref="popup" type="bottom" background-color="#fff" @change="popupChanged">
    <view class="start-panel">
      <view class="panel-header"><text>发起原始记录校核</text><view class="close-button" @click="close"><uni-icons type="closeempty" size="23" color="#606266" /></view></view>
      <view class="type-field"><text>试验类型</text><uni-data-select v-model="businessType" :localdata="originalTypes" placeholder="请选择试验类型" :clear="false" /></view>
      <uni-search-bar v-model="keyword" placeholder="搜索项目名称" cancelButton="none" @confirm="search" @clear="clearSearch" />
      <view v-if="selectedProject" class="selected-project"><text>已选项目</text><text>{{ selectedProject.projectName }}</text></view>
      <scroll-view scroll-y class="project-list" @scrolltolower="loadMore">
        <uni-load-more v-if="loading && !projects.length" status="loading" />
        <view v-else-if="error && !projects.length" class="empty-state"><text>{{ error }}</text><button size="mini" @click="search">重新加载</button></view>
        <view v-else-if="!projects.length" class="empty-state"><text>暂无可选项目</text></view>
        <view v-for="project in projects" :key="project.projectId" class="project-row" @click="selectedProject = project">
          <uni-icons :type="selectedProject?.projectId === project.projectId ? 'checkbox-filled' : 'circle'" size="21" :color="selectedProject?.projectId === project.projectId ? '#409eff' : '#c0c4cc'" />
          <view class="project-info"><text>{{ project.projectName }}</text><text v-if="project.projectLocation" class="muted">{{ project.projectLocation }}</text></view>
        </view>
        <view v-if="error && projects.length" class="page-error"><text>{{ error }}</text><button size="mini" @click="loadProjects">重试</button></view>
        <uni-load-more v-else-if="projects.length" :status="loading ? 'loading' : more ? 'more' : 'noMore'" @clickLoadMore="loadMore" />
      </scroll-view>
      <view class="panel-footer"><button class="cancel-button" :disabled="opening" @click="close">取消</button><button class="primary-button" :loading="opening" :disabled="opening || !selectedProject || !businessType" @click="start">选择样品</button></view>
    </view>
  </uni-popup>
</template>

<script setup>
import { onBeforeUnmount, ref } from 'vue'
import { listMyAndCoProject } from '@/api/home/project'
import { originalTypes, openOriginalApprovalCreate } from '@/utils/originalApproval'

const popup = ref(), businessType = ref(''), keyword = ref(''), selectedProject = ref(null)
const projects = ref([]), loading = ref(false), opening = ref(false), error = ref(''), more = ref(true)
let sequence = 0, page = 1, visible = false
const pageSize = 30

function open(context = {}) {
  ++sequence; visible = true; loading.value = false; opening.value = false
  businessType.value = originalTypes.some(item => item.value === context.businessType) ? context.businessType : ''
  selectedProject.value = context.projectId ? { projectId: String(context.projectId), projectName: context.projectName || String(context.projectId) } : null
  keyword.value = ''; projects.value = []; error.value = ''; more.value = true; page = 1
  popup.value.open(); loadProjects()
}
function close() { popup.value?.close(); visible = false; ++sequence; loading.value = false }
function popupChanged(event) { if (!event.show) { visible = false; ++sequence; loading.value = false } }
async function loadProjects() {
  if (!visible || loading.value) return
  const current = ++sequence, requestedPage = page
  loading.value = true; error.value = ''
  try {
    const res = await listMyAndCoProject({ pageNum: requestedPage, pageSize, coProjectQuery: true, projectName: keyword.value.trim() })
    if (current !== sequence || !visible) return
    const incoming = (res.rows || []).filter(item => item.projectId).map(item => ({ ...item, projectId: String(item.projectId) }))
    const merged = new Map((requestedPage === 1 ? [] : projects.value).map(item => [item.projectId, item]))
    incoming.forEach(item => merged.set(item.projectId, item))
    projects.value = [...merged.values()]
    more.value = incoming.length >= pageSize && projects.value.length < Number(res.total || 0)
    page = requestedPage + 1
    if (selectedProject.value) selectedProject.value = merged.get(selectedProject.value.projectId) || selectedProject.value
  } catch (failure) {
    if (current === sequence) error.value = failure?.message || '项目加载失败，请重试'
  } finally { if (current === sequence) loading.value = false }
}
function search() { ++sequence; loading.value = false; page = 1; projects.value = []; more.value = true; loadProjects() }
function clearSearch() { keyword.value = ''; search() }
function loadMore() { if (!loading.value && more.value) loadProjects() }
async function start() {
  if (opening.value || !selectedProject.value || !businessType.value) return
  opening.value = true
  try {
    const opened = await openOriginalApprovalCreate({ projectId: selectedProject.value.projectId, businessType: businessType.value })
    if (opened) close()
  } finally { opening.value = false }
}
onBeforeUnmount(() => { visible = false; ++sequence })
defineExpose({ open, close })
</script>

<style scoped>
.start-panel { display: flex; flex-direction: column; height: 76vh; padding-bottom: env(safe-area-inset-bottom); background: #fff; box-sizing: border-box; }
.panel-header { display: flex; flex-shrink: 0; align-items: center; justify-content: space-between; padding: 20rpx 28rpx; border-bottom: 1px solid #ebeef5; font-size: 30rpx; font-weight: 600; color: #303133; }
.close-button { display: flex; width: 64rpx; height: 64rpx; align-items: center; justify-content: center; }
.type-field { display: flex; align-items: center; flex-shrink: 0; gap: 24rpx; padding: 18rpx 28rpx 0; font-size: 27rpx; color: #606266; }
.type-field :deep(.uni-stat__select) { flex: 1; min-width: 0; }
.selected-project { display: flex; flex-shrink: 0; gap: 16rpx; padding: 12rpx 28rpx; color: #409eff; background: #ecf5ff; font-size: 25rpx; }
.selected-project > text:first-child { flex-shrink: 0; }
.selected-project > text:last-child { min-width: 0; overflow-wrap: anywhere; }
.project-list { flex: 1; height: 0; min-height: 0; }
.project-row { display: flex; align-items: center; gap: 20rpx; padding: 24rpx 28rpx; border-bottom: 1px solid #f0f0f0; }
.project-info { flex: 1; min-width: 0; font-size: 28rpx; color: #303133; overflow-wrap: anywhere; }
.muted { display: block; margin-top: 10rpx; font-size: 24rpx; color: #909399; }
.empty-state { display: flex; flex-direction: column; align-items: center; gap: 24rpx; padding: 60rpx 24rpx; color: #909399; font-size: 26rpx; }
.page-error { display: flex; align-items: center; justify-content: center; gap: 16rpx; padding: 24rpx; color: #909399; font-size: 24rpx; }
.page-error button { flex-shrink: 0; margin: 0; color: #409eff; background: #ecf5ff; font-size: 24rpx; }
.panel-footer { display: flex; gap: 20rpx; flex-shrink: 0; padding: 20rpx 28rpx; border-top: 1px solid #ebeef5; }
.panel-footer button { flex: 1; height: 78rpx; line-height: 78rpx; margin: 0; padding: 0 16rpx; font-size: 28rpx; border-radius: 5px; }
.panel-footer button::after { border: none; }
.cancel-button { color: #606266; background: #f5f7fa; }
.primary-button { background: #409eff; color: #fff; }
.primary-button[disabled] { background: #a0cfff; color: #fff; }
</style>
