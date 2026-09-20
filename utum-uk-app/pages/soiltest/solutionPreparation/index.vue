<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()"
               title="溶液配制记录" right-icon="plusempty" @clickRight="openEdit('')" />

  <scroll-view scroll-y="true" class="scroll_y" refresher-enabled :refresher-triggered="refreshing"
               @refresherrefresh="refresh">
    <view class="list-card">
      <view class="list-view">
        <view class="date-query-row">
          <uni-datetime-picker class="full-click-date" v-model="query.startDate" type="date"
                               placeholder="开始日期" />
          <text>至</text>
          <uni-datetime-picker class="full-click-date" v-model="query.endDate" type="date"
                               placeholder="结束日期" />
        </view>
        <uni-easyinput class="name-query" v-model="query.solutionName" prefix-icon="search"
                       placeholder="请输入溶液名称" @confirm="loadRecords" />
        <view class="query-actions">
          <button size="mini" class="query-button" @click="loadRecords">
            <uni-icons type="search" size="16" color="#fff" /> 查询
          </button>
          <button size="mini" class="export-button" @click="exportRecords">
            <uni-icons type="download" size="16" color="#F23F58" /> 导出
          </button>
        </view>
      </view>
    </view>

    <view v-if="!loading && records.length === 0" class="no-data">暂无数据</view>

    <uni-list v-else>
      <uni-list-item v-for="record in records" :key="record.id" clickable showArrow
                     @click="openEdit(record.id)">
        <template #header>
          <view class="record-info">
            <view class="record-title-row">
              <text class="record-name">{{ record.solutionName }}</text>
              <text class="standard-tag" :class="record.standardized === '1' ? 'standard-yes' : 'standard-no'">
                {{ record.standardized === '1' ? '已标定' : '未标定' }}
              </text>
            </view>
            <view class="record-meta">
              <uni-icons type="calendar" size="14" color="#9299a2" />
              <text>{{ record.preparationDate || '-' }}</text>
              <text class="meta-divider">·</text>
              <uni-icons type="person" size="14" color="#9299a2" />
              <text>{{ record.operatorName || '-' }}</text>
            </view>
            <view class="concentration-row">
              <view class="concentration-item">
                <text class="field-label">配制浓度</text>
                <text class="field-value">
                  {{ concentrationText(record.preparedConcentration, record.concentrationUnit, true) }}
                </text>
              </view>
              <view class="concentration-item">
                <text class="field-label">标定浓度</text>
                <text class="field-value">
                  {{ concentrationText(record.standardizedConcentration, record.concentrationUnit) }}
                </text>
              </view>
            </view>
            <view v-if="record.remark" class="record-remark">{{ record.remark }}</view>
          </view>
        </template>
      </uni-list-item>
    </uni-list>

    <uni-load-more v-if="loading" status="loading" />
  </scroll-view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useNavBar } from '@/public/hook/useNavBar'
import config from '@/config'
import { exportSolutionPreparation, listSolutionPreparation } from '@/api/soiltest/solutionPreparation'

const records = ref([])
const loading = ref(false)
const refreshing = ref(false)
const query = ref({ startDate: '', endDate: '', solutionName: '', pageNum: 1, pageSize: 1000 })
const UNIT_NONE = 'NONE'

onShow(loadRecords)

async function loadRecords() {
  if (!validDateRange()) return
  loading.value = true
  try {
    const res = await listSolutionPreparation(query.value)
    records.value = (res.rows || []).map(item => ({
      ...item,
      concentrationUnit: item.concentrationUnit || 'MOL_L',
      standardized: String(item.standardized ?? '0')
    }))
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function refresh() {
  refreshing.value = true
  loadRecords()
}

function validDateRange() {
  if (query.value.startDate && query.value.endDate && query.value.startDate > query.value.endDate) {
    uni.showToast({ title: '开始日期不能晚于结束日期', icon: 'none' })
    refreshing.value = false
    return false
  }
  return true
}

function openEdit(id) {
  uni.navigateTo({ url: '/pages/soiltest/solutionPreparation/edit' + (id ? '?id=' + id : '') })
}

async function exportRecords() {
  if (!validDateRange()) return
  uni.showLoading({ title: '正在生成...' })
  try {
    const res = await exportSolutionPreparation({
      startDate: query.value.startDate || null,
      endDate: query.value.endDate || null,
      solutionName: query.value.solutionName || null
    })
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

function concentrationText(value, unit, prepared = false) {
  if (unit === UNIT_NONE) return prepared ? '——' : '-'
  if (value === null || value === undefined || value === '') return '-'
  return `${value} ${unit === 'G_L' ? 'g/L' : 'mol/L'}`
}
</script>

<style scoped>
.date-query-row {
  width: 100%;
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto minmax(0, 1fr);
  gap: 8px;
  align-items: center;
  color: #777;
  font-size: 13px;
}

.full-click-date {
  min-width: 0;
  width: 100%;
}

.full-click-date :deep(.uni-date-editor),
.full-click-date :deep(.uni-date-editor--x),
.full-click-date :deep(.uni-date-x) {
  width: 100%;
}

.full-click-date :deep(.uni-date__x-input) {
  pointer-events: none;
}

.name-query {
  margin-top: 10px;
}

.query-actions {
  width: 100%;
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.query-actions button {
  margin: 0;
  min-width: 82px;
  height: 34px;
  padding: 0 14px;
  border-radius: 5px;
  font-size: 13px;
  line-height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.query-actions button::after {
  border: 0;
}

.query-button {
  color: #fff;
  background: #F23F58;
  box-shadow: 0 2px 5px rgba(242, 63, 88, 0.18);
}

.export-button {
  color: #F23F58;
  background: #fff;
  border: 1px solid #f1b9c1;
}

.record-info {
  width: 570rpx;
  padding: 4rpx 0;
}

.record-title-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.record-name {
  min-width: 0;
  max-width: 430rpx;
  color: #29323d;
  font-size: 30rpx;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.standard-tag {
  flex: 0 0 auto;
  padding: 4rpx 12rpx;
  border-radius: 6rpx;
  font-size: 21rpx;
  white-space: nowrap;
}

.standard-yes { color: #159447; background: #e8f8ee; }
.standard-no { color: #888; background: #f0f0f0; }

.record-meta {
  margin-top: 12rpx;
  display: flex;
  align-items: center;
  gap: 6rpx;
  color: #7c8590;
  font-size: 23rpx;
}

.meta-divider {
  margin: 0 4rpx;
  color: #c0c5cb;
}

.concentration-row {
  margin-top: 14rpx;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14rpx;
}

.concentration-item {
  min-width: 0;
  padding: 12rpx 14rpx;
  display: flex;
  align-items: baseline;
  gap: 6rpx;
  background: #f7f8fa;
  border-radius: 6rpx;
}

.field-label {
  color: #858e99;
  font-size: 21rpx;
}

.field-value {
  min-width: 0;
  color: #34404c;
  font-size: 25rpx;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.record-remark {
  max-width: 560rpx;
  margin-top: 12rpx;
  color: #9299a2;
  font-size: 22rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.no-data {
  padding-top: 30px;
  text-align: center;
  color: #999;
  font-size: 16px;
}
</style>
