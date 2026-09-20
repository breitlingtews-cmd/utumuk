<template>
  <view class="approval-container">
    <!-- 自定义导航栏 -->
    <view class="status-bar" :style="{ height: statusBarHeight + 'px' }"></view>
    <view class="nav-bar" :style="{ height: navBarHeight + 'px' }">
      <view class="nav-left" @click="goBack">
        <uni-icons type="left" size="22" color="#333"></uni-icons>
      </view>
      <view class="nav-title">成果审批</view>
      <view class="nav-right"></view>
    </view>

    <!-- Tab切换 -->
    <view class="tab-bar">
      <view
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-item"
        :class="{ active: activeTab === tab.key }"
        @click="switchTab(tab.key)"
      >
        <text class="tab-text">{{ tab.label }}</text>
        <view v-if="tab.key === 'pending' && pendingCount > 0" class="tab-badge">
          {{ pendingCount > 99 ? '99+' : pendingCount }}
        </view>
        <view v-if="activeTab === tab.key" class="tab-indicator"></view>
      </view>
    </view>

    <!-- 状态筛选栏 -->
    <view class="filter-bar">
      <scroll-view scroll-x class="filter-scroll">
        <view class="filter-items">
          <view
            v-for="status in statusOptions"
            :key="status.value"
            class="filter-tag"
            :class="{ active: filterStatus === status.value }"
            @click="setFilterStatus(status.value)"
          >
            <text>{{ status.label }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 列表区域 -->
    <scroll-view
      scroll-y
      class="list-area"
      :style="{ height: listHeight + 'px' }"
      @scrolltolower="loadMore"
      refresher-enabled
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
    >
      <!-- 加载中（首次） -->
      <view v-if="loading && list.length === 0" class="loading-wrap">
        <uni-load-more status="loading" :contentText="{ contentdown: '', contentrefresh: '加载中...', contentnomore: '' }"></uni-load-more>
      </view>

      <!-- 空状态 -->
      <view v-else-if="!loading && list.length === 0" class="empty-wrap">
        <image src="/static/images/home/scan.png" class="empty-icon" mode="aspectFit"></image>
        <text class="empty-text">{{ emptyText }}</text>
      </view>

      <!-- 审批列表 -->
      <view v-else class="list-content">
        <view
          v-for="item in list"
          :key="item.id"
          class="approval-card"
          @click="goDetail(item)"
        >
          <!-- 卡片头部：状态 + 时间 -->
          <view class="card-header">
            <view class="status-tag" :class="'status-' + item.auditStatus">
              <text class="status-text">{{ getStatusText(item.auditStatus) }}</text>
            </view>
            <text class="submit-time">{{ formatTime(item.submitTime) }}</text>
          </view>

          <!-- 项目名称 -->
          <view class="card-project">
            <uni-icons type="flag" size="14" color="#909399"></uni-icons>
            <text class="project-name">{{ item.projectName || '未知项目' }}</text>
          </view>

          <!-- 提交人 -->
          <view class="card-submitter">
            <uni-icons type="person" size="14" color="#909399"></uni-icons>
            <text class="submitter-name">提交人：{{ item.submitterName || '-' }}</text>
          </view>

          <!-- 试验类型 -->
          <view class="card-types" v-if="item.businessType">
            <view
              v-for="bt in parseBusinessTypes(item.businessType)"
              :key="bt"
              class="biz-tag"
              :class="'biz-' + bt"
            >
              <text class="biz-tag-text">{{ getBizName(bt) }}</text>
            </view>
          </view>

          <!-- 审批进度简要 -->
          <view class="card-progress">
            <view class="progress-steps">
              <view
                v-for="(step, idx) in progressSteps"
                :key="step.level"
                class="progress-step"
              >
                <view class="step-dot" :class="getStepClass(item, step.level)"></view>
                <text class="step-label" :class="getStepClass(item, step.level)">{{ step.label }}</text>
                <view v-if="idx < progressSteps.length - 1" class="step-line" :class="getStepLineClass(item, step.level)"></view>
              </view>
            </view>
          </view>

          <!-- 操作提示 -->
          <view v-if="getActionTip(item)" class="card-action-tip">
            <uni-icons type="info" size="14" color="#E6A23C"></uni-icons>
            <text class="action-tip-text">{{ getActionTip(item) }}</text>
          </view>
        </view>

        <!-- 加载更多 -->
        <uni-load-more :status="loadMoreStatus" :contentText="loadMoreText"></uni-load-more>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import store from '@/store'
import { listResultApproval } from '@/api/soiltest/resultApproval'
import { getRequiredTesterRoles } from '@/utils/testerRole'

// ---- 导航栏 ----
const statusBarHeight = computed(() => store.getters.statusbar || 0)
const navBarHeight = computed(() => (store.getters.custombar || 0) - (store.getters.statusbar || 0))

function goBack() {
  uni.navigateBack({ delta: 1 })
}

// ---- Tab ----
const tabs = [
  { key: 'all', label: '全部' },
  { key: 'pending', label: '待我审批' },
  { key: 'done', label: '已审批' }
]
const activeTab = ref('all')
const pendingCount = ref(0)

function switchTab(key) {
  if (activeTab.value === key) return
  activeTab.value = key
  resetAndLoad()
}

// ---- 状态筛选 ----
const statusOptions = [
  { value: '', label: '全部状态' },
  { value: '1', label: '同级审批中' },
  { value: '2', label: '负责人/审定中' },
  { value: '3', label: '待批准' },
  { value: '4', label: '已通过' },
  { value: '5', label: '已驳回' }
]
const filterStatus = ref('')

function setFilterStatus(val) {
  filterStatus.value = val
  resetAndLoad()
}

// ---- 列表数据 ----
const list = ref([])
const loading = ref(false)
const isRefreshing = ref(false)
const pageNum = ref(1)
const pageSize = 500
const total = ref(0)
const finished = ref(false)

// 列表高度（减去导航栏、tab栏、筛选栏）
const listHeight = computed(() => {
  const screenH = uni.getSystemInfoSync().windowHeight
  const top = (statusBarHeight.value || 0) + (navBarHeight.value || 44) + 44 + 40
  return screenH - top
})

const loadMoreStatus = computed(() => {
  if (loading.value) return 'loading'
  if (finished.value) return 'noMore'
  return 'more'
})

const loadMoreText = {
  contentdown: '上拉加载更多',
  contentrefresh: '加载中...',
  contentnomore: '没有更多了'
}

const emptyText = computed(() => {
  if (activeTab.value === 'pending') return '暂无待审批记录'
  if (activeTab.value === 'done') return '暂无已审批记录'
  return '暂无审批记录'
})

// ---- 业务类型 ----
const bizNameMap = {
  '1': '岩土试验',
  '2': '岩石单轴',
  '3': '岩石点荷载',
  '4': '水腐蚀性',
  '5': '土可溶盐'
}

function parseBusinessTypes(bt) {
  if (!bt) return []
  return bt.split(',').map(t => t.trim()).filter(Boolean)
}

function getBizName(bt) {
  return bizNameMap[bt] || '未知'
}

// ---- 状态相关 ----
function getStatusText(status) {
  return {
    0: '待提交', 1: '同级审批中', 2: '负责人/审定中',
    3: '待批准', 4: '已通过', 5: '已驳回'
  }[status] ?? '未知'
}

// ---- 进度步骤 ----
const progressSteps = [
  { level: 1, label: '同级审批' },
  { level: 2, label: '负责人/审定' },
  { level: 3, label: '批准' }
]

function getStepClass(item, level) {
  const status = Number(item.auditStatus)
  if (status === 5) return 'step-danger'
  if (status === 4 || status > level) return 'step-done'
  if (status === level) return 'step-current'
  return 'step-pending'
}

function getStepLineClass(item, level) {
  const status = Number(item.auditStatus)
  if (status === 5) return 'line-danger'
  if (status > level) return 'line-done'
  return 'line-pending'
}

// ---- 操作提示 ----
function getActionTip(item) {
  const userId = store.getters.userId
  const userRoles = store.getters.roles || []
  const status = Number(item.auditStatus)

  if (status === 4 || status === 5 || status === 0) return ''

  if (status === 1) {
    const roles = getRequiredTesterRoles(item.businessType)
    for (const role of roles) {
      if (userRoles.includes(role.key) && !item[role.idField]) {
        return `待您进行${role.label}确认`
      }
    }
    if (userRoles.includes('verification') && !item.checkerId) return '待您进行校对确认'
    if (userRoles.includes('checker') && !item.auditorId) return '待您进行审核确认'
  }

  if (status === 2) {
    if (userId == item.responsibleLeaderId && !item.responsibleLeaderTime) {
      return item.responsibleLeaderType === 'site' ? '待您进行现场负责人审批' : '待您进行专业负责人审批'
    }
    if (userRoles.includes('authorize') && !item.authorizeId) return '待您进行审定'
  }

  return ''
}

// ---- 判断是否为"我的"记录 ----
function isMyPending(item) {
  const userId = store.getters.userId
  const userRoles = store.getters.roles || []
  const status = Number(item.auditStatus)

  if (status === 0 || status === 4 || status === 5) return false

  if (status === 1) {
    const roles = getRequiredTesterRoles(item.businessType)
    for (const role of roles) {
      if (userRoles.includes(role.key) && !item[role.idField]) return true
    }
    if (userRoles.includes('verification') && !item.checkerId) return true
    if (userRoles.includes('checker') && !item.auditorId) return true
  }

  if (status === 2) {
    if (userId == item.responsibleLeaderId && !item.responsibleLeaderTime) return true
    if (userRoles.includes('authorize') && !item.authorizeId) return true
  }

  return false
}

function isMyDone(item) {
  const userId = store.getters.userId
  if (!userId) return false

  // 检查各个角色字段，看当前用户是否已操作过
  const idFields = [
    'soilTesterId', 'rockTesterId', 'waterTesterId',
    'checkerId', 'auditorId', 'authorizeId', 'approverId'
  ]
  for (const field of idFields) {
    if (item[field] && String(item[field]) === String(userId)) return true
  }
  // 负责人审批
  if (item.responsibleLeaderId && String(item.responsibleLeaderId) === String(userId) && item.responsibleLeaderTime) {
    return true
  }

  return false
}

// ---- 数据加载 ----
function resetAndLoad() {
  list.value = []
  pageNum.value = 1
  total.value = 0
  finished.value = false
  loadList()
}

async function loadList() {
  if (loading.value) return
  loading.value = true

  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize
    }

    // 状态筛选
    if (filterStatus.value) {
      params.auditStatus = filterStatus.value
    }

    // 待审批/已审批Tab不限制项目
    // 不传projectId，让后端返回用户可见的所有审批

    const res = await listResultApproval(params)

    if (res.code === 200) {
      let rows = res.rows || []

      // 前端Tab筛选
      if (activeTab.value === 'pending') {
        rows = rows.filter(item => isMyPending(item))
      } else if (activeTab.value === 'done') {
        rows = rows.filter(item => isMyDone(item))
      }

      if (pageNum.value === 1) {
        list.value = rows
      } else {
        list.value = [...list.value, ...rows]
      }

      total.value = res.total || 0

      // 判断是否加载完毕
      const allRows = res.rows || []
      if (allRows.length < pageSize) {
        finished.value = true
      }
    }
  } catch (e) {
    console.error('加载审批列表失败:', e)
  } finally {
    loading.value = false
    isRefreshing.value = false
  }
}

// 计算待审批数量
async function loadPendingCount() {
  try {
    const res = await listResultApproval({
      pageNum: 1,
      pageSize: 500
    })
    if (res.code === 200) {
      const rows = res.rows || []
      pendingCount.value = rows.filter(item => isMyPending(item)).length
    }
  } catch (e) {
    // ignore
  }
}

function loadMore() {
  if (finished.value || loading.value) return
  pageNum.value++
  loadList()
}

function onRefresh() {
  isRefreshing.value = true
  resetAndLoad()
  loadPendingCount()
}

function formatTime(time) {
  if (!time) return ''
  // 只显示日期部分
  return time.substring(0, 10)
}

function goDetail(item) {
  uni.navigateTo({
    url: '/pages/approval/detail?id=' + item.id
  })
}

// ---- 生命周期 ----
onShow(() => {
  resetAndLoad()
  loadPendingCount()
})
</script>

<style lang="scss" scoped>
.approval-container {
  min-height: 100vh;
  background: #f5f6fa;
}

// 导航栏
.status-bar {
  background: #fff;
}

.nav-bar {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px;
  border-bottom: 1rpx solid #f0f0f0;
}

.nav-left, .nav-right {
  width: 60rpx;
  display: flex;
  align-items: center;
}

.nav-title {
  font-size: 17px;
  font-weight: 600;
  color: #333;
}

// Tab栏
.tab-bar {
  background: #fff;
  display: flex;
  height: 44px;
  border-bottom: 1rpx solid #eee;
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.tab-text {
  font-size: 14px;
  color: #666;
}

.tab-item.active .tab-text {
  color: #409eff;
  font-weight: 600;
}

.tab-badge {
  position: absolute;
  top: 4px;
  right: 20%;
  min-width: 16px;
  height: 16px;
  line-height: 16px;
  border-radius: 8px;
  background: #f56c6c;
  color: #fff;
  font-size: 10px;
  text-align: center;
  padding: 0 4px;
}

.tab-indicator {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 24px;
  height: 3px;
  background: #409eff;
  border-radius: 2px;
}

// 筛选栏
.filter-bar {
  background: #fff;
  padding: 8px 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.filter-scroll {
  white-space: nowrap;
}

.filter-items {
  display: flex;
  padding: 0 12px;
  gap: 8px;
}

.filter-tag {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: 16px;
  background: #f4f5f7;
  font-size: 12px;
  color: #666;
  flex-shrink: 0;
}

.filter-tag.active {
  background: #ecf5ff;
  color: #409eff;
  font-weight: 500;
}

// 列表区域
.list-area {
  box-sizing: border-box;
}

.loading-wrap, .empty-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120px 0;
}

.empty-icon {
  width: 80px;
  height: 80px;
  opacity: 0.3;
  margin-bottom: 12px;
}

.empty-text {
  font-size: 14px;
  color: #c0c4cc;
}

.list-content {
  padding: 12px;
}

// 审批卡片
.approval-card {
  background: #fff;
  border-radius: 12px;
  padding: 14px 16px;
  margin-bottom: 10px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: 4px;
  font-size: 12px;
}

.status-text {
  font-size: 12px;
  font-weight: 500;
}

.status-0 {
  background: #f4f5f7;
  .status-text { color: #909399; }
}

.status-1 {
  background: #fdf6ec;
  .status-text { color: #e6a23c; }
}

.status-2 {
  background: #ecf5ff;
  .status-text { color: #409eff; }
}

.status-3 {
  background: #ecf5ff;
  .status-text { color: #409eff; }
}

.status-4 {
  background: #f0f9eb;
  .status-text { color: #67c23a; }
}

.status-5 {
  background: #fef0f0;
  .status-text { color: #f56c6c; }
}

.submit-time {
  font-size: 12px;
  color: #c0c4cc;
}

.card-project, .card-submitter {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}

.project-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.submitter-name {
  font-size: 13px;
  color: #666;
}

// 试验类型标签
.card-types {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin: 8px 0;
}

.biz-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
}

.biz-tag-text {
  font-size: 11px;
}

.biz-1 {
  background: #ecf5ff;
  .biz-tag-text { color: #409eff; }
}

.biz-2 {
  background: #f0f9eb;
  .biz-tag-text { color: #67c23a; }
}

.biz-3 {
  background: #f4f5f7;
  .biz-tag-text { color: #909399; }
}

.biz-4 {
  background: #fdf6ec;
  .biz-tag-text { color: #e6a23c; }
}

.biz-5 {
  background: #fef0f0;
  .biz-tag-text { color: #f56c6c; }
}

// 进度步骤
.card-progress {
  margin: 8px 0 4px;
}

.progress-steps {
  display: flex;
  align-items: center;
}

.progress-step {
  display: flex;
  align-items: center;
  flex: 1;
}

.step-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.step-label {
  font-size: 11px;
  margin-left: 4px;
  flex-shrink: 0;
}

.step-line {
  flex: 1;
  height: 1px;
  margin: 0 4px;
  min-width: 10px;
}

.step-done {
  &.step-dot { background: #67c23a; }
  color: #67c23a;
}

.step-current {
  &.step-dot { background: #409eff; }
  color: #409eff;
  font-weight: 600;
}

.step-pending {
  &.step-dot { background: #dcdfe6; }
  color: #c0c4cc;
}

.step-danger {
  &.step-dot { background: #f56c6c; }
  color: #f56c6c;
}

.line-done {
  background: #67c23a;
}

.line-pending {
  background: #dcdfe6;
}

.line-danger {
  background: #f56c6c;
}

// 操作提示
.card-action-tip {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
  padding: 6px 10px;
  background: #fdf6ec;
  border-radius: 6px;
}

.action-tip-text {
  font-size: 12px;
  color: #e6a23c;
  font-weight: 500;
}
</style>
