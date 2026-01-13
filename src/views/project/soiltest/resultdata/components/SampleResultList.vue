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
      <div v-if="selectedSample" class="panel-content" v-loading="listLoading">
        <div class="panel-header">
          <div class="sample-info">
            <h3>{{ businessName }} - 成果审批</h3>
            <el-tag type="primary">{{ selectedSample.sampingCode }}</el-tag>
          </div>
          <el-button type="primary" :icon="Plus" size="small" @click="handleCreate">
            新建成果审批
          </el-button>
        </div>

        <!-- 成果审批列表 -->
        <div class="approval-list">
          <el-table :data="approvalList" stripe border size="small">
            <el-table-column prop="id" label="ID" width="80" show-overflow-tooltip />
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
            <el-table-column prop="submitterName" label="提交人" min-width="80" />
            <el-table-column prop="submitTime" label="提交时间" width="140" />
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
            <el-table-column label="操作" width="150" fixed="right">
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
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      
      <div v-else class="empty-panel">
        <el-empty description="请在左侧选择取样" />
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Search, Plus, Document, Folder, Location } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { listResultApproval, addResultApproval } from '@/api/project/soiltest/resultApproval'
import { listEntrust } from '@/api/project/soiltest/entrust'
import { listSampingByProjectId } from '@/api/project/soiltest/entrustsamping'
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

// 左侧树
const treeLoading = ref(false)
const entrustList = ref([])
const selectedEntrustId = ref(null)
const searchKeyword = ref('')
const treeData = ref([])
const allSamples = ref([])
const treeProps = { children: 'children', label: 'label' }
const selectedSample = ref(null)

// 右侧列表
const listLoading = ref(false)
const approvalList = ref([])

// 新建弹窗
const createDialogVisible = ref(false)
const createForm = ref({ generateType: 0, resultFilePath: '', remark: '' })

// 审批弹窗
const approvalDialogVisible = ref(false)
const currentApproval = ref(null)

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
function handleEntrustChange() {
  selectedSample.value = null
  approvalList.value = []
  fetchSampleData()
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
  if (!selectedSample.value) return
  listLoading.value = true
  listResultApproval({
    businessType: props.businessType,
    businessId: selectedSample.value.id
  }).then(res => {
    approvalList.value = res.rows || []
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
  const texts = { 0: '待提交', 1: '同级审批中', 2: '待审定', 3: '待批准', 4: '已通过', 5: '已驳回' }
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

function canApprove(row) {
  return row.auditStatus >= 1 && row.auditStatus <= 3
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
  return file.type === 'application/pdf'
}

function submitCreate() {
  const data = {
    projectId: projectStore.id,
    businessType: props.businessType,
    businessId: selectedSample.value.id,
    generateType: createForm.value.generateType,
    resultFilePath: createForm.value.resultFilePath,
    remark: createForm.value.remark,
    submitterId: userStore.id
  }
  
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
})
</script>

<style lang="scss" scoped>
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
