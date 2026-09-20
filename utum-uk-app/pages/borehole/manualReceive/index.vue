<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" :title="navTitle" />
  <scroll-view scroll-y="true" class="scroll_y">
    <view class="page-wrap">
      <view class="input-card">
        <view class="input-title">手动输入样品码</view>
        <view class="input-row">
          <uni-easyinput
            v-model="manualSampleCode"
            trim="all"
            placeholder="请输入样品码"
            @confirm="handleManualReceive"
          />
          <button class="primary-button receive-btn" @click="handleManualReceive">收样</button>
        </view>
      </view>

      <view class="list-card">
        <view class="list-title">{{ listTitle }}</view>
        <uni-search-bar
          v-model="searchKeyword"
          radius="5"
          placeholder="搜索钻孔编号/样品码/取样编号"
          @input="onSearchInput"
        />

        <view v-if="filteredSampleList.length === 0" class="empty-text">
          {{ emptyListText }}
        </view>

        <uni-list v-else>
          <uni-list-item v-for="item in filteredSampleList" :key="item.id" :title="item.sampleRqCode" :showArrow="false">
            <template #footer>
              <view class="list-footer">
                <text class="list-note">
                  {{ `钻孔:${item.boreholeCode || '-'}  取样编号:${item.samplingCode || '-'}` }}
                </text>
                <button size="mini" class="receive-mini-btn" @click.stop="handleListReceive(item)">收样</button>
              </view>
            </template>
          </uni-list-item>
        </uni-list>
      </view>
    </view>
  </scroll-view>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import store from '@/store'
import { useNavBar } from '@/public/hook/useNavBar'
import { decodeBoreholeCode, formatBoreholeTitle } from '@/utils/boreholeTitle'
import { useRvo } from '@/public/hook/useRvo'
import { getSamplingList } from '@/api/borehole/sampling'
import { listSamping } from '@/api/soiltest/entrustsamping'
import { getReceiveContextBySampleCode, receiveBySamplingId } from '@/utils/sampleReceiveFlow'
import { getDesignList } from '@/api/borehole/design'

const source = ref('home')
const boreholeId = ref('')
const boreholeCode = ref('')
const manualSampleCode = ref('')
const searchKeyword = ref('')
const sampleList = ref<any[]>([])
const listVo = ref(useRvo().queryBoreListRVO)
const listLoading = ref(false)
const emptyReason = ref<'none' | 'no-borehole' | 'no-project' | 'no-bound' | 'all-received' | 'load-failed'>('none')

const isBoreholeSource = computed(() => source.value === 'borehole')
const navTitle = computed(() => formatBoreholeTitle('手动收样', boreholeCode.value))

const listTitle = computed(() => {
  if (isBoreholeSource.value) {
    return '当前钻孔未收样已绑定样品码样品'
  }
  return '当前项目未收样已绑定样品码样品'
})

const filteredSampleList = computed(() => {
  const keyword = (searchKeyword.value || '').trim().toLowerCase()
  if (!keyword) {
    return sampleList.value
  }
  return sampleList.value.filter((item: any) => {
    const boreholeCode = String(item.boreholeCode || '').toLowerCase()
    const sampleRqCode = String(item.sampleRqCode || '').toLowerCase()
    const samplingCode = String(item.samplingCode || '').toLowerCase()
    return boreholeCode.includes(keyword) || sampleRqCode.includes(keyword) || samplingCode.includes(keyword)
  })
})

const emptyListText = computed(() => {
  if (listLoading.value) {
    return '列表加载中...'
  }
  const keyword = (searchKeyword.value || '').trim()
  if (keyword && sampleList.value.length > 0) {
    return '未找到匹配样品，请调整关键词'
  }
  if (emptyReason.value === 'no-project') {
    return '请先选择项目'
  }
  if (emptyReason.value === 'no-borehole') {
    return '缺少钻孔参数，无法查询样品'
  }
  if (emptyReason.value === 'no-bound') {
    return isBoreholeSource.value
      ? '当前钻孔下暂无已绑定取样码样品'
      : '当前项目下暂无已绑定取样码样品'
  }
  if (emptyReason.value === 'all-received') {
    return isBoreholeSource.value
      ? '当前钻孔下已绑定取样码样品均已收样'
      : '当前项目下已绑定取样码样品均已收样'
  }
  if (emptyReason.value === 'load-failed') {
    return '样品列表加载失败，请稍后重试'
  }
  return '暂无数据'
})

onLoad((option: any) => {
  source.value = option?.source || 'home'
  boreholeId.value = option?.boreholeId || ''
  boreholeCode.value = decodeBoreholeCode(option?.boreholeCode)
})

onShow(async () => {
  await loadBoundSampleList()
})

async function loadBoundSampleList() {
  const projectId = store.state.project.projectId
  if (!projectId) {
    sampleList.value = []
    emptyReason.value = 'no-project'
    return
  }
  if (!boreholeId.value) {
    if (isBoreholeSource.value) {
      sampleList.value = []
      emptyReason.value = 'no-borehole'
      return
    }
  }
  listLoading.value = true
  emptyReason.value = 'none'
  try {
    listVo.value.pageSize = 99999
    listVo.value.pageNum = 1
    if (isBoreholeSource.value) {
      listVo.value.boreholeId = boreholeId.value
      listVo.value.orderStr = 'bottom_depth asc'
      const res = await getSamplingList(listVo.value) as any
      const rows = (res && res.rows) ? res.rows : []
      const boundRows = rows.filter((item: any) => item && item.sampleRqCode)
      await applyUnReceivedFilter(boundRows)
    } else {
      const projectRows = await getProjectSamplingRows(projectId)
      const boundRows = projectRows.filter((item: any) => item && item.sampleRqCode)
      await applyUnReceivedFilter(boundRows)
    }
  } catch (e) {
    sampleList.value = []
    emptyReason.value = 'load-failed'
  } finally {
    listLoading.value = false
  }
}

async function getProjectSamplingRows(projectId: string) {
  const boreRes = await getDesignList({
    belongProjectId: projectId,
    pageNum: 1,
    pageSize: 100000,
    orderBy: 'borehole_code asc'
  }) as any
  const boreholes = boreRes && boreRes.rows ? boreRes.rows : []
  if (!boreholes || boreholes.length === 0) {
    return []
  }
  const rowsByBorehole = await Promise.all(
    boreholes.map(async (borehole: any) => {
      if (!borehole || !borehole.id) {
        return []
      }
      const queryVo = useRvo().queryBoreListRVO
      queryVo.pageSize = 99999
      queryVo.pageNum = 1
      queryVo.boreholeId = borehole.id
      queryVo.orderStr = 'bottom_depth asc'
      const samplingRes = await getSamplingList(queryVo) as any
      const rows = samplingRes && samplingRes.rows ? samplingRes.rows : []
      return rows.map((item: any) => ({
        ...item,
        boreholeCode: borehole.boreholeCode || ''
      }))
    })
  )
  return rowsByBorehole.flat()
}

async function applyUnReceivedFilter(boundRows: any[]) {
  if (!boundRows || boundRows.length === 0) {
    sampleList.value = []
    emptyReason.value = 'no-bound'
    return
  }
  const enrichRows = await Promise.all(
    boundRows.map(async (item: any) => {
      try {
        const enRes = await listSamping({ pageNum: 1, pageSize: 1, sampingId: item.id })
        const entrust = enRes && enRes.code === 200 && enRes.rows && enRes.rows.length > 0 ? enRes.rows[0] : null
        return {
          ...item,
          smapingStatus: entrust ? entrust.smapingStatus : undefined
        }
      } catch (e) {
        return {
          ...item,
          smapingStatus: undefined
        }
      }
    })
  )
  const unReceivedRows = enrichRows.filter((item: any) => item.smapingStatus === 0)
  sampleList.value = unReceivedRows
  emptyReason.value = unReceivedRows.length === 0 ? 'all-received' : 'none'
}

function onSearchInput(value: string) {
  searchKeyword.value = value || ''
}

async function handleManualReceive() {
  await receiveByManualCode(manualSampleCode.value)
}

async function handleListReceive(item: any) {
  const code = item?.sampleRqCode || ''
  manualSampleCode.value = code
  await receiveByManualCode(code)
}

async function receiveByManualCode(codeInput: string) {
  const code = (codeInput || '').trim()
  if (!code) {
    uni.showToast({
      icon: 'none',
      title: '请输入样品码'
    })
    return
  }
  const projectId = store.state.project.projectId
  if (!projectId) {
    uni.showToast({
      icon: 'none',
      title: '请先选择项目'
    })
    return
  }

  const context = await getReceiveContextBySampleCode(projectId, code)
  if (context.status === 'invalid-code') {
    uni.showToast({
      duration: 3600,
      icon: 'none',
      title: '二维码未绑定样品或样品码不属于该项目'
    })
    return
  }
  if (context.status === 'no-entrust') {
    uni.showToast({
      duration: 2500,
      icon: 'none',
      title: '样品不属于任何委托'
    })
    return
  }
  if (context.status === 'need-batch') {
    if (context.sampling && context.sampling.id) {
      uni.navigateTo({
        url: `/pages/borehole/batchInfo/index?sampingId=${context.sampling.id}`
      })
    }
    return
  }

  const sampling = context.sampling
  const entrust = context.entrust
  if (!sampling || !entrust) {
    uni.showToast({
      duration: 2500,
      icon: 'none',
      title: '样品不属于任何委托'
    })
    return
  }

  const displayCode = code
  if (entrust.smapingStatus === 0) {
    uni.showModal({
      title: `样品码:${displayCode}`,
      content: `对应取样编号:${entrust.sampingCode || '-'}\n生成试样编号:${context.nextBatchSampleNumber || '-'}\n${context.testInfo || ''}`,
      confirmText: '收样',
      success: async (modalRes) => {
        if (modalRes.confirm) {
          const receiveRes = await receiveBySamplingId(sampling.id, 0, 0)
          if (receiveRes.code === 200) {
            uni.showToast({
              title: `${displayCode} 收样成功(编号:${receiveRes.data})`,
              icon: 'none',
              duration: 3500
            })
            await loadBoundSampleList()
          }
        }
      }
    })
    return
  }

  if (entrust.smapingStatus === 1) {
    let content = `${displayCode} 已收样 \n ${context.testInfo || ''}`
    if (entrust.batchSampleNumber) {
      content = `${displayCode} 已收样(试样编号:${entrust.batchSampleNumber})\n实验信息:\n${context.testInfo || ''}`
    }
    uni.showModal({
      title: '提示',
      content,
      confirmText: '确定',
      showCancel: false
    })
    return
  }

  uni.showToast({
    duration: 2500,
    icon: 'none',
    title: '样品不属于任何委托'
  })
}
</script>

<style lang="scss" scoped>
.page-wrap {
  padding: 12px;
}

.input-card,
.list-card {
  background: #fff;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
}

.input-title,
.list-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
}

.input-row {
  display: flex;
  gap: 8px;
  align-items: center;
}

.receive-btn {
  width: 88px;
  min-width: 88px;
  height: 36px;
  line-height: 36px;
  font-size: 14px;
}

.empty-text {
  color: #909399;
  font-size: 13px;
  text-align: center;
  padding: 16px 0;
}

.list-footer {
  display: flex;
  align-items: center;
  gap: 8px;
}

.list-note {
  color: #909399;
  font-size: 12px;
}

.receive-mini-btn {
  background-color: #ff7a00;
  color: #fff;
  border-color: #ff7a00;
  line-height: 24px;
  height: 24px;
  padding: 0 10px;
}
</style>
