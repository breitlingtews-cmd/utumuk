<template>
  <div class="approval-page">

    <!-- 加载中 -->
    <div v-if="loading" class="loading-wrap">
      <el-icon class="spinning" :size="36" color="#409eff"><Loading /></el-icon>
      <p style="color:#909399">加载中...</p>
    </div>

    <!-- 错误提示 -->
    <div v-else-if="error" class="error-wrap">
      <el-result icon="error" :title="error" />
    </div>

    <!-- 审批内容 -->
    <div v-else-if="approvalData" class="content">

      <!-- 顶部标题栏 -->
      <div class="page-header">
        <span class="page-title">成果审批详情</span>
        <el-tag :type="getStatusTagType(approvalData.auditStatus)" size="small" effect="dark">
          {{ getStatusText(approvalData.auditStatus) }}
        </el-tag>
      </div>

      <!-- 项目信息 -->
      <div class="section project-info" v-if="projectInfo">
        <div class="info-row">
          <span class="info-label">项目名称</span>
          <span class="info-value">{{ projectInfo.projectName || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">提交人</span>
          <span class="info-value">{{ approvalData.submitterName || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">提交时间</span>
          <span class="info-value">{{ approvalData.submitTime || '-' }}</span>
        </div>
      </div>

      <!-- 审批进度 -->
      <div class="section">
        <div class="section-title">审批进度</div>
        <el-timeline>
          <el-timeline-item
            :type="getTimelineType(0)"
            :hollow="approvalData.auditStatus < 0"
            timestamp="提交人确认"
          >
            <div class="approver-tags">
              <el-tag size="small" :type="approvalData.auditStatus > 0 ? 'success' : 'info'">
                提交人：{{ approvalData.submitterName || '待确认' }}
              </el-tag>
            </div>
          </el-timeline-item>
          <!-- 第一级 -->
          <el-timeline-item
            :type="getTimelineType(1)"
            :hollow="approvalData.auditStatus < 1"
            timestamp="第一级：同级审批"
          >
            <div class="approver-tags">
              <el-tag
                v-for="role in requiredTesterRoles"
                :key="role.key"
                size="small"
                :type="approvalData[role.idField] ? 'success' : 'info'"
              >
                {{ role.label }}：{{ approvalData[role.nameField] || '待确认' }}
              </el-tag>
              <el-tag size="small" :type="approvalData.checkerId ? 'success' : 'info'">
                校对：{{ approvalData.checkerName || '待确认' }}
              </el-tag>
              <el-tag size="small" :type="approvalData.auditorId ? 'success' : 'info'">
                审核：{{ approvalData.auditorName || '待确认' }}
              </el-tag>
            </div>
          </el-timeline-item>

          <!-- 第二级 -->
          <el-timeline-item
            :type="getTimelineType(2)"
            :hollow="approvalData.auditStatus < 2"
            timestamp="第二级：负责人/审定"
          >
            <div class="approver-tags">
              <el-tag size="small" :type="approvalData.reviewerId ? 'success' : 'info'">
                项目负责人：{{ getAutoProjectLeaderText(approvalData) }}
              </el-tag>
              <el-tag size="small" :type="approvalData.responsibleLeaderTime ? 'success' : 'info'">
                {{ getResponsibleLeaderLabel(approvalData) }}：{{ approvalData.responsibleLeaderName || '待审批' }}
              </el-tag>
              <el-tag size="small" :type="approvalData.authorizeId ? 'success' : 'info'">
                审定：{{ approvalData.authorizeName || '待审定' }}
              </el-tag>
            </div>
          </el-timeline-item>

          <!-- 第三级 -->
          <el-timeline-item
            :type="getTimelineType(3)"
            :hollow="approvalData.auditStatus < 3"
            timestamp="第三级：批准"
          >
            <div class="approver-tags">
              <el-tag size="small" :type="approvalData.approverId ? 'success' : 'info'">
                批准：{{ getAutoApproverText(approvalData) }}
              </el-tag>
            </div>
          </el-timeline-item>

          <!-- 退回重审 -->
          <el-timeline-item
            v-if="approvalData.auditStatus === 1 && approvalData.returnFromStatus"
            type="warning"
            timestamp="退回重审"
          >
            <el-tag type="warning" size="small">
              已从{{ getReturnFromText() }}退回，需重新确认
            </el-tag>
            <p v-if="approvalData.remark" class="remark-text">退回原因：{{ approvalData.remark }}</p>
          </el-timeline-item>

          <!-- 完成 -->
          <el-timeline-item v-if="approvalData.auditStatus === 4" type="success" timestamp="完成">
            <el-tag type="success" size="small">审批通过，可下载成果</el-tag>
          </el-timeline-item>

          <!-- 驳回 -->
          <el-timeline-item v-if="approvalData.auditStatus === 5" type="danger" timestamp="驳回">
            <el-tag type="danger" size="small">已驳回</el-tag>
            <p v-if="approvalData.remark" class="remark-text">原因：{{ approvalData.remark }}</p>
          </el-timeline-item>
        </el-timeline>
      </div>

      <!-- 成果文件 -->
      <div class="section">
        <div class="section-title">成果文件</div>
        <div v-if="fileTree.length === 0" class="file-empty">暂无成果文件</div>
        <template v-else v-for="item in fileTree" :key="item.key">
          <div class="file-item">
            <div class="file-name">
              {{ item.label }}
              <el-tag v-if="item.genTag" size="small" :type="item.genTag === '自动生成' ? 'success' : 'warning'" style="margin-left:6px">{{ item.genTag }}</el-tag>
            </div>
            <div class="file-actions">
              <el-tag v-if="!item.path" size="small" type="info">暂无成果</el-tag>
              <template v-else>
                <el-button type="primary" link size="small" @click="downloadFile(item.path)">预览</el-button>
                <el-button
                  v-if="canPreviewResultPdf"
                  type="success"
                  link
                  size="small"
                  :loading="isExportingPdf(item.key)"
                  @click="previewResultPdf(item)"
                >成果预览</el-button>
              </template>
            </div>
          </div>
        </template>
      </div>

      <!-- 审批操作 -->
      <div class="section" v-if="canOperate">
        <div class="section-title">审批操作</div>
        <el-form :model="actionForm" label-width="80px">
          <el-form-item label="审批意见">
            <el-radio-group v-model="actionForm.action">
              <el-radio label="approve">通过</el-radio>
              <el-radio label="reject">驳回</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="备注">
            <el-input
              v-model="actionForm.remark"
              type="textarea"
              :rows="3"
              :placeholder="actionForm.action === 'reject' ? '请输入驳回原因' : '请输入备注（可选）'"
            />
          </el-form-item>
          <el-form-item>
            <el-button @click="loadApproval">刷新</el-button>
            <el-button type="primary" :loading="submitting" @click="submitAction">
              {{ actionForm.action === 'approve' ? '确认通过' : '确认驳回' }}
            </el-button>
          </el-form-item>
        </el-form>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { wxworkApprovalLogin } from '@/api/manage/login'
import { getResultApproval, updateResultApproval, exportResultPdf } from '@/api/project/soiltest/resultApproval'
import { getProjectInfo } from '@/api/project/projectinfo'
import request, { isRelogin } from '@/utils/request'
import { getRequiredTesterRoles } from '@/utils/testerRole'
import useUserStore from '@/store/modules/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const error = ref('')
const approvalData = ref(null)
const submitting = ref(false)
const approvalId = ref('')
const exportingPdfMap = ref({})

const actionForm = reactive({ action: 'approve', remark: '' })

const projectInfo = ref(null)
const AUTH_SESSION_PREFIX = 'wxworkApprovalAuthed:'
const OAUTH_RETRY_PREFIX = 'wxworkApprovalOAuthRetry:'

const canPreviewResultPdf = computed(() => Number(approvalData.value?.auditStatus) === 4)

// ---- 权限判断 ----
// 当前审批按业务类型动态确定的试验角色集合（土工/岩石/水工）
const requiredTesterRoles = computed(() => getRequiredTesterRoles(approvalData.value?.businessType))

const canOperate = computed(() => {
  if (!approvalData.value) return false
  const status = approvalData.value.auditStatus
  if (status === 4 || status === 5 || status === 0) return false
  const userRoles = userStore.roles || []
  const userId = userStore.id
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

// ---- 成果文件树 ----
const bizNames = { '1': '岩土试验', '2': '岩石单轴', '3': '岩石点荷载', '4': '水腐蚀性', '5': '土可溶盐', '6': '抗剪曲线', '7': 'e-P/e-logP曲线' }

const fileTree = computed(() => {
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

// ---- 工具函数 ----
function getStatusText(status) {
  return { 0: '待提交人确认', 1: '同级审批中', 2: '负责人/审定中', 3: '系统自动批准中', 4: '已通过', 5: '已驳回' }[status] ?? '未知'
}

function getStatusTagType(status) {
  return { 0: 'info', 1: 'warning', 2: '', 3: '', 4: 'success', 5: 'danger' }[status] ?? 'info'
}

function getTimelineType(level) {
  const status = approvalData.value?.auditStatus
  if (status === 5) return 'danger'
  if (level === 0) return status > 0 ? 'success' : 'primary'
  if (status > level) return 'success'
  if (status === level) return 'primary'
  return 'info'
}

function getReturnFromText() {
  const from = approvalData.value?.returnFromStatus
  if (from === 2) return '第二级（负责人/审定）'
  if (from === 3) return '第三级（批准）'
  return '上一级'
}

function getResponsibleLeaderLabel(row) {
  return row?.responsibleLeaderType === 'site' ? '现场负责人' : '专业负责人'
}

function getAutoProjectLeaderText(row) {
  if (!row?.reviewerId) return '待自动通过'
  return row.reviewerName ? `${row.reviewerName}（系统自动审批通过）` : '系统自动审批通过'
}

function getAutoApproverText(row) {
  if (!row?.approverId) {
    return Number(row?.auditStatus) === 3 ? '待系统自动批准' : '待批准'
  }
  return row.approverName ? `${row.approverName}（系统自动批准通过）` : '系统自动批准通过'
}

function resolveFileUrl(path) {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  if (path.startsWith('/profile')) return path
  return import.meta.env.VITE_APP_BASE_API + path
}

function downloadFile(path) {
  const url = resolveFileUrl(path)
  const a = document.createElement('a')
  a.href = url
  a.download = url.split('/').pop()
  a.click()
}

function getExportPdfKey(businessType) {
  return `${approvalData.value?.id || ''}_${businessType}`
}

function isExportingPdf(businessType) {
  return !!exportingPdfMap.value[getExportPdfKey(businessType)]
}

async function previewResultPdf(item) {
  if (!approvalData.value?.id || !item?.key) {
    ElMessage.warning('未找到成果记录')
    return
  }
  if (!canPreviewResultPdf.value) {
    ElMessage.warning('审批完成后才能预览成果PDF')
    return
  }

  const key = getExportPdfKey(item.key)
  if (exportingPdfMap.value[key]) return

  exportingPdfMap.value[key] = true
  ElMessage.info('正在生成成果PDF，请稍后...')

  let previewWindow = null
  try {
    previewWindow = window.open('', '_blank')
  } catch (e) {
    previewWindow = null
  }

  try {
    const res = await exportResultPdf({
      approvalId: approvalData.value.id,
      businessType: item.key,
      _t: Date.now()
    })
    if (res.code === 200 && res.data) {
      const pdfUrl = appendNoCacheParam(resolveFileUrl(res.data))
      if (previewWindow) {
        previewWindow.location.href = pdfUrl
      } else {
        window.location.href = pdfUrl
      }
      ElMessage.success('成果PDF生成成功')
      if (res.warning) ElMessage.warning(res.warning)
    } else {
      if (previewWindow) previewWindow.close()
      ElMessage.error(res.msg || '成果PDF生成失败')
    }
  } catch (e) {
    if (previewWindow) previewWindow.close()
    console.error('成果PDF预览失败:', e)
    ElMessage.error(e?.msg || e?.message || '成果PDF预览失败')
  } finally {
    exportingPdfMap.value[key] = false
  }
}

function appendNoCacheParam(url) {
  if (!url) return ''
  const separator = url.includes('?') ? '&' : '?'
  return `${url}${separator}_preview=${Date.now()}`
}

// ---- 数据加载 ----
async function loadApproval(options = {}) {
  try {
    const res = await getResultApproval(approvalId.value)
    if (res.code === 200) {
      if (!res.data) {
        error.value = '成果审批流程已删除'
        return
      }
      approvalData.value = res.data
      // 加载审批数据后，再请求项目信息
      if (res.data?.projectId) {
        try {
          const pRes = await getProjectInfo(res.data.projectId)
          if (pRes.code === 200) projectInfo.value = pRes.data
        } catch (e) {
          console.warn('获取项目信息失败:', e)
        }
      }
    } else {
      error.value = '加载审批数据失败：' + res.msg
    }
  } catch (e) {
    error.value = getErrorMessage(e, '加载审批数据异常')
    if (options.throwOnError) throw e
  }
}

// ---- 审批提交 ----
async function submitAction() {
  submitting.value = true
  const currentStatus = approvalData.value.auditStatus
  const now = new Date()
  const pad = (n) => n.toString().padStart(2, '0')
  const nowStr = `${now.getFullYear()}-${pad(now.getMonth()+1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
  const userRoles = userStore.roles || []
  const userId = userStore.id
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
      if (!assigned && userRoles.includes('verification') && !approvalData.value.checkerId) { data.checkerId = userId; data.checkerTime = nowStr }
      else if (!assigned && userRoles.includes('checker') && !approvalData.value.auditorId) { data.auditorId = userId; data.auditorTime = nowStr }
    } else if (currentStatus === 2) {
      if (userId == approvalData.value.responsibleLeaderId && !approvalData.value.responsibleLeaderTime) { data.responsibleLeaderTime = nowStr }
      else if (userRoles.includes('authorize') && !approvalData.value.authorizeId) { data.authorizeId = userId; data.authorizeTime = nowStr }
    }
  }

  try {
    const res = await updateResultApproval(data)
    if (res.code === 200) {
      actionForm.remark = ''
      actionForm.action = 'approve'
      loading.value = true
      await loadApproval()
      loading.value = false
      if (action === 'reject') {
        ElMessage.success('驳回成功')
      } else if (Number(approvalData.value?.auditStatus) === 4) {
        ElMessage.success('审批已自动批准通过')
      } else {
        ElMessage.success('操作成功')
      }
    } else {
      ElMessage.error('操作失败：' + res.msg)
    }
  } catch { ElMessage.error('操作异常，请重试') }
  finally { submitting.value = false }
}

function getApprovalAuthKey() {
  return `${AUTH_SESSION_PREFIX}${approvalId.value}`
}

function getOAuthRetryKey() {
  return `${OAUTH_RETRY_PREFIX}${approvalId.value}`
}

function getSessionItem(key) {
  try { return window.sessionStorage.getItem(key) } catch { return null }
}

function setSessionItem(key, value) {
  try { window.sessionStorage.setItem(key, value) } catch {}
}

function removeSessionItem(key) {
  try { window.sessionStorage.removeItem(key) } catch {}
}

function isApprovalSessionAuthed() {
  return getSessionItem(getApprovalAuthKey()) === '1'
}

function markApprovalSessionAuthed() {
  setSessionItem(getApprovalAuthKey(), '1')
  removeSessionItem(getOAuthRetryKey())
}

function clearApprovalSessionAuth() {
  removeSessionItem(getApprovalAuthKey())
}

function canRetryOAuthAfterCodeFailure() {
  const key = getOAuthRetryKey()
  const retryCount = Number(getSessionItem(key) || '0')
  if (retryCount >= 1) return false
  setSessionItem(key, String(retryCount + 1))
  return true
}

function clearApprovalToken() {
  removeToken()
  userStore.token = ''
  userStore.id = ''
  userStore.name = ''
  userStore.roles = []
  userStore.permissions = []
}

function getErrorMessage(e, fallback) {
  if (!e) return fallback
  if (typeof e === 'string') return e
  return e.message || e.msg || fallback
}

async function withoutReloginPrompt(fn) {
  const prev = isRelogin.show
  isRelogin.show = true
  try {
    return await fn()
  } finally {
    isRelogin.show = prev
  }
}

async function redirectToApprovalOAuth() {
  clearApprovalToken()
  clearApprovalSessionAuth()
  const res = await request({
    url: '/wxwork/approvalOAuthUrl',
    method: 'get',
    params: { id: approvalId.value },
    headers: { isToken: false }
  })
  if (res.code === 200 && res.url) {
    window.location.replace(res.url)
    return true
  }
  throw new Error(res.msg || '获取企业微信授权地址失败')
}

async function loginByWxworkCode(code) {
  clearApprovalToken()
  const res = await wxworkApprovalLogin(code)
  setToken(res.token)
  userStore.token = res.token
  await withoutReloginPrompt(() => userStore.getInfo())
  markApprovalSessionAuthed()
  await router.replace({ path: '/wxwork/approval', query: { id: approvalId.value } })
}

async function loadApprovalWithCurrentToken() {
  await withoutReloginPrompt(async () => {
    await userStore.getInfo()
    await loadApproval({ throwOnError: true })
  })
}

// ---- 自动登录流程 ----
onMounted(async () => {
  approvalId.value = route.query.id
  if (!approvalId.value) {
    error.value = '缺少审批ID参数'
    loading.value = false
    return
  }

  const code = route.query.code
  try {
    error.value = ''
    if (code) {
      try {
        await loginByWxworkCode(code)
      } catch (e) {
        if (canRetryOAuthAfterCodeFailure()) {
          await redirectToApprovalOAuth()
          return
        }
        throw e
      }
    } else if (getToken() && isApprovalSessionAuthed()) {
      try {
        await loadApprovalWithCurrentToken()
        return
      } catch (e) {
        await redirectToApprovalOAuth()
        return
      }
    } else {
      await redirectToApprovalOAuth()
      return
    }

    await withoutReloginPrompt(() => loadApproval({ throwOnError: true }))
  } catch (e) {
    error.value = getErrorMessage(e, '登录失败，请重试')
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.approval-page {
  min-height: 100vh;
  background: #f0f2f5;
  font-size: 14px;
  padding-bottom: 40px;
}

.loading-wrap, .error-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 16px;
}

.spinning {
  animation: spin 0.8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

.content { padding: 0 0 24px; }

/* 顶部标题栏：与系统侧边栏/顶栏同色 */
.page-header {
  background: #304156;
  padding: 14px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,0,0,0.2);
}

.page-title {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
}

/* 卡片区块 */
.section {
  background: #fff;
  margin: 12px;
  border-radius: 4px;
  padding: 16px;
  border: 1px solid #ebeef5;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title::before {
  content: '';
  display: inline-block;
  width: 3px;
  height: 14px;
  background: #409eff;
  border-radius: 2px;
  flex-shrink: 0;
}

.approver-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.remark-text {
  margin: 6px 0 0;
  color: #909399;
  font-size: 12px;
}

/* 项目信息 */
.project-info {
  padding: 12px 16px;
}

.info-row {
  display: flex;
  align-items: baseline;
  padding: 6px 0;
  border-bottom: 1px solid #f5f7fa;
  font-size: 13px;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  color: #909399;
  flex-shrink: 0;
  width: 64px;
}

.info-value {
  color: #303133;
  flex: 1;
}

/* 成果文件 */
.file-empty {
  color: #909399;
  font-size: 13px;
  text-align: center;
  padding: 16px 0;
}

.file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 9px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  border: 1px solid #ebeef5;
  margin-bottom: 8px;
}

.file-name {
  flex: 1;
  font-size: 13px;
  color: #606266;
  word-break: break-all;
}

.file-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 4px;
  flex-shrink: 0;
  margin-left: 8px;
}

</style>
