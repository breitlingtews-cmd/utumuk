<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()"
               :title="formData.originalSampleNo ? '编辑点荷载记录' : '新增点荷载记录'" />

  <scroll-view scroll-y class="page-scroll">
    <view class="section-band">
      <view>
        <text class="band-title">{{ formData.sampleNo || '未填写试样编号' }}</text>
        <text class="band-subtitle">{{ formData.drillHoleNo || '钻孔未填写' }} · {{ depthText(formData.sampleDepth) }}</text>
      </view>
      <text class="progress-text">{{ completedCount }}/9</text>
    </view>

    <view class="section-card">
      <view class="section-head">
        <text class="section-title">原始记录表头</text>
      </view>
      <view class="header-option-list">
        <view class="header-option-field">
          <text class="header-option-label">执行标准</text>
          <picker mode="selector" :range="rockPointLoadStandardOptions" range-key="label"
                  :value="executionStandardIndex" @change="onExecutionStandardChange">
            <view class="header-option-control">
              <text>{{ executionStandardLabel }}</text>
              <uni-icons type="right" size="16" color="#9aa1a9" />
            </view>
          </picker>
        </view>
        <view class="equipment-option">
          <view>
            <text class="header-option-label">仪器设备</text>
            <text class="equipment-name">点荷载试验仪(DHY-2型/KSY-Y12)</text>
          </view>
          <switch color="#F23F58" :checked="headerConfig.instrumentChecked"
                  @change="headerConfig.instrumentChecked = $event.detail.value" />
        </view>
      </view>
    </view>

    <view class="section-card">
      <view class="section-head">
        <text class="section-title">样品信息</text>
        <button class="select-command" @click="openSampleOptions">
          <uni-icons type="search" size="17" color="#F23F58" />
          <text>选择项目取样</text>
        </button>
      </view>
      <view class="form-grid">
        <view class="form-field"><text>试样编号</text><input v-model="formData.sampleNo" placeholder="请输入"
          :focus="focusedInput === 'sampleNo'" confirm-type="next" :confirm-hold="true" cursor-spacing="120"
          @focus="setFocusedInput('sampleNo')" @confirm="focusNextPointInput('sampleNo')" /></view>
        <view class="form-field"><text>钻孔编号</text><input v-model="formData.drillHoleNo" placeholder="请输入"
          :focus="focusedInput === 'drillHoleNo'" confirm-type="next" :confirm-hold="true" cursor-spacing="120"
          @focus="setFocusedInput('drillHoleNo')" @confirm="focusNextPointInput('drillHoleNo')" /></view>
        <view class="form-field"><text>取样深度（m）</text><input v-model="formData.sampleDepth" placeholder="例如 21.60-21.90"
          :focus="focusedInput === 'sampleDepth'" confirm-type="next" :confirm-hold="true" cursor-spacing="120"
          @focus="setFocusedInput('sampleDepth')" @confirm="focusNextPointInput('sampleDepth')" /></view>
        <view class="form-field">
          <text>野外定名</text>
          <uk-select-input v-model="formData.fieldName" compact :fileds="{}" :select-list="layerNameOptions"
            :focus="focusedInput === 'fieldName'" confirm-type="next" :confirm-hold="true" :cursor-spacing="120"
            @focus="setFocusedInput('fieldName')" @confirm="focusNextPointInput('fieldName')" />
        </view>
        <view class="form-field">
          <text>岩石颜色</text>
          <uk-select-input v-model="formData.rockColor" compact :fileds="{}" :select-list="rockColorOptions"
            :focus="focusedInput === 'rockColor'" confirm-type="next" :confirm-hold="true" :cursor-spacing="120"
            @focus="setFocusedInput('rockColor')" @confirm="focusNextPointInput('rockColor')" />
        </view>
        <view class="form-field">
          <text>风化程度</text>
          <uk-select-input v-model="formData.weatheringDegree" compact :fileds="{}" :select-list="weatheringDegreeOptions"
            :focus="focusedInput === 'weatheringDegree'" confirm-type="next" :confirm-hold="true" :cursor-spacing="120"
            @focus="setFocusedInput('weatheringDegree')" @confirm="focusNextPointInput('weatheringDegree')" />
        </view>
        <view class="form-field"><text>试验类别</text><input v-model="formData.testType" placeholder="例如 规则"
          :focus="focusedInput === 'testType'" confirm-type="next" :confirm-hold="true" cursor-spacing="120"
          @focus="setFocusedInput('testType')" @confirm="focusNextPointInput('testType')" /></view>
        <view class="form-field"><text>试验状态</text><input v-model="formData.testState" placeholder="例如 天然"
          :focus="focusedInput === 'testState'" confirm-type="next" :confirm-hold="true" cursor-spacing="120"
          @focus="setFocusedInput('testState')" @confirm="focusNextPointInput('testState')" /></view>
      </view>
    </view>

    <view class="section-card">
      <view class="section-head">
        <text class="section-title">试件数据</text>
        <text class="active-label">当前：{{ activeIndex + 1 }}号</text>
      </view>
      <view class="point-grid">
        <view v-for="(point, index) in formData.points" :key="point.pointNo" class="point-tab"
              :class="{ active: index === activeIndex, complete: isRockPointComplete(point) }"
              @click="activeIndex = index">
          <text>{{ index + 1 }}</text>
          <uni-icons v-if="isRockPointComplete(point)" type="checkmarkempty" size="14"
                     :color="index === activeIndex ? '#ffffff' : '#16894a'" />
        </view>
      </view>

      <view class="point-editor">
        <view class="number-field">
          <text>加载点高度（mm）</text>
          <input v-model="currentPoint.loadingPointHeight" type="digit" placeholder="请输入"
            :focus="focusedInput === 'loadingPointHeight'" :confirm-type="pointConfirmType('loadingPointHeight')"
            :confirm-hold="pointConfirmType('loadingPointHeight') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput('loadingPointHeight')" @confirm="focusNextPointInput('loadingPointHeight')" />
        </view>
        <view class="number-field">
          <text>试样长（mm）</text>
          <input v-model="currentPoint.sampleLength" type="digit" placeholder="请输入"
            :focus="focusedInput === 'sampleLength'" :confirm-type="pointConfirmType('sampleLength')"
            :confirm-hold="pointConfirmType('sampleLength') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput('sampleLength')" @confirm="focusNextPointInput('sampleLength')" />
        </view>
        <view class="number-field">
          <text>试样宽（mm）</text>
          <input v-model="currentPoint.sampleWidth" type="digit" placeholder="请输入"
            :focus="focusedInput === 'sampleWidth'" :confirm-type="pointConfirmType('sampleWidth')"
            :confirm-hold="pointConfirmType('sampleWidth') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput('sampleWidth')" @confirm="focusNextPointInput('sampleWidth')" />
        </view>
        <view class="number-field">
          <text>破坏面高度（mm）</text>
          <input v-model="currentPoint.failureHeight" type="digit" placeholder="请输入"
            :focus="focusedInput === 'failureHeight'" :confirm-type="pointConfirmType('failureHeight')"
            :confirm-hold="pointConfirmType('failureHeight') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput('failureHeight')" @confirm="focusNextPointInput('failureHeight')" />
        </view>
        <view class="number-field">
          <text>破坏面宽度（mm）</text>
          <input v-model="currentPoint.failureWidth" type="digit" placeholder="请输入"
            :focus="focusedInput === 'failureWidth'" :confirm-type="pointConfirmType('failureWidth')"
            :confirm-hold="pointConfirmType('failureWidth') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput('failureWidth')" @confirm="focusNextPointInput('failureWidth')" />
        </view>
        <view class="number-field">
          <text>破坏荷载 P（kN）</text>
          <input v-model="currentPoint.failureLoad" type="digit" placeholder="请输入"
            :focus="focusedInput === 'failureLoad'" :confirm-type="pointConfirmType('failureLoad')"
            :confirm-hold="pointConfirmType('failureLoad') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput('failureLoad')" @confirm="focusNextPointInput('failureLoad')" />
        </view>
        <view class="number-field wide-number-field">
          <text>质量（g）</text>
          <input v-model="currentPoint.mass" type="digit" placeholder="请输入"
            :focus="focusedInput === 'mass'" :confirm-type="pointConfirmType('mass')"
            :confirm-hold="pointConfirmType('mass') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput('mass')" @confirm="focusNextPointInput('mass')" />
        </view>
        <view class="number-field wide-number-field">
          <text>各向异性指数 Ia(50)</text>
          <input v-model="currentPoint.anisotropyIndex" type="digit" placeholder="请输入"
            :focus="focusedInput === 'anisotropyIndex'" :confirm-type="pointConfirmType('anisotropyIndex')"
            :confirm-hold="pointConfirmType('anisotropyIndex') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput('anisotropyIndex')" @confirm="focusNextPointInput('anisotropyIndex')" />
        </view>
      </view>

      <view class="result-grid">
        <view><text>De（mm）</text><strong>{{ resultText(currentMetrics.de) }}</strong></view>
        <view><text>Is（MPa）</text><strong>{{ resultText(currentMetrics.uncorrectedStrength) }}</strong></view>
        <view><text>Is(50)（MPa）</text><strong>{{ resultText(currentMetrics.pointLoadIndex) }}</strong></view>
        <view><text>单轴抗压强度</text><strong>{{ resultText(currentMetrics.uniaxialStrength) }}</strong></view>
      </view>

      <view class="point-navigation">
        <button :disabled="activeIndex === 0" @click="activeIndex--">
          <uni-icons type="left" size="17" color="#59636e" />
          <text>上一试件</text>
        </button>
        <button :disabled="activeIndex === 8" @click="activeIndex++">
          <text>下一试件</text>
          <uni-icons type="right" size="17" color="#59636e" />
        </button>
      </view>
    </view>

    <view class="action-area">
      <button v-debounce class="primary-button" :loading="saving" :disabled="saving" @click="save">保存</button>
      <button v-if="formData.originalSampleNo" class="secondary-button" @click="exportCurrent">
        <uni-icons type="download" size="18" color="#F23F58" />
        <text>导出原始记录</text>
      </button>
      <button v-if="formData.originalSampleNo" class="danger-button" @click="remove">
        <uni-icons type="trash" size="18" color="#F23F58" />
        <text>删除记录</text>
      </button>
    </view>
  </scroll-view>

  <uni-popup ref="samplePopup" type="bottom" background-color="#fff">
    <view class="sample-popup">
      <view class="popup-head">
        <text class="popup-title">选择项目取样或记录</text>
        <view class="popup-close" @click="samplePopup.close()">
          <uni-icons type="closeempty" size="24" color="#6f7780" />
        </view>
      </view>
      <view class="popup-search">
        <uni-easyinput v-model="sampleKeyword" prefix-icon="search" placeholder="搜索试样、钻孔或岩性" />
      </view>
      <scroll-view scroll-y class="sample-list">
        <view v-if="!sampleLoading && filteredRecordedGroups.length === 0 && filteredSampleOptions.length === 0"
              class="popup-empty">暂无可选取样或记录</view>
        <template v-if="filteredRecordedGroups.length">
          <view class="option-section-title">已录入点荷载</view>
          <view v-for="record in filteredRecordedGroups" :key="'record-' + record.sampleNo"
                class="sample-option" @click="selectRecordedGroup(record)">
            <view class="option-head">
              <view class="option-title-row">
                <text>{{ record.sampleNo || '未填写试样编号' }}</text>
                <text class="option-source-tag">已录入</text>
              </view>
              <text>{{ record.drillHoleNo || '钻孔未填写' }}</text>
            </view>
            <view class="option-meta">
              <text>试件 {{ record.completedCount || 0 }}/9</text>
              <text>{{ depthText(record.sampleDepth) }}</text>
            </view>
            <text v-if="record.fieldName || record.rockColor || record.weatheringDegree" class="option-description">
              {{ [record.fieldName, record.rockColor, record.weatheringDegree].filter(Boolean).join(' / ') }}
            </text>
          </view>
        </template>
        <view v-if="filteredSampleOptions.length" class="option-section-title">系统项目取样</view>
        <view v-for="option in filteredSampleOptions" :key="option.samplingId" class="sample-option"
              @click="selectSample(option)">
          <view class="option-head">
            <text>{{ option.sampleNo || '未生成试样编号' }}</text>
            <text>{{ option.drillHoleNo || '未关联钻孔' }}</text>
          </view>
          <view class="option-meta">
            <text>野外编号 {{ option.samplingCode || '-' }}</text>
            <text>{{ depthText(option.sampleDepth) }}</text>
          </view>
          <text v-if="option.fieldName || option.rockColor || option.weatheringDegree" class="option-description">
            {{ [option.fieldName, option.rockColor, option.weatheringDegree].filter(Boolean).join(' / ') }}
          </text>
        </view>
        <uni-load-more v-if="sampleLoading" status="loading" />
      </scroll-view>
    </view>
  </uni-popup>
  <OriginalRecordExportPopup ref="exportPopup" />
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import store from '@/store'
import OriginalRecordExportPopup from './components/OriginalRecordExportPopup.vue'
import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue'
import { useNavBar } from '@/public/hook/useNavBar'
import { useDictSync } from '@/utils/dict'
import {
  deleteRockPointLoadGroup, getRockPointLoadGroup,
  listRockPointLoadGroups, listRockPointLoadSampleOptions, saveRockPointLoadGroup
} from '@/api/soiltest/rockPointLoad'
import { getRockPointLoadReportHeaderConfig } from '@/api/soiltest/reportHeaderConfig'
import {
  calculateRockPointLoad, createRockPointLoadPoints, formatRockPointValue, isRockPointComplete
} from '@/utils/rockPointLoad'

const BASIC_INPUT_KEYS = [
  'sampleNo', 'drillHoleNo', 'sampleDepth', 'fieldName', 'rockColor', 'weatheringDegree', 'testType', 'testState'
]
const POINT_INPUT_KEYS = [
  'loadingPointHeight', 'sampleLength', 'sampleWidth', 'failureHeight',
  'failureWidth', 'failureLoad', 'mass', 'anisotropyIndex'
]
const POINT_REUSE_KEYS = [...POINT_INPUT_KEYS, 'remark']
const rockPointLoadStandardOptions = [
  { value: 'GB_T_50266_2013', label: 'GB/T 50266-2013' },
  { value: 'JTG_E41_2005', label: 'JTG E41-2005' },
  { value: 'TB_10115_2014', label: 'TB 10115-2014' },
  { value: 'SL_T_264_2020', label: 'SL/T 264-2020' },
  { value: 'OTHER', label: '其它' }
]

const formData = ref(emptyForm())
const headerConfig = ref(emptyHeaderConfig())
const activeIndex = ref(0)
const focusedInput = ref('')
const saving = ref(false)
const exportPopup = ref(null)
const samplePopup = ref(null)
const sampleLoading = ref(false)
const sampleOptions = ref([])
const recordedGroups = ref([])
const sampleOptionsLoaded = ref(false)
const sampleKeyword = ref('')
const layerNameOptions = ref([])
const rockColorOptions = ref([])
const weatheringDegreeOptions = ref([])
const currentPoint = computed(() => formData.value.points[activeIndex.value])
const currentMetrics = computed(() => calculateRockPointLoad(currentPoint.value))
const completedCount = computed(() => formData.value.points.filter(isRockPointComplete).length)
const executionStandardIndex = computed(() => {
  const index = rockPointLoadStandardOptions.findIndex(
    item => item.value === headerConfig.value.executionStandard)
  return index < 0 ? 0 : index
})
const executionStandardLabel = computed(() =>
  rockPointLoadStandardOptions[executionStandardIndex.value].label)
const filteredSampleOptions = computed(() => {
  return sampleOptions.value.filter(matchesSampleKeyword)
})
const filteredRecordedGroups = computed(() => recordedGroups.value.filter(matchesSampleKeyword))

function matchesSampleKeyword(item) {
  const text = sampleKeyword.value.trim().toLowerCase()
  if (!text) return true
  return [item.sampleNo, item.samplingCode, item.drillHoleNo, item.sampleDepth,
    item.fieldName, item.rockColor, item.weatheringDegree]
    .some(value => String(value || '').toLowerCase().includes(text))
}

function setFocusedInput(key) {
  focusedInput.value = key
}

function pointConfirmType(key) {
  const isLastField = key === POINT_INPUT_KEYS[POINT_INPUT_KEYS.length - 1]
  return isLastField && activeIndex.value === 8 ? 'done' : 'next'
}

function focusNextPointInput(key) {
  const basicIndex = BASIC_INPUT_KEYS.indexOf(key)
  if (basicIndex >= 0) {
    const nextKey = BASIC_INPUT_KEYS[basicIndex + 1] || POINT_INPUT_KEYS[0]
    focusPointInput(nextKey)
    return
  }

  const pointIndex = POINT_INPUT_KEYS.indexOf(key)
  if (pointIndex < 0) return
  if (pointIndex < POINT_INPUT_KEYS.length - 1) {
    focusPointInput(POINT_INPUT_KEYS[pointIndex + 1])
    return
  }
  if (activeIndex.value < 8) {
    focusedInput.value = ''
    activeIndex.value += 1
    setTimeout(() => { focusedInput.value = POINT_INPUT_KEYS[0] }, 30)
    return
  }
  focusedInput.value = ''
  uni.hideKeyboard()
}

function focusPointInput(key) {
  focusedInput.value = ''
  setTimeout(() => { focusedInput.value = key }, 30)
}

onLoad(async options => {
  const tasks = [loadRockDictionaries(), loadHeaderConfig()]
  if (options.sampleNo) tasks.push(loadGroup(decodeURIComponent(options.sampleNo)))
  await Promise.all(tasks)
})

async function loadHeaderConfig() {
  const projectId = store.getters.projectId
  if (!projectId) return
  try {
    const res = await getRockPointLoadReportHeaderConfig(projectId)
    headerConfig.value = {
      ...(res.data || {}),
      executionStandard: res.data?.executionStandard || rockPointLoadStandardOptions[0].value,
      instrumentChecked: res.data?.instrumentChecked !== false
    }
  } catch (error) {
    console.warn('点荷载原始记录表头配置加载失败，使用默认值', error)
  }
}

function onExecutionStandardChange(event) {
  const option = rockPointLoadStandardOptions[Number(event.detail.value)]
  headerConfig.value.executionStandard = option?.value || rockPointLoadStandardOptions[0].value
}

async function loadRockDictionaries() {
  try {
    const dicts = await useDictSync('layer_name_yan', 'layer_color', 'weathering_degree')
    layerNameOptions.value = dicts.layer_name_yan || []
    rockColorOptions.value = dicts.layer_color || []
    weatheringDegreeOptions.value = dicts.weathering_degree || []
  } catch (error) {
    console.warn('点荷载岩性字典加载失败', error)
    uni.showToast({ title: '字典加载失败，可手动输入', icon: 'none' })
  }
}

async function loadGroup(sampleNo) {
  uni.showLoading({ title: '加载中...' })
  try {
    const res = await getRockPointLoadGroup(sampleNo)
    if (!res.data) {
      uni.showToast({ title: '记录不存在', icon: 'none' })
      return
    }
    formData.value = normalizeGroup(res.data)
    activeIndex.value = 0
    focusedInput.value = ''
  } finally {
    uni.hideLoading()
  }
}

async function openSampleOptions() {
  samplePopup.value.open()
  if (sampleOptionsLoaded.value || sampleLoading.value) return
  sampleLoading.value = true
  try {
    const [sampleRes, groupRes] = await Promise.all([
      listRockPointLoadSampleOptions({ pageNum: 1, pageSize: 99999 }),
      listRockPointLoadGroups({ pageNum: 1, pageSize: 99999 })
    ])
    sampleOptions.value = sampleRes.rows || []
    recordedGroups.value = groupRes.rows || []
    sampleOptionsLoaded.value = true
  } finally {
    sampleLoading.value = false
  }
}

async function selectRecordedGroup(record) {
  if (!await confirmBasicInfoOverwrite()) return

  const reusePoints = await confirmPointDataReuse()
  if (!reusePoints) {
    applySampleInfo(record)
    return
  }

  uni.showLoading({ title: '加载试件数据...' })
  let sourceGroup = null
  let loadFailed = false
  try {
    const res = await getRockPointLoadGroup(record.sampleNo)
    sourceGroup = res.data || null
  } catch (error) {
    loadFailed = true
    console.error('复用点荷载试件数据失败', error)
  } finally {
    uni.hideLoading()
  }
  if (!sourceGroup) {
    uni.showToast({ title: loadFailed ? '试件数据加载失败' : '源记录不存在', icon: 'none' })
    return
  }
  applySampleInfo(sourceGroup, copyPointInputData(sourceGroup.points), '已复用试件数据')
}

async function selectSample(option) {
  if (!await confirmBasicInfoOverwrite()) return
  applySampleInfo(option)
}

function confirmBasicInfoOverwrite() {
  if (!hasSampleInfo()) return Promise.resolve(true)
  return new Promise(resolve => {
    uni.showModal({
      title: '覆盖样品信息',
      content: '是否使用所选基础信息覆盖当前试样、钻孔、深度、定名、颜色和风化程度？',
      success: result => resolve(result.confirm),
      fail: () => resolve(false)
    })
  })
}

function confirmPointDataReuse() {
  const content = hasPointInputData()
    ? '是否同时复用该记录的9个试件数据？当前已录入的试件数据将被覆盖。'
    : '是否同时复用该记录的9个试件数据？'
  return new Promise(resolve => {
    uni.showModal({
      title: '复用试件数据',
      content,
      confirmText: '复用试件',
      cancelText: '仅基础',
      success: result => resolve(result.confirm),
      fail: () => resolve(false)
    })
  })
}

function copyPointInputData(points = []) {
  const pointMap = new Map(points.map(point => [Number(point.pointNo), point]))
  return Array.from({ length: 9 }, (_, index) => {
    const source = pointMap.get(index + 1) || {}
    const target = { pointNo: index + 1 }
    POINT_REUSE_KEYS.forEach(key => {
      target[key] = source[key] ?? ''
    })
    return target
  })
}

function applySampleInfo(option, points, toastTitle = '已带入') {
  formData.value.sampleNo = option.sampleNo || ''
  formData.value.drillHoleNo = option.drillHoleNo || ''
  formData.value.sampleDepth = option.sampleDepth || ''
  formData.value.fieldName = option.fieldName || ''
  formData.value.rockColor = option.rockColor || ''
  formData.value.weatheringDegree = option.weatheringDegree || ''
  if (points) {
    formData.value.points = createRockPointLoadPoints(points)
    activeIndex.value = 0
    focusedInput.value = ''
  }
  samplePopup.value.close()
  sampleKeyword.value = ''
  uni.showToast({ title: toastTitle, icon: 'success' })
}

async function save() {
  if (!String(formData.value.sampleNo || '').trim()) {
    uni.showToast({ title: '请输入试样编号', icon: 'none' })
    return
  }
  saving.value = true
  try {
    const payload = {
      ...formData.value,
      executionStandard: headerConfig.value.executionStandard,
      instrumentChecked: headerConfig.value.instrumentChecked,
      points: formData.value.points.map(point => ({
        ...point,
        ...calculateRockPointLoad(point)
      }))
    }
    const res = await saveRockPointLoadGroup(payload)
    formData.value = normalizeGroup(res.data)
    sampleOptionsLoaded.value = false
    uni.showToast({ title: '保存成功', icon: 'success' })
  } finally {
    saving.value = false
  }
}

function exportCurrent() {
  if (!formData.value.originalSampleNo) return
  exportPopup.value.open({
    sampleNo: formData.value.originalSampleNo,
    executionStandard: headerConfig.value.executionStandard,
    instrumentChecked: headerConfig.value.instrumentChecked
  })
}

function remove() {
  uni.showModal({
    title: '删除记录',
    content: '确定删除当前岩石点荷载记录吗？',
    success: async result => {
      if (!result.confirm) return
      await deleteRockPointLoadGroup(formData.value.originalSampleNo)
      uni.showToast({ title: '删除成功', icon: 'success' })
      setTimeout(() => uni.navigateBack(), 500)
    }
  })
}

function emptyForm() {
  return {
    originalSampleNo: '', entrustId: '', sampleNo: '', drillHoleNo: '', sampleDepth: '',
    fieldName: '', rockColor: '', weatheringDegree: '', testType: '规则', testState: '天然',
    points: createRockPointLoadPoints()
  }
}

function emptyHeaderConfig() {
  return {
    executionStandard: rockPointLoadStandardOptions[0].value,
    instrumentChecked: true
  }
}

function normalizeGroup(group) {
  return {
    ...emptyForm(),
    ...group,
    testType: group.testType || '规则',
    testState: group.testState || '天然',
    points: createRockPointLoadPoints(group.points || [])
  }
}

function hasSampleInfo() {
  return [formData.value.sampleNo, formData.value.drillHoleNo, formData.value.sampleDepth,
    formData.value.fieldName, formData.value.rockColor, formData.value.weatheringDegree]
    .some(value => String(value || '').trim())
}

function hasPointInputData() {
  return formData.value.points.some(point => POINT_REUSE_KEYS
    .some(key => String(point?.[key] ?? '').trim()))
}

function resultText(value) {
  return formatRockPointValue(value)
}

function depthText(value) {
  if (!value) return '深度未填写'
  return String(value).toLowerCase().endsWith('m') ? value : value + 'm'
}
</script>

<style scoped>
.page-scroll { height: calc(100vh - 44px); background: #f5f6f7; }
.section-band { padding: 24rpx 30rpx; background: #fff; display: flex; align-items: center; justify-content: space-between; }
.band-title, .band-subtitle { display: block; }
.band-title { color: #29323d; font-size: 31rpx; font-weight: 600; }
.band-subtitle { margin-top: 8rpx; color: #7b848e; font-size: 23rpx; }
.progress-text { min-width: 82rpx; color: #F23F58; font-size: 29rpx; font-weight: 600; text-align: right; }
.section-card { margin-top: 18rpx; padding: 26rpx 28rpx; background: #fff; }
.section-head { min-height: 54rpx; display: flex; align-items: center; justify-content: space-between; gap: 20rpx; }
.section-title { color: #29323d; font-size: 29rpx; font-weight: 600; }
.select-command { height: 54rpx; margin: 0; padding: 0 4rpx 0 12rpx; color: #F23F58; background: transparent; font-size: 23rpx; display: flex; align-items: center; gap: 6rpx; }
.select-command::after, .point-navigation button::after, .primary-button::after, .secondary-button::after, .danger-button::after { border: 0; }
.form-grid { margin-top: 14rpx; display: grid; grid-template-columns: 1fr 1fr; gap: 18rpx; }
.form-field { min-width: 0; }
.form-field text, .number-field text { display: block; margin-bottom: 9rpx; color: #69737e; font-size: 22rpx; }
.form-field input, .number-field input { box-sizing: border-box; width: 100%; height: 70rpx; padding: 0 18rpx; border: 1px solid #e2e5e8; border-radius: 4px; color: #29323d; background: #fff; font-size: 25rpx; }
.header-option-list { margin-top: 14rpx; }
.header-option-field { min-width: 0; }
.header-option-label { display: block; margin-bottom: 9rpx; color: #69737e; font-size: 22rpx; }
.header-option-control { box-sizing: border-box; width: 100%; height: 70rpx; padding: 0 18rpx; border: 1px solid #e2e5e8; border-radius: 4px; color: #29323d; background: #fff; font-size: 25rpx; display: flex; align-items: center; justify-content: space-between; }
.equipment-option { min-height: 88rpx; margin-top: 18rpx; padding-top: 18rpx; border-top: 1px solid #eef0f2; display: flex; align-items: center; justify-content: space-between; gap: 24rpx; }
.equipment-option > view { min-width: 0; }
.equipment-option .header-option-label { margin-bottom: 5rpx; }
.equipment-name { color: #29323d; font-size: 24rpx; overflow-wrap: anywhere; }
.active-label { color: #858d97; font-size: 22rpx; }
.point-grid { margin-top: 20rpx; display: grid; grid-template-columns: repeat(9, 1fr); gap: 8rpx; }
.point-tab { box-sizing: border-box; height: 58rpx; border: 1px solid #dfe3e7; border-radius: 4px; color: #68727d; background: #fff; font-size: 24rpx; display: flex; align-items: center; justify-content: center; gap: 1rpx; }
.point-tab.complete { color: #16894a; border-color: #9bd7b4; background: #eef9f2; }
.point-tab.active { color: #fff; border-color: #F23F58; background: #F23F58; }
.point-editor { margin-top: 24rpx; display: grid; grid-template-columns: repeat(6, minmax(0, 1fr)); gap: 16rpx; }
.point-editor .number-field { grid-column: span 2; }
.point-editor .wide-number-field { grid-column: span 3; }
.result-grid { margin-top: 22rpx; display: grid; grid-template-columns: 1fr 1fr; border-top: 1px solid #eef0f2; border-left: 1px solid #eef0f2; }
.result-grid view { min-width: 0; min-height: 94rpx; padding: 16rpx; border-right: 1px solid #eef0f2; border-bottom: 1px solid #eef0f2; display: flex; flex-direction: column; justify-content: center; }
.result-grid text { color: #858d97; font-size: 21rpx; }
.result-grid strong { margin-top: 7rpx; color: #29323d; font-size: 27rpx; font-weight: 600; overflow-wrap: anywhere; }
.point-navigation { margin-top: 20rpx; display: flex; justify-content: space-between; }
.point-navigation button { height: 58rpx; margin: 0; padding: 0 10rpx; color: #59636e; background: transparent; font-size: 23rpx; display: flex; align-items: center; gap: 5rpx; }
.point-navigation button[disabled] { opacity: .35; }
.action-area { padding: 24rpx 28rpx 50rpx; }
.action-area button { box-sizing: border-box; width: 100%; margin-left: 0; margin-right: 0; }
.primary-button { height: 82rpx; margin-top: 0; margin-bottom: 0; border-radius: 5px; color: #fff; background: #F23F58; font-size: 28rpx; }
.secondary-button, .danger-button { height: 72rpx; margin-top: 16rpx; border-radius: 5px; color: #F23F58; background: #fff; border: 1px solid #f1b9c1; font-size: 25rpx; display: flex; align-items: center; justify-content: center; gap: 8rpx; }
.danger-button { border-color: transparent; background: transparent; }
.sample-popup { height: 72vh; border-radius: 8px 8px 0 0; overflow: hidden; }
.popup-head { height: 92rpx; padding: 0 28rpx; border-bottom: 1px solid #edf0f2; display: flex; align-items: center; justify-content: space-between; }
.popup-title { color: #29323d; font-size: 29rpx; font-weight: 600; }
.popup-close { width: 56rpx; height: 56rpx; display: flex; align-items: center; justify-content: center; }
.popup-search { padding: 18rpx 24rpx; }
.sample-list { height: calc(72vh - 150rpx); }
.option-section-title { padding: 15rpx 28rpx 11rpx; color: #858d97; background: #f7f8f9; font-size: 21rpx; }
.sample-option { padding: 22rpx 28rpx; border-top: 1px solid #f0f1f2; }
.option-head, .option-meta { display: flex; align-items: center; justify-content: space-between; gap: 20rpx; }
.option-head { color: #29323d; font-size: 27rpx; font-weight: 600; }
.option-title-row { min-width: 0; display: flex; align-items: center; gap: 10rpx; }
.option-title-row > text:first-child { min-width: 0; overflow-wrap: anywhere; }
.option-source-tag { flex: 0 0 auto; padding: 3rpx 9rpx; border-radius: 3px; color: #16894a; background: #e7f7ed; font-size: 19rpx; font-weight: 400; }
.option-meta { margin-top: 9rpx; color: #78818b; font-size: 22rpx; }
.option-description { display: block; margin-top: 8rpx; color: #999fa6; font-size: 21rpx; }
.popup-empty { padding: 120rpx 30rpx; color: #989fa7; text-align: center; font-size: 25rpx; }
</style>
