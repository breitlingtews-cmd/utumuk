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
            :hollow="approvalData.auditStatus < 0"
            timestamp="提交人确认"
          >
            <el-tag :type="approvalData.auditStatus > 0 ? 'success' : 'info'">
              提交人：{{ approvalData.submitterName || '待确认' }}
            </el-tag>
          </el-timeline-item>
          <el-timeline-item
            :type="getTimelineType(1)"
            :hollow="approvalData.auditStatus < 1"
            timestamp="第一级：同级审批"
          >
            <div class="timeline-content">
              <div class="approval-group">
                <el-tooltip
                  v-for="role in requiredTesterRoles"
                  :key="role.key"
                  :content="'确认时间: ' + (approvalData[role.timeField] || '未确认')"
                  placement="top"
                >
                  <el-tag :type="approvalData[role.idField] ? 'success' : 'info'">
                    {{ role.label }}：{{ approvalData[role.nameField] || '待确认' }}
                  </el-tag>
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
            timestamp="第二级：负责人/审定"
          >
            <div class="timeline-content">
              <div class="approval-group">
                <el-tooltip :content="'自动通过时间: ' + (approvalData.reviewerTime || '未自动通过')" placement="top">
                  <el-tag :type="getApproverStatus('reviewer')">
                    项目负责人：{{ getAutoProjectLeaderText(approvalData) }}
                  </el-tag>
                </el-tooltip>
                <el-tooltip :content="'审批时间: ' + (approvalData.responsibleLeaderTime || '未审批')" placement="top">
                  <el-tag :type="getApproverStatus('responsibleLeader')">
                    {{ getResponsibleLeaderLabel(approvalData) }}：{{ approvalData.responsibleLeaderName || '待审批' }}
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
                  批准：{{ getAutoApproverText(approvalData) }}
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
import { getRequiredTesterRoles } from '@/utils/testerRole'
import useUserStore from '@/store/modules/user'

const props = defineProps({
  visible: Boolean,
  approvalData: Object
})

const emit = defineEmits(['update:visible', 'success'])

const userStore = useUserStore()
const submitting = ref(false)

const visible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
})

// 当前审批按业务类型动态确定的试验角色集合（土工/岩石/水工）
const requiredTesterRoles = computed(() => {
  return getRequiredTesterRoles(props.approvalData?.businessType)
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
  // 第一节点：试验(按业务类型动态拆分的土工/岩石/水工) + 校对 + 审核
  if (status === 1) {
    // 用户持有任一「必需且未确认」的试验子角色即可操作
    for (const role of requiredTesterRoles.value) {
      if (userRoles.includes(role.key) && !props.approvalData[role.idField]) return true
    }
    if (userRoles.includes('verification') && !props.approvalData.checkerId) return true
    if (userRoles.includes('checker') && !props.approvalData.auditorId) return true
    return false
  }
  
  // 第二节点：现场/专业负责人 + 审定
  if (status === 2) {
    if (userId == props.approvalData.responsibleLeaderId && !props.approvalData.responsibleLeaderTime) return true
    if (userRoles.includes('authorize') && !props.approvalData.authorizeId) return true
    return false
  }
  
  // 第三节点由系统自动批准，不再提供人工操作入口
  if (status === 3) {
    return false
  }
  
  return false
})

function getTimelineType(level) {
  if (!props.approvalData) return 'info'
  const status = props.approvalData.auditStatus
  if (status === 5) return 'danger'
  if (level === 0) return status > 0 ? 'success' : 'primary'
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
  if (role === 'responsibleLeader') {
    return props.approvalData.responsibleLeaderTime ? 'success' : 'info'
  }
  if (role === 'authorize') {
    return props.approvalData.authorizeId ? 'success' : 'info'
  }
  if (role === 'approver') {
    return props.approvalData.approverId ? 'success' : 'info'
  }
  
  return 'info'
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

// 获取退回来源状态的文本描述
function getReturnFromStatusText() {
  const returnFrom = props.approvalData?.returnFromStatus
  if (returnFrom === 2) return '第二级（负责人/审定）'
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
    
    // 清空状态1的角色确认信息，需要重新确认
    data.testerId = null
    data.testerTime = null
    data.soilTesterId = null
    data.soilTesterTime = null
    data.rockTesterId = null
    data.rockTesterTime = null
    data.waterTesterId = null
    data.waterTesterTime = null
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
  
  if (currentStatus === 1) {
    // 第一节点：试验(土工/岩石/水工) > 校对 > 审核
    // 保持状态为1，让后端自动判断是否流转到状态2
    // 用户可能兼任多个试验子角色，给其持有且必需且未确认的角色逐一赋值
    let assigned = false
    for (const role of requiredTesterRoles.value) {
      if (userRoles.includes(role.key) && !props.approvalData[role.idField]) {
        data[role.idField] = userId
        data[role.timeField] = nowStr
        assigned = true
      }
    }
    if (!assigned && userRoles.includes('verification') && !props.approvalData.checkerId) {
      data.checkerId = userId
      data.checkerTime = nowStr
    } else if (!assigned && userRoles.includes('checker') && !props.approvalData.auditorId) {
      data.auditorId = userId
      data.auditorTime = nowStr
    }
  } else if (currentStatus === 2) {
    // 第二节点：现场/专业负责人 + 审定
    // 保持状态为2，让后端自动判断是否流转到状态3
    data.auditStatus = 2  // 保持状态为2
    if (userId == props.approvalData.responsibleLeaderId && !props.approvalData.responsibleLeaderTime) {
      data.responsibleLeaderTime = nowStr
    } else if (userRoles.includes('authorize') && !props.approvalData.authorizeId) {
      data.authorizeId = userId
      data.authorizeTime = nowStr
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
