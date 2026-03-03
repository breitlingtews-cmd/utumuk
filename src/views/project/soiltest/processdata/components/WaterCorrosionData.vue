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
                    v-if="!isEditing && processData" 
                    type="danger" 
                    size="small"
                    :icon="Delete"
                    @click="deleteProcessData"
                  >删除</el-button>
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
                <!-- 统一测试项目表格 -->
                <div class="titration-section">
                  <el-table :data="titrationTableData" border size="small" class="titration-table" :header-cell-style="{background:'#f5f7fa'}" :max-height="tableMaxHeight" style="width: 100%">
                    <el-table-column prop="label" label="项目" width="90" fixed align="center">
                      <template #default="{ row }">
                        <span v-html="row.label"></span>
                      </template>
                    </el-table-column>
                    <el-table-column label="平行样A" align="center">
                      <el-table-column label="初读数A" min-width="70" align="center">
                        <template #default="{ row }">
                          <template v-if="row.key === 'ph'">
                            <!-- PH行显示PH值输入 -->
                            <el-input-number 
                              v-model="formData.phValue" 
                              :disabled="!isEditing"
                              :precision="2"
                              :controls="false"
                              size="small"
                              class="compact-input"
                            />
                          </template>
                          <template v-else-if="row.key === 'nh4'">
                            <span class="special-label">A(吸光度)</span>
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
                          <template v-if="row.key === 'ph'">
                            <!-- PH行显示温度标签 -->
                            <span class="special-label">温度℃</span>
                          </template>
                          <template v-else-if="row.key === 'nh4'">
                            <el-input-number 
                              v-model="formData.nh4Absorbance" 
                              :disabled="!isEditing"
                              :precision="4"
                              :controls="false"
                              size="small"
                              class="compact-input"
                              @change="onNh4AbsorbanceChange"
                            />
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
                          <template v-if="row.key === 'ph'">
                            <!-- PH行输入温度 -->
                            <el-input-number 
                              v-model="formData.phTemperature" 
                              :disabled="!isEditing"
                              :precision="1"
                              :controls="false"
                              size="small"
                              class="compact-input"
                            />
                          </template>
                          <template v-else-if="row.key === 'nh4'">
                            <span class="special-label">含量(mg/L)</span>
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
                          <template v-if="row.key === 'ph'">
                            <!-- PH行不显示 -->
                          </template>
                          <template v-else-if="row.key === 'nh4'">
                            <!-- NH4+含量可编辑 -->
                            <el-input-number 
                              v-model="formData.nh4Content" 
                              :disabled="!isEditing"
                              :precision="4"
                              :controls="false"
                              size="small"
                              class="compact-input"
                              @change="onNh4ContentChange"
                            />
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
                          <template v-if="row.key === 'ph' || row.key === 'nh4'">
                            <!-- PH/NH4行不显示 -->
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
                          <template v-if="row.key === 'ph'">
                            <!-- PH行显示取样Vml标签 -->
                            <span class="special-label">取样Vml</span>
                          </template>
                          <template v-else-if="row.key === 'nh4'">
                            <!-- NH4行不显示 -->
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
                        <template v-if="row.key === 'ph'">
                          <!-- PH行不显示 -->
                        </template>
                        <template v-else-if="row.key === 'nh4' || row.key === 'hco3Phenol' || row.key === 'mg'">
                          <!-- NH4/HCO3酚酞/Mg行不显示 -->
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
                        <template v-if="row.key === 'ph' || row.key === 'nh4' || row.key === 'hco3Phenol' || row.key === 'mg'">
                          <!-- PH/NH4/HCO3酚酞/Mg行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getDiffB(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <!-- 计算列：空白差量 V₂ ml -->
                    <el-table-column min-width="75" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>差量</div>
                          <div>空白</div>
                          <div>V₂ ml</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'nh4' || row.key === 'hco3Phenol' || row.key === 'mg'">
                          <!-- PH/NH4/HCO3酚酉/Mg行不显示 -->
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getBlankDiff(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <!-- 计算列：差量 VA ml -->
                    <el-table-column min-width="75" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>差量</div>
                          <div>VA</div>
                          <div>ml</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'nh4' || row.key === 'hco3Phenol' || row.key === 'mg'">
                          <!-- PH/NH4/HCO3酚酉/Mg行不显示 -->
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
                        <template v-if="row.key === 'ph'">
                          <span class="formula-text">N*V*1000/50</span>
                        </template>
                        <template v-else-if="row.key === 'nh4' || row.key === 'hco3Phenol'">
                          <!-- NH4/HCO3酚酞行不显示 -->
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
                          <div>V平均</div>
                          <div>ml</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph' || row.key === 'nh4' || row.key === 'hco3Phenol' || row.key === 'mg'">
                          <!-- PH/NH4/HCO3酚酉/Mg行不显示 -->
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
                        <template v-if="row.key === 'ph'">
                          <span class="formula-text">N*V*1000/50</span>
                        </template>
                        <template v-else-if="row.key === 'hco3Phenol'">
                          <!-- HCO3酚酞行可手动编辑 -->
                          <el-input-number 
                            v-model="formData.hco3PhenolMolarCalculate" 
                            :disabled="!isEditing"
                            :precision="6"
                            :controls="false"
                            size="small"
                            class="compact-input"
                          />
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
                        <template v-if="row.key === 'ph'">
                          <!-- PH行不显示 -->
                        </template>
                        <template v-else-if="row.key === 'hco3Phenol'">
                          <!-- HCO3酚酞行可手动编辑 -->
                          <el-input-number 
                            v-model="formData.hco3PhenolEquivCalculate" 
                            :disabled="!isEditing"
                            :precision="6"
                            :controls="false"
                            size="small"
                            class="compact-input"
                          />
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
                        <template v-if="row.key === 'ph' || row.key === 'nh4' || row.key === 'mg'">
                          <!-- PH/NH4/Mg行不显示 -->
                        </template>
                        <template v-else-if="row.key === 'hco3Phenol'">
                          <!-- HCO3酚酞行可手动编辑 -->
                          <el-input-number 
                            v-model="formData.hco3PhenolHardnessCalculate" 
                            :disabled="!isEditing"
                            :precision="6"
                            :controls="false"
                            size="small"
                            class="compact-input"
                          />
                        </template>
                        <template v-else>
                          <span class="calc-value">{{ getHardness(row.key) }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <el-table-column label="计算公式" min-width="220" align="left">
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph'">

                        </template>
                        <template v-else-if="row.key === 'nh4'">
                          <el-input-number 
                            v-model="formData.nh4Content" 
                            :disabled="!isEditing"
                            :precision="4"
                            :controls="false"
                            size="small"
                            class="compact-input"
                          />
                        </template>
                        <template v-else>
                          <span class="formula-text">{{ row.formula }}</span>
                        </template>
                      </template>
                    </el-table-column>
                    <el-table-column min-width="70" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>(1/2)B²⁺</div>
                          <div>摩尔浓度</div>
                          <div>mol/L</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph'">
                          <span>N</span>
                        </template>
                        <template v-else-if="row.key === 'nh4'">
                          <el-input-number 
                            v-model="formData.nh4Molar" 
                            :disabled="!isEditing"
                            :precision="5"
                            :controls="false"
                            size="small"
                            class="compact-input"
                          />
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
                    <el-table-column min-width="70" align="center">
                      <template #header>
                        <div class="multi-line-header">
                          <div>备注</div>
                          <div>(1/2)B²⁺</div>
                          <div>当量</div>
                        </div>
                      </template>
                      <template #default="{ row }">
                        <template v-if="row.key === 'ph'">
                          <!-- PH行不显示 -->
                        </template>
                        <template v-else-if="row.key === 'nh4'">
                          <el-input-number 
                            v-model="formData.nh4Equiv" 
                            :disabled="!isEditing"
                            :precision="4"
                            :controls="false"
                            size="small"
                            class="compact-input"
                          />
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
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Location, Document, Edit, Check, Close, Plus, Delete } from '@element-plus/icons-vue'
import { listSampingByProjectId, listAllSampingByProjectId } from '@/api/project/soiltest/entrustsamping.js'
import { listEntrust } from '@/api/project/soiltest/entrust'
import { listBatch, listBatchBySamplingId } from '@/api/project/soiltest/batch'
import {
  getWaterCorrosionProcessBySampleId,
  getWaterCorrosionProcessBySamplingId,
  addWaterCorrosionProcess,
  updateWaterCorrosionProcess,
  delWaterCorrosionProcess
} from '@/api/project/soiltest/waterCorrosionProcess'
import { getAllUserList } from '@/api/project/manage/member'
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

// 试验者和校核者选择相关
const testerLoading = ref(false)
const testerOptions = ref([])
const reviewerLoading = ref(false)
const reviewerOptions = ref([])

// 测试项目配置（用于表格，包含PH和NH4+）
const titrationTableData = ref([
  { key: 'ph', label: 'PH', formula: '' },
  { key: 'hco3Phenol', label: 'HCO₃⁻酚酞', formula: '当V₁<V₂时，HCO₃⁻(mg/L)=C×(V₂-V₁)×61.02×10³/V' },
  { key: 'hco3Methyl', label: 'HCO₃⁻甲基橙', formula: '当V₁=0时，HCO₃⁻(mg/L)=C×V₁×61.02×10³/V' },
  { key: 'co2Free', label: 'CO₂游', formula: '' },
  { key: 'cl', label: 'Cl⁻', formula: 'Cl⁻(mg/L)=(T×(V₁-V₂)×1000)/V' },
  { key: 'totalAlkali', label: '1/2总硬', formula: 'CaCO₃(mg/L)=(C×V₁×100.08×10³)/V' },
  { key: 'ca', label: '1/2Ca²⁺', formula: 'Ca(mg/L)=(C×V₁×40.08×1000)/V' },
  { key: 'mg', label: '1/2Mg²⁺', formula: '' },
  { key: 'so4', label: '1/2SO₄²⁻', formula: 'SO₄²⁻(mg/L)=(C×(V₁+V₂-V₃)×96.06×1000)/V' },
  { key: 'co2Corr', label: 'CO₂侵', formula: '侵蚀性CO₂(mg/L)=(C×(V₁-V₂)×22.0×10³)/V' },
  { key: 'oh', label: 'OH⁻', formula: '当V₁>V₂时，当V₁=0时，OH⁻(mg/L)=C×(V₁-V₂)×17.01×10³/V' },
  { key: 'co3', label: '1/2CO₃²⁻', formula: '当V₁>V₂时，当V₁=V₂时，CO₃²⁻(mg/L)=C×2V₁×30×10³/V 当V₁<V₃时，CO₃²⁻(mg/L)=C×2V₁×30×10³/V' },
  { key: 'nh4', label: 'NH₄⁺', subLabel: 'A(吸光度)', formula: '' }
])

const treeProps = {
  children: 'children',
  label: 'label'
}

// 表格最大高度
const windowHeight = ref(window.innerHeight)
const tableMaxHeight = computed(() => {
  // 根据窗口高度动态计算表格高度，减去头部、tab、底部信息等空间
  return Math.max(400, windowHeight.value - 350)
})

// 监听窗口大小变化
const handleResize = () => {
  windowHeight.value = window.innerHeight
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
  // 添加窗口大小监听
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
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
    let rows = []
    if (selectedEntrustId.value) {
      // 有委托：按委托筛选 zk_entrust_samping
      const params = {
        projectId: projectStore.id,
        entrustId: selectedEntrustId.value,
        pageNum: 1,
        pageSize: 99999
      }
      const res = await listSampingByProjectId(params)
      if (res.code === 200) rows = res.rows || []
    } else {
      // 无委托：查项目下所有钻孔取样（zk_sampling + zk_design）
      const res = await listAllSampingByProjectId(projectStore.id)
      if (res.code === 200) rows = res.rows || []
    }
    allSamples.value = rows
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
  if (!selectedSample.value?.id) return

  // 统一用 zk_sampling.id：有委托时取 sampingId，无委托时 id 本身就是 zk_sampling.id
  const samplingId = selectedSample.value.sampingId || selectedSample.value.id

  processLoading.value = true
  try {
    const res = await getWaterCorrosionProcessBySamplingId(samplingId)
    if (res.code === 200 && res.data) {
      processData.value = res.data
      formData.value = { ...res.data }
      // 初始化用户选项用于回显
      initUserOptions(res.data)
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
    fetchBatchInfo(nodeData.data.entrustId, nodeData.data.id)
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
    sampleNo: selectedSample.value.sampingCode,
    // 自动赋值摩尔浓度常量 (1/2)B²⁺ mol/L
    hco3PhenolMolar: 0.05155,
    hco3MethylMolar: 0.05155,
    co2FreeMolar: 0.05902,
    clMolar: 0.02055,
    totalAlkaliMolar: 0.01983,
    caMolar: 0.01983,
    mgMolar: 0.01983,
    so4Molar: 0.01983,
    co2CorrMolar: 0.05155,
    ohMolar: 0.05155,
    co3Molar: 0.05155,
    nh4Molar: 18.04,
    // 自动赋值当量常量 (1/2)B²⁺
    hco3PhenolEquiv: '61.02',
    hco3MethylEquiv: '61.02',
    co2FreeEquiv: '44',
    clEquiv: '35.46',
    totalAlkaliEquiv: '50.05',
    caEquiv: '40.08/2',
    mgEquiv: '24.31/2',
    so4Equiv: '96.06/2',
    co2CorrEquiv: '22',
    ohEquiv: '17',
    co3Equiv: '30',
    nh4Equiv: 18.04
  }
  isEditing.value = true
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
  
  for (const key of keys) {
    // 获取含量 mg/L (equiv_calculate)
    const equivValue = getContentMgLValue(key)
    if (equivValue !== null) {
      formData.value[key + 'EquivCalculate'] = equivValue
    }
    
    // 获取摩尔含量 mmol/L (molar_calculate)
    const molarValue = getMolarContentValueForSave(key)
    if (molarValue !== null) {
      formData.value[key + 'MolarCalculate'] = molarValue
    }
    
    // 获取硬度 ρ(CaCO₃) (hardness_calculate)
    const hardnessValue = getHardnessValueForSave(key)
    if (hardnessValue !== null) {
      formData.value[key + 'HardnessCalculate'] = hardnessValue
    }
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
      const mgMolar = getMolarContentValue('totalAlkali')
      const caMolar = getMolarContentValue('ca')
      if (mgMolar === null || caMolar === null) return null
      const mgMolarContent = mgMolar - caMolar
      return parseFloat((mgMolarContent * 24.31 / 2).toFixed(6))
    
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
      const absorbance = formData.value.nh4Absorbance
      if (absorbance == null) return null
      return parseFloat(((absorbance + 0.0034) / 0.3934).toFixed(6))
    
    default:
      return null
  }
}

// 获取摩尔含量的数值（用于保存）
function getMolarContentValueForSave(key) {
  const diffVAvg = getDiffVAvgValue(key)
  
  switch (key) {
    case 'hco3Phenol':
    case 'hco3Methyl':
    case 'co2Corr':
    case 'oh':
    case 'co3':
      if (diffVAvg === null) return null
      return parseFloat((0.8672 * diffVAvg).toFixed(6))
    
    case 'co2Free':
      if (diffVAvg === null) return null
      return parseFloat((0.3448 * diffVAvg).toFixed(6))
    
    case 'cl':
      if (diffVAvg === null) return null
      return parseFloat((0.3922 * diffVAvg).toFixed(6))
    
    case 'totalAlkali':
    case 'ca':
    case 'so4':
      if (diffVAvg === null) return null
      return parseFloat((0.373 * diffVAvg).toFixed(6))
    
    case 'mg':
      const totalAlkaliMolar = getMolarContentValue('totalAlkali')
      const caMolar = getMolarContentValue('ca')
      if (totalAlkaliMolar === null || caMolar === null) return null
      return parseFloat((totalAlkaliMolar - caMolar).toFixed(6))
    
    case 'nh4':
      const absorbance = formData.value.nh4Absorbance
      if (absorbance == null) return null
      const nh4Content = (absorbance + 0.0034) / 0.3934
      return parseFloat((nh4Content / 18.04).toFixed(6))
    
    default:
      return null
  }
}

// 保存过程数据
async function saveProcessData() {
  saving.value = true
  try {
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
      formData.value.sampleId = selectedSample.value.id
      formData.value.sampleNo = selectedSample.value.sampingCode
      res = await addWaterCorrosionProcess(formData.value)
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
      // VA = 差量A - 差量空白V2 + 1/2总硬的差量A
      if (blankDiff === null) return ''
      const totalAlkaliDiffA = getDiffAValue('totalAlkali')
      if (totalAlkaliDiffA === null) return ''
      return (diffA - blankDiff + totalAlkaliDiffA).toFixed(4)
    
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

// (1/Z)B^Z+ 摩尔含量A mmol/L - 根据项目类型有不同计算公式
function getMolarContentA(key) {
  // 获取差量VA的数值
  const diffVA = getDiffVAValue(key)
  
  switch (key) {
    case 'hco3Methyl':  // HCO3-甲基橙
    case 'co2Corr':     // CO2侵
      if (diffVA === null) return ''
      return (0.8672 * diffVA).toFixed(4)
    
    case 'co2Free':     // CO2游
      if (diffVA === null) return ''
      return (0.3448 * diffVA).toFixed(4)
    
    case 'cl':          // Cl-
      if (diffVA === null) return ''
      return (0.3922 * diffVA).toFixed(4)
    
    case 'totalAlkali': // 1/2总硬
    case 'ca':          // 1/2Ca2+
    case 'so4':         // 1/2SO42-
      if (diffVA === null) return ''
      return (0.373 * diffVA).toFixed(4)
    
    case 'mg':          // 1/2Mg2+
      // 1/2Mg2+的摩尔含量A = 1/2总硬的摩尔含量A - 1/2Ca2+的摩尔含量A
      const totalAlkaliMolarA = getMolarContentAValue('totalAlkali')
      const caMolarA = getMolarContentAValue('ca')
      if (totalAlkaliMolarA === null || caMolarA === null) return ''
      return (totalAlkaliMolarA - caMolarA).toFixed(4)
    
    default:
      return ''
  }
}

// 获取差量VA的数值（用于其他计算）
function getDiffVAValue(key) {
  const diffA = getDiffAValue(key)
  if (diffA === null) return null
  
  const blankDiff = getBlankDiffValue(key)
  
  switch (key) {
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
      return diffA - blankDiff + totalAlkaliDiffA
    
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
function getMolarContentAValue(key) {
  const diffVA = getDiffVAValue(key)
  if (diffVA === null) return null
  
  switch (key) {
    case 'hco3Methyl':
    case 'co2Corr':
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

// 差量 V平均 - 根据项目类型有不同计算公式
function getDiffVAvg(key) {
  // 获取差量A和差量B的平均数
  const avgAB = getAvgAB(key)
  if (avgAB === null) return ''
  
  // 获取空白差量
  const blankDiff = getBlankDiffValue(key)
  
  switch (key) {
    case 'hco3Methyl':  // HCO3-甲基橙
    case 'co2Free':     // CO2游
    case 'totalAlkali': // 1/2总硬
    case 'ca':          // 1/2Ca2+
      // V平均 = (差量A + 差量B) / 2
      return avgAB.toFixed(4)
    
    case 'cl':          // Cl-
      // V平均 = (差量A + 差量B) / 2 - 差量空白
      if (blankDiff === null) return ''
      return (avgAB - blankDiff).toFixed(4)
    
    case 'so4':         // 1/2SO42-
      // V平均 = 差量空白 + 1/2总硬的差量V平均 - (差量A + 差量B) / 2
      if (blankDiff === null) return ''
      const totalAlkaliVAvg = getDiffVAvgValue('totalAlkali')
      if (totalAlkaliVAvg === null) return ''
      return (blankDiff + totalAlkaliVAvg - avgAB).toFixed(4)
    
    case 'co2Corr':     // CO2侵
      // V平均 = 当前(差量A + 差量B) / 2 - HCO3-甲基橙的差量V平均
      const hco3MethylVAvg = getDiffVAvgValue('hco3Methyl')
      if (hco3MethylVAvg === null) return ''
      return (avgAB - hco3MethylVAvg).toFixed(4)
    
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

// 获取差量V平均的数值（用于其他计算）
function getDiffVAvgValue(key) {
  const avgAB = getAvgAB(key)
  if (avgAB === null) return null
  
  const blankDiff = getBlankDiffValue(key)
  
  switch (key) {
    case 'hco3Methyl':
    case 'co2Free':
    case 'totalAlkali':
    case 'ca':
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
      const hco3MethylVAvg = getDiffVAvgValue('hco3Methyl')
      if (hco3MethylVAvg === null) return null
      return avgAB - hco3MethylVAvg
    
    default:
      return null
  }
}

// (1/Z)B^Z+ 摩尔含量 mmol/L - 根据项目类型有不同计算公式
function getMolarContent(key) {
  // 获取差量V平均的数值
  const diffVAvg = getDiffVAvgValue(key)
  
  switch (key) {
    case 'hco3Methyl':  // HCO3-甲基橙
    case 'co2Corr':     // CO2侵
    case 'oh':          // OH-
    case 'co3':         // 1/2CO32-
      if (diffVAvg === null) return ''
      return (0.8672 * diffVAvg).toFixed(4)
    
    case 'co2Free':     // CO2游
      if (diffVAvg === null) return ''
      return (0.3448 * diffVAvg).toFixed(4)
    
    case 'cl':          // Cl-
      if (diffVAvg === null) return ''
      return (0.3922 * diffVAvg).toFixed(4)
    
    case 'totalAlkali': // 1/2总硬
    case 'ca':          // 1/2Ca2+
    case 'so4':         // 1/2SO42-
      if (diffVAvg === null) return ''
      return (0.373 * diffVAvg).toFixed(4)
    
    case 'mg':          // 1/2Mg2+
      // 1/2Mg2+的摩尔含量 = 1/2总硬的摩尔含量 - 1/2Ca2+的摩尔含量
      const totalAlkaliMolar = getMolarContentValue('totalAlkali')
      const caMolar = getMolarContentValue('ca')
      if (totalAlkaliMolar === null || caMolar === null) return ''
      return (totalAlkaliMolar - caMolar).toFixed(4)
    
    case 'nh4':         // NH4+
      // 摩尔含量 = 含量 / 18.04，含量 = (吸光度 + 0.0034) / 0.3934
      const absorbance = formData.value.nh4Absorbance
      if (absorbance == null) return ''
      const nh4Content = (absorbance + 0.0034) / 0.3934
      return (nh4Content / 18.04).toFixed(4)
    
    default:
      return ''
  }
}

// 获取摩尔含量的数值（用于其他计算如Mg）
function getMolarContentValue(key) {
  const diffVAvg = getDiffVAvgValue(key)
  if (diffVAvg === null) return null
  
  switch (key) {
    case 'hco3Methyl':
    case 'co2Corr':
    case 'oh':
    case 'co3':
      return 0.8672 * diffVAvg
    case 'co2Free':
      return 0.3448 * diffVAvg
    case 'cl':
      return 0.3922 * diffVAvg
    case 'totalAlkali':
    case 'ca':
    case 'so4':
      return 0.373 * diffVAvg
    default:
      return null
  }
}

// 含量 ρ mg/L - 根据项目类型有不同计算公式
function getContentMgL(key) {
  // 获取摩尔含量的数值
  const molarContent = getMolarContentValue(key)
  
  switch (key) {
    case 'hco3Methyl':  // HCO3-甲基橙
      if (molarContent === null) return ''
      return (61.02 * molarContent).toFixed(4)
    
    case 'co2Free':     // CO2游
      if (molarContent === null) return ''
      return (44 * molarContent).toFixed(4)
    
    case 'ca':          // 1/2Ca2+
      if (molarContent === null) return ''
      return (40.08 * molarContent / 2).toFixed(4)
    
    case 'mg':          // 1/2Mg2+
      // 含量 = (1/Z)BZ+ 摩尔含量 * 24.31 / 2
      const mgMolar = getMolarContentValue('totalAlkali')
      const caMolar = getMolarContentValue('ca')
      if (mgMolar === null || caMolar === null) return ''
      const mgMolarContent = mgMolar - caMolar
      return (mgMolarContent * 24.31 / 2).toFixed(4)
    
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
      // 含量 = (吸光度 + 0.0034) / 0.3934
      const absorbance2 = formData.value.nh4Absorbance
      if (absorbance2 == null) return ''
      return ((absorbance2 + 0.0034) / 0.3934).toFixed(4)
    
    default:
      return ''
  }
}

// 硬度 ρ(CaCO₃) - 根据项目类型有不同计算公式
function getHardness(key) {
  // 获取摩尔含量的数值
  const molarContent = getMolarContentValue(key)
  
  switch (key) {
    case 'hco3Methyl':  // HCO3-甲基橙
    case 'totalAlkali': // 1/2总硬
      if (molarContent === null) return ''
      return (molarContent * 50.05).toFixed(4)
    
    default:
      return ''
  }
}

// NH4+含量变化时同步更新吸光度
// 公式：吸光度 = 0.3934 * 含量 - 0.0034
function onNh4ContentChange(value) {
  if (value != null) {
    formData.value.nh4Absorbance = parseFloat((0.3934 * value - 0.0034).toFixed(4))
  }
}

// NH4+吸光度变化时同步更新含量
// 公式：含量 = (吸光度 + 0.0034) / 0.3934
function onNh4AbsorbanceChange(value) {
  if (value != null) {
    formData.value.nh4Content = parseFloat(((value + 0.0034) / 0.3934).toFixed(4))
  }
}

// 实时监听吸光度变化，自动更新含量
watch(() => formData.value.nh4Absorbance, (newVal) => {
  if (newVal != null && !isNaN(newVal)) {
    formData.value.nh4Content = parseFloat(((newVal + 0.0034) / 0.3934).toFixed(4))
  }
}, { immediate: true })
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

// 过程数据表格样式
.process-data-table {
  .ph-section,
  .nh4-section {
    margin-bottom: 20px;
  }

  .titration-section {
    margin-bottom: 20px;
    overflow-x: auto;
    position: relative;
    
    // 添加滚动条美化
    &::-webkit-scrollbar {
      height: 8px;
    }
    &::-webkit-scrollbar-track {
      background: #f1f1f1;
      border-radius: 4px;
    }
    &::-webkit-scrollbar-thumb {
      background: #c0c4cc;
      border-radius: 4px;
      &:hover {
        background: #909399;
      }
    }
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

.ph-table,
.nh4-table {
  :deep(.el-input-number) {
    width: 100px;
  }

  :deep(th) {
    background: #f5f7fa;
  }
}

.titration-table {
  width: 100%;
  
  // 表格行悬停高亮 - 增强可读性
  :deep(.el-table__body tr:hover > td) {
    background-color: #ecf5ff !important;
  }
  
  // 斑马纹效果
  :deep(.el-table__body tr:nth-child(even) td) {
    background-color: #fafafa;
  }
  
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
  font-size: 11px;
  color: #606266;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  max-height: 2.8em;
}

.multi-line-header {
  line-height: 1.2;
  text-align: center;
  
  div {
    font-size: 11px;
  }
}

.special-label {
  font-size: 10px;
  color: #909399;
}

.calc-value {
  font-size: 12px;
  color: #303133;
  display: block;
  text-align: center;
  padding: 6px 4px;
}

:deep(.el-tree-node__content) {
  height: 36px;
}

:deep(.el-tree-node.is-current > .el-tree-node__content) {
  background-color: var(--el-color-primary-light-9);
}
</style>
