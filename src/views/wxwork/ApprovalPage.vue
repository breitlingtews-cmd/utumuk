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
          <!-- 第一级 -->
          <el-timeline-item
            :type="getTimelineType(1)"
            :hollow="approvalData.auditStatus < 1"
            timestamp="第一级：同级审批"
          >
            <div class="approver-tags">
              <el-tag size="small" :type="approvalData.testerId ? 'success' : 'info'">
                试验：{{ approvalData.testerName || '待确认' }}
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
            timestamp="第二级：审定"
          >
            <div class="approver-tags">
              <el-tag size="small" :type="approvalData.reviewerId ? 'success' : 'info'">
                项目负责人：{{ approvalData.reviewerName || '待审批' }}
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
                批准：{{ approvalData.approverName || '待批准' }}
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
          <!-- 单文件（bt=1/2/3） -->
          <div v-if="!item.children" class="file-item">
            <div class="file-name">
              {{ item.label }}
              <el-tag v-if="item.genTag" size="small" :type="item.genTag === '自动生成' ? 'success' : 'warning'" style="margin-left:6px">{{ item.genTag }}</el-tag>
            </div>
            <div class="file-actions">
              <el-tag v-if="!item.path" size="small" type="info">暂无成果</el-tag>
              <el-button v-else type="primary" link size="small" @click="downloadFile(item.path)">预览</el-button>
            </div>
          </div>
          <!-- 业务类型分组（bt=4/5，两级折叠：业务类型 → 钻孔 → 取样） -->
          <div v-else class="file-group">
            <el-collapse>
              <el-collapse-item :name="item.key" :disabled="item.children.length === 0">
                <template #title>
                  <span class="group-title">
                    {{ item.label }}
                    <el-tag v-if="item.genTag" size="small" :type="item.genTag === '自动生成' ? 'success' : 'warning'" style="margin-left:6px">{{ item.genTag }}</el-tag>
                    <el-tag v-if="item.children.length === 0" size="small" type="info" style="margin-left:6px">暂无成果</el-tag>
                  </span>
                </template>
                <el-collapse v-for="sub in item.children" :key="sub.key" class="sub-collapse">
                  <el-collapse-item :name="sub.key">
                    <template #title>
                      <span class="sub-title">{{ sub.label }}</span>
                    </template>
                    <div v-for="child in sub.children" :key="child.key" class="file-item indent">
                      <span class="file-name">{{ child.label }}</span>
                      <div class="file-actions">
                        <el-button type="primary" link size="small" @click="downloadFile(child.path)">预览</el-button>
                      </div>
                    </div>
                  </el-collapse-item>
                </el-collapse>
              </el-collapse-item>
            </el-collapse>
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
import { Loading, ArrowDown, ArrowUp } from '@element-plus/icons-vue'
import { getToken, setToken } from '@/utils/auth'
import { wxworkApprovalLogin } from '@/api/manage/login'
import { getResultApproval, updateResultApproval } from '@/api/project/soiltest/resultApproval'
import { getProjectInfo } from '@/api/project/projectinfo'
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

const actionForm = reactive({ action: 'approve', remark: '' })

const expandedKeys = reactive({})
const projectInfo = ref(null)

// ---- 权限判断 ----
const canOperate = computed(() => {
  if (!approvalData.value) return false
  const status = approvalData.value.auditStatus
  if (status === 4 || status === 5 || status === 0) return false
  const userRoles = userStore.roles || []
  const userId = userStore.id
  if (status === 1) {
    if (userRoles.includes('tester') && !approvalData.value.testerId) return true
    if (userRoles.includes('verification') && !approvalData.value.checkerId) return true
    if (userRoles.includes('checker') && !approvalData.value.auditorId) return true
    return false
  }
  if (status === 2) {
    const pInfo = projectInfo.value || {}
    if ((userId == pInfo.firstLeader || userId == pInfo.secondLeader) && !approvalData.value.reviewerId) return true
    if (userRoles.includes('authorize') && !approvalData.value.authorizeId) return true
    return false
  }
  if (status === 3) {
    return userRoles.includes('approve') && !approvalData.value.approverId
  }
  return false
})

// ---- 成果文件树 ----
const bizNames = { '1': '岩土试验', '2': '岩石单轴', '3': '岩石点荷载', '4': '水腐蚀性', '5': '土易溶盐' }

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
      if (bt === '4' || bt === '5') {
        if (!value) {
          result.push({ key: bt, label: bizNames[bt] || bt, genTag, children: [] })
          continue
        }
        try {
          let parsed = typeof value === 'string' ? JSON.parse(value) : value
          const zkChildren = []
          for (const [zkCode, samples] of Object.entries(parsed)) {
            const sampChildren = Object.entries(samples).map(([sampCode, filePath]) => ({
              key: `${bt}-${zkCode}-${sampCode}`, label: sampCode, path: filePath
            }))
            zkChildren.push({ key: `${bt}-${zkCode}`, label: zkCode, children: sampChildren })
          }
          result.push({ key: bt, label: bizNames[bt] || bt, genTag, children: zkChildren })
        } catch {
          result.push({ key: bt, label: bizNames[bt] || bt, genTag, children: [] })
        }
      } else {
        result.push({ key: bt, label: bizNames[bt] || bt, genTag, path: value })
      }
    }
    return result
  } catch { return [] }
})

function toggleExpand(key) {
  expandedKeys[key] = !expandedKeys[key]
}

// ---- 工具函数 ----
function getStatusText(status) {
  return { 0: '待提交', 1: '同级审批中', 2: '待审定', 3: '待批准', 4: '已通过', 5: '已驳回' }[status] ?? '未知'
}

function getStatusTagType(status) {
  return { 0: 'info', 1: 'warning', 2: '', 3: '', 4: 'success', 5: 'danger' }[status] ?? 'info'
}

function getTimelineType(level) {
  const status = approvalData.value?.auditStatus
  if (status === 5) return 'danger'
  if (status > level) return 'success'
  if (status === level) return 'primary'
  return 'info'
}

function getReturnFromText() {
  const from = approvalData.value?.returnFromStatus
  if (from === 2) return '第二级（审定）'
  if (from === 3) return '第三级（批准）'
  return '上一级'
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

// ---- 数据加载 ----
async function loadApproval() {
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
  } catch { error.value = '加载审批数据异常' }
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
  const data = { id: approvalData.value.id, remark: actionForm.remark }

  if (actionForm.action === 'reject') {
    data.auditStatus = 1
    if (currentStatus === 2) data.returnFromStatus = 2
    else if (currentStatus === 3) data.returnFromStatus = 3
    data.testerId = null; data.testerTime = null
    data.checkerId = null; data.checkerTime = null
    data.auditorId = null; data.auditorTime = null
  } else {
    data.auditStatus = currentStatus
    if (currentStatus === 1) {
      if (userRoles.includes('tester') && !approvalData.value.testerId) { data.testerId = userId; data.testerTime = nowStr }
      else if (userRoles.includes('verification') && !approvalData.value.checkerId) { data.checkerId = userId; data.checkerTime = nowStr }
      else if (userRoles.includes('checker') && !approvalData.value.auditorId) { data.auditorId = userId; data.auditorTime = nowStr }
    } else if (currentStatus === 2) {
      const pInfo = projectInfo.value || {}
      if ((userId == pInfo.firstLeader || userId == pInfo.secondLeader) && !approvalData.value.reviewerId) { data.reviewerId = userId; data.reviewerTime = nowStr }
      else if (userRoles.includes('authorize') && !approvalData.value.authorizeId) { data.authorizeId = userId; data.authorizeTime = nowStr }
    } else if (currentStatus === 3) {
      if (userRoles.includes('approve') && !approvalData.value.approverId) { data.approverId = userId; data.approverTime = nowStr }
    }
  }

  try {
    const res = await updateResultApproval(data)
    if (res.code === 200) {
      ElMessage.success(actionForm.action === 'reject' ? '驳回成功' : '操作成功')
      actionForm.remark = ''
      actionForm.action = 'approve'
      loading.value = true
      await loadApproval()
      loading.value = false
    } else {
      ElMessage.error('操作失败：' + res.msg)
    }
  } catch { ElMessage.error('操作异常，请重试') }
  finally { submitting.value = false }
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
      await userStore.getInfo()
    } else if (code) {
      const res = await wxworkApprovalLogin(code)
      setToken(res.token)
      userStore.token = res.token
      await userStore.getInfo()
      router.replace({ path: '/wxwork/approval', query: { id: approvalId.value } })
    } else {
      const res = await request({ url: '/wxwork/approvalOAuthUrl', method: 'get', params: { id: approvalId.value } })
      window.location.href = res.url
      return
    }

    // 登录成功后，再请求需要鉴权的接口
    await loadApproval()

  } catch (e) {
    error.value = e.message || '登录失败，请重试'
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

.file-item.indent {
  margin-left: 16px;
}

.file-name {
  flex: 1;
  font-size: 13px;
  color: #606266;
  word-break: break-all;
}

.file-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
  margin-left: 8px;
}

.file-group {
  margin-bottom: 8px;
}

.group-title {
  font-size: 13px;
  font-weight: 600;
  color: #409eff;
}

.sub-title {
  font-size: 13px;
  color: #67c23a;
}

.sub-collapse {
  margin-left: 12px;
}
</style>
