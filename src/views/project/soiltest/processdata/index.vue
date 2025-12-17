<template>
  <!-- 上传数据对话框 -->
  <el-dialog
    v-model="uploadDialogVisible"
    :title="uploadDialogTitle"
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

  <div class="base-container-out">
    <div class="base-container-in">

      <div class="content-header">
        <div class="content-title">过程数据</div>
      </div>
      
      <div class="content-main-div">
        <div class="content-main">
          <div class="query-condition">
            <el-form class="query-form" :model="queryParams" ref="queryRef" :inline="true">
              <el-form-item label="钻孔编号">
                <el-input
                  v-model="queryParams.drillHoleNo"
                  placeholder="请输入钻孔编号"
                  clearable
                  size="default"
                  @keyup.enter="handleQuery"
                />
              </el-form-item>
              <el-form-item label="野外编号">
                <el-input
                  v-model="queryParams.fieldNo"
                  placeholder="请输入野外编号"
                  clearable
                  size="default"
                  @keyup.enter="handleQuery"
                />
              </el-form-item>
              <el-form-item label="试样编号">
                <el-input
                  v-model="queryParams.sampleNo"
                  placeholder="请输入试样编号"
                  clearable
                  size="default"
                  @keyup.enter="handleQuery"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                <el-button icon="Refresh" @click="resetQuery">重置</el-button>
                <el-button type="success" icon="Upload" @click="handleUpload">上传数据</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div class="tab-container">
            <el-tabs v-model="activeTab" type="card" @tab-click="handleTabClick">
              <el-tab-pane label="土工试验数据" name="soil_test"></el-tab-pane>
              <el-tab-pane label="岩石-单轴抗压" name="rock_uniaxial"></el-tab-pane>
              <el-tab-pane label="岩石-点荷载" name="rock_point_load"></el-tab-pane>
              <el-tab-pane label="水工-水腐蚀性(S)" name="water_corrosion"></el-tab-pane>
              <el-tab-pane label="水工-土的易溶盐(Z)" name="water_salt"></el-tab-pane>
            </el-tabs>
          </div>

          <div class="handsontable-container" v-loading="loading">
            <hot-table :key="tableKey" :settings="currentSettings"></hot-table>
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
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from "element-plus";
import { HotTable } from "@handsontable/vue3";
import Handsontable from "handsontable";
import "handsontable/dist/handsontable.full.css";
import { registerAllModules } from "handsontable/registry";
import { registerLanguageDictionary, zhCN } from 'handsontable/i18n';
import { UploadFilled } from '@element-plus/icons-vue';
import { listGeoOriginal, importGeoOriginal, listRockUniaxialOriginal, importRockUniaxialOriginal, listRockPointLoadOriginal, importRockPointLoadOriginal } from '@/api/project/soiltest/original';
import useProjectStore from '@/store/modules/project';

registerAllModules();
registerLanguageDictionary(zhCN);

const projectStore = useProjectStore();

const loading = ref(false)
const total = ref(0)
const tableData = ref([])
const activeTab = ref('soil_test')
const tableKey = ref(0) // 用于强制 Handsontable 重新渲染

// 上传相关
const uploadDialogVisible = ref(false)
const uploading = ref(false)
const uploadRef = ref(null)
const uploadFile = ref(null)

// 上传弹框标题，根据当前 tab 动态显示
const uploadDialogTitle = computed(() => {
  switch (activeTab.value) {
    case 'soil_test':
      return '导入土工试验数据'
    case 'rock_uniaxial':
      return '导入岩石单轴抗压试验数据'
    case 'rock_point_load':
      return '导入岩石点载荷试验数据'
    default:
      return '导入数据'
  }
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

// 土工试验数据表头配置
const soilTestSettings = computed(() => ({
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
  rowHeights: 35, // 设置行高以更好地填充容器
  nestedHeaders: [
    // 第一行表头 - 大分类
    [
      { label: '基本数据', colspan: 5 },
      { label: '土  的  物  理  性  质', colspan: 6 },
      { label: '界 限 含 水 率', colspan: 4 },
      { label: '剪切试验', colspan: 3 },
      { label: '固结系数(时间平方根法)', colspan: 2 },
      { label: '压  缩  性', colspan: 2 },
      { label: '先期固结压力', colspan: 3 },
      { label: '颗    粒    组    成', colspan: 6 },
      { label: '土的化学分析', colspan: 2 },
      { label: '工程分类', colspan: 2 },
      { label: '土的描述说明', colspan: 2 }
    ],
    // 第二行表头 - 子分类
    [
      // 基本数据 (5列)
      '室内编号',
      '土样编号',
      '土层编号',
      '钻孔编号',
      '取土深度(m)',
      // 土的物理性质 (6列)
      '含水率W(%)',
      '土粒比重Gs',
      '湿密度ρ0(g/cm³)',
      '干密度ρd(g/cm³)',
      '饱和度Sr(%)',
      '孔隙比e',
      // 界限含水率 (4列)
      '液限Wl(%)',
      '塑限Wp(%)',
      '塑性指数Ip',
      '液性指数Il',
      // 剪切试验 (3列)
      '试验方法',
      '凝聚力C(kPa)',
      '摩擦角Φ(°)',
      // 固结系数 (2列)
      '荷重100kPa(10⁻³cm²/s)',
      '荷重200kPa(10⁻³cm²/s)',
      // 压缩性 (2列)
      '压缩系数av1-2(MPa⁻¹)',
      '压缩模量Es1-2(MPa)',
      // 先期固结压力 (3列)
      '先期固结压力Pc(kPa)',
      '压缩指数Cc',
      '回弹指数Cs',
      // 颗粒组成 (6列)
      '砾石>2.00(%)',
      '粗砂2.00~0.50(%)',
      '中砂0.50~0.25(%)',
      '细砂0.25~0.075(%)',
      '粉粒0.075~0.005(%)',
      '粘粒<0.005(%)',
      // 土的化学分析 (2列)
      '有机质含量(%)',
      '酸碱度pH',
      // 工程分类 (2列)
      '状态或密度',
      '土样分类与定名',
      // 土的描述说明 (2列)
      '颜色',
      '土样描述'
    ]
  ],
  columns: [
    { data: 'labNo', width: 80 },           // 室内编号
    { data: 'sampleNo', width: 80 },        // 土样编号
    { data: 'layerNo', width: 80 },         // 土层编号
    { data: 'drillHoleNo', width: 80 },     // 钻孔编号
    { data: 'depth', width: 70 },           // 取土深度
    // 土的物理性质 (6列)
    { data: 'waterContent', width: 70 },    // 含水率W
    { data: 'specificGravity', width: 60 }, // 土粒比重Gs
    { data: 'naturalDensity', width: 70 },  // 湿密度ρ0
    { data: 'dryDensity', width: 70 },      // 干密度ρd
    { data: 'saturation', width: 60 },      // 饱和度Sr
    { data: 'voidRatio', width: 60 },       // 孔隙比e
    // 界限含水率 (4列)
    { data: 'liquidLimit', width: 60 },     // 液限Wl
    { data: 'plasticLimit', width: 60 },    // 塑限Wp
    { data: 'plasticityIndex', width: 60 }, // 塑性指数Ip
    { data: 'liquidityIndex', width: 60 },  // 液性指数Il
    // 剪切试验 (3列)
    { data: 'shearMethod', width: 60 },     // 试验方法
    { data: 'cohesionC', width: 70 },       // 凝聚力C
    { data: 'internalFrictionAngle', width: 70 }, // 摩擦角Φ
    // 固结系数 (2列) - 后端暂无此字段，先保留
    { data: 'cv100', width: 80 },           // 荷重100kPa
    { data: 'cv200', width: 80 },           // 荷重200kPa
    // 压缩性 (2列)
    { data: 'compressibilityCoeffA12', width: 80 }, // 压缩系数av1-2
    { data: 'compressionModulusEs12', width: 80 },  // 压缩模量Es1-2
    // 先期固结压力 (3列)
    { data: 'preConsolidationPressure', width: 80 }, // 先期固结压力Pc
    { data: 'compressionIndexCc', width: 60 },       // 压缩指数Cc
    { data: 'swellingIndexCs', width: 60 },          // 回弹指数Cs
    // 颗粒组成 (6列)
    { data: 'particleGravel', width: 70 },      // 砾石 >2.00
    { data: 'particleSandCoarse', width: 70 },  // 粗砂 2.00~0.50
    { data: 'particleSandMedium', width: 70 },  // 中砂 0.50~0.25
    { data: 'particleSandFine', width: 70 },    // 细砂 0.25~0.075
    { data: 'particleSilt', width: 80 },        // 粉粒 0.075~0.005
    { data: 'particleClay', width: 70 },        // 粘粒 <0.005
    // 土的化学分析 (2列)
    { data: 'organicContent', width: 70 },  // 有机质含量
    { data: 'phValue', width: 60 },         // 酸碱度pH
    // 工程分类 (2列)
    { data: 'soilState', width: 70 },       // 状态或密度
    { data: 'soilClassification', width: 100 }, // 土样分类与定名
    // 土的描述说明 (2列)
    { data: 'soilColor', width: 60 },       // 颜色
    { data: 'soilDescription', width: 150 } // 土样描述
  ]
}))

// 岩石-单轴抗压表头配置
const rockUniaxialSettings = computed(() => ({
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
    // 第一行表头 - 大分类
    [
      { label: '基本信息', colspan: 5 },
      { label: '质量(g)', colspan: 3 },
      { label: '高度(mm)', colspan: 3 },
      { label: '直径(mm)', colspan: 3 },
      { label: '密度(g/cm³)', colspan: 3 },
      { label: '高径比', colspan: 3 },
      { label: '极限荷载(kN)', colspan: 3 },
      { label: '天然抗压强度(MPa)', colspan: 4 },
      { label: '风干抗压强度(MPa)', colspan: 4 },
      { label: '饱和抗压强度(MPa)', colspan: 4 },
      ''
    ],
    // 第二行表头 - 小分类
    [
      '试样编号', '野外编号', '取样深度(m)', '野外定名', '岩石颜色',
      '质量1', '质量2', '质量3',
      '高1', '高2', '高3',
      '直径1', '直径2', '直径3',
      '天然', '烘干', '饱和',
      '比1', '比2', '比3',
      '荷载1', '荷载2', '荷载3',
      '强度1', '强度2', '强度3', '平均',
      '强度1', '强度2', '强度3', '平均',
      '强度1', '强度2', '强度3', '平均',
      '备注'
    ]
  ],
  columns: [
    // 基本信息
    { data: 'sampleNo', width: 120 },
    { data: 'fieldNo', width: 180 },
    { data: 'sampleDepth', width: 100 },
    { data: 'fieldName', width: 120 },
    { data: 'rockColor', width: 80 },
    // 质量
    { data: 'mass1', width: 80 },
    { data: 'mass2', width: 80 },
    { data: 'mass3', width: 80 },
    // 高度
    { data: 'height1', width: 70 },
    { data: 'height2', width: 70 },
    { data: 'height3', width: 70 },
    // 直径
    { data: 'diameter1', width: 70 },
    { data: 'diameter2', width: 70 },
    { data: 'diameter3', width: 70 },
    // 密度
    { data: 'naturalDensity', width: 70 },
    { data: 'driedDensity', width: 70 },
    { data: 'saturatedDensity', width: 70 },
    // 高径比
    { data: 'heightDiameterRatio1', width: 60 },
    { data: 'heightDiameterRatio2', width: 60 },
    { data: 'heightDiameterRatio3', width: 60 },
    // 极限荷载
    { data: 'failureLoad1', width: 70 },
    { data: 'failureLoad2', width: 70 },
    { data: 'failureLoad3', width: 70 },
    // 天然抗压强度
    { data: 'naturalStrength1', width: 70 },
    { data: 'naturalStrength2', width: 70 },
    { data: 'naturalStrength3', width: 70 },
    { data: 'naturalAvgStrength', width: 70 },
    // 风干抗压强度
    { data: 'driedStrength1', width: 70 },
    { data: 'driedStrength2', width: 70 },
    { data: 'driedStrength3', width: 70 },
    { data: 'driedAvgStrength', width: 70 },
    // 饱和抗压强度
    { data: 'saturatedStrength1', width: 70 },
    { data: 'saturatedStrength2', width: 70 },
    { data: 'saturatedStrength3', width: 70 },
    { data: 'saturatedAvgStrength', width: 70 },
    // 备注
    { data: 'remark', width: 150 }
  ]
}))

// 岩石-点荷载表头配置
const rockPointLoadSettings = computed(() => ({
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

// 水工-水腐蚀性表头配置
const waterCorrosionSettings = computed(() => ({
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
  nestedHeaders: [
    ['序号', '试样编号', 'pH值', 'SO4²⁻(mg/L)', 'Mg²⁺(mg/L)', 'Cl⁻(mg/L)', '侵蚀性评价', '上传时间']
  ],
  columns: [
    { data: 'id' },
    { data: 'sampleNo' },
    { data: 'ph' },
    { data: 'so4' },
    { data: 'mg' },
    { data: 'cl' },
    { data: 'aggressiveness' },
    { data: 'createTime' }
  ]
}))

// 水工-土的易溶盐表头配置
const waterSaltSettings = computed(() => ({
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
  nestedHeaders: [
    ['序号', '试样编号', 'K⁺+Na⁺', 'Ca²⁺', 'Mg²⁺', 'Cl⁻', 'SO4²⁻', 'HCO3⁻', '全盐量(%)', '上传时间']
  ],
  columns: [
    { data: 'id' },
    { data: 'sampleNo' },
    { data: 'k_na' },
    { data: 'ca' },
    { data: 'mg' },
    { data: 'cl' },
    { data: 'so4' },
    { data: 'hco3' },
    { data: 'totalSalt' },
    { data: 'createTime' }
  ]
}))

// 根据当前选中的tab返回对应的表格配置
const currentSettings = computed(() => {
  switch (activeTab.value) {
    case 'soil_test':
      return soilTestSettings.value;
    case 'rock_uniaxial':
      return rockUniaxialSettings.value;
    case 'rock_point_load':
      return rockPointLoadSettings.value;
    case 'water_corrosion':
      return waterCorrosionSettings.value;
    case 'water_salt':
      return waterSaltSettings.value;
    default:
      return soilTestSettings.value;
  }
})

onMounted(() => {
  getList()
})

watch(activeTab, () => {
  // 切换时先清空表格数据
  tableData.value = []
  total.value = 0
  tableKey.value++
  queryParams.value.pageNum = 1;
  getList();
})

async function getList() {
  loading.value = true
  try {
    if (activeTab.value === 'soil_test') {
      // 调用真实 API 获取土工试验数据
      console.log('查询参数:', {
        projectId: projectStore.id,
        drillHoleNo: queryParams.value.drillHoleNo,
        sampleNo: queryParams.value.sampleNo,
        pageNum: queryParams.value.pageNum,
        pageSize: queryParams.value.pageSize
      })
      
      const res = await listGeoOriginal({
        projectId: projectStore.id,
        drillHoleNo: queryParams.value.drillHoleNo,
        sampleNo: queryParams.value.sampleNo,
        pageNum: queryParams.value.pageNum,
        pageSize: queryParams.value.pageSize,
        orderByColumn: queryParams.value.orderByColumn,
        isAsc:  queryParams.value.isAsc
      })
      
      console.log('API 返回结果:', res)
      
      if (res.code === 200) {
        tableData.value = res.rows || []
        total.value = res.total || 0
        tableKey.value++ // 强制 Handsontable 重新渲染
        console.log('表格数据:', tableData.value)
      } else {
        console.warn('API 返回非 200:', res)
        tableData.value = []
        total.value = 0
        tableKey.value++
      }
    } else if (activeTab.value === 'rock_uniaxial') {
      // 调用岩石单轴抗压 API
      console.log('查询岩石单轴抗压参数:', {
        projectId: projectStore.id,
        sampleNo: queryParams.value.sampleNo,
        pageNum: queryParams.value.pageNum,
        pageSize: queryParams.value.pageSize,
        orderByColumn: queryParams.value.orderByColumn,
        isAsc:  queryParams.value.isAsc
      })
      
      const res = await listRockUniaxialOriginal({
        projectId: projectStore.id,
        sampleNo: queryParams.value.sampleNo,
        pageNum: queryParams.value.pageNum,
        pageSize: queryParams.value.pageSize,
        orderByColumn: queryParams.value.orderByColumn,
        isAsc:  queryParams.value.isAsc
      })
      
      console.log('岩石单轴抗压 API 返回结果:', res)
      
      if (res.code === 200) {
        tableData.value = res.rows || []
        total.value = res.total || 0
        tableKey.value++
      } else {
        console.warn('API 返回非 200:', res)
        tableData.value = []
        total.value = 0
        tableKey.value++
      }
    } else if (activeTab.value === 'rock_point_load') {
      // 调用岩石点荷载 API
      const res = await listRockPointLoadOriginal({
        projectId: projectStore.id,
        sampleNo: queryParams.value.sampleNo,
        pageNum: queryParams.value.pageNum,
        pageSize: queryParams.value.pageSize,
        orderByColumn: queryParams.value.orderByColumn,
        isAsc:  queryParams.value.isAsc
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
    } else if (activeTab.value === 'water_corrosion') {
      tableData.value = [
        { id: '1', sampleNo: 'W-01', ph: '7.2', so4: '150', mg: '40', cl: '80', aggressiveness: '无腐蚀性', createTime: '2023-10-04 16:30:00' },
      ]
      total.value = tableData.value.length
    } else if (activeTab.value === 'water_salt') {
      tableData.value = [
        { id: '1', sampleNo: 'Z-01', k_na: '0.5', ca: '1.2', mg: '0.8', cl: '1.5', so4: '2.0', hco3: '0.3', totalSalt: '0.45', createTime: '2023-10-05 08:20:00' },
      ]
      total.value = tableData.value.length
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

function handleTabClick(tab) {
  // 可以在这里处理tab切换的额外逻辑
  console.log('Tab switch to:', tab.props.name)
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
  // 支持土工试验、岩石单轴抗压试验和岩石点荷载试验数据导入
  if (activeTab.value !== 'soil_test' && activeTab.value !== 'rock_uniaxial' && activeTab.value !== 'rock_point_load') {
    ElMessage.warning('当前仅支持土工试验、岩石单轴抗压试验和岩石点荷载试验数据导入')
    return
  }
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
    let res
    // 根据当前 tab 调用不同的导入接口
    if (activeTab.value === 'soil_test') {
      res = await importGeoOriginal(uploadFile.value, projectStore.id)
    } else if (activeTab.value === 'rock_uniaxial') {
      res = await importRockUniaxialOriginal(uploadFile.value, projectStore.id)
    } else if (activeTab.value === 'rock_point_load') {
      res = await importRockPointLoadOriginal(uploadFile.value, projectStore.id)
    }
    
    if (res && res.code === 200) {
      ElMessage.success(res.msg || res.data || '导入成功')
      uploadDialogVisible.value = false
      getList() // 刷新列表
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

function handleEdit(row) {
  ElMessage.info('点击了编辑: ' + row.sampleNo)
}

function handleDelete(row) {
  ElMessageBox.confirm('确认删除吗？', '提示', {
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.content-main-div {
  width: 100%;
  height: calc(100% - 130px); /* Adjusted for header height */
  padding: 15px;
  display: flex;
  flex-direction: column;
}

.content-main {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  background: #fff;
  border-radius: 4px;
  overflow: hidden; /* 防止溢出 */
}

.content-header {
  padding: 0 25px;
  display: flex;
  flex-direction: row;
  width: 100%;
  height: 100px;
  border-bottom: 1px solid #f5f5f5;
  font-size: large;
  font-weight: 600;
  align-items: center;
}

.content-title {
  display: flex;
  height: 100%;
  width: 20%;
  font-size: large;
  font-weight: 600;
  align-items: center;
}

.query-condition {
  padding: 15px 15px 0 15px;
}

.tab-container {
  padding: 0 15px;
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

/* Handsontable 样式覆盖 */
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
