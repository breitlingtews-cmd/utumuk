<template>
  <div class="project-result-list">
    <!-- 顶部操作栏 -->
    <div class="action-bar">
      <div class="left-actions">
        <el-tooltip 
          content="需要「试验/校对/审核」角色才能创建审批" 
          :disabled="canCreateApproval"
          placement="top"
        >
          <span>
            <el-button type="primary" :icon="Plus" @click="handleCreate" :disabled="!canCreateApproval">
              新建成果审批
            </el-button>
          </span>
        </el-tooltip>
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
        <el-table-column prop="submitterName" label="提交人" min-width="100" show-overflow-tooltip />
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column prop="testerName" label="试验" min-width="100" show-overflow-tooltip>
          <template #default="scope">
            <template v-if="showRoleConfirmBtn(scope.row, 'tester')">
              <el-tooltip 
                content="需要「试验」角色才能操作" 
                :disabled="canConfirmRole(scope.row, 'tester')"
                placement="top"
              >
                <span>
                  <el-button 
                    type="success" 
                    link 
                    size="small"
                    :disabled="!canConfirmRole(scope.row, 'tester')"
                    @click="handleRoleConfirm(scope.row, 'tester')"
                  >点击确认</el-button>
                </span>
              </el-tooltip>
            </template>
            <el-tag v-else :type="scope.row.testerId ? 'success' : 'info'" size="small">
              {{ scope.row.testerName || '待确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkerName" label="校对" min-width="100" show-overflow-tooltip>
          <template #default="scope">
            <template v-if="showRoleConfirmBtn(scope.row, 'checker')">
              <el-tooltip 
                content="需要「校对」角色才能操作" 
                :disabled="canConfirmRole(scope.row, 'checker')"
                placement="top"
              >
                <span>
                  <el-button 
                    type="success" 
                    link 
                    size="small"
                    :disabled="!canConfirmRole(scope.row, 'checker')"
                    @click="handleRoleConfirm(scope.row, 'checker')"
                  >点击确认</el-button>
                </span>
              </el-tooltip>
            </template>
            <el-tag v-else :type="scope.row.checkerId ? 'success' : 'info'" size="small">
              {{ scope.row.checkerName || '待确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditorName" label="审核" min-width="100" show-overflow-tooltip>
          <template #default="scope">
            <template v-if="showRoleConfirmBtn(scope.row, 'auditor')">
              <el-tooltip 
                content="需要「审核」角色才能操作" 
                :disabled="canConfirmRole(scope.row, 'auditor')"
                placement="top"
              >
                <span>
                  <el-button 
                    type="primary" 
                    link 
                    size="small"
                    :disabled="!canConfirmRole(scope.row, 'auditor')"
                    @click="handleRoleConfirm(scope.row, 'auditor')"
                  >点击审核</el-button>
                </span>
              </el-tooltip>
            </template>
            <el-tag v-else :type="scope.row.auditorId ? 'success' : 'info'" size="small">
              {{ scope.row.auditorName || '待审核' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 项目负责人列（第二节点） -->
        <el-table-column prop="reviewerName" label="项目负责人" min-width="120" show-overflow-tooltip>
          <template #default="scope">
            <template v-if="showLeaderConfirmBtn(scope.row)">
              <el-tooltip 
                content="需要「项目第一或第二负责人」才能操作" 
                :disabled="canConfirmLeader(scope.row)"
                placement="top"
              >
                <span>
                  <el-button 
                    type="success" 
                    link 
                    size="small"
                    :disabled="!canConfirmLeader(scope.row)"
                    @click="handleLeaderConfirm(scope.row)"
                  >点击审批</el-button>
                </span>
              </el-tooltip>
            </template>
            <el-tag v-else :type="scope.row.reviewerId ? 'success' : 'info'" size="small">
              {{ scope.row.reviewerName || '待审批' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 审定角色列（第二节点） -->
        <el-table-column prop="authorizeName" label="审定" min-width="120" show-overflow-tooltip>
          <template #default="scope">
            <template v-if="showAuthorizeConfirmBtn(scope.row)">
              <el-tooltip 
                content="需要「审定」角色才能操作" 
                :disabled="canConfirmAuthorize(scope.row)"
                placement="top"
              >
                <span>
                  <el-button 
                    type="primary" 
                    link 
                    size="small"
                    :disabled="!canConfirmAuthorize(scope.row)"
                    @click="handleAuthorizeConfirm(scope.row)"
                  >点击审定</el-button>
                </span>
              </el-tooltip>
            </template>
            <el-tag v-else :type="scope.row.authorizeId ? 'success' : 'info'" size="small">
              {{ scope.row.authorizeName || '待审定' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 批准角色列（第三节点） -->
        <el-table-column prop="approverName" label="批准" min-width="120" show-overflow-tooltip>
          <template #default="scope">
            <template v-if="showApproveRoleConfirmBtn(scope.row)">
              <el-tooltip 
                content="需要「批准」角色才能操作" 
                :disabled="canConfirmApproveRole(scope.row)"
                placement="top"
              >
                <span>
                  <el-button 
                    type="success" 
                    link 
                    size="small"
                    :disabled="!canConfirmApproveRole(scope.row)"
                    @click="handleApproveRoleConfirm(scope.row)"
                  >点击批准</el-button>
                </span>
              </el-tooltip>
            </template>
            <el-tag v-else :type="scope.row.approverId ? 'success' : 'info'" size="small">
              {{ scope.row.approverName || '待批准' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <div class="operation-btns">
              <el-button type="primary" link size="small" @click="handleView(scope.row)">查看</el-button>
              <el-tooltip 
                v-if="showApproveBtn(scope.row)"
                :content="getApproveDisabledTip(scope.row)" 
                :disabled="canApprove(scope.row)"
                placement="top"
              >
                <span>
                  <el-button 
                    type="success" 
                    link 
                    size="small" 
                    :disabled="!canApprove(scope.row)"
                    @click="handleApprove(scope.row)"
                  >审批</el-button>
                </span>
              </el-tooltip>
              <el-button 
                type="info" 
                link 
                size="small" 
                @click="handlePreview(scope.row)"
              >预览</el-button>
              <el-button 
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
            </div>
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
        <el-form-item label="选择委托" required>
          <el-select v-model="createForm.entrustId" placeholder="请选择委托" style="width: 100%" :loading="entrustLoading">
            <el-option
              v-for="item in entrustList"
              :key="item.id"
              :label="item.title"
              :value="item.id"
            />
          </el-select>
          <div v-if="entrustList.length === 0 && !entrustLoading" class="no-data-tip">暂无有过程数据的委托</div>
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

    <!-- Excel预览弹窗 -->
    <ExcelPreview 
      v-model="previewDialogVisible" 
      :url="previewFileUrl"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listResultApproval, addResultApproval, updateResultApproval, delResultApproval } from '@/api/project/soiltest/resultApproval'
import { getGeoEntrustList, getRockUniaxialEntrustList, getRockPointLoadEntrustList } from '@/api/project/soiltest/original'
import { getToken } from '@/utils/auth'
import useProjectStore from '@/store/modules/project'
import useUserStore from '@/store/modules/user'
import ApprovalDialog from './ApprovalDialog.vue'
import ExcelPreview from '@/components/ExcelPreview/index.vue'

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

// 是否有创建审批的权限（需要 tester/checker/verification 角色）
const canCreateApproval = computed(() => {
  const userRoles = userStore.roles || []
  const allowedRoles = ['tester', 'checker', 'verification']
  return userRoles.some(r => allowedRoles.includes(r))
})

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
  entrustId: '',
  generateType: 0,
  resultFilePath: '',
  remark: ''
})

// 委托列表
const entrustList = ref([])
const entrustLoading = ref(false)

// 审批弹窗
const approvalDialogVisible = ref(false)
const currentApproval = ref(null)

// 预览弹窗
const previewDialogVisible = ref(false)
const previewFileUrl = ref('')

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

// 判断是否显示操作栏审批按钮（统一按钮，智能判断）
function showApproveBtn(row) {
  const status = Number(row.auditStatus)
  // 状态1、2、3都显示审批按钮，由canApprove判断是否可用
  return status >= 1 && status <= 3
}

// 判断当前用户是否可以进行操作栏审批（智能判断所有节点和角色）
function canApprove(row) {
  const userId = userStore.id
  const userRoles = userStore.roles || []
  const projectInfo = projectStore.projectInfo || {}
  const status = Number(row.auditStatus)

  // 第一节点：判断用户是否拥有任一角色（试验、校对、审核）且该角色未确认
  if (status === 1) {
    // 试验角色且未确认
    if (userRoles.includes('tester') && !row.testerId) return true
    // 校对角色且未确认
    if (userRoles.includes('verification') && !row.checkerId) return true
    // 审核角色且未确认
    if (userRoles.includes('checker') && !row.auditorId) return true
    return false
  }

  // 第二节点：判断用户是否为项目负责人或审定角色，且对应角色未确认
  if (status === 2) {
    // 项目负责人（第一或第二负责人）且未确认
    if ((userId == projectInfo.firstLeader || userId == projectInfo.secondLeader) && !row.reviewerId) return true
    // 审定角色且未确认
    if (userRoles.includes('authorize') && !row.authorizeId) return true
    return false
  }
  
  // 第三节点：判断用户是否为批准角色且未确认
  if (status === 3) {
    return userRoles.includes('approve') && !row.approverId
  }
  
  return false
}

// 获取不能审批的原因提示（智能提示）
function getApproveDisabledTip(row) {
  const userId = userStore.id
  const userRoles = userStore.roles || []
  const projectInfo = projectStore.projectInfo || {}
  const status = Number(row.auditStatus)
  
  if (status === 1) {
    // 第一节点：提示需要的角色
    const missingRoles = []
    if (!row.testerId) missingRoles.push('试验')
    if (!row.checkerId) missingRoles.push('校对')
    if (!row.auditorId) missingRoles.push('审核')
    return `该节点需要「${missingRoles.join('、')}」角色确认`
  }
  
  if (status === 2) {
    // 第二节点：提示需要的角色
    const missingRoles = []
    if (!row.reviewerId) missingRoles.push('项目负责人')
    if (!row.authorizeId) missingRoles.push('审定')
    return `该节点需要「${missingRoles.join('、')}」角色确认`
  }
  
  if (status === 3) {
    return '该节点需要「批准」角色确认'
  }
  
  return ''
}

// 统一的审批处理函数（打开审批弹窗）
function handleApprove(row) {
  currentApproval.value = row
  approvalDialogVisible.value = true
}

// 判断是否显示角色确认按钮（状态为1且该角色还没确认过）
function showRoleConfirmBtn(row, role) {
  const status = Number(row.auditStatus)
  // 只有状态为1（同级审批中）才显示按钮
  if (status !== 1) return false
  
  // 如果该角色已确认，则不显示按钮
  if (role === 'tester' && row.testerId) return false
  if (role === 'checker' && row.checkerId) return false
  if (role === 'auditor' && row.auditorId) return false
  
  return true
}

// 判断当前用户是否可以确认某个角色（用于试验/校对/审核列的按钮启用状态）
function canConfirmRole(row, role) {
  const userRoles = userStore.roles || []
  
  // 根据角色类型判断（角色映射：审核=checker，校核=verification，试验=tester）
  if (role === 'tester') {
    return userRoles.includes('tester')      // 试验角色
  }
  if (role === 'checker') {
    return userRoles.includes('verification') // 校核角色
  }
  if (role === 'auditor') {
    return userRoles.includes('checker')      // 审核角色
  }
  return false
}

// 处理角色确认操作
function handleRoleConfirm(row, role) {
  const roleMap = {
    tester: '试验',
    checker: '校对',
    auditor: '审核'
  }
  
  ElMessageBox.confirm(`确定要进行${roleMap[role]}确认吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    const data = {
      id: row.id,
      auditStatus: 1  // 保持状态为1，让后端自动判断是否流转到状态2
    }
    
    // 格式化为后端期望的格式 yyyy-MM-dd HH:mm:ss
    const now = new Date()
    const formatDate = (date) => {
      const pad = (n) => n.toString().padStart(2, '0')
      return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
    }
    const nowStr = formatDate(now)
    
    // 根据角色设置对应字段和时间
    if (role === 'tester') {
      data.testerId = userStore.id
      data.testerTime = nowStr
    } else if (role === 'checker') {
      data.checkerId = userStore.id
      data.checkerTime = nowStr
    } else if (role === 'auditor') {
      data.auditorId = userStore.id
      data.auditorTime = nowStr
      // 不再手动设置状态为2，让后端自动判断三个角色是否都已确认
    }
    
    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success(`${roleMap[role]}确认成功`)
        getList()
      }
    })
  }).catch(() => {})
}

// ===== 第二节点：项目负责人确认 =====
// 是否显示项目负责人确认按钮
function showLeaderConfirmBtn(row) {
  const status = Number(row.auditStatus)
  return status === 2 && !row.reviewerId
}

// 是否可以确认为项全负责人
function canConfirmLeader(row) {
  const userId = userStore.id
  const projectInfo = projectStore.projectInfo || {}
  // 第一或第二负责人都可以
  return userId == projectInfo.firstLeader || userId == projectInfo.secondLeader
}

// 处理项目负责人确认
function handleLeaderConfirm(row) {
  ElMessageBox.confirm('确定要进行项目负责人审批确认吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    const data = {
      id: row.id,
      auditStatus: 2,  // 保持状态为2，让后端判断是否流转
      reviewerId: userStore.id,
      reviewerTime: formatDateTime(new Date())
    }
    
    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success('项目负责人审批确认成功')
        getList()
      }
    })
  }).catch(() => {})
}

// ===== 第二节点：审定角色确认 =====
// 是否显示审定角色确认按钮
function showAuthorizeConfirmBtn(row) {
  const status = Number(row.auditStatus)
  return status === 2 && !row.authorizeId
}

// 是否可以确认为审定角色
function canConfirmAuthorize(row) {
  const userRoles = userStore.roles || []
  return userRoles.includes('authorize')
}

// 处理审定角色确认
function handleAuthorizeConfirm(row) {
  ElMessageBox.confirm('确定要进行审定确认吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    const data = {
      id: row.id,
      auditStatus: 2,  // 保持状态为2，让后端判断是否流转
      authorizeId: userStore.id,
      authorizeTime: formatDateTime(new Date())
    }
    
    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success('审定确认成功')
        getList()
      }
    })
  }).catch(() => {})
}

// ===== 第三节点：批准角色确认 =====
// 是否显示批准角色确认按钮
function showApproveRoleConfirmBtn(row) {
  const status = Number(row.auditStatus)
  return status === 3 && !row.approverId
}

// 是否可以确认为批准角色
function canConfirmApproveRole(row) {
  const userRoles = userStore.roles || []
  return userRoles.includes('approve')
}

// 处理批准角色确认
function handleApproveRoleConfirm(row) {
  ElMessageBox.confirm('确定要进行批准确认吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    const data = {
      id: row.id,
      auditStatus: 3,  // 保持状态为3，让后端判断是否流转到状态4
      approverId: userStore.id,
      approverTime: formatDateTime(new Date())
    }
    
    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success('批准确认成功')
        getList()
      }
    })
  }).catch(() => {})
}

// 辅助函数：格式化日期时间
function formatDateTime(date) {
  const pad = (n) => n.toString().padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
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
  createForm.value = { entrustId: '', generateType: 0, resultFilePath: '', remark: '' }
  fetchEntrustList()
  createDialogVisible.value = true
}

function handleView(row) {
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

function handlePreview(row) {
  if (row.resultFilePath) {
    previewFileUrl.value = row.resultFilePath
    previewDialogVisible.value = true
  } else {
    ElMessage.warning('暂无成果文件可预览')
  }
}

function handleDownloadReport(row) {
  if (row.resultFilePath) {
    // 直接下载文件
    const link = document.createElement('a')
    link.href = row.resultFilePath
    link.download = ''
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
  } else {
    ElMessage.warning('暂无可下载的报告文件')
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

// 根据业务类型获取有数据的委托列表
function fetchEntrustList() {
  entrustLoading.value = true
  entrustList.value = []
  
  // 根据业务类型调用不同接口获取有数据的委托列表
  let getEntrustFn
  if (props.businessType === 1) {
    getEntrustFn = getGeoEntrustList
  } else if (props.businessType === 2) {
    getEntrustFn = getRockUniaxialEntrustList
  } else if (props.businessType === 3) {
    getEntrustFn = getRockPointLoadEntrustList
  }
  
  if (!getEntrustFn) {
    entrustLoading.value = false
    return
  }
  
  // 后端已关联委托表返回完整信息（id, title, testType, entrustDate）
  getEntrustFn(projectStore.id).then(res => {
    entrustList.value = res.data || []
    entrustLoading.value = false
  }).catch(() => {
    entrustLoading.value = false
  })
}

function submitCreate() {
  if (!createForm.value.entrustId) {
    ElMessage.warning('请选择委托')
    return
  }
  
  // 格式化日期时间
  const now = new Date()
  const formatDate = (date) => {
    const pad = (n) => n.toString().padStart(2, '0')
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
  }
  const nowStr = formatDate(now)
  
  const data = {
    projectId: projectStore.id,
    businessType: props.businessType,
    businessId: createForm.value.entrustId, // 使用选择的委托ID作为businessId
    generateType: createForm.value.generateType,
    resultFilePath: createForm.value.resultFilePath,
    remark: createForm.value.remark,
    submitterId: userStore.id,
    auditStatus: 1  // 创建即提交，直接进入同级审批中状态
  }
  
  // 自动标记提交人所拥有的角色为已确认
  const userRoles = userStore.roles || []
  
  // 检查试验角色 (tester)
  if (userRoles.includes('tester')) {
    data.testerId = userStore.id
    data.testerTime = nowStr
  }
  
  // 检查校对角色 (verification 对应 checker)
  if (userRoles.includes('verification')) {
    data.checkerId = userStore.id
    data.checkerTime = nowStr
  }
  
  // 检查审核角色 (checker 对应 auditor)
  if (userRoles.includes('checker')) {
    data.auditorId = userStore.id
    data.auditorTime = nowStr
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
  padding-right: 15px;
  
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

// 操作按钮间距
.operation-btns {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
