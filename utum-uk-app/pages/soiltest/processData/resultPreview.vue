<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()"
               :title="pageTitle" />

  <view class="mode-bar">
    <uni-segmented-control :current="currentMode" :values="modeOptions" style-type="button"
                           active-color="#F23F58" @clickItem="changeMode" />
  </view>

  <scroll-view scroll-y class="preview-scroll">
    <template v-if="currentMode === 0">
      <view v-if="loading" class="state-area">
        <uni-load-more status="loading" />
      </view>

      <view v-else-if="loadError" class="state-area">
        <uni-icons type="info" size="48" color="#c4c9cf" />
        <text class="state-title">成果数据加载失败</text>
        <button size="mini" class="retry-button" @click="loadPreviewData">
          <uni-icons type="refresh" size="15" color="#F23F58" />
          <text>重新加载</text>
        </button>
      </view>

      <template v-else-if="previewData">
        <view class="header-section">
          <view class="section-heading">样品信息</view>
          <view class="header-grid">
            <view v-for="field in previewData.headerFields || []" :key="field.label" class="header-field"
                  :class="{ wide: field.label === '工程名称' || field.label === '委托单位' }">
              <text class="field-label">{{ field.label }}</text>
              <text class="field-value">{{ field.value || '-' }}</text>
            </view>
          </view>
        </view>

        <view v-for="section in previewData.sections || []" :key="section.title" class="table-section">
          <view class="section-heading">{{ section.title }}</view>
          <scroll-view scroll-x class="table-scroll">
            <uni-table border stripe :min-width="tableMinWidth(section)">
              <uni-tr>
                <uni-th v-for="column in section.columns || []" :key="column" align="center">
                  {{ column }}
                </uni-th>
              </uni-tr>
              <uni-tr v-for="(row, rowIndex) in section.rows || []" :key="section.title + rowIndex"
                      :class="{ 'total-row': row.total }">
                <uni-td v-for="(value, valueIndex) in rowCells(section, row)" :key="valueIndex" align="center">
                  {{ value || '-' }}
                </uni-td>
              </uni-tr>
            </uni-table>
          </scroll-view>
        </view>
      </template>
    </template>

    <view v-else class="file-section">
      <uni-icons type="list" size="52" color="#aeb5bd" />
      <text class="file-title">{{ type === 'water' ? '水腐蚀性分析成果表' : '土中易溶盐分析成果表' }}</text>
      <button v-debounce class="open-file-button" :loading="previewingDocument"
              :disabled="previewingDocument || openingFile" @click="openInternalPreview">
        <uni-icons type="eye" size="18" color="#fff" />
        <text>重新打开预览</text>
      </button>
      <button v-debounce class="external-file-button" :loading="openingFile"
              :disabled="previewingDocument || openingFile" @click="openExternalFile">
        <uni-icons type="download" size="18" color="#F23F58" />
        <text>外部打开 Excel</text>
      </button>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import config from '@/config'
import { useNavBar } from '@/public/hook/useNavBar'
import {
  previewSoilSolubleSaltDocument,
  previewSoilSolubleSaltData, previewSoilSolubleSaltReport,
  previewWaterCorrosionDocument,
  previewWaterCorrosionData, previewWaterCorrosionReport
} from '@/api/soiltest/reportPreview'

const type = ref('water')
const sampleId = ref('')
const currentMode = ref(0)
const loading = ref(false)
const previewingDocument = ref(false)
const openingFile = ref(false)
const loadError = ref(false)
const previewData = ref(null)
const documentFiles = ref(null)
const modeOptions = ['成果数据', '文档预览']
const pageTitle = computed(() => type.value === 'water' ? '水腐蚀成果预览' : '土易溶盐成果预览')
const documentTitle = computed(() => type.value === 'water' ? '水腐蚀性分析成果表' : '土中易溶盐分析成果表')

onLoad(options => {
  type.value = options.type === 'salt' ? 'salt' : 'water'
  sampleId.value = options.sampleId ? decodeURIComponent(options.sampleId) : ''
  loadPreviewData()
})

function changeMode(event) {
  if (event.currentIndex === undefined) return
  currentMode.value = event.currentIndex
  if (currentMode.value === 0 && !previewData.value && !loading.value) {
    loadPreviewData()
  } else if (currentMode.value === 1) {
    openInternalPreview()
  }
}

async function loadPreviewData() {
  if (!sampleId.value) {
    loadError.value = true
    return
  }
  loading.value = true
  loadError.value = false
  try {
    const loader = type.value === 'water' ? previewWaterCorrosionData : previewSoilSolubleSaltData
    const res = await loader(sampleId.value)
    previewData.value = res.data || null
    loadError.value = !previewData.value
  } catch (error) {
    loadError.value = true
  } finally {
    loading.value = false
  }
}

function rowCells(section, row) {
  const values = Array.isArray(row.values) ? row.values : []
  return section.columns?.[0] === '类别'
    ? [row.group || '', row.label || '', ...values]
    : [row.label || '', ...values]
}

function tableMinWidth(section) {
  return Math.max(680, (section.columns?.length || 1) * 170)
}

async function openInternalPreview() {
  if (!sampleId.value || previewingDocument.value || openingFile.value) return
  previewingDocument.value = true
  uni.showLoading({ title: '正在生成...' })
  try {
    if (!documentFiles.value?.pdfPath) {
      const generator = type.value === 'water'
        ? previewWaterCorrosionDocument
        : previewSoilSolubleSaltDocument
      const res = await generator(sampleId.value)
      documentFiles.value = res.data || null
    }
    if (!documentFiles.value?.pdfPath) {
      uni.showToast({ title: 'PDF预览生成失败', icon: 'none' })
      return
    }
    const pdfUrl = resolveFileUrl(documentFiles.value.pdfPath)
    uni.navigateTo({
      url: `/pages/common/pdfViewer/index?url=${encodeURIComponent(pdfUrl)}&title=${encodeURIComponent(documentTitle.value)}`
    })
  } finally {
    uni.hideLoading()
    previewingDocument.value = false
  }
}

async function openExternalFile() {
  if (!sampleId.value || openingFile.value || previewingDocument.value) return
  openingFile.value = true
  uni.showLoading({ title: '正在生成...' })
  try {
    let excelPath = documentFiles.value?.excelPath
    if (!excelPath) {
      const generator = type.value === 'water' ? previewWaterCorrosionReport : previewSoilSolubleSaltReport
      const res = await generator(sampleId.value)
      excelPath = res.data
    }
    if (!excelPath) {
      uni.showToast({ title: '成果表生成失败', icon: 'none' })
      return
    }
    await openDocument(excelPath)
  } finally {
    uni.hideLoading()
    openingFile.value = false
  }
}

function resolveFileUrl(path) {
  return path?.startsWith('http') ? path : config.fileUrl + path
}

function openDocument(path) {
  const url = resolveFileUrl(path)
  // #ifdef H5
  window.open(url, '_blank')
  return Promise.resolve()
  // #endif
  // #ifndef H5
  return new Promise(resolve => {
    uni.downloadFile({
      url,
      success: result => {
        if (result.statusCode !== 200) {
          uni.showToast({ title: '下载失败', icon: 'none' })
          resolve()
          return
        }
        uni.openDocument({
          filePath: result.tempFilePath,
          fileType: 'xls',
          showMenu: true,
          fail: () => uni.showToast({ title: '无法打开成果表', icon: 'none' }),
          complete: resolve
        })
      },
      fail: () => {
        uni.showToast({ title: '下载失败', icon: 'none' })
        resolve()
      }
    })
  })
  // #endif
}
</script>

<style scoped>
.mode-bar { box-sizing: border-box; height: 106rpx; padding: 18rpx 24rpx; background: #fff; border-bottom: 1px solid #eceff2; }
.preview-scroll { height: calc(100vh - var(--status-bar-height) - 44px - 106rpx); background: #f7f7f7; }
.state-area { min-height: 620rpx; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.state-title { margin-top: 22rpx; color: #626c76; font-size: 27rpx; }
.retry-button { height: 66rpx; margin: 34rpx 0 0; padding: 0 24rpx; border: 1px solid #f1b9c1; border-radius: 5px; color: #F23F58; background: #fff; font-size: 24rpx; line-height: 64rpx; display: flex; align-items: center; gap: 8rpx; }
.retry-button::after, .open-file-button::after, .external-file-button::after { border: 0; }
.header-section, .table-section { margin-top: 16rpx; padding: 24rpx; background: #fff; border-top: 1px solid #edf0f2; border-bottom: 1px solid #edf0f2; }
.section-heading { margin-bottom: 20rpx; color: #303a44; font-size: 28rpx; font-weight: 600; }
.header-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 22rpx 24rpx; }
.header-field { min-width: 0; }
.header-field.wide { grid-column: 1 / -1; }
.field-label { display: block; color: #8a929b; font-size: 21rpx; }
.field-value { display: block; margin-top: 7rpx; color: #34404b; font-size: 25rpx; overflow-wrap: anywhere; }
.table-scroll { width: 100%; }
.total-row { font-weight: 600; background: #f5f7f8; }
.file-section { min-height: 680rpx; padding: 110rpx 36rpx 80rpx; box-sizing: border-box; display: flex; flex-direction: column; align-items: center; }
.file-title { margin-top: 24rpx; color: #4a5560; font-size: 29rpx; font-weight: 500; }
.open-file-button { width: 430rpx; height: 76rpx; margin: 48rpx 0 0; border-radius: 5px; background: #F23F58; color: #fff; font-size: 26rpx; line-height: 76rpx; display: flex; align-items: center; justify-content: center; gap: 10rpx; }
.external-file-button { width: 430rpx; height: 76rpx; margin: 22rpx 0 0; border: 1px solid #F23F58; border-radius: 5px; background: #fff; color: #F23F58; font-size: 26rpx; line-height: 74rpx; display: flex; align-items: center; justify-content: center; gap: 10rpx; }
</style>
