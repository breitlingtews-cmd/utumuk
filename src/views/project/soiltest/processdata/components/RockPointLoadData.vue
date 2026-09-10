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

        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          <el-button type="success" icon="Upload" @click="handleUpload">上传数据</el-button>
          <el-button type="danger" icon="Delete" @click="handleDeleteAll">删除项目数据</el-button>
          <el-button icon="Setting" :loading="headerConfigLoading" @click="handleHeaderConfig">配置</el-button>
          <el-button
            type="success"
            plain
            icon="Download"
            :loading="originalExporting"
            @click="handleOriginalExport"
          >导出原始记录</el-button>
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
        <el-input v-model="headerConfigForm.reportDate" placeholder="例如：2026.06" maxlength="20" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="headerConfigDialogVisible = false">取 消</el-button>
      <el-button type="primary" :loading="headerConfigSaving" @click="submitHeaderConfig">保 存</el-button>
    </template>
  </el-dialog>

  <el-dialog
    v-model="originalExportDialogVisible"
    title="导出原始记录"
    width="500px"
    :close-on-click-modal="false"
    :close-on-press-escape="!originalExporting"
    :show-close="!originalExporting"
  >
    <el-form v-loading="originalExportConfigLoading" label-width="110px" :disabled="originalExporting">
      <el-form-item label="导出格式">
        <el-radio-group v-model="originalExportFormat">
          <el-radio label="excel">Excel</el-radio>
          <el-radio label="pdf">PDF</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="执行标准">
        <el-select v-model="originalExportExecutionStandard" style="width: 100%">
          <el-option
            v-for="item in rockPointLoadStandardOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="仪器设备">
        <el-checkbox v-model="originalExportInstrumentChecked">
          点荷载试验仪(DHY-2型/KSY-Y12)
        </el-checkbox>
      </el-form-item>
      <el-form-item label="风化程度列">
        <el-radio-group v-model="weatheringExportOption">
          <el-radio label="exclude">不导出</el-radio>
          <el-radio label="include">导出</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :disabled="originalExporting" @click="originalExportDialogVisible = false">取 消</el-button>
      <el-button type="primary" :loading="originalExporting"
                 :disabled="originalExportConfigLoading" @click="confirmOriginalExport">
        {{ originalExporting ? (originalExportFormat === 'pdf' ? '正在生成 PDF...' : '正在生成 Excel...') : '导 出' }}
      </el-button>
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
import {
  listRockPointLoadOriginal,
  importRockPointLoadOriginal,
  exportRockPointLoadProjectOriginal,
  delRockPointLoadOriginalByProject
} from '@/api/project/soiltest/original'
import { previewRockPointLoadReport, getRockPointLoadReportHeaderConfig, saveRockPointLoadReportHeaderConfig } from '@/api/project/soiltest/reportPreview'
import { getConfigKey } from '@/api/manage/system/config'
import download from '@/plugins/download'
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
const originalExporting = ref(false)
const originalExportDialogVisible = ref(false)
const originalExportConfigLoading = ref(false)
const originalExportFormat = ref('excel')
const weatheringExportOption = ref('exclude')
const rockPointLoadStandardOptions = [
  { value: 'GB_T_50266_2013', label: 'GB/T 50266-2013' },
  { value: 'JTG_E41_2005', label: 'JTG E41-2005' },
  { value: 'TB_10115_2014', label: 'TB 10115-2014' },
  { value: 'SL_T_264_2020', label: 'SL/T 264-2020' },
  { value: 'OTHER', label: '其它' }
]
const originalExportExecutionStandard = ref(rockPointLoadStandardOptions[0].value)
const originalExportInstrumentChecked = ref(true)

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
  reportDate: '',
  executionStandard: rockPointLoadStandardOptions[0].value,
  instrumentChecked: true
})


const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  drillHoleNo: undefined,
  sampleNo: undefined,
  orderByColumn: 'createTime',
  isAsc: 'asc'
})

function prepareOriginalApproval() {
  return { keyword: queryParams.value.sampleNo || queryParams.value.drillHoleNo || '' }
}
defineExpose({ prepareOriginalApproval })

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
      { label: '基本信息', colspan: 6 },
      { label: '试验条件', colspan: 2 },
      { label: '加载方向尺寸', colspan: 3 },
      { label: '试样尺寸与质量', colspan: 4 },
      { label: '试验结果', colspan: 4 },
      ''
    ],
    [
      '试样编号', '钻孔编号', '取样深度(m)', '野外定名', '岩石颜色', '风化程度',
      '试验类别(轴向，径向，不规则)', '试验状态',
      '加载点高度(mm)', '试样长(mm)', '试样宽(mm)',
      '破坏面高度(mm)', '破坏面宽度(mm)', '质量(g)', 'De(mm)',
      '破坏荷载P(KN)', '未修正点荷载强度Is(MPa)', '点荷载强度指数Is(50)(MPa)', '各向异性指数Ia(50) =I＇S(50)/ I＇＇S(50)  ',
      '备注:单轴抗压强度'
    ]
  ],
  columns: [
    { data: 'sampleNo', width: 120 },
    { data: 'drillHoleNo', width: 140 },
    { data: 'sampleDepth', width: 100, type: 'numeric' },
    { data: 'fieldName', width: 120 },
    { data: 'rockColor', width: 80 },
    { data: 'weatheringDegree', width: 90 },
    { data: 'testType', width: 100 },
    { data: 'testState', width: 80 },
    { data: 'loadingPointHeight', width: 100, type: 'numeric' },
    { data: 'sampleLength', width: 90, type: 'numeric' },
    { data: 'sampleWidth', width: 90, type: 'numeric' },
    { data: 'failureHeight', width: 100, type: 'numeric' },
    { data: 'failureWidth', width: 100, type: 'numeric' },
    { data: 'mass', width: 80, type: 'numeric' },
    { data: 'de', width: 70, type: 'numeric' },
    { data: 'failureLoad', width: 100, type: 'numeric' },
    { data: 'uncorrectedStrength', width: 80, type: 'numeric' },
    { data: 'pointLoadIndex', width: 90, type: 'numeric' },
    { data: 'anisotropyIndex', width: 70, type: 'numeric' },
    { data: 'uniaxialStrength', width: 110, type: 'numeric' }
  ]
}))

onMounted(() => {
  getList()
  getConfigKey('sys.document.server').then(res => {
    if (res.msg) documentServerUrl.value = res.msg
  }).catch(e => console.warn('获取文档服务地址失败:', e))
})



async function getList() {
  loading.value = true
  try {
    const res = await listRockPointLoadOriginal({
      projectId: projectStore.id,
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
    const res = await importRockPointLoadOriginal(uploadFile.value, projectStore.id)
    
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

async function handleOriginalExport() {
  if (originalExporting.value || originalExportConfigLoading.value) return
  if (!projectStore.id) {
    ElMessage.warning('请先选择项目')
    return
  }
  weatheringExportOption.value = 'exclude'
  originalExportFormat.value = 'excel'
  originalExportExecutionStandard.value = rockPointLoadStandardOptions[0].value
  originalExportInstrumentChecked.value = true
  originalExportDialogVisible.value = true
  originalExportConfigLoading.value = true
  try {
    const res = await getRockPointLoadReportHeaderConfig(projectStore.id)
    if (res.code === 200 && res.data) {
      originalExportExecutionStandard.value = res.data.executionStandard || rockPointLoadStandardOptions[0].value
      originalExportInstrumentChecked.value = res.data.instrumentChecked !== false
    } else {
      ElMessage.warning(res.msg || '未读取到已保存配置，已使用默认值')
    }
  } catch (error) {
    console.error('获取原始记录导出配置失败:', error)
    ElMessage.warning('未读取到已保存配置，已使用默认值')
  } finally {
    originalExportConfigLoading.value = false
  }
}

async function confirmOriginalExport() {
  if (originalExporting.value || originalExportConfigLoading.value) return
  originalExporting.value = true
  try {
    const res = await exportRockPointLoadProjectOriginal({
      format: originalExportFormat.value,
      includeWeatheringDegree: weatheringExportOption.value === 'include',
      executionStandard: originalExportExecutionStandard.value,
      instrumentChecked: originalExportInstrumentChecked.value
    })
    if (res.code === 200 && res.data) {
      download.resource(res.data)
      originalExportDialogVisible.value = false
      ElMessage.success('原始记录已生成，开始下载')
    } else {
      ElMessage.error(res.msg || '导出失败')
    }
  } catch (error) {
    console.error('导出岩石点荷载原始记录失败:', error)
    ElMessage.error(error?.message || '导出失败，请重试')
  } finally {
    originalExporting.value = false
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
    const res = await previewRockPointLoadReport(projectStore.id)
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
    const res = await getRockPointLoadReportHeaderConfig(projectStore.id)
    if (res.code === 200 && res.data) {
      headerConfigForm.value = {
        projectId: projectStore.id,
        entrustingOrganization: res.data.entrustingOrganization || '',
        projectName: res.data.projectName || '',
        testNumber: res.data.testNumber || '',
        reportDate: res.data.reportDate || '',
        executionStandard: res.data.executionStandard || rockPointLoadStandardOptions[0].value,
        instrumentChecked: res.data.instrumentChecked !== false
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
    const res = await saveRockPointLoadReportHeaderConfig({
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

async function openRPreview(filePath) {
  const el = previewRef.value
  if (!el) { ElMessage.warning('预览组件未就绪'); return }
  const url = filePath.startsWith('/profile') ? filePath : (import.meta.env.VITE_APP_BASE_API + filePath)
  const fileName = decodeURIComponent(filePath.split('/').pop()) || '成果表.xls'
  if (!el.preview) { el.setAttribute('src', ''); await new Promise(r => setTimeout(r, 80)) }
  if (el.preview) {
    el.preview.style.display = 'block'
    if (el._loadingElement) { el.preview.appendChild(el._loadingElement); el._loadingElement.style.setProperty('display', 'block') }
    if (el.previewContextPdf && el.previewContext && el.previewContext.contains(el.previewContextPdf)) { el.previewContext.removeChild(el.previewContextPdf) }
    el.previewContextPdf = document.createElement('div')
    el.previewContextPdf.setAttribute('class', 'r-preview-context-pdf')
    el.previewContext?.appendChild(el.previewContextPdf)
    if (el.previewIframe) { el.previewIframe.setAttribute('sandbox', 'allow-scripts allow-same-origin allow-forms allow-popups allow-modals allow-downloads') }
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
