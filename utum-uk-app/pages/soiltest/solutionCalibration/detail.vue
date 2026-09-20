<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()"
               title="标定记录录入" />

  <scroll-view scroll-y="true" class="scroll_y">
    <template v-if="record">
      <view class="list-card">
        <view class="list-view">
          <uni-forms :model="record" :label-width="100" style="width: 100%" border>
            <uni-forms-item required label="记录名称" name="recordName">
              <uni-easyinput v-model="record.recordName" :disabled="!editable || singleSolutionRecord"
                             placeholder="标定溶液名称" />
            </uni-forms-item>
            <uni-forms-item required label="标定日期" name="calibrationDate">
              <uni-datetime-picker v-model="record.calibrationDate" type="date" :disabled="!editable" />
            </uni-forms-item>
            <uni-forms-item label="备注" name="remark">
              <uni-easyinput v-model="record.remark" type="textarea" :disabled="!editable"
                             placeholder="请输入备注" />
            </uni-forms-item>
          </uni-forms>
        </view>
      </view>

      <view v-for="item in record.items" :key="item.id" class="list-card">
        <view class="list-view solution-view">
          <view class="solution-head">
            <view class="solution-identity">
              <text class="solution-name">{{ item.solutionName }}</text>
              <text class="solution-code">{{ item.solutionCode }}</text>
            </view>
            <view class="head-actions">
              <text class="average">平均值 {{ averageDisplay(item) }}</text>
            </view>
          </view>

          <view class="calibration-parameters">
            <view v-if="item.builtIn !== '1'" class="parameter-row">
              <text>标准溶液名称</text>
              <uni-easyinput v-model="item.solutionName" :disabled="!editable"
                             placeholder="请输入名称" @input="syncCustomName(item)" />
            </view>
            <view v-else class="fixed-parameter">
              <text>标准溶液名称</text><strong>{{ item.solutionName || '-' }}</strong>
            </view>
            <view class="parameter-row with-unit">
              <text>C标</text>
              <uni-easyinput v-model="item.nominalConcentration" type="digit" :disabled="!editable"
                             placeholder="请输入浓度" />
              <text class="unit">mol/L</text>
            </view>
            <view v-if="item.builtIn !== '1'" class="parameter-row">
              <text>基准溶液名称</text>
              <uni-easyinput v-model="item.referenceSolutionName" :disabled="!editable"
                             placeholder="请输入名称" />
            </view>
            <view v-else class="fixed-parameter">
              <text>基准溶液名称</text><strong>{{ item.referenceSolutionName || '-' }}</strong>
            </view>
            <view v-if="item.solutionCode !== 'NAOH' || item.referenceConcentrationOverridden === '1'"
                  class="parameter-row with-unit">
              <text>C基</text>
              <uni-easyinput v-model="item.referenceConcentration" type="digit" :disabled="!editable"
                             placeholder="请输入浓度" />
              <text class="unit">mol/L</text>
            </view>
            <view v-else class="fixed-parameter">
              <text>C基（自动）</text><strong>{{ referenceDisplay(item) }} mol/L</strong>
            </view>
            <view v-if="item.builtIn !== '1'" class="parameter-row">
              <text>计算系数</text>
              <uni-easyinput v-model="item.formulaFactor" type="digit" :disabled="!editable"
                             placeholder="请输入计算系数" />
            </view>
            <view v-else class="fixed-parameter">
              <text>计算系数</text><strong>{{ valueOrDash(item.formulaFactor) }}</strong>
            </view>
            <view class="parameter-row with-unit">
              <text>V基</text>
              <uni-easyinput v-model="item.referenceVolume" type="digit" :disabled="!editable"
                             placeholder="请输入体积" />
              <text class="unit">ml</text>
            </view>
          </view>

          <view v-if="item.solutionCode === 'NAOH'" class="override-row">
            <view>
              <text class="override-title">手工覆盖 C基</text>
              <text class="override-note">关闭时使用标定日期前最近的HCl结果</text>
            </view>
            <switch color="#F23F58" :checked="item.referenceConcentrationOverridden === '1'"
                    :disabled="!editable" @change="event => toggleOverride(item, event)" />
          </view>

          <view class="trial-table">
            <view class="trial-row trial-header">
              <text>平行样</text><text>V标 (ml)</text><text>计算结果 (mol/L)</text>
            </view>
            <view v-for="trial in item.trials" :key="trial.id" class="trial-row">
              <text>第 {{ trial.trialNo }} 次</text>
              <uni-easyinput v-model="trial.standardVolume" type="digit" :disabled="!editable"
                             placeholder="请输入" />
              <text class="trial-result">{{ trialResultDisplay(item, trial) }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="action-area">
        <button class="cancel-button" @click="exportRecord">
          <uni-icons type="download" size="18" color="#F23F58" />
          <text>导出记录</text>
        </button>
        <button v-if="editable" v-debounce class="primary-button" :loading="saving"
                @click="saveRecord()">保存</button>
        <button v-if="editable" v-debounce class="orange-button" :loading="completing"
                @click="finishRecord">完成标定</button>
        <button v-if="record.status === '1'" v-debounce class="orange-button" :loading="reopening"
                @click="reopenRecord">重新编辑</button>
        <button v-if="record.status === '1'" class="cancel-button" @click="voidRecord">作废记录</button>
        <button v-if="record.status === '2'" v-debounce class="orange-button" :loading="restoring"
                @click="restoreRecord">恢复有效并编辑</button>
        <button v-if="editable" class="cancel-button" @click="removeRecord">
          <uni-icons type="trash" size="18" color="#F23F58" />
          <text>删除记录</text>
        </button>
      </view>
    </template>

    <uni-load-more v-if="loading" status="loading" />
  </scroll-view>

</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useNavBar } from '@/public/hook/useNavBar'
import config from '@/config'
import {
  completeSolutionCalibration,
  deleteSolutionCalibration,
  exportSolutionCalibration,
  getSolutionCalibration,
  reopenSolutionCalibration,
  restoreSolutionCalibration,
  updateSolutionCalibration,
  voidSolutionCalibration
} from '@/api/soiltest/solutionCalibration'

const recordId = ref('')
const record = ref(null)
const loading = ref(false)
const saving = ref(false)
const completing = ref(false)
const reopening = ref(false)
const restoring = ref(false)
const editable = computed(() => record.value?.status === '0')
const singleSolutionRecord = computed(() => Number(record.value?.itemCount || 0) === 1)

onLoad(options => {
  recordId.value = options.id || ''
  loadDetail()
})

async function loadDetail() {
  loading.value = true
  try {
    const res = await getSolutionCalibration(recordId.value)
    record.value = normalizeRecord(res.data)
  } finally {
    loading.value = false
  }
}

function normalizeRecord(data) {
  const result = data || {}
  result.status = String(result.status ?? '0')
  result.items = (result.items || []).map(item => {
    item.referenceConcentrationOverridden = String(item.referenceConcentrationOverridden ?? '0')
    item.builtIn = String(item.builtIn ?? '0')
    item.trials = (item.trials || []).sort((a, b) => Number(a.trialNo) - Number(b.trialNo))
    return item
  })
  return result
}

function findHcl() {
  return record.value?.items?.find(item => item.solutionCode === 'HCL')
}

function referenceValue(item) {
  if (item.solutionCode === 'NAOH' && item.referenceConcentrationOverridden !== '1') {
    if ((record.value?.items || []).length > 1) return rawAverage(findHcl())
    return positiveNumber(item.referenceConcentrationAuto ?? item.referenceConcentration)
  }
  return positiveNumber(item.referenceConcentration)
}

function rawTrialResult(item, trial) {
  const standardVolume = positiveNumber(trial?.standardVolume)
  const referenceConcentration = referenceValue(item)
  const referenceVolume = positiveNumber(item.referenceVolume)
  const factor = positiveNumber(item.formulaFactor)
  if (!standardVolume || !referenceConcentration || !referenceVolume || !factor) return null
  return factor * referenceConcentration * referenceVolume / standardVolume
}

function rawAverage(item) {
  if (!item || !item.trials || item.trials.length !== 3) return null
  const values = item.trials.map(trial => rawTrialResult(item, trial))
  if (values.some(value => value === null)) return null
  return values.reduce((sum, value) => sum + value, 0) / 3
}

function significant(value) {
  if (value === null || value === undefined || !Number.isFinite(Number(value))) return '-'
  return Number(value).toPrecision(4)
}

function trialResultDisplay(item, trial) {
  return significant(rawTrialResult(item, trial))
}

function averageDisplay(item) {
  return significant(rawAverage(item))
}

function referenceDisplay(item) {
  const value = referenceValue(item)
  return value === null ? '-' : significant(value)
}

function positiveNumber(value) {
  const number = Number(value)
  return Number.isFinite(number) && number > 0 ? number : null
}

function valueOrDash(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function toggleOverride(item, event) {
  item.referenceConcentrationOverridden = event.detail.value ? '1' : '0'
  if (!event.detail.value) {
    item.referenceConcentration = (record.value?.items || []).length > 1
      ? rawAverage(findHcl())
      : item.referenceConcentrationAuto
  }
}

function syncCustomName(item) {
  if (singleSolutionRecord.value) record.value.recordName = item.solutionName
}

function preparePayload() {
  const payload = JSON.parse(JSON.stringify(record.value))
  const hcl = payload.items.find(item => item.solutionCode === 'HCL')
  const hclAverage = rawAverage(hcl)
  payload.items.forEach(item => {
    if (payload.items.length > 1 && item.solutionCode === 'NAOH'
        && item.referenceConcentrationOverridden !== '1') {
      item.referenceConcentration = hclAverage
    }
  })
  return payload
}

async function saveRecord(showToast = true) {
  if (!record.value.calibrationDate) {
    uni.showToast({ title: '请选择标定日期', icon: 'none' })
    return false
  }
  saving.value = true
  try {
    const res = await updateSolutionCalibration(preparePayload())
    record.value = normalizeRecord(res.data)
    if (showToast) uni.showToast({ title: '已保存', icon: 'success' })
    return true
  } finally {
    saving.value = false
  }
}

async function finishRecord() {
  if (!validateRecordConcentrations()) return
  if (!validateCustomItems()) return
  const complete = record.value.items.every(item => rawAverage(item) !== null)
  if (!complete) {
    uni.showToast({ title: '请完整录入每种溶液的3个平行样', icon: 'none' })
    return
  }
  completing.value = true
  try {
    const saved = await saveRecord(false)
    if (!saved) return
    const res = await completeSolutionCalibration(recordId.value)
    record.value = normalizeRecord(res.data)
    uni.showToast({ title: '标定已完成', icon: 'success' })
  } finally {
    completing.value = false
  }
}

function reopenRecord() {
  uni.showModal({
    title: '重新编辑', content: '记录将恢复为草稿，修改完成后需要再次完成标定。',
    success: async result => {
      if (!result.confirm) return
      reopening.value = true
      try {
        const res = await reopenSolutionCalibration(recordId.value)
        record.value = normalizeRecord(res.data)
        uni.showToast({ title: '已恢复编辑', icon: 'success' })
      } finally {
        reopening.value = false
      }
    }
  })
}

function restoreRecord() {
  uni.showModal({
    title: '恢复有效', content: '恢复后记录将变为草稿，并在当前页面继续编辑。',
    confirmText: '恢复并编辑',
    success: async result => {
      if (!result.confirm) return
      restoring.value = true
      try {
        const res = await restoreSolutionCalibration(recordId.value)
        record.value = normalizeRecord(res.data)
        uni.showToast({ title: '已恢复，可继续编辑', icon: 'success' })
      } finally {
        restoring.value = false
      }
    }
  })
}

function voidRecord() {
  uni.showModal({
    title: '作废记录', content: '作废后可恢复为草稿继续编辑，是否确认？',
    success: async result => {
      if (!result.confirm) return
      await voidSolutionCalibration(recordId.value)
      await loadDetail()
      uni.showToast({ title: '已作废', icon: 'none' })
    }
  })
}

function removeRecord() {
  uni.showModal({
    title: '删除记录', content: '确认删除当前标定记录？',
    success: async result => {
      if (!result.confirm) return
      await deleteSolutionCalibration(recordId.value)
      uni.showToast({ title: '已删除', icon: 'none' })
      setTimeout(() => uni.navigateBack(), 400)
    }
  })
}

function validateCustomItems() {
  for (const item of record.value.items.filter(candidate => candidate.builtIn !== '1')) {
    if (!item.solutionName?.trim() || !item.referenceSolutionName?.trim()) {
      uni.showToast({ title: '请完整填写自定义溶液名称', icon: 'none' })
      return false
    }
    if (!positiveNumber(item.formulaFactor)) {
      uni.showToast({ title: '计算系数必须大于0', icon: 'none' })
      return false
    }
  }
  return true
}

function validateRecordConcentrations() {
  for (const item of record.value.items) {
    if (!positiveNumber(item.nominalConcentration)) {
      uni.showToast({ title: `${item.solutionName || '标定溶液'}的C标必须大于0`, icon: 'none' })
      return false
    }
    if (!referenceValue(item)) {
      uni.showToast({ title: `${item.solutionName || '标定溶液'}的C基必须大于0`, icon: 'none' })
      return false
    }
    if (!positiveNumber(item.referenceVolume)) {
      uni.showToast({ title: `${item.solutionName || '标定溶液'}的V基必须大于0`, icon: 'none' })
      return false
    }
  }
  return true
}

async function exportRecord() {
  if (editable.value) {
    const saved = await saveRecord(false)
    if (!saved) return
  }
  uni.showLoading({ title: '正在生成...' })
  try {
    const res = await exportSolutionCalibration(recordId.value)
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
</script>

<style scoped>
.solution-view { align-items: stretch; }
.solution-head { display: flex; justify-content: space-between; align-items: center; gap: 16rpx; }
.solution-identity { min-width: 0; }
.solution-name { display: block; font-size: 30rpx; font-weight: 600; color: #222b36; }
.solution-code { display: block; margin-top: 4rpx; font-size: 20rpx; color: #9098a2; }
.head-actions { display: flex; align-items: center; gap: 12rpx; }
.average { color: #126c3a; font-size: 25rpx; font-weight: 600; }
.icon-button { flex: 0 0 64rpx; width: 64rpx; height: 64rpx; margin: 0; padding: 0; border-radius: 50%; background: #fff1f3; display: flex; align-items: center; justify-content: center; }
.icon-button::after { border: 0; }
.calibration-parameters { margin-top: 22rpx; border: 1px solid #c7e2e9; border-radius: 6rpx; overflow: hidden; }
.parameter-row { min-height: 82rpx; padding: 12rpx 16rpx; display: grid; grid-template-columns: 180rpx minmax(0, 1fr); gap: 12rpx; align-items: center; background: #edf8fa; border-top: 1px solid #d6ebf0; color: #50616b; font-size: 23rpx; }
.parameter-row:first-child { border-top: 0; }
.parameter-row.with-unit { grid-template-columns: 180rpx minmax(0, 1fr) auto; }
.parameter-row .unit { color: #7e8991; font-size: 21rpx; }
.fixed-parameter { min-height: 72rpx; padding: 0 16rpx; display: flex; align-items: center; justify-content: space-between; background: #f7f9fa; color: #69737d; font-size: 23rpx; }
.fixed-parameter strong { color: #37414d; font-weight: 500; }
.override-row { display: flex; align-items: center; justify-content: space-between; gap: 20rpx; padding: 22rpx 0; border-bottom: 1px solid #edf0f2; }
.override-title, .override-note { display: block; }
.override-title { font-size: 25rpx; color: #35404c; }
.override-note { margin-top: 4rpx; font-size: 21rpx; color: #9299a2; }
.trial-table { margin-top: 22rpx; border: 1px solid #e1e5e9; border-radius: 6rpx; overflow: hidden; }
.trial-row { min-height: 90rpx; display: grid; grid-template-columns: 120rpx minmax(0, 1fr) minmax(180rpx, .8fr); gap: 14rpx; align-items: center; padding: 12rpx 18rpx; border-top: 1px solid #edf0f2; font-size: 24rpx; color: #46515e; }
.trial-row:first-child { border-top: 0; }
.trial-header { min-height: 66rpx; background: #f5f7f9; color: #727b86; font-size: 22rpx; }
.trial-result { text-align: right; color: #126c3a; font-variant-numeric: tabular-nums; }
.action-area {
  padding: 18rpx 0 calc(30rpx + env(safe-area-inset-bottom));
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}
.action-area button {
  box-sizing: border-box;
  width: 640rpx;
  margin: 0 auto;
  gap: 8rpx;
}
</style>
