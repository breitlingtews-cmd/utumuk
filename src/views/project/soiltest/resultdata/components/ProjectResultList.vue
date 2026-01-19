<template>
  <div class="project-result-list">
    <!-- 顶部操作栏 -->
    <div class="action-bar">
      <div class="left-actions">
        <el-button type="primary" :icon="Plus" @click="handleCreate" v-hasRole="['tester', 'checker', 'verification']">
          新建成果审批
        </el-button>
      </div>
      <div class="right-actions">
        <el-select v-model="queryParams.auditStatus" placeholder="审批状态" clearable style="width: 140px" @change="getList">
          <el-option label="待提交" :value="0" />
          <el-option label="同级审批中" :value="1" />
          <el-option label="待审定" :value="2" />
          <el-option label="待批准" :value="3" />
          <el-option label="已通过" :value="4" />
          <el-option label="已驳回" :value="5" />
        </el-select>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
      </div>
    </div>

    <!-- 成果列表表格 -->
    <div class="table-container" v-loading="loading">
      <el-table :data="tableData" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" show-overflow-tooltip v-if="false" />
        <el-table-column label="业务类型" width="100">
          <template #default="scope">
            {{ getBusinessName(scope.row.businessType) }}
          </template>
        </el-table-column>
        <el-table-column prop="generateTypeName" label="生成类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.generateType === 0 ? 'success' : 'warning'" size="small">
              {{ scope.row.generateType === 0 ? '自动生成' : '手动上传' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditStatus" label="审批状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.auditStatus)" size="small">
              {{ getStatusText(scope.row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitterName" label="提交人" min-width="100" />
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column prop="testerName" label="试验" min-width="90">
          <template #default="scope">
            <el-tag :type="getApprovalStatus(scope.row, 'tester')" size="small">
              {{ scope.row.testerName || '待审批' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkerName" label="校对" min-width="90">
          <template #default="scope">
            <el-tag :type="getApprovalStatus(scope.row, 'checker')" size="small">
              {{ scope.row.checkerName || '待审批' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditorName" label="审核" min-width="90">
          <template #default="scope">
            <el-tag :type="getApprovalStatus(scope.row, 'auditor')" size="small">
              {{ scope.row.auditorName || '待审批' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="firstLeaderName" label="审定人(第一负责人)" min-width="140" />
        <el-table-column prop="secondLeaderName" label="批准人(第二负责人)" min-width="140" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button 
              v-if="canApprove(scope.row)" 
              type="success" 
              link 
              size="small" 
              @click="handleApprove(scope.row)"
            >审批</el-button>
            <el-button 
              v-if="scope.row.auditStatus === 4" 
              type="warning" 
              link 
              size="small" 
              @click="handleDownload(scope.row)"
            >下载</el-button>
            <el-button 
              v-if="canCancel(scope.row)" 
              type="danger" 
              link 
              size="small" 
              @click="handleCancel(scope.row)"
            >取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </div>

    <!-- 新建审批弹窗 -->
    <el-dialog v-model="createDialogVisible" title="新建成果审批" width="500px" :close-on-click-modal="false">
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="业务类型">
          <el-tag>{{ businessName }}</el-tag>
        </el-form-item>
        <el-form-item label="生成类型">
          <el-radio-group v-model="createForm.generateType">
            <el-radio :label="0">自动生成</el-radio>
            <el-radio :label="1">手动上传</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="成果文件" v-if="createForm.generateType === 1">
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :limit="1"
          >
            <el-button type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">仅支持PDF文件</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">确认提交</el-button>
      </template>
    </el-dialog>

    <!-- 审批弹窗 -->
    <ApprovalDialog 
      v-model:visible="approvalDialogVisible" 
      :approval-data="currentApproval"
      @success="getList"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listResultApproval, addResultApproval, delResultApproval } from '@/api/project/soiltest/resultApproval'
import { getToken } from '@/utils/auth'
import useProjectStore from '@/store/modules/project'
import useUserStore from '@/store/modules/user'
import ApprovalDialog from './ApprovalDialog.vue'

const props = defineProps({
  businessType: {
    type: Number,
    required: true
  },
  businessName: {
    type: String,
    required: true
  }
})

const projectStore = useProjectStore()
const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  projectId: projectStore.id,
  businessType: props.businessType,
  auditStatus: undefined
})

// 新建弹窗
const createDialogVisible = ref(false)
const createForm = ref({
  generateType: 0,
  resultFilePath: '',
  remark: ''
})

// 审批弹窗
const approvalDialogVisible = ref(false)
const currentApproval = ref(null)

// 上传配置
const uploadUrl = computed(() => import.meta.env.VITE_APP_BASE_API + '/common/upload')
const uploadHeaders = computed(() => ({ Authorization: 'Bearer ' + getToken() }))

// 获取列表
function getList() {
  loading.value = true
  listResultApproval(queryParams.value).then(res => {
    tableData.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

function resetQuery() {
  queryParams.value.auditStatus = undefined
  getList()
}

// 状态相关
function getStatusType(status) {
  const types = { 0: 'info', 1: 'warning', 2: 'warning', 3: 'warning', 4: 'success', 5: 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '待提交', 1: '同级审批中', 2: '待审定', 3: '待批准', 4: '已通过', 5: '已驳回' }
  return texts[status] || '未知'
}

function getBusinessName(type) {
  const map = {
    1: '岩土试验',
    2: '岩石单轴',
    3: '岩石点荷载',
    4: '水腐蚀性',
    5: '土可溶盐'
  }
  return map[type] || '未知'
}

function getApprovalStatus(row, role) {
  // 根据审批状态返回对应颜色
  // TODO: 根据实际数据判断
  const nameField = role + 'Name'
  if (row[nameField]) {
    return 'success' // 已审批
  }
  return 'info' // 待审批
}

// 判断当前用户是否可以审批
function canApprove(row) {
  const userId = userStore.id
  // TODO: 根据用户角色和当前状态判断
  return row.auditStatus >= 1 && row.auditStatus <= 3
}

// 判断当前用户是否可以取消审批流程(只有提交人可以取消)
function canCancel(row) {
  const userId = userStore.id
  // 只有提交人可以取消，且状态不是已通过(4)
  return row.submitterId == userId && row.auditStatus !== 4
}

// 取消审批流程
function handleCancel(row) {
  ElMessageBox.confirm('确定要取消该审批流程吗？此操作不可恢复。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delResultApproval(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('取消成功')
        getList()
      }
    })
  }).catch(() => {})
}

// 操作方法
function handleCreate() {
  createForm.value = { generateType: 0, resultFilePath: '', remark: '' }
  createDialogVisible.value = true
}

function handleView(row) {
  currentApproval.value = row
  approvalDialogVisible.value = true
}

function handleApprove(row) {
  currentApproval.value = row
  approvalDialogVisible.value = true
}

function handleDownload(row) {
  if (row.resultFilePath) {
    window.open(row.resultFilePath)
  } else {
    ElMessage.warning('暂无成果文件')
  }
}

function handleUploadSuccess(response) {
  if (response.code === 200) {
    createForm.value.resultFilePath = response.fileName
    ElMessage.success('上传成功')
  }
}

function beforeUpload(file) {
  const isPDF = file.type === 'application/pdf'
  if (!isPDF) {
    ElMessage.error('只能上传PDF文件')
  }
  return isPDF
}

function submitCreate() {
  const data = {
    projectId: projectStore.id,
    businessType: props.businessType,
    businessId: projectStore.id, // 基于项目，businessId为项目ID
    generateType: createForm.value.generateType,
    resultFilePath: createForm.value.resultFilePath,
    remark: createForm.value.remark,
    submitterId: userStore.id
  }
  
  addResultApproval(data).then(res => {
    if (res.code === 200) {
      ElMessage.success('提交成功')
      createDialogVisible.value = false
      getList()
    }
  })
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.project-result-list {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  
  .right-actions {
    display: flex;
    gap: 10px;
  }

  .left-actions {
    display: flex;
    gap: 10px;
    margin-left: 15px;
  }
}

.table-container {
  flex: 1;
  overflow: auto;
  
  :deep(.el-table) {
    width: 100% !important;
  }
  
  :deep(.el-table__header-wrapper),
  :deep(.el-table__body-wrapper) {
    width: 100% !important;
  }
}

.pagination-container {
  padding: 15px 0;
  display: flex;
  justify-content: flex-end;
}

.approval-icons {
  display: flex;
  gap: 5px;
}
</style>
