<template>
  <!-- 上传数据对话框 -->
  <el-dialog
    v-model="uploadDialogVisible"
    title="导入土工试验数据"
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
        <el-form-item label="野外编号">
          <el-input
            v-model="queryParams.fieldNo"
            placeholder="请输入野外编号"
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

        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          <el-button type="success" icon="Upload" @click="handleUpload">上传数据</el-button>
          <el-button type="danger" icon="Delete" @click="handleDeleteAll">删除项目数据</el-button>
          <el-button icon="Setting" :loading="headerConfigLoading" @click="handleHeaderConfig">配置</el-button>
          <el-button type="warning" icon="View" :loading="previewing" @click="handlePreview">预览成果表</el-button>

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

  <!-- 全屏预览组件 -->
  <r-preview v-if="documentServerUrl" ref="previewRef" :baseUrl="documentServerUrl"></r-preview>

  <el-dialog
    v-model="headerConfigDialogVisible"
    title="成果表表头配置"
    width="520px"
    :close-on-click-modal="false"
  >
    <el-form ref="headerConfigRef" :model="headerConfigForm" label-width="90px">
      <el-form-item label="委托单位" prop="entrustingOrganization">
        <CompanySelect
          v-model="headerConfigForm.entrustingOrganization"
          placeholder="请选择或输入委托单位"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="工程名称" prop="projectName">
        <el-input v-model="headerConfigForm.projectName" placeholder="请输入工程名称" maxlength="500" />
      </el-form-item>
      <el-form-item label="试验编号" prop="testNumber">
        <el-input v-model="headerConfigForm.testNumber" placeholder="请输入试验编号" maxlength="255" />
      </el-form-item>
      <el-form-item label="报告日期" prop="reportDate">
        <el-input v-model="headerConfigForm.reportDate" placeholder="例如：2026/06" maxlength="20" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="headerConfigDialogVisible = false">取 消</el-button>
      <el-button type="primary" :loading="headerConfigSaving" @click="submitHeaderConfig">保 存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from "element-plus"
import { HotTable } from "@handsontable/vue3"
import "handsontable/dist/handsontable.full.css"
import { registerAllModules } from "handsontable/registry"
import { registerLanguageDictionary, zhCN } from 'handsontable/i18n'
import { UploadFilled } from '@element-plus/icons-vue'
import CompanySelect from '@/components/CompanySelect'
import { listGeoOriginal, importGeoOriginal, delGeoOriginalByProject } from '@/api/project/soiltest/original'
import { previewGeoReport, getGeoReportHeaderConfig, saveGeoReportHeaderConfig } from '@/api/project/soiltest/reportPreview'
import { getConfigKey } from '@/api/manage/system/config'
import '@ranui/preview'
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

// 预览相关
const previewing = ref(false)
const previewRef = ref(null)
const documentServerUrl = ref('')

// 成果表表头配置
const headerConfigDialogVisible = ref(false)
const headerConfigLoading = ref(false)
const headerConfigSaving = ref(false)
const headerConfigRef = ref(null)
const headerConfigForm = ref({
  projectId: '',
  entrustingOrganization: '',
  projectName: '',
  testNumber: '',
  reportDate: ''
})



const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  drillHoleNo: undefined,
  fieldNo: undefined,
  sampleNo: undefined,
  orderByColumn: 'createTime',
  isAsc: 'asc'
})

const TRIAXIAL_HEADER_MAP = {
  UU: {
    groupLabel: '三轴(UU)',
    cohesionLabel: '凝聚力Cu(kPa)',
    frictionLabel: '摩擦角Φu(°)'
  },
  CU: {
    groupLabel: '三轴(CU)',
    cohesionLabel: '凝聚力Ccu(kPa)',
    frictionLabel: '摩擦角Φcu(°)'
  },
  CD: {
    groupLabel: '三轴(CD)',
    cohesionLabel: '凝聚力Cd(kPa)',
    frictionLabel: '摩擦角Φd(°)'
  },
  MIXED: {
    groupLabel: '三轴(多方法)',
    cohesionLabel: '凝聚力C(kPa)',
    frictionLabel: '摩擦角Φ(°)'
  }
}

function normalizeTriaxialMethod(method) {
  if (!method) {
    return null
  }
  const normalized = String(method).trim().replace(/\s+/g, '').toUpperCase()
  if (normalized.includes('不固结不排水')) {
    return 'UU'
  }
  if (normalized.includes('固结不排水')) {
    return 'CU'
  }
  if (normalized.includes('固结排水')) {
    return 'CD'
  }
  if (normalized.includes('UU')) {
    return 'UU'
  }
  if (normalized.includes('CU')) {
    return 'CU'
  }
  if (normalized.includes('CD')) {
    return 'CD'
  }
  return null
}

const triaxialHeaderConfig = computed(() => {
  const methods = [...new Set(
    tableData.value
      .map(item => normalizeTriaxialMethod(item?.triaxialTestMethod))
      .filter(Boolean)
  )]

  if (methods.length === 0) {
    return TRIAXIAL_HEADER_MAP.UU
  }
  if (methods.length === 1) {
    return TRIAXIAL_HEADER_MAP[methods[0]] || TRIAXIAL_HEADER_MAP.UU
  }
  return TRIAXIAL_HEADER_MAP.MIXED
})

// 土工试验数据表头配置（按模版2顺序）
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
  fixedColumnsLeft: 5,
  rowHeights: 35,
  nestedHeaders: [
    // 第一行表头 - 大分类（按模版2顺序）
    [
      { label: '基本数据', colspan: 5 },
      { label: '土  的  物  理  性  质', colspan: 6 },
      { label: '界 限 含 水 率', colspan: 4 },
      { label: '剪切试验', colspan: 3 },
      { label: triaxialHeaderConfig.value.groupLabel, colspan: 2 },
      { label: '无侧限压缩', colspan: 3 },
      { label: '固结系数(时间平方根法)', colspan: 2 },
      { label: '压  缩  性', colspan: 2 },
      { label: '先期固结压力', colspan: 3 },
      { label: '颗    粒    组    成', colspan: 6 },
      { label: '界 限 粒 径', colspan: 3 },
      { label: '界限系数', colspan: 2 },
      { label: '休 止 角', colspan: 2 },
      { label: '土的膨胀特性', colspan: 1 },
      { label: '渗透系数(t90)', colspan: 1 },
      { label: '土的化学分析', colspan: 2 },
      { label: '工程分类', colspan: 2 },
      { label: '土的描述说明', colspan: 2 }
    ],
    // 第二行表头 - 子分类
    [
      '室内编号', '土样编号', '土层编号', '钻孔编号', '取土深度(m)',
      '含水率W(%)', '土粒比重Gs', '湿密度ρ0(g/cm³)', '干密度ρd(g/cm³)', '饱和度Sr(%)', '孔隙比e',
      '液限Wl(%)', '塑限Wp(%)', '塑性指数Ip', '液性指数Il',
      '试验方法', '凝聚力C(kPa)', '摩擦角Φ(°)',
      triaxialHeaderConfig.value.cohesionLabel, triaxialHeaderConfig.value.frictionLabel,
      '原状qu(kPa)', '重塑qu\'(kPa)', '灵敏度St',
      '荷重100kPa(10⁻³cm²/s)', '荷重200kPa(10⁻³cm²/s)',
      '压缩系数av1-2(MPa⁻¹)', '压缩模量Es1-2(MPa)',
      '先期固结压力Pc(kPa)', '压缩指数Cc', '回弹指数Cs',
      '砾石>2.00(%)', '粗砂2.00~0.50(%)', '中砂0.50~0.25(%)', '细砂0.25~0.075(%)', '粉粒0.075~0.005(%)', '粘粒<0.005(%)',
      '有效粒径d10(mm)', '平均粒径d50(mm)', '限制粒径d60(mm)',
      '不均匀系数Cu', '曲率系数Cc',
      '风干αc(°)', '水下αm(°)',
      '自由膨胀率δef(%)',
      '荷重50kPa(10⁻⁷cm/s)',
      '有机质含量(%)', '酸碱度pH',
      '状态或密度', '土样分类与定名',
      '颜色', '土样描述'
    ]
  ],
  columns: [
    // 基本数据 (5列)
    { data: 'labNo', width: 80 },
    { data: 'sampleNo', width: 80 },
    { data: 'layerNo', width: 80 },
    { data: 'drillHoleNo', width: 80 },
    { data: 'depth', width: 70 },
    // 土的物理性质 (6列)
    { data: 'waterContent', width: 70 },
    { data: 'specificGravity', width: 60 },
    { data: 'naturalDensity', width: 70 },
    { data: 'dryDensity', width: 70 },
    { data: 'saturation', width: 60 },
    { data: 'voidRatio', width: 60 },
    // 界限含水率 (4列)
    { data: 'liquidLimit', width: 60 },
    { data: 'plasticLimit', width: 60 },
    { data: 'plasticityIndex', width: 60 },
    { data: 'liquidityIndex', width: 60 },
    // 剪切试验 (3列)
    { data: 'shearMethod', width: 60 },
    { data: 'cohesionC', width: 70 },
    { data: 'internalFrictionAngle', width: 70 },
    // 三轴UU (2列) - 新增
    { data: 'triaxialUuCohesionCu', width: 80 },
    { data: 'triaxialUuFrictionAngle', width: 80 },
    // 无侧限压缩 (3列) - 新增
    { data: 'unconfinedStrengthUndisturbed', width: 80 },
    { data: 'unconfinedStrengthRemolded', width: 80 },
    { data: 'sensitivitySt', width: 70 },
    // 固结系数 (2列)
    { data: 'cv100', width: 80 },
    { data: 'cv200', width: 80 },
    // 压缩性 (2列)
    { data: 'compressibilityCoeffA12', width: 80 },
    { data: 'compressionModulusEs12', width: 80 },
    // 先期固结压力 (3列)
    { data: 'preConsolidationPressure', width: 80 },
    { data: 'compressionIndexCc', width: 60 },
    { data: 'swellingIndexCs', width: 60 },
    // 颗粒组成 (6列)
    { data: 'particleGravel', width: 70 },
    { data: 'particleSandCoarse', width: 70 },
    { data: 'particleSandMedium', width: 70 },
    { data: 'particleSandFine', width: 70 },
    { data: 'particleSilt', width: 80 },
    { data: 'particleClay', width: 70 },
    // 界限粒径 (3列) - 新增
    { data: 'effectiveDiameterD10', width: 80 },
    { data: 'averageDiameterD50', width: 80 },
    { data: 'limitingDiameterD60', width: 80 },
    // 界限系数 (2列) - 新增
    { data: 'uniformityCoeffCu', width: 80 },
    { data: 'curvatureCoeffCc', width: 80 },
    // 休止角 (2列) - 新增
    { data: 'angleOfReposeDry', width: 70 },
    { data: 'angleOfReposeWet', width: 70 },
    // 土的膨胀特性 (1列) - 新增
    { data: 'freeSwellingRatio', width: 80 },
    // 渗透系数 (1列) - 新增
    { data: 'permeabilityCoeff50kpa', width: 90 },
    // 土的化学分析 (2列)
    { data: 'organicContent', width: 70 },
    { data: 'phValue', width: 60 },
    // 工程分类 (2列)
    { data: 'soilState', width: 70 },
    { data: 'soilClassification', width: 100 },
    // 土的描述说明 (2列)
    { data: 'soilColor', width: 60 },
    { data: 'soilDescription', width: 150 }
  ]
}))

onMounted(() => {
  getList()
  // 获取文档服务地址
  getConfigKey('sys.document.server').then(res => {
    if (res.msg) {
      documentServerUrl.value = res.msg
    }
  }).catch(e => console.warn('获取文档服务地址失败:', e))
})



async function getList() {
  loading.value = true
  try {
    const res = await listGeoOriginal({
      projectId: projectStore.id,
      drillHoleNo: queryParams.value.drillHoleNo,
      sampleNo: queryParams.value.sampleNo,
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
  queryParams.value.fieldNo = undefined
  queryParams.value.sampleNo = undefined
  handleQuery()
}

function handleUpload() {
  uploadDialogVisible.value = true
  uploadFile.value = null
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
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

  uploading.value = true
  try {
  const res = await importGeoOriginal(uploadFile.value, projectStore.id)
    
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
      '确定要删除当前项目的所有土工试验数据吗？此操作不可恢复。',
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await delGeoOriginalByProject(projectStore.id)
    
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

// 预览成果表
async function handlePreview() {
  if (!projectStore.id) {
    ElMessage.warning('请先选择项目')
    return
  }
  previewing.value = true
  try {
    const res = await previewGeoReport(projectStore.id)
    if (res.code === 200 && res.data) {
      await openRPreview(res.data)
    } else {
      ElMessage.error(res.msg || '预览失败')
    }
  } catch (error) {
    console.error('预览失败:', error)
    ElMessage.error('预览失败: ' + (error.message || '未知错误'))
  } finally {
    previewing.value = false
  }
}

// 打开成果表表头配置
async function handleHeaderConfig() {
  if (!projectStore.id) {
    ElMessage.warning('请先选择项目')
    return
  }
  headerConfigLoading.value = true
  try {
    const res = await getGeoReportHeaderConfig(projectStore.id)
    if (res.code === 200 && res.data) {
      headerConfigForm.value = {
        projectId: projectStore.id,
        entrustingOrganization: res.data.entrustingOrganization || '',
        projectName: res.data.projectName || '',
        testNumber: res.data.testNumber || '',
        reportDate: res.data.reportDate || ''
      }
      headerConfigDialogVisible.value = true
    } else {
      ElMessage.error(res.msg || '获取配置失败')
    }
  } catch (error) {
    console.error('获取配置失败:', error)
    ElMessage.error('获取配置失败: ' + (error.message || '未知错误'))
  } finally {
    headerConfigLoading.value = false
  }
}

async function submitHeaderConfig() {
  if (!projectStore.id) {
    ElMessage.warning('请先选择项目')
    return
  }
  headerConfigSaving.value = true
  try {
    const res = await saveGeoReportHeaderConfig({
      ...headerConfigForm.value,
      projectId: projectStore.id
    })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      headerConfigDialogVisible.value = false
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  } catch (error) {
    console.error('保存配置失败:', error)
    ElMessage.error('保存配置失败: ' + (error.message || '未知错误'))
  } finally {
    headerConfigSaving.value = false
  }
}

// 使用 r-preview 组件打开预览
async function openRPreview(filePath) {
  const el = previewRef.value
  if (!el) {
    ElMessage.warning('预览组件未就绪')
    return
  }
  const url = filePath.startsWith('/profile') ? filePath : (import.meta.env.VITE_APP_BASE_API + filePath)
  const fileName = decodeURIComponent(filePath.split('/').pop()) || '成果表.xls'
  if (!el.preview) {
    el.setAttribute('src', '')
    await new Promise(resolve => setTimeout(resolve, 80))
  }
  if (el.preview) {
    el.preview.style.display = 'block'
    if (el._loadingElement) {
      el.preview.appendChild(el._loadingElement)
      el._loadingElement.style.setProperty('display', 'block')
    }
    if (el.previewContextPdf && el.previewContext && el.previewContext.contains(el.previewContextPdf)) {
      el.previewContext.removeChild(el.previewContextPdf)
    }
    el.previewContextPdf = document.createElement('div')
    el.previewContextPdf.setAttribute('class', 'r-preview-context-pdf')
    el.previewContext?.appendChild(el.previewContextPdf)
    if (el.previewIframe) {
      el.previewIframe.setAttribute('sandbox', 'allow-scripts allow-same-origin allow-forms allow-popups allow-modals allow-downloads')
    }
  }
  try {
    const response = await fetch(url)
    const blob = await response.blob()
    const file = new File([blob], fileName, { type: blob.type })
    el.handleFile(file)
  } catch (e) {
    console.error('预览文件加载失败:', e)
    el.setAttribute('src', url)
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
