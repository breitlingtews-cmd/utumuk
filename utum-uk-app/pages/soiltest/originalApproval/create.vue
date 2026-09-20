<template>
  <view class="create-page">
    <uni-nav-bar left-icon="left" status-bar :fixed="true" :border="false" title="发起原始记录校核" @clickLeft="useNavBar().back()" />
    <scroll-view scroll-y class="create-scroll">
      <view class="section filter-section">
        <view class="section-heading">
          <view class="heading-mark" />
          <text class="section-title">样品筛选</text>
        </view>
        <view class="info-field">
          <text class="field-label">所属项目</text>
          <text class="project-name">{{ metadata.projectName || '-' }}</text>
        </view>
        <view class="control-field">
          <text class="field-label">试验类型</text>
          <uni-data-select v-model="form.businessType" :clear="false" :localdata="originalTypes" @change="changeType" />
        </view>
        <view v-if="form.businessType !== '3'" class="control-field">
          <text class="field-label">委托</text>
          <uni-data-select v-model="entrustId" :clear="true" :localdata="entrusts" placeholder="请选择委托" @change="loadCandidates" />
        </view>
        <view class="search-field">
          <uni-easyinput v-model="keyword" prefix-icon="search" placeholder="孔号、试样编号或岩性" confirm-type="search" @confirm="loadCandidates" />
        </view>
        <view class="selection-actions">
          <button size="mini" class="select-button primary-select" @click="selectFiltered">
            <uni-icons type="checkbox" size="15" color="#F23F58" /><text>全选当前</text>
          </button>
          <button size="mini" class="select-button" @click="selectProject">
            <uni-icons type="list" size="15" color="#68727c" /><text>选择全部</text>
          </button>
          <button size="mini" class="clear-button" @click="clearSelection">清空</button>
        </view>
      </view>

      <view class="section sample-section">
        <view class="section-heading sample-heading">
          <view class="heading-mark" />
          <text class="section-title">选择样品</text>
          <text class="section-meta">已选 {{ keys.length }} / 可提交 {{ available.length }}</text>
        </view>
        <view class="sample-summary">
          <text>共 {{ candidates.length }} 个样品</text>
          <text>{{ candidates.length - available.length }} 个不可提交</text>
        </view>
        <uni-load-more v-if="loading" class="loading-state" status="loading" />
        <view v-else-if="!candidates.length" class="empty">暂无已录入的样品</view>
        <view v-else class="sample-list">
          <view v-for="item in candidates" :key="item.sampleKey" class="sample-row" :class="{ disabled: !item.selectable, selected: keys.includes(normalizeKey(item.sampleKey)) }" @click="toggle(item)">
            <checkbox class="sample-checkbox" :checked="keys.includes(normalizeKey(item.sampleKey))" :disabled="!item.selectable" color="#F23F58" @click.stop="toggle(item)" />
            <view class="sample-content">
              <view class="sample-title"><text class="sample-number">{{ item.sampleNo || '试样编号未填写' }}</text><text class="sample-state" :class="{ unavailable: !item.selectable }">{{ originalStatuses[item.status] || item.status }}</text></view>
              <text class="sample-meta">{{ item.boreholeCode || '孔号未填写' }} · {{ item.sampleDepth || '深度未填写' }}</text>
              <text v-if="item.reason" class="reason">{{ item.reason }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="section review-section">
        <view class="section-heading">
          <view class="heading-mark" />
          <text class="section-title">校核信息</text>
        </view>
        <view class="batch-field">
          <text class="field-label">批次名称</text>
          <uni-easyinput v-model="form.title" maxlength="200" placeholder="请输入校核批次名称" />
        </view>
        <view class="tester-row">
          <view class="tester-info">
            <text class="field-label">试验者</text>
            <text class="tester-name">{{ metadata.submitterName || '-' }}</text>
          </view>
          <view class="signature-frame">
            <image v-if="signatureUrl" :src="signatureUrl" mode="aspectFit" class="signature" />
            <text v-else class="missing-sign">未配置签名</text>
          </view>
        </view>
        <view class="info-field"><text class="field-label">校核角色</text><text class="field-value">{{ reviewerRoleName }}（{{ metadata.reviewerRoleKey || 'verification' }}）</text></view>
        <view class="info-field"><text class="field-label">候选人员</text><text class="field-value">{{ reviewerCandidateNames || '暂无可用校核人员' }}</text></view>
        <view v-if="metadata.configurationError" class="configuration-error"><uni-icons type="info" size="16" color="#d85050" /><text>{{ metadata.configurationError }}</text></view>
        <template v-if="form.businessType === '3'">
          <view class="control-field option-start"><text class="field-label">执行标准</text><uni-data-select v-model="form.executionStandard" :clear="false" :localdata="rockStandards" /></view>
          <view class="switch-field"><text>仪器设备勾选</text><switch :checked="form.instrumentChecked" color="#F23F58" @change="form.instrumentChecked = $event.detail.value" /></view>
          <view class="switch-field"><text>包含风化程度列</text><switch :checked="form.includeWeatheringDegree" color="#F23F58" @change="form.includeWeatheringDegree = $event.detail.value" /></view>
        </template>
      </view>
      <view class="scroll-spacer" />
    </scroll-view>
    <view class="submit-bar">
      <view class="submit-count"><text class="count-label">已选</text><view><text class="count-number">{{ keys.length }}</text><text class="count-unit"> 个样品</text></view></view>
      <button class="submit" :loading="submitting" :disabled="submitting || !keys.length || !metadata.canSubmit || !!metadata.configurationError" @click="submit">确认并发起校核</button>
    </view>
  </view>
</template>
<script setup>
import { computed, ref } from 'vue'
import { onLoad, onUnload } from '@dcloudio/uni-app'
import config from '@/config'
import { useNavBar } from '@/public/hook/useNavBar'
import { listEntrust } from '@/api/soiltest/entrust'
import { originalApprovalMetadata, originalApprovalCandidates, preflightOriginalApproval, submitOriginalApproval } from '@/api/soiltest/originalApproval'
import { originalTypes, originalStatuses, rockStandards, takeOriginalApprovalContext, confirmOriginalAction } from '@/utils/originalApproval'
const form = ref({}), metadata = ref({}), entrusts = ref([]), entrustId = ref(''), keyword = ref(''), candidates = ref([]), keys = ref([]), loading = ref(false), submitting = ref(false)
const available = computed(() => candidates.value.filter(item => item.selectable))
const signatureUrl = computed(() => metadata.value.signature ? (/^https?:/.test(metadata.value.signature) ? metadata.value.signature : config.baseUrl + metadata.value.signature) : '')
const reviewerRoleName = computed(() => metadata.value.reviewerRoleName || '校核人员')
const reviewerCandidateNames = computed(() => (metadata.value.reviewerCandidates || []).map(item => item.userName).filter(Boolean).join('、'))
let sequence = 0, requestKey = '', pendingInitialKeys = null
onUnload(() => { ++sequence; pendingInitialKeys = null })
onLoad(async () => {
  const context = takeOriginalApprovalContext() || {}
  if (!context.projectId || !originalTypes.some(item => item.value === String(context.businessType))) {
    uni.showToast({ title: '请先选择项目和试验类型', icon: 'none' })
    uni.redirectTo({ url: '/pages/soiltest/originalApproval/index' })
    return
  }
  pendingInitialKeys = new Set((context.sampleKeys || (context.previous?.items || []).map(item => item.sampleKey))
    .map(normalizeKey).filter(Boolean))
  form.value = { projectId: context.projectId, businessType: String(context.businessType), title: context.previous?.title || '', previousId: context.previous?.id, executionStandard: 'GB_T_50266_2013', instrumentChecked: true, includeWeatheringDegree: false }
  requestKey = `${Date.now()}-${Math.random().toString(36).slice(2)}`
  loading.value = true
  try {
    const [meta, orders] = await Promise.all([originalApprovalMetadata(form.value.projectId), listEntrust({ projectId: form.value.projectId, pageNum: 1, pageSize: 99999 })])
    metadata.value = meta.data || {}
    form.value.executionStandard = metadata.value.exportDefaults?.executionStandard || 'GB_T_50266_2013'
    form.value.instrumentChecked = metadata.value.exportDefaults?.instrumentChecked !== false
    if (context.previous) Object.assign(form.value, JSON.parse(context.previous.exportOptions || '{}'))
    entrusts.value = (orders.rows || []).map(item => ({ value: item.id, text: [item.testType, item.entrustDate].filter(Boolean).join(' ') }))
    await loadCandidates()
  } finally { loading.value = false }
})
async function loadCandidates() {
  const current = ++sequence
  const initial = pendingInitialKeys
  const selected = new Set(keys.value.map(normalizeKey).filter(Boolean))
  loading.value = true
  try {
    const res = await originalApprovalCandidates({ projectId: form.value.projectId, businessType: form.value.businessType, entrustId: entrustId.value || '', keyword: keyword.value })
    if (current !== sequence) return
    candidates.value = res.data || []
    const desired = initial === null ? selected : initial
    keys.value = candidates.value
      .filter(item => item.selectable && desired.has(normalizeKey(item.sampleKey)))
      .map(item => normalizeKey(item.sampleKey))
    if (pendingInitialKeys === initial) pendingInitialKeys = null
  } finally { if (current === sequence) loading.value = false }
}
function normalizeKey(value) { return value === null || value === undefined ? '' : String(value) }
function clearSelection() { pendingInitialKeys = null; keys.value = [] }
function toggle(item) {
  if (!item.selectable) return
  pendingInitialKeys = null
  const key = normalizeKey(item.sampleKey)
  keys.value = keys.value.includes(key) ? keys.value.filter(value => value !== key) : [...keys.value, key]
}
function selectFiltered() {
  pendingInitialKeys = null
  keys.value = available.value.map(item => normalizeKey(item.sampleKey)).filter(Boolean)
}
async function selectProject() {
  pendingInitialKeys = null
  entrustId.value = ''
  keyword.value = ''
  await loadCandidates()
  selectFiltered()
}
async function changeType() {
  form.value.previousId = null
  entrustId.value = ''
  keyword.value = ''
  clearSelection()
  await loadCandidates()
}
async function submit() {
  if (submitting.value || !keys.value.length) return
  submitting.value = true
  try {
    const payload = { ...form.value, sampleKeys: [...keys.value], requestKey }
    const result = await preflightOriginalApproval(payload)
    if (result.existingId) { uni.redirectTo({ url: '/pages/soiltest/originalApproval/detail?id=' + result.existingId }); return }
    const items = result.data || []
    if (items.some(item => candidates.value.find(row => normalizeKey(row.sampleKey) === normalizeKey(item.sampleKey))?.dataHash !== item.dataHash)) {
      uni.showToast({ title: '样品已修改，请重新选择确认', icon: 'none' })
      await loadCandidates(); return
    }
    if (!await confirmOriginalAction(`提交 ${items.length} 个样品，试验者为 ${metadata.value.submitterName}，交由${reviewerRoleName.value}角色中的任意一位候选人员校核。确认提交？`)) return
    const res = await submitOriginalApproval({ ...payload, dataHashes: items.map(item => item.dataHash) })
    uni.showToast({ title: '提交成功', icon: 'success' })
    uni.redirectTo({ url: '/pages/soiltest/originalApproval/detail?id=' + res.data.id })
  } finally { submitting.value = false }
}
</script>
<style scoped>
.create-page { min-height: 100vh; background: #f5f6f7; color: #29323d; }
.create-scroll { height: calc(100vh - 44px - var(--status-bar-height) - 116rpx - env(safe-area-inset-bottom)); }
.section { margin-top: 16rpx; padding: 26rpx 28rpx; background: #fff; }
.filter-section { margin-top: 0; }
.section-heading { display: flex; align-items: center; gap: 12rpx; min-height: 48rpx; padding-bottom: 18rpx; border-bottom: 1px solid #eef0f2; }
.heading-mark { flex-shrink: 0; width: 6rpx; height: 28rpx; border-radius: 2px; background: #F23F58; }
.section-title { font-size: 29rpx; font-weight: 600; color: #29323d; }
.section-meta { min-width: 0; margin-left: auto; font-size: 22rpx; color: #8a929b; text-align: right; }
.info-field, .control-field { display: flex; align-items: center; gap: 24rpx; min-height: 88rpx; border-bottom: 1px solid #f2f3f5; font-size: 27rpx; }
.field-label { flex-shrink: 0; width: 132rpx; color: #68727c; font-size: 25rpx; }
.project-name, .field-value { flex: 1; min-width: 0; padding: 18rpx 0; color: #29323d; line-height: 1.55; text-align: right; overflow-wrap: anywhere; }
.project-name { font-weight: 500; }
.control-field :deep(.uni-stat__select), .batch-field :deep(.uni-easyinput) { flex: 1; min-width: 0; }
.search-field { margin-top: 22rpx; }
.search-field :deep(.uni-easyinput__content), .batch-field :deep(.uni-easyinput__content) { min-height: 72rpx; border-color: #dfe3e7 !important; border-radius: 4px; }
.selection-actions { display: flex; align-items: center; gap: 12rpx; margin-top: 18rpx; }
.selection-actions button { box-sizing: border-box; height: 64rpx; margin: 0; padding: 0 16rpx; border-radius: 5px; background: #fff; font-size: 23rpx; line-height: 62rpx; }
.selection-actions button::after, .submit::after { border: 0; }
.select-button { display: flex; flex: 1; min-width: 0; align-items: center; justify-content: center; gap: 7rpx; color: #68727c; border: 1px solid #dfe3e7; }
.primary-select { color: #F23F58; border-color: #f1b9c1; }
.clear-button { flex: 0 0 96rpx; width: 96rpx; color: #8a929b; border: 1px solid #dfe3e7; }
.sample-section { padding: 0; }
.sample-section .section-heading { margin: 0 28rpx; padding: 24rpx 0 18rpx; }
.sample-summary { display: flex; align-items: center; justify-content: space-between; gap: 20rpx; padding: 16rpx 28rpx; color: #8a929b; background: #fafbfc; font-size: 22rpx; }
.sample-list { padding: 0 28rpx; }
.sample-row { display: flex; align-items: center; gap: 16rpx; min-height: 104rpx; padding: 20rpx 0; border-bottom: 1px solid #eef0f2; background: #fff; }
.sample-row:last-child { border-bottom: 0; }
.sample-row.disabled { opacity: .58; }
.sample-checkbox { flex-shrink: 0; }
.sample-content { flex: 1; min-width: 0; }
.sample-title { display: flex; align-items: flex-start; justify-content: space-between; gap: 16rpx; color: #29323d; }
.sample-number { min-width: 0; font-size: 29rpx; font-weight: 500; overflow-wrap: anywhere; }
.sample-state { flex-shrink: 0; padding: 3rpx 10rpx; border-radius: 4px; color: #16894a; background: #eef9f2; font-size: 21rpx; }
.sample-state.unavailable { color: #8a929b; background: #f0f1f2; }
.sample-meta { display: block; margin-top: 9rpx; color: #8a929b; font-size: 23rpx; line-height: 1.5; }
.reason { display: block; margin-top: 9rpx; color: #bd852d; font-size: 22rpx; line-height: 1.5; overflow-wrap: anywhere; }
.loading-state { padding: 30rpx 0; }
.empty { padding: 70rpx 28rpx; text-align: center; color: #9aa1a9; font-size: 26rpx; }
.batch-field { padding: 20rpx 0 22rpx; border-bottom: 1px solid #eef0f2; }
.batch-field .field-label { display: block; width: auto; margin-bottom: 12rpx; }
.tester-row { display: flex; align-items: center; justify-content: space-between; gap: 24rpx; min-height: 118rpx; padding: 16rpx 0; border-bottom: 1px solid #eef0f2; }
.tester-info { display: flex; flex-direction: column; gap: 10rpx; min-width: 0; }
.tester-info .field-label { width: auto; }
.tester-name { color: #29323d; font-size: 28rpx; font-weight: 500; overflow-wrap: anywhere; }
.signature-frame { display: flex; flex-shrink: 0; width: 190rpx; height: 82rpx; align-items: center; justify-content: center; overflow: hidden; border: 1px solid #e3e6e9; border-radius: 4px; background: #fafbfc; }
.signature { width: 176rpx; height: 72rpx; }
.missing-sign { color: #d85050; font-size: 22rpx; }
.configuration-error { display: flex; align-items: flex-start; gap: 10rpx; margin-top: 20rpx; padding: 16rpx 18rpx; color: #d85050; background: #fef0f0; font-size: 23rpx; line-height: 1.55; }
.configuration-error text { flex: 1; min-width: 0; overflow-wrap: anywhere; }
.option-start { margin-top: 8rpx; }
.switch-field { display: flex; align-items: center; justify-content: space-between; gap: 24rpx; min-height: 88rpx; border-bottom: 1px solid #f2f3f5; color: #68727c; font-size: 25rpx; }
.switch-field switch { transform: scale(.82); transform-origin: right center; }
.scroll-spacer { height: 24rpx; }
.submit-bar { position: fixed; z-index: 20; right: 0; bottom: 0; left: 0; box-sizing: border-box; display: flex; align-items: center; gap: 24rpx; min-height: 116rpx; padding: 16rpx 28rpx calc(16rpx + env(safe-area-inset-bottom)); border-top: 1px solid #e7e9ec; background: #fff; box-shadow: 0 -4rpx 18rpx rgba(35, 43, 52, .05); }
.submit-count { display: flex; flex: 0 0 150rpx; flex-direction: column; gap: 2rpx; min-width: 0; }
.count-label { color: #8a929b; font-size: 21rpx; }
.count-number { color: #F23F58; font-size: 31rpx; font-weight: 600; }
.count-unit { color: #59636e; font-size: 23rpx; }
.submit { flex: 1; min-width: 0; height: 78rpx; margin: 0; border-radius: 5px; color: #fff; background: #F23F58; font-size: 28rpx; line-height: 78rpx; }
.submit[disabled] { color: #fff; background: #f6a1ae; opacity: .82; }
</style>
