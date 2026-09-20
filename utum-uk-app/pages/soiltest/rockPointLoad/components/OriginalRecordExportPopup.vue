<template>
  <uni-popup ref="popup" type="bottom" background-color="#fff" :is-mask-click="!busy">
    <view class="export-popup">
      <view class="popup-head">
        <text class="popup-title">导出原始记录</text>
        <button class="close-button" :disabled="busy" @click="close">
          <uni-icons type="closeempty" size="24" color="#6f7780" />
        </button>
      </view>
      <text class="export-target">{{ exportContext.sampleNo || '当前项目全部记录' }}</text>
      <view class="option-row">
        <text class="option-label">导出格式</text>
        <view class="format-control" :class="{ disabled: busy }">
          <uni-segmented-control :current="format === 'pdf' ? 1 : 0" :values="['Excel', 'PDF']"
                                 active-color="#F23F58" @clickItem="changeFormat" />
        </view>
      </view>
      <view class="option-row">
        <text class="option-label">导出风化程度列</text>
        <switch color="#F23F58" :checked="includeWeatheringDegree" :disabled="busy"
                @change="changeWeathering" />
      </view>
      <view v-if="exportedPath" class="export-result">
        <view class="result-state">
          <uni-icons type="checkmarkempty" size="18" color="#16894a" />
          <text>{{ exportedFormat === 'pdf' ? 'PDF' : 'Excel' }} 已生成</text>
        </view>
        <view class="result-actions">
          <button class="export-action export-action--secondary" :disabled="busy" @click="openResult(false)">
            <uni-icons type="eye" size="18" color="#F23F58" />
            <text>{{ exportedFormat === 'pdf' ? '内置预览' : '打开文件' }}</text>
          </button>
          <button v-if="exportedFormat === 'pdf'" class="export-action export-action--secondary" :disabled="busy"
                  @click="openResult(true)">
            <uni-icons type="redo" size="18" color="#F23F58" />
            <text>外部打开</text>
          </button>
        </view>
      </view>
      <view class="footer-actions">
        <button class="export-action export-action--cancel" :disabled="busy" @click="close">取消</button>
        <button class="export-action export-action--primary" :loading="exporting" :disabled="busy" @click="confirmExport">
          <uni-icons v-if="!exporting" type="download" size="18" color="#fff" />
          <text>{{ exporting ? `正在生成 ${format === 'pdf' ? 'PDF' : 'Excel'}...` : '导出' }}</text>
        </button>
      </view>
    </view>
  </uni-popup>
</template>

<script setup>
import { computed, onUnmounted, ref } from 'vue'
import config from '@/config'
import { exportRockPointLoadGroup, exportRockPointLoadProject } from '@/api/soiltest/rockPointLoad'

const popup = ref(null)
const format = ref('excel')
const includeWeatheringDegree = ref(false)
const exportContext = ref({})
const exporting = ref(false)
const opening = ref(false)
const busy = computed(() => exporting.value || opening.value)
const exportedPath = ref('')
const exportedFormat = ref('excel')
let disposed = false

onUnmounted(() => { disposed = true })

function open(context = {}) {
  if (busy.value) return
  exportContext.value = { ...context }
  format.value = 'excel'
  includeWeatheringDegree.value = false
  exportedPath.value = ''
  popup.value.open()
}

function close() {
  if (!busy.value) popup.value.close()
}

function changeFormat(event) {
  if (busy.value) return
  format.value = event.currentIndex === 1 ? 'pdf' : 'excel'
  exportedPath.value = ''
}

function changeWeathering(event) {
  if (busy.value) return
  includeWeatheringDegree.value = event.detail.value
  exportedPath.value = ''
}

async function confirmExport() {
  if (busy.value) return
  exporting.value = true
  exportedPath.value = ''
  try {
    const { sampleNo, ...headerOptions } = exportContext.value
    const options = { ...headerOptions, format: format.value, includeWeatheringDegree: includeWeatheringDegree.value }
    const res = sampleNo
      ? await exportRockPointLoadGroup(sampleNo, options)
      : await exportRockPointLoadProject(options)
    if (disposed) return
    if (!res.data || res.code !== 200) throw new Error(res.msg || '未返回导出文件')
    exportedPath.value = res.data
    exportedFormat.value = options.format
  } catch (error) {
    console.error('导出岩石点荷载原始记录失败:', error)
    if (!disposed && error instanceof Error) {
      uni.showToast({ title: error.message || '导出失败，请重试', icon: 'none' })
    }
  } finally {
    exporting.value = false
  }
  if (!disposed && exportedPath.value) await openResult(false)
}

async function openResult(external) {
  if (busy.value || !exportedPath.value) return
  opening.value = true
  const path = exportedPath.value
  const url = /^https?:\/\//i.test(path) ? path : config.fileUrl + path
  try {
    if (exportedFormat.value === 'pdf' && !external) {
      await new Promise((resolve, reject) => uni.navigateTo({
        url: `/pages/common/pdfViewer/index?url=${encodeURIComponent(url)}&title=${encodeURIComponent('岩石点荷载原始记录表')}`,
        success: resolve,
        fail: reject
      }))
      return
    }
    // #ifdef APP-PLUS
    uni.showLoading({ title: '正在下载...', mask: true })
    let result
    try {
      result = await new Promise((resolve, reject) => uni.downloadFile({ url, success: resolve, fail: reject }))
      if (result.statusCode !== 200 || !result.tempFilePath) throw new Error('文件下载失败，请重试')
    } finally {
      uni.hideLoading()
    }
    if (disposed) return
    await new Promise((resolve, reject) => uni.openDocument({
      filePath: result.tempFilePath,
      fileType: exportedFormat.value === 'pdf' ? 'pdf' : 'xls',
      showMenu: true,
      success: resolve,
      fail: reject
    }))
    // #endif
    // #ifdef H5
    const fileWindow = window.open(url, '_blank')
    if (fileWindow) {
      fileWindow.opener = null
    } else {
      uni.showToast({ title: '文件已生成，请点击打开文件', icon: 'none' })
    }
    // #endif
  } catch (error) {
    console.error('打开岩石点荷载原始记录失败:', error)
    if (!disposed) uni.showToast({ title: error?.message || '打开失败，请重试或使用外部打开', icon: 'none' })
  } finally {
    opening.value = false
  }
}

defineExpose({ open })
</script>

<style scoped>
.export-popup { box-sizing: border-box; max-height: 80vh; overflow-y: auto; padding: 24rpx; color: #29323d; }
.popup-head { display: flex; align-items: center; justify-content: space-between; gap: 16rpx; }
.popup-title { font-size: 32rpx; font-weight: 600; }
.close-button { display: flex; align-items: center; justify-content: center; flex: 0 0 64rpx; height: 64rpx; margin: 0; padding: 0; background: transparent; }
.close-button::after, .export-action::after { border: 0; }
.export-target { display: block; padding: 8rpx 0 20rpx; color: #858d97; font-size: 24rpx; overflow-wrap: anywhere; }
.option-row { display: flex; align-items: center; justify-content: space-between; gap: 24rpx; min-height: 96rpx; border-top: 1px solid #f0f1f2; }
.option-label { font-size: 28rpx; }
.format-control { width: 280rpx; flex-shrink: 0; }
.format-control.disabled { opacity: 0.6; pointer-events: none; }
.export-result { padding-top: 20rpx; border-top: 1px solid #f0f1f2; }
.result-state { display: flex; align-items: center; gap: 8rpx; color: #16894a; font-size: 26rpx; }
.footer-actions, .result-actions { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 20rpx; width: 100%; min-width: 0; margin-top: 24rpx; }
.export-action { box-sizing: border-box; display: flex; align-items: center; justify-content: center; gap: 8rpx; width: 100%; min-width: 0; max-width: 100%; height: 88rpx; line-height: 1.2; margin: 0; padding: 12rpx 8rpx; border-radius: 5px; border: 0; box-shadow: none; font-size: 28rpx; font-weight: 500; text-align: center; }
.export-action text { min-width: 0; white-space: normal; }
.export-action--primary { color: #fff; background: #F23F58; }
.export-action--cancel { color: #59636e; background: #f3f5f6; }
.export-action--secondary { color: #F23F58; background: #fff; border: 1px solid #f1b9c1; }
.export-action[disabled] { opacity: 0.6; }
</style>
