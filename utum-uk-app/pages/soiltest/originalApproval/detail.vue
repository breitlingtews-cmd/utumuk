<template>
  <view class="detail-page" :class="{ 'has-review-bar': record?.canReview }">
    <uni-nav-bar left-icon="left" right-icon="refreshempty" status-bar :fixed="true" :border="false" color="#fff" background-color="#304156" title="原始记录校核详情" @clickLeft="useNavBar().back()" @clickRight="refresh" />
    <view v-if="loading && !record" class="state-wrap"><uni-load-more status="loading" /></view>
    <view v-else-if="!record" class="state-wrap">
      <uni-icons type="info" size="44" color="#909399" />
      <text class="state-text">{{ error || '暂无校核记录' }}</text>
      <button class="retry-button" :disabled="loading" @click="refresh"><uni-icons type="refreshempty" size="16" color="#409eff" />重新加载</button>
    </view>
    <template v-if="record">
      <view class="status-header" :class="'status-' + record.status">
        <text class="status-title">{{ originalStatuses[record.status] || record.status }}</text>
        <text class="record-title">{{ record.title || '原始记录校核' }}</text>
      </view>
      <view v-if="error" class="load-error">{{ error }}</view>
      <view class="section">
        <view class="section-title"><view class="title-bar" /><text>基本信息</text></view>
        <view class="info-row"><text class="info-label">项目名称</text><text class="info-value">{{ record.projectName || '-' }}</text></view>
        <view class="info-row"><text class="info-label">试验类型</text><text class="info-value">{{ businessName }}</text></view>
        <view class="info-row"><text class="info-label">试验者</text><text class="info-value">{{ record.submitterName || '-' }}</text></view>
        <view class="info-row"><text class="info-label">{{ record.reviewerName ? '校核者' : '校核角色' }}</text><text class="info-value">{{ record.reviewerName || record.reviewerRoleName || '校核人员' }}</text></view>
        <view v-if="!record.reviewerName && reviewerCandidateNames" class="info-row"><text class="info-label">候选人员</text><text class="info-value">{{ reviewerCandidateNames }}</text></view>
        <view class="info-row"><text class="info-label">样品数量</text><text class="info-value">{{ record.sampleCount || 0 }} 个</text></view>
        <view class="info-row"><text class="info-label">记录版本</text><text class="info-value">V{{ record.version }}</text></view>
        <text v-if="record.sourceChanged" class="notice">数据或表头已修改，当前PDF为提交时版本，需要重新提交新的数据。</text>
      </view>
      <view class="section">
        <view class="section-title"><view class="title-bar" /><text>原始记录文件</text><text v-if="busy" class="section-meta">生成中</text></view>
        <text v-if="record.errorMessage" class="error">{{ record.errorMessage }}</text>
        <text v-if="busy" class="notice">正在生成签名PDF</text>
        <view v-if="record.hasPendingFile" class="file-row">
          <view class="file-info"><uni-icons type="paperclip" color="#409eff" size="18" /><text>试验者签名PDF</text></view>
          <button class="file-button" :disabled="previewing" @click="preview('pending')"><uni-icons type="eye" color="#409eff" size="17" /><text>预览</text></button>
        </view>
        <view v-if="record.hasFinalFile" class="file-row">
          <view class="file-info"><uni-icons type="paperclip" color="#67c23a" size="18" /><text>双签名PDF</text></view>
          <button class="file-button" :disabled="previewing" @click="preview('final')"><uni-icons type="eye" color="#409eff" size="17" /><text>预览</text></button>
        </view>
        <text v-if="!record.hasPendingFile && !record.hasFinalFile && !busy" class="empty-text">暂无可预览文件</text>
        <button v-if="record.hasPendingFile || record.hasFinalFile" class="external-button" :disabled="previewing" @click="openExternal"><uni-icons type="download" color="#409eff" size="17" /><text>外部打开 / 分享</text></button>
      </view>
      <view class="section">
        <view class="section-title"><view class="title-bar" /><text>样品清单</text><text class="section-meta">{{ record.sampleCount || 0 }} 个</text></view>
        <view v-for="item in record.items" :key="item.id" class="sample">
          <view class="sample-heading"><text class="sample-name">{{ item.sortOrder }}. {{ item.sampleNo }}</text><text v-if="item.sourceChanged" class="changed-tag">已修改</text></view>
          <text class="muted">孔号：{{ item.boreholeCode || '-' }} · 深度：{{ item.sampleDepth || '-' }}</text>
        </view>
        <text v-if="!record.items?.length" class="empty-text">暂无样品</text>
      </view>
      <view class="section">
        <view class="section-title"><view class="title-bar" /><text>操作记录</text></view>
        <view v-for="entry in record.actions" :key="entry.id" class="log">
          <view class="log-dot" :class="{ 'log-error': ['REJECT', 'FILE_FAILED', 'NOTICE_FAILED'].includes(entry.action) }" />
          <view class="log-content"><view class="log-heading"><text>{{ actionLabels[entry.action] || entry.action }}</text><text class="log-user">{{ entry.userName || '-' }}</text></view><text class="muted">{{ entry.createTime }}</text><text v-if="entry.opinion" class="opinion">{{ entry.opinion }}</text></view>
        </view>
        <text v-if="!record.actions?.length" class="empty-text">暂无操作记录</text>
      </view>
      <view v-if="record.canWithdraw || record.canRetry || record.canResubmit || record.canNotify" class="section">
        <view class="section-title"><view class="title-bar" /><text>其他操作</text></view>
        <view class="actions secondary-actions">
          <button v-if="record.canWithdraw" :disabled="operationDisabled" @click="act('withdraw')"><uni-icons type="undo" color="#606266" size="17" />撤回</button>
          <button v-if="record.canRetry" :disabled="operationDisabled" :loading="activeOperation === 'retry'" @click="act('retry')"><uni-icons type="refreshempty" color="#409eff" size="17" />重试文件生成</button>
          <button v-if="record.canResubmit" :disabled="operationDisabled || navigating" @click="resubmit"><uni-icons type="compose" color="#409eff" size="17" />重新提交</button>
          <button v-if="record.canNotify" :disabled="operationDisabled" :loading="notifying" @click="notify"><uni-icons type="notification" color="#409eff" size="17" />重新通知</button>
        </view>
      </view>
      <view v-if="record.canReview" class="review-bar actions">
        <button class="reject-button" :disabled="operationDisabled" @click="openReject"><uni-icons type="closeempty" color="#f56c6c" size="18" />退回</button>
        <button class="approve-button" :disabled="operationDisabled || record.sourceChanged" :loading="activeOperation === 'approve'" @click="act('approve')"><uni-icons type="checkmarkempty" color="#fff" size="18" />校核通过</button>
      </view>
    </template>
    <uni-popup ref="rejectPopup" type="center" :is-mask-click="!acting"><view class="reject-popup"><view class="section-title"><view class="title-bar" /><text>退回原因</text></view><uni-easyinput v-model="opinion" type="textarea" maxlength="1000" :disabled="acting" placeholder="请填写退回原因" /><view class="actions"><button :disabled="acting" @click="rejectPopup.close()">取消</button><button class="confirm-reject" :loading="activeOperation === 'reject'" :disabled="operationDisabled" @click="act('reject')">确认退回</button></view></view></uni-popup>
  </view>
</template>
<script setup>
import { computed, ref } from 'vue'
import { onLoad, onShow, onHide, onUnload } from '@dcloudio/uni-app'
import { useNavBar } from '@/public/hook/useNavBar'
import { getOriginalApproval, operateOriginalApproval, notifyOriginalApproval } from '@/api/soiltest/originalApproval'
import { originalTypes, originalStatuses, openOriginalApprovalPdf, openOriginalApprovalCreate, confirmOriginalAction } from '@/utils/originalApproval'
const id = ref(''), record = ref(null), loading = ref(false), acting = ref(false), opinion = ref(''), rejectPopup = ref()
const error = ref(''), notifying = ref(false), previewing = ref(false), navigating = ref(false), activeOperation = ref('')
const busy = computed(() => ['QUEUED', 'RUNNING'].includes(record.value?.fileStatus))
const businessName = computed(() => originalTypes.find(item => item.value === String(record.value?.businessType))?.text || '-')
const reviewerCandidateNames = computed(() => (record.value?.reviewerCandidates || []).map(item => item.userName).filter(Boolean).join('、'))
const operationDisabled = computed(() => acting.value || notifying.value || loading.value)
const actionLabels = { SUBMIT: '发起校核', PDF_READY: '试验者签名PDF已生成', APPROVE: '校核确认', APPROVED: '校核通过', REJECT: '退回', WITHDRAW: '撤回', RETRY: '重试文件生成', FILE_FAILED: '文件生成失败', NOTICE: '发送通知', NOTICE_FAILED: '通知失败' }
let timer, sequence = 0, viewSequence = 0, shown = false, disposed = false
onLoad(options => { id.value = options.id || '' })
onShow(() => { shown = true; navigating.value = false; load() })
onHide(suspend)
onUnload(() => { disposed = true; suspend() })
function suspend() {
  shown = false; ++sequence; ++viewSequence; clearTimeout(timer)
  loading.value = false
  rejectPopup.value?.close()
}
function refresh() { if (!loading.value && !acting.value && !notifying.value) load() }
async function load() {
  if (!shown || disposed) return
  if (!id.value) { error.value = '缺少校核记录ID'; return }
  const current = ++sequence; clearTimeout(timer); loading.value = true; error.value = ''
  try {
    const res = await getOriginalApproval(id.value)
    if (current !== sequence || !shown) return
    record.value = res.data
    if (!record.value) error.value = '校核记录不存在或已删除'
    if (busy.value && shown) timer = setTimeout(load, 5000)
  } catch (err) {
    if (current === sequence && shown) error.value = err?.message || '加载校核记录失败，请重试'
  } finally { if (current === sequence) loading.value = false }
}
async function preview(kind, external = false) {
  if (previewing.value || !record.value) return
  previewing.value = true
  try { await openOriginalApprovalPdf(record.value, kind, external) }
  finally { if (!disposed) previewing.value = false }
}
function openExternal() { return preview(record.value.hasFinalFile ? 'final' : 'pending', true) }
async function resubmit() {
  if (operationDisabled.value || navigating.value || !record.value?.canResubmit) return
  navigating.value = true
  try { await openOriginalApprovalCreate({ projectId: record.value.projectId, businessType: record.value.businessType, previous: record.value }) }
  finally { if (!disposed) navigating.value = false }
}
function openReject() {
  if (operationDisabled.value || !record.value?.canReview) return
  opinion.value = ''; rejectPopup.value?.open()
}
async function act(operation) {
  const capability = { approve: 'canReview', reject: 'canReview', withdraw: 'canWithdraw', retry: 'canRetry' }[operation]
  if (operationDisabled.value || !capability || !record.value?.[capability]) return
  if (operation === 'approve' && record.value.sourceChanged) return
  if (operation === 'reject' && !opinion.value.trim()) { uni.showToast({ title: '请填写退回原因', icon: 'none' }); return }
  const currentView = viewSequence
  acting.value = true
  try {
    if (operation !== 'reject' && !await confirmOriginalAction({ approve: '确认校核通过，使用本人签名生成最终PDF？', withdraw: '确认撤回此批次？', retry: '重新生成此版本的签名PDF？' }[operation])) return
    if (!shown || disposed || currentView !== viewSequence) return
    activeOperation.value = operation
    await operateOriginalApproval(id.value, operation, { version: record.value.version, opinion: operation === 'reject' ? opinion.value.trim() : '' })
    if (!shown || disposed || currentView !== viewSequence) return
    rejectPopup.value?.close(); opinion.value = ''; uni.showToast({ title: '操作成功', icon: 'success' }); await load()
  } catch (err) {
    if (shown && !disposed && currentView === viewSequence) uni.showToast({ title: err?.message || '操作失败，请重试', icon: 'none' })
  } finally { if (!disposed) { acting.value = false; activeOperation.value = '' } }
}
async function notify() {
  if (operationDisabled.value || !record.value?.canNotify) return
  const currentView = viewSequence
  notifying.value = true
  try {
    await notifyOriginalApproval(id.value)
    if (!shown || disposed || currentView !== viewSequence) return
    uni.showToast({ title: '已请求发送通知', icon: 'none' }); await load()
  } catch (err) {
    if (shown && !disposed && currentView === viewSequence) uni.showToast({ title: err?.message || '通知发送失败，请重试', icon: 'none' })
  } finally { if (!disposed) notifying.value = false }
}
</script>
<style scoped>
.detail-page { background: #f5f6fa; min-height: 100vh; padding-bottom: calc(24rpx + env(safe-area-inset-bottom)); }
.detail-page.has-review-bar { padding-bottom: calc(136rpx + env(safe-area-inset-bottom)); }
.state-wrap { display: flex; flex-direction: column; align-items: center; padding: 160rpx 32rpx; }
.state-text { margin-top: 24rpx; color: #909399; font-size: 28rpx; text-align: center; overflow-wrap: anywhere; }
.retry-button { display: flex; align-items: center; gap: 12rpx; margin-top: 28rpx; padding: 0 24rpx; color: #409eff; background: #ecf5ff; font-size: 26rpx; border-radius: 6px; }
.status-header { padding: 32rpx; background: #909399; color: #fff; }
.status-GENERATING, .status-PENDING { background: #409eff; }
.status-APPROVED { background: #67c23a; }
.status-REJECTED, .status-INVALID { background: #f56c6c; }
.status-CHANGED { background: #bd852d; }
.status-title { display: block; font-size: 38rpx; font-weight: 700; line-height: 1.4; }
.record-title { display: block; margin-top: 10rpx; font-size: 27rpx; line-height: 1.6; color: rgba(255, 255, 255, .9); overflow-wrap: anywhere; }
.section { background: #fff; padding: 28rpx 32rpx; margin-top: 20rpx; }
.section-title { display: flex; align-items: center; gap: 14rpx; padding-bottom: 20rpx; margin-bottom: 12rpx; border-bottom: 1px solid #f0f0f0; font-size: 30rpx; color: #333; font-weight: 600; }
.title-bar { width: 6rpx; height: 28rpx; background: #409eff; border-radius: 2px; flex-shrink: 0; }
.section-meta { margin-left: auto; font-size: 24rpx; color: #909399; font-weight: 400; }
.info-row { display: flex; align-items: flex-start; gap: 20rpx; padding: 14rpx 0; font-size: 26rpx; line-height: 1.6; }
.info-label { width: 140rpx; flex-shrink: 0; color: #909399; }
.info-value { flex: 1; min-width: 0; color: #333; overflow-wrap: anywhere; }
.notice, .error, .load-error { display: block; margin-top: 12rpx; font-size: 24rpx; line-height: 1.6; color: #a27119; overflow-wrap: anywhere; }
.error, .load-error { color: #d85050; }
.load-error { margin: 0; padding: 20rpx 32rpx; background: #fef0f0; }
.file-row { display: flex; align-items: center; justify-content: space-between; gap: 16rpx; min-height: 88rpx; padding: 10rpx 0; border-bottom: 1px solid #f0f0f0; }
.file-info { display: flex; align-items: center; gap: 12rpx; flex: 1; min-width: 0; font-size: 27rpx; color: #333; }
.file-info text { min-width: 0; overflow-wrap: anywhere; }
.file-button, .external-button { display: flex; align-items: center; justify-content: center; gap: 8rpx; margin: 0; color: #409eff; background: transparent; font-size: 26rpx; line-height: 1.5; border-radius: 4px; }
.file-button { flex-shrink: 0; min-height: 72rpx; padding: 0 12rpx; }
.external-button { margin-top: 20rpx; min-height: 76rpx; padding: 12rpx 20rpx; background: #ecf5ff; }
.empty-text { display: block; padding: 28rpx 0; text-align: center; font-size: 26rpx; color: #909399; }
.actions { display: flex; flex-wrap: wrap; gap: 16rpx; margin-top: 20rpx; }
.actions button { display: flex; align-items: center; justify-content: center; gap: 8rpx; min-width: 0; flex: 1; min-height: 84rpx; padding: 14rpx 16rpx; line-height: 1.5; font-size: 27rpx; margin: 0; border-radius: 6px; color: #606266; background: #f5f7fa; border: 1px solid #e4e7ed; box-sizing: border-box; }
.secondary-actions button { flex-basis: calc(50% - 8rpx); flex-grow: 0; }
button::after { border: 0; }
button[disabled] { opacity: .5; }
.sample { padding: 20rpx 0; border-bottom: 1px solid #f0f0f0; font-size: 27rpx; color: #333; }
.sample:last-child { border-bottom: 0; padding-bottom: 0; }
.sample-heading, .log-heading { display: flex; justify-content: space-between; align-items: flex-start; gap: 20rpx; }
.sample-name { min-width: 0; overflow-wrap: anywhere; }
.changed-tag { flex-shrink: 0; color: #a27119; background: #fdf6ec; border-radius: 4px; padding: 2rpx 10rpx; font-size: 23rpx; }
.muted { display: block; font-size: 24rpx; line-height: 1.6; color: #909399; margin-top: 8rpx; overflow-wrap: anywhere; }
.log { display: flex; position: relative; padding: 18rpx 0 24rpx; font-size: 27rpx; color: #333; }
.log:not(:last-child)::before { content: ''; position: absolute; left: 8rpx; top: 40rpx; bottom: -18rpx; width: 2rpx; background: #ebeef5; }
.log-dot { flex-shrink: 0; width: 18rpx; height: 18rpx; margin: 9rpx 20rpx 0 0; background: #409eff; border-radius: 50%; }
.log-dot.log-error { background: #f56c6c; }
.log-content { flex: 1; min-width: 0; }
.log-heading { flex-wrap: wrap; gap: 8rpx 20rpx; overflow-wrap: anywhere; }
.log-user { color: #606266; font-size: 25rpx; }
.opinion { display: block; margin-top: 10rpx; font-size: 25rpx; line-height: 1.6; color: #606266; overflow-wrap: anywhere; }
.review-bar { position: fixed; z-index: 10; left: 0; right: 0; bottom: 0; margin: 0; padding: 20rpx 32rpx calc(20rpx + env(safe-area-inset-bottom)); background: #fff; border-top: 1px solid #ebeef5; }
.review-bar .reject-button { flex: 1; color: #f56c6c; background: #fef0f0; border-color: #fab6b6; }
.review-bar .approve-button { flex: 2; color: #fff; background: #67c23a; border-color: #67c23a; }
.reject-popup { width: 620rpx; max-width: 90vw; box-sizing: border-box; padding: 28rpx; background: #fff; border-radius: 6px; }
.actions .confirm-reject { color: #fff; background: #f56c6c; border-color: #f56c6c; }
</style>
