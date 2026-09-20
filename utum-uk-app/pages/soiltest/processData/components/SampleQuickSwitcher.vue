<template>
  <view class="sample-switcher">
    <button class="switch-button" :disabled="busy || currentIndex <= 0" @click="requestRelative(-1)">
      <uni-icons type="left" size="22" :color="currentIndex <= 0 ? '#c8cdd2' : '#56616c'" />
    </button>

    <view class="sample-current" @click="openPicker">
      <view class="sample-current-head">
        <text class="sample-code">{{ currentSample?.sampingCode || '-' }}</text>
        <text class="sample-position">{{ positionText }}</text>
      </view>
      <view class="sample-current-foot">
        <text class="sample-detail">
          {{ currentSample?.zkCode || '未关联钻孔' }} · {{ depthText(currentSample?.sampingDepth) }}
        </text>
        <text class="save-state" :class="`state-${busy ? 'saving' : saveState}`">{{ saveStateText }}</text>
      </view>
    </view>

    <button class="switch-button" :disabled="busy || currentIndex < 0 || currentIndex >= samples.length - 1"
            @click="requestRelative(1)">
      <uni-icons type="right" size="22"
                 :color="currentIndex < 0 || currentIndex >= samples.length - 1 ? '#c8cdd2' : '#56616c'" />
    </button>
  </view>

  <uni-popup ref="pickerPopup" type="bottom" background-color="#fff" @change="handlePopupChange">
    <view class="picker-popup">
      <view class="picker-head">
        <text class="picker-title">快速选择取样</text>
        <view class="picker-close" @click="closePicker">
          <uni-icons type="closeempty" size="24" color="#6f7780" />
        </view>
      </view>
      <uni-easyinput v-model="keyword" prefix-icon="search" placeholder="搜索钻孔或取样编号" />
      <scroll-view scroll-y class="picker-list" :scroll-into-view="currentAnchor">
        <view v-if="filteredSamples.length === 0" class="picker-empty">暂无匹配取样</view>
        <view v-for="entry in filteredSamples" :id="entry.anchor" :key="entry.id"
              class="picker-item" :class="{ current: entry.index === currentIndex }"
              @click="requestIndex(entry.index)">
          <view class="picker-item-main">
            <view class="picker-item-head">
              <text>{{ entry.sample.sampingCode || '-' }}</text>
              <text class="record-status" :class="entry.sample.process ? 'recorded' : 'unrecorded'">
                {{ entry.sample.process ? '已录入' : '未录入' }}
              </text>
            </view>
            <text class="picker-item-detail">
              {{ entry.sample.zkCode || '未关联钻孔' }} · {{ depthText(entry.sample.sampingDepth) }}
            </text>
          </view>
          <uni-icons v-if="entry.index === currentIndex" type="checkmarkempty" size="20" color="#F23F58" />
        </view>
      </scroll-view>
    </view>
  </uni-popup>
</template>

<script setup>
import { computed, nextTick, ref } from 'vue'

const props = defineProps({
  samples: { type: Array, default: () => [] },
  currentIndex: { type: Number, default: -1 },
  busy: { type: Boolean, default: false },
  saveState: { type: String, default: 'idle' }
})

const emit = defineEmits(['change', 'picker-change'])
const pickerPopup = ref(null)
const keyword = ref('')
const currentAnchor = ref('')

const currentSample = computed(() => props.samples[props.currentIndex] || null)
const positionText = computed(() => props.currentIndex >= 0 && props.samples.length
  ? `${props.currentIndex + 1}/${props.samples.length}`
  : `0/${props.samples.length}`)
const saveStateText = computed(() => props.busy ? '切换中' : ({
  idle: '未录入',
  pending: '待保存',
  saving: '自动保存中',
  saved: '已保存',
  error: '保存失败'
}[props.saveState] || '未录入'))
const filteredSamples = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  return props.samples.reduce((result, sample, index) => {
    if (!text || [sample.zkCode, sample.sampingCode, sample.sampingName, sample.sampingDepth]
      .some(value => String(value || '').toLowerCase().includes(text))) {
      result.push({
        id: sampleId(sample) || String(index),
        anchor: `quick-sample-${index}`,
        index,
        sample
      })
    }
    return result
  }, [])
})

function requestRelative(offset) {
  requestIndex(props.currentIndex + offset)
}

function requestIndex(index) {
  if (props.busy || index < 0 || index >= props.samples.length) return
  if (index === props.currentIndex) {
    closePicker()
    return
  }
  emit('change', index)
}

function openPicker() {
  if (!props.samples.length) return
  keyword.value = ''
  pickerPopup.value.open()
  currentAnchor.value = ''
  nextTick(() => { currentAnchor.value = `quick-sample-${props.currentIndex}` })
}

function closePicker() {
  pickerPopup.value?.close()
}

function handlePopupChange(event) {
  emit('picker-change', Boolean(event.show))
}

function sampleId(item) {
  const value = item?.sampingId || item?.id
  return value === null || value === undefined ? '' : String(value)
}

function depthText(value) {
  if (!value) return '深度未填写'
  return String(value).toLowerCase().endsWith('m') ? value : value + 'm'
}

defineExpose({ closePicker })
</script>

<style scoped>
.sample-switcher { box-sizing: border-box; height: 112rpx; margin: 0 15rpx; padding: 12rpx; border-radius: 8px; background: #fff; display: grid; grid-template-columns: 72rpx minmax(0, 1fr) 72rpx; align-items: center; gap: 10rpx; }
.switch-button { width: 72rpx; height: 72rpx; line-height: 72rpx; margin: 0; padding: 0; border-radius: 4px; background: #f3f5f6; display: flex; align-items: center; justify-content: center; }
.switch-button::after { border: 0; }
.switch-button[disabled] { opacity: 1; background: #f7f8f9; }
.sample-current { min-width: 0; padding: 6rpx 8rpx; }
.sample-current-head, .sample-current-foot { min-width: 0; display: flex; align-items: center; justify-content: space-between; gap: 14rpx; }
.sample-code { min-width: 0; color: #29323d; font-size: 30rpx; font-weight: 600; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.sample-position { flex: 0 0 auto; color: #858d97; font-size: 22rpx; }
.sample-current-foot { margin-top: 8rpx; }
.sample-detail { min-width: 0; color: #858d97; font-size: 22rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.save-state { flex: 0 0 auto; font-size: 20rpx; }
.state-idle { color: #9299a2; }
.state-pending, .state-saving { color: #a66c00; }
.state-saved { color: #16894a; }
.state-error { color: #F23F58; }
.picker-popup { box-sizing: border-box; height: 72vh; padding: 24rpx 24rpx calc(20rpx + env(safe-area-inset-bottom)); border-radius: 8px 8px 0 0; overflow: hidden; }
.picker-head { min-height: 64rpx; margin-bottom: 16rpx; display: flex; align-items: center; justify-content: space-between; }
.picker-title { color: #27313b; font-size: 30rpx; font-weight: 600; }
.picker-close { width: 58rpx; height: 58rpx; display: flex; align-items: center; justify-content: center; }
.picker-list { height: calc(72vh - 164rpx); margin-top: 14rpx; }
.picker-empty { padding: 100rpx 0; color: #999; font-size: 24rpx; text-align: center; }
.picker-item { min-height: 92rpx; padding: 18rpx 12rpx; border-bottom: 1px solid #edf0f2; display: flex; align-items: center; gap: 16rpx; }
.picker-item.current { background: #fff5f6; }
.picker-item-main { min-width: 0; flex: 1; }
.picker-item-head { display: flex; align-items: center; gap: 12rpx; color: #303a44; font-size: 26rpx; font-weight: 500; }
.record-status { padding: 3rpx 10rpx; border-radius: 4rpx; font-size: 20rpx; font-weight: 400; }
.recorded { color: #16894a; background: #e7f7ed; }
.unrecorded { color: #8b929a; background: #f0f1f2; }
.picker-item-detail { display: block; margin-top: 8rpx; color: #858d97; font-size: 22rpx; }
</style>
