<template>
  <el-dialog 
    v-model="visible" 
    :title="isViewMode ? '审批详情' : '审批操作'" 
    width="650px" 
    :close-on-click-modal="false"
    destroy-on-close
  >
    <div class="approval-content" v-if="approvalData">
      <!-- 审批进度时间线 -->
      <div class="timeline-section">
        <h4>审批进度</h4>
        <el-timeline>
          <el-timeline-item 
            :type="getTimelineType(0)" 
            :hollow="approvalData.auditStatus < 1"
            timestamp="第一级：同级审批"
          >
            <div class="timeline-content">
              <div class="approval-group">
                <el-tooltip :content="'确认时间: ' + (approvalData.testerTime || '未确认')" placement="top">
                  <el-tag :type="getApproverStatus('tester')">试验：{{ approvalData.testerName || '待审批' }}</el-tag>
                </el-tooltip>
                <el-tooltip :content="'确认时间: ' + (approvalData.checkerTime || '未确认')" placement="top">
                  <el-tag :type="getApproverStatus('checker')">校对：{{ approvalData.checkerName || '待审批' }}</el-tag>
                </el-tooltip>
                <el-tooltip :content="'审核时间: ' + (approvalData.auditorTime || '未审核')" placement="top">
                  <el-tag :type="getApproverStatus('auditor')">审核：{{ approvalData.auditorName || '待审批' }}</el-tag>
                </el-tooltip>
              </div>
            </div>
          </el-timeline-item>
          <el-timeline-item 
            :type="getTimelineType(2)" 
            :hollow="approvalData.auditStatus < 2"
            timestamp="第二级：审定"
          >
            <div class="timeline-content">
              <div class="approval-group">
                <el-tooltip :content="'审批时间: ' + (approvalData.reviewerTime || '未审批')" placement="top">
                  <el-tag :type="getApproverStatus('reviewer')">
                    项目负责人：{{ approvalData.reviewerName || getProjectLeaderNames() || '待审批' }}
                  </el-tag>
                </el-tooltip>
                <el-tooltip :content="'审定时间: ' + (approvalData.authorizeTime || '未审定')" placement="top">
                  <el-tag :type="getApproverStatus('authorize')">
                    审定：{{ approvalData.authorizeName || '待审定' }}
                  </el-tag>
                </el-tooltip>
              </div>
            </div>
          </el-timeline-item>
          <el-timeline-item 
            :type="getTimelineType(3)" 
            :hollow="approvalData.auditStatus < 3"
            timestamp="第三级：批准"
          >
            <div>
              <el-tooltip :content="'批准时间: ' + (approvalData.approverTime || '未批准')" placement="top">
                <el-tag :type="getApproverStatus('approver')">
                  批准：{{ approvalData.approverName || '待批准' }}
                </el-tag>
              </el-tooltip>
            </div>
          </el-timeline-item>
          <!-- 退回信息显示 -->
          <el-timeline-item 
            v-if="approvalData.auditStatus === 1 && approvalData.returnFromStatus"
            type="warning"
            timestamp="退回重审"
          >
            <el-tag type="warning">
              已从{{ getReturnFromStatusText() }}退回，需重新确认试验、校对、审核
            </el-tag>
            <p v-if="approvalData.remark" style="margin-top: 8px;">退回原因：{{ approvalData.remark }}</p>
          </el-timeline-item>
          <el-timeline-item 
            v-if="approvalData.auditStatus === 4"
            type="success"
            timestamp="完成"
          >
            <el-tag type="success">审批通过，可下载成果</el-tag>
          </el-timeline-item>
          <el-timeline-item 
            v-if="approvalData.auditStatus === 5"
            type="danger"
            timestamp="驳回"
          >
            <el-tag type="danger">已驳回</el-tag>
            <p v-if="approvalData.remark">原因：{{ approvalData.remark }}</p>
          </el-timeline-item>
        </el-timeline>
        
        <!-- 备注信息 -->
        <div class="remark-section" v-if="approvalData.remark && approvalData.remark.trim()">
          <el-divider content-position="left">备注信息</el-divider>
          <div class="remark-content">{{ approvalData.remark }}</div>
        </div>
      </div>

      <!-- 审批操作 -->
      <div class="action-section" v-if="canOperate">
        <el-divider content-position="left">审批操作</el-divider>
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
        </el-form>
      </div>
    </div>

    <template #footer v-if="canOperate">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="submitAction" :loading="submitting">确认</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { updateResultApproval } from '@/api/project/soiltest/resultApproval'
import useUserStore from '@/store/modules/user'
import useProjectStore from '@/store/modules/project'

const props = defineProps({
  visible: Boolean,
  approvalData: Object
})

const emit = defineEmits(['update:visible', 'success'])

const userStore = useUserStore()
const projectStore = useProjectStore()
const submitting = ref(false)

// 项目信息（包含第一/第二负责人）
const projectInfo = computed(() => projectStore.projectInfo || {})

const visible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
})

const actionForm = ref({
  action: 'approve',
  remark: ''
})

// 是否为查看模式
const isViewMode = computed(() => {
  return !canOperate.value
})

// 是否可以操作
const canOperate = computed(() => {
  if (!props.approvalData) return false
  const status = props.approvalData.auditStatus
  // 已通过或已驳回不可操作
  if (status === 4 || status === 5 || status === 0) return false
  
  const userId = userStore.id
  const userRoles = userStore.roles || []
  const pInfo = projectInfo.value
  
  // 第一节点：判断用户是否拥有任一角色（试验、校对、审核）且该角色未确认
  if (status === 1) {
    if (userRoles.includes('tester') && !props.approvalData.testerId) return true
    if (userRoles.includes('verification') && !props.approvalData.checkerId) return true
    if (userRoles.includes('checker') && !props.approvalData.auditorId) return true
    return false
  }
  
  // 第二节点：判断用户是否为项目负责人或审定角色，且对应角色未确认
  if (status === 2) {
    if ((userId == pInfo.firstLeader || userId == pInfo.secondLeader) && !props.approvalData.reviewerId) return true
    if (userRoles.includes('authorize') && !props.approvalData.authorizeId) return true
    return false
  }
  
  // 第三节点：判断用户是否为批准角色且未确认
  if (status === 3) {
    return userRoles.includes('approve') && !props.approvalData.approverId
  }
  
  return false
})

function getTimelineType(level) {
  if (!props.approvalData) return 'info'
  const status = props.approvalData.auditStatus
  if (status === 5) return 'danger'
  if (status > level) return 'success'
  if (status === level) return 'primary'
  return 'info'
}

function getApproverStatus(role) {
  if (!props.approvalData) return 'info'
  
  // 判断各角色的确认状态
  if (role === 'tester') {
    return props.approvalData.testerId ? 'success' : 'info'
  }
  if (role === 'checker') {
    return props.approvalData.checkerId ? 'success' : 'info'
  }
  if (role === 'auditor') {
    return props.approvalData.auditorId ? 'success' : 'info'
  }
  if (role === 'reviewer') {
    return props.approvalData.reviewerId ? 'success' : 'info'
  }
  if (role === 'authorize') {
    return props.approvalData.authorizeId ? 'success' : 'info'
  }
  if (role === 'approver') {
    return props.approvalData.approverId ? 'success' : 'info'
  }
  
  return 'info'
}

// 获取项目负责人名称（第一或第二负责人） 
function getProjectLeaderNames() {
  const pInfo = projectInfo.value
  const names = []
  if (pInfo.firstLeaderName) names.push(pInfo.firstLeaderName)
  if (pInfo.secondLeaderName) names.push(pInfo.secondLeaderName)
  return names.length > 0 ? names.join('/') : ''
}

// 获取退回来源状态的文本描述
function getReturnFromStatusText() {
  const returnFrom = props.approvalData?.returnFromStatus
  if (returnFrom === 2) return '第二级（审定）'
  if (returnFrom === 3) return '第三级（批准）'
  return '上一级'
}

function submitAction() {
  submitting.value = true
  const currentStatus = props.approvalData.auditStatus
  const data = {
    id: props.approvalData.id,
    remark: actionForm.value.remark
  }
  
  // 驳回逻辑：设置退回来源状态并清空状态1的确认信息
  if (actionForm.value.action === 'reject') {
    data.auditStatus = 1  // 驳回统一回到状态1
    
    // 设置退回来源状态
    if (currentStatus === 2) {
      data.returnFromStatus = 2  // 从状态2退回
    } else if (currentStatus === 3) {
      data.returnFromStatus = 3  // 从状态3退回
    }
    
    // 清空状态1的三个角色确认信息，需要重新确认
    data.testerId = null
    data.testerTime = null
    data.checkerId = null
    data.checkerTime = null
    data.auditorId = null
    data.auditorTime = null
    
    // 执行更新并返回，不再执行后面的通过逻辑
    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success('驳回成功')
        visible.value = false
        emit('success')
      }
      submitting.value = false
    }).catch(() => {
      submitting.value = false
    })
    return  // 重要：阻止继续执行通过逻辑
  }
  
  // 通过逻辑：根据当前节点和用户角色设置对应的审批人ID和时间
  data.auditStatus = currentStatus === 1 ? 1 : getNextStatus()
  
  // 格式化为后端期望的格式 yyyy-MM-dd HH:mm:ss
  const now = new Date()
  const pad = (n) => n.toString().padStart(2, '0')
  const nowStr = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
  
  const userRoles = userStore.roles || []
  const userId = userStore.id
  const pInfo = projectInfo.value
  
  if (currentStatus === 1) {
    // 第一节点：根据用户角色设置对应字段（优先级：试验 > 校对 > 审核）
    // 保持状态为1，让后端自动判断是否流转到状态2
    if (userRoles.includes('tester') && !props.approvalData.testerId) {
      data.testerId = userId
      data.testerTime = nowStr
    } else if (userRoles.includes('verification') && !props.approvalData.checkerId) {
      data.checkerId = userId
      data.checkerTime = nowStr
    } else if (userRoles.includes('checker') && !props.approvalData.auditorId) {
      data.auditorId = userId
      data.auditorTime = nowStr
    }
  } else if (currentStatus === 2) {
    // 第二节点：根据用户角色设置对应字段
    // 保持状态为2，让后端自动判断是否流转到状态3
    data.auditStatus = 2  // 保持状态为2
    if ((userId == pInfo.firstLeader || userId == pInfo.secondLeader) && !props.approvalData.reviewerId) {
      data.reviewerId = userId
      data.reviewerTime = nowStr
    } else if (userRoles.includes('authorize') && !props.approvalData.authorizeId) {
      data.authorizeId = userId
      data.authorizeTime = nowStr
    }
  } else if (currentStatus === 3) {
    // 第三节点：批准角色
    // 保持状态为3，让后端自动判断是否流转到状态4
    data.auditStatus = 3  // 保持状态为3
    if (userRoles.includes('approve') && !props.approvalData.approverId) {
      data.approverId = userId
      data.approverTime = nowStr
    }
  }
  
  updateResultApproval(data).then(res => {
    if (res.code === 200) {
      ElMessage.success('操作成功')
      visible.value = false
      emit('success')
    }
    submitting.value = false
  }).catch(() => {
    submitting.value = false
  })
}

function getNextStatus() {
  const currentStatus = props.approvalData.auditStatus
  // 状态流转: 2->3->4
  if (currentStatus < 4) return currentStatus + 1
  return 4
}

watch(() => props.visible, (val) => {
  if (val) {
    actionForm.value = { action: 'approve', remark: '' }
  }
})
</script>

<style lang="scss" scoped>
.approval-content {
  .timeline-section {
    h4 {
      margin-bottom: 15px;
      color: #303133;
    }
  }
  
  .timeline-content {
    .approval-group {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
    }
  }
  
  .action-section {
    margin-top: 20px;
  }
  
  .time-info {
    color: #909399;
    font-size: 12px;
    margin-left: 8px;
  }
  
  .remark-section {
    margin-top: 16px;
    
    .remark-content {
      padding: 12px;
      background-color: #f5f7fa;
      border-radius: 4px;
      color: #606266;
      line-height: 1.6;
      white-space: pre-wrap;
      word-break: break-word;
    }
  }
}
</style>
