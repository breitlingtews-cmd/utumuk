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
    <el-form-item label="关联委托" style="margin-top: 15px;" required>
      <el-select
        v-model="selectedEntrustId"
        filterable
        placeholder="请选择关联的土样委托"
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
import { listGeoOriginal, importGeoOriginal, delGeoOriginalByProject, delGeoOriginalByEntrust } from '@/api/project/soiltest/original'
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

// 委托相关（上传对话框）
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
  fieldNo: undefined,
  sampleNo: undefined,
  entrustId: undefined,
  orderByColumn: 'createTime',
  isAsc: 'asc'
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
      { label: '三轴(UU)', colspan: 2 },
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
      '凝聚力Cu(kPa)', '摩擦角Φu(°)',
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
  loadQueryEntrustList()
})

// 加载查询委托列表
async function loadQueryEntrustList() {
  queryEntrustListLoading.value = true
  try {
    const res = await listEntrust({
      projectId: projectStore.id,
      testType: '土样',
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
    const res = await listGeoOriginal({
      projectId: projectStore.id,
      drillHoleNo: queryParams.value.drillHoleNo,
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
  queryParams.value.fieldNo = undefined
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
  // 加载土样委托列表
  loadEntrustList()
}

// 加载委托列表（只加载类型为土样的委托）
async function loadEntrustList() {
  entrustListLoading.value = true
  try {
    const res = await listEntrust({
      projectId: projectStore.id,
      testType: '土样',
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
  const res = await importGeoOriginal(uploadFile.value, projectStore.id, selectedEntrustId.value)
    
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
    
    const res = await delGeoOriginalByEntrust(queryParams.value.entrustId)
    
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
