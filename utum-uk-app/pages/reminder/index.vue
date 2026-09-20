<template>
  <view class="page">
    <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()" title="业务提醒" />

    <scroll-view scroll-y class="content" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="refresh">
      <view class="summary">
        <view class="summary-icon">
          <uni-icons type="notification-filled" size="27" color="#F23F58" />
        </view>
        <view class="summary-text">
          <text class="summary-title">待处理提醒</text>
          <text class="summary-description">{{ totalCount > 0 ? `共有 ${totalCount} 条业务提醒` : '当前没有待处理提醒' }}</text>
        </view>
        <text v-if="totalCount > 0" class="summary-count">{{ countText(totalCount) }}</text>
      </view>

      <uni-load-more v-if="loading" class="loading-state" status="loading" />
      <view v-else-if="activeReminders.length === 0" class="empty-state">
        <uni-icons type="notification" size="54" color="#c5cad0" />
        <text class="empty-title">暂无业务提醒</text>
        <text class="empty-description">新的待处理事项会显示在这里</text>
      </view>

      <view v-else class="reminder-list">
        <view v-for="item in activeReminders" :key="item.type" class="reminder-item" @click="openReminder(item)">
          <view class="item-icon">
            <uni-icons :type="item.icon" size="24" color="#F23F58" />
          </view>
          <view class="item-content">
            <view class="item-title-row">
              <text class="item-title">{{ item.title }}</text>
              <text class="business-tag">{{ item.businessLabel }}</text>
            </view>
            <text class="item-description">{{ item.description }}</text>
          </view>
          <view class="item-action">
            <text class="item-count">{{ countText(item.count) }}</text>
            <uni-icons type="right" size="17" color="#a8afb7" />
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import store from '@/store'
import { useNavBar } from '@/public/hook/useNavBar'
import { loadBusinessReminders } from '@/utils/businessReminder'

const reminders = ref([])
const loading = ref(false)
const refreshing = ref(false)

const activeReminders = computed(() => reminders.value.filter(item => item.count > 0))
const totalCount = computed(() => activeReminders.value.reduce((total, item) => total + item.count, 0))

onShow(loadReminders)

async function loadReminders() {
  const projectId = store.getters.projectId || store.state.project.projectId
  if (store.state.settings.offline) {
    reminders.value = []
    refreshing.value = false
    uni.showToast({ title: '离线模式下无法加载业务提醒', icon: 'none' })
    return
  }
  loading.value = true
  try {
    const result = await loadBusinessReminders(projectId)
    reminders.value = store.state.settings.offline ? [] : result
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function refresh() {
  refreshing.value = true
  loadReminders()
}

function openReminder(item) {
  if (!item?.url) return
  uni.navigateTo({ url: item.url })
}

function countText(count) {
  return count > 99 ? '99+' : String(count)
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f5f6f8;
}

.content {
  height: calc(100vh - 44px - var(--status-bar-height));
}

.summary {
  min-height: 126rpx;
  padding: 24rpx 28rpx;
  background: #fff;
  display: flex;
  align-items: center;
  box-sizing: border-box;
}

.summary-icon,
.item-icon {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff0f2;
}

.summary-icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
}

.summary-text {
  min-width: 0;
  margin-left: 20rpx;
  display: flex;
  flex: 1;
  flex-direction: column;
}

.summary-title {
  color: #27313c;
  font-size: 30rpx;
  font-weight: 600;
}

.summary-description {
  margin-top: 8rpx;
  color: #858d96;
  font-size: 23rpx;
}

.summary-count {
  min-width: 44rpx;
  height: 44rpx;
  padding: 0 10rpx;
  border-radius: 22rpx;
  background: #F23F58;
  color: #fff;
  font-size: 22rpx;
  line-height: 44rpx;
  text-align: center;
  box-sizing: border-box;
}

.loading-state {
  padding-top: 80rpx;
}

.empty-state {
  min-height: 620rpx;
  padding: 130rpx 48rpx 80rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-sizing: border-box;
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
}

.reminder-list {
  margin-top: 16rpx;
  background: #fff;
}

.reminder-item {
  min-height: 132rpx;
  margin-left: 28rpx;
  padding: 22rpx 28rpx 22rpx 0;
  border-bottom: 1rpx solid #eceef1;
  display: flex;
  align-items: center;
  box-sizing: border-box;
}

.reminder-item:last-child {
  border-bottom: 0;
}

.item-icon {
  width: 68rpx;
  height: 68rpx;
  border-radius: 8rpx;
}

.item-content {
  min-width: 0;
  margin-left: 20rpx;
  flex: 1;
}

.item-title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10rpx;
}

.item-title {
  color: #29323d;
  font-size: 28rpx;
  font-weight: 600;
}

.business-tag {
  padding: 3rpx 10rpx;
  border-radius: 4rpx;
  background: #eef3fa;
  color: #526982;
  font-size: 20rpx;
}

.item-description {
  display: block;
  margin-top: 9rpx;
  color: #858d96;
  font-size: 23rpx;
  line-height: 32rpx;
}

.item-action {
  flex: 0 0 auto;
  margin-left: 16rpx;
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.item-count {
  min-width: 38rpx;
  height: 38rpx;
  padding: 0 8rpx;
  border-radius: 19rpx;
  background: #F23F58;
  color: #fff;
  font-size: 20rpx;
  line-height: 38rpx;
  text-align: center;
  box-sizing: border-box;
}
</style>
