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
                <el-tag :type="getApproverStatus('tester')">试验：{{ approvalData.testerName || '待审批' }}</el-tag>
                <el-tag :type="getApproverStatus('checker')">校对：{{ approvalData.checkerName || '待审批' }}</el-tag>
                <el-tag :type="getApproverStatus('auditor')">审核：{{ approvalData.auditorName || '待审批' }}</el-tag>
              </div>
            </div>
          </el-timeline-item>
          <el-timeline-item 
            :type="getTimelineType(2)" 
            :hollow="approvalData.auditStatus < 2"
            timestamp="第二级：审定"
          >
            <span>审定人（第一负责人）：{{ approvalData.firstLeaderName || projectInfo.firstLeaderName || '待审定' }}</span>
          </el-timeline-item>
          <el-timeline-item 
            :type="getTimelineType(3)" 
            :hollow="approvalData.auditStatus < 3"
            timestamp="第三级：批准"
          >
            <span>批准人（第二负责人）：{{ approvalData.secondLeaderName || projectInfo.secondLeaderName || '待批准' }}</span>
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
          <el-form-item label="备注" v-if="actionForm.action === 'reject'">
            <el-input v-model="actionForm.remark" type="textarea" :rows="3" placeholder="请输入驳回原因" />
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
  if (status === 4 || status === 5) return false
  // TODO: 根据当前用户角色判断是否可以审批
  return true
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
  const data = {
    id: props.approvalData.id,
    auditStatus: actionForm.value.action === 'approve' ? getNextStatus() : 5,
    remark: actionForm.value.remark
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
}
</style>
