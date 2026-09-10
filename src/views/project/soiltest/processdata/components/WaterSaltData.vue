<template>
  <div class="water-salt-container">
    <!-- 左侧树结构 -->
    <div class="left-tree-panel">
      <div class="tree-header">
        <div class="filter-item">
          <span class="filter-label">委托</span>
          <el-select
            v-model="selectedEntrustId"
            placeholder="请选择委托"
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
          @input="handleSearch"
        />
        <div class="temporary-actions">
          <el-button type="primary" plain :icon="Plus" @click="temporaryDialogRef?.openCreate()">新增临时取样</el-button>
          <el-button plain :icon="Clock" @click="temporaryDialogRef?.openManage()">待转正式</el-button>
        </div>
        <el-button
          type="success"
          plain
          :icon="Download"
          :loading="originalExporting"
          @click="handleProjectOriginalExport"
        >导出原始记录</el-button>
      </div>
      <div class="tree-content" v-loading="treeLoading">
        <el-tree
          ref="treeRef"
          :data="filteredTreeData"
          :props="treeProps"
          node-key="id"
          highlight-current
          default-expand-all
          :expand-on-click-node="false"
          @node-click="handleNodeClick"
        >
          <template #default="{ node, data }">
            <span class="tree-node">
              <el-icon v-if="data.type === 'drillHole'" class="node-icon"><Location /></el-icon>
              <el-icon v-else class="node-icon"><Document /></el-icon>
              <span class="tree-node-label" :title="node.label">{{ node.label }}</span>
              <el-tag v-if="data.data?.recorded" class="tree-status-tag" size="small" type="success" effect="plain">已录入</el-tag>
              <el-tag v-if="data.data?.temporary" class="tree-status-tag" size="small" type="warning" effect="plain">临时</el-tag>
            </span>
          </template>
        </el-tree>
        <el-empty v-if="filteredTreeData.length === 0 && !treeLoading" description="暂无数据" />
      </div>
    </div>

    <!-- 右侧信息面板 -->
    <div class="right-info-panel">
      <div v-if="selectedSample" class="panel-content" v-loading="infoLoading">
        <!-- 顶部tabs切换 -->
        <el-tabs v-model="activeTab" class="panel-tabs">
          <el-tab-pane label="取样信息" name="sampleInfo">
            <div class="tab-content">
              <div class="info-header">
                <h3>取样信息</h3>
                <div class="header-actions">
                  <el-tag v-if="selectedSample.temporary" type="warning">临时取样</el-tag>
                  <el-tag type="primary">{{ selectedSample.sampingCode }}</el-tag>
                  <el-button v-if="selectedSample.temporary" type="success" size="small" @click="temporaryDialogRef?.openConvert(selectedSample)">补全并转正式</el-button>
                </div>
              </div>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="钻孔编号">{{ selectedSample.zkCode }}</el-descriptions-item>
                <el-descriptions-item label="野外编号">{{ selectedSample.sampingCode }}</el-descriptions-item>
                <el-descriptions-item label="试样编号">{{ selectedSample.batchSampleNumber }}</el-descriptions-item>
                <el-descriptions-item label="层号">{{ selectedSample.stratumCode }}</el-descriptions-item>
                <el-descriptions-item label="样品类型">{{ selectedSample.smapingType }}</el-descriptions-item>
                <el-descriptions-item label="样品深度">{{ selectedSample.sampingDepth }}</el-descriptions-item>
                <el-descriptions-item label="野外定名">{{ selectedSample.sampingName }}</el-descriptions-item>
                <el-descriptions-item label="试样颜色">{{ selectedSample.color }}</el-descriptions-item>
                <el-descriptions-item label="样品状态">{{ selectedSample.status }}</el-descriptions-item>
                <el-descriptions-item label="收样人">{{ selectedSample.receivingUser }}</el-descriptions-item>
                <el-descriptions-item label="收样状态">
                  <el-tag :type="selectedSample.smapingStatus === 0 ? 'info' : selectedSample.smapingStatus === 1 ? '' : 'success'">
                    {{ selectedSample.smapingStatus === 0 ? '委托' : selectedSample.smapingStatus === 1 ? '收样' : '分样' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="收样时间">{{ selectedSample.receivingTime }}</el-descriptions-item>
              </el-descriptions>

              <!-- 批次信息 -->
              <div class="batch-section" v-if="batchList.length > 0">
                <div class="section-title">
                  <h4>批次信息</h4>
                  <el-tag size="small">共 {{ batchList.length }} 个批次</el-tag>
                </div>
                <el-table :data="batchList" border stripe size="small">
                  <el-table-column prop="sampleNumber" label="样品起始编号" min-width="140" />
                  <el-table-column prop="testNumber" label="试验编号" min-width="120" />
                  <el-table-column prop="testBatchNumber" label="试验批号" min-width="120" />
                  <el-table-column prop="sampleDeliveryDate" label="送样日期" min-width="110" />
                  <el-table-column prop="sampleCollectionDate" label="收样日期" min-width="110" />
                </el-table>
              </div>
              <div class="batch-section" v-else-if="!infoLoading">
                <div class="section-title">
                  <h4>批次信息</h4>
                </div>
                <el-empty description="暂无批次信息" :image-size="60" />
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="过程数据" name="processData">
            <div class="process-tab-wrapper" v-loading="processLoading">
              <div class="info-header">
                <h3>过程数据</h3>
                <div class="header-actions">
                  <el-tag type="success" class="sample-tag">{{ selectedSample.sampingCode }}</el-tag>
                  <el-button 
                    v-if="!isEditing && processData" 
                    type="primary" 
                    size="small"
                    :icon="Edit"
                    @click="startEdit"
                  >编辑</el-button>
                  <el-button
                    v-if="processData || isEditing"
                    type="primary"
                    plain
                    size="small"
                    :icon="DataAnalysis"
                    @click="openCalibrationPicker"
                  >选择标定浓度</el-button>
                  <el-button 
                    v-if="!isEditing && processData" 
                    type="danger" 
                    size="small"
                    :icon="Delete"
                    @click="deleteProcessData"
                  >删除</el-button>
                  <el-button 
                    v-if="!isEditing && processData" 
                    size="small"
                    icon="Setting"
                    :loading="headerConfigLoading"
                    @click="handleHeaderConfig"
                  >配置</el-button>
                  <el-button 
                    v-if="!isEditing && processData" 
                    type="success"
                    plain
                    size="small"
                    :icon="Download"
                    :loading="singleOriginalExporting"
                    @click="handleSingleOriginalExport"
                  >导出原始记录</el-button>
                  <el-button 
                    v-if="!isEditing && processData" 
                    type="warning" 
                    size="small"
                    icon="View"
                    :loading="previewing"
                    @click="handlePreview"
                  >预览成果表</el-button>
                  <template v-if="isEditing">
                    <el-button type="primary" size="small" :icon="Check" @click="saveProcessData" :loading="saving">保存</el-button>
                    <el-button size="small" :icon="Close" @click="cancelEdit">取消</el-button>
                  </template>
                  <el-button 
                    v-if="!processData && !isEditing" 
                    type="success" 
                    size="small"
                    :icon="Plus"
                    @click="createNewProcessData"
                  >新增过程数据</el-button>
                </div>
              </div>

              <div class="process-tab-content">
                <!-- 过程数据表格录入 -->
                <div v-if="processData || isEditing" class="process-data-table">
                  <div class="basic-measurements">
                    <div class="basic-section">
                      <div class="basic-title">风干试样含水率</div>
                      <div class="moisture-content">
                        <div class="basic-grid moisture-grid">
                          <label>湿土重（含盒）g</label>
                          <el-input-number v-model="formData.wetSoilBoxWeight" :controls="false" :precision="2" :disabled="!isEditing" @change="syncBasicMeasurements" />
                          <label>干土重（含盒）g</label>
                          <el-input-number v-model="formData.drySoilBoxWeight" :controls="false" :precision="2" :disabled="!isEditing" @change="syncBasicMeasurements" />
                          <label>盒重 g</label>
                          <el-input-number v-model="formData.boxWeight" :controls="false" :precision="2" :disabled="!isEditing" @change="syncBasicMeasurements" />
                          <label>含水率ω（%）</label>
                          <el-input-number v-model="formData.waterContent" :controls="false" :precision="1"
                                           :disabled="!isEditing" @change="syncManualWaterContent" />
                        </div>
                        <div class="moisture-help">
                          <div class="moisture-formula">
                            计算关系：m湿＝湿土重（含盒）－盒重；m干＝干土重（含盒）－盒重；ω＝（m湿－m干）÷m干×100%。
                          </div>
                          <div class="moisture-validation" :class="`is-${moistureState.type}`">
                            {{ moistureState.message }}
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="hot-table-wrapper">
                    <hot-table ref="hotRef" :key="tableKey" :settings="hotSettings" />
                  </div>
                </div>

                <!-- 暂无数据 -->
                <div v-else class="no-process-data">
                  <el-empty description="暂无过程数据，点击上方按钮新增" />
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      <div v-else class="empty-placeholder">
        <el-empty description="请从左侧选择一个取样查看详情" />
      </div>
    </div>
  </div>

  <SolutionCalibrationPicker ref="calibrationPickerRef" @select="applyCalibrationConcentration" />
  <TemporarySamplingDialog
    ref="temporaryDialogRef"
    :project-id="projectStore.id"
    business-type="SOIL_SOLUBLE_SALT"
    default-sampling-type="土样"
    @changed="handleTemporaryChanged"
    @created="handleTemporaryCreated"
  />


  <!-- 全屏预览组件 -->
  <r-preview v-if="documentServerUrl" ref="previewRef" :baseUrl="documentServerUrl"></r-preview>

  <el-dialog
    v-model="headerConfigDialogVisible"
    title="成果表表头配置"
    width="640px"
    append-to-body
  >
    <el-form ref="headerConfigRef" :model="headerConfigForm" label-width="90px">
      <el-form-item label="委托单位">
        <CompanySelect
          v-model="headerConfigForm.entrustingOrganization"
          placeholder="请选择或输入委托单位"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="工程名称">
        <el-input v-model="headerConfigForm.projectName" maxlength="500" />
      </el-form-item>
      <el-form-item label="送样日期">
        <el-input v-model="headerConfigForm.submitDate" placeholder="例如：2026.05.09" maxlength="20" />
      </el-form-item>
      <el-form-item label="试验日期">
        <el-input v-model="headerConfigForm.testDate" placeholder="例如：2026.05.09" maxlength="20" />
      </el-form-item>
      <el-form-item label="执行标准">
        <el-radio-group v-model="headerConfigForm.executionStandard">
          <el-radio label="GB_T_50123_2019">GB/T 50123-2019</el-radio>
          <el-radio label="JTG_3430_2020">JTG 3430-2020</el-radio>
          <el-radio label="TB_10102_2010">TB 10102-2010</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="试验编号">
        <el-input v-model="headerConfigForm.testNumber" maxlength="255" />
      </el-form-item>
      <el-form-item label="试样编号">
        <el-input v-model="headerConfigForm.sampleNumber" maxlength="255" />
      </el-form-item>
      <el-form-item label="钻孔编号">
        <el-input v-model="headerConfigForm.boreholeCode" maxlength="255" />
      </el-form-item>
      <el-form-item label="土样深度">
        <el-input v-model="headerConfigForm.sampleDepth" placeholder="例如：21.60-21.80m" maxlength="100" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="headerConfigDialogVisible = false">取 消</el-button>
      <el-button type="primary" :loading="headerConfigSaving" @click="submitHeaderConfig">保 存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Location, Document, Edit, Check, Close, Plus, Clock, Delete, DataAnalysis, Download } from '@element-plus/icons-vue'
import CompanySelect from '@/components/CompanySelect'
import SolutionCalibrationPicker from './SolutionCalibrationPicker.vue'
import TemporarySamplingDialog from './TemporarySamplingDialog.vue'
import { listSampingByProjectId, listAllSampingByProjectId } from '@/api/project/soiltest/entrustsamping.js'
import { listEntrust } from '@/api/project/soiltest/entrust'
import { listBatch, listBatchBySamplingId } from '@/api/project/soiltest/batch'
import {
  listSoilSolubleSaltProcess,
  getSoilSolubleSaltProcessBySamplingId,
  addSoilSolubleSaltProcess,
  updateSoilSolubleSaltProcess,
  delSoilSolubleSaltProcess,
  exportSoilSolubleSaltOriginal,
  exportSoilSolubleSaltSampleOriginal
} from '@/api/project/soiltest/soilSolubleSaltProcess'
import { getAllUserList } from '@/api/project/manage/member'
import {
  previewSoilSolubleSaltReport,
  getSoilSolubleSaltReportHeaderConfig,
  saveSoilSolubleSaltReportHeaderConfig
} from '@/api/project/soiltest/reportPreview'
import { getConfigKey } from '@/api/manage/system/config'
import '@ranui/preview'
import { HotTable } from '@handsontable/vue3'
import 'handsontable/dist/handsontable.full.css'
import { registerAllModules } from 'handsontable/registry'
import { registerLanguageDictionary, zhCN } from 'handsontable/i18n'
import useProjectStore from '@/store/modules/project'
import { edtaEquivalentConcentration } from '@/utils/solutionCalibration'

registerAllModules()
registerLanguageDictionary(zhCN)

const projectStore = useProjectStore()

const treeLoading = ref(false)
const infoLoading = ref(false)
const processLoading = ref(false)
const saving = ref(false)
const originalExporting = ref(false)
const singleOriginalExporting = ref(false)
const searchKeyword = ref('')
const treeData = ref([])
const selectedSample = ref(null)
const treeRef = ref(null)
const allSamples = ref([])

function getSamplingId(sample = selectedSample.value) {
  return sample?.sampingId || sample?.sampleId || sample?.id || ''
}

// 委托相关
const entrustList = ref([])
const selectedEntrustId = ref(null)

// 批次信息
const batchList = ref([])

// 当前激活的tab
const activeTab = ref('sampleInfo')

// 过程数据相关
const processData = ref(null)
const formData = ref({})
const isEditing = ref(false)
const calibrationPickerRef = ref(null)
const temporaryDialogRef = ref(null)

async function prepareOriginalApproval() {
  if (saving.value || processLoading.value) { ElMessage.warning('请等待数据保存或加载完成'); return null }
  if (isEditing.value) {
    try {
      await ElMessageBox.confirm('当前处于过程数据编辑状态，保存后继续打开原始记录校核？', '保存过程数据', { confirmButtonText: '保存并继续', cancelButtonText: '返回编辑', type: 'warning' })
    } catch { return null }
    await saveProcessData()
    if (isEditing.value) return null
  }
  return { entrustId: selectedEntrustId.value || '', keyword: searchKeyword.value || '' }
}
defineExpose({ prepareOriginalApproval })

async function handleProjectOriginalExport() {
  originalExporting.value = true
  try {
    const res = await exportSoilSolubleSaltOriginal()
    if (res.code === 200 && res.data) {
      window.open(import.meta.env.VITE_APP_BASE_API + res.data, '_blank')
      ElMessage.success('原始记录已生成')
    } else {
      ElMessage.error(res.msg || '导出失败')
    }
  } catch (error) {
    console.error('导出土易溶盐原始记录失败:', error)
    ElMessage.error('导出失败')
  } finally {
    originalExporting.value = false
  }
}

async function handleSingleOriginalExport() {
  const samplingId = getSamplingId()
  if (!samplingId) {
    ElMessage.warning('请先选择取样')
    return
  }
  singleOriginalExporting.value = true
  try {
    const res = await exportSoilSolubleSaltSampleOriginal(samplingId)
    if (res.code === 200 && res.data) {
      window.open(import.meta.env.VITE_APP_BASE_API + res.data, '_blank')
      ElMessage.success('当前取样原始记录已生成')
    } else {
      ElMessage.error(res.msg || '导出失败')
    }
  } catch (error) {
    console.error('导出当前土易溶盐原始记录失败:', error)
    ElMessage.error('导出失败')
  } finally {
    singleOriginalExporting.value = false
  }
}

function calculateWaterContent() {
  const { wetSoilBoxWeight, drySoilBoxWeight, boxWeight } = formData.value
  if (wetSoilBoxWeight == null || drySoilBoxWeight == null || boxWeight == null) return null
  const wetSoil = Number(wetSoilBoxWeight) - Number(boxWeight)
  const drySoil = Number(drySoilBoxWeight) - Number(boxWeight)
  if (!Number.isFinite(wetSoil) || !Number.isFinite(drySoil) || drySoil <= 0 || wetSoil < drySoil) return null
  return Number((((wetSoil - drySoil) / drySoil) * 100).toFixed(1))
}

const moistureState = computed(() => {
  const fields = [
    { key: 'wetSoilBoxWeight', label: '湿土重（含盒）' },
    { key: 'drySoilBoxWeight', label: '干土重（含盒）' },
    { key: 'boxWeight', label: '盒重' }
  ]
  const values = fields.map(field => ({
    ...field,
    value: formData.value[field.key]
  }))
  const filled = values.filter(item => item.value !== null && item.value !== undefined && item.value !== '').length

  if (filled === 0) {
    return {
      type: 'info',
      message: '请填写三项称量数据后自动计算，也可以直接录入含水率ω结果。'
    }
  }
  if (filled < values.length) {
    const missing = values.filter(item => item.value === null || item.value === undefined || item.value === '')
      .map(item => item.label)
      .join('、')
    return {
      type: 'warning',
      message: `还需填写：${missing}。三项数据完整后才会自动计算ω。`
    }
  }

  const wetWithBox = Number(formData.value.wetSoilBoxWeight)
  const dryWithBox = Number(formData.value.drySoilBoxWeight)
  const box = Number(formData.value.boxWeight)
  if (![wetWithBox, dryWithBox, box].every(Number.isFinite)) {
    return { type: 'error', message: '称量数据必须是有效数字，可直接修改后重新计算。' }
  }

  const wetSoil = wetWithBox - box
  const drySoil = dryWithBox - box
  if (drySoil <= 0) {
    return { type: 'error', message: '校验失败：干土重（含盒）必须大于盒重，才能计算含水率。' }
  }
  if (wetSoil < drySoil) {
    return { type: 'error', message: '校验失败：湿土重（含盒）去盒后不能小于干土重（含盒）去盒后。' }
  }

  const result = ((wetSoil - drySoil) / drySoil * 100).toFixed(1)
  return {
    type: 'success',
    message: `m湿＝${wetSoil.toFixed(2)} g，m干＝${drySoil.toFixed(2)} g，自动计算ω＝${result}%。修改任一称量数据会重新计算，也可直接录入ω结果。`
  }
})

function syncBasicMeasurements() {
  normalizeMoistureValues(formData.value, false)
  formData.value.waterContent = calculateWaterContent()
  refreshTableData()
}

function syncManualWaterContent() {
  normalizeMoistureValues(formData.value)
  refreshTableData()
}

function normalizeMoistureValues(target, includeWaterContent = true) {
  if (!target) return
  normalizeMoistureField(target, 'wetSoilBoxWeight', 2)
  normalizeMoistureField(target, 'drySoilBoxWeight', 2)
  normalizeMoistureField(target, 'boxWeight', 2)
  if (includeWaterContent) normalizeMoistureField(target, 'waterContent', 1)
}

function normalizeMoistureField(target, key, digits) {
  const value = target[key]
  if (value === null || value === undefined || value === '') return
  const number = Number(value)
  if (Number.isFinite(number)) target[key] = Number(number.toFixed(digits))
}

function fixedDecimalValue(value, digits) {
  if (value === null || value === undefined || value === '') return null
  const number = Number(value)
  return Number.isFinite(number) ? number.toFixed(digits) : null
}

// 试验者和校核者选择相关
const testerLoading = ref(false)
const testerOptions = ref([])
const reviewerLoading = ref(false)
const reviewerOptions = ref([])

// 预览相关
const previewing = ref(false)
const previewRef = ref(null)
const documentServerUrl = ref('')

const headerConfigDialogVisible = ref(false)
const headerConfigLoading = ref(false)
const headerConfigSaving = ref(false)
const headerConfigRef = ref(null)
const headerConfigForm = ref({
  id: '',
  projectId: '',
  sampleId: '',
  entrustingOrganization: '',
  projectName: '',
  testNumber: '',
  reportDate: '',
  submitDate: '',
  testDate: '',
  sampleNumber: '',
  boreholeCode: '',
  sampleSource: '',
  sampleDepth: '',
  executionStandard: 'GB_T_50123_2019'
})

// Handsontable 相关
const hotRef = ref(null)
const tableKey = ref(0)

// 行配置
const rowConfigs = [
  { key: 'ph', label: 'PH', formula: '', equiv: '' },
  { key: 'hco3Phenol', label: 'HCO₃⁻酚酞', formula: 'V₁为酚酞平均差量', equiv: '61.02' },
  { key: 'hco3Methyl', label: 'HCO₃⁻甲基橙', formula: '当V₁=0时，HCO₃⁻=C×V₂×61.02×10³/V；当V₁<V₂时，HCO₃⁻=C×(V₂-V₁)×61.02×10³/V', equiv: '61.02' },
  { key: 'co2Free', label: '', formula: '游离CO₂=(C×V₁×44.0×10³)/V', equiv: '44' },
  { key: 'cl', label: 'Cl⁻', formula: 'Cl⁻=(T×(V₁-V₃)×1000)/V', equiv: '35.46' },
  { key: 'totalAlkali', label: '1/2总硬', formula: 'CaCO₃=(C×V₁×100.08×10³)/V', equiv: '50.05' },
  { key: 'ca', label: '1/2Ca²⁺', formula: 'Ca=(C×V₁×40.08×1000)/V', equiv: '40.08' },
  { key: 'mg', label: '1/2Mg²⁺', formula: '', equiv: '24.31' },
  { key: 'so4', label: '1/2SO₄²⁻', formula: 'SO₄²⁻=(C×(V₁+V₂-V₃)×96.06×1000)/V', equiv: '96.06' },
  { key: 'co3', label: '1/2CO₃²⁻', formula: '当V₁=0时，CO₃²⁻=0；当V₁≥V₂时，CO₃²⁻=C×2V₂×30×10³/V；当V₁<V₂时，CO₃²⁻=C×2V₁×30×10³/V', equiv: '60.00' }
]
const rowKeys = rowConfigs.map(r => r.key)
const dilutionKeys = rowKeys.filter(key => key !== 'ph' && key !== 'co2Free')

// 列索引常量（比水腐蚀多了质量摩尔浓度、离子含量%、离子含量mg/kg，去掉了含量mg/L和硬度）
const COL = { DILUTION: 0, LABEL: 1, INIT_A: 2, FINAL_A: 3, INIT_B: 4, FINAL_B: 5, BLANK_INIT: 6, BLANK_FINAL: 7, DIFF_A: 8, DIFF_B: 9, BLANK_DIFF: 10, DIFF_VA: 11, MOLAR_A: 12, DIFF_VAVG: 13, MOLAR: 14, MASS_MOLAR: 15, ION_PERCENT: 16, ION_MGKG: 17, FORMULA: 18, MOLAR_CONC: 19, EQUIV: 20 }
const TOTAL_COLS = 21

function normalizeDilutionFactors(target) {
  dilutionKeys.forEach(key => {
    const value = Number(target[key + 'DilutionFactor'])
    target[key + 'DilutionFactor'] = Number.isFinite(value) && value > 0 ? value : 1
  })
  return target
}

function getDilutionFactor(key) {
  const value = Number(formData.value[key + 'DilutionFactor'])
  return Number.isFinite(value) && value > 0 ? value : 1
}

// 构建表格数据（二维数组）
function buildTableData() {
  const data = []
  for (let r = 0; r < rowConfigs.length; r++) {
    const cfg = rowConfigs[r]
    const key = cfg.key
    const row = new Array(TOTAL_COLS).fill(null)
    row[COL.DILUTION] = dilutionKeys.includes(key) ? getDilutionFactor(key) : null
    row[COL.LABEL] = cfg.label

    if (key === 'ph') {
      row[COL.INIT_A] = formData.value.phValue ?? null
      row[COL.FINAL_A] = '温度℃'
      row[COL.INIT_B] = formData.value.phTemperature ?? null
      row[COL.FINAL_B] = '风干含水率ω(%)'
      row[COL.BLANK_INIT] = fixedDecimalValue(formData.value.waterContent, 1)
      row[COL.MOLAR_CONC] = 'N'
    } else if (key === 'co2Free') {
      row[COL.FORMULA] = cfg.formula
      row[COL.EQUIV] = formData.value[key + 'Equiv'] ?? cfg.equiv ?? null
    } else if (key === 'hco3Phenol') {
      row[COL.INIT_A] = formData.value[key + 'InitA'] ?? null
      row[COL.FINAL_A] = formData.value[key + 'FinalA'] ?? null
      row[COL.INIT_B] = formData.value[key + 'InitB'] ?? null
      row[COL.FINAL_B] = formData.value[key + 'FinalB'] ?? null
      row[COL.BLANK_INIT] = formData.value[key + 'BlankInit'] ?? null
      row[COL.BLANK_FINAL] = formData.value[key + 'BlankFinal'] ?? null
      row[COL.DIFF_A] = getDiffA(key) || null
      row[COL.DIFF_B] = getDiffB(key) || null
      row[COL.BLANK_DIFF] = getBlankDiff(key) || null
      row[COL.DIFF_VA] = getDiffVA(key) || null
      row[COL.MOLAR_A] = getMolarContentA(key) || null
      row[COL.DIFF_VAVG] = getDiffVAvg(key) || null
      row[COL.MOLAR] = getMolarContent(key) || null
      row[COL.MASS_MOLAR] = getMassMolarConc(key) || null
      row[COL.FORMULA] = cfg.formula
      row[COL.MOLAR_CONC] = formData.value[key + 'Molar'] ?? null
      row[COL.EQUIV] = formData.value[key + 'Equiv'] ?? cfg.equiv ?? null
    } else if (key === 'mg') {
      // Mg无输入列，差量列隐藏，但摩尔含量/质量摩尔/离子含量有计算值
      row[COL.MOLAR_A] = getMolarContentA(key) || null
      row[COL.MOLAR] = getMolarContent(key) || null
      row[COL.MASS_MOLAR] = getMassMolarConc(key) || null
      row[COL.ION_PERCENT] = getIonContentPercent(key) || null
      row[COL.ION_MGKG] = getIonContentMgKg(key) || null
      row[COL.FORMULA] = cfg.formula
      row[COL.EQUIV] = formData.value[key + 'Equiv'] ?? cfg.equiv ?? null
    } else {
      // 标准行：hco3Methyl, cl, totalAlkali, ca, so4, co3
      row[COL.INIT_A] = formData.value[key + 'InitA'] ?? null
      row[COL.FINAL_A] = formData.value[key + 'FinalA'] ?? null
      row[COL.INIT_B] = formData.value[key + 'InitB'] ?? null
      row[COL.FINAL_B] = formData.value[key + 'FinalB'] ?? null
      row[COL.BLANK_INIT] = formData.value[key + 'BlankInit'] ?? null
      row[COL.BLANK_FINAL] = formData.value[key + 'BlankFinal'] ?? null
      row[COL.DIFF_A] = getDiffA(key) || null
      row[COL.DIFF_B] = getDiffB(key) || null
      row[COL.BLANK_DIFF] = getBlankDiff(key) || null
      row[COL.DIFF_VA] = getDiffVA(key) || null
      row[COL.MOLAR_A] = getMolarContentA(key) || null
      row[COL.DIFF_VAVG] = getDiffVAvg(key) || null
      row[COL.MOLAR] = getMolarContent(key) || null
      row[COL.MASS_MOLAR] = getMassMolarConc(key) || null
      row[COL.ION_PERCENT] = getIonContentPercent(key) || null
      row[COL.ION_MGKG] = getIonContentMgKg(key) || null
      row[COL.FORMULA] = cfg.formula
      row[COL.MOLAR_CONC] = formData.value[key + 'Molar'] ?? null
      row[COL.EQUIV] = formData.value[key + 'Equiv'] ?? cfg.equiv ?? null
    }

    data.push(row)
  }
  return data
}

// formData → 表格二维数组同步
const tableData = ref([])
function refreshTableData() {
  tableData.value = buildTableData()
  tableKey.value++
}

// 获取 (row, col) 对应的 formData 字段名
function getFormDataKey(rowIdx, colIdx) {
  const key = rowKeys[rowIdx]
  if (colIdx === COL.DILUTION) return dilutionKeys.includes(key) ? key + 'DilutionFactor' : null
  if (key === 'ph') {
    if (colIdx === COL.INIT_A) return 'phValue'
    if (colIdx === COL.INIT_B) return 'phTemperature'
    return null
  }
  if (key === 'co2Free' || key === 'mg') return null
  if (key === 'hco3Phenol') {
    const colMap = {
      [COL.INIT_A]: 'hco3PhenolInitA', [COL.FINAL_A]: 'hco3PhenolFinalA',
      [COL.INIT_B]: 'hco3PhenolInitB', [COL.FINAL_B]: 'hco3PhenolFinalB',
      [COL.BLANK_INIT]: 'hco3PhenolBlankInit', [COL.BLANK_FINAL]: 'hco3PhenolBlankFinal',
      [COL.MOLAR_CONC]: 'hco3PhenolMolar'
    }
    return colMap[colIdx] || null
  }
  if (key === 'co3') {
    const colMap = {
      [COL.INIT_A]: 'co3InitA', [COL.FINAL_A]: 'co3FinalA',
      [COL.INIT_B]: 'co3InitB', [COL.FINAL_B]: 'co3FinalB',
      [COL.BLANK_INIT]: 'co3BlankInit', [COL.BLANK_FINAL]: 'co3BlankFinal',
      [COL.MOLAR_CONC]: 'co3Molar'
    }
    return colMap[colIdx] || null
  }
  // 标准行
  const colMap = {
    [COL.INIT_A]: key + 'InitA', [COL.FINAL_A]: key + 'FinalA',
    [COL.INIT_B]: key + 'InitB', [COL.FINAL_B]: key + 'FinalB',
    [COL.BLANK_INIT]: key + 'BlankInit', [COL.BLANK_FINAL]: key + 'BlankFinal',
    [COL.MOLAR_CONC]: key + 'Molar'
  }
  return colMap[colIdx] || null
}

// afterChange 回调：同步编辑值到 formData，原地更新计算列（保留选区）
function handleAfterChange(changes, source) {
  if (!changes || source === 'loadData' || source === 'updateCalc') return
  let needRecalc = false
  for (const [row, col, oldVal, newVal] of changes) {
    const fdKey = getFormDataKey(row, col)
    if (fdKey) {
      const parsed = (newVal != null && newVal !== '' && !isNaN(newVal)) ? parseFloat(newVal) : (typeof newVal === 'string' ? newVal : null)
      formData.value[fdKey] = parsed
      needRecalc = true
    }
  }
  if (needRecalc) {
    nextTick(() => {
      const hot = hotRef.value?.hotInstance
      if (!hot) return
      const newData = buildTableData()
      const cellUpdates = []
      for (let r = 0; r < newData.length; r++) {
        for (let c = 0; c < newData[r].length; c++) {
          const cur = hot.getDataAtCell(r, c)
          const nv = newData[r][c]
          if (cur !== nv && !(cur == null && nv == null)) {
            cellUpdates.push([r, c, nv])
          }
        }
      }
      if (cellUpdates.length > 0) {
        hot.setDataAtCell(cellUpdates, 'updateCalc')
      }
    })
  }
}

// 判断单元格是否可编辑
function isCellEditable(rowIdx, colIdx) {
  if (!isEditing.value) return false
  const key = rowKeys[rowIdx]
  if (colIdx === COL.DILUTION) return dilutionKeys.includes(key)
  if (key === 'ph') return colIdx === COL.INIT_A || colIdx === COL.INIT_B
  if (key === 'co2Free') return false
  if (key === 'hco3Phenol') return (colIdx >= COL.INIT_A && colIdx <= COL.BLANK_FINAL) || colIdx === COL.MOLAR_CONC
  if (key === 'mg') return false
  if (key === 'co3') return (colIdx >= COL.INIT_A && colIdx <= COL.BLANK_FINAL) || colIdx === COL.MOLAR_CONC
  // 标准行：输入列(1-6) + 摩尔浓度(18)
  if (colIdx >= COL.INIT_A && colIdx <= COL.BLANK_FINAL) return true
  if (colIdx === COL.MOLAR_CONC) return true
  return false
}

// Handsontable 设置
const hotSettings = computed(() => ({
  data: tableData.value,
  language: 'zh-CN',
  licenseKey: 'non-commercial-and-evaluation',
  rowHeaders: false,
  colHeaders: true,
  height: '100%',
  width: '100%',
  stretchH: 'all',
  manualColumnResize: true,
  contextMenu: false,
  rowHeights: 32,
  fixedColumnsStart: 2,
  hiddenColumns: { columns: [COL.FORMULA], indicators: false },
  nestedHeaders: [
    [
      '样品稀释',
      '项目',
      { label: '平行样A', colspan: 2 },
      { label: '平行样B', colspan: 2 },
      { label: '空白V₀', colspan: 2 },
      '差量\nA ml',
      '差量\nB ml',
      '差量\n空白V₂\nml',
      '差量\nVA ml',
      '(1/Z)BZ+\n摩尔含量A\nmmol/L',
      '差量\nV平均\nml',
      '(1/Z)BZ+\n摩尔含量\nmmol/L',
      'BZ+\n质量摩尔浓度\n(mmol/kg土)',
      '离子含量\n(%)',
      '离子含量\nmg/kg土',
      '计算公式',
      '(1/Z)BZ+\n摩尔浓度\nmol/L',
      '备注\nBZ+\n当量'
    ],
    [
      '', '', '初读数A\nml', '终读数A\nml', '初读数B\nml', '终读数B\nml', '初读数', '终读数',
      '', '', '', '', '', '', '', '', '', '', '', '', ''
    ]
  ],
  columns: [
    { width: 75, type: 'numeric' },
    { width: 90, type: 'text' },
    { width: 80, type: 'numeric' },
    { width: 80, type: 'numeric' },
    { width: 80, type: 'numeric' },
    { width: 80, type: 'numeric' },
    { width: 80, type: 'numeric' },
    { width: 80, type: 'numeric' },
    { width: 75, type: 'numeric', readOnly: true },
    { width: 75, type: 'numeric', readOnly: true },
    { width: 75, type: 'numeric', readOnly: true },
    { width: 75, type: 'numeric', readOnly: true },
    { width: 90, type: 'numeric', readOnly: true },
    { width: 75, type: 'numeric', readOnly: true },
    { width: 90, type: 'numeric', readOnly: true },
    { width: 90, type: 'numeric', readOnly: true },
    { width: 80, type: 'numeric', readOnly: true },
    { width: 80, type: 'numeric', readOnly: true },
    { width: 250, type: 'text', readOnly: true },
    { width: 80, type: 'numeric' },
    { width: 80, type: 'text', readOnly: true }
  ],
  cells(row, col) {
    const cp = {}
    if (col === COL.DILUTION) {
      cp.readOnly = !isCellEditable(row, col)
      if (cp.readOnly) cp.className = 'htCalcCell'
      return cp
    }
    if (col === COL.LABEL) { cp.readOnly = true; return cp }
    if (col >= COL.DIFF_A && col <= COL.ION_MGKG) { cp.readOnly = true; cp.className = 'htCalcCell'; return cp }
    if (col === COL.FORMULA) { cp.readOnly = true; return cp } // 隐藏但保留只读
    if (col === COL.EQUIV) { cp.readOnly = true; return cp }
    cp.readOnly = !isCellEditable(row, col)
    return cp
  },
  afterChange: handleAfterChange
}))

const treeProps = {
  children: 'children',
  label: 'label'
}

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

onMounted(() => {
  fetchEntrustList()
  fetchSampleData()
  getConfigKey('sys.document.server').then(res => {
    if (res.msg) documentServerUrl.value = res.msg
  }).catch(e => console.warn('获取文档服务地址失败:', e))
})

// 监听tab切换，加载过程数据
watch(activeTab, (newVal) => {
  if (newVal === 'processData' && selectedSample.value) {
    fetchProcessData()
  }
})

// 监听选中样品变化
watch(selectedSample, () => {
  processData.value = null
  formData.value = {}
  isEditing.value = false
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
  batchList.value = []
  processData.value = null
  formData.value = {}
  isEditing.value = false
  fetchSampleData()
}

async function fetchSampleData() {
  if (!projectStore.id) return

  treeLoading.value = true
  try {
    let sampleRequest
    if (selectedEntrustId.value) {
      // 有委托：按委托筛选 zk_entrust_samping
      const params = {
        projectId: projectStore.id,
        entrustId: selectedEntrustId.value,
        pageNum: 1,
        pageSize: 99999
      }
      sampleRequest = listSampingByProjectId(params)
    } else {
      // 无委托：查项目下所有钻孔取样（zk_sampling + zk_design）
      sampleRequest = listAllSampingByProjectId(projectStore.id, true)
    }

    const processRequest = listSoilSolubleSaltProcess({
      projectId: projectStore.id,
      pageNum: 1,
      pageSize: 99999
    }).catch(error => {
      console.warn('获取土易溶盐过程数据状态失败:', error)
      return { rows: [] }
    })
    const [sampleRes, processRes] = await Promise.all([sampleRequest, processRequest])
    const rows = sampleRes.code === 200 ? (sampleRes.rows || []) : []
    allSamples.value = mergeRecordedStatus(rows, processRes.rows || [])
    buildTreeData(allSamples.value)
  } catch (error) {
    console.error('获取取样数据失败:', error)
    ElMessage.error('获取取样数据失败')
  } finally {
    treeLoading.value = false
  }
}

// 获取过程数据
async function fetchProcessData() {
  const samplingId = getSamplingId()
  if (!samplingId) return

  processLoading.value = true
  try {
    const res = await getSoilSolubleSaltProcessBySamplingId(samplingId)
    if (res.code === 200 && res.data) {
      processData.value = normalizeDilutionFactors({ ...res.data })
      normalizeMoistureValues(processData.value)
      formData.value = { ...processData.value }
      // 初始化用户选项用于回显
      initUserOptions(res.data)
      refreshTableData()
    } else {
      processData.value = null
      formData.value = {}
    }
  } catch (error) {
    console.error('获取过程数据失败:', error)
    processData.value = null
    formData.value = {}
  } finally {
    processLoading.value = false
  }
}

// 初始化用户选项用于回显
function initUserOptions(data) {
  if (data.testerId && data.testerName) {
    testerOptions.value = [{ label: data.testerName, value: data.testerId }]
  }
  if (data.reviewerId && data.reviewerName) {
    reviewerOptions.value = [{ label: data.reviewerName, value: data.reviewerId }]
  }
}

// 远程搜索试验者
function remoteMethodTester(query) {
  testerLoading.value = true
  getAllUserList({
    searchText: query,
    pageNum: 1,
    pageSize: 99999,
  }).then(response => {
    testerLoading.value = false
    if (response.rows) {
      const list = response.rows.map(item => ({
        label: item.nickName,
        value: item.userId
      }))
      testerOptions.value = list
    }
  }).catch(() => {
    testerLoading.value = false
  })
}

// 远程搜索校审者
function remoteMethodReviewer(query) {
  reviewerLoading.value = true
  getAllUserList({
    searchText: query,
    pageNum: 1,
    pageSize: 99999,
  }).then(response => {
    reviewerLoading.value = false
    if (response.rows) {
      const list = response.rows.map(item => ({
        label: item.nickName,
        value: item.userId
      }))
      reviewerOptions.value = list
    }
  }).catch(() => {
    reviewerLoading.value = false
  })
}

// 根据 entrustId 或 samplingId 获取批次信息
async function fetchBatchInfo(entrustId, samplingId) {
  infoLoading.value = true
  try {
    let res
    if (entrustId) {
      // 有委托：按 entrustId 查批次
      res = await listBatch({ entrustId, pageNum: 1, pageSize: 99999 })
    } else if (samplingId) {
      // 无委托：按 zk_sampling.id 查关联批次
      res = await listBatchBySamplingId(samplingId)
    } else {
      batchList.value = []
      return
    }
    if (res.code === 200) {
      batchList.value = res.rows || []
    }
  } catch (error) {
    console.error('获取批次信息失败:', error)
    batchList.value = []
  } finally {
    infoLoading.value = false
  }
}

function buildTreeData(samples) {
  const drillHoleMap = new Map()
  
  samples.forEach(sample => {
    const zkCode = sample.zkCode || '未知钻孔'
    if (!drillHoleMap.has(zkCode)) {
      drillHoleMap.set(zkCode, {
        id: `drill_${zkCode}`,
        label: zkCode,
        type: 'drillHole',
        children: []
      })
    }
    
    drillHoleMap.get(zkCode).children.push({
      id: `sample_${sample.id}`,
      label: sample.sampingCode || sample.batchSampleNumber || `取样${sample.id}`,
      type: 'sample',
      data: sample
    })
  })
  
  treeData.value = Array.from(drillHoleMap.values())
}

function handleSearch() {}

function handleNodeClick(nodeData) {
  if (nodeData.type === 'sample') {
    selectedSample.value = nodeData.data
    if (nodeData.data.temporary) batchList.value = []
    else fetchBatchInfo(nodeData.data.entrustId, nodeData.data.id)
    // 如果当前在过程数据tab，加载过程数据
    if (activeTab.value === 'processData') {
      fetchProcessData()
    }
  } else {
    selectedSample.value = null
    batchList.value = []
    processData.value = null
    formData.value = {}
    isEditing.value = false
  }
}

// 开始编辑
function startEdit() {
  formData.value = normalizeDilutionFactors({ ...processData.value })
  isEditing.value = true
  refreshTableData()
}

function mergeRecordedStatus(samples, processRows) {
  const recordedIds = new Set(processRows
    .map(item => String(item.sampleId || ''))
    .filter(Boolean))
  return samples.map(sample => ({
    ...sample,
    recorded: recordedIds.has(String(getSamplingId(sample)))
  }))
}

function setSelectedSampleRecorded(recorded) {
  const samplingId = String(getSamplingId())
  if (!samplingId) return
  const sample = allSamples.value.find(item => String(getSamplingId(item)) === samplingId)
  if (sample) sample.recorded = recorded
  if (selectedSample.value) selectedSample.value.recorded = recorded
}

async function handleTemporaryChanged() {
  const selectedId = getSamplingId()
  await fetchSampleData()
  if (selectedId) selectedSample.value = allSamples.value.find(item => getSamplingId(item) === selectedId) || null
}

async function handleTemporaryCreated(created) {
  selectedEntrustId.value = null
  await fetchSampleData()
  selectedSample.value = allSamples.value.find(item => getSamplingId(item) === created?.id) || null
  if (selectedSample.value) {
    activeTab.value = 'processData'
    await fetchProcessData()
    if (!processData.value) createNewProcessData()
  }
}

function openCalibrationPicker() {
  if (!isEditing.value) startEdit()
  nextTick(() => calibrationPickerRef.value?.open())
}

// 取消编辑
function cancelEdit() {
  if (processData.value) {
    formData.value = normalizeDilutionFactors({ ...processData.value })
  } else {
    formData.value = {}
  }
  isEditing.value = false
  refreshTableData()
}

function calibrationNumber(value) {
  if (value === null || value === undefined || value === '') return null
  const number = Number(value)
  return Number.isFinite(number) ? number : null
}

function applyCalibrationConcentration(record) {
  const hcl = calibrationNumber(record.hclResult)
  const edta = edtaEquivalentConcentration(record.edtaResult)
  const agno3 = calibrationNumber(record.agno3Result)
  if ([hcl, edta, agno3].some(value => value === null)) {
    ElMessage.warning('该标定记录结果不完整')
    return
  }

  Object.assign(formData.value, {
    hco3PhenolMolar: hcl,
    hco3MethylMolar: hcl,
    clMolar: agno3,
    totalAlkaliMolar: edta,
    caMolar: edta,
    so4Molar: edta,
    co3Molar: hcl
  })
  refreshTableData()
  ElMessage.success('已填入标定浓度')
}

// 新增过程数据：查询项目已有数据复用浓度
async function createNewProcessData() {
  // 需要复用的浓度字段
  const molarKeys = [
    'hco3PhenolMolar', 'hco3MethylMolar',
    'clMolar', 'totalAlkaliMolar',
    'caMolar', 'so4Molar', 'co3Molar'
  ]
  const equivKeys = [
    'hco3PhenolEquiv', 'hco3MethylEquiv',
    'co2FreeEquiv', 'clEquiv',
    'totalAlkaliEquiv', 'caEquiv',
    'mgEquiv', 'so4Equiv'
  ]
  // 需要复用的空白初终读数字段
  const blankKeys = [
    'clBlankInit', 'clBlankFinal',
    'so4BlankInit', 'so4BlankFinal'
  ]

  // 查询当前项目已有的同类型过程数据，复用浓度和空白值
  let concValues = {}
  try {
    const res = await listSoilSolubleSaltProcess({ projectId: projectStore.id, pageNum: 1, pageSize: 1 })
    if (res.code === 200 && res.rows && res.rows.length > 0) {
      const existing = res.rows[0]
      for (const k of [...molarKeys, ...equivKeys, ...blankKeys]) {
        if (existing[k] != null) concValues[k] = existing[k]
      }
    }
  } catch (e) {
    console.warn('查询已有过程数据失败', e)
  }

  formData.value = {
    projectId: projectStore.id,
    entrustId: selectedSample.value.entrustId,
    sampleId: getSamplingId(),
    sampleNo: selectedSample.value.sampingCode,
    ...concValues
  }
  normalizeDilutionFactors(formData.value)
  isEditing.value = true
  refreshTableData()
}

// 删除过程数据
async function deleteProcessData() {
  if (!processData.value?.id) {
    ElMessage.warning('没有可删除的过程数据')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确定要删除当前过程数据吗？此操作不可恢复。',
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    processLoading.value = true
    const res = await delSoilSolubleSaltProcess(processData.value.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      setSelectedSampleRecorded(false)
      processData.value = null
      formData.value = {}
      isEditing.value = false
      // 刷新过程数据
      await fetchProcessData()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除过程数据失败:', error)
      ElMessage.error('删除失败')
    }
  } finally {
    processLoading.value = false
  }
}
// 保存过程数据
// 计算逻辑
// 获取差量A: 终读数A - 初读数A
function getDiffA(key) {
  const initA = formData.value[key + 'InitA']
  const finalA = formData.value[key + 'FinalA']
  if (initA != null && finalA != null) {
    return (finalA - initA).toFixed(4)
  }
  return ''
}

// 获取差量B: 终读数B - 初读数B
function getDiffB(key) {
  const initB = formData.value[key + 'InitB']
  const finalB = formData.value[key + 'FinalB']
  if (initB != null && finalB != null) {
    return (finalB - initB).toFixed(4)
  }
  return ''
}

// 获取空白差量Vz: 空白终读数 - 空白初读数
function getBlankDiff(key) {
  const init = formData.value[key + 'BlankInit']
  const final = formData.value[key + 'BlankFinal']
  if (init != null && final != null) {
    return (final - init).toFixed(4)
  }
  return ''
}

// 获取差量VA
function getDiffVA(key) {
  const diffA = getDiffAValue(key)
  if (diffA === null) return ''
  if (key === 'so4') {
    const blankDiff = getBlankDiffValue(key)
    const totalAlkaliDiffA = getDiffAValue('totalAlkali')
    if (blankDiff === null || totalAlkaliDiffA === null) return ''
    return (blankDiff + totalAlkaliDiffA - diffA).toFixed(4)
  }
  return diffA.toFixed(4)
}

// 获取(1/Z)B^Z+ 摩尔含量A（统一公式：20 × 差量VA × 摩尔浓度）
function getMolarContentA(key) {
  const value = getMolarContentAValue(key)
  return value === null ? '' : value.toFixed(4)
}

// 获取摩尔含量A数值
function getMolarContentAValue(key) {
  if (key === 'mg') {
    const total = getMolarContentAValue('totalAlkali')
    const ca = getMolarContentAValue('ca')
    return total === null || ca === null ? null : total - ca
  }
  const diffVA = getDiffVAValue(key)
  if (diffVA === null) return null
  const molar = parseFloat(formData.value[key + 'Molar'])
  if (isNaN(molar)) return null
  return 20 * diffVA * molar
}

// 获取差量 V平均
function getDiffVAvg(key) {
  const specialVal = getAlkalinityDiffVAvgValue(key)
  if (specialVal !== undefined) {
    return specialVal !== null ? specialVal.toFixed(4) : ''
  }

  const avg = getRawDiffVAvgValue(key)
  if (avg === null) return ''
  if (key === 'cl') {
    const blankDiff = getBlankDiffValue(key)
    if (blankDiff === null) return ''
    return (avg - blankDiff).toFixed(4)
  }
  if (key === 'so4') {
    const totalAlkaliVAvg = getDiffVAvgValue('totalAlkali')
    const blankDiff = getBlankDiffValue(key)
    if (totalAlkaliVAvg === null || blankDiff === null) return ''
    return (totalAlkaliVAvg + blankDiff - avg).toFixed(4)
  }
  return avg.toFixed(4)
}

// 获取(1/Z)B^Z+ 摩尔含量
function getMolarContent(key) {
  const val = getMolarContentValue(key)
  return val !== null ? val.toFixed(4) : ''
}

// 获取摩尔含量数值（统一公式：20 × V平均 × 摩尔浓度）
function getBaseMolarContentValue(key) {
  if (key === 'mg') {
    const total = getBaseMolarContentValue('totalAlkali')
    const ca = getBaseMolarContentValue('ca')
    return (total !== null && ca !== null) ? total - ca : null
  }
  const diffVAvg = getDiffVAvgValue(key)
  if (diffVAvg === null) return null
  const molar = parseFloat(formData.value[key + 'Molar'])
  if (isNaN(molar)) return null
  return 20 * diffVAvg * molar
}

// 稀释倍数作用于最终摩尔含量，质量摩尔浓度、离子含量等派生结果均基于稀释后的摩尔含量计算。
function getMolarContentValue(key) {
  const baseMolarContent = getBaseMolarContentValue(key)
  return baseMolarContent === null ? null : baseMolarContent * getDilutionFactor(key)
}

// 获取B^Z+ 质量摩尔浓度 (mmol/kg土)
// 公式: 质量摩尔浓度 = 摩尔含量(mmol/L) × 水土比(V/m)
// 水土比默认为5:1 (即250ml水/50g土 = 5)
function getMassMolarConc(key) {
  const val = getMassMolarConcValue(key)
  return val !== null ? val.toFixed(4) : ''
}

function getMassMolarConcValue(key) {
  const molarContent = getMolarContentValue(key)
  if (molarContent === null) return null

  const wc = parseFloat(formData.value.waterContent)
  if (isNaN(wc)) return null

  // 公式: 5 * (1 + 0.01 * 风干含水率ω) * (1/Z)BZ+摩尔含量
  switch (key) {
    case 'hco3Methyl':
    case 'cl':
    case 'totalAlkali':
    case 'ca':
    case 'mg':
    case 'so4':
    case 'co3':
      return 5 * (1 + 0.01 * wc) * molarContent
    default:
      return null
  }
}

// 获取离子含量 (%)
// 公式: 离子含量(%) = 质量摩尔浓度(mmol/kg) × 当量(mg/mmol) / 10000
function getIonContentPercent(key) {
  const val = getIonContentPercentValue(key)
  return val !== null ? val.toFixed(4) : ''
}

function getIonContentPercentValue(key) {
  const massMolarConc = getMassMolarConcValue(key)
  if (massMolarConc === null) return null
  
  // 获取各离子的当量（相对分子质量/化合价）
  const equiv = getEquivalent(key)
  if (equiv === null) return null
  
  // 离子含量(%) = 质量摩尔浓度 × 当量 / 10000
  return massMolarConc * equiv / 10000
}

// 获取离子含量 mg/kg土
// 公式: 离子含量(mg/kg) = BZ+ 质量摩尔浓度(mmol/kg土) × 备注BZ+当量
function getIonContentMgKg(key) {
  const massMolarConc = getMassMolarConcValue(key)
  if (massMolarConc === null) return ''
  
  const equiv = getEquivalent(key)
  if (equiv === null) return ''
  
  // 离子含量(mg/kg) = 质量摩尔浓度 × 当量
  return (massMolarConc * equiv).toFixed(4)
}

// 获取各离子的当量（备注BZ+当量）
// 只有以下项目计算离子含量(%): HCO3-甲基橙、Cl-、1/2总硬、1/2Ca2+、1/2Mg2+、1/2SO42-、1/2CO32-
function getEquivalent(key) {
  switch (key) {
    case 'hco3Methyl':
      return 61.02  // HCO3-甲基橙 当量
    case 'cl':
      return 35.46  // Cl- 当量
    case 'totalAlkali':
      return 50.05  // 1/2 总硬 当量
    case 'ca':
      return 40.08  // 1/2 Ca2+ 当量
    case 'mg':
      return 24.31  // 1/2 Mg2+ 当量
    case 'so4':
      return 96.06  // 1/2 SO4 2- 当量
    case 'co3':
      return 60.00  // 1/2 CO3 2- 当量
    default:
      return null  // 其他项目不计算
  }
}

// 辅助函数
function getDiffAValue(key) {
  const initA = formData.value[key + 'InitA']
  const finalA = formData.value[key + 'FinalA']
  return (initA != null && finalA != null) ? finalA - initA : null
}
function getDiffBValue(key) {
  const initB = formData.value[key + 'InitB']
  const finalB = formData.value[key + 'FinalB']
  return (initB != null && finalB != null) ? finalB - initB : null
}
function getBlankDiffValue(key) {
  const init = formData.value[key + 'BlankInit']
  const final = formData.value[key + 'BlankFinal']
  return (init != null && final != null) ? final - init : null
}

function getRawDiffVAvgValue(key) {
  const diffA = getDiffAValue(key)
  const diffB = getDiffBValue(key)
  return (diffA !== null && diffB !== null) ? (diffA + diffB) / 2 : null
}

function getAlkalinityDiffVAvgValue(key) {
  if (key !== 'hco3Methyl' && key !== 'co3') return undefined

  const v2 = getRawDiffVAvgValue('hco3Methyl')
  if (v2 === null) return null

  const v1 = getRawDiffVAvgValue('hco3Phenol')
  if (v1 === null || v1 === 0) {
    return key === 'hco3Methyl' ? v2 : 0
  }

  if (key === 'hco3Methyl') {
    return v1 < v2 ? v2 - v1 : 0
  }

  return v1 > v2 ? 2 * v2 : 2 * v1
}

// 差量VA = 差量A，SO4²⁻ = 空白V₂ + 总硬的差量A - 差量A
function getDiffVAValue(key) {
  const diffA = getDiffAValue(key)
  if (diffA === null) return null
  if (key === 'so4') {
    const blankDiff = getBlankDiffValue(key)
    const totalAlkaliDiffA = getDiffAValue('totalAlkali')
    if (blankDiff === null || totalAlkaliDiffA === null) return null
    return blankDiff + totalAlkaliDiffA - diffA
  }
  return diffA
}
// V平均：Cl-需要减去空白V₂，SO4²⁻ = 1/2总硬的V平均 + 空白V₂ - avg
function getDiffVAvgValue(key) {
  const specialVal = getAlkalinityDiffVAvgValue(key)
  if (specialVal !== undefined) return specialVal

  const avg = getRawDiffVAvgValue(key)
  if (avg === null) return null
  if (key === 'cl') {
    const blankDiff = getBlankDiffValue(key)
    return blankDiff !== null ? avg - blankDiff : null
  }
  if (key === 'so4') {
    const totalAlkaliVAvg = getDiffVAvgValue('totalAlkali')
    const blankDiff = getBlankDiffValue(key)
    return (totalAlkaliVAvg !== null && blankDiff !== null) ? totalAlkaliVAvg + blankDiff - avg : null
  }
  return avg
}
async function saveProcessData() {
  saving.value = true
  try {
    normalizeDilutionFactors(formData.value)
    normalizeMoistureValues(formData.value)
    if (moistureState.value.type === 'error'
      && (formData.value.waterContent === null || formData.value.waterContent === undefined || formData.value.waterContent === '')) {
      ElMessage.warning(moistureState.value.message)
      return
    }
    // 在保存前计算并赋值结果值字段
    // CO32- 结果值
    const co3MmolKg = getMassMolarConcValue('co3')
    if (co3MmolKg !== null) {
      formData.value.co3MmolKg = co3MmolKg
      formData.value.co3Percent = getIonContentPercentValue('co3')
      formData.value.co3MgKg = co3MmolKg * getEquivalent('co3')
    }
    // HCO3- 结果值 (使用甲基橙数据)
    const hco3MmolKg = getMassMolarConcValue('hco3Methyl')
    if (hco3MmolKg !== null) {
      formData.value.hco3MmolKg = hco3MmolKg
      formData.value.hco3Percent = getIonContentPercentValue('hco3Methyl')
      formData.value.hco3MgKg = hco3MmolKg * getEquivalent('hco3Methyl')
    }
    // Cl- 结果值
    const clMmolKg = getMassMolarConcValue('cl')
    if (clMmolKg !== null) {
      formData.value.clMmolKg = clMmolKg
      formData.value.clPercent = getIonContentPercentValue('cl')
      formData.value.clMgKg = clMmolKg * getEquivalent('cl')
    }
    // SO42- 结果值
    const so4MmolKg = getMassMolarConcValue('so4')
    if (so4MmolKg !== null) {
      formData.value.so4MmolKg = so4MmolKg
      formData.value.so4Percent = getIonContentPercentValue('so4')
      formData.value.so4MgKg = so4MmolKg * getEquivalent('so4')
    }
    // Ca2+ 结果值
    const caMmolKg = getMassMolarConcValue('ca')
    if (caMmolKg !== null) {
      formData.value.caMmolKg = caMmolKg
      formData.value.caPercent = getIonContentPercentValue('ca')
      formData.value.caMgKg = caMmolKg * getEquivalent('ca')
    }
    // Mg2+ 结果值
    const mgMmolKg = getMassMolarConcValue('mg')
    if (mgMmolKg !== null) {
      formData.value.mgMmolKg = mgMmolKg
      formData.value.mgPercent = getIonContentPercentValue('mg')
      formData.value.mgMgKg = mgMmolKg * getEquivalent('mg')
    }
    
    let res
    if (processData.value?.id) {
      // 更新
      res = await updateSoilSolubleSaltProcess(formData.value)
    } else {
      // 新增
      formData.value.projectId = projectStore.id
      formData.value.entrustId = selectedSample.value.entrustId
      formData.value.sampleId = getSamplingId()
      formData.value.sampleNo = selectedSample.value.sampingCode
      res = await addSoilSolubleSaltProcess(formData.value)
    }
    
    if (res.code === 200) {
      ElMessage.success('保存成功')
      setSelectedSampleRecorded(true)
      isEditing.value = false
      await fetchProcessData()
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  } catch (error) {
    console.error('保存过程数据失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 预览成果表
async function handlePreview() {
  const samplingId = getSamplingId()
  if (!samplingId) {
    ElMessage.warning('请先选择取样')
    return
  }
  previewing.value = true
  try {
    const res = await previewSoilSolubleSaltReport(samplingId)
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

async function handleHeaderConfig() {
  const samplingId = getSamplingId()
  if (!samplingId) {
    ElMessage.warning('请先选择取样')
    return
  }
  headerConfigLoading.value = true
  try {
    const res = await getSoilSolubleSaltReportHeaderConfig(samplingId)
    if (res.code === 200 && res.data) {
      headerConfigForm.value = {
        id: res.data.id || '',
        projectId: res.data.projectId || projectStore.id || '',
        sampleId: res.data.sampleId || samplingId,
        entrustingOrganization: res.data.entrustingOrganization || '',
        projectName: res.data.projectName || '',
        testNumber: res.data.testNumber || '',
        reportDate: res.data.reportDate || '',
        submitDate: res.data.submitDate || '',
        testDate: res.data.testDate || '',
        sampleNumber: res.data.sampleNumber || '',
        boreholeCode: res.data.boreholeCode || '',
        sampleSource: res.data.sampleSource || '',
        sampleDepth: res.data.sampleDepth || '',
        executionStandard: res.data.executionStandard || 'GB_T_50123_2019'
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
  const samplingId = getSamplingId()
  if (!samplingId) {
    ElMessage.warning('请先选择取样')
    return
  }
  headerConfigSaving.value = true
  try {
    const res = await saveSoilSolubleSaltReportHeaderConfig({
      ...headerConfigForm.value,
      projectId: headerConfigForm.value.projectId || projectStore.id,
      sampleId: samplingId
    })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      headerConfigDialogVisible.value = false
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  } catch (error) {
    console.error('保存配置失败:', error)
    ElMessage.error('保存失败: ' + (error.message || '未知错误'))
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
    const previewUrl = url + (url.includes('?') ? '&' : '?') + '_t=' + Date.now()
    const response = await fetch(previewUrl, { cache: 'no-store' })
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
.water-salt-container {
  display: flex;
  width: 100%;
  height: 100%;
  gap: 15px;
  padding: 15px;
}

.left-tree-panel {
  width: 220px;
  min-width: 220px;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 4px;
  border: 1px solid #ebeef5;
  overflow: hidden;
}

.tree-header {
  padding: 12px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.temporary-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;

  .el-button {
    width: 100%;
    height: 32px;
    margin-left: 0;
  }
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 4px;

  .filter-label {
    font-size: 12px;
    color: #606266;
  }

  .el-select {
    width: 100%;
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
  width: 100%;
  min-width: 0;
  font-size: 14px;

  .node-icon {
    flex: 0 0 auto;
    margin-right: 6px;
    color: var(--el-color-primary);
  }

  .tree-node-label {
    flex: 1;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .tree-status-tag {
    flex: 0 0 auto;
    margin-left: 5px;
  }
}

.right-info-panel {
  flex: 1;
  background: #fff;
  border-radius: 4px;
  border: 1px solid #ebeef5;
  overflow: auto;
}

.panel-content {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.panel-tabs {
  height: 100%;
  display: flex;
  flex-direction: column;

  :deep(.el-tabs__header) {
    padding: 10px 15px 0 15px;
    margin: 0;
  }

  :deep(.el-tabs__content) {
    flex: 1;
    overflow: auto;
    padding: 0;
  }

  :deep(.el-tab-pane) {
    height: 100%;
  }
}

.tab-content {
  padding: 15px;
}

.process-tab-wrapper {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.process-tab-content {
  flex: 1;
  overflow: auto;
  padding: 10px;
  height: 100%;
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #ebeef5;
  background: #fff;
  flex-shrink: 0;

  h3 {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 10px;
  }
}

.batch-section {
  margin-top: 20px;

  .section-title {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;

    h4 {
      margin: 0;
      font-size: 14px;
      font-weight: 600;
    }
  }
}

.empty-placeholder {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

// 过程数据表格样式
.process-data-table {
  height: 100%;

  .basic-measurements {
    display: grid;
    grid-template-columns: 1fr;
    gap: 12px;
    margin-bottom: 14px;
  }

  .basic-section {
    min-width: 0;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    background: #fff;
  }

  .basic-title {
    padding: 9px 12px;
    border-bottom: 1px solid #ebeef5;
    background: #f5f7fa;
    color: #303133;
    font-size: 14px;
    font-weight: 600;
  }

  .basic-grid {
    display: grid;
    grid-template-columns: minmax(100px, auto) minmax(110px, 1fr) minmax(90px, auto) minmax(110px, 1fr);
    align-items: center;
    gap: 10px;
    padding: 12px;

    label {
      color: #606266;
      font-size: 13px;
      text-align: right;
    }

    .el-input-number {
      width: 100%;
    }
  }

  .moisture-grid {
    grid-template-columns: max-content minmax(140px, 180px) max-content minmax(140px, 180px);
    justify-content: start;
    column-gap: 12px;
    padding: 0;

    .el-input-number {
      width: 180px;
      max-width: 100%;
    }
  }

  .moisture-content {
    display: flex;
    align-items: center;
    gap: 18px;
    padding: 12px;
  }

  .moisture-help {
    flex: 1;
    min-width: 280px;
    padding: 0;
    color: #909399;
    font-size: 12px;
    line-height: 1.7;
  }

  .moisture-formula {
    padding: 8px 10px;
    border: 1px solid #ebeef5;
    border-radius: 3px;
    background: #fafafa;
  }

  .moisture-validation {
    margin-top: 6px;

    &.is-info {
      color: #909399;
    }

    &.is-warning {
      color: #e6a23c;
    }

    &.is-error {
      color: #f56c6c;
    }

    &.is-success {
      color: #67c23a;
    }
  }

  @media (max-width: 900px) {
    .moisture-content {
      align-items: stretch;
      flex-direction: column;
      gap: 10px;
    }

    .moisture-grid {
      grid-template-columns: max-content minmax(120px, 1fr);

      .el-input-number {
        width: 160px;
      }
    }

    .moisture-help {
      min-width: 0;
    }
  }

  .hot-table-wrapper {
    width: 100%;
    height: 100%;
    overflow: auto;
  }
}

.no-process-data {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 300px;
}
</style>

<style lang="scss" scoped>
// 树节点样式补充
:deep(.el-tree-node__content) {
  height: 36px;
}

:deep(.el-tree-node.is-current > .el-tree-node__content) {
  background-color: var(--el-color-primary-light-9);
}
</style>

<style>
/* Handsontable 计算列全局样式（不加 scoped） */
.htCalcCell {
  background-color: #f5f7fa !important;
  color: #606266;
}

/* Handsontable 表头换行样式 */
.handsontable th {
  white-space: pre-line !important;
  text-align: center;
  vertical-align: middle;
  line-height: 1.3;
  font-size: 12px;
}
</style>

