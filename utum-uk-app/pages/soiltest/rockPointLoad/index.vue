<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()" title="岩石点荷载" />

  <scroll-view scroll-y class="page-scroll" refresher-enabled :refresher-triggered="refreshing"
               @refresherrefresh="refresh" :class="{ 'approval-selecting': selectingApproval }">
    <view class="list-card toolbar-card">
      <uni-easyinput v-model="keyword" prefix-icon="search" placeholder="搜索试样、钻孔或岩性" />
      <view class="toolbar-actions">
        <button class="primary-action" @click="openEditor()">
          <uni-icons type="plusempty" size="17" color="#ffffff" />
          <text>新增记录</text>
        </button>
        <button class="export-button" @click="exportProject">
          <uni-icons type="download" size="17" color="#F23F58" />
          <text>导出项目原始记录</text>
        </button>
      </view>
      <button size="mini" class="export-button" :loading="approvalLoading" @click="startApproval">
        <uni-icons type="checkbox" size="16" color="#F23F58" />
        <text>发起校核</text>
      </button>
    </view>
    <view class="summary-row">
      <text>共 {{ filteredGroups.length }} 组</text>
      <text>已完成 {{ completedGroups }} 组</text>
    </view>

    <view v-if="!loading && filteredGroups.length === 0" class="empty-view">暂无岩石点荷载记录</view>
    <view v-else class="group-list">
      <view v-for="group in filteredGroups" :key="group.sampleNo" class="record-card"
            @click="selectingApproval ? toggleApproval(group.sampleNo) : openEditor(group.sampleNo)">
        <view class="record-head">
          <checkbox v-if="selectingApproval" :checked="approvalKeys.includes(group.sampleNo)" :disabled="!approvalStates.get(group.sampleNo)?.selectable" color="#F23F58" @click.stop="toggleApproval(group.sampleNo)" />
          <text class="sample-no">{{ group.sampleNo || '未填写试样编号' }}</text>
          <text class="status-tag" :class="Number(group.completedCount) === 9 ? 'completed' : 'draft'">
            {{ Number(group.completedCount) === 9 ? '已完成' : `${group.completedCount || 0}/9` }}
          </text>
        </view>
        <view class="record-meta">
          <text v-if="approvalStates.get(group.sampleNo) && approvalStates.get(group.sampleNo).status !== 'UNSUBMITTED'" class="approval-status">{{ originalStatuses[approvalStates.get(group.sampleNo).status] }}</text>
          <text>{{ group.drillHoleNo || '钻孔未填写' }}</text>
          <text class="dot">·</text>
          <text>{{ depthText(group.sampleDepth) }}</text>
        </view>
        <view v-if="group.fieldName || group.rockColor || group.weatheringDegree" class="record-description">
          {{ [group.fieldName, group.rockColor, group.weatheringDegree].filter(Boolean).join(' / ') }}
        </view>
        <view class="record-footer">
          <text>{{ updateText(group.updateTime) }}</text>
          <button class="icon-command" @click.stop="exportGroup(group.sampleNo)">
            <uni-icons type="download" size="19" color="#F23F58" />
            <text>原始记录</text>
          </button>
        </view>
      </view>
    </view>
    <uni-load-more v-if="loading" status="loading" />
  </scroll-view>
  <view v-if="selectingApproval" class="approval-selection-bar">
    <button size="mini" @click="selectAllApproval(filteredGroups.map(item => item.sampleNo))">全选当前结果</button>
    <button size="mini" @click="cancelApproval">取消</button>
    <button size="mini" class="next" :disabled="!approvalKeys.length" @click="nextApproval">下一步（{{ approvalKeys.length }}）</button>
  </view>
  <OriginalRecordExportPopup ref="exportPopup" />
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import store from '@/store'
import OriginalRecordExportPopup from './components/OriginalRecordExportPopup.vue'
import { useNavBar } from '@/public/hook/useNavBar'
import { listRockPointLoadGroups } from '@/api/soiltest/rockPointLoad'
import { useOriginalApprovalSelection, originalStatuses } from '@/utils/originalApproval'

const exportPopup = ref(null)
const groups = ref([])
const keyword = ref('')
const { active: selectingApproval, loading: approvalLoading, keys: approvalKeys, states: approvalStates,
  start: startApproval, refresh: refreshApprovalStates, toggle: toggleApproval, selectAll: selectAllApproval,
  clear: clearApproval, cancel: cancelApproval, next: nextApproval } = useOriginalApprovalSelection('3')
watch(keyword, clearApproval)
const loading = ref(false)
const refreshing = ref(false)
const filteredGroups = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  if (!text) return groups.value
  return groups.value.filter(item => [item.sampleNo, item.drillHoleNo, item.sampleDepth,
    item.fieldName, item.rockColor, item.weatheringDegree]
    .some(value => String(value || '').toLowerCase().includes(text)))
})
const completedGroups = computed(() => groups.value.filter(item => Number(item.completedCount) === 9).length)

onShow(loadData)

async function loadData() {
  if (!store.getters.projectId) {
    uni.showToast({ title: '请先选择项目', icon: 'none' })
    return
  }
  loading.value = true
  try {
    const res = await listRockPointLoadGroups({ pageNum: 1, pageSize: 99999 })
    groups.value = res.rows || []
    refreshApprovalStates().catch(error => console.warn('原始记录校核状态加载失败', error))
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function refresh() {
  refreshing.value = true
  loadData()
}

function openEditor(sampleNo) {
  uni.navigateTo({
    url: '/pages/soiltest/rockPointLoad/edit' + (sampleNo ? `?sampleNo=${encodeURIComponent(sampleNo)}` : '')
  })
}

function exportProject() {
  if (!store.getters.projectId) {
    uni.showToast({ title: '请先选择项目', icon: 'none' })
    return
  }
  exportPopup.value.open()
}

function exportGroup(sampleNo) {
  exportPopup.value.open({ sampleNo })
}

function depthText(value) {
  if (!value) return '深度未填写'
  return String(value).toLowerCase().endsWith('m') ? value : value + 'm'
}

function updateText(value) {
  return value ? '更新：' + String(value).replace('T', ' ').slice(0, 16) : ''
}
</script>

<style scoped>
.approval-status { font-size: 23rpx; color: #a27119; margin-right: 12rpx; }
.approval-selecting { padding-bottom: calc(110rpx + env(safe-area-inset-bottom)); box-sizing: border-box; }
.approval-selection-bar { position: fixed; bottom: 0; left: 0; right: 0; z-index: 20; display: flex; gap: 12rpx; padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom)); background: #fff; border-top: 1px solid #eee; }
.approval-selection-bar button { margin: 0; padding: 0 14rpx; flex: 1; height: 70rpx; line-height: 70rpx; font-size: 24rpx; border-radius: 5px; }
.approval-selection-bar .next { color: #fff; background: #F23F58; }
.page-scroll { height: calc(100vh - 44px); background: #f5f6f7; }
.toolbar-card { display: flex; flex-direction: column; gap: 18rpx; margin: 22rpx 24rpx 0; padding: 22rpx; background: #fff; border-radius: 6px; }
.toolbar-actions { display: grid; grid-template-columns: 1fr 1.35fr; gap: 16rpx; }
.primary-action, .export-button { width: 100%; height: 72rpx; margin: 0; border-radius: 5px; font-size: 26rpx; display: flex; align-items: center; justify-content: center; gap: 8rpx; }
.primary-action { color: #fff; background: #F23F58; }
.export-button { color: #F23F58; background: #fff; border: 1px solid #f1b9c1; }
.primary-action::after, .export-button::after, .icon-command::after { border: 0; }
.summary-row { height: 68rpx; padding: 0 30rpx; display: flex; align-items: center; justify-content: space-between; color: #858d97; font-size: 23rpx; }
.group-list { padding: 0 24rpx 28rpx; }
.record-card { margin-bottom: 18rpx; padding: 24rpx; background: #fff; border-radius: 6px; }
.record-head, .record-footer { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.sample-no { min-width: 0; color: #29323d; font-size: 30rpx; font-weight: 600; overflow-wrap: anywhere; }
.status-tag { flex: 0 0 auto; padding: 5rpx 13rpx; border-radius: 5rpx; font-size: 21rpx; }
.completed { color: #16894a; background: #e7f7ed; }
.draft { color: #9a6a13; background: #fff4da; }
.record-meta { margin-top: 13rpx; display: flex; flex-wrap: wrap; row-gap: 10rpx; color: #68727d; font-size: 24rpx; }
.dot { margin: 0 10rpx; color: #c2c7cc; }
.record-description { margin-top: 9rpx; color: #858d97; font-size: 23rpx; }
.record-footer { min-height: 58rpx; margin-top: 14rpx; padding-top: 13rpx; border-top: 1px solid #f0f1f2; color: #a0a6ad; font-size: 21rpx; }
.icon-command { height: 54rpx; margin: 0; padding: 0 4rpx 0 14rpx; color: #F23F58; background: transparent; font-size: 22rpx; display: flex; align-items: center; gap: 6rpx; }
.empty-view { padding: 150rpx 30rpx; color: #989fa7; font-size: 26rpx; text-align: center; }
</style>
