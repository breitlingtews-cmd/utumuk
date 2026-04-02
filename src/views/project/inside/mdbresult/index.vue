<template>
  <div class="base-container-out">
    <div class="base-container-in mdb-page">
      <div class="toolbar-panel">
        <div class="toolbar-title">
          <h2>MDB成果数据</h2>
          <p>上传成果文件后，按钻孔快速浏览地层、地下水及试验数据。</p>
        </div>

        <div class="toolbar-actions">
          <div class="toolbar-left">
            <el-button type="primary" :icon="UploadFilled" @click="openUploadDialog">上传MDB成果</el-button>
            <el-select
              v-model="currentResultId"
              class="result-select"
              placeholder="请选择成果文件"
              clearable
              @change="handleResultChange"
            >
              <el-option
                v-for="item in resultList"
                :key="item.id"
                :label="buildResultLabel(item)"
                :value="item.id"
              />
            </el-select>
            <div class="toolbar-chip" v-if="viewerData.boreholeCount">
              <span class="toolbar-chip-label">钻孔</span>
              <strong>{{ viewerData.boreholeCount }}</strong>
              <span>个</span>
            </div>
          </div>

          <div class="toolbar-right">
            <el-input
              v-model="queryParams.keyword"
              class="search-input"
              placeholder="搜索钻孔编号"
              clearable
              :prefix-icon="Search"
              @keyup.enter="handleSearch"
            />
            <el-button @click="handleSearch">搜索</el-button>
            <el-button :icon="Refresh" @click="resetSearch">重置</el-button>
          </div>
        </div>
      </div>

      <div class="content-grid">
        <section class="panel bore-list-panel" v-loading="listLoading">
          <div class="panel-head">
            <div>
              <div class="panel-kicker">钻孔索引</div>
              <div class="panel-title">钻孔列表</div>
            </div>
            <span class="count-text">共 {{ totalNum }} 条</span>
          </div>

          <div
            v-if="boreholeList.length > 0"
            ref="boreListRef"
            class="bore-list"
            @scroll="handleBoreListScroll"
          >
            <div
              v-for="item in boreholeList"
              :key="item.holeCode"
              class="bore-item"
              :class="{ active: item.holeCode === currentBoreholeCode }"
              @click="selectBorehole(item)"
            >
              <div class="bore-item-head">
                <div class="bore-code">{{ item.holeCode }}</div>
                <div class="elevation-badge">孔口 {{ formatValue(item.holeElevation) }}</div>
              </div>

              <div class="bore-coordinates">
                <div class="coord-cell">
                  <span class="coord-label">X</span>
                  <span class="coord-value">{{ formatValue(item.coordinateX) }}</span>
                </div>
                <div class="coord-cell">
                  <span class="coord-label">Y</span>
                  <span class="coord-value">{{ formatValue(item.coordinateY) }}</span>
                </div>
              </div>

              <div class="bore-metrics">
                <span class="metric-pill">深度 {{ formatValue(item.holeDepth) }}</span>
                <span class="metric-pill">地层 {{ item.layerCount || 0 }}</span>
                <span class="metric-pill">地下水 {{ item.waterLevelCount || 0 }}</span>
                <span class="metric-pill">试验 {{ getBoreholeTestCount(item) }}</span>
              </div>
            </div>

            <div class="list-status">
              <span v-if="boreListLoadingMore">加载更多中...</span>
              <span v-else-if="boreListFinished">已加载全部钻孔</span>
              <span v-else>下拉到底部自动加载更多</span>
            </div>
          </div>
          <el-empty v-else description="暂无钻孔数据" />
        </section>

        <section class="panel detail-panel" v-loading="detailLoading">
          <template v-if="currentDetail">
            <div class="panel-head detail-head">
              <div>
                <div class="panel-kicker">成果详情</div>
                <div class="panel-title">{{ currentDetail.holeCode }} 成果明细</div>
              </div>

              <div class="detail-stats">
                <div v-for="item in currentBoreholeStats" :key="item.label" class="stat-card">
                  <span>{{ item.label }}</span>
                  <strong>{{ item.value }}</strong>
                </div>
              </div>
            </div>

            <div class="detail-body">
              <el-tabs v-model="detailTab" class="detail-tabs">
                <el-tab-pane label="钻孔信息" name="info">
                  <div class="info-grid">
                    <div
                      v-for="item in getDescriptionItems(currentDetail.info, boreholeInfoFields)"
                      :key="item.key"
                      class="info-card"
                    >
                      <span class="info-label">{{ item.label }}</span>
                      <span class="info-value">{{ item.value }}</span>
                    </div>
                  </div>
                </el-tab-pane>

                <el-tab-pane label="钻孔地层" name="strata">
                  <div class="table-wrap">
                    <el-table :data="currentDetail.strata || []" stripe height="100%">
                      <el-table-column
                        v-for="col in strataColumns"
                        :key="col.key"
                        :prop="col.key"
                        :label="col.label"
                        min-width="120"
                        :show-overflow-tooltip="overflowTooltipOptions"
                      />
                    </el-table>
                  </div>
                </el-tab-pane>

                <el-tab-pane label="钻孔地下水" name="water">
                  <div class="table-wrap">
                    <el-table :data="currentDetail.waterLevels || []" stripe height="100%">
                      <el-table-column
                        v-for="col in waterColumns"
                        :key="col.key"
                        :prop="col.key"
                        :label="col.label"
                        min-width="120"
                        :show-overflow-tooltip="overflowTooltipOptions"
                      />
                    </el-table>
                  </div>
                </el-tab-pane>

                <el-tab-pane label="土工试验" name="soil">
                  <div class="table-wrap">
                    <el-table :data="currentDetail.soilTests || []" stripe height="100%">
                      <el-table-column
                        v-for="col in soilColumns"
                        :key="col.key"
                        :prop="col.key"
                        :label="col.label"
                        min-width="120"
                        :show-overflow-tooltip="overflowTooltipOptions"
                      />
                    </el-table>
                  </div>
                </el-tab-pane>

                <el-tab-pane label="标贯试验" name="standardPenetration">
                  <div class="table-wrap">
                    <el-table :data="currentDetail.standardPenetrationTests || []" stripe height="100%">
                      <el-table-column
                        v-for="col in standardPenetrationColumns"
                        :key="col.key"
                        :prop="col.key"
                        :label="col.label"
                        min-width="120"
                        :show-overflow-tooltip="overflowTooltipOptions"
                      />
                    </el-table>
                  </div>
                </el-tab-pane>

                <el-tab-pane label="动探试验" name="dynamicPenetration">
                  <div class="table-wrap">
                    <el-table :data="currentDetail.dynamicPenetrationTests || []" stripe height="100%">
                      <el-table-column
                        v-for="col in dynamicPenetrationColumns"
                        :key="col.key"
                        :prop="col.key"
                        :label="col.label"
                        min-width="120"
                        :show-overflow-tooltip="overflowTooltipOptions"
                      />
                    </el-table>
                  </div>
                </el-tab-pane>

                <el-tab-pane label="岩石试验" name="rock">
                  <div class="table-wrap">
                    <el-table :data="currentDetail.rockTests || []" stripe height="100%">
                      <el-table-column
                        v-for="col in rockColumns"
                        :key="col.key"
                        :prop="col.key"
                        :label="col.label"
                        min-width="120"
                        :show-overflow-tooltip="overflowTooltipOptions"
                      />
                    </el-table>
                  </div>
                </el-tab-pane>
              </el-tabs>
            </div>
          </template>

          <el-empty v-else description="请选择左侧钻孔查看成果详情" />
        </section>

        <aside class="panel summary-panel" v-loading="viewerLoading">
          <div class="panel-head">
            <div>
              <div class="panel-kicker">成果总览</div>
              <div class="panel-title">成果概况</div>
            </div>
          </div>

          <div class="overview-stats">
            <div v-for="item in overviewStats" :key="item.label" class="overview-card">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>

          <div class="summary-section">
            <div class="summary-subtitle">文件信息</div>
            <div class="info-list">
              <div
                v-for="item in getDescriptionItems(viewerData.record, recordFields)"
                :key="item.key"
                class="info-row"
              >
                <span class="info-row-label">{{ item.label }}</span>
                <span class="info-row-value">{{ item.value }}</span>
              </div>
            </div>
          </div>

          <div class="summary-section">
            <div class="summary-subtitle">工程基础信息</div>
            <div class="info-list">
              <div
                v-for="item in getDescriptionItems(viewerData.baseInfo, baseInfoFields)"
                :key="item.key"
                class="info-row"
              >
                <span class="info-row-label">{{ item.label }}</span>
                <span class="info-row-value">{{ item.value }}</span>
              </div>
            </div>
          </div>

          <div class="summary-section">
            <div class="summary-subtitle">场地信息</div>
            <div class="info-list">
              <div
                v-for="item in getDescriptionItems(viewerData.siteCondition, siteConditionFields)"
                :key="item.key"
                class="info-row"
              >
                <span class="info-row-label">{{ item.label }}</span>
                <span class="info-row-value">{{ item.value }}</span>
              </div>
            </div>
          </div>

          <div class="summary-section">
            <div class="summary-subtitle">技术建议</div>
            <div class="info-list">
              <div
                v-for="item in getDescriptionItems(viewerData.technicalAdvice, technicalAdviceFields)"
                :key="item.key"
                class="info-row"
              >
                <span class="info-row-label">{{ item.label }}</span>
                <span class="info-row-value">{{ item.value }}</span>
              </div>
            </div>
          </div>

          <div class="summary-section">
            <div class="summary-subtitle">表数据量</div>
            <div class="table-summary">
              <div
                v-for="item in tableSummaryList"
                :key="item.key"
                class="summary-chip"
              >
                <span>{{ item.label }}</span>
                <strong>{{ item.value }}</strong>
              </div>
            </div>
          </div>

          <div class="summary-section">
            <div class="summary-subtitle">场地地层</div>
            <div class="table-wrap summary-table-wrap">
              <el-table :data="viewerData.siteStrata || []" stripe height="100%" size="small">
                <el-table-column prop="stratumCode" label="地层编号" min-width="90" :show-overflow-tooltip="overflowTooltipOptions" />
                <el-table-column prop="rockName" label="岩性名称" min-width="100" :show-overflow-tooltip="overflowTooltipOptions" />
                <el-table-column prop="topDepth" label="顶深度" min-width="80" :show-overflow-tooltip="overflowTooltipOptions" />
                <el-table-column prop="bottomDepth" label="底深度" min-width="80" :show-overflow-tooltip="overflowTooltipOptions" />
                <el-table-column prop="stratumState" label="地层状况" min-width="100" :show-overflow-tooltip="overflowTooltipOptions" />
              </el-table>
            </div>
          </div>
        </aside>
      </div>
    </div>

    <el-dialog v-model="uploadDialogVisible" title="上传MDB成果文件" width="520px" :close-on-click-modal="false">
      <el-form label-width="90px">
        <el-form-item label="成果文件" required>
          <el-upload
            action="#"
            :auto-upload="false"
            :limit="1"
            accept=".mdb"
            :file-list="uploadFileList"
            :on-change="handleUploadChange"
            :on-remove="handleUploadRemove"
          >
            <el-button type="primary">选择MDB文件</el-button>
          </el-upload>
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="uploadRemark" type="textarea" :rows="3" placeholder="可选备注" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="closeUploadDialog">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="submitUpload">确认上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Search, UploadFilled } from '@element-plus/icons-vue'
import useProjectStore from '@/store/modules/project'
import { parseTime } from '@/utils/ruoyi'
import {
  getMdbBoreholeDetail,
  getMdbResultViewer,
  listMdbBoreholes,
  listMdbResults,
  uploadMdbResult
} from '@/api/project/inside/mdbresult'

const projectStore = useProjectStore()
const projectId = computed(() => projectStore.id)

const resultList = ref([])
const currentResultId = ref('')
const totalNum = ref(0)
const boreholeList = ref([])
const boreListRef = ref(null)
const boreListFinished = ref(false)
const boreListLoadingMore = ref(false)
const currentBoreholeCode = ref('')
const currentDetail = ref(null)
const detailTab = ref('info')

const listLoading = ref(false)
const detailLoading = ref(false)
const viewerLoading = ref(false)
const uploading = ref(false)

const viewerData = ref(createEmptyViewerData())

const queryParams = ref({
  pageNum: 1,
  pageSize: 12,
  keyword: ''
})

const uploadDialogVisible = ref(false)
const uploadFileList = ref([])
const uploadRawFile = ref(null)
const uploadRemark = ref('')

const recordFields = [
  { key: 'originalFileName', label: '原始文件' },
  { key: 'createBy', label: '上传人' },
  { key: 'createTime', label: '上传时间' },
  { key: 'boreholeCount', label: '钻孔数量' },
  { key: 'remark', label: '备注' }
]

const baseInfoFields = [
  { key: 'ProjectName', label: '工程名称' },
  { key: 'ProjectAddress', label: '工程地址' },
  { key: 'DataProductDate', label: '成果日期' },
  { key: 'DataProductName', label: '成果编制单位' },
  { key: 'SoftvareName', label: '软件名称' },
  { key: 'Description', label: '说明' }
]

const siteConditionFields = [
  { key: 'DXDW', label: '地下水单位' },
  { key: 'CDLB', label: '场地类别' },
  { key: 'KZSFLD', label: '抗震设防烈度' },
  { key: 'SJDZFZ', label: '设计地震分组' },
  { key: 'AQPG', label: '安全评估' },
  { key: 'BLPJ', label: '不良评价' }
]

const technicalAdviceFields = [
  { key: 'JKZH', label: '基坑支护' },
  { key: 'DXS', label: '地下室' },
  { key: 'JKKW', label: '基坑开挖' },
  { key: 'SGJC', label: '施工监测' }
]

const boreholeInfoFields = [
  { key: 'holeCode', label: '钻孔编号' },
  { key: 'holeElevation', label: '孔口高程(m)' },
  { key: 'holeDepth', label: '钻孔深度(m)' },
  { key: 'coordinateX', label: '坐标X' },
  { key: 'coordinateY', label: '坐标Y' },
  { key: 'layerCount', label: '地层数量' },
  { key: 'import_time', label: '导入时间' }
]

const strataColumns = [
  { key: 'stratumCode', label: '地层编号' },
  { key: 'depth', label: '层底深度' },
  { key: 'rockName', label: '岩性名称' },
  { key: 'color', label: '颜色' },
  { key: 'topDepth', label: '顶深度' },
  { key: 'bottomDepth', label: '底深度' },
  { key: 'stratumState', label: '地层状况' },
  { key: 'wetState', label: '湿度' },
  { key: 'compactness', label: '密实度' },
  { key: 'weatheringDegree', label: '风化程度' },
  { key: 'stratumDescription', label: '地层描述' },
  { key: 'layerNumber', label: '分组编号' },
  { key: 'isUnified', label: '是否统计层' },
  { key: 'unifiedStratumCode', label: '统计层编号' },
  { key: 'import_time', label: '导入时间' }
]

const waterColumns = [
  { key: 'KCSJ', label: '稳定水位测试日期' },
  { key: 'SWMS', label: '稳定水位(m)' },
  { key: 'DXSLX', label: '地下水类型' },
  { key: 'SWCH', label: '地下水位层号' },
  { key: 'import_time', label: '导入时间' }
]

const soilColumns = [
  { key: 'sampleCode', label: '取样编号' },
  { key: 'sampleDepthUp', label: '取样顶深(m)' },
  { key: 'sampleDepthDown', label: '取样底深(m)' },
  { key: 'massDensity', label: '质量密度' },
  { key: 'saturationUnitWeight', label: '饱和重度' },
  { key: 'naturalPorosity', label: '天然孔隙比' },
  { key: 'moistureContent', label: '含水率' },
  { key: 'plasticLimit', label: '塑限' },
  { key: 'liquidLimit', label: '液限' },
  { key: 'plasticityIndex', label: '塑性指数' },
  { key: 'liquidIndex', label: '液性指数' },
  { key: 'saltContent', label: '含盐量' },
  { key: 'verticalPermeability', label: '竖向渗透系数' },
  { key: 'horizontalPermeability', label: '水平渗透系数' },
  { key: 'unconfinedCompressiveStrengthInSitu', label: '无侧限抗压强度-原状' },
  { key: 'ucrStrength', label: '无侧限抗压强度-重塑' },
  { key: 'sensitivity', label: '灵敏度' },
  { key: 'resilienceModulus', label: '回弹模量' },
  { key: 'waterRatio', label: '含水比' },
  { key: 'saturation', label: '饱和度' },
  { key: 'dynamicPoissonRatio', label: '动泊松比' },
  { key: 'import_time', label: '导入时间' }
]

const standardPenetrationColumns = [
  { key: 'testPointDepthDown', label: '试验点深度(m)' },
  { key: 'standardPenetrationBlows', label: '标贯击数' },
  { key: 'standardPenetrationBlowsCorrected', label: '标贯修正击数' },
  { key: 'import_time', label: '导入时间' }
]

const dynamicPenetrationColumns = [
  { key: 'testPointDepthDown', label: '试验点深度(m)' },
  { key: 'lightDynamicPenetrationBlows', label: '轻型动探击数' },
  { key: 'heavyDynamicPenetrationBlows', label: '重型动探击数' },
  { key: 'heavyDynamicPenetrationBlowsCorrected', label: '重型动探修正击数' },
  { key: 'superHeavyDynamicPenetrationBlows', label: '超重型动探击数' },
  { key: 'superHeavyDynamicPenetrationBlowsCorrected', label: '超重型动探修正击数' },
  { key: 'import_time', label: '导入时间' }
]

const rockColumns = [
  { key: 'sampleCode', label: '取样编号' },
  { key: 'sampleDepthUp', label: '取样顶深(m)' },
  { key: 'sampleDepthDown', label: '取样底深(m)' },
  { key: 'naturalDensity', label: '天然密度' },
  { key: 'shearStrengthCohesion', label: '抗剪强度(直剪)-黏聚力' },
  { key: 'shearStrengthInternalFrictionAngle', label: '抗剪强度(直剪)-内摩擦角' },
  { key: 'soundWaveLongitudinalVelocity', label: '声波波速-纵波波速' },
  { key: 'shearWaveVelocity', label: '声波波速-横波波速' },
  { key: 'moistureContent', label: '含水率' },
  { key: 'tensileStrength', label: '抗拉强度' },
  { key: 'naturalUniaxialCompressiveStrength', label: '天然单轴抗压强度' },
  { key: 'saturationUniaxialCompressiveStrength', label: '饱和单轴抗压强度' },
  { key: 'softeningCoefficient', label: '软化系数' },
  { key: 'waterAbsorptionRate', label: '吸水率' },
  { key: 'saturationWaterAbsorption', label: '饱和吸水率' },
  { key: 'elasticModulus', label: '弹性模量' },
  { key: 'resistanceIndex', label: '膨胀性试验-耐崩解指数' },
  { key: 'import_time', label: '导入时间' }
]

const tableSummaryLabelMap = {
  KC_BaseInfo: '基础信息',
  KC_CHANGDI: '场地信息',
  KC_CHANGDI_ZB: '场地坐标',
  KC_CHANGDI_DICENG: '场地地层',
  KC_CHANGDI_DIXIASHUI: '场地地下水',
  KC_DIJIFANGAN: '地基方案',
  KC_JIEGOUSJTJ: '结构条件',
  KC_JISHUJIANYI: '技术建议',
  KC_POUMIAN: '剖面',
  KC_TUGONGSHIYAN: '土工试验',
  KC_YANSHISHIYAN: '岩石试验',
  KC_ZUANKONG: '钻孔',
  KC_ZUANKONG_DICENG: '钻孔地层',
  KC_ZUANKONG_DIXIASHUI: '钻孔地下水',
  KC_DbVersion: '版本信息'
}

const tableSummaryList = computed(() => {
  const tableSummary = viewerData.value.tableSummary || {}
  return Object.keys(tableSummary).map((key) => ({
    key,
    label: tableSummaryLabelMap[key] || key,
    value: tableSummary[key]
  }))
})

const currentBoreholeStats = computed(() => {
  if (!currentDetail.value) {
    return []
  }
  return [
    { label: '孔口高程', value: formatValue(currentDetail.value.holeElevation) },
    { label: '钻孔深度', value: formatValue(currentDetail.value.holeDepth) },
    { label: '地层', value: currentDetail.value.layerCount || 0 },
    { label: '水位', value: (currentDetail.value.waterLevels || []).length },
    { label: '土工', value: (currentDetail.value.soilTests || []).length },
    { label: '标贯', value: (currentDetail.value.standardPenetrationTests || []).length },
    { label: '动探', value: (currentDetail.value.dynamicPenetrationTests || []).length },
    { label: '岩石', value: (currentDetail.value.rockTests || []).length }
  ]
})

const overviewStats = computed(() => ([
  { label: '钻孔总数', value: viewerData.value.boreholeCount || 0 },
  { label: '数据表数', value: tableSummaryList.value.length || 0 },
  { label: '当前钻孔', value: currentDetail.value?.holeCode || currentBoreholeCode.value || '-' }
]))

const overflowTooltipOptions = {
  effect: 'dark',
  placement: 'top',
  offset: 10,
  teleported: true,
  popperClass: 'mdb-overflow-tooltip',
  popperOptions: {
    strategy: 'fixed',
    modifiers: [
      {
        name: 'flip',
        options: {
          fallbackPlacements: ['top', 'bottom', 'right']
        }
      },
      {
        name: 'preventOverflow',
        options: {
          boundary: 'viewport',
          padding: 12
        }
      }
    ]
  }
}

watch(projectId, (val) => {
  if (val) {
    resetPage()
    loadResultList()
    return
  }
  resetPage()
}, { immediate: true })

function resetPage() {
  resetBoreholeQuery()
  currentResultId.value = ''
  currentBoreholeCode.value = ''
  currentDetail.value = null
  totalNum.value = 0
  viewerData.value = createEmptyViewerData()
}

async function loadResultList(selectId) {
  if (!projectId.value) {
    return
  }
  const res = await listMdbResults({ projectId: projectId.value, pageNum: 1, pageSize: 999 })
  resultList.value = res.rows || []
  const targetId = selectId || currentResultId.value || (resultList.value[0] && resultList.value[0].id)
  if (targetId) {
    currentResultId.value = targetId
    await loadCurrentResult()
  } else {
    resetPage()
  }
}

async function handleResultChange() {
  if (!currentResultId.value) {
    resetPage()
    return
  }
  resetBoreholeQuery()
  currentBoreholeCode.value = ''
  currentDetail.value = null
  await loadCurrentResult()
}

async function loadCurrentResult() {
  if (!currentResultId.value) {
    return
  }
  await Promise.all([loadViewer(), loadBoreholes()])
}

async function loadViewer() {
  if (!currentResultId.value) {
    return
  }
  viewerLoading.value = true
  try {
    const res = await getMdbResultViewer(currentResultId.value)
    viewerData.value = res.data || createEmptyViewerData()
  } finally {
    viewerLoading.value = false
  }
}

async function loadBoreholes() {
  if (!currentResultId.value) {
    return
  }
  const isAppend = queryParams.value.pageNum > 1
  if (isAppend && (boreListLoadingMore.value || boreListFinished.value)) {
    return
  }

  if (isAppend) {
    boreListLoadingMore.value = true
  } else {
    listLoading.value = true
  }

  try {
    const res = await listMdbBoreholes(currentResultId.value, queryParams.value)
    const rows = res.rows || []
    totalNum.value = res.total || 0
    boreholeList.value = isAppend ? [...boreholeList.value, ...rows] : rows
    boreListFinished.value = boreholeList.value.length >= totalNum.value || rows.length < queryParams.value.pageSize

    const hasCurrent = boreholeList.value.some(item => item.holeCode === currentBoreholeCode.value)
    if (!hasCurrent && boreholeList.value.length > 0) {
      await selectBorehole(boreholeList.value[0])
    } else if (boreholeList.value.length === 0) {
      currentBoreholeCode.value = ''
      currentDetail.value = null
    }

    await ensureBoreListFilled()
  } finally {
    if (isAppend) {
      boreListLoadingMore.value = false
    } else {
      listLoading.value = false
    }
  }
}

async function selectBorehole(item) {
  if (!item || !item.holeCode) {
    return
  }
  currentBoreholeCode.value = item.holeCode
  detailLoading.value = true
  try {
    const res = await getMdbBoreholeDetail(currentResultId.value, item.holeCode)
    currentDetail.value = res.data
    detailTab.value = 'info'
  } finally {
    detailLoading.value = false
  }
}

function handleSearch() {
  resetBoreholeQuery()
  loadBoreholes()
}

function resetSearch() {
  queryParams.value.keyword = ''
  resetBoreholeQuery()
  loadBoreholes()
}

function openUploadDialog() {
  if (!projectId.value) {
    ElMessage.warning('请先选择项目')
    return
  }
  uploadDialogVisible.value = true
}

function closeUploadDialog() {
  uploadDialogVisible.value = false
  uploadFileList.value = []
  uploadRawFile.value = null
  uploadRemark.value = ''
}

function handleUploadChange(file, fileList) {
  const lowerName = (file.name || '').toLowerCase()
  if (!lowerName.endsWith('.mdb')) {
    ElMessage.error('仅支持上传 .mdb 文件')
    uploadFileList.value = []
    uploadRawFile.value = null
    return
  }
  uploadFileList.value = fileList.slice(-1)
  uploadRawFile.value = file.raw
}

function handleUploadRemove() {
  uploadFileList.value = []
  uploadRawFile.value = null
}

async function submitUpload() {
  if (!uploadRawFile.value) {
    ElMessage.warning('请先选择 MDB 文件')
    return
  }
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('projectId', projectId.value)
    formData.append('file', uploadRawFile.value)
    formData.append('remark', uploadRemark.value || '')
    const res = await uploadMdbResult(formData)
    ElMessage.success(res.msg || '上传成功')
    closeUploadDialog()
    queryParams.value.pageNum = 1
    await loadResultList(res.data && res.data.id)
  } finally {
    uploading.value = false
  }
}

function buildResultLabel(item) {
  const timeText = item.createTime ? parseTime(item.createTime, '{y}-{m}-{d} {h}:{i}') : ''
  return `${item.originalFileName}${timeText ? ` (${timeText})` : ''}`
}

function formatValue(value) {
  if (value === null || value === undefined || value === '') {
    return '-'
  }
  return value
}

function getDescriptionItems(source, fields) {
  return fields.map((field) => ({
    key: field.key,
    label: field.label,
    value: formatValue(source ? source[field.key] : null)
  }))
}

function getBoreholeTestCount(item) {
  if (!item) {
    return 0
  }
  return (item.soilTestCount || 0)
    + (item.standardPenetrationCount || 0)
    + (item.dynamicPenetrationCount || 0)
    + (item.rockTestCount || 0)
}

function resetBoreholeQuery() {
  queryParams.value.pageNum = 1
  boreholeList.value = []
  boreListFinished.value = false
  boreListLoadingMore.value = false
}

async function handleBoreListScroll(event) {
  const target = event.target
  if (!target || boreListFinished.value || boreListLoadingMore.value || listLoading.value) {
    return
  }

  if (target.scrollTop + target.clientHeight >= target.scrollHeight - 48) {
    queryParams.value.pageNum += 1
    await loadBoreholes()
  }
}

async function ensureBoreListFilled() {
  await nextTick()
  const target = boreListRef.value
  if (!target || boreListFinished.value || boreListLoadingMore.value) {
    return
  }

  if (target.scrollHeight <= target.clientHeight + 24 && boreholeList.value.length < totalNum.value) {
    queryParams.value.pageNum += 1
    await loadBoreholes()
  }
}

function createEmptyViewerData() {
  return {
    record: {},
    baseInfo: {},
    siteCondition: {},
    structureCondition: {},
    foundationPlan: {},
    technicalAdvice: {},
    siteGroundWater: {},
    siteStrata: [],
    tableSummary: {},
    boreholeCount: 0
  }
}
</script>

<style scoped lang="scss">
.mdb-page {
  padding: 18px;
  gap: 18px;
  background:
    radial-gradient(circle at top left, rgba(255, 153, 51, 0.10), transparent 24%),
    linear-gradient(180deg, #fffdf9 0%, #f6f8fc 100%);
}

.toolbar-panel {
  padding: 22px 24px 18px;
  border: 1px solid rgba(255, 143, 51, 0.12);
  border-radius: 24px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.98), rgba(255, 248, 241, 0.98));
  box-shadow: 0 14px 34px rgba(20, 33, 61, 0.08);
}

.toolbar-title h2 {
  margin: 6px 0 4px;
  font-size: 28px;
  line-height: 1.2;
  color: #24324a;
}

.toolbar-title p {
  margin: 0;
  color: #7a8599;
  font-size: 13px;
}

.toolbar-kicker {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(255, 143, 51, 0.12);
  color: #e97c13;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.toolbar-actions {
  margin-top: 18px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.toolbar-left,
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.result-select {
  width: 420px;
  max-width: 100%;
}

.search-input {
  width: 240px;
}

.toolbar-chip {
  display: inline-flex;
  align-items: baseline;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 14px;
  background: linear-gradient(135deg, #eef9eb, #f8fff5);
  color: #58a119;
  border: 1px solid rgba(88, 161, 25, 0.14);
}

.toolbar-chip-label {
  font-size: 12px;
}

.toolbar-chip strong {
  font-size: 18px;
  line-height: 1;
}

.content-grid {
  flex: 1;
  min-height: 0;
  display: grid;
  grid-template-columns: 286px minmax(0, 1fr) 360px;
  gap: 18px;
}

.panel {
  min-height: 0;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid rgba(220, 227, 239, 0.9);
  box-shadow: 0 16px 36px rgba(26, 39, 68, 0.08);
  backdrop-filter: blur(4px);
}

.panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.panel-kicker {
  margin-bottom: 4px;
  color: #9ca7b8;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.panel-title {
  color: #24324a;
  font-size: 17px;
  font-weight: 700;
  line-height: 1.1;
}

.count-text {
  color: #8a93a3;
  font-size: 11px;
  white-space: nowrap;
}

.bore-list-panel {
  padding: 16px 12px 12px;
  display: flex;
  flex-direction: column;
}

.bore-list {
  flex: 1;
  min-height: 0;
  padding-right: 4px;
  overflow: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.bore-list::-webkit-scrollbar {
  display: none;
}

.bore-item {
  margin-bottom: 10px;
  padding: 12px;
  border-radius: 16px;
  border: 1px solid #e7ebf3;
  background: linear-gradient(180deg, #ffffff 0%, #fbfcff 100%);
  cursor: pointer;
  transition: all 0.2s ease;
}

.bore-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 18px rgba(29, 42, 68, 0.06);
}

.bore-item.active {
  border-color: rgba(255, 143, 51, 0.65);
  box-shadow: 0 12px 20px rgba(255, 143, 51, 0.12);
  background: linear-gradient(180deg, #fffaf4 0%, #ffffff 100%);
}

.bore-item-head,
.bore-coordinates {
  display: flex;
  justify-content: space-between;
  gap: 8px;
}

.bore-code {
  color: #22324c;
  font-size: 16px;
  font-weight: 700;
}

.elevation-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 8px;
  border-radius: 10px;
  background: rgba(255, 143, 51, 0.12);
  color: #ee8b1e;
  font-size: 11px;
  white-space: nowrap;
}

.bore-coordinates {
  margin-top: 10px;
}

.coord-cell {
  flex: 1;
  min-width: 0;
  padding: 8px 10px;
  border-radius: 12px;
  background: #f6f8fc;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.coord-label {
  color: #98a2b3;
  font-size: 10px;
  text-transform: uppercase;
}

.coord-value {
  color: #344054;
  font-size: 12px;
  font-weight: 600;
}

.bore-metrics {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.metric-pill {
  display: inline-flex;
  align-items: center;
  padding: 3px 8px;
  border-radius: 999px;
  background: #f4f6fb;
  color: #5c6678;
  font-size: 11px;
}

.list-status {
  padding: 8px 0 2px;
  text-align: center;
  color: #9aa3b2;
  font-size: 11px;
}

.detail-panel {
  padding: 22px 18px 16px;
  display: flex;
  flex-direction: column;
}

.detail-head {
  padding-bottom: 16px;
  border-bottom: 1px solid #edf1f7;
}

.detail-stats {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.stat-card {
  min-width: 88px;
  padding: 10px 12px;
  border-radius: 16px;
  background: linear-gradient(180deg, #f7f9fd, #eef3fa);
  text-align: center;
}

.stat-card span {
  display: block;
  margin-bottom: 4px;
  color: #8a93a3;
  font-size: 11px;
}

.stat-card strong {
  color: #25324b;
  font-size: 16px;
}

.detail-body {
  flex: 1;
  min-height: 0;
  margin-top: 10px;
}

.detail-tabs {
  height: 100%;
}

.detail-tabs :deep(.el-tabs__nav-wrap::after) {
  background-color: #edf1f7;
}

.detail-tabs :deep(.el-tabs__item) {
  padding: 0 18px;
  font-size: 14px;
}

.detail-tabs :deep(.el-tabs__content) {
  height: calc(100% - 56px);
  overflow: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.detail-tabs :deep(.el-tab-pane) {
  height: 100%;
}

.detail-tabs :deep(.el-tabs__content::-webkit-scrollbar) {
  display: none;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.info-card {
  min-height: 88px;
  padding: 16px;
  border-radius: 18px;
  background: linear-gradient(180deg, #fbfcff 0%, #f4f7fc 100%);
  border: 1px solid #edf1f7;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 8px;
}

.info-label {
  color: #98a2b3;
  font-size: 12px;
}

.info-value {
  color: #1f2c44;
  font-size: 18px;
  font-weight: 600;
  word-break: break-word;
}

.table-wrap {
  height: 100%;
  min-height: 320px;
  overflow: hidden;
  border-radius: 16px;
  border: 1px solid #edf1f7;
}

.table-wrap :deep(.el-scrollbar__wrap) {
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.table-wrap :deep(.el-scrollbar__wrap::-webkit-scrollbar) {
  display: none;
}

.detail-panel :deep(.el-table),
.summary-panel :deep(.el-table) {
  --el-table-header-bg-color: #f8fafc;
  --el-table-row-hover-bg-color: #fff7ef;
}

.detail-panel :deep(.el-table th),
.summary-panel :deep(.el-table th) {
  color: #667085;
  font-weight: 700;
}

.summary-panel {
  padding: 20px 16px 16px;
  overflow: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.summary-panel::-webkit-scrollbar {
  display: none;
}

.overview-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin-bottom: 16px;
}

.overview-card {
  padding: 14px 12px;
  border-radius: 18px;
  background: linear-gradient(135deg, #fff8f0 0%, #fff 100%);
  border: 1px solid rgba(255, 143, 51, 0.14);
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.overview-card span {
  color: #8a93a3;
  font-size: 12px;
}

.overview-card strong {
  color: #24324a;
  font-size: 18px;
  word-break: break-word;
}

.summary-section {
  margin-bottom: 16px;
  padding: 16px;
  border-radius: 18px;
  background: #fbfcfe;
  border: 1px solid #edf1f7;
}

.summary-subtitle {
  margin-bottom: 12px;
  color: #24324a;
  font-size: 15px;
  font-weight: 700;
}

.info-list {
  display: flex;
  flex-direction: column;
}

.info-row {
  display: grid;
  grid-template-columns: 92px minmax(0, 1fr);
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid #edf1f7;
}

.info-row:last-child {
  border-bottom: 0;
  padding-bottom: 0;
}

.info-row:first-child {
  padding-top: 0;
}

.info-row-label {
  color: #8a93a3;
  font-size: 12px;
}

.info-row-value {
  color: #344054;
  font-size: 13px;
  font-weight: 600;
  word-break: break-word;
}

.table-summary {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.summary-chip {
  min-width: 96px;
  padding: 10px 12px;
  border-radius: 14px;
  background: #f4f7fb;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.summary-chip span {
  color: #8a93a3;
  font-size: 11px;
}

.summary-chip strong {
  color: #24324a;
  font-size: 15px;
}

.summary-table-wrap {
  min-height: 240px;
  height: 260px;
}

@media (max-width: 1600px) {
  .content-grid {
    grid-template-columns: 270px minmax(0, 1fr) 320px;
  }

  .result-select {
    width: 340px;
  }
}

@media (max-width: 1320px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .bore-list-panel,
  .detail-panel,
  .summary-panel {
    min-height: 420px;
  }

  .overview-stats {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .mdb-page {
    padding: 12px;
  }

  .toolbar-panel,
  .bore-list-panel,
  .detail-panel,
  .summary-panel {
    border-radius: 18px;
  }

  .toolbar-actions,
  .toolbar-left,
  .toolbar-right {
    align-items: stretch;
  }

  .result-select,
  .search-input {
    width: 100%;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .overview-stats {
    grid-template-columns: 1fr;
  }

  .detail-stats {
    justify-content: flex-start;
  }

  .panel-title {
    font-size: 22px;
  }
}

:global(.mdb-overflow-tooltip) {
  max-width: 420px;
  padding: 10px 12px;
  border-radius: 10px;
  line-height: 1.6;
  word-break: break-word;
  white-space: normal;
  z-index: 3000;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.18);
}
</style>
