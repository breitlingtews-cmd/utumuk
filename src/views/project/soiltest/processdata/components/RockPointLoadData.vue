<template>
  <!-- 上传数据对话框 -->
  <el-dialog
    v-model="uploadDialogVisible"
    title="导入岩石点载荷试验数据"
    width="500px"
    :close-on-click-modal="false"
  >
    <el-upload
      ref="uploadRef"
      :auto-upload="false"
      :limit="1"
      :on-change="handleFileChange"
      :on-exceed="handleExceed"
      accept=".xlsx,.xls"
      drag
    >
      <el-icon class="el-icon--upload"><upload-filled /></el-icon>
      <div class="el-upload__text">
        将文件拖到此处，或<em>点击上传</em>
      </div>
      <template #tip>
        <div class="el-upload__tip">
          请上传 .xlsx 或 .xls 格式的 Excel 文件，数据从第5行开始读取
        </div>
      </template>
    </el-upload>
    <el-form-item label="关联委托" style="margin-top: 15px;" required>
      <el-select
        v-model="selectedEntrustId"
        filterable
        placeholder="请选择关联的岩样委托"
        :loading="entrustListLoading"
        style="width: 100%"
      >
        <el-option
          v-for="item in entrustList"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </el-form-item>
    <template #footer>
      <el-button @click="uploadDialogVisible = false">取 消</el-button>
      <el-button type="primary" :loading="uploading" @click="submitUpload">确认导入</el-button>
    </template>
  </el-dialog>

  <div class="data-component">
    <div class="query-condition">
      <el-form class="query-form" :model="queryParams" ref="queryRef" :inline="true">
        <el-form-item label="钻孔编号">
          <el-input
            v-model="queryParams.drillHoleNo"
            placeholder="请输入钻孔编号"
            clearable
            size="default"
            style="width: 140px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="试样编号">
          <el-input
            v-model="queryParams.sampleNo"
            placeholder="请输入试样编号"
            clearable
            size="default"
            style="width: 140px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="关联委托">
          <el-select
            v-model="queryParams.entrustId"
            filterable
            clearable
            placeholder="请选择委托"
            :loading="queryEntrustListLoading"
            style="width: 180px"
            @change="handleQuery"
          >
            <el-option
              v-for="item in queryEntrustList"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          <el-button type="success" icon="Upload" @click="handleUpload">上传数据</el-button>
          <el-button type="danger" icon="Delete" @click="handleDeleteAll">删除项目数据</el-button>
          <el-button type="warning" icon="Delete" @click="handleDeleteByEntrust">删除委托数据</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="handsontable-container" v-loading="loading">
      <hot-table :key="tableKey" :settings="tableSettings"></hot-table>
    </div>

    <div class="my-pagination">
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from "element-plus"
import { HotTable } from "@handsontable/vue3"
import "handsontable/dist/handsontable.full.css"
import { registerAllModules } from "handsontable/registry"
import { registerLanguageDictionary, zhCN } from 'handsontable/i18n'
import { UploadFilled } from '@element-plus/icons-vue'
import { listRockPointLoadOriginal, importRockPointLoadOriginal, delRockPointLoadOriginalByProject, delRockPointLoadOriginalByEntrust } from '@/api/project/soiltest/original'
import { listEntrust } from '@/api/project/soiltest/entrust'
import useProjectStore from '@/store/modules/project'

registerAllModules()
registerLanguageDictionary(zhCN)

const projectStore = useProjectStore()

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const tableKey = ref(0)

// 上传相关
const uploadDialogVisible = ref(false)
const uploading = ref(false)
const uploadRef = ref(null)
const uploadFile = ref(null)

// 委托相关
const entrustList = ref([])
const selectedEntrustId = ref(null)
const entrustListLoading = ref(false)

// 查询委托列表
const queryEntrustList = ref([])
const queryEntrustListLoading = ref(false)

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  drillHoleNo: undefined,
  sampleNo: undefined,
  entrustId: undefined,
  orderByColumn: 'createTime',
  isAsc: 'asc'
})

// 岩石-点荷载表头配置
const tableSettings = computed(() => ({
  data: tableData.value,
  language: 'zh-CN',
  licenseKey: 'non-commercial-and-evaluation',
  rowHeaders: true,
  colHeaders: true,
  height: '100%',
  width: '100%',
  stretchH: 'all',
  readOnly: true,
  manualColumnResize: true,
  manualRowResize: true,
  contextMenu: true,
  fixedColumnsLeft: 3,
  rowHeights: 35,
  nestedHeaders: [
    [
      { label: '基本信息', colspan: 5 },
      { label: '试验条件', colspan: 2 },
      { label: '试样尺寸与质量', colspan: 4 },
      { label: '试验结果', colspan: 4 },
      ''
    ],
    [
      '试样编号', '钻孔编号', '取样深度(m)', '野外定名', '岩石颜色',
      '试验类别(轴向，径向，不规则)', '试验状态',
      '破坏面高度(mm)', '破坏面宽度(mm)', '质量(g)', 'De(mm)',
      '破坏荷载P(KN)', '未修正点荷载强度Is(MPa)', '点荷载强度指数Is(50)(MPa)', '各向异性指数Ia(50) =I＇S(50)/ I＇＇S(50)  ',
      '备注:单轴抗压强度'
    ]
  ],
  columns: [
    { data: 'sampleNo', width: 120 },
    { data: 'drillHoleNo', width: 140 },
    { data: 'sampleDepth', width: 100 },
    { data: 'fieldName', width: 120 },
    { data: 'rockColor', width: 80 },
    { data: 'testType', width: 100 },
    { data: 'testState', width: 80 },
    { data: 'failureHeight', width: 100 },
    { data: 'failureWidth', width: 100 },
    { data: 'mass', width: 80 },
    { data: 'de', width: 70 },
    { data: 'failureLoad', width: 100 },
    { data: 'uncorrectedStrength', width: 80 },
    { data: 'pointLoadIndex', width: 90 },
    { data: 'anisotropyIndex', width: 70 },
    { data: 'uniaxialStrength', width: 110 }
  ]
}))

onMounted(() => {
  getList()
  loadQueryEntrustList()
})

// 加载查询委托列表
async function loadQueryEntrustList() {
  queryEntrustListLoading.value = true
  try {
    const res = await listEntrust({
      projectId: projectStore.id,
      testType: '岩样',
      pageNum: 1,
      pageSize: 99999
    })
    if (res.rows) {
      queryEntrustList.value = res.rows.map(item => ({
        label: `${item.testType} ${item.entrustDate}`,
        value: item.id
      }))
    }
  } catch (error) {
    console.error('加载委托列表失败:', error)
  } finally {
    queryEntrustListLoading.value = false
  }
}

async function getList() {
  loading.value = true
  try {
    const res = await listRockPointLoadOriginal({
      projectId: projectStore.id,
      sampleNo: queryParams.value.sampleNo,
      entrustId: queryParams.value.entrustId,
      pageNum: queryParams.value.pageNum,
      pageSize: queryParams.value.pageSize,
      orderByColumn: queryParams.value.orderByColumn,
      isAsc: queryParams.value.isAsc
    })
    
    if (res.code === 200) {
      tableData.value = res.rows || []
      total.value = res.total || 0
      tableKey.value++
    } else {
      tableData.value = []
      total.value = 0
      tableKey.value++
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    ElMessage.error('获取数据失败: ' + (error.message || '未知错误'))
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.value.drillHoleNo = undefined
  queryParams.value.sampleNo = undefined
  queryParams.value.entrustId = undefined
  handleQuery()
}

function handleUpload() {
  uploadDialogVisible.value = true
  uploadFile.value = null
  selectedEntrustId.value = null
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
  loadEntrustList()
}

// 加载委托列表（只加载类型为岩样的委托）
async function loadEntrustList() {
  entrustListLoading.value = true
  try {
    const res = await listEntrust({
      projectId: projectStore.id,
      testType: '岩样',
      pageNum: 1,
      pageSize: 99999
    })
    if (res.rows) {
      entrustList.value = res.rows.map(item => ({
        label: `${item.testType} ${item.entrustDate}`,
        value: item.id
      }))
    }
  } catch (error) {
    console.error('加载委托列表失败:', error)
  } finally {
    entrustListLoading.value = false
  }
}

function handleFileChange(file) {
  uploadFile.value = file.raw
}

function handleExceed() {
  ElMessage.warning('只能上传一个文件')
}

async function submitUpload() {
  if (!uploadFile.value) {
    ElMessage.warning('请选择要上传的文件')
    return
  }
  
  if (!projectStore.id) {
    ElMessage.warning('请先选择项目')
    return
  }

  if (!selectedEntrustId.value) {
    ElMessage.warning('请选择关联的委托')
    return
  }
  
  uploading.value = true
  try {
    const res = await importRockPointLoadOriginal(uploadFile.value, projectStore.id, selectedEntrustId.value)
    
    if (res && res.code === 200) {
      ElMessage.success(res.msg || res.data || '导入成功')
      uploadDialogVisible.value = false
      getList()
    } else {
      ElMessage.error(res?.msg || '导入失败')
    }
  } catch (error) {
    console.error('导入失败:', error)
    ElMessage.error('导入失败: ' + (error.message || '未知错误'))
  } finally {
    uploading.value = false
  }
}

// 删除当前项目所有数据
async function handleDeleteAll() {
  if (!projectStore.id) {
    ElMessage.warning('请先选择项目')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确定要删除当前项目的所有岩石点载荷试验数据吗？此操作不可恢复。',
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await delRockPointLoadOriginalByProject(projectStore.id)
    
    if (res.code === 200) {
      ElMessage.success('删除成功')
      getList()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 删除选择委托的数据
async function handleDeleteByEntrust() {
  if (!queryParams.value.entrustId) {
    ElMessage.warning('未选择委托')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确定要删除选择委托下的所有数据吗？此操作不可恢复。',
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await delRockPointLoadOriginalByEntrust(queryParams.value.entrustId)
    
    if (res.code === 200) {
      ElMessage.success('删除成功')
      getList()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}
</script>

<style lang="scss" scoped>
.data-component {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
}

.query-condition {
  padding: 15px 15px 0 15px;
}

.handsontable-container {
  width: 100%;
  flex-grow: 1;
  overflow: hidden;
  padding: 0 15px;
  min-height: 300px;
}

.my-pagination {
  padding: 10px 15px;
  display: flex;
  justify-content: flex-end;
}

:deep(.handsontable) {
  font-size: 12px;
}

:deep(.handsontable th) {
  background-color: #f5f7fa;
  font-weight: 600;
  text-align: center;
}

:deep(.handsontable td) {
  text-align: center;
}

:deep(.ht_clone_left) {
  box-shadow: 2px 0 5px rgba(0, 0, 0, 0.1);
}
</style>
