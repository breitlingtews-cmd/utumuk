<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()" title="待转正式临时取样" />

  <scroll-view scroll-y class="scroll_y" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="refresh">
    <view class="summary-card">
      <view>
        <text class="summary-title">待转正式</text>
        <text class="summary-desc">请补全钻孔、正式编号、深度和取样日期后转为正式取样</text>
      </view>
      <text class="summary-count">{{ filteredRows.length }}</text>
    </view>

    <view class="filter-card">
      <uni-easyinput v-model="keyword" prefix-icon="search" placeholder="搜索临时编号、钻孔或正式编号" />
      <view class="source-tabs">
        <button class="source-tab" :class="{ active: sourceFilter === '' }" @click="sourceFilter = ''">全部</button>
        <button class="source-tab" :class="{ active: sourceFilter === 'WATER_CORROSION' }" @click="sourceFilter = 'WATER_CORROSION'">水腐蚀</button>
        <button class="source-tab" :class="{ active: sourceFilter === 'SOIL_SOLUBLE_SALT' }" @click="sourceFilter = 'SOIL_SOLUBLE_SALT'">土易溶盐</button>
      </view>
    </view>

    <uni-load-more v-if="loading" class="loading-state" status="loading" />
    <view v-else-if="filteredRows.length === 0" class="empty-state">
      <uni-icons type="flag" size="54" color="#c5cad0" />
      <text class="empty-title">暂无待转正式临时取样</text>
      <text class="empty-description">有新的临时取样后，会在这里集中提醒项目人员补全转正式。</text>
    </view>

    <uni-list v-else>
      <uni-list-item v-for="item in filteredRows" :key="item.id" clickable showArrow @click="openConvert(item)">
        <template #header>
          <view class="temporary-item">
            <view class="item-title-row">
              <text class="temporary-code">{{ item.temporaryCode || '-' }}</text>
              <text class="type-tag">{{ item.samplingType || '-' }}</text>
              <text class="source-tag">{{ sourceText(item.sourceBusinessType) }}</text>
            </view>
            <view class="item-meta">
              <text>{{ item.boreholeCode || item.boreholeHint || '未明确钻孔' }}</text>
              <text class="divider">·</text>
              <text>{{ depthText(item) }}</text>
            </view>
            <view class="item-meta" v-if="item.samplingCode || item.samplingTime">
              <text v-if="item.samplingCode">正式编号：{{ item.samplingCode }}</text>
              <text v-if="item.samplingCode && item.samplingTime" class="divider">·</text>
              <text v-if="item.samplingTime">取样日期：{{ formatDate(item.samplingTime) }}</text>
            </view>
            <view class="item-footer">
              <text class="process-tag" :class="item.hasProcessData ? 'recorded' : 'unrecorded'">
                {{ item.hasProcessData ? '已录入过程数据' : '未录入过程数据' }}
              </text>
              <view class="item-actions">
                <text
                  class="delete-link"
                  :class="{ disabled: item.hasProcessData }"
                  @click.stop="handleDelete(item)"
                >删除</text>
                <text class="convert-link">补全并转正式</text>
              </view>
            </view>
          </view>
        </template>
      </uni-list-item>
    </uni-list>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import store from '@/store'
import { useNavBar } from '@/public/hook/useNavBar'
import { deleteTemporarySampling, listTemporarySampling } from '@/api/soiltest/temporarySampling'

const rows = ref([])
const loading = ref(false)
const refreshing = ref(false)
const keyword = ref('')
const sourceFilter = ref('')
const boreholeId = ref('')

const filteredRows = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  return rows.value.filter(item => {
    if (sourceFilter.value && item.sourceBusinessType !== sourceFilter.value) return false
    if (boreholeId.value && item.boreholeId !== boreholeId.value) return false
    if (!text) return true
    return [item.temporaryCode, item.samplingCode, item.boreholeCode, item.boreholeHint, item.stratumName]
      .some(value => String(value || '').toLowerCase().includes(text))
  })
})

onLoad(options => {
  boreholeId.value = options?.boreholeId ? decodeURIComponent(options.boreholeId) : ''
})

onShow(() => {
  loadRows()
})

async function loadRows() {
  const projectId = store.getters.projectId
  if (!projectId) {
    uni.showToast({ title: '请先选择项目', icon: 'none' })
    return
  }
  loading.value = true
  try {
    const res = await listTemporarySampling({ projectId, status: 'PENDING', pageNum: 1, pageSize: 99999 })
    rows.value = res.rows || []
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function refresh() {
  refreshing.value = true
  loadRows()
}

function openConvert(item) {
  if (!item?.id) return
  uni.navigateTo({
    url: `/pages/borehole/sampling/samplingAdd/index?temporaryId=${encodeURIComponent(item.id)}&backDelta=1`
  })
}

function handleDelete(item) {
  if (item?.hasProcessData) {
    uni.showToast({ title: '请先删除该样品的过程数据', icon: 'none' })
    return
  }
  uni.showModal({
    title: '删除临时取样',
    content: `确认删除“${item.temporaryCode || '未命名临时取样'}”吗？删除后不可恢复。`,
    confirmText: '删除',
    confirmColor: '#F23F58',
    success: async ({ confirm }) => {
      if (!confirm) return
      try {
        await deleteTemporarySampling(item.id, item.version)
        uni.showToast({ title: '删除成功', icon: 'success' })
        await loadRows()
      } catch (error) {
        // 请求层统一展示后端返回的具体原因。
      }
    }
  })
}

function sourceText(value) {
  if (value === 'WATER_CORROSION') return '水腐蚀'
  if (value === 'SOIL_SOLUBLE_SALT') return '土易溶盐'
  return '临时取样'
}

function depthText(item) {
  if (item.topDepth !== null && item.topDepth !== undefined && item.bottomDepth !== null && item.bottomDepth !== undefined) {
    return `${item.topDepth}-${item.bottomDepth}m`
  }
  if (item.topDepth !== null && item.topDepth !== undefined) return `${item.topDepth}m`
  return '深度待补全'
}

function formatDate(value) {
  return value ? String(value).slice(0, 10) : ''
}
</script>

<style scoped>
.summary-card {
  margin: 24rpx 24rpx 16rpx;
  padding: 28rpx;
  border-radius: 12rpx;
  background: linear-gradient(135deg, #fff7f8, #ffffff);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.summary-title {
  display: block;
  color: #27313c;
  font-size: 32rpx;
  font-weight: 600;
}

.summary-desc {
  display: block;
  margin-top: 10rpx;
  color: #7d8690;
  font-size: 23rpx;
  line-height: 34rpx;
}

.summary-count {
  min-width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: #F23F58;
  color: #fff;
  font-size: 34rpx;
  font-weight: 600;
  line-height: 72rpx;
  text-align: center;
}

.filter-card {
  margin: 0 24rpx 16rpx;
  padding: 22rpx;
  border-radius: 12rpx;
  background: #fff;
}

.source-tabs {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 12rpx;
  margin-top: 18rpx;
}

.source-tab {
  height: 62rpx;
  margin: 0;
  border: 1px solid #d8dde3;
  border-radius: 6rpx;
  background: #fff;
  color: #59636e;
  font-size: 24rpx;
  line-height: 60rpx;
}

.source-tab::after { border: 0; }
.source-tab.active {
  border-color: #F23F58;
  background: #F23F58;
  color: #fff;
}

.loading-state { padding-top: 80rpx; }
.empty-state {
  min-height: 650rpx;
  padding: 120rpx 48rpx 80rpx;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #8a929b;
}

.empty-title {
  margin-top: 24rpx;
  color: #535d68;
  font-size: 30rpx;
  font-weight: 500;
}

.empty-description {
  margin-top: 14rpx;
  color: #969da5;
  font-size: 24rpx;
  line-height: 38rpx;
  text-align: center;
}

.temporary-item {
  width: 630rpx;
  padding: 8rpx 0;
}

.item-title-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.temporary-code {
  min-width: 0;
  color: #29323d;
  font-size: 30rpx;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.type-tag,
.source-tag,
.process-tag {
  flex: 0 0 auto;
  padding: 4rpx 12rpx;
  border-radius: 5rpx;
  font-size: 21rpx;
}

.type-tag { color: #a76000; background: #fff1d8; }
.source-tag { color: #245cad; background: #eaf2ff; }
.item-meta {
  margin-top: 12rpx;
  display: flex;
  align-items: center;
  color: #6f7883;
  font-size: 24rpx;
  flex-wrap: wrap;
}

.divider { margin: 0 10rpx; color: #c0c4c8; }
.item-footer {
  margin-top: 14rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.recorded { color: #16894a; background: #e7f7ed; }
.unrecorded { color: #8b929a; background: #f0f1f2; }
.item-actions { display: flex; align-items: center; gap: 28rpx; }
.delete-link { color: #d9363e; font-size: 24rpx; }
.delete-link.disabled { color: #b8bdc3; }
.convert-link { color: #F23F58; font-size: 24rpx; }
</style>
