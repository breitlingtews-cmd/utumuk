<template>
  <div class="approval-page">
    <!-- 加载中 -->
    <div v-if="loading" class="loading-wrap">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>

    <!-- 错误提示 -->
    <div v-else-if="error" class="error-wrap">
      <p class="error-msg">{{ error }}</p>
    </div>

    <!-- 审批内容 -->
    <div v-else-if="approvalData" class="content">
      <!-- 标题栏 -->
      <div class="header">
        <h2>成果审批详情</h2>
        <span class="status-badge" :class="'status-' + approvalData.auditStatus">
          {{ getStatusText(approvalData.auditStatus) }}
        </span>
      </div>

      <!-- 审批进度时间线 -->
      <div class="section">
        <div class="section-title">审批进度</div>
        <div class="timeline">
          <!-- 第一级 -->
          <div class="timeline-item" :class="{ active: approvalData.auditStatus >= 1, done: approvalData.auditStatus > 1 }">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-label">第一级：同级审批</div>
              <div class="approver-tags">
                <span class="tag" :class="approvalData.testerId ? 'tag-success' : 'tag-info'">
                  试验：{{ approvalData.testerName || '待确认' }}
                </span>
                <span class="tag" :class="approvalData.checkerId ? 'tag-success' : 'tag-info'">
                  校对：{{ approvalData.checkerName || '待确认' }}
                </span>
                <span class="tag" :class="approvalData.auditorId ? 'tag-success' : 'tag-info'">
                  审核：{{ approvalData.auditorName || '待确认' }}
                </span>
              </div>
            </div>
          </div>

          <!-- 第二级 -->
          <div class="timeline-item" :class="{ active: approvalData.auditStatus >= 2, done: approvalData.auditStatus > 2 }">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-label">第二级：审定</div>
              <div class="approver-tags">
                <span class="tag" :class="approvalData.reviewerId ? 'tag-success' : 'tag-info'">
                  项目负责人：{{ approvalData.reviewerName || '待审批' }}
                </span>
                <span class="tag" :class="approvalData.authorizeId ? 'tag-success' : 'tag-info'">
                  审定：{{ approvalData.authorizeName || '待审定' }}
                </span>
              </div>
            </div>
          </div>

          <!-- 第三级 -->
          <div class="timeline-item" :class="{ active: approvalData.auditStatus >= 3, done: approvalData.auditStatus >= 4 }">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-label">第三级：批准</div>
              <div class="approver-tags">
                <span class="tag" :class="approvalData.approverId ? 'tag-success' : 'tag-info'">
                  批准：{{ approvalData.approverName || '待批准' }}
                </span>
              </div>
            </div>
          </div>

          <!-- 退回信息 -->
          <div class="timeline-item warn" v-if="approvalData.auditStatus === 1 && approvalData.returnFromStatus">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-label">退回重审</div>
              <span class="tag tag-warn">
                已从{{ getReturnFromText() }}退回，需重新确认
              </span>
              <p v-if="approvalData.remark" class="remark-text">退回原因：{{ approvalData.remark }}</p>
            </div>
          </div>

          <!-- 完成 -->
          <div class="timeline-item done" v-if="approvalData.auditStatus === 4">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-label">完成</div>
              <span class="tag tag-success">审批通过，可下载成果</span>
            </div>
          </div>

          <!-- 驳回 -->
          <div class="timeline-item danger" v-if="approvalData.auditStatus === 5">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-label">驳回</div>
              <span class="tag tag-danger">已驳回</span>
              <p v-if="approvalData.remark" class="remark-text">原因：{{ approvalData.remark }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 成果文件 -->
      <div class="section" v-if="fileTree.length > 0">
        <div class="section-title">成果文件</div>
        <div class="file-list">
          <template v-for="item in fileTree" :key="item.key">
            <!-- 单文件（bt=1/2/3） -->
            <div v-if="!item.children" class="file-item">
              <span class="file-name">{{ item.label }}</span>
              <div class="file-actions">
                <button class="btn-link" @click="previewFile(item.path)">预览</button>
                <button class="btn-link" @click="downloadFile(item.path)">下载</button>
              </div>
            </div>
            <!-- 多文件（bt=4/5，按钻孔折叠） -->
            <div v-else class="file-group">
              <div class="file-group-header" @click="item.expanded = !item.expanded">
                <span class="file-group-name">{{ item.label }}</span>
                <span class="toggle-icon">{{ item.expanded ? '▲' : '▼' }}</span>
              </div>
              <div v-if="item.expanded" class="file-group-children">
                <div v-for="child in item.children" :key="child.key" class="file-item indent">
                  <span class="file-name">{{ child.label }}</span>
                  <div class="file-actions">
                    <button class="btn-link" @click="previewFile(child.path)">预览</button>
                    <button class="btn-link" @click="downloadFile(child.path)">下载</button>
                  </div>
                </div>
              </div>
            </div>
          </template>
        </div>
      </div>

      <!-- 审批操作区 -->
      <div class="section action-section" v-if="canOperate">
        <div class="section-title">审批操作</div>
        <div class="radio-group">
          <label class="radio-label">
            <input type="radio" v-model="actionForm.action" value="approve" /> 通过
          </label>
          <label class="radio-label">
            <input type="radio" v-model="actionForm.action" value="reject" /> 驳回
          </label>
        </div>
        <textarea
          v-model="actionForm.remark"
          class="remark-input"
          :placeholder="actionForm.action === 'reject' ? '请输入驳回原因' : '请输入备注（可选）'"
          rows="3"
        />
        <div class="action-buttons">
          <button class="btn btn-default" @click="loadApproval">刷新</button>
          <button class="btn btn-primary" :disabled="submitting" @click="submitAction">
            {{ submitting ? '提交中...' : (actionForm.action === 'approve' ? '确认通过' : '确认驳回') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getToken, setToken } from '@/utils/auth'
import { wxworkApprovalLogin } from '@/api/manage/login'
import { getResultApproval, updateResultApproval } from '@/api/project/soiltest/resultApproval'
import request from '@/utils/request'
import useUserStore from '@/store/modules/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const error = ref('')
const approvalData = ref(null)
const submitting = ref(false)
const approvalId = ref('')

const actionForm = reactive({
  action: 'approve',
  remark: ''
})

const BASE_URL = import.meta.env.VITE_APP_BASE_API || ''

// ---- 权限判断（复用 ApprovalDialog 逻辑） ----
const canOperate = computed(() => {
  if (!approvalData.value) return false
  const status = approvalData.value.auditStatus
  if (status === 4 || status === 5 || status === 0) return false

  const userId = userStore.id
  const userRoles = userStore.roles || []

  if (status === 1) {
    if (userRoles.includes('tester') && !approvalData.value.testerId) return true
    if (userRoles.includes('verification') && !approvalData.value.checkerId) return true
    if (userRoles.includes('checker') && !approvalData.value.auditorId) return true
    return false
  }
  if (status === 2) {
    if (userRoles.includes('authorize') && !approvalData.value.authorizeId) return true
    return false
  }
  if (status === 3) {
    return userRoles.includes('approve') && !approvalData.value.approverId
  }
  return false
})

// ---- 成果文件树 ----
const fileTree = computed(() => {
  if (!approvalData.value || !approvalData.value.resultFilePath) return []
  try {
    const map = JSON.parse(approvalData.value.resultFilePath)
    const result = []
    for (const [bt, value] of Object.entries(map)) {
      if (isMultiFile(bt)) {
        // value 是 { zkCode: { sampCode: path } }
        let parsed = value
        if (typeof value === 'string') {
          try { parsed = JSON.parse(value) } catch { continue }
        }
        for (const [zkCode, samples] of Object.entries(parsed)) {
          const children = []
          for (const [sampCode, filePath] of Object.entries(samples)) {
            children.push({ key: `${bt}-${zkCode}-${sampCode}`, label: sampCode, path: filePath })
          }
          result.push({ key: `${bt}-${zkCode}`, label: zkCode, children, expanded: false })
        }
      } else {
        result.push({ key: bt, label: getBizTypeName(bt), path: value })
      }
    }
    return result
  } catch {
    return []
  }
})

function isMultiFile(bt) {
  return bt === '4' || bt === '5'
}

function getBizTypeName(bt) {
  const names = { '1': '岩土试验', '2': '岩石单轴', '3': '岩石点荷载', '4': '水腐蚀性', '5': '土可溶盐' }
  return names[bt] || bt
}

function resolveFileUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `${BASE_URL}/profile${path}`
}

function previewFile(path) {
  window.open(resolveFileUrl(path), '_blank')
}

function downloadFile(path) {
  const url = resolveFileUrl(path)
  const a = document.createElement('a')
  a.href = url
  a.download = url.split('/').pop()
  a.click()
}

// ---- 状态文字 ----
function getStatusText(status) {
  const map = { 0: '待提交', 1: '同级审批中', 2: '待审定', 3: '待批准', 4: '已通过', 5: '已驳回' }
  return map[status] ?? '未知'
}

function getReturnFromText() {
  const from = approvalData.value?.returnFromStatus
  if (from === 2) return '第二级（审定）'
  if (from === 3) return '第三级（批准）'
  return '上一级'
}

// ---- 数据加载 ----
async function loadUserInfo() {
  await userStore.getInfo()
}

async function loadApproval() {
  try {
    const res = await getResultApproval(approvalId.value)
    if (res.code === 200) {
      approvalData.value = res.data
    } else {
      error.value = '加载审批数据失败：' + res.msg
    }
  } catch (e) {
    error.value = '加载审批数据异常'
  }
}

// ---- 审批提交（复用 ApprovalDialog 逻辑） ----
async function submitAction() {
  submitting.value = true
  const currentStatus = approvalData.value.auditStatus
  const data = {
    id: approvalData.value.id,
    remark: actionForm.remark
  }

  const now = new Date()
  const pad = (n) => n.toString().padStart(2, '0')
  const nowStr = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`

  const userRoles = userStore.roles || []
  const userId = userStore.id

  if (actionForm.action === 'reject') {
    data.auditStatus = 1
    if (currentStatus === 2) data.returnFromStatus = 2
    else if (currentStatus === 3) data.returnFromStatus = 3
    data.testerId = null
    data.testerTime = null
    data.checkerId = null
    data.checkerTime = null
    data.auditorId = null
    data.auditorTime = null
  } else {
    data.auditStatus = currentStatus
    if (currentStatus === 1) {
      if (userRoles.includes('tester') && !approvalData.value.testerId) {
        data.testerId = userId
        data.testerTime = nowStr
      } else if (userRoles.includes('verification') && !approvalData.value.checkerId) {
        data.checkerId = userId
        data.checkerTime = nowStr
      } else if (userRoles.includes('checker') && !approvalData.value.auditorId) {
        data.auditorId = userId
        data.auditorTime = nowStr
      }
    } else if (currentStatus === 2) {
      if (userRoles.includes('authorize') && !approvalData.value.authorizeId) {
        data.authorizeId = userId
        data.authorizeTime = nowStr
      }
    } else if (currentStatus === 3) {
      if (userRoles.includes('approve') && !approvalData.value.approverId) {
        data.approverId = userId
        data.approverTime = nowStr
      }
    }
  }

  try {
    const res = await updateResultApproval(data)
    if (res.code === 200) {
      alert(actionForm.action === 'reject' ? '驳回成功' : '操作成功')
      actionForm.remark = ''
      actionForm.action = 'approve'
      await loadApproval()
    } else {
      alert('操作失败：' + res.msg)
    }
  } catch {
    alert('操作异常，请重试')
  } finally {
    submitting.value = false
  }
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
    if (getToken()) {
      // 已有 token，直接加载
      await loadUserInfo()
      await loadApproval()
    } else if (code) {
      // 有 code，静默登录换 token
      const res = await wxworkApprovalLogin(code)
      setToken(res.token)
      userStore.token = res.token
      await loadUserInfo()
      await loadApproval()
      // 去掉 code 参数，避免重复使用
      router.replace({ path: '/wxwork/approval', query: { id: approvalId.value } })
    } else {
      // 无 token 无 code：发起静默 OAuth2
      const res = await request({ url: '/wxwork/approvalOAuthUrl', method: 'get', params: { id: approvalId.value } })
      window.location.href = res.url
      return
    }
  } catch (e) {
    error.value = e.message || '登录失败，请重试'
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
* { box-sizing: border-box; }

.approval-page {
  min-height: 100vh;
  background: #f5f6fa;
  font-size: 14px;
  color: #303133;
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

.loading-spinner {
  width: 36px;
  height: 36px;
  border: 3px solid #e4e7ed;
  border-top-color: #409eff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin { to { transform: rotate(360deg); } }

.error-msg { color: #f56c6c; font-size: 15px; }

.content { padding: 0 0 20px; }

.header {
  background: #409eff;
  color: #fff;
  padding: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header h2 { margin: 0; font-size: 17px; font-weight: 600; }

.status-badge {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  background: rgba(255,255,255,0.25);
}

.status-1 { background: #e6a23c; }
.status-2 { background: #909399; }
.status-3 { background: #6f58e8; }
.status-4 { background: #67c23a; }
.status-5 { background: #f56c6c; }

.section {
  background: #fff;
  margin: 12px;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 14px;
  padding-bottom: 8px;
  border-bottom: 2px solid #409eff;
}

/* Timeline */
.timeline { padding-left: 8px; }

.timeline-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  position: relative;
}

.timeline-item:not(:last-child)::after {
  content: '';
  position: absolute;
  left: 7px;
  top: 16px;
  height: calc(100% + 8px);
  width: 2px;
  background: #e4e7ed;
}

.timeline-item.active::after, .timeline-item.done::after { background: #67c23a; }

.timeline-dot {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #e4e7ed;
  border: 2px solid #c0c4cc;
  flex-shrink: 0;
  margin-top: 2px;
  z-index: 1;
}

.timeline-item.active .timeline-dot { background: #409eff; border-color: #409eff; }
.timeline-item.done .timeline-dot { background: #67c23a; border-color: #67c23a; }
.timeline-item.warn .timeline-dot { background: #e6a23c; border-color: #e6a23c; }
.timeline-item.danger .timeline-dot { background: #f56c6c; border-color: #f56c6c; }

.timeline-content { flex: 1; }

.timeline-label {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
}

.approver-tags { display: flex; flex-wrap: wrap; gap: 6px; }

.tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 4px;
  font-size: 12px;
}

.tag-info { background: #f4f4f5; color: #909399; }
.tag-success { background: #f0f9eb; color: #67c23a; border: 1px solid #c2e7b0; }
.tag-warn { background: #fdf6ec; color: #e6a23c; border: 1px solid #f5dab1; }
.tag-danger { background: #fef0f0; color: #f56c6c; border: 1px solid #fbc4c4; }

.remark-text { margin: 6px 0 0; color: #606266; font-size: 12px; }

/* Files */
.file-list { display: flex; flex-direction: column; gap: 10px; }

.file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  background: #f5f7fa;
  border-radius: 6px;
}

.file-item.indent { margin-left: 12px; }

.file-name { flex: 1; font-size: 13px; color: #303133; word-break: break-all; }

.file-actions { display: flex; gap: 12px; flex-shrink: 0; margin-left: 8px; }

.btn-link {
  background: none;
  border: none;
  color: #409eff;
  font-size: 13px;
  cursor: pointer;
  padding: 0;
}

.file-group-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: #ecf5ff;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 600;
  font-size: 13px;
  color: #409eff;
}

.file-group-children { padding: 8px 0 0; display: flex; flex-direction: column; gap: 8px; }

/* Action form */
.action-section { }

.radio-group { display: flex; gap: 24px; margin-bottom: 12px; }

.radio-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  cursor: pointer;
}

.remark-input {
  width: 100%;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  padding: 8px 12px;
  font-size: 14px;
  resize: none;
  outline: none;
  color: #303133;
  margin-bottom: 14px;
}

.remark-input:focus { border-color: #409eff; }

.action-buttons { display: flex; gap: 12px; justify-content: flex-end; }

.btn {
  padding: 9px 24px;
  border-radius: 6px;
  font-size: 14px;
  border: none;
  cursor: pointer;
  font-weight: 500;
}

.btn:disabled { opacity: 0.6; cursor: not-allowed; }

.btn-default { background: #f4f4f5; color: #606266; }
.btn-primary { background: #409eff; color: #fff; }
</style>
