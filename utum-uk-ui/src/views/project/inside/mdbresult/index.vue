<template>
  <div class="base-container-out">
    <div class="base-container-in mdb-page">
      <div class="toolbar-panel">
        <div class="toolbar-title">
          <h2>成果数据</h2>
          <p>按勘察报告辅助软件钻孔数据页面的逻辑浏览同步成果，表格字段以理正同步原始表为准。</p>
        </div>

        <div class="toolbar-actions">
          <div class="batch-actions">
            <el-select
              v-model="currentResultId"
              class="result-select"
              placeholder="请选择同步批次"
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
            <el-button
              v-hasPermi="['inside:mdbresult:remove']"
              type="danger"
              plain
              :icon="Delete"
              :loading="deleteLoading"
              :disabled="!currentResultId || deleteLoading"
              @click="deleteCurrentResult"
            >
              删除批次
            </el-button>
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

      <div class="drilling-layout">
        <section class="left-panel panel" v-loading="listLoading">
          <div class="panel-title-row">
            <div class="panel-title">数据浏览</div>
            <div class="panel-actions">
              <el-button link size="small" @click="expandAll">展开</el-button>
              <el-button link size="small" @click="collapseAll">收起</el-button>
              <el-button link size="small" :icon="Refresh" @click="reloadCurrentView" />
            </div>
          </div>

          <el-scrollbar class="tree-scroll">
            <el-menu
              :default-openeds="openedGroups"
              :default-active="activeMenu"
              class="data-menu"
              :unique-opened="false"
            >
              <el-sub-menu index="standard-layers">
                <template #title>
                  <span>标准地层</span>
                </template>
                <el-menu-item index="standard-layers-table" @click="selectStandardLayers">
                  场地地层
                </el-menu-item>
              </el-sub-menu>

              <el-sub-menu index="exploration-points">
                <template #title>
                  <span>勘探点</span>
                </template>
                <el-sub-menu index="drilling-holes">
                  <template #title>
                    <span>钻孔 ({{ totalNum }})</span>
                  </template>
                  <el-menu-item
                    v-for="hole in boreholeList"
                    :key="hole.holeCode"
                    :index="`hole-${hole.holeCode}`"
                    @click="selectBorehole(hole)"
                  >
                    <div class="hole-menu-item">
                      <span>{{ displayHoleCode(hole) }}</span>
                      <small v-if="hole.holeDepth">孔深 {{ formatValue(hole.holeDepth) }} m</small>
                    </div>
                  </el-menu-item>
                  <el-menu-item v-if="!listLoading && !boreholeList.length" index="empty-holes" disabled>
                    暂无钻孔数据
                  </el-menu-item>
                  <el-menu-item v-if="!boreListFinished && boreholeList.length" index="load-more" @click="loadMoreHoles">
                    加载更多
                  </el-menu-item>
                </el-sub-menu>
                <el-sub-menu index="static-penetration">
                  <template #title>
                    <span>静力触探</span>
                  </template>
                  <el-menu-item index="empty-static" disabled>暂无同步数据</el-menu-item>
                </el-sub-menu>
              </el-sub-menu>
            </el-menu>
          </el-scrollbar>
        </section>

        <section class="right-panel panel" v-loading="tableLoading">
          <div class="right-toolbar">
            <div>
              <div class="right-title">{{ rightTitle }}</div>
              <div class="right-subtitle">{{ rightSubtitle }}</div>
            </div>
          </div>

          <template v-if="selectedView === 'standard-layers' && currentResultIsLatest">
            <div class="table-area">
              <ResultTable
                :columns="standardLayerColumns"
                :rows="standardLayerData"
                empty-text="暂无标准地层数据"
              />
              <pagination
                v-show="standardLayerQuery.total > 0"
                class="table-pagination"
                :total="standardLayerQuery.total"
                v-model:page="standardLayerQuery.pageNum"
                v-model:limit="standardLayerQuery.pageSize"
                :page-sizes="[20, 50, 100, 200, 500]"
                :auto-scroll="false"
                @pagination="loadStandardLayers"
              />
            </div>
          </template>

          <template v-else-if="selectedView === 'hole' && selectedHole && currentResultIsLatest">
            <div class="hole-summary">
              <div class="summary-item">
                <span>孔口高程</span>
                <strong>{{ formatMetric(selectedHole.holeElevation) }} m</strong>
              </div>
              <div class="summary-item">
                <span>钻孔深度</span>
                <strong>{{ formatMetric(selectedHole.holeDepth) }} m</strong>
              </div>
              <div class="summary-item">
                <span>坐标</span>
                <strong>{{ displayCoordinatePair(selectedHole) }}</strong>
              </div>
            </div>

            <el-tabs v-model="mainTab" class="main-tabs" @tab-change="handleCurrentTableChange">
              <el-tab-pane label="基本数据" name="basic">
                <div class="sub-tab-row">
                  <el-radio-group v-model="basicSubTab" size="small" @change="handleCurrentTableChange">
                    <el-radio-button label="stratum">地层</el-radio-button>
                    <el-radio-button label="coreRecovery">岩芯采取率、RQD</el-radio-button>
                    <el-radio-button label="groundwater">地下水位</el-radio-button>
                  </el-radio-group>
                </div>
                <div class="table-area">
                  <ResultTable :columns="currentColumns" :rows="currentRows" :empty-text="`暂无${currentTableTitle}数据`" />
                </div>
              </el-tab-pane>

              <el-tab-pane label="室内试验" name="indoor">
                <div class="sub-tab-row stacked">
                  <el-radio-group v-model="indoorGroupTab" size="small" @change="handleIndoorGroupChange">
                    <el-radio-button label="soil">土工</el-radio-button>
                    <el-radio-button label="rock">岩石</el-radio-button>
                    <el-radio-button label="chemistry">化学分析</el-radio-button>
                  </el-radio-group>
                  <el-radio-group v-model="indoorTestTab" size="small" @change="handleCurrentTableChange">
                    <el-radio-button
                      v-for="item in currentIndoorTests"
                      :key="item.value"
                      :label="item.value"
                    >
                      {{ item.title }}
                    </el-radio-button>
                  </el-radio-group>
                </div>
                <div class="table-area">
                  <ResultTable :columns="currentColumns" :rows="currentRows" :empty-text="`暂无${currentTableTitle}数据`" />
                </div>
              </el-tab-pane>

              <el-tab-pane label="原位测试" name="field">
                <div class="sub-tab-row">
                  <el-radio-group v-model="fieldSubTab" size="small" @change="handleCurrentTableChange">
                    <el-radio-button label="biaoguan">标贯</el-radio-button>
                    <el-radio-button label="dongtan">动探</el-radio-button>
                  </el-radio-group>
                </div>
                <div class="table-area">
                  <ResultTable :columns="currentColumns" :rows="currentRows" :empty-text="`暂无${currentTableTitle}数据`" />
                </div>
              </el-tab-pane>
            </el-tabs>
            <pagination
              v-show="currentTableQuery.total > 0"
              class="table-pagination table-pagination--hole"
              :total="currentTableQuery.total"
              v-model:page="currentTableQuery.pageNum"
              v-model:limit="currentTableQuery.pageSize"
              :page-sizes="[20, 50, 100, 200, 500]"
              :auto-scroll="false"
              @pagination="loadCurrentTable"
            />
          </template>

          <el-empty v-else :description="emptyDescription" />
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, defineComponent, h, nextTick, ref, watch } from 'vue'
import { Delete, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, ElTable, ElTableColumn } from 'element-plus'
import useProjectStore from '@/store/modules/project'
import { parseTime } from '@/utils/ruoyi'
import {
  delMdbResultSync,
  getMdbBoreholeTable,
  getMdbStandardLayers,
  listMdbBoreholes,
  listMdbResults
} from '@/api/project/inside/mdbresult'

const ResultTable = defineComponent({
  name: 'ResultTable',
  props: {
    columns: { type: Array, default: () => [] },
    rows: { type: Array, default: () => [] },
    emptyText: { type: String, default: '暂无数据' }
  },
  setup(props) {
    return () => {
      if (!props.rows.length) {
        return h('div', { class: 'empty-table' }, props.emptyText)
      }
      return h('div', { class: 'table-scroll' }, [
        h(ElTable, { data: props.rows, stripe: true, height: '100%', border: true }, () =>
          props.columns.map((col) =>
            h(ElTableColumn, {
              key: col.key,
              prop: col.key,
              label: col.title || col.key,
              minWidth: normalizeColumnWidth(col),
              showOverflowTooltip: overflowTooltipOptions
            })
          )
        )
      ])
    }
  }
})

const RESULT_BATCH_PAGE_SIZE = 200

const projectStore = useProjectStore()
const projectId = computed(() => projectStore.id)

const resultList = ref([])
const currentResultId = ref('')
const totalNum = ref(0)
const boreholeList = ref([])
const boreListFinished = ref(false)
const selectedView = ref('standard-layers')
const selectedHole = ref(null)
const openedGroups = ref(['standard-layers', 'exploration-points', 'drilling-holes'])

const listLoading = ref(false)
const tableLoading = ref(false)
const deleteLoading = ref(false)

const queryParams = ref({
  pageNum: 1,
  pageSize: 80,
  keyword: ''
})

const mainTab = ref('basic')
const basicSubTab = ref('stratum')
const indoorGroupTab = ref('soil')
const indoorTestTab = ref('soil-routine')
const fieldSubTab = ref('biaoguan')

const standardLayerColumns = ref([])
const standardLayerData = ref([])
const currentColumns = ref([])
const currentRows = ref([])
const standardLayerQuery = ref({
  pageNum: 1,
  pageSize: 50,
  total: 0,
  loaded: false
})
const currentTableQuery = ref({
  pageNum: 1,
  pageSize: 50,
  total: 0
})

const indoorTestGroups = {
  soil: [
    { title: '常规', value: 'soil-routine' },
    { title: '颗分', value: 'soil-grain' },
    { title: '颗分明细', value: 'soil-grain-items' },
    { title: '直剪', value: 'soil-direct-shear' },
    { title: '直剪明细', value: 'soil-direct-shear-items' },
    { title: '固结', value: 'soil-consolidation' },
    { title: '固结明细', value: 'soil-consolidation-items' },
    { title: '水平固结', value: 'soil-consolidation-horizontal' },
    { title: '三轴', value: 'soil-triaxial' },
    { title: '三轴明细', value: 'soil-triaxial-items' },
    { title: '湿陷', value: 'soil-collapsible' },
    { title: '膨胀土', value: 'soil-expansive' },
    { title: '膨胀性', value: 'soil-expansibility' },
    { title: '动土', value: 'soil-dynamic' },
    { title: '动土层', value: 'soil-dynamic-layer' }
  ],
  rock: [{ title: '岩石试验', value: 'rock' }],
  chemistry: [
    { title: '水质简分析', value: 'chem-water-simple' },
    { title: '易溶盐分析报告', value: 'chem-soil-salt' }
  ]
}

const activeMenu = computed(() => {
  if (selectedView.value === 'standard-layers') return 'standard-layers-table'
  if (selectedHole.value?.holeCode) return `hole-${selectedHole.value.holeCode}`
  return ''
})

const currentIndoorTests = computed(() => indoorTestGroups[indoorGroupTab.value] || indoorTestGroups.soil)

const rightTitle = computed(() => {
  if (selectedView.value === 'standard-layers') return '标准地层'
  if (selectedHole.value) return displayHoleCode(selectedHole.value)
  return '数据浏览'
})

const rightSubtitle = computed(() => {
  if (selectedView.value === 'standard-layers') {
    return `${buildPageRangeText(standardLayerQuery.value, standardLayerData.value.length)} 条场地地层`
  }
  if (selectedHole.value) {
    return `${displayHoleCode(selectedHole.value)} · ${buildPageRangeText(currentTableQuery.value, currentRows.value.length)} 条${currentTableTitle.value}`
  }
  return `已同步 ${totalNum.value || 0} 个钻孔`
})

const currentTableTitle = computed(() => {
  if (mainTab.value === 'basic') {
    return { stratum: '地层', coreRecovery: '岩芯采取率、RQD', groundwater: '地下水位' }[basicSubTab.value] || '基本数据'
  }
  if (mainTab.value === 'field') {
    return fieldSubTab.value === 'biaoguan' ? '标贯' : '动探'
  }
  return currentIndoorTests.value.find((item) => item.value === indoorTestTab.value)?.title || '室内试验'
})

const currentResult = computed(() => resultList.value.find((item) => item.id === currentResultId.value) || null)
const currentResultIsLatest = computed(() => currentResult.value?.isLatest === 1)

const emptyDescription = computed(() => {
  if (!currentResultId.value) return '请选择同步批次'
  if (!currentResultIsLatest.value) return '历史批次仅保留同步记录，成果明细以最新批次为准'
  return '请选择左侧钻孔查看成果详情'
})

watch(projectId, (val) => {
  if (val) {
    resetPage()
    loadResultList()
  } else {
    resetPage()
  }
}, { immediate: true })

function resetPage() {
  currentResultId.value = ''
  resultList.value = []
  totalNum.value = 0
  boreholeList.value = []
  boreListFinished.value = false
  selectedView.value = 'standard-layers'
  selectedHole.value = null
  standardLayerColumns.value = []
  standardLayerData.value = []
  currentColumns.value = []
  currentRows.value = []
  queryParams.value.pageNum = 1
  resetStandardLayerQuery()
  resetCurrentTableQuery()
}

async function loadResultList(selectId) {
  if (!projectId.value) return
  const res = await listMdbResults({ projectId: projectId.value, pageNum: 1, pageSize: RESULT_BATCH_PAGE_SIZE })
  resultList.value = res.rows || []
  const preferredId = selectId || currentResultId.value
  const target = resultList.value.find((item) => item.id === preferredId)
    || resultList.value.find((item) => item.isLatest === 1)
    || resultList.value[0]
  if (target?.id) {
    currentResultId.value = target.id
    await loadCurrentResult()
  } else {
    currentResultId.value = ''
    clearCurrentDisplayData()
  }
}

async function deleteCurrentResult() {
  const target = currentResult.value
  if (!target?.id) {
    ElMessage.warning('请先选择要删除的同步批次')
    return
  }
  const batchName = buildResultLabel(target)
  const confirmMessage = target.isLatest === 1
    ? `确认删除当前最新成果批次“${batchName}”？删除后会同时清空该项目当前成果数据。`
    : `确认删除历史成果批次“${batchName}”？删除后不会影响当前成果数据。`
  try {
    await ElMessageBox.confirm(confirmMessage, '删除同步批次', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (_) {
    return
  }

  deleteLoading.value = true
  try {
    await delMdbResultSync(target.id, target.projectId || projectId.value)
    ElMessage.success('同步批次已删除')
    resetPage()
    await loadResultList()
  } finally {
    deleteLoading.value = false
  }
}

async function handleResultChange() {
  selectedHole.value = null
  selectedView.value = 'standard-layers'
  resetBoreholeQuery()
  resetStandardLayerQuery()
  resetCurrentTableQuery()
  await loadCurrentResult()
}

async function loadCurrentResult() {
  if (!currentResultId.value) return
  selectedView.value = 'standard-layers'
  resetStandardLayerQuery()
  resetCurrentTableQuery()
  if (!currentResultIsLatest.value) {
    clearCurrentDisplayData()
    return
  }
  await loadBoreholes()
  await loadStandardLayers()
}

async function loadStandardLayers() {
  if (!currentResultId.value || !currentResultIsLatest.value) return
  tableLoading.value = true
  try {
    const res = await getMdbStandardLayers(currentResultId.value, {
      pageNum: standardLayerQuery.value.pageNum,
      pageSize: standardLayerQuery.value.pageSize
    })
    const payload = res.data || {}
    standardLayerColumns.value = normalizeColumns(payload.columns)
    standardLayerData.value = normalizeRows(payload.data)
    standardLayerQuery.value.total = Number(payload.total || 0)
    standardLayerQuery.value.pageNum = Number(payload.pageNum || standardLayerQuery.value.pageNum)
    standardLayerQuery.value.pageSize = Number(payload.pageSize || standardLayerQuery.value.pageSize)
    standardLayerQuery.value.loaded = true
  } finally {
    tableLoading.value = false
  }
}

async function loadBoreholes(append = false) {
  if (!currentResultId.value || !currentResultIsLatest.value) return
  if (append && boreListFinished.value) return
  if (!append) listLoading.value = true
  try {
    const res = await listMdbBoreholes(currentResultId.value, queryParams.value)
    const rows = res.rows || []
    totalNum.value = res.total || 0
    boreholeList.value = append ? [...boreholeList.value, ...rows] : rows
    boreListFinished.value = boreholeList.value.length >= totalNum.value || rows.length < queryParams.value.pageSize
  } finally {
    listLoading.value = false
  }
}

async function loadMoreHoles() {
  queryParams.value.pageNum += 1
  await loadBoreholes(true)
}

async function selectStandardLayers() {
  selectedView.value = 'standard-layers'
  selectedHole.value = null
  if (currentResultIsLatest.value && !standardLayerQuery.value.loaded) await loadStandardLayers()
}

async function selectBorehole(item) {
  if (!item?.holeCode || !currentResultIsLatest.value) return
  selectedView.value = 'hole'
  selectedHole.value = item
  mainTab.value = 'basic'
  basicSubTab.value = 'stratum'
  indoorGroupTab.value = 'soil'
  indoorTestTab.value = 'soil-routine'
  fieldSubTab.value = 'biaoguan'
  resetCurrentTableQuery()
  await nextTick()
  await loadCurrentTable()
}

async function loadCurrentTable() {
  if (!currentResultIsLatest.value || !selectedHole.value?.holeCode || selectedView.value !== 'hole') return
  tableLoading.value = true
  try {
    const query = {
      pageNum: currentTableQuery.value.pageNum,
      pageSize: currentTableQuery.value.pageSize
    }
    if (mainTab.value === 'basic') {
      query.tableType = basicSubTab.value
    } else if (mainTab.value === 'field') {
      query.tableType = fieldSubTab.value
    } else {
      query.tableType = 'indoor'
      query.testType = indoorTestTab.value
    }
    const res = await getMdbBoreholeTable(currentResultId.value, selectedHole.value.holeCode, query)
    const payload = res.data || {}
    currentColumns.value = normalizeColumns(payload.columns)
    currentRows.value = normalizeRows(payload.data)
    currentTableQuery.value.total = Number(payload.total || 0)
    currentTableQuery.value.pageNum = Number(payload.pageNum || currentTableQuery.value.pageNum)
    currentTableQuery.value.pageSize = Number(payload.pageSize || currentTableQuery.value.pageSize)
  } finally {
    tableLoading.value = false
  }
}

function handleIndoorGroupChange() {
  indoorTestTab.value = currentIndoorTests.value[0]?.value || 'soil-routine'
  handleCurrentTableChange()
}

function handleCurrentTableChange() {
  resetCurrentTableQuery()
  loadCurrentTable()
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

function resetBoreholeQuery() {
  queryParams.value.pageNum = 1
  boreholeList.value = []
  boreListFinished.value = false
}

function resetStandardLayerQuery() {
  standardLayerQuery.value.pageNum = 1
  standardLayerQuery.value.total = 0
  standardLayerQuery.value.loaded = false
  standardLayerColumns.value = []
  standardLayerData.value = []
}

function resetCurrentTableQuery() {
  currentTableQuery.value.pageNum = 1
  currentTableQuery.value.total = 0
  currentColumns.value = []
  currentRows.value = []
}

async function reloadCurrentView() {
  if (!currentResultIsLatest.value) return
  if (selectedView.value === 'standard-layers') {
    await loadStandardLayers()
  } else if (selectedHole.value) {
    await loadCurrentTable()
  }
  await loadBoreholes()
}

function expandAll() {
  openedGroups.value = ['standard-layers', 'exploration-points', 'drilling-holes', 'static-penetration']
}

function collapseAll() {
  openedGroups.value = []
}

function buildResultLabel(item) {
  const timeText = item.createTime ? parseTime(item.createTime, '{y}-{m}-{d} {h}:{i}') : ''
  const statusText = item.isLatest === 1 ? '当前' : '历史'
  return `${statusText} · ${item.originalFileName || '辅助软件同步成果'}${timeText ? ` (${timeText})` : ''}`
}

function clearCurrentDisplayData() {
  totalNum.value = 0
  boreholeList.value = []
  boreListFinished.value = true
  selectedHole.value = null
  resetStandardLayerQuery()
  resetCurrentTableQuery()
}

function displayHoleCode(hole) {
  return hole?.holeCode || hole?.boreholeCode || '未命名钻孔'
}

function formatValue(value) {
  if (value === null || value === undefined || value === '') return '-'
  return value
}

function formatMetric(value) {
  return formatValue(value)
}

function displayCoordinatePair(hole) {
  const x = formatValue(hole?.coordinateX)
  const y = formatValue(hole?.coordinateY)
  return x !== '-' && y !== '-' ? `(${x}, ${y})` : '-'
}

function buildPageRangeText(query, loadedCount) {
  const total = Number(query?.total || 0)
  if (!total || !loadedCount) return `0 / ${total}`
  const pageNum = Math.max(1, Number(query?.pageNum || 1))
  const pageSize = Math.max(1, Number(query?.pageSize || loadedCount))
  const start = (pageNum - 1) * pageSize + 1
  const end = Math.min(start + loadedCount - 1, total)
  return `${start}-${end} / ${total}`
}

function normalizeColumns(columns = []) {
  return (columns || [])
    .filter((column) => column?.key || column?.sourceField || column?.name)
    .map((column) => ({
      title: column.title || column.name || column.key || column.sourceField,
      key: column.key || column.sourceField || column.name,
      width: column.width,
      minWidth: column.minWidth
    }))
}

function normalizeRows(rows = []) {
  return (rows || []).map((row) => {
    const next = {}
    Object.keys(row || {}).forEach((key) => {
      const value = row[key]
      next[key] = value === null || value === undefined ? '' : value
    })
    return next
  })
}

function normalizeColumnWidth(col) {
  const width = parseInt(col.width || col.minWidth || 120, 10)
  if (Number.isFinite(width)) return Math.max(96, Math.min(width, 260))
  const titleLength = String(col.title || col.key || '').length
  return Math.max(110, Math.min(titleLength * 16 + 42, 240))
}

const overflowTooltipOptions = {
  effect: 'dark',
  placement: 'top',
  offset: 10,
  teleported: true,
  popperClass: 'mdb-overflow-tooltip'
}
</script>

<style scoped lang="scss">
.mdb-page {
  padding: 14px;
  gap: 14px;
  background: #f6f8fc;
}

.toolbar-panel {
  padding: 20px 24px 16px;
  border: 1px solid #e3e8f2;
  border-radius: 8px;
  background: #fff;
}

.toolbar-title h2 {
  margin: 0 0 6px;
  color: #1f2c44;
  font-size: 24px;
}

.toolbar-title p {
  margin: 0;
  color: #7a8599;
  font-size: 13px;
}

.toolbar-actions {
  margin-top: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.result-select {
  width: 420px;
  max-width: 100%;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.search-input {
  width: 240px;
}

.drilling-layout {
  flex: 1;
  min-height: 0;
  display: flex;
  gap: 12px;
  overflow: hidden;
}

.panel {
  min-height: 0;
  border: 1px solid #dfe6f1;
  border-radius: 8px;
  background: #fff;
}

.left-panel {
  width: 280px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
}

.right-panel {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-title-row {
  height: 48px;
  padding: 0 12px;
  border-bottom: 1px solid #edf1f7;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.panel-title {
  color: #22324c;
  font-size: 15px;
  font-weight: 700;
}

.panel-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.tree-scroll {
  flex: 1;
  min-height: 0;
}

.data-menu {
  border-right: 0;
}

.hole-menu-item {
  min-width: 0;
  display: flex;
  flex-direction: column;
  line-height: 1.35;
}

.hole-menu-item small {
  color: #8a93a3;
  font-size: 11px;
}

.right-toolbar {
  min-height: 54px;
  padding: 8px 14px;
  border-bottom: 1px solid #edf1f7;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.right-title {
  color: #22324c;
  font-size: 16px;
  font-weight: 700;
}

.right-subtitle {
  margin-top: 2px;
  color: #8a93a3;
  font-size: 12px;
}

.hole-summary {
  display: grid;
  grid-template-columns: minmax(120px, 160px) minmax(120px, 160px) minmax(220px, 1fr);
  gap: 8px;
  padding: 10px 14px;
  border-bottom: 1px solid #edf1f7;
}

.summary-item span {
  display: block;
  color: #8a93a3;
  font-size: 12px;
}

.summary-item strong {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #25324b;
  font-size: 13px;
}

.main-tabs {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 0 14px 12px;
}

.main-tabs :deep(.el-tabs__content) {
  flex: 1;
  min-height: 0;
}

.main-tabs :deep(.el-tab-pane) {
  height: 100%;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.sub-tab-row {
  padding: 8px 0;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  flex-shrink: 0;
}

.sub-tab-row.stacked {
  flex-direction: column;
  align-items: flex-start;
}

.table-area {
  flex: 1;
  min-width: 0;
  min-height: 0;
  padding: 12px 14px;
  display: flex;
  flex-direction: column;
}

.main-tabs .table-area {
  padding: 0 0 4px;
}

.table-scroll {
  flex: 1;
  min-height: 0;
  min-width: 0;
  overflow: auto;
  border: 1px solid #edf1f7;
  border-radius: 8px;
}

.table-scroll :deep(.el-table) {
  min-width: 100%;
}

.table-pagination {
  flex-shrink: 0;
  border: 1px solid #edf1f7;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.table-pagination :deep(.pagination-container) {
  padding: 10px 12px;
}

.table-pagination--hole {
  margin: 0 14px 12px;
}

.empty-table {
  flex: 1;
  min-height: 220px;
  border: 1px solid #edf1f7;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8a93a3;
  font-size: 13px;
}

@media (max-width: 1100px) {
  .drilling-layout {
    flex-direction: column;
    overflow: auto;
  }

  .left-panel {
    width: 100%;
    min-height: 320px;
  }

  .right-panel {
    min-height: 560px;
  }
}

@media (max-width: 720px) {
  .toolbar-actions,
  .batch-actions,
  .toolbar-right {
    align-items: stretch;
    flex-direction: column;
  }

  .result-select,
  .search-input {
    width: 100%;
  }

  .hole-summary {
    grid-template-columns: 1fr;
  }
}

:global(.mdb-overflow-tooltip) {
  max-width: 420px;
  padding: 10px 12px;
  border-radius: 8px;
  line-height: 1.6;
  word-break: break-word;
  white-space: normal;
}
</style>
