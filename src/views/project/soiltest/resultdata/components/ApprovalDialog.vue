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
            <div>
              <span>审定人（第一负责人）：{{ approvalData.reviewerName || projectInfo.firstLeaderName || '待审定' }}</span>
              <span v-if="approvalData.reviewerTime" class="time-info">（{{ approvalData.reviewerTime }}）</span>
            </div>
          </el-timeline-item>
          <el-timeline-item 
            :type="getTimelineType(3)" 
            :hollow="approvalData.auditStatus < 3"
            timestamp="第三级：批准"
          >
            <div>
              <span>批准人（第二负责人）：{{ approvalData.approverName || projectInfo.secondLeaderName || '待批准' }}</span>
              <span v-if="approvalData.approverTime" class="time-info">（{{ approvalData.approverTime }}）</span>
            </div>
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
  
  // 第一节点：同级审批 - 需要角色 tester / checker / verification
  if (status === 1) {
    const allowedRoles = ['tester', 'checker', 'verification']
    const hasRole = userRoles.some(r => allowedRoles.includes(r))
    if (hasRole) {
      // 还需要判断该角色还没有签批过
      if (userRoles.includes('tester') && !props.approvalData.testerId) return true
      if (userRoles.includes('checker') && !props.approvalData.checkerId) return true
      if (userRoles.includes('verification') && !props.approvalData.auditorId) return true
    }
    return false
  }
  
  // 第二节点：第一负责人审定
  if (status === 2) {
    return userId == pInfo.firstLeader
  }
  
  // 第三节点：第二负责人批准
  if (status === 3) {
    return userId == pInfo.secondLeader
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
  // TODO: 根据实际数据返回审批人状态
  return 'info'
}

function submitAction() {
  submitting.value = true
  const currentStatus = props.approvalData.auditStatus
  const data = {
    id: props.approvalData.id,
    auditStatus: actionForm.value.action === 'approve' ? getNextStatus() : 5,
    remark: actionForm.value.remark
  }
  
  // 根据当前节点设置对应的审批人ID和时间
  if (actionForm.value.action === 'approve') {
    // 格式化为后端期望的格式 yyyy-MM-dd HH:mm:ss
    const now = new Date()
    const pad = (n) => n.toString().padStart(2, '0')
    const nowStr = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
    
    if (currentStatus === 1) {
      // 第一节点审核人
      data.auditorId = userStore.id
      data.auditorTime = nowStr
    } else if (currentStatus === 2) {
      // 第二节点审定人（第一负责人）
      data.reviewerId = userStore.id
      data.reviewerTime = nowStr
    } else if (currentStatus === 3) {
      // 第三节点批准人（第二负责人）
      data.approverId = userStore.id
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
  // 状态流转: 1->2->3->4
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
