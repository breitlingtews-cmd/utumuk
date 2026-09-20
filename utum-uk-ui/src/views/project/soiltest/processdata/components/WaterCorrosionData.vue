<template>
  <div class="water-corrosion-container">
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
    business-type="WATER_CORROSION"
    default-sampling-type="水样"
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
        <el-input v-model="headerConfigForm.submitDate" placeholder="例如：2026.06.10" maxlength="20" />
      </el-form-item>
      <el-form-item label="试验日期">
        <el-input v-model="headerConfigForm.testDate" placeholder="例如：2026.06.10" maxlength="20" />
      </el-form-item>
      <el-form-item label="执行标准">
        <el-radio-group v-model="headerConfigForm.executionStandard">
          <el-radio label="NB_T_35052_2015">NB/T 35052-2015</el-radio>
          <el-radio label="TB_10104_2003">TB 10104-2003</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="试验编号">
        <el-input v-model="headerConfigForm.testNumber" maxlength="255" />
      </el-form-item>
      <el-form-item label="水样来源">
        <el-input v-model="headerConfigForm.sampleSource" maxlength="255" />
      </el-form-item>
      <el-form-item label="试样编号">
        <el-input v-model="headerConfigForm.sampleNumber" maxlength="255" />
      </el-form-item>
      <el-form-item label="钻孔编号">
        <el-input v-model="headerConfigForm.boreholeCode" maxlength="255" />
      </el-form-item>
      <el-form-item label="水样深度">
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
  listWaterCorrosionProcess,
  getWaterCorrosionProcessBySamplingId,
  addWaterCorrosionProcess,
  updateWaterCorrosionProcess,
  delWaterCorrosionProcess,
  exportWaterCorrosionOriginal,
  exportWaterCorrosionSampleOriginal
} from '@/api/project/soiltest/waterCorrosionProcess'
import { getAllUserList } from '@/api/project/manage/member'
import {
  previewWaterCorrosionReport,
  getWaterCorrosionReportHeaderConfig,
  saveWaterCorrosionReportHeaderConfig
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
    const res = await exportWaterCorrosionOriginal()
    if (res.code === 200 && res.data) {
      window.open(import.meta.env.VITE_APP_BASE_API + res.data, '_blank')
      ElMessage.success('原始记录已生成')
    } else {
      ElMessage.error(res.msg || '导出失败')
    }
  } catch (error) {
    console.error('导出水腐蚀性原始记录失败:', error)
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
    const res = await exportWaterCorrosionSampleOriginal(samplingId)
    if (res.code === 200 && res.data) {
      window.open(import.meta.env.VITE_APP_BASE_API + res.data, '_blank')
      ElMessage.success('当前取样原始记录已生成')
    } else {
      ElMessage.error(res.msg || '导出失败')
    }
  } catch (error) {
    console.error('导出当前水腐蚀性原始记录失败:', error)
    ElMessage.error('导出失败')
  } finally {
    singleOriginalExporting.value = false
  }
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
  executionStandard: 'NB_T_35052_2015'
})

// Handsontable 相关
const hotRef = ref(null)
const tableKey = ref(0)

// 行配置
const rowConfigs = [
  { key: 'ph', label: 'PH', formula: '' },
  { key: 'hco3Phenol', label: 'HCO₃⁻酚酞', formula: 'V₁=HCO₃⁻酚酞V平均，V₂=HCO₃⁻甲基橙V平均；V₁=0时为空，V₁≠0时K=V₁+V₂' },
  { key: 'hco3Methyl', label: 'HCO₃⁻甲基橙', formula: 'V₁=HCO₃⁻酚酞V平均，V₂=HCO₃⁻甲基橙V平均；V₁=0时K=V₂，V₁<V₂时K=V₂-V₁，V₁≥V₂时K=0' },
  { key: 'co2Free', label: 'CO₂游', formula: '' },
  { key: 'cl', label: 'Cl⁻', formula: 'Cl⁻=(T×(V₁-V₂)×1000)/V' },
  { key: 'totalAlkali', label: '1/2总硬', formula: 'CaCO₃=(C×V₁×100.08×10³)/V' },
  { key: 'ca', label: '1/2Ca²⁺', formula: 'Ca=(C×V₁×40.08×1000)/V' },
  { key: 'mg', label: '1/2Mg²⁺', formula: '' },
  { key: 'so4', label: '1/2SO₄²⁻', formula: 'SO₄²⁻=(C×(V₁+V₂-V₃)×96.06×1000)/V' },
  { key: 'co2Corr', label: 'CO₂侵', formula: '侵蚀性CO₂=(C×(V₁-V₂)×22.0×10³)/V' },
  { key: 'nh4', label: 'NH₄⁺', formula: '' },
  { key: 'oh', label: 'OH⁻', formula: 'V₁=HCO₃⁻酚酞V平均，V₂=HCO₃⁻甲基橙V平均；V₁=0时为空，V₁>V₂时K=V₁-V₂，其他K=0' },
  { key: 'co3', label: '1/2CO₃²⁻', formula: 'V₁=HCO₃⁻酚酞V平均，V₂=HCO₃⁻甲基橙V平均；V₁=0时为空，V₁≠0时K=2×min(V₁,V₂)' }
]
const rowKeys = rowConfigs.map(r => r.key)
const dilutionKeys = rowKeys.filter(key => key !== 'ph')

// 列索引常量
const COL = { DILUTION: 0, LABEL: 1, INIT_A: 2, FINAL_A: 3, INIT_B: 4, FINAL_B: 5, BLANK_INIT: 6, BLANK_FINAL: 7, DIFF_A: 8, DIFF_B: 9, BLANK_DIFF: 10, DIFF_VA: 11, MOLAR_A: 12, DIFF_VAVG: 13, MOLAR: 14, CONTENT: 15, HARDNESS: 16, FORMULA: 17, MOLAR_CONC: 18, EQUIV: 19 }
const TOTAL_COLS = 20

function normalizeDilutionFactors(target) {
  dilutionKeys.forEach(key => {
    const value = Number(target[key + 'DilutionFactor'])
    target[key + 'DilutionFactor'] = Number.isFinite(value) && value > 0 ? value : 1
  })
  target.nh4BlankInit = 0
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
    row[COL.DILUTION] = key === 'ph' ? null : getDilutionFactor(key)
    row[COL.LABEL] = cfg.label

    if (key === 'ph') {
      row[COL.INIT_A] = formData.value.phValue ?? null
      row[COL.FINAL_A] = '温度℃'
      row[COL.INIT_B] = formData.value.phTemperature ?? null
      row[COL.MOLAR_A] = 'N*V*1000/50'
      row[COL.MOLAR] = 'N*V*1000/50'
      row[COL.MOLAR_CONC] = 'N'
    } else if (key === 'nh4') {
      row[COL.INIT_A] = 'A(吸光度)'
      row[COL.FINAL_A] = formData.value.nh4Absorbance ?? null
      row[COL.INIT_B] = '含量(mg/L)'
      row[COL.FINAL_B] = getContentMgLValue(key) ?? null
      // NH4+ 空白只有一个值，使用合并区域左上角保存/显示终读数；初值仍在表单中固定保留为 0。
      row[COL.BLANK_INIT] = formData.value.nh4BlankFinal ?? null
      row[COL.BLANK_FINAL] = null
      const blankDiff = getBlankDiff('nh4'); row[COL.BLANK_DIFF] = blankDiff || null
      row[COL.CONTENT] = getContentMgL(key) || null
      row[COL.MOLAR] = getMolarContent(key) || null
      row[COL.FORMULA] = cfg.formula
      row[COL.MOLAR_CONC] = formData.value.nh4Molar ?? null
      row[COL.EQUIV] = formData.value.nh4Equiv ?? null
    } else {
      // 标准滴定行
      row[COL.INIT_A] = formData.value[key + 'InitA'] ?? null
      row[COL.FINAL_A] = formData.value[key + 'FinalA'] ?? null
      row[COL.INIT_B] = formData.value[key + 'InitB'] ?? null
      row[COL.FINAL_B] = formData.value[key + 'FinalB'] ?? null
      row[COL.BLANK_INIT] = formData.value[key + 'BlankInit'] ?? null
      row[COL.BLANK_FINAL] = formData.value[key + 'BlankFinal'] ?? null
      // 自动计算列
      const diffA = getDiffA(key); row[COL.DIFF_A] = diffA || null
      const diffB = getDiffB(key); row[COL.DIFF_B] = diffB || null
      const blankDiff = getBlankDiff(key); row[COL.BLANK_DIFF] = blankDiff || null
      const diffVA = getDiffVA(key); row[COL.DIFF_VA] = diffVA || null
      const molarA = getMolarContentA(key); row[COL.MOLAR_A] = molarA || null
      const diffVAvg = getDiffVAvg(key); row[COL.DIFF_VAVG] = diffVAvg || null
      const molarC = getMolarContent(key); row[COL.MOLAR] = molarC || null
      const content = getContentMgL(key); row[COL.CONTENT] = content || null
      const hardness = getHardness(key); row[COL.HARDNESS] = hardness || null
      row[COL.FORMULA] = cfg.formula
      row[COL.MOLAR_CONC] = formData.value[key + 'Molar'] ?? null
      row[COL.EQUIV] = formData.value[key + 'Equiv'] ?? null

      // Mg 特殊处理：无独立输入列
      if (key === 'mg') {
        row[COL.INIT_A] = null; row[COL.FINAL_A] = null
        row[COL.INIT_B] = null; row[COL.FINAL_B] = null
        row[COL.BLANK_INIT] = null; row[COL.BLANK_FINAL] = null
        row[COL.DIFF_A] = null; row[COL.DIFF_B] = null
        row[COL.BLANK_DIFF] = null; row[COL.DIFF_VA] = null
        row[COL.DIFF_VAVG] = null
      }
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
  if (colIdx === COL.DILUTION) return key === 'ph' ? null : key + 'DilutionFactor'
  if (key === 'ph') {
    if (colIdx === COL.INIT_A) return 'phValue'
    if (colIdx === COL.INIT_B) return 'phTemperature'
    return null
  }
  if (key === 'nh4') {
    if (colIdx === COL.FINAL_A) return 'nh4Absorbance'
    if (colIdx === COL.FINAL_B) return 'nh4Content'
    if (colIdx === COL.BLANK_INIT) return 'nh4BlankFinal'
    if (colIdx === COL.BLANK_FINAL) return null
    if (colIdx === COL.MOLAR_CONC) return 'nh4Molar'
    if (colIdx === COL.EQUIV) return 'nh4Equiv'
    return null
  }
  if (key === 'mg') {
    if (colIdx === COL.MOLAR_CONC) return 'mgMolar'
    if (colIdx === COL.EQUIV) return 'mgEquiv'
    return null
  }
  if (isWaterAlkalinityLinkedKey(key) && colIdx === COL.DIFF_VAVG) {
    return null
  }
  const colMap = {
    [COL.INIT_A]: key + 'InitA',
    [COL.FINAL_A]: key + 'FinalA',
    [COL.INIT_B]: key + 'InitB',
    [COL.FINAL_B]: key + 'FinalB',
    [COL.BLANK_INIT]: key + 'BlankInit',
    [COL.BLANK_FINAL]: key + 'BlankFinal',
    [COL.DIFF_VAVG]: key + 'DiffVAvg',
    [COL.MOLAR_CONC]: key + 'Molar',
    [COL.EQUIV]: key + 'Equiv'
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
      const parsed = parseHotCellValue(newVal)
      const storedValue = fdKey === 'nh4Content' && typeof parsed === 'number'
        ? parsed / getDilutionFactor('nh4')
        : parsed
      formData.value[fdKey] = storedValue
      needRecalc = true
      // NH4+ 含量变化时反算吸光度: A = 0.3934 * content - 0.0034 + 空白V₂
      if (fdKey === 'nh4Content' && storedValue != null && typeof storedValue === 'number') {
        syncNh4AbsorbanceByContent(storedValue)
      }
      // NH4+ 吸光度变化时正算含量: content = (A - 空白V₂ + 0.0034) / 0.3934
      if (fdKey === 'nh4Absorbance' && parsed != null && typeof parsed === 'number') {
        formData.value.nh4Content = calcNh4ContentByAbsorbance(parsed)
      }
      // NH4+ 空白值变化时重算含量
      if (fdKey === 'nh4BlankFinal' && formData.value.nh4Absorbance != null) {
        formData.value.nh4Content = calcNh4ContentByAbsorbance(formData.value.nh4Absorbance)
      }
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
  if (colIdx === COL.DILUTION) return key !== 'ph'
  // PH 行：只有 phValue(col1) 和 phTemperature(col3) 可编辑
  if (key === 'ph') return colIdx === COL.INIT_A || colIdx === COL.INIT_B
  // NH4 行：吸光度、含量、合并后的空白值、摩尔浓度、当量
  if (key === 'nh4') return [COL.FINAL_A, COL.FINAL_B, COL.BLANK_INIT, COL.MOLAR_CONC, COL.EQUIV].includes(colIdx)
  // Mg 行：只有摩尔浓度和当量
  if (key === 'mg') return colIdx === COL.MOLAR_CONC || colIdx === COL.EQUIV
  if (isWaterAlkalinityLinkedKey(key) && colIdx === COL.DIFF_VAVG) return false
  // 标准行：输入列(1-6) + 差量V平均(12) + 摩尔浓度(17) + 当量(18)
  if (colIdx >= COL.INIT_A && colIdx <= COL.BLANK_FINAL) return true
  if (colIdx === COL.DIFF_VAVG) return true
  if (colIdx === COL.MOLAR_CONC || colIdx === COL.EQUIV) return true
  return false
}

// Handsontable 设置
const hotSettings = computed(() => ({
  data: tableData.value,
  language: 'zh-CN',
  licenseKey: 'non-commercial-and-evaluation',
  rowHeaders: false,
  colHeaders: true,
  height: 'auto',
  width: '100%',
  stretchH: 'all',
  manualColumnResize: true,
  contextMenu: false,
  rowHeights: 32,
  fixedColumnsStart: 2,
  hiddenColumns: { columns: [COL.FORMULA], indicators: false },
  mergeCells: [
    { row: 10, col: COL.BLANK_INIT, rowspan: 1, colspan: 2 }
  ],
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
      '含量\nmg/L',
      '硬度ρ\n(CaCO₃)',
      '计算公式',
      '(1/2)B²⁺\n摩尔浓度\nmol/L',
      '备注\n(1/2)B²⁺\n当量'
    ],
    [
      '', '', '初读数A\nml', '终读数A\nml', '初读数B\nml', '终读数B\nml',
      { label: '空白值\nml', colspan: 2 },
      '', '', '', '', '', '', '', '', '', '', ''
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
    { width: 90, type: 'numeric' },
    { width: 75, type: 'numeric' },
    { width: 75, type: 'numeric' },
    { width: 200, type: 'text', readOnly: true },
    { width: 80, type: 'numeric' },
    { width: 80, type: 'text' }
  ],
  cells(row, col) {
    const cp = {}
    if (col === COL.DILUTION) {
      cp.readOnly = !isCellEditable(row, col)
      if (cp.readOnly) cp.className = 'htCalcCell'
      return cp
    }
    // 标签列始终只读
    if (col === COL.LABEL) { cp.readOnly = true; return cp }
    // 计算列 (7-11) 始终只读，灰色背景
    if (col >= COL.DIFF_A && col <= COL.MOLAR_A) { cp.readOnly = true; cp.className = 'htCalcCell'; return cp }
    if (col === COL.DIFF_VAVG && isWaterAlkalinityLinkedKey(rowKeys[row])) {
      cp.readOnly = true
      cp.className = 'htCalcCell'
      return cp
    }
    // 公式列隐藏且只读
    if (col === COL.FORMULA) { cp.readOnly = true; return cp }
    // 其他列根据 isCellEditable 决定
    cp.readOnly = !isCellEditable(row, col)
    // 只读计算值用灰色背景标识
    if (cp.readOnly && col >= COL.DIFF_A && col <= COL.HARDNESS) {
      cp.className = 'htCalcCell'
    }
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

    const processRequest = listWaterCorrosionProcess({
      projectId: projectStore.id,
      pageNum: 1,
      pageSize: 99999
    }).catch(error => {
      console.warn('获取水腐蚀过程数据状态失败:', error)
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
    const res = await getWaterCorrosionProcessBySamplingId(samplingId)
    if (res.code === 200 && res.data) {
      processData.value = normalizeDilutionFactors({ ...res.data })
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
  const naoh = calibrationNumber(record.naohResult)
  const edta = edtaEquivalentConcentration(record.edtaResult)
  const agno3 = calibrationNumber(record.agno3Result)
  if ([hcl, naoh, edta, agno3].some(value => value === null)) {
    ElMessage.warning('该标定记录结果不完整')
    return
  }

  Object.assign(formData.value, {
    hco3PhenolMolar: hcl,
    hco3MethylMolar: hcl,
    co2FreeMolar: naoh,
    clMolar: agno3,
    totalAlkaliMolar: edta,
    caMolar: edta,
    so4Molar: edta,
    co2CorrMolar: hcl,
    ohMolar: hcl,
    co3Molar: hcl
  })
  refreshTableData()
  ElMessage.success('已填入标定浓度')
}

// 新增过程数据：查询项目已有数据复用浓度
async function createNewProcessData() {
  // 需要复用的浓度字段
  const molarKeys = [
    'hco3PhenolMolar', 'hco3MethylMolar', 'co2FreeMolar',
    'clMolar', 'totalAlkaliMolar', 'caMolar',
    'mgMolar', 'so4Molar', 'co2CorrMolar',
    'ohMolar', 'co3Molar', 'nh4Molar'
  ]
  const equivDefaults = {
    hco3PhenolEquiv: '61.02', hco3MethylEquiv: '61.02', co2FreeEquiv: '44',
    clEquiv: '35.46', totalAlkaliEquiv: '50.05', caEquiv: '40.08/2',
    mgEquiv: '24.31/2', so4Equiv: '96.06/2', co2CorrEquiv: '22',
    ohEquiv: '17', co3Equiv: '30', nh4Equiv: '18.04'
  }
  // 需要复用的空白初终读数字段
  const blankKeys = [
    'clBlankInit', 'clBlankFinal',
    'so4BlankInit', 'so4BlankFinal',
    'nh4BlankFinal'
  ]

  // 查询当前项目已有的同类型过程数据，复用浓度和空白值
  let concValues = {}
  try {
    const res = await listWaterCorrosionProcess({ projectId: projectStore.id, pageNum: 1, pageSize: 1 })
    if (res.code === 200 && res.rows && res.rows.length > 0) {
      const existing = res.rows[0]
      for (const k of [...molarKeys, ...Object.keys(equivDefaults), ...blankKeys]) {
        if (existing[k] != null) concValues[k] = existing[k]
      }
    }
  } catch (e) {
    console.warn('查询已有过程数据失败', e)
  }

  // 无历史记录或历史当量为空时，使用与移动端及原始记录导出一致的常数。
  for (const [key, value] of Object.entries(equivDefaults)) {
    if (concValues[key] == null || String(concValues[key]).trim() === '') {
      concValues[key] = value
    }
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
    const res = await delWaterCorrosionProcess(processData.value.id)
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

// 设置计算字段的值（含量 mg/L、摩尔含量 mmol/L 和 硬度 ρ(CaCO₃)）
function setCalculateFields() {
  // 需要计算的项目列表
  const keys = ['hco3Phenol', 'hco3Methyl', 'co2Free', 'cl', 'totalAlkali', 'ca', 'mg', 'so4', 'co2Corr', 'oh', 'co3', 'nh4']
  syncWaterAlkalinityLinkedFields()
  
  for (const key of keys) {
    // 获取含量 mg/L (equiv_calculate)
    const equivValue = getContentMgLValue(key)
    formData.value[key + 'EquivCalculate'] = equivValue
    
    // 获取摩尔含量 mmol/L (molar_calculate)
    const molarValue = getMolarContentValueForSave(key)
    formData.value[key + 'MolarCalculate'] = molarValue
    
    // 获取硬度 ρ(CaCO₃) (hardness_calculate)
    const hardnessValue = getHardnessValueForSave(key)
    formData.value[key + 'HardnessCalculate'] = hardnessValue
  }
}

function parseHotCellValue(value) {
  if (value == null || value === '') return null
  if (typeof value === 'string' && value.trim() === '') return null
  return !isNaN(value) ? parseFloat(value) : value
}

function syncWaterAlkalinityLinkedFields() {
  for (const key of ['hco3Phenol', 'hco3Methyl', 'oh', 'co3']) {
    formData.value[key + 'DiffVAvg'] = getWaterAlkalinityDiffVAvgValue(key)
  }
}

// 获取硬度 ρ(CaCO₃) 的数值（用于保存）
// 硬度 = 摩尔含量 * 50.05
function getHardnessValueForSave(key) {
  const molarContent = getMolarContentValue(key)
  if (molarContent === null) return null
  return parseFloat((molarContent * 50.05).toFixed(6))
}

// 获取含量 mg/L 的数值（用于保存）
function getContentMgLValue(key) {
  const molarContent = getMolarContentValue(key)
  
  switch (key) {
    case 'hco3Phenol':
    case 'hco3Methyl':
      if (molarContent === null) return null
      return parseFloat((61.02 * molarContent).toFixed(6))
    
    case 'co2Free':
      if (molarContent === null) return null
      return parseFloat((44 * molarContent).toFixed(6))
    
    case 'ca':
      if (molarContent === null) return null
      return parseFloat((40.08 * molarContent / 2).toFixed(6))
    
    case 'mg':
      if (molarContent === null) return null
      return parseFloat((molarContent * 24.31 / 2).toFixed(6))
    
    case 'so4':
      if (molarContent === null) return null
      return parseFloat((96.06 * molarContent / 2).toFixed(6))
    
    case 'co2Corr':
      if (molarContent === null) return null
      return parseFloat((22 * molarContent).toFixed(6))
    
    case 'oh':
      if (molarContent === null) return null
      return parseFloat((17 * molarContent).toFixed(6))
    
    case 'co3':
      if (molarContent === null) return null
      return parseFloat((30 * molarContent).toFixed(6))
    
    case 'cl':
      if (molarContent === null) return null
      return parseFloat((35.46 * molarContent).toFixed(6))
    
    case 'totalAlkali':
      if (molarContent === null) return null
      return parseFloat((50.05 * molarContent).toFixed(6))
    
    case 'nh4':
      const nh4ContentVal = formData.value.nh4Content
      if (nh4ContentVal == null || nh4ContentVal === '') return null
      return parseFloat((parseFloat(nh4ContentVal) * getDilutionFactor('nh4')).toFixed(6))
    
    default:
      return null
  }
}

// 获取摩尔含量的数值（用于保存）
// 通用公式: 20 * 差量V平均 * 摩尔浓度(mol/L)
function getMolarContentValueForSave(key) {
  const value = getMolarContentValue(key)
  return value === null ? null : parseFloat(value.toFixed(6))
}

// 保存过程数据
async function saveProcessData() {
  saving.value = true
  try {
    normalizeDilutionFactors(formData.value)
    // 在保存前计算并设置计算字段的值
    setCalculateFields()
    
    let res
    if (processData.value?.id) {
      // 更新
      res = await updateWaterCorrosionProcess(formData.value)
    } else {
      // 新增
      formData.value.projectId = projectStore.id
      formData.value.entrustId = selectedSample.value.entrustId
      formData.value.sampleId = getSamplingId()
      formData.value.sampleNo = selectedSample.value.sampingCode
      res = await addWaterCorrosionProcess(formData.value)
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

// ===== 计算列函数（不存入数据库，根据其他列自动计算） =====

// 差量 A = FinalA - InitA
function getDiffA(key) {
  const initA = formData.value[key + 'InitA']
  const finalA = formData.value[key + 'FinalA']
  if (initA != null && finalA != null) {
    return (finalA - initA).toFixed(4)
  }
  return ''
}

// 差量 B = FinalB - InitB
function getDiffB(key) {
  const initB = formData.value[key + 'InitB']
  const finalB = formData.value[key + 'FinalB']
  if (initB != null && finalB != null) {
    return (finalB - initB).toFixed(4)
  }
  return ''
}

// 空白差量 V₂ = BlankFinal - BlankInit
function getBlankDiff(key) {
  const init = formData.value[key + 'BlankInit']
  const final = formData.value[key + 'BlankFinal']
  if (init != null && final != null) {
    return (final - init).toFixed(4)
  }
  return ''
}

// 差量 VA - 根据项目类型有不同计算公式
function getDiffVA(key) {
  // 获取当前项目的差量A
  const diffA = getDiffAValue(key)
  if (diffA === null) return ''
  
  // 获取空白差量V2
  const blankDiff = getBlankDiffValue(key)
  
  // 根据不同项目使用不同公式
  switch (key) {
    case 'hco3Phenol':  // HCO3-酚酞
    case 'hco3Methyl':  // HCO3-甲基橙
    case 'co2Free':     // CO2游
    case 'totalAlkali': // 1/2总硬
    case 'ca':          // 1/2Ca2+
      // VA = 差量A
      return diffA.toFixed(4)
    
    case 'cl':          // Cl-
      // VA = 差量A - 差量空白V2
      if (blankDiff === null) return ''
      return (diffA - blankDiff).toFixed(4)
    
    case 'so4':         // 1/2SO42-
      // VA = 差量空白V₂ + 1/2总硬的差量A - 差量A
      if (blankDiff === null) return ''
      const totalAlkaliDiffA = getDiffAValue('totalAlkali')
      if (totalAlkaliDiffA === null) return ''
      return (blankDiff + totalAlkaliDiffA - diffA).toFixed(4)
    
    case 'co2Corr': // CO2侵
      // VA = 当前差量A - HCO3-甲基橙的差量A
      const hco3MethylDiffA = getDiffAValue('hco3Methyl')
      if (hco3MethylDiffA === null) return ''
      return (diffA - hco3MethylDiffA).toFixed(4)
    
    default:
      // 默认公式: VA = 差量A - 空白差量
      if (blankDiff === null) return ''
      return (diffA - blankDiff).toFixed(4)
  }
}

// 获取差量A的数值（用于其他计算）
function getDiffAValue(key) {
  const initA = formData.value[key + 'InitA']
  const finalA = formData.value[key + 'FinalA']
  if (initA != null && finalA != null) {
    return finalA - initA
  }
  return null
}

// 获取空白差量V2的数值（用于其他计算）
function getBlankDiffValue(key) {
  const init = formData.value[key + 'BlankInit']
  const final = formData.value[key + 'BlankFinal']
  if (init != null && final != null) {
    return final - init
  }
  return null
}

function getNh4BlankV2() {
  return getBlankDiffValue('nh4') ?? 0
}

function calcNh4ContentByAbsorbance(absorbance) {
  if (absorbance == null || absorbance === '' || isNaN(absorbance)) {
    return null
  }
  const adjustedA = parseFloat(absorbance) - getNh4BlankV2()
  return parseFloat(((adjustedA + 0.0034) / 0.3934).toFixed(3))
}

function calcNh4AbsorbanceByContent(content) {
  if (content == null || content === '' || isNaN(content)) {
    return null
  }
  return parseFloat((0.3934 * parseFloat(content) - 0.0034 + getNh4BlankV2()).toFixed(4))
}

let skipNextNh4AbsorbanceWatch = false

function syncNh4AbsorbanceByContent(content) {
  skipNextNh4AbsorbanceWatch = true
  formData.value.nh4Absorbance = calcNh4AbsorbanceByContent(content)
}

// (1/Z)B^Z+ 摩尔含量A mmol/L = 20 * 差量VA * 摩尔浓度
function getMolarContentA(key) {
  const value = getMolarContentAValue(key)
  return value === null ? '' : value.toFixed(4)
}

// 获取差量VA的数值（用于其他计算）
function getDiffVAValue(key) {
  const diffA = getDiffAValue(key)
  if (diffA === null) return null
  
  const blankDiff = getBlankDiffValue(key)
  
  switch (key) {
    case 'hco3Phenol':
    case 'hco3Methyl':
    case 'co2Free':
    case 'totalAlkali':
    case 'ca':
      return diffA
    
    case 'cl':
      if (blankDiff === null) return null
      return diffA - blankDiff
    
    case 'so4':
      if (blankDiff === null) return null
      const totalAlkaliDiffA = getDiffAValue('totalAlkali')
      if (totalAlkaliDiffA === null) return null
      return blankDiff + totalAlkaliDiffA - diffA
    
    case 'co2Corr':
      const hco3MethylDiffA = getDiffAValue('hco3Methyl')
      if (hco3MethylDiffA === null) return null
      return diffA - hco3MethylDiffA
    
    default:
      if (blankDiff === null) return null
      return diffA - blankDiff
  }
}

// 获取摩尔含量A的数值（用于其他计算如Mg）
// 通用公式: 20 * 差量VA * 摩尔浓度(mol/L)
function getMolarContentAValue(key) {
  if (key === 'mg') {
    const total = getMolarContentAValue('totalAlkali')
    const ca = getMolarContentAValue('ca')
    return total === null || ca === null ? null : total - ca
  }
  const diffVA = getDiffVAValue(key)
  if (diffVA === null) return null
  const molarConc = formData.value[key + 'Molar']
  if (molarConc == null || molarConc === '') return null
  return 20 * diffVA * molarConc
}

// 差量 V平均 - 支持手动录入（优先）和自动计算
function getDiffVAvg(key) {
  const linkedVal = getWaterAlkalinityDiffVAvgValue(key)
  if (linkedVal !== undefined) {
    return linkedVal === null ? '' : linkedVal.toFixed(4)
  }

  // 所有行先检查手动录入值
  const manualVal = formData.value[key + 'DiffVAvg']
  if (manualVal != null && manualVal !== '') {
    return parseFloat(manualVal).toFixed(4)
  }
  
  // 无手动值时自动计算
  const avgAB = getAvgAB(key)
  if (avgAB === null) return ''
  
  const blankDiff = getBlankDiffValue(key)
  
  switch (key) {
    case 'hco3Phenol':
    case 'hco3Methyl':
    case 'co2Free':
    case 'totalAlkali':
    case 'ca':
    case 'oh':
    case 'co3':
      return avgAB.toFixed(4)

    case 'co2Corr':
      const hco3MethylRawVAvgText = getRawDiffVAvgValue('hco3Methyl')
      if (hco3MethylRawVAvgText === null) return ''
      return (avgAB - hco3MethylRawVAvgText).toFixed(4)
    
    case 'cl':
      if (blankDiff === null) return ''
      return (avgAB - blankDiff).toFixed(4)
    
    case 'so4':
      if (blankDiff === null) return ''
      const totalAlkaliVAvg = getDiffVAvgValue('totalAlkali')
      if (totalAlkaliVAvg === null) return ''
      return (blankDiff + totalAlkaliVAvg - avgAB).toFixed(4)
    
    default:
      return ''
  }
}

// 获取差量A和差量B的平均数
function getAvgAB(key) {
  const diffA = getDiffAValue(key)
  const diffB = getDiffBValue(key)
  if (diffA === null || diffB === null) return null
  return (diffA + diffB) / 2
}

// 获取差量B的数值
function getDiffBValue(key) {
  const initB = formData.value[key + 'InitB']
  const finalB = formData.value[key + 'FinalB']
  if (initB != null && finalB != null) {
    return finalB - initB
  }
  return null
}

// 获取差量V平均的数值（用于其他计算）- 支持手动录入优先
function getDiffVAvgValue(key) {
  const linkedVal = getWaterAlkalinityDiffVAvgValue(key)
  if (linkedVal !== undefined) {
    return linkedVal
  }

  // 所有行先检查手动录入值
  const manualVAvg = formData.value[key + 'DiffVAvg']
  if (manualVAvg != null && manualVAvg !== '') {
    return parseFloat(manualVAvg)
  }
  
  // 无手动值时自动计算
  const avgAB = getAvgAB(key)
  if (avgAB === null) return null
  
  const blankDiff = getBlankDiffValue(key)
  
  switch (key) {
    case 'hco3Phenol':
    case 'hco3Methyl':
    case 'co2Free':
    case 'totalAlkali':
    case 'ca':
    case 'oh':
    case 'co3':
      return avgAB
    
    case 'cl':
      if (blankDiff === null) return null
      return avgAB - blankDiff
    
    case 'so4':
      if (blankDiff === null) return null
      const totalAlkaliVAvg = getDiffVAvgValue('totalAlkali')
      if (totalAlkaliVAvg === null) return null
      return blankDiff + totalAlkaliVAvg - avgAB
    
    case 'co2Corr':
      const hco3MethylRawVAvg = getRawDiffVAvgValue('hco3Methyl')
      if (hco3MethylRawVAvg === null) return null
      return avgAB - hco3MethylRawVAvg
    
    default:
      return null
  }
}

function isWaterAlkalinityLinkedKey(key) {
  return key === 'hco3Phenol' || key === 'hco3Methyl' || key === 'oh' || key === 'co3'
}

function getRawDiffVAvgValue(key) {
  const diffA = getDiffAValue(key)
  const diffB = getDiffBValue(key)
  if (diffA === null || diffB === null) return null
  return (diffA + diffB) / 2
}

function getWaterAlkalinityDiffVAvgValue(key) {
  if (!isWaterAlkalinityLinkedKey(key)) return undefined

  const v1 = getRawDiffVAvgValue('hco3Phenol')
  const v2 = getRawDiffVAvgValue('hco3Methyl')
  if (v2 === null) return null

  if (v1 === null || v1 === 0) {
    return key === 'hco3Methyl' ? v2 : null
  }

  switch (key) {
    case 'hco3Phenol':
      return v1 + v2
    case 'hco3Methyl':
      return v1 < v2 ? v2 - v1 : 0
    case 'oh':
      return v1 > v2 ? v1 - v2 : 0
    case 'co3':
      return v1 > v2 ? 2 * v2 : 2 * v1
    default:
      return undefined
  }
}

// (1/Z)B^Z+ 摩尔含量 mmol/L = 20 * 差量V平均 * 摩尔浓度
function getMolarContent(key) {
  const value = getMolarContentValue(key)
  return value === null ? '' : value.toFixed(4)
}

// 获取摩尔含量的数值（用于其他计算如Mg）
// 通用公式: 20 * 差量V平均 * 摩尔浓度(mol/L)
function getBaseMolarContentValue(key) {
  if (key === 'mg') {
    const total = getBaseMolarContentValue('totalAlkali')
    const ca = getBaseMolarContentValue('ca')
    return total === null || ca === null ? null : total - ca
  }
  if (key === 'nh4') {
    const content = Number(formData.value.nh4Content)
    return Number.isFinite(content) ? content / 18.04 : null
  }
  const diffVAvg = getDiffVAvgValue(key)
  if (diffVAvg === null) return null
  const molarConc = formData.value[key + 'Molar']
  if (molarConc == null || molarConc === '') return null
  return 20 * diffVAvg * molarConc
}

// 稀释倍数作用于最终摩尔含量，后续含量、硬度等派生结果均基于稀释后的摩尔含量计算。
function getMolarContentValue(key) {
  const baseMolarContent = getBaseMolarContentValue(key)
  return baseMolarContent === null ? null : baseMolarContent * getDilutionFactor(key)
}

// 含量 ρ mg/L - 根据项目类型有不同计算公式
function getContentMgL(key) {
  // 获取稀释后的摩尔含量数值
  const molarContent = getMolarContentValue(key)
  
  switch (key) {
    case 'hco3Phenol':  // HCO3-酚酞
    case 'hco3Methyl':  // HCO3-甲基橙
      if (molarContent === null) return ''
      return (61.02 * molarContent).toFixed(4)
    
    case 'co2Free':     // CO2游
      if (molarContent === null) return ''
      return (44 * molarContent).toFixed(4)
    
    case 'cl':          // Cl-
      if (molarContent === null) return ''
      return (35.46 * molarContent).toFixed(4)
    
    case 'ca':          // 1/2Ca2+
      if (molarContent === null) return ''
      return (40.08 * molarContent / 2).toFixed(4)
    
    case 'mg':          // 1/2Mg2+
      // 含量 = (1/Z)BZ+ 摩尔含量 * 24.31 / 2
      if (molarContent === null) return ''
      return (molarContent * 24.31 / 2).toFixed(4)
    
    case 'so4':         // 1/2SO42-
      if (molarContent === null) return ''
      return (96.06 * molarContent / 2).toFixed(4)
    
    case 'co2Corr':     // CO2侵
      if (molarContent === null) return ''
      return (22 * molarContent).toFixed(4)
    
    case 'oh':          // OH-
      if (molarContent === null) return ''
      return (17 * molarContent).toFixed(4)
    
    case 'co3':         // 1/2CO32-
      if (molarContent === null) return ''
      return (30 * molarContent).toFixed(4)
    
    case 'nh4':         // NH4+
      const content = getContentMgLValue('nh4')
      return content === null ? '' : content.toFixed(3)
    
    default:
      return ''
  }
}

// 硬度 ρ(CaCO₃) - 根据项目类型有不同计算公式
function getHardness(key) {
  // 获取稀释后的摩尔含量数值
  const molarContent = getMolarContentValue(key)
  
  switch (key) {
    case 'hco3Phenol':  // HCO3-酚酞
    case 'hco3Methyl':  // HCO3-甲基橙
    case 'totalAlkali': // 1/2总硬
      if (molarContent === null) return ''
      return (molarContent * 50.05).toFixed(4)
    
    default:
      return ''
  }
}

// NH4+含量变化时同步更新吸光度
// 公式：吸光度 = 0.3934 * 含量 - 0.0034 + 空白V₂
function onNh4ContentChange(value) {
  if (value != null) {
    syncNh4AbsorbanceByContent(value)
  }
}

// NH4+吸光度变化时同步更新含量
// 公式：含量 = (吸光度 - 空白V₂ + 0.0034) / 0.3934
function onNh4AbsorbanceChange(value) {
  if (value != null) {
    formData.value.nh4Content = calcNh4ContentByAbsorbance(value)
  }
}

// 实时监听吸光度和空白值变化，自动更新含量
watch(() => [
  formData.value.nh4Absorbance,
  formData.value.nh4BlankInit,
  formData.value.nh4BlankFinal
], ([newVal]) => {
  if (skipNextNh4AbsorbanceWatch) {
    skipNextNh4AbsorbanceWatch = false
    return
  }
  if (newVal != null && !isNaN(newVal)) {
    formData.value.nh4Content = calcNh4ContentByAbsorbance(newVal)
  }
}, { immediate: true })

// 预览成果表
async function handlePreview() {
  const samplingId = getSamplingId()
  if (!samplingId) {
    ElMessage.warning('请先选择取样')
    return
  }
  previewing.value = true
  try {
    const res = await previewWaterCorrosionReport(samplingId)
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
    const res = await getWaterCorrosionReportHeaderConfig(samplingId)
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
        executionStandard: res.data.executionStandard || 'NB_T_35052_2015'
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
    const res = await saveWaterCorrosionReportHeaderConfig({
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
.water-corrosion-container {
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
  }

  :deep(.el-tab-pane) {
    height: 100%;
  }
}

.tab-content {
  padding: 20px;
}

.process-tab-wrapper {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.process-tab-content {
  flex: 1;
  overflow: auto;
  padding: 15px 20px 20px 20px;
}

.info-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 20px;
  border-bottom: 1px solid #ebeef5;
  background: #fff;
  flex-shrink: 0;

  h3 {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .sample-tag {
    margin-right: 10px;
  }
}

.batch-section {
  margin-top: 25px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;

  h4 {
    margin: 0;
    font-size: 15px;
    font-weight: 600;
    color: #303133;
  }
}

.empty-placeholder {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  min-height: 400px;
}

.no-process-data {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 300px;
}

// Handsontable 表格容器样式
.process-data-table {
  height: 100%;

  .hot-table-wrapper {
    width: 100%;
    overflow: auto;
  }
}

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
