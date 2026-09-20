<template>
  <div class="sample-result-list">
    <!-- 左侧树结构 -->
    <div class="left-tree-panel">
      <div class="tree-header">
        <div class="filter-item">
          <span class="filter-label">委托</span>
          <el-select
            v-model="selectedEntrustId"
            placeholder="请选择委托"
            size="small"
            clearable
            @change="handleEntrustChange"
          >
            <el-option
              v-for="item in entrustList"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </div>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索钻孔/取样编号"
          clearable
          :prefix-icon="Search"
          size="small"
        />
      </div>
      <div class="tree-content" v-loading="treeLoading">
        <el-tree
          ref="treeRef"
          :data="filteredTreeData"
          :props="treeProps"
          node-key="id"
          highlight-current
          default-expand-all
          @node-click="handleNodeClick"
        >
          <template #default="{ node, data }">
            <span class="tree-node">
              <el-icon v-if="data.type === 'sample'"><Document /></el-icon>
              <el-icon v-else><Folder /></el-icon>
              <span>{{ node.label }}</span>
            </span>
          </template>
        </el-tree>
        <el-empty v-if="filteredTreeData.length === 0 && !treeLoading" description="暂无数据" />
      </div>
    </div>

    <!-- 右侧成果审批列表 -->
    <div class="right-list-panel">
      <div class="panel-content" v-loading="listLoading">
        <div class="panel-header">
          <div class="sample-info">
            <h3>{{ businessName }} - 成果审批</h3>
            <el-tag v-if="selectedSample" type="primary">{{ selectedSample.sampingCode }}</el-tag>
            <el-tag v-else type="info">全部</el-tag>
          </div>
          <el-button v-if="selectedSample" type="primary" :icon="Plus" size="small" @click="handleCreate">
            新建成果审批
          </el-button>
        </div>

        <!-- 成果审批列表 -->
        <div class="approval-list">
          <el-table :data="approvalList" stripe border size="small">
            <el-table-column prop="sampingCode" label="取样编号" width="120" show-overflow-tooltip />
            <el-table-column prop="generateTypeName" label="生成类型" width="90">
              <template #default="scope">
                <el-tag :type="scope.row.generateType === 0 ? 'success' : 'warning'" size="small">
                  {{ scope.row.generateType === 0 ? '自动' : '手动' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="auditStatus" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.auditStatus)" size="small">
                  {{ getStatusText(scope.row.auditStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="submitterName" label="提交人" min-width="80" show-overflow-tooltip />
            <el-table-column prop="submitTime" label="提交时间" width="140" />
            <el-table-column label="试验" min-width="130">
              <template #default="scope">
                <template v-if="getRowTesterRoles(scope.row).length">
                  <el-popover placement="top" trigger="click" :width="220">
                    <template #reference>
                      <el-tag
                        :type="getTesterSummary(scope.row).type"
                        size="small"
                        style="cursor: pointer;"
                      >
                        {{ getTesterSummary(scope.row).text }}
                      </el-tag>
                    </template>
                    <div class="tester-popover">
                      <div v-for="role in getRowTesterRoles(scope.row)" :key="role.key" class="tester-popover-row">
                        <span class="tester-popover-label">{{ role.label }}：</span>
                        <span v-if="scope.row[role.idField]" class="tester-popover-done">
                          {{ scope.row[role.nameField] || '已确认' }} ✓
                        </span>
                        <el-tooltip
                          v-else
                          :content="'需要「' + role.label + '」角色才能操作'"
                          :disabled="canConfirmTesterRole(role.key)"
                          placement="top"
                        >
                          <span>
                            <el-button
                              type="success"
                              link
                              size="small"
                              :disabled="!canConfirmTesterRole(role.key)"
                              @click="handleTesterConfirm(scope.row, role.key)"
                            >点击确认</el-button>
                          </span>
                        </el-tooltip>
                      </div>
                    </div>
                  </el-popover>
                </template>
                <span v-else>-</span>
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
                        @click="handleApprove(scope.row)"
                      >点击审核</el-button>
                    </span>
                  </el-tooltip>
                </template>
                <el-tag v-else :type="scope.row.auditorId ? 'success' : 'info'" size="small">
                  {{ scope.row.auditorName || '待审核' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="reviewerName" label="项目负责人" min-width="120" show-overflow-tooltip>
              <template #default="scope">
                <el-popover placement="top" trigger="click" :width="320">
                  <template #reference>
                    <el-tag :type="getProjectLeaderSummary(scope.row).type" size="small" style="cursor: pointer;">
                      {{ getProjectLeaderSummary(scope.row).text }}
                    </el-tag>
                  </template>
                  <div class="tester-popover">
                    <div class="tester-popover-row">
                      <span class="tester-popover-label">项目负责人：</span>
                      <span v-if="scope.row.reviewerId" class="tester-popover-done">
                        {{ getAutoProjectLeaderText(scope.row) }} ✓
                      </span>
                      <span v-else class="tester-popover-pending">待自动通过</span>
                    </div>
                    <div class="tester-popover-row">
                      <span class="tester-popover-label">{{ getResponsibleLeaderLabel(scope.row) }}：</span>
                      <span v-if="scope.row.responsibleLeaderTime" class="tester-popover-done">
                        {{ scope.row.responsibleLeaderName || '已审批' }} ✓
                      </span>
                      <el-tooltip
                        v-else-if="showResponsibleLeaderConfirmBtn(scope.row)"
                        :content="getResponsibleLeaderConfirmTip(scope.row)"
                        :disabled="canConfirmResponsibleLeader(scope.row)"
                        placement="top"
                      >
                        <span>
                          <el-button
                            type="success"
                            link
                            size="small"
                            :disabled="!canConfirmResponsibleLeader(scope.row)"
                            @click="handleResponsibleLeaderConfirm(scope.row)"
                          >点击审批</el-button>
                        </span>
                      </el-tooltip>
                      <span v-else class="tester-popover-pending">待审批</span>
                    </div>
                  </div>
                </el-popover>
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
                <el-tag :type="scope.row.approverId ? 'success' : 'info'" size="small">
                  {{ getAutoApproverText(scope.row) }}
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
                  <el-tooltip
                    v-if="showSubmitterConfirmBtn(scope.row)"
                    content="只有提交人可以确认提交"
                    :disabled="canSubmitterConfirm(scope.row)"
                    placement="top"
                  >
                    <span>
                      <el-button
                        type="success"
                        link
                        size="small"
                        :disabled="!canSubmitterConfirm(scope.row)"
                        @click="handleSubmitterConfirm(scope.row)"
                      >确认提交</el-button>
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
      </div>
    </div>

    <!-- 新建审批弹窗 -->
    <el-dialog v-model="createDialogVisible" title="新建成果审批" width="500px" :close-on-click-modal="false">
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="业务类型">
          <el-tag>{{ businessName }}</el-tag>
        </el-form-item>
        <el-form-item label="取样编号">
          <el-tag type="primary">{{ selectedSample?.sampingCode }}</el-tag>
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
          </el-upload>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="3" />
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
      @success="getApprovalList"
    />

    <!-- Excel预览弹窗 -->
    <ExcelPreview 
      v-model="previewDialogVisible" 
      :url="previewFileUrl"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Search, Plus, Document, Folder, Location } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listResultApproval, addResultApproval, updateResultApproval, delResultApproval } from '@/api/project/soiltest/resultApproval'
import { listEntrust } from '@/api/project/soiltest/entrust'
import { listSampingByProjectId } from '@/api/project/soiltest/entrustsamping'
import { getWaterCorrosionProcessBySamplingId } from '@/api/project/soiltest/waterCorrosionProcess'
import { getSoilSolubleSaltProcessBySamplingId } from '@/api/project/soiltest/soilSolubleSaltProcess'
import { getProjectExtInfo } from '@/api/project/projectinfo'
import { getToken } from '@/utils/auth'
import useProjectStore from '@/store/modules/project'
import useUserStore from '@/store/modules/user'
import { getRequiredTesterRoles, getTesterRoleByKey } from '@/utils/testerRole'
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

// 左侧树
const treeLoading = ref(false)
const entrustList = ref([])
const selectedEntrustId = ref(null)
const searchKeyword = ref('')
const treeData = ref([])
const allSamples = ref([])
const treeProps = { children: 'children', label: 'label' }
const selectedSample = ref(null)

function getSamplingId(sample = selectedSample.value) {
  return sample?.sampingId || sample?.sampleId || sample?.id || ''
}

// 右侧列表
const listLoading = ref(false)
const approvalList = ref([])

// 新建弹窗
const createDialogVisible = ref(false)
const createForm = ref({ generateType: 0, resultFilePath: '', remark: '' })

// 审批弹窗
const approvalDialogVisible = ref(false)
const currentApproval = ref(null)

// 预览弹窗
const previewDialogVisible = ref(false)
const previewFileUrl = ref('')

// 上传配置
const uploadUrl = computed(() => import.meta.env.VITE_APP_BASE_API + '/common/upload')
const uploadHeaders = computed(() => ({ Authorization: 'Bearer ' + getToken() }))

// 根据搜索关键词过滤树数据
const filteredTreeData = computed(() => {
  if (!searchKeyword.value) {
    return treeData.value
  }
  const keyword = searchKeyword.value.toLowerCase()
  const clonedData = JSON.parse(JSON.stringify(treeData.value))
  
  return clonedData.filter(drillHole => {
    if (drillHole.label.toLowerCase().includes(keyword)) {
      return true
    }
    const matchedChildren = drillHole.children?.filter(sample =>
      sample.label.toLowerCase().includes(keyword)
    )
    if (matchedChildren && matchedChildren.length > 0) {
      drillHole.children = matchedChildren
      return true
    }
    return false
  })
})

// 获取委托列表
async function fetchEntrustList() {
  if (!projectStore.id) return
  
  try {
    const res = await listEntrust({
      projectId: projectStore.id,
      testType: null,
      pageNum: 1,
      pageSize: 99999
    })
    
    if (res.code === 200) {
      entrustList.value = res.rows.map(item => ({
        label: `${item.testType} ${item.entrustDate}`,
        value: item.id
      }))
    }
  } catch (error) {
    console.error('获取委托列表失败:', error)
  }
}

// 委托变更处理
async function handleEntrustChange() {
  selectedSample.value = null
  approvalList.value = []
  await fetchSampleData()  // 等待取样数据加载完成
  getApprovalList()  // 再获取审批列表
}

// 获取取样数据
async function fetchSampleData() {
  if (!projectStore.id) return
  
  treeLoading.value = true
  try {
    const params = {
      projectId: projectStore.id,
      pageNum: 1,
      pageSize: 99999
    }
    
    if (selectedEntrustId.value) {
      params.entrustId = selectedEntrustId.value
    }
    
    const res = await listSampingByProjectId(params)
    
    if (res.code === 200) {
      allSamples.value = res.rows || []
      buildTreeData(allSamples.value)
    }
  } catch (error) {
    console.error('获取取样数据失败:', error)
    ElMessage.error('获取取样数据失败')
  } finally {
    treeLoading.value = false
  }
}

// 构建树形数据
function buildTreeData(samples) {
  const zkMap = new Map()
  
  samples.forEach(sample => {
    const zkCode = sample.zkCode || '未知钻孔'
    if (!zkMap.has(zkCode)) {
      zkMap.set(zkCode, {
        id: 'zk_' + zkCode,
        label: zkCode,
        type: 'drillHole',
        children: []
      })
    }
    zkMap.get(zkCode).children.push({
      id: sample.id,
      label: sample.sampingCode,
      type: 'sample',
      data: sample
    })
  })
  
  treeData.value = Array.from(zkMap.values())
}

function handleNodeClick(data) {
  if (data.type === 'sample') {
    selectedSample.value = data.data
    getApprovalList()
  }
}

// 获取审批列表
function getApprovalList() {
  listLoading.value = true
  const params = {
    projectId: projectStore.id,
    businessType: props.businessType
  }
  
  // 如果选择了取样，则按取样ID查询
  if (selectedSample.value) {
    params.businessId = selectedSample.value.id
  }
  
  listResultApproval(params).then(res => {
    let list = res.rows || []
    
    // 如果选择了委托但没有选择具体取样，则按委托下的所有取样过滤
    if (selectedEntrustId.value && !selectedSample.value) {
      // allSamples 已经是根据 entrustId 筛选后的结果，直接获取所有取样ID
      const sampingIds = allSamples.value.map(s => s.id)
      
      // 过滤审批列表
      list = list.filter(item => sampingIds.includes(item.businessId))
    }
    
    approvalList.value = list
    listLoading.value = false
  }).catch(() => {
    listLoading.value = false
  })
}

// 状态相关
function getStatusType(status) {
  const types = { 0: 'info', 1: 'warning', 2: 'warning', 3: 'warning', 4: 'success', 5: 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '待提交人确认', 1: '同级审批中', 2: '负责人/审定中', 3: '待批准', 4: '已通过', 5: '已驳回' }
  return texts[status] || '未知'
}

function getApprovalStatus(row, role) {
  // 根据审批状态返回对应颜色
  const nameField = role + 'Name'
  if (row[nameField]) {
    return 'success' // 已审批
  }
  return 'info' // 待审批
}

// 判断是否显示操作栏审批按钮
function showApproveBtn(row) {
  const status = Number(row.auditStatus)
  // 状态1、2、3时都显示审批按钮
  return status >= 1 && status <= 3
}

// 判断当前用户是否可以进行操作栏审批（智能判断所有节点和角色）
function canApprove(row) {
  const userId = userStore.id
  const userRoles = userStore.roles || []
  const status = Number(row.auditStatus)

  // 第一节点：试验(土工/岩石/水工，按业务类型动态) + 校对 + 审核
  if (status === 1) {
    for (const role of getRequiredTesterRoles(row.businessType)) {
      if (userRoles.includes(role.key) && !row[role.idField]) return true
    }
    // 校对角色且未确认
    if (userRoles.includes('verification') && !row.checkerId) return true
    // 审核角色且未确认
    if (userRoles.includes('checker') && !row.auditorId) return true
    return false
  }

  // 第二节点：项目负责人节点（项目负责人自动通过 + 现场/专业负责人审批）和审定
  if (status === 2) {
    if (userId == row.responsibleLeaderId && !row.responsibleLeaderTime) return true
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
  const status = Number(row.auditStatus)
  
  if (status === 1) {
    const missingRoles = []
    for (const role of getRequiredTesterRoles(row.businessType)) {
      if (!row[role.idField]) missingRoles.push(role.label)
    }
    if (!row.checkerId) missingRoles.push('校对')
    if (!row.auditorId) missingRoles.push('审核')
    return `该节点需要「${missingRoles.join('、')}」角色确认`
  }
  
  if (status === 2) {
    const missingRoles = []
    if (!row.responsibleLeaderTime) missingRoles.push(getResponsibleLeaderLabel(row))
    if (!row.authorizeId) missingRoles.push('审定')
    return `该节点需要「${missingRoles.join('、')}」角色确认`
  }
  
  if (status === 3) {
    return '该节点需要「批准」角色确认'
  }
  
  return ''
}

function showSubmitterConfirmBtn(row) {
  return Number(row.auditStatus) === 0
}

function canSubmitterConfirm(row) {
  return row.submitterId == userStore.id
}

function handleSubmitterConfirm(row) {
  ElMessageBox.confirm('确认提交后将推送给试验、校对、审核人员处理，确定继续吗？', '提交人确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    updateResultApproval({ id: row.id, auditStatus: 1 }).then(res => {
      if (res.code === 200) {
        ElMessage.success('提交确认成功')
        getApprovalList()
      }
    })
  }).catch(() => {})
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

// ===== 试验子角色（土工/岩石/水工）单列汇总确认 =====
// 该行业务类型需要的试验子角色列表
function getRowTesterRoles(row) {
  return getRequiredTesterRoles(row.businessType)
}

// 试验列汇总标签：已确认数/总数 + 颜色
function getTesterSummary(row) {
  const roles = getRequiredTesterRoles(row.businessType)
  const total = roles.length
  const confirmed = roles.filter(r => row[r.idField]).length
  let type = 'info'
  if (total > 0 && confirmed === total) type = 'success'
  else if (confirmed > 0) type = 'warning'
  return { confirmed, total, type, text: `已确认 ${confirmed}/${total}` }
}

// 当前用户是否拥有该试验子角色
function canConfirmTesterRole(roleKey) {
  return (userStore.roles || []).includes(roleKey)
}

function handleTesterConfirm(row, roleKey) {
  const role = getTesterRoleByKey(roleKey)
  if (!role) return

  ElMessageBox.confirm(`确定要进行${role.label}确认吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    const now = new Date()
    const pad = (n) => n.toString().padStart(2, '0')
    const nowStr = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
    const data = { id: row.id, auditStatus: 1 }
    data[role.idField] = userStore.id
    data[role.timeField] = nowStr

    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success(`${role.label}确认成功`)
        getApprovalList()
      }
    })
  }).catch(() => {})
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
      auditStatus: 1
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
      // 审核角色确认后，进入下一节点
      data.auditStatus = 1
    }
    
    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success(`${roleMap[role]}确认成功`)
        getApprovalList()
      }
    })
  }).catch(() => {})
}

// ===== 第二节点：现场/专业负责人确认 =====
function getResponsibleLeaderLabel(row) {
  return row?.responsibleLeaderType === 'site' ? '现场负责人' : '专业负责人'
}

function getResponsibleLeaderConfirmTip(row) {
  return `需要「${getResponsibleLeaderLabel(row)}」才能操作`
}

function getAutoProjectLeaderText(row) {
  if (!row?.reviewerId) return '待自动通过'
  return row.reviewerName ? `${row.reviewerName}（系统自动审批通过）` : '系统自动审批通过'
}

function getProjectLeaderSummary(row) {
  const confirmed = (row.reviewerId ? 1 : 0) + (row.responsibleLeaderTime ? 1 : 0)
  let type = 'info'
  if (confirmed === 2) type = 'success'
  else if (confirmed > 0) type = 'warning'
  return { confirmed, total: 2, type, text: `已确认 ${confirmed}/2` }
}

function showResponsibleLeaderConfirmBtn(row) {
  const status = Number(row.auditStatus)
  return status === 2 && row.responsibleLeaderId && !row.responsibleLeaderTime
}

function canConfirmResponsibleLeader(row) {
  return userStore.id == row.responsibleLeaderId
}

function handleResponsibleLeaderConfirm(row) {
  ElMessageBox.confirm(`确定要进行${getResponsibleLeaderLabel(row)}审批确认吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    const data = {
      id: row.id,
      auditStatus: 2,
      responsibleLeaderTime: formatDateTime(new Date())
    }
    
    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success(`${getResponsibleLeaderLabel(row)}审批确认成功`)
        getApprovalList()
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
      auditStatus: 2,
      authorizeId: userStore.id,
      authorizeTime: formatDateTime(new Date())
    }
    
    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success('审定确认成功')
        getApprovalList()
      }
    })
  }).catch(() => {})
}

function getAutoApproverText(row) {
  if (!row?.approverId) {
    return Number(row?.auditStatus) === 3 ? '待系统自动批准' : '待批准'
  }
  return row.approverName ? `${row.approverName}（系统自动批准通过）` : '系统自动批准通过'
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
        getApprovalList()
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

function handlePreview(row) {
  if (row.resultFilePath) {
    previewFileUrl.value = row.resultFilePath
    previewDialogVisible.value = true
  } else {
    ElMessage.warning('暂无成果文件可预览')
  }
}

function handleUploadSuccess(response) {
  if (response.code === 200) {
    createForm.value.resultFilePath = response.fileName
    ElMessage.success('上传成功')
  }
}

function beforeUpload(file) {
  return file.type === 'application/pdf'
}

async function submitCreate() {
  if (!selectedSample.value) {
    ElMessage.warning('请先选择样品')
    return
  }

  try {
    // 实时查询项目配置以验证负责人
    const res = await getProjectExtInfo(projectStore.id)
    if (res.code !== 200 || !res.data) {
      ElMessage.error('获取项目配置信息失败')
      return
    }
    const projectInfo = res.data
    if (!projectInfo.specialtyLeader && !projectInfo.siteLeader) {
      ElMessage.warning('项目专业负责人和现场负责人不能同时为空')
      return
    }
  } catch (error) {
    console.error('获取项目配置信息失败:', error)
    ElMessage.error('获取项目配置信息失败')
    return
  }

  // 检查过程数据是否存在
  const sampleId = getSamplingId()
  if (!sampleId) {
    ElMessage.warning('取样信息缺少基础取样ID')
    return
  }
  try {
    let hasProcessData = false
    
    // 根据业务类型检查对应的过程数据
    if (props.businessType === 4) {
      // 水腐蚀性
      const res = await getWaterCorrosionProcessBySamplingId(sampleId)
      hasProcessData = res.code === 200 && res.data
    } else if (props.businessType === 5) {
      // 土可溶盐
      const res = await getSoilSolubleSaltProcessBySamplingId(sampleId)
      hasProcessData = res.code === 200 && res.data
    } else {
      // 其他类型暂不检查
      hasProcessData = true
    }
    
    if (!hasProcessData) {
      ElMessage.error('该样品没有对应的过程数据，请先录入过程数据后再发起审批')
      return
    }
  } catch (error) {
    console.error('检查过程数据失败:', error)
    ElMessage.error('检查过程数据失败，请稍后重试')
    return
  }
  
  const data = {
    projectId: projectStore.id,
    businessType: props.businessType,
    businessId: selectedSample.value.id,
    generateType: createForm.value.generateType,
    resultFilePath: createForm.value.resultFilePath,
    remark: createForm.value.remark,
    submitterId: userStore.id,
    auditStatus: 0
  }

  // 新建后先进入提交人确认节点，确认后才推送到试验/校对/审核。

  addResultApproval(data).then(res => {
    if (res.code === 200) {
      ElMessage.success('提交成功')
      createDialogVisible.value = false
      getApprovalList()
    }
  })
}

onMounted(() => {
  fetchEntrustList()
  fetchSampleData()
  getApprovalList()  // 默认加载该项目该业务类型的所有审批列表
})
</script>

<style lang="scss" scoped>
.tester-popover {
  .tester-popover-row {
    display: flex;
    align-items: center;
    padding: 4px 0;
    font-size: 13px;
    line-height: 1.6;

    & + .tester-popover-row {
      border-top: 1px solid #f0f0f0;
    }
  }

  .tester-popover-label {
    color: #909399;
    flex-shrink: 0;
  }

  .tester-popover-done {
    color: #67c23a;
    min-width: 0;
    overflow-wrap: anywhere;
  }

  .tester-popover-pending {
    color: #909399;
  }
}

.sample-result-list {
  height: 100%;
  display: flex;
  gap: 15px;
}

.left-tree-panel {
  width: 280px;
  flex-shrink: 0;
  background: #f8f9fa;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  
  .tree-header {
    padding: 12px;
    border-bottom: 1px solid #ebeef5;
    
    .filter-item {
      display: flex;
      align-items: center;
      margin-bottom: 10px;
      
      .filter-label {
        font-size: 13px;
        margin-right: 10px;
        white-space: nowrap;
      }
    }
  }
  
  .tree-content {
    flex: 1;
    overflow: auto;
    padding: 10px;
  }
  
  .tree-node {
    display: flex;
    align-items: center;
    gap: 5px;
  }
}

.right-list-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  
  .panel-content {
    height: 100%;
    display: flex;
    flex-direction: column;
  }
  
  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    padding-right: 15px;
    
    .sample-info {
      display: flex;
      align-items: center;
      gap: 10px;
      
      h3 {
        margin: 0;
        font-size: 16px;
      }
    }
  }
  
  .approval-list {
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
  
  .empty-panel {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}
</style>
