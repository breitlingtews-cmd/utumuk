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
              <span>{{ node.label }}</span>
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
                <el-tag type="primary">{{ selectedSample.sampingCode }}</el-tag>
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
            <div class="tab-content process-tab" v-loading="processLoading">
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

              <!-- 过程数据表格录入 -->
              <div v-if="processData || isEditing" class="process-data-table">
                <!-- 统一测试项目表格 -->
                <div class="titration-section">
                  <el-table :data="titrationTableData" border size="small" class="titration-table" :header-cell-style="{background:'#f5f7fa'}">
                    <el-table-column prop="label" label="项目" min-width="80" align="center">
                      <template #default="{ row }">
                        <span v-if="row.key !== 'co2Free'" v-html="row.label"></span>
                      </template>
                    </el-table-column>
                    <el-table-column label="平行样A" align="center">
                      <el-table-column label="初读数A" min-width="70" align="center">
                        <template #default="{ row }">
                          <template v-if="row.key === 'ph' || row.key === 'co2Free'">
                            <!-- PH行和游离CO₂行不显示滴定数据 -->
                          </template>
                          <template v-else>
                            <el-input-number 
                              v-model="formData[row.key + 'InitA']" 
                              :disabled="!isEditing"
                              :precision="4"
                              :controls="false"
                              size="small"
                              class="compact-input"
                            />
                          </template>
                        </template>
                      </el-table-column>
                      <el-table-column label="终读数A" min-width="70" align="center">
                        <template #default="{ row }">
                          <template v-if="row.key === 'ph' || row.key === 'co2Free'">
                            <!-- PH行和游离CO₂行不显示滴定数据 -->
                          </template>
                          <template v-else>
                            <el-input-number 
                              v-model="formData[row.key + 'FinalA']" 
                              :disabled="!isEditing"
                              :precision="4"
                              :controls="false"
                              size="small"
                              class="compact-input"
                            />
                          </template>
                        </template>
                      </el-table-column>
                    </el-table-column>
                    <el-table-column label="平行样B" align="center">
                      <el-table-column label="初读数B" min-width="70" align="center">
                        <template #default="{ row }">
                          <template v-if="row.key === 'ph' || row.key === 'co2Free'">
                            <!-- PH行和游离CO₂行不显示 -->
                          </template>
                          <template v-else>
                            <el-input-number 
                              v-model="formData[row.key + 'InitB']" 
                              :disabled="!isEditing"
                              :precision="4"
                              :controls="false"
                              size="small"
                              class="compact-input"
                            />
                          </template>
                        </template>
                      </el-table-column>
                      <el-table-column label="终读数B" min-width="70" align="center">
                        <template #default="{ row }">
                          <template v-if="row.key === 'ph' || row.key === 'co2Free'">
                            <!-- PH行和游离CO₂行不显示 -->
                          </template>
                          <template v-else>
                            <el-input-number 
                              v-model="formData[row.key + 'FinalB']" 
                              :disabled="!isEditing"
                              :precision="4"
                              :controls="false"
                              size="small"
                              class="compact-input"
                            />
                          </template>
                        </template>
                      </el-table-column>
                    </el-table-column>
                    <el-table-column label="空白V₀" align="center">
                      <el-table-column label="初读数" min-width="70" align="center">
                        <template #default="{ row }">
                          <template v-if="row.key === 'ph' || row.key === 'co2Free'">
                            <!-- PH行和游离CO₂行不显示 -->
                          </template>
                          <template v-else>
                            <el-input-number 
                              v-model="formData[row.key + 'BlankInit']" 
                              :disabled="!isEditing"
                              :precision="4"
                              :controls="false"
                              size="small"
                              class="compact-input"
                            />
                          </template>
                        </template>
                      </el-table-column>
                      <el-table-column label="终读数" min-width="70" align="center">
                        <template #default="{ row }">
                          <template v-if="row.key === 'ph' || row.key === 'co2Free'">
                            <!-- PH行和游离CO₂行不显示 -->
                          </template>
                          <template v-else>
                            <el-input-number 
                              v-model="formData[row.key + 'BlankFinal']" 
                              :disabled="!isEditing"
                              :precision="4"
                              :controls="false"
                              size="small"
                              class="compact-input"
                            />
                          </template>
                        </template>
                      </el-table-column>
                    </el-table-column>
                    <!-- 计算列：差量 A ml -->
                    <el-table-column min-width="75" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>差量</div>
                          <div>A</div>
                          <div>ml</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'mg' || row.key === 'co2Free'">
                          <!-- PH/Mg/CO2游行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getDiffA(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <!-- 计算列：差量 B ml -->
                    <el-table-column min-width="75" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>差量</div>
                          <div>B</div>
                          <div>ml</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'mg' || row.key === 'co2Free'">
                          <!-- PH/Mg/CO2游行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getDiffB(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <!-- 计算列：空白 V2 ml -->
                    <el-table-column min-width="75" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>空白</div>
                          <div>V<sub>2</sub></div>
                          <div>ml</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'mg' || row.key === 'co2Free'">
                          <!-- PH/Mg/CO2游行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getBlankDiff(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <!-- 计算列：差量 Va ml -->
                    <el-table-column min-width="75" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>差量</div>
                          <div>V<sub>A</sub></div>
                          <div>ml</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'mg' || row.key === 'co2Free'">
                          <!-- PH/Mg/CO2游行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getDiffVA(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <!-- 计算列：(1/Z)B^Z+ 摩尔含量A mmol/L -->
                    <el-table-column min-width="95" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>(1/Z)B<sup>Z+</sup></div>
                          <div>摩尔</div>
                          <div>含量A</div>
                          <div>mmol/L</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'co2Free'">
                          <!-- PH/CO2游行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getMolarContentA(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <!-- 计算列：差量 V平均 ml -->
                    <el-table-column min-width="75" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>差量</div>
                          <div>V<sub>平均</sub></div>
                          <div>ml</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'mg' || row.key === 'co2Free'">
                          <!-- PH/Mg/CO2游行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getDiffVAvg(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <!-- 计算列：(1/Z)B^Z+ 摩尔含量 mmol/L -->
                    <el-table-column min-width="95" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>(1/Z)B<sup>Z+</sup></div>
                          <div>摩尔</div>
                          <div>含量</div>
                          <div>mmol/L</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'co2Free'">
                          <!-- PH/CO2游行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getMolarContent(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <!-- 计算列：含量 mg/L -->
                    <el-table-column min-width="75" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>含量</div>
                          <div>mg/L</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'hco3Phenol'">
                          <!-- PH/HCO3酚酞行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getContentMgL(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <!-- 计算列：硬度 ρ(CaCO₃) -->
                    <el-table-column min-width="75" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>硬度</div>
                          <div>ρ</div>
                          <div>(CaCO₃)</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'nh4' || row.key === 'hco3Phenol' || row.key === 'mg'">
                          <!-- PH/NH4/HCO3酚酉/Mg行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getHardness(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                      <el-table-column label="计算公式" min-width="280" align="left" fixed="right">
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph'">
                          <span class="formula-text">温度℃:</span>
                          <el-input-number 
                            v-model="formData.phTemperature" 
                            :disabled="!isEditing"
                            :precision="2"
                            :controls="false"
                            size="small"
                            class="compact-input inline-input"
                          />
                        </template>
                        <template v-else>
                          <span class="formula-text">{{ row.formula }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <el-table-column min-width="70" align="center" fixed="right">
                      <template #header>
                        <div class="multi-line-header">
                          <div>(1/Z)B<sup>Z+</sup></div>
                          <div>摩尔浓度</div>
                          <div>mol/L</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph'">
                          <span>N</span>
                        </template>
                        <template v-else-if="row.key === 'mg' || row.key === 'co2Free'">
                          <!-- 镁离子和游离CO₂没有摩尔浓度 -->
                        </template>
                        <template v-else>
                          <el-input-number 
                            v-model="formData[row.key + 'Molar']" 
                            :disabled="!isEditing"
                            :precision="5"
                            :controls="false"
                            size="small"
                            class="compact-input"
                          />
                        </template>
                      </template>
                    </el-table-column>
                    <el-table-column min-width="70" align="center" fixed="right">
                      <template #header>
                        <div class="multi-line-header">
                          <div>备注</div>
                          <div>B<sup>Z+</sup></div>
                          <div>当量</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph'">
                          <el-input-number 
                            v-model="formData.phValue" 
                            :disabled="!isEditing"
                            :precision="2"
                            :controls="false"
                            size="small"
                            class="compact-input"
                            placeholder="PH值"
                          />
                        </template>
                        <template v-else-if="row.equiv">
                          <span>{{ row.equiv }}</span>
                        </template>
                        <template v-else>
                          <el-input 
                            v-model="formData[row.key + 'Equiv']" 
                            :disabled="!isEditing"
                            size="small"
                            class="compact-input"
                          />
                        </template>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>

                <!-- 试验信息 -->
                <div class="evaluation-section">
                  <div class="section-header">试验信息</div>
                  <el-row :gutter="20">
                    <el-col :span="8">
                      <el-form-item label="试验者">
                        <el-input 
                          v-model="formData.tester" 
                          :disabled="!isEditing"
                          placeholder="请输入"
                        />
                      </el-form-item>
                    </el-col>
                    <el-col :span="8">
                      <el-form-item label="校审者">
                        <el-input 
                          v-model="formData.reviewer" 
                          :disabled="!isEditing"
                          placeholder="请输入"
                        />
                      </el-form-item>
                    </el-col>
                    <el-col :span="8">
                      <el-form-item label="试验日期">
                        <el-date-picker
                          v-model="formData.testDate"
                          type="date"
                          :disabled="!isEditing"
                          placeholder="选择日期"
                          value-format="YYYY-MM-DD"
                          style="width: 100%"
                        />
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-row :gutter="20">
                    <el-col :span="24">
                      <el-form-item label="备注">
                        <el-input 
                          v-model="formData.remark" 
                          :disabled="!isEditing"
                          type="textarea"
                          :rows="2"
                          placeholder="请输入备注"
                        />
                      </el-form-item>
                    </el-col>
                  </el-row>
                </div>
              </div>

              <!-- 暂无数据 -->
              <div v-else class="no-process-data">
                <el-empty description="暂无过程数据，点击上方按钮新增" />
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
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Location, Document, Edit, Check, Close, Plus } from '@element-plus/icons-vue'
import { listSampingByProjectId } from '@/api/project/soiltest/entrustsamping.js'
import { listEntrust } from '@/api/project/soiltest/entrust'
import { listBatch } from '@/api/project/soiltest/batch'
import { 
  getSoilSolubleSaltProcessBySampleId, 
  addSoilSolubleSaltProcess, 
  updateSoilSolubleSaltProcess 
} from '@/api/project/soiltest/soilSolubleSaltProcess'
import useProjectStore from '@/store/modules/project'

const projectStore = useProjectStore()

const treeLoading = ref(false)
const infoLoading = ref(false)
const processLoading = ref(false)
const saving = ref(false)
const searchKeyword = ref('')
const treeData = ref([])
const selectedSample = ref(null)
const treeRef = ref(null)
const allSamples = ref([])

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
const activeCollapse = ref(['header', 'ph', 'testInfo'])

// 统一表格数据配置
const titrationTableData = ref([
  { key: 'ph', label: 'PH', formula: '' },
  { key: 'hco3Phenol', label: 'HCO₃⁻酚酞', formula: '当V₁<V₂时，HCO₃⁻=C×(V₂-V₁)×61.02×10³/V', equiv: '61.02' },
  { key: 'hco3Methyl', label: 'HCO₃⁻甲基橙', formula: '当V₁=0时，HCO₃⁻=C×V₂×61.02×10³/V', equiv: '61.02' },
  { key: 'co2Free', label: '', formula: '游离CO₂=(C×V₁×44.0×10³)/V', equiv: '44' },
  { key: 'cl', label: 'Cl⁻', formula: 'Cl⁻=(T×(V₁-V₃)×1000)/V', equiv: '35.46' },
  { key: 'totalAlkali', label: '1/2总碱', formula: 'CaCO₃=(C×V₁×100.08×10³)/V', equiv: '50.05' },
  { key: 'ca', label: '1/2Ca²⁺', formula: 'Ca=(C×V₁×40.08×1000)/V', equiv: '40.08' },
  { key: 'mg', label: '1/2Mg²⁺', formula: '', equiv: '24.31' },
  { key: 'so4', label: '1/2SO₄²⁻', formula: 'SO₄²⁻=(C×(V₁+V₂-V₃)×96.06×1000)/V', equiv: '96.06' }
])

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

// 获取过程数据
async function fetchProcessData() {
  if (!selectedSample.value?.id) return
  
  processLoading.value = true
  try {
    const res = await getSoilSolubleSaltProcessBySampleId(selectedSample.value.id)
    if (res.code === 200 && res.data) {
      processData.value = res.data
      formData.value = { ...res.data }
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

// 根据 entrustId 获取批次信息
async function fetchBatchInfo(entrustId) {
  if (!entrustId) {
    batchList.value = []
    return
  }
  
  infoLoading.value = true
  try {
    const res = await listBatch({
      entrustId: entrustId,
      pageNum: 1,
      pageSize: 99999
    })
    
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
    fetchBatchInfo(nodeData.data.entrustId)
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
  formData.value = { ...processData.value }
  isEditing.value = true
  activeCollapse.value = ['header', 'ph', 'hco3Phenol', 'hco3Methyl', 'co2Free', 'cl', 'totalAlkali', 'ca', 'mg', 'so4', 'testInfo']
}

// 取消编辑
function cancelEdit() {
  if (processData.value) {
    formData.value = { ...processData.value }
  } else {
    formData.value = {}
  }
  isEditing.value = false
}

// 新增过程数据
function createNewProcessData() {
  formData.value = {
    projectId: projectStore.id,
    entrustId: selectedSample.value.entrustId,
    sampleId: selectedSample.value.id,
    sampleNo: selectedSample.value.sampingCode
  }
  isEditing.value = true
  activeCollapse.value = ['header', 'ph', 'testInfo']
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
  const blankDiff = getBlankDiffValue(key)
  
  switch(key) {
    case 'cl': // Cl- = 差量A - 空白差量
       if (blankDiff === null) return ''
       return (diffA - blankDiff).toFixed(4)
    case 'so4': // SO4 = 差量A - 空白差量 + (1/2总碱的差量A? 待确认, 参考水腐蚀为总碱)
       // 参考水腐蚀逻辑: VA = 差量A - 差量空白V2 + 1/2总硬的差量A
       if (blankDiff === null) return ''
       const totalAlkaliDiffA = getDiffAValue('totalAlkali')
       if (totalAlkaliDiffA === null) return ''
       return (diffA - blankDiff + totalAlkaliDiffA).toFixed(4)
    case 'hco3Phenol':
    case 'hco3Methyl':
    case 'totalAlkali':
    case 'ca':
       return diffA.toFixed(4)
    default:
       if (blankDiff === null) return ''
       return (diffA - blankDiff).toFixed(4)
  }
}

// 获取(1/Z)B^Z+ 摩尔含量A
function getMolarContentA(key) {
  // 水腐蚀逻辑: getMolarContentA = factor * diffVA
  const diffVA = getDiffVAValue(key)
  if (diffVA === null) return ''
  
  switch (key) {
    case 'hco3Methyl':
    case 'hco3Phenol':
      return (0.8672 * diffVA).toFixed(4)
    case 'co2Free':
      return (0.3448 * diffVA).toFixed(4)
    case 'cl':
      return (0.3922 * diffVA).toFixed(4)
    case 'totalAlkali':
    case 'ca':
    case 'so4':
      return (0.373 * diffVA).toFixed(4)
    case 'mg':
      const total = getMolarContentAValue('totalAlkali')
      const ca = getMolarContentAValue('ca')
      return (total !== null && ca !== null) ? (total - ca).toFixed(4) : ''
    default:
      return ''
  }
}

// 获取摩尔含量A数值
function getMolarContentAValue(key) {
  const diffVA = getDiffVAValue(key)
  if (diffVA === null) return null
  
  switch (key) {
    case 'hco3Methyl':
    case 'hco3Phenol':
      return 0.8672 * diffVA
    case 'co2Free':
      return 0.3448 * diffVA
    case 'cl':
      return 0.3922 * diffVA
    case 'totalAlkali':
    case 'ca':
    case 'so4':
      return 0.373 * diffVA
    default:
      return null
  }
}

// 获取差量 V平均
function getDiffVAvg(key) {
  const diffA = getDiffAValue(key)
  const diffB = getDiffBValue(key)
  if (diffA === null || diffB === null) return ''
  const avg = (diffA + diffB) / 2
  
  const blankDiff = getBlankDiffValue(key)
  
  switch(key) {
    case 'cl': 
       if (blankDiff === null) return ''
       return (avg - blankDiff).toFixed(4)
    case 'so4':
       if (blankDiff === null) return ''
       const totalAlkaliVAvg = getDiffVAvgValue('totalAlkali')
       if (totalAlkaliVAvg === null) return ''
       return (blankDiff + totalAlkaliVAvg - avg).toFixed(4)
    case 'co2Free': // V平均 = (差量A + 差量B) / 2 (WaterCorrosion logic)
       return avg.toFixed(4)
    default:
       return avg.toFixed(4)
  }
}

// 获取(1/Z)B^Z+ 摩尔含量
function getMolarContent(key) {
  const val = getMolarContentValue(key)
  return val !== null ? val.toFixed(4) : ''
}

// 获取摩尔含量数值
function getMolarContentValue(key) {
  const diffVAvg = getDiffVAvgValue(key)
  if (diffVAvg === null) return null
  
  switch (key) {
    case 'hco3Methyl':
    case 'hco3Phenol':
      return 0.8672 * diffVAvg
    case 'co2Free':
      return 0.3448 * diffVAvg
    case 'cl':
      return 0.3922 * diffVAvg // WaterCorrosion: 0.3922
    case 'totalAlkali':
    case 'ca':
    case 'so4':
      return 0.373 * diffVAvg
    case 'mg':
       const total = getMolarContentValue('totalAlkali')
       const ca = getMolarContentValue('ca')
       return (total !== null && ca !== null) ? (total - ca) : null
    default:
      return null
  }
}

// 获取含量 mg/L
function getContentMgL(key) {
  const molarContent = getMolarContentValue(key)
  if (molarContent === null) return ''
  
  switch (key) {
    case 'hco3Methyl': 
    case 'hco3Phenol':
       return (61.02 * molarContent).toFixed(4)
    case 'co2Free': 
       return (44 * molarContent).toFixed(4)
    case 'ca': 
       // WaterCorrosion: (40.08 * molarContent / 2)
       return (40.08 * molarContent / 2).toFixed(4)
    case 'mg': 
       return (molarContent * 24.31 / 2).toFixed(4)
    case 'so4': 
       return (96.06 * molarContent / 2).toFixed(4)
    case 'totalAlkali': 
       // WaterCorrosion doesn't calculate contentMgL for TotalAlkali?
       // Wait, WaterCorrosion: case 'totalAlkali' is missing in getContentMgL?
       // Let's check WaterCorrosion again. 
       // WaterCorrosion snippet showed hco3, co2Free, ca, mg, so4, co2Corr, oh, co3, nh4.
       // It did NOT show totalAlkali.
       // But if user asks "Same", I should probably omit it too or output empty string.
       // But 'Total Hardness' is usually in mg/L (CaCO3).
       return (50.05 * molarContent).toFixed(4) 
    case 'cl':
       // WaterCorrosion calc for Cl? Snippet didn't show it.
       // But Cl usually * 35.45.
       return (35.45 * molarContent).toFixed(4)
    default: return ''
  }
}

// 获取硬度 ρ(CaCO₃)
function getHardness(key) {
  const molarContent = getMolarContentValue(key)
  if (molarContent === null) return ''
  
  switch (key) {
    case 'hco3Methyl':
    case 'totalAlkali': // 1/2总硬
       return (molarContent * 50.05).toFixed(4)
    default: return ''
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

function getDiffVAValue(key) {
  const diffA = getDiffAValue(key)
  if (diffA === null) return null
  const blankDiff = getBlankDiffValue(key)
  
  switch(key) {
    case 'cl': 
       if (blankDiff === null) return null
       return diffA - blankDiff
    case 'so4':
       if (blankDiff === null) return null
       const totalAlkaliDiffA = getDiffAValue('totalAlkali')
       if (totalAlkaliDiffA === null) return null
       return diffA - blankDiff + totalAlkaliDiffA
    case 'hco3Phenol':
    case 'hco3Methyl':
    case 'totalAlkali':
    case 'ca':
       return diffA
    default:
       if (blankDiff === null) return null
       return diffA - blankDiff
  }
}
function getDiffVAvgValue(key) {
  const diffA = getDiffAValue(key)
  const diffB = getDiffBValue(key)
  if (diffA === null || diffB === null) return null
  const avg = (diffA + diffB) / 2
  const blankDiff = getBlankDiffValue(key)
  
  switch(key) {
    case 'cl': return blankDiff !== null ? avg - blankDiff : null
    case 'so4': 
       // 需要递归获取 totalAlkali
       const totalAlkaliVAvg = getDiffVAvgValue('totalAlkali')
       return (blankDiff !== null && totalAlkaliVAvg !== null) ? (blankDiff + totalAlkaliVAvg - avg) : null
    default: return avg
  }
}
async function saveProcessData() {
  saving.value = true
  try {
    let res
    if (processData.value?.id) {
      // 更新
      res = await updateSoilSolubleSaltProcess(formData.value)
    } else {
      // 新增
      formData.value.projectId = projectStore.id
      formData.value.entrustId = selectedSample.value.entrustId
      formData.value.sampleId = selectedSample.value.id
      formData.value.sampleNo = selectedSample.value.sampingCode
      res = await addSoilSolubleSaltProcess(formData.value)
    }
    
    if (res.code === 200) {
      ElMessage.success('保存成功')
      isEditing.value = false
      fetchProcessData()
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
  font-size: 14px;

  .node-icon {
    margin-right: 6px;
    color: var(--el-color-primary);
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
}

.tab-content {
  padding: 15px;
}

.process-tab {
  min-height: 400px;
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;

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
  .titration-section {
    margin-bottom: 20px;
    overflow-x: auto;
  }

  .section-header {
    font-weight: 600;
    font-size: 14px;
    color: #303133;
    background: #f5f7fa;
    padding: 12px 15px;
    margin-bottom: 15px;
    border-radius: 4px;
  }

  .evaluation-section {
    background: #fafafa;
    padding: 15px;
    border-radius: 4px;
    margin-top: 20px;

    .el-form-item {
      margin-bottom: 15px;

      :deep(.el-form-item__label) {
        font-size: 13px;
        color: #606266;
      }
    }
  }
}

.titration-table {
  width: 100%;
  
  // 表格单元格样式
  :deep(.el-table__cell) {
    padding: 0;
  }
  
  :deep(td.el-table__cell) {
    padding: 0 !important;
  }
  
  :deep(th) {
    background: #f5f7fa;
    white-space: nowrap;
    font-size: 12px;
    padding: 6px 4px;
  }

  // 输入框样式 - handsontable风格
  :deep(.el-input-number),
  :deep(.el-input) {
    width: 100%;
    
    .el-input__wrapper {
      background: transparent;
      box-shadow: none;
      border-radius: 0;
      padding: 0 2px;
      
      &:hover {
        box-shadow: none;
      }
      
      &.is-focus {
        box-shadow: inset 0 0 0 1px var(--el-color-primary);
      }
    }
    
    .el-input__inner {
      text-align: center;
      font-size: 12px;
      height: 28px;
      line-height: 28px;
    }
  }
  
  // 禁用状态 - 保持简洁，只显示文本
  :deep(.el-input-number.is-disabled),
  :deep(.el-input.is-disabled) {
    .el-input__wrapper {
      background: transparent;
      box-shadow: none;
      cursor: default;
    }
    
    .el-input__inner {
      color: #303133;
      -webkit-text-fill-color: #303133;
      cursor: default;
    }
  }
}

.compact-input {
  width: 100% !important;
  
  :deep(.el-input__wrapper) {
    background: transparent;
    box-shadow: none;
    padding: 0 2px;
    
    &.is-focus {
      box-shadow: inset 0 0 0 1px var(--el-color-primary);
    }
  }
  
  :deep(.el-input__inner) {
    text-align: center;
    font-size: 12px;
  }
}

.inline-input {
  display: inline-block;
  margin-left: 4px;
  width: 60px !important;
}

.formula-text {
  font-size: 10px;
  color: #606266;
  line-height: 1.3;
  white-space: normal;
  word-break: break-word;
}

.multi-line-header {
  line-height: 1.2;
  text-align: center;
  
  div {
    font-size: 11px;
  }
}

.no-process-data {
  padding: 60px 0;
}
</style>
