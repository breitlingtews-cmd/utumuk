<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()" :title="pageTitle" />

  <scroll-view scroll-y class="scroll_y" refresher-enabled :refresher-triggered="refreshing"
               @refresherrefresh="refresh" :class="{ 'approval-selecting': selectingApproval }">
    <view class="list-card">
      <view class="list-view toolbar">
        <view class="entrust-filter">
          <text class="filter-label">委托</text>
          <uni-data-select v-model="selectedEntrustId" :localdata="entrustOptions"
                           placeholder="请选择委托" :clear="true" @change="handleEntrustChange" />
        </view>
        <uni-easyinput v-model="keyword" prefix-icon="search" placeholder="搜索钻孔或取样编号" />
        <view class="temporary-actions">
          <button size="mini" class="temporary-button primary" @click="openTemporaryCreate">
            <uni-icons type="plusempty" size="16" color="#fff" /><text>新增临时取样</text>
          </button>
          <button size="mini" class="temporary-button" :class="{ active: temporaryOnly }" @click="toggleTemporaryOnly">
            <uni-icons type="flag" size="16" :color="temporaryOnly ? '#fff' : '#59636e'" /><text>待转正式</text>
          </button>
        </view>
        <button size="mini" class="export-button" @click="exportOriginal">
          <uni-icons type="download" size="16" color="#F23F58" />
          <text>导出原始记录</text>
        </button>
        <button size="mini" class="export-button" :loading="approvalLoading" @click="startApproval">
          <uni-icons type="checkbox" size="16" color="#F23F58" />
          <text>发起校核</text>
        </button>
      </view>
    </view>

    <view class="summary-row">
      <text>共 {{ filteredSamples.length }} 个取样</text>
      <text>已录入 {{ recordedCount }} 个</text>
    </view>

    <uni-load-more v-if="loading" class="loading-state" status="loading" />
    <view v-else-if="filteredSamples.length === 0" class="empty-state">
      <uni-icons type="list" size="54" color="#c5cad0" />
      <text class="empty-title">{{ emptyState.title }}</text>
      <text class="empty-description">{{ emptyState.description }}</text>
      <button size="mini" class="empty-action" @click="handleEmptyAction">
        <uni-icons :type="hasActiveFilter ? 'clear' : 'refresh'" size="15" color="#F23F58" />
        <text>{{ hasActiveFilter ? '清除筛选' : '重新加载' }}</text>
      </button>
    </view>
    <uni-list v-else>
      <uni-list-item v-for="sample in filteredSamples" :key="sample.id" clickable :showArrow="!selectingApproval"
                     @click="selectingApproval ? toggleApproval(sample.id) : openEditor(sample)">
        <template #header>
          <checkbox v-if="selectingApproval" class="approval-checkbox" :checked="approvalKeys.includes(String(sample.id))"
                    :disabled="!approvalStates.get(String(sample.id))?.selectable" color="#F23F58"
                    @click.stop="toggleApproval(sample.id)" />
          <view class="sample-info">
            <view class="sample-title-row">
              <text class="sample-code">{{ sample.sampingCode || '-' }}</text>
              <text class="status-tag" :class="sample.process ? 'recorded' : 'unrecorded'">
                {{ sample.process ? '已录入' : '未录入' }}
              </text>
              <text v-if="sample.temporary" class="status-tag temporary">临时</text>
              <text v-if="approvalStates.get(String(sample.id)) && approvalStates.get(String(sample.id)).status !== 'UNSUBMITTED'" class="status-tag">
                {{ originalStatuses[approvalStates.get(String(sample.id)).status] }}
              </text>
            </view>
            <view class="sample-meta">
              <text>{{ sample.zkCode || '未关联钻孔' }}</text>
              <text class="divider">·</text>
              <text>{{ depthText(sample.sampingDepth) }}</text>
            </view>
            <view v-if="sample.sampingName" class="sample-name">{{ sample.sampingName }}</view>
            <view v-if="sample.process?.updateTime" class="update-time">更新：{{ sample.process.updateTime }}</view>
          </view>
        </template>
      </uni-list-item>
    </uni-list>
  </scroll-view>
  <view v-if="selectingApproval" class="approval-selection-bar">
    <button size="mini" @click="selectAllApproval(filteredSamples.map(item => item.id))">全选当前结果</button>
    <button size="mini" @click="cancelApproval">取消</button>
    <button size="mini" class="next" :disabled="!approvalKeys.length" @click="nextApproval">下一步（{{ approvalKeys.length }}）</button>
  </view>

  <uni-popup ref="temporaryCreatePopup" type="center">
    <view class="temporary-popup">
      <view class="popup-title">新增临时取样</view>
      <view class="popup-field">
        <text>临时编号</text>
        <uni-easyinput v-model="temporaryForm.temporaryCode" placeholder="留空由系统自动生成" />
      </view>
      <view class="popup-field">
        <text>取样类型</text>
        <uni-data-checkbox v-model="temporaryForm.samplingType" mode="button" :localdata="samplingTypeOptions" />
      </view>
      <view class="popup-field">
        <text>孔号备注</text>
        <uni-easyinput v-model="temporaryForm.boreholeHint" placeholder="孔号不明确时可手动填写" />
      </view>
      <view class="popup-tip">创建后可立即录入过程数据，补全取样时不会自动加入委托。</view>
      <view class="popup-actions">
        <button class="popup-button secondary" @click="temporaryCreatePopup.close()">取消</button>
        <button v-debounce class="popup-button primary" :loading="creatingTemporary" :disabled="creatingTemporary"
                @click="submitTemporaryCreate">创建并录入</button>
      </view>
    </view>
  </uni-popup>
</template>

<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import store from '@/store'
import config from '@/config'
import { useNavBar } from '@/public/hook/useNavBar'
import { listEntrust } from '@/api/soiltest/entrust'
import { listAllSampingByProjectId, listSampingByProjectId } from '@/api/soiltest/entrustsamping'
import { exportWaterCorrosionOriginal, listWaterCorrosionProcess } from '@/api/soiltest/waterCorrosionProcess'
import { exportSoilSolubleSaltOriginal, listSoilSolubleSaltProcess } from '@/api/soiltest/soilSolubleSaltProcess'
import { setProcessDataEditContext } from '@/utils/processDataContext'
import { addTemporarySampling } from '@/api/soiltest/temporarySampling'
import { useOriginalApprovalSelection, originalStatuses } from '@/utils/originalApproval'

const type = ref('water')
const samples = ref([])
const keyword = ref('')
const selectedEntrustId = ref('')
const entrustOptions = ref([])
const loading = ref(false)
const refreshing = ref(false)
const temporaryOnly = ref(false)
const approvalType = computed(() => type.value === 'water' ? '4' : '5')
const { active: selectingApproval, loading: approvalLoading, keys: approvalKeys, states: approvalStates,
  start: startApproval, refresh: refreshApprovalStates, toggle: toggleApproval, selectAll: selectAllApproval,
  clear: clearApproval, cancel: cancelApproval, next: nextApproval } = useOriginalApprovalSelection(approvalType)
watch([selectedEntrustId, keyword, temporaryOnly], clearApproval)
const temporaryCreatePopup = ref(null)
const creatingTemporary = ref(false)
const temporaryForm = ref({ temporaryCode: '', samplingType: '水样', boreholeHint: '' })
const samplingTypeOptions = [{ text: '水样', value: '水样' }, { text: '土样', value: '土样' }]
let loadSequence = 0
const pageTitle = computed(() => type.value === 'water' ? '水腐蚀过程数据' : '土易溶盐过程数据')
const filteredSamples = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  const source = temporaryOnly.value ? samples.value.filter(item => item.temporary) : samples.value
  if (!text) return source
  return source.filter(item => [item.zkCode, item.sampingCode, item.sampingName, item.sampingDepth]
    .some(value => String(value || '').toLowerCase().includes(text)))
})
const recordedCount = computed(() => filteredSamples.value.filter(item => item.process).length)
const hasActiveFilter = computed(() => Boolean(selectedEntrustId.value || keyword.value.trim() || temporaryOnly.value))
const emptyState = computed(() => {
  if (keyword.value.trim()) {
    return {
      title: '未找到匹配的取样',
      description: '请更换关键词，或清除筛选条件后查看'
    }
  }
  if (selectedEntrustId.value) {
    return {
      title: '该委托暂无取样',
      description: '可清除委托筛选，查看当前项目的全部取样'
    }
  }
  if (temporaryOnly.value) {
    return {
      title: '暂无待转正式取样',
      description: '可以新增临时取样，录入数据后再补全为正式取样'
    }
  }
  return {
    title: '当前项目暂无取样',
    description: '可下拉刷新，或稍后重新加载'
  }
})

onLoad(options => { type.value = options.type === 'salt' ? 'salt' : 'water' })
onShow(() => {
  loadEntrusts()
  loadData()
})

async function loadEntrusts() {
  const projectId = store.getters.projectId
  if (!projectId) return
  const res = await listEntrust({ projectId, testType: null, pageNum: 1, pageSize: 99999 })
  entrustOptions.value = (res.rows || []).map(item => ({
    text: [item.testType, formatDate(item.entrustDate)].filter(Boolean).join(' '),
    value: item.id
  }))
}

async function loadData(entrustId = selectedEntrustId.value) {
  const projectId = store.getters.projectId
  if (!projectId) {
    uni.showToast({ title: '请先选择项目', icon: 'none' })
    return
  }
  const sequence = ++loadSequence
  const currentEntrustId = entrustId || ''
  loading.value = true
  try {
    const sampleRequest = currentEntrustId
      ? listSampingByProjectId({
        projectId,
        entrustId: currentEntrustId,
        pageNum: 1,
        pageSize: 99999
      })
      : listAllSampingByProjectId(projectId, true)
    const [sampleRes, processRes] = await Promise.all([
      sampleRequest,
      type.value === 'water'
        ? listWaterCorrosionProcess({ projectId, pageNum: 1, pageSize: 99999 })
        : listSoilSolubleSaltProcess({ projectId, pageNum: 1, pageSize: 99999 })
    ])
    if (sequence !== loadSequence) return
    const processMap = new Map((processRes.rows || []).map(item => [String(item.sampleId || ''), item]))
    samples.value = (sampleRes.rows || []).map(item => {
      const id = samplingId(item)
      return { ...item, id, process: processMap.get(id) || null }
    })
    refreshApprovalStates().catch(error => console.warn('原始记录校核状态加载失败', error))
  } finally {
    if (sequence === loadSequence) {
      loading.value = false
      refreshing.value = false
    }
  }
}

function refresh() {
  refreshing.value = true
  loadData()
}

function handleEntrustChange(entrustId) {
  selectedEntrustId.value = entrustId || ''
  if (selectedEntrustId.value) temporaryOnly.value = false
  loadData(selectedEntrustId.value)
}

function handleEmptyAction() {
  if (!hasActiveFilter.value) {
    loadData()
    return
  }
  const needsReload = Boolean(selectedEntrustId.value)
  keyword.value = ''
  selectedEntrustId.value = ''
  temporaryOnly.value = false
  if (needsReload) loadData('')
}

function openEditor(sample) {
  setProcessDataEditContext({
    projectId: store.getters.projectId,
    type: type.value,
    entrustId: selectedEntrustId.value || '',
    samples: filteredSamples.value
  })
  const payload = encodeURIComponent(JSON.stringify({
    id: samplingId(sample),
    sampingCode: sample.sampingCode,
    zkCode: sample.zkCode,
    sampingDepth: sample.sampingDepth,
    sampingName: sample.sampingName,
    entrustId: sample.entrustId || '',
    temporary: Boolean(sample.temporary),
    temporaryVersion: sample.temporaryVersion
  }))
  uni.navigateTo({ url: `/pages/soiltest/processData/edit?type=${type.value}&sample=${payload}` })
}

function openTemporaryCreate() {
  temporaryForm.value = {
    temporaryCode: '',
    samplingType: type.value === 'water' ? '水样' : '土样',
    boreholeHint: ''
  }
  temporaryCreatePopup.value?.open()
}

function toggleTemporaryOnly() {
  temporaryOnly.value = !temporaryOnly.value
  if (temporaryOnly.value && selectedEntrustId.value) {
    selectedEntrustId.value = ''
    loadData('')
  }
}

async function submitTemporaryCreate() {
  if (creatingTemporary.value) return
  if (!temporaryForm.value.samplingType) return uni.showToast({ title: '请选择取样类型', icon: 'none' })
  creatingTemporary.value = true
  try {
    const res = await addTemporarySampling({
      ...temporaryForm.value,
      projectId: store.getters.projectId,
      sourceBusinessType: type.value === 'water' ? 'WATER_CORROSION' : 'SOIL_SOLUBLE_SALT'
    })
    const created = temporarySampleFromResponse(res.data)
    if (!created) {
      uni.showToast({ title: '创建成功，但未获取到临时取样信息', icon: 'none' })
      return
    }
    temporaryCreatePopup.value?.close()
    selectedEntrustId.value = ''
    temporaryOnly.value = false
    samples.value = [created, ...samples.value.filter(item => samplingId(item) !== created.id)]
    creatingTemporary.value = false
    await nextTick()
    uni.showToast({ title: '临时取样创建成功', icon: 'success' })
    openEditor(created)
  } finally { creatingTemporary.value = false }
}

function temporarySampleFromResponse(data) {
  if (!data?.id) return null
  const top = data.topDepth
  const bottom = data.bottomDepth
  let depth = ''
  if (top !== null && top !== undefined && bottom !== null && bottom !== undefined) depth = `${top}-${bottom}`
  else if (top !== null && top !== undefined) depth = String(top)
  return {
    ...data,
    id: String(data.id),
    sampingId: String(data.id),
    sampingCode: data.temporaryCode,
    zkCode: data.boreholeCode || data.boreholeHint || '未关联钻孔',
    sampingDepth: depth,
    sampingName: data.stratumName || '',
    smapingType: data.samplingType,
    temporary: true,
    temporaryVersion: data.version,
    process: null
  }
}

async function exportOriginal() {
  uni.showLoading({ title: '正在生成...' })
  try {
    const res = type.value === 'water' ? await exportWaterCorrosionOriginal() : await exportSoilSolubleSaltOriginal()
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

function depthText(value) {
  if (!value) return '深度未填写'
  return String(value).toLowerCase().endsWith('m') ? value : value + 'm'
}

function samplingId(item) {
  const value = item?.sampingId || item?.id
  return value === null || value === undefined ? '' : String(value)
}

function formatDate(value) {
  return value ? String(value).slice(0, 10) : ''
}
</script>

<style scoped>
.approval-checkbox { align-self: center; margin-right: 16rpx; }
.approval-selecting { padding-bottom: calc(110rpx + env(safe-area-inset-bottom)); box-sizing: border-box; }
.approval-selection-bar { position: fixed; bottom: 0; left: 0; right: 0; z-index: 20; display: flex; gap: 12rpx; padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom)); background: #fff; border-top: 1px solid #eee; }
.approval-selection-bar button { margin: 0; padding: 0 14rpx; flex: 1; height: 70rpx; line-height: 70rpx; font-size: 24rpx; border-radius: 5px; }
.approval-selection-bar .next { color: #fff; background: #F23F58; }
.toolbar { align-items: stretch; gap: 18rpx; }
.entrust-filter { width: 100%; }
.filter-label { display: block; margin-bottom: 10rpx; color: #68727c; font-size: 23rpx; }
.export-button { width: 100%; height: 72rpx; margin: 0; border: 1px solid #f1b9c1; border-radius: 5px; color: #F23F58; background: #fff; font-size: 26rpx; display: flex; align-items: center; justify-content: center; gap: 8rpx; }
.export-button::after { border: 0; }
.summary-row { height: 70rpx; padding: 0 30rpx; display: flex; justify-content: space-between; align-items: center; color: #858d97; font-size: 23rpx; }
.loading-state { padding-top: 80rpx; }
.empty-state { min-height: 600rpx; padding: 100rpx 48rpx 80rpx; box-sizing: border-box; display: flex; flex-direction: column; align-items: center; color: #8a929b; }
.empty-title { margin-top: 24rpx; color: #535d68; font-size: 29rpx; font-weight: 500; }
.empty-description { margin-top: 14rpx; color: #969da5; font-size: 23rpx; line-height: 36rpx; text-align: center; }
.empty-action { min-width: 210rpx; height: 66rpx; margin: 38rpx 0 0; padding: 0 24rpx; border: 1px solid #f1b9c1; border-radius: 5px; background: #fff; color: #F23F58; font-size: 24rpx; line-height: 64rpx; display: flex; align-items: center; justify-content: center; gap: 8rpx; }
.empty-action::after { border: 0; }
.sample-info { width: 570rpx; max-width: 100%; min-width: 0; flex: 1; padding: 6rpx 0; }
.sample-title-row { display: flex; flex-wrap: wrap; align-items: center; gap: 14rpx; }
.sample-code { min-width: 0; color: #29323d; font-size: 30rpx; font-weight: 600; overflow-wrap: anywhere; }
.status-tag { flex: 0 0 auto; padding: 4rpx 12rpx; border-radius: 5rpx; font-size: 21rpx; }
.recorded { color: #16894a; background: #e7f7ed; }
.unrecorded { color: #8b929a; background: #f0f1f2; }
.sample-meta { margin-top: 12rpx; display: flex; align-items: center; color: #6f7883; font-size: 24rpx; }
.divider { margin: 0 10rpx; color: #c0c4c8; }
.sample-name, .update-time { margin-top: 8rpx; color: #9299a2; font-size: 22rpx; }
.temporary-actions { display: grid; grid-template-columns: 1fr 1fr; gap: 14rpx; }
.temporary-button { height: 68rpx; margin: 0; border: 1px solid #d8dde3; border-radius: 5px; background: #fff; color: #59636e; font-size: 24rpx; display:flex; align-items:center; justify-content:center; gap:8rpx; }
.temporary-button::after { border: 0; }
.temporary-button.primary, .temporary-button.active { border-color: #F23F58; background: #F23F58; color: #fff; }
.status-tag.temporary { color: #a76000; background: #fff1d8; }
.temporary-popup { width: 650rpx; padding: 34rpx; box-sizing: border-box; border-radius: 8px; background: #fff; }
.popup-title { margin-bottom: 26rpx; color: #27313c; font-size: 32rpx; font-weight: 600; }
.popup-field { margin-bottom: 22rpx; }
.popup-field > text { display:block; margin-bottom:10rpx; color:#616b76; font-size:24rpx; }
.popup-tip { padding: 18rpx; border-radius: 5px; color:#7d6536; background:#fff8e8; font-size:22rpx; line-height:34rpx; }
.popup-actions { display:grid; grid-template-columns:1fr 1fr; gap:16rpx; margin-top:28rpx; }
.popup-button { height:72rpx; margin:0; border-radius:5px; font-size:26rpx; line-height:72rpx; }
.popup-button::after { border:0; }
.popup-button.secondary { color:#59636e; background:#f3f5f7; }
.popup-button.primary { color:#fff; background:#F23F58; }
</style>
