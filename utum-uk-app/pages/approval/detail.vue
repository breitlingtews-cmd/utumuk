<template>
  <view class="detail-container">
    <!-- 自定义导航栏 -->
    <view class="status-bar" :style="{ height: statusBarHeight + 'px' }"></view>
    <view class="nav-bar" :style="{ height: navBarHeight + 'px' }">
      <view class="nav-left" @click="goBack">
        <uni-icons type="left" size="22" color="#fff"></uni-icons>
      </view>
      <view class="nav-title">审批详情</view>
      <view class="nav-right" @click="refreshData">
        <uni-icons type="refreshempty" size="20" color="#fff"></uni-icons>
      </view>
    </view>

    <!-- 加载中 -->
    <view v-if="loading && !approvalData" class="loading-wrap">
      <uni-load-more status="loading" :contentText="{ contentdown: '', contentrefresh: '加载中...', contentnomore: '' }"></uni-load-more>
    </view>

    <!-- 错误提示 -->
    <view v-else-if="error" class="error-wrap">
      <uni-icons type="info" size="48" color="#f56c6c"></uni-icons>
      <text class="error-text">{{ error }}</text>
      <view class="retry-btn" @click="loadApproval">
        <text class="retry-text">点击重试</text>
      </view>
    </view>

    <!-- 审批内容 -->
    <scroll-view v-else-if="approvalData" scroll-y class="content-scroll" :style="{ height: contentHeight + 'px' }">
      <!-- 状态头部 -->
      <view class="status-header" :class="'header-' + approvalData.auditStatus">
        <text class="status-title">{{ getStatusText(approvalData.auditStatus) }}</text>
        <text class="status-desc">{{ getStatusDesc(approvalData.auditStatus) }}</text>
      </view>

      <!-- 项目信息 -->
      <view class="section">
        <view class="section-title">
          <view class="title-bar"></view>
          <text class="title-text">项目信息</text>
        </view>
        <view class="info-rows">
          <view class="info-row">
            <text class="info-label">项目名称</text>
            <text class="info-value">{{ approvalData.projectName || projectInfo?.projectName || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">提交人</text>
            <text class="info-value">{{ approvalData.submitterName || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">提交时间</text>
            <text class="info-value">{{ approvalData.submitTime || '-' }}</text>
          </view>
          <view class="info-row" v-if="approvalData.businessType">
            <text class="info-label">试验类型</text>
            <view class="info-biz-tags">
              <view
                v-for="bt in parseBusinessTypes(approvalData.businessType)"
                :key="bt"
                class="biz-tag"
                :class="'biz-' + bt"
              >
                <text class="biz-tag-text">{{ getBizName(bt) }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 审批进度 -->
      <view class="section">
        <view class="section-title">
          <view class="title-bar"></view>
          <text class="title-text">审批进度</text>
        </view>

        <view class="timeline">
          <!-- 第一级：同级审批 -->
          <view class="timeline-item">
            <view class="timeline-dot" :class="getTimelineDotClass(1)"></view>
            <view class="timeline-line" :class="getTimelineLineClass(1)"></view>
            <view class="timeline-content">
              <text class="timeline-step-title">第一级：同级审批</text>
              <view class="approver-tags">
                <view
                  v-for="role in requiredTesterRoles"
                  :key="role.key"
                  class="approver-tag"
                  :class="approvalData[role.idField] ? 'tag-done' : 'tag-pending'"
                >
                  <text class="approver-tag-text">{{ role.label }}：{{ approvalData[role.nameField] || '待确认' }}</text>
                </view>
                <view class="approver-tag" :class="approvalData.checkerId ? 'tag-done' : 'tag-pending'">
                  <text class="approver-tag-text">校对：{{ approvalData.checkerName || '待确认' }}</text>
                </view>
                <view class="approver-tag" :class="approvalData.auditorId ? 'tag-done' : 'tag-pending'">
                  <text class="approver-tag-text">审核：{{ approvalData.auditorName || '待确认' }}</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 第二级：负责人/审定 -->
          <view class="timeline-item">
            <view class="timeline-dot" :class="getTimelineDotClass(2)"></view>
            <view class="timeline-line" :class="getTimelineLineClass(2)"></view>
            <view class="timeline-content">
              <text class="timeline-step-title">第二级：负责人/审定</text>
              <view class="approver-tags">
                <view class="approver-tag" :class="approvalData.reviewerId ? 'tag-done' : 'tag-pending'">
                  <text class="approver-tag-text">项目负责人：{{ getAutoProjectLeaderText() }}</text>
                </view>
                <view class="approver-tag" :class="approvalData.responsibleLeaderTime ? 'tag-done' : 'tag-pending'">
                  <text class="approver-tag-text">{{ getResponsibleLeaderLabel() }}：{{ approvalData.responsibleLeaderName || '待审批' }}</text>
                </view>
                <view class="approver-tag" :class="approvalData.authorizeId ? 'tag-done' : 'tag-pending'">
                  <text class="approver-tag-text">审定：{{ approvalData.authorizeName || '待审定' }}</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 第三级：批准 -->
          <view class="timeline-item">
            <view class="timeline-dot" :class="getTimelineDotClass(3)"></view>
            <view class="timeline-line-none"></view>
            <view class="timeline-content">
              <text class="timeline-step-title">第三级：批准</text>
              <view class="approver-tags">
                <view class="approver-tag" :class="approvalData.approverId ? 'tag-done' : 'tag-pending'">
                  <text class="approver-tag-text">批准：{{ getAutoApproverText() }}</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 退回重审 -->
          <view v-if="approvalData.auditStatus === 1 && approvalData.returnFromStatus" class="timeline-item">
            <view class="timeline-dot dot-warning"></view>
            <view class="timeline-line-none"></view>
            <view class="timeline-content">
              <text class="timeline-step-title">退回重审</text>
              <view class="return-info">
                <text class="return-text">已从{{ getReturnFromText() }}退回，需重新确认</text>
                <text v-if="approvalData.remark" class="return-remark">退回原因：{{ approvalData.remark }}</text>
              </view>
            </view>
          </view>

          <!-- 完成 -->
          <view v-if="approvalData.auditStatus === 4" class="timeline-item">
            <view class="timeline-dot dot-success"></view>
            <view class="timeline-line-none"></view>
            <view class="timeline-content">
              <view class="complete-tag">
                <text class="complete-text">审批通过，可下载成果</text>
              </view>
            </view>
          </view>

          <!-- 驳回 -->
          <view v-if="approvalData.auditStatus === 5" class="timeline-item">
            <view class="timeline-dot dot-danger"></view>
            <view class="timeline-line-none"></view>
            <view class="timeline-content">
              <view class="reject-tag">
                <text class="reject-text">已驳回</text>
              </view>
              <text v-if="approvalData.remark" class="return-remark">原因：{{ approvalData.remark }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 成果文件 -->
      <view class="section">
        <view class="section-title">
          <view class="title-bar"></view>
          <text class="title-text">成果文件</text>
        </view>
        <view v-if="fileList.length === 0" class="empty-files">
          <text class="empty-files-text">暂无成果文件</text>
        </view>
        <view v-else>
          <view v-for="item in fileList" :key="item.key" class="file-item">
            <view class="file-info">
              <uni-icons type="paperclip" size="16" color="#409eff"></uni-icons>
              <text class="file-name">{{ item.label }}</text>
              <view v-if="item.genTag" class="file-gen-tag" :class="item.genTag === '自动生成' ? 'gen-auto' : 'gen-manual'">
                <text class="gen-tag-text">{{ item.genTag }}</text>
              </view>
            </view>
            <view class="file-actions">
              <view v-if="!item.path" class="no-file-tag">
                <text class="no-file-text">暂无成果</text>
              </view>
              <view v-else class="download-actions">
                <view class="download-btn" @click="downloadFile(item.path)">
                  <uni-icons type="download" size="16" color="#409eff"></uni-icons>
                  <text class="download-text">下载</text>
                </view>
                <view v-if="canPreviewResultPdf" class="download-btn pdf-btn" @click="downloadPdf(item)">
                  <uni-icons type="download" size="16" color="#67c23a"></uni-icons>
                  <text class="download-text pdf-text">下载PDF</text>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 审批操作 -->
      <view v-if="canOperate" class="section action-section">
        <view class="section-title">
          <view class="title-bar" style="background: #e6a23c;"></view>
          <text class="title-text">审批操作</text>
        </view>

        <!-- 操作选择 -->
        <view class="action-options">
          <view
            class="action-option"
            :class="{ active: actionForm.action === 'approve', 'option-approve': actionForm.action === 'approve' }"
            @click="actionForm.action = 'approve'"
          >
            <uni-icons :type="actionForm.action === 'approve' ? 'checkbox-filled' : 'circle'" size="20" :color="actionForm.action === 'approve' ? '#67c23a' : '#dcdfe6'"></uni-icons>
            <text class="option-text" :class="{ 'text-approve': actionForm.action === 'approve' }">通过</text>
          </view>
          <view
            class="action-option"
            :class="{ active: actionForm.action === 'reject', 'option-reject': actionForm.action === 'reject' }"
            @click="actionForm.action = 'reject'"
          >
            <uni-icons :type="actionForm.action === 'reject' ? 'checkbox-filled' : 'circle'" size="20" :color="actionForm.action === 'reject' ? '#f56c6c' : '#dcdfe6'"></uni-icons>
            <text class="option-text" :class="{ 'text-reject': actionForm.action === 'reject' }">驳回</text>
          </view>
        </view>

        <!-- 备注输入 -->
        <view class="remark-area">
          <textarea
            v-model="actionForm.remark"
            class="remark-input"
            :placeholder="actionForm.action === 'reject' ? '请输入驳回原因' : '请输入备注（可选）'"
            :maxlength="500"
          />
        </view>

        <!-- 提交按钮 -->
        <view class="submit-area">
          <button
            class="submit-btn"
            :class="actionForm.action === 'approve' ? 'btn-approve' : 'btn-reject'"
            :loading="submitting"
            :disabled="submitting"
            @click="submitAction"
          >
            {{ actionForm.action === 'approve' ? '确认通过' : '确认驳回' }}
          </button>
        </view>
      </view>

      <!-- 底部安全区 -->
      <view class="safe-bottom"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import store from '@/store'
import config from '@/config'
import { getResultApproval, updateResultApproval, getProjectInfo, exportResultPdf } from '@/api/soiltest/resultApproval'
import { getRequiredTesterRoles } from '@/utils/testerRole'

// ---- 导航栏 ----
const statusBarHeight = computed(() => store.getters.statusbar || 0)
const navBarHeight = computed(() => (store.getters.custombar || 0) - (store.getters.statusbar || 0))
const contentHeight = computed(() => {
  const screenH = uni.getSystemInfoSync().windowHeight
  return screenH - (statusBarHeight.value || 0) - (navBarHeight.value || 44)
})

function goBack() {
  uni.navigateBack({ delta: 1 })
}

// ---- 数据 ----
const approvalId = ref('')
const loading = ref(true)
const error = ref('')
const approvalData = ref(null)
const projectInfo = ref(null)
const submitting = ref(false)

const actionForm = reactive({
  action: 'approve',
  remark: ''
})

// ---- 试验角色 ----
const requiredTesterRoles = computed(() => {
  return getRequiredTesterRoles(approvalData.value?.businessType)
})

const canPreviewResultPdf = computed(() => Number(approvalData.value?.auditStatus) === 4)

// ---- 文件列表 ----
const bizNames = { '1': '岩土试验', '2': '岩石单轴', '3': '岩石点荷载', '4': '水腐蚀性', '5': '土易溶盐' }

const fileList = computed(() => {
  if (!approvalData.value?.resultFilePath) return []
  try {
    const map = JSON.parse(approvalData.value.resultFilePath)
    let genTypeMap = {}
    try { genTypeMap = JSON.parse(approvalData.value.generateType || '{}') } catch {}
    const result = []
    for (const [bt, value] of Object.entries(map)) {
      const genType = genTypeMap[bt]
      const genTag = genType === 'auto' ? '自动生成' : genType === 'manual' ? '手动上传' : ''
      result.push({ key: bt, label: bizNames[bt] || bt, genTag, path: value })
    }
    return result
  } catch { return [] }
})

// ---- 权限判断 ----
const canOperate = computed(() => {
  if (!approvalData.value) return false
  const status = approvalData.value.auditStatus
  if (status === 4 || status === 5 || status === 0) return false

  const userRoles = store.getters.roles || []
  const userId = store.getters.userId

  if (status === 1) {
    for (const role of requiredTesterRoles.value) {
      if (userRoles.includes(role.key) && !approvalData.value[role.idField]) return true
    }
    if (userRoles.includes('verification') && !approvalData.value.checkerId) return true
    if (userRoles.includes('checker') && !approvalData.value.auditorId) return true
    return false
  }

  if (status === 2) {
    if (userId == approvalData.value.responsibleLeaderId && !approvalData.value.responsibleLeaderTime) return true
    if (userRoles.includes('authorize') && !approvalData.value.authorizeId) return true
    return false
  }

  if (status === 3) {
    return false
  }

  return false
})

// ---- 业务类型 ----
const bizNameMap = {
  '1': '岩土试验', '2': '岩石单轴', '3': '岩石点荷载',
  '4': '水腐蚀性', '5': '土可溶盐'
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
    3: '系统自动批准中', 4: '已通过', 5: '已驳回'
  }[status] ?? '未知'
}

function getStatusDesc(status) {
  return {
    0: '审批尚未提交',
    1: '等待试验、校对、审核人员确认',
    2: '等待负责人和审定人确认',
    3: '系统正在自动批准',
    4: '所有审批节点已通过',
    5: '审批已被驳回'
  }[status] ?? ''
}

// ---- 时间线 ----
function getTimelineDotClass(level) {
  const status = approvalData.value?.auditStatus
  if (status === 5) return 'dot-danger'
  if (status > level) return 'dot-success'
  if (status === level) return 'dot-primary'
  return 'dot-pending'
}

function getTimelineLineClass(level) {
  const status = approvalData.value?.auditStatus
  if (status === 5) return 'line-danger'
  if (status > level) return 'line-success'
  return 'line-pending'
}

// ---- 工具函数 ----
function getResponsibleLeaderLabel() {
  return approvalData.value?.responsibleLeaderType === 'site' ? '现场负责人' : '专业负责人'
}

function getAutoProjectLeaderText() {
  const row = approvalData.value
  if (!row?.reviewerId) return '待自动通过'
  return row.reviewerName ? `${row.reviewerName}（系统自动审批通过）` : '系统自动审批通过'
}

function getAutoApproverText() {
  const row = approvalData.value
  if (!row?.approverId) {
    return Number(row?.auditStatus) === 3 ? '待系统自动批准' : '待批准'
  }
  return row.approverName ? `${row.approverName}（系统自动批准通过）` : '系统自动批准通过'
}

function getReturnFromText() {
  const from = approvalData.value?.returnFromStatus
  if (from === 2) return '第二级（负责人/审定）'
  if (from === 3) return '第三级（批准）'
  return '上一级'
}

function resolveFileUrl(path) {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  return config.fileUrl + path
}

function downloadFile(path) {
  const url = resolveFileUrl(path)
  if (!url) {
    uni.showToast({ title: '文件地址无效', icon: 'none' })
    return
  }
  // #ifdef APP-PLUS
  uni.showLoading({ title: '下载中...' })
  uni.downloadFile({
    url: url,
    success: (res) => {
      uni.hideLoading()
      if (res.statusCode === 200) {
        uni.openDocument({
          filePath: res.tempFilePath,
          showMenu: true,
          fail: () => {
            uni.showToast({ title: '无法打开此文件类型', icon: 'none' })
          }
        })
      } else {
        uni.showToast({ title: '下载失败', icon: 'none' })
      }
    },
    fail: () => {
      uni.hideLoading()
      uni.showToast({ title: '下载失败', icon: 'none' })
    }
  })
  // #endif
  // #ifdef H5
  window.open(url)
  // #endif
}

async function downloadPdf(item) {
  if (!approvalData.value?.id || !item?.key) {
    uni.showToast({ title: '未找到成果记录', icon: 'none' })
    return
  }
  if (!canPreviewResultPdf.value) {
    uni.showToast({ title: '审批完成后才能下载成果PDF', icon: 'none' })
    return
  }

  uni.showLoading({ title: '正在生成PDF...' })
  try {
    const res = await exportResultPdf({
      approvalId: approvalData.value.id,
      businessType: item.key,
      _t: Date.now()
    })
    uni.hideLoading()
    if (res.code === 200 && res.data) {
      downloadFile(res.data)
    } else {
      uni.showToast({ title: res.msg || '成果PDF生成失败', icon: 'none' })
    }
  } catch (e) {
    uni.hideLoading()
    console.error('成果PDF生成异常:', e)
    uni.showToast({ title: '成果PDF生成异常', icon: 'none' })
  }
}

// ---- 数据加载 ----
async function loadApproval() {
  loading.value = true
  error.value = ''
  try {
    const res = await getResultApproval(approvalId.value)
    if (res.code === 200) {
      if (!res.data) {
        error.value = '成果审批流程已删除'
        return
      }
      approvalData.value = res.data
      // 加载项目信息
      if (res.data?.projectId) {
        try {
          const pRes = await getProjectInfo(res.data.projectId)
          if (pRes.code === 200) projectInfo.value = pRes.data
        } catch (e) {
          console.warn('获取项目信息失败:', e)
        }
      }
    } else {
      error.value = '加载审批数据失败：' + (res.msg || '')
    }
  } catch (e) {
    error.value = '加载审批数据异常'
    console.error(e)
  } finally {
    loading.value = false
  }
}

function refreshData() {
  loadApproval()
}

// ---- 审批提交 ----
async function submitAction() {
  if (actionForm.action === 'reject' && !actionForm.remark.trim()) {
    uni.showToast({ title: '请输入驳回原因', icon: 'none' })
    return
  }

  const confirmText = actionForm.action === 'approve' ? '确定通过该审批？' : '确定驳回该审批？'
  try {
    await new Promise((resolve, reject) => {
      uni.showModal({
        title: '提示',
        content: confirmText,
        success: (res) => {
          if (res.confirm) resolve()
          else reject(new Error('cancel'))
        }
      })
    })
  } catch {
    return
  }

  submitting.value = true
  const currentStatus = approvalData.value.auditStatus
  const now = new Date()
  const pad = (n) => n.toString().padStart(2, '0')
  const nowStr = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
  const userRoles = store.getters.roles || []
  const userId = store.getters.userId
  const action = actionForm.action
  const data = { id: approvalData.value.id, remark: actionForm.remark }

  if (action === 'reject') {
    data.auditStatus = 1
    if (currentStatus === 2) data.returnFromStatus = 2
    else if (currentStatus === 3) data.returnFromStatus = 3
    data.testerId = null; data.testerTime = null
    data.soilTesterId = null; data.soilTesterTime = null
    data.rockTesterId = null; data.rockTesterTime = null
    data.waterTesterId = null; data.waterTesterTime = null
    data.checkerId = null; data.checkerTime = null
    data.auditorId = null; data.auditorTime = null
  } else {
    data.auditStatus = currentStatus
    if (currentStatus === 1) {
      let assigned = false
      for (const role of requiredTesterRoles.value) {
        if (userRoles.includes(role.key) && !approvalData.value[role.idField]) {
          data[role.idField] = userId
          data[role.timeField] = nowStr
          assigned = true
        }
      }
      if (!assigned && userRoles.includes('verification') && !approvalData.value.checkerId) {
        data.checkerId = userId
        data.checkerTime = nowStr
      } else if (!assigned && userRoles.includes('checker') && !approvalData.value.auditorId) {
        data.auditorId = userId
        data.auditorTime = nowStr
      }
    } else if (currentStatus === 2) {
      data.auditStatus = 2
      if (userId == approvalData.value.responsibleLeaderId && !approvalData.value.responsibleLeaderTime) {
        data.responsibleLeaderTime = nowStr
      } else if (userRoles.includes('authorize') && !approvalData.value.authorizeId) {
        data.authorizeId = userId
        data.authorizeTime = nowStr
      }
    }
  }

  try {
    const res = await updateResultApproval(data)
    if (res.code === 200) {
      actionForm.remark = ''
      actionForm.action = 'approve'

      // 重新加载数据
      await loadApproval()

      if (action === 'reject') {
        uni.showToast({ title: '驳回成功', icon: 'success' })
      } else if (Number(approvalData.value?.auditStatus) === 4) {
        uni.showToast({ title: '审批已自动批准通过', icon: 'success' })
      } else {
        uni.showToast({ title: '操作成功', icon: 'success' })
      }
    } else {
      uni.showToast({ title: '操作失败：' + (res.msg || ''), icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: '操作异常，请重试', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

// ---- 生命周期 ----
onLoad((options) => {
  approvalId.value = options?.id || ''
  if (!approvalId.value) {
    error.value = '缺少审批ID参数'
    loading.value = false
    return
  }
  loadApproval()
})
</script>

<style lang="scss" scoped>
.detail-container {
  min-height: 100vh;
  background: #f5f6fa;
}

// 导航栏
.status-bar {
  background: #304156;
}

.nav-bar {
  background: #304156;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px;
}

.nav-left, .nav-right {
  width: 60rpx;
  display: flex;
  align-items: center;
}

.nav-title {
  font-size: 17px;
  font-weight: 600;
  color: #fff;
}

// 加载/错误
.loading-wrap, .error-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120px 0;
}

.error-text {
  font-size: 14px;
  color: #f56c6c;
  margin-top: 12px;
}

.retry-btn {
  margin-top: 16px;
  padding: 8px 24px;
  background: #409eff;
  border-radius: 20px;
}

.retry-text {
  color: #fff;
  font-size: 14px;
}

// 状态头部
.status-header {
  padding: 20px 16px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.status-title {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
}

.status-desc {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

.header-0 { background: linear-gradient(135deg, #909399, #b0b3b8); }
.header-1 { background: linear-gradient(135deg, #e6a23c, #f5c76e); }
.header-2 { background: linear-gradient(135deg, #409eff, #79bbff); }
.header-3 { background: linear-gradient(135deg, #409eff, #79bbff); }
.header-4 { background: linear-gradient(135deg, #67c23a, #95d475); }
.header-5 { background: linear-gradient(135deg, #f56c6c, #fab6b6); }

// 区块
.section {
  background: #fff;
  margin: 12px;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 1rpx solid #f0f0f0;
}

.title-bar {
  width: 3px;
  height: 14px;
  background: #409eff;
  border-radius: 2px;
  flex-shrink: 0;
}

.title-text {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

// 项目信息
.info-rows {
  display: flex;
  flex-direction: column;
}

.info-row {
  display: flex;
  align-items: flex-start;
  padding: 7px 0;
  border-bottom: 1rpx solid #fafafa;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  color: #909399;
  font-size: 13px;
  width: 70px;
  flex-shrink: 0;
}

.info-value {
  color: #333;
  font-size: 13px;
  flex: 1;
}

.info-biz-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  flex: 1;
}

// 试验类型标签
.biz-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
}

.biz-tag-text { font-size: 11px; }

.biz-1 { background: #ecf5ff; .biz-tag-text { color: #409eff; } }
.biz-2 { background: #f0f9eb; .biz-tag-text { color: #67c23a; } }
.biz-3 { background: #f4f5f7; .biz-tag-text { color: #909399; } }
.biz-4 { background: #fdf6ec; .biz-tag-text { color: #e6a23c; } }
.biz-5 { background: #fef0f0; .biz-tag-text { color: #f56c6c; } }

// 时间线
.timeline {
  padding-left: 4px;
}

.timeline-item {
  display: flex;
  position: relative;
  padding-bottom: 16px;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 3px;
  z-index: 1;
}

.timeline-line {
  position: absolute;
  left: 5px;
  top: 16px;
  bottom: 0;
  width: 2px;
}

.timeline-line-none {
  display: none;
}

.dot-success { background: #67c23a; }
.dot-primary { background: #409eff; }
.dot-pending { background: #dcdfe6; }
.dot-warning { background: #e6a23c; }
.dot-danger { background: #f56c6c; }

.line-success { background: #67c23a; }
.line-pending { background: #ebeef5; }
.line-danger { background: #f56c6c; }

.timeline-content {
  flex: 1;
  margin-left: 12px;
}

.timeline-step-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.approver-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.approver-tag {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
}

.approver-tag-text {
  font-size: 12px;
}

.tag-done {
  background: #f0f9eb;
  .approver-tag-text { color: #67c23a; }
}

.tag-pending {
  background: #f4f5f7;
  .approver-tag-text { color: #909399; }
}

// 退回信息
.return-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.return-text {
  font-size: 13px;
  color: #e6a23c;
}

.return-remark {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.complete-tag {
  padding: 6px 12px;
  background: #f0f9eb;
  border-radius: 6px;
  display: inline-flex;
}

.complete-text {
  font-size: 13px;
  color: #67c23a;
  font-weight: 500;
}

.reject-tag {
  padding: 6px 12px;
  background: #fef0f0;
  border-radius: 6px;
  display: inline-flex;
}

.reject-text {
  font-size: 13px;
  color: #f56c6c;
  font-weight: 500;
}

// 成果文件
.empty-files {
  padding: 20px 0;
  text-align: center;
}

.empty-files-text {
  font-size: 13px;
  color: #c0c4cc;
}

.file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  background: #f8f9fb;
  border-radius: 8px;
  margin-bottom: 8px;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 6px;
  flex: 1;
  overflow: hidden;
}

.file-name {
  font-size: 13px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-gen-tag {
  padding: 1px 6px;
  border-radius: 3px;
  flex-shrink: 0;
}

.gen-auto {
  background: #f0f9eb;
}

.gen-manual {
  background: #fdf6ec;
}

.gen-tag-text {
  font-size: 10px;
  color: #67c23a;
}

.gen-manual .gen-tag-text {
  color: #e6a23c;
}

.file-actions {
  flex-shrink: 0;
  margin-left: 8px;
}

.no-file-tag {
  padding: 4px 8px;
  background: #f4f5f7;
  border-radius: 4px;
}

.no-file-text {
  font-size: 12px;
  color: #c0c4cc;
}

.download-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
}

.download-text {
  font-size: 13px;
  color: #409eff;
}

.download-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pdf-btn {
  background: #f0f9eb;
  border-radius: 4px;
}

.pdf-text {
  color: #67c23a;
}

// 审批操作
.action-section {
  border: 2rpx solid #faecd8;
}

.action-options {
  display: flex;
  gap: 12px;
  margin-bottom: 14px;
}

.action-option {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 12px 0;
  border-radius: 8px;
  background: #f8f9fb;
  border: 2rpx solid transparent;
}

.action-option.option-approve {
  background: #f0f9eb;
  border-color: #b3e19d;
}

.action-option.option-reject {
  background: #fef0f0;
  border-color: #fab6b6;
}

.option-text {
  font-size: 15px;
  color: #666;
}

.text-approve {
  color: #67c23a;
  font-weight: 600;
}

.text-reject {
  color: #f56c6c;
  font-weight: 600;
}

.remark-area {
  margin-bottom: 16px;
}

.remark-input {
  width: 100%;
  height: 80px;
  padding: 10px;
  border-radius: 8px;
  background: #f8f9fb;
  font-size: 14px;
  color: #333;
  box-sizing: border-box;
}

.submit-area {
  padding: 0 16px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  border-radius: 22px;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  border: none;
  line-height: 44px;
}

.btn-approve {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.btn-reject {
  background: linear-gradient(135deg, #f56c6c, #f89898);
}

.safe-bottom {
  height: 40px;
}
</style>
