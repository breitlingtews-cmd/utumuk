<template>
  <div class="base-container-out">
    <div class="base-container-in">
      <!--地层修改和合并弹窗  -->
      <el-dialog v-model="dialogStratumDescription" :modal="false" :title="formType==='edit'? '修改地层':'合并地层'"
                 width="450px">
        <div style="overflow: auto; height: 80%">
          <el-form ref="newStratumDescriptionRef" title="地层描述" style="overflow: auto"
                   :model="newStratumDescription" :rules="stratumDescriptionRules" label-width="100px"
                   class="demo-ruleForm">
            <el-form-item label="地层类型" prop="stratumType">
              <el-select filterable allow-create v-model="newStratumDescription.stratumType" placeholder="请选择"
                         clearable style="width: 60%"
                         @change="handleTypeChange">
                <el-option v-for="item in layerTypeList" :key="item.id" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="地层编号" prop="layerCode">
              <el-input v-model="layerCode1"
                        style="width: 54px"></el-input>&nbsp;-&nbsp;<el-input
                v-model="layerCode2" style="width: 54px"></el-input>&nbsp;-&nbsp;<el-input
                v-model="layerCode3"
                style="width: 54px"></el-input>

            </el-form-item>

            <el-form-item label="地层名称" prop="stratumName">
              <el-select filterable allow-create v-model="newStratumDescription.stratumName" placeholder="请选择"
                         clearable
                         style="width: 60%">
                <el-option v-for="item in layerNameList" :key="item.id" :label="item.label" :value="item.label">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="地层年代" prop="geologicalEra">
              <el-select filterable allow-create v-model="newStratumDescription.geologicalEra" placeholder="请选择"
                         clearable
                         style="width: 60%">
                <el-option v-for="item in layerAgeList" :key="item.id" :label="item.label" :value="item.label">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="地质成因" prop="geologicalOrigin">
              <el-select filterable allow-create v-model="newStratumDescription.geologicalOrigin" placeholder="请选择"
                         clearable
                         style="width: 60%">
                <el-option v-for="item in layerOriginList" :key="item.id" :label="item.label" :value="item.label">
                </el-option>
              </el-select>
            </el-form-item>
            <!--            <el-form-item label="层底深度" prop="stratumBottomDepth">
                          <el-input-number v-model="newStratumDescription.stratumBottomDepth"
                                           style="width: 60%" controls-position="right" :min="0" :precision="2"
                                           :step="0.1"></el-input-number>
                        </el-form-item>-->
            <el-form-item label="层深">
              <el-input v-model="stratumDepth"
                        disabled
                        style="width: 60%"/>
            </el-form-item>
            <!--            <el-form-item label="是否变层" prop="stratumIsChange">
                          <el-switch v-model="newStratumDescription.stratumIsChange" active-value="1" inactive-value="0">
                          </el-switch>
                        </el-form-item>

                        <el-form-item label="填充物名称" prop="fillerName" v-if="newStratumDescription.stratumType === '空洞' &&
                        (newStratumDescription.stratumName === '溶洞-半填充' ||
                          newStratumDescription.stratumName === '溶洞-全填充')
                        ">

                        </el-form-item>

                        <el-form-item label="填充物描述" prop="fillerDescription" v-if="newStratumDescription.stratumType === '空洞' &&
                        (newStratumDescription.stratumName === '溶洞-半填充' ||
                          newStratumDescription.stratumName === '溶洞-全填充')
                        ">
                          <el-input style="width: 60%" type="textarea" :rows="2" placeholder="填充物种类、状态"
                                    v-model="newStratumDescription.fillerDescription">
                          </el-input>
                        </el-form-item>
                        <el-form-item label="颜色" prop="stratumColor" v-if="newStratumDescription.stratumType === '土层'">
                          &lt;!&ndash; <el-input
                            style="width: 50%"

                            v-model="newStratumDescription.stratumColor"
                          ></el-input> &ndash;&gt;
                          <ukUnionInput style="width: 50%; margin-left: 25%" :options="layer_color"
                                        v-model="newStratumDescription.stratumColor"></ukUnionInput>
                        </el-form-item>-->
            <!-- 地层状态 -->

            <el-form-item label="状态" prop="stratumStatus" v-if="newStratumDescription.stratumType === '土层'">
              <!--              <ukUnionInput style="width: 50%; margin-left: 25%" :options="layer_state"
                                          v-model="newStratumDescription.stratumStatus"></ukUnionInput>-->
              <el-select filterable allow-create v-model="newStratumDescription.stratumStatus" placeholder="请选择"
                         clearable
                         style="width: 60%">
                <el-option v-for="item in layerStateList" :key="item.id" :label="item.label" :value="item.label">
                </el-option>
              </el-select>
            </el-form-item>

            <!--            &lt;!&ndash; 湿度 &ndash;&gt;
                        <el-form-item label="湿度" prop="stratumHumidity" v-if="newStratumDescription.stratumType === '土层'">
                          <ukUnionInput style="width: 50%; margin-left: 25%" :options="layer_humidity"
                                        v-model="newStratumDescription.stratumHumidity"></ukUnionInput>
                        </el-form-item>
                        &lt;!&ndash; 风化程度 &ndash;&gt;
                        <el-form-item label="风化程度" prop="weatheringDegree" v-if="newStratumDescription.stratumType === '岩层'">
                          <ukUnionInput style="width: 50%; margin-left: 25%" :options="weathering_degree"
                                        v-model="newStratumDescription.weatheringDegree"></ukUnionInput>
                        </el-form-item>
                        &lt;!&ndash; 完整程度 &ndash;&gt;
                        <el-form-item label="完整程度" prop="completeness" v-if="newStratumDescription.stratumType === '岩层'">
                          <ukUnionInput style="width: 50%; margin-left: 25%" :options="layer_completeness"
                                        v-model="newStratumDescription.completeness"></ukUnionInput>
                        </el-form-item>
                        &lt;!&ndash; 坚硬程度 &ndash;&gt;
                        <el-form-item label="坚硬程度" prop="hardness" v-if="newStratumDescription.stratumType === '岩层'">
                          <ukUnionInput style="width: 50%; margin-left: 25%" :options="layer_hardness"
                                        v-model="newStratumDescription.hardness"></ukUnionInput>
                        </el-form-item>
                        &lt;!&ndash; RQD &ndash;&gt;
                        <el-form-item label="RQD" prop="rockRqd" v-if="newStratumDescription.stratumType === '岩层'">
                          <el-input-number v-model="newStratumDescription.rockRqd" style="width: 60%"
                                           controls-position="right" :min="0" :max="100" :precision="0" :step="1"></el-input-number>
                          <span>%</span>
                        </el-form-item>-->

            <!--            v-if="newStratumDescription.stratumType !== '空洞'"-->
            <el-form-item label="描述" prop="Description">
              <el-input style="width: 60%" type="textarea" :rows="2" placeholder="请输入地层描述"
                        v-model="newStratumDescription.description">
              </el-input>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="submitEditStratum">确认</el-button>
              <!--            <el-button @click="resetForm('newStratumDescriptionRef')">重置</el-button>-->
              <el-button @click="dialogStratumDescription=false">取消</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-dialog>

      <!--地层拆分弹窗  -->
      <el-dialog v-model="splitDialogVisible" :modal="false" title="拆分地层"
                 width="450px">
        <div style="overflow: auto; height: 80%">
          <el-form ref="newSplitStratumDescriptionRef" title="地层描述" style="overflow: auto"
                   :model="newSplitStratumDescription" :rules="splitStratumDescriptionRules" label-width="100px"
                   class="demo-ruleForm">
            <el-form-item label="层拆分值" prop="stratumBottomDepth">
              <el-input-number v-model="newSplitStratumDescription.stratumBottomDepth"
                               style="width: 60%" controls-position="right" :min="0" :precision="2"
                               :step="0.1"></el-input-number>
            </el-form-item>
            <el-form-item label="地层类型" prop="stratumType">
              <el-select filterable allow-create v-model="newSplitStratumDescription.stratumType" placeholder="请选择"
                         clearable
                         style="width: 60%"
                         @change="handleTypeChange">
                <el-option v-for="item in layerTypeList" :key="item.id" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="地层编号" prop="layerCode">
              <el-input v-model="layerCode1"
                        style="width: 54px"></el-input>&nbsp;-&nbsp;<el-input
                v-model="layerCode2" style="width: 54px"></el-input>&nbsp;-&nbsp;<el-input
                v-model="layerCode3"
                style="width: 54px"></el-input>

            </el-form-item>

            <el-form-item label="地层名称" prop="stratumName">
              <el-select filterable allow-create v-model="newSplitStratumDescription.stratumName" placeholder="请选择"
                         clearable
                         style="width: 60%">
                <el-option v-for="item in layerNameList" :key="item.id" :label="item.label" :value="item.label">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="地层年代" prop="geologicalEra">
              <el-select filterable allow-create v-model="newSplitStratumDescription.geologicalEra" placeholder="请选择"
                         clearable
                         style="width: 60%">
                <el-option v-for="item in layerAgeList" :key="item.id" :label="item.label" :value="item.label">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="地质成因" prop="geologicalOrigin">
              <el-select filterable allow-create v-model="newSplitStratumDescription.geologicalOrigin"
                         placeholder="请选择"
                         clearable
                         style="width: 60%">
                <el-option v-for="item in layerOriginList" :key="item.id" :label="item.label" :value="item.label">
                </el-option>
              </el-select>
            </el-form-item>


            <!-- 地层状态 -->
            <el-form-item label="状态" prop="stratumStatus" v-if="newSplitStratumDescription.stratumType === '土层'">
              <!--              <ukUnionInput style="width: 50%; margin-left: 25%" :options="layer_state"
                                          v-model="newStratumDescription.stratumStatus"></ukUnionInput>-->
              <el-select filterable allow-create v-model="newStratumDescription.stratumStatus" placeholder="请选择"
                         clearable
                         style="width: 60%">
                <el-option v-for="item in layerStateList" :key="item.id" :label="item.label" :value="item.label">
                </el-option>
              </el-select>
            </el-form-item>

            <!--            v-if="newSplitStratumDescription.stratumType !== '空洞'"-->
            <el-form-item label="描述" prop="Description">
              <el-input style="width: 60%" type="textarea" :rows="2" placeholder="请输入地层描述"
                        v-model="newSplitStratumDescription.description">
              </el-input>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="submitSplitStratum">确认</el-button>
              <!--            <el-button @click="resetForm('newStratumDescriptionRef')">重置</el-button>-->
              <el-button @click="splitDialogVisible=false">取消</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-dialog>
      <div class="container-title">
        <span class="value-color" style="font-size: 16px">外业数据调整</span>
        <div>
          <span class="label-color">项目编号：</span>
          <span class="value-color">{{ projectInfo.projectCode }}</span>
        </div>
        <div>
          <span class="label-color">项目名称：</span>
          <span class="value-color">{{ projectInfo.projectName }}</span>
        </div>
        <div>
          <span class="label-color">钻孔编号：</span>
          <span class="value-color">{{ borehole.boreholeCode }}</span>
        </div>
        <div class="right-buttons">
          <el-button type="success" @click="editStratum()">修改地层</el-button>
          <el-button type="success" @click="mergeStratum()">合并地层</el-button>
          <el-button type="success" @click="splitStratum()">拆分地层</el-button>
          <el-button type="primary" @click="cancelMerge()">取消合并</el-button>
          <el-button type="danger" @click="cancelAll()">取消全部</el-button>
          <el-button color="#626aef" @click="submitForm()">保存修改</el-button>
        </div>
      </div>
      <div class="my-container">
        <div class="container-left">
          <div class="bore-info">
            <el-form :inline="true" ref="formRef" :model="borehole" :rules="rules"
                     label-position="left"
                     label-width="120px">
              <el-form-item label="钻孔编号" prop="boreholeCode">
                <el-input style="width: 180px" v-model="borehole.boreholeCode"></el-input>
              </el-form-item>
              <el-form-item label="钻孔类型" prop="boreType">
                <el-select style="width: 180px" v-model="borehole.boreType" placeholder="请选择">

                  <el-option v-for="item in queryBoreTypes" :key="item.value" :label="item.label"
                             :value="item.value">
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="钻孔深度" prop="boreDepth">
                <el-input-number style="width: 180px" v-model="borehole.boreDepth"
                                 :controls="false"></el-input-number>
              </el-form-item>
              <el-form-item label="坐标系">
                <span style="width: 120px">EPSG:{{ borehole.epsg }}</span>

              </el-form-item>
              <el-form-item label="投影坐标北/纬度" prop="coordinateN">
                <el-input-number style="width: 180px" v-model="borehole.coordinateN"
                                 :controls="false"></el-input-number>
              </el-form-item>
              <el-form-item label="投影坐标东/经度" prop="coordinateE">
                <el-input-number style="width: 180px" v-model="borehole.coordinateE"
                                 :controls="false"></el-input-number>
              </el-form-item>
              <el-form-item label="技术要求" prop="boreRequireText">
                <el-input style="width: 180px" type="textarea" v-model="borehole.boreRequireText"></el-input>
              </el-form-item>
              <el-form-item v-if="!workingPoint" label="工点名称" prop="stationName">
                <el-input style="width: 180px" v-model="borehole.stationName"></el-input>
              </el-form-item>
              <!--              <el-form-item label="结构物型式" prop="structureType">
                              <el-input v-model="borehole.structureType"></el-input>
                            </el-form-item>-->
              <el-form-item>

                <!--                <el-button @click="dialogFormVisible = false">取消</el-button>-->
              </el-form-item>
            </el-form>
          </div>
          <div class="stratum-info">
            <div class="title">
              <div style="display: flex;align-items: center">
                <el-icon color="#ff0000">
                  <WarnTriangleFilled/>
                </el-icon>
                <span class="red-font">请选择需要合并的记录，层深必须是连续的</span>
              </div>
              <div>
                <el-checkbox v-model="showOriginalRecords" label="显示原始数据"/>
              </div>
            </div>
            <div class="uk_pagination_table">
              <el-table
                  show-overflow-tooltip
                  stripe
                  :data="tableData"
                  :row-class-name="rowClassName"
                  @selection-change="handleSelectionChange"
                  class="stratum-table"
                  highlight-current-row
              >
                <!--                row-class-name="disabled-row"-->
                <el-table-column align="center" type="selection" width="45"
                                 :selectable="isSelectable"></el-table-column>
                <el-table-column
                    align="center"
                    label="地层深度"
                    width="100"
                    :formatter="depthFormatter">
                </el-table-column>
                <el-table-column align="center" prop="stratumCode" label="地层编号" width="100">
                </el-table-column>
                <el-table-column prop="stratumType" align="center" label="地层类型" width="100">
                </el-table-column>
                <el-table-column prop="stratumName" align="center" label="地层名称" width="120">
                </el-table-column>
                <el-table-column align="center" prop="geologicalEra" label="地层年代" width="150">
                </el-table-column>
                <el-table-column align="center" prop="geologicalOrigin" label="地质成因" width="120">
                </el-table-column>
                <!--                <el-table-column align="center" prop="layerColor" label="颜色" width="100">
                                </el-table-column>-->

                <el-table-column align="center" prop="stratumStatus" label="状态" width="100">
                </el-table-column>
                <!--                <el-table-column align="center" prop="layerHumidity" label="湿度" width="100">
                                </el-table-column>-->
                <!--                <el-table-column
                                    prop="weatheringDegree"
                                    label="风化程度"
                                    width="90"
                                    align="center"
                                >
                                </el-table-column>
                                <el-table-column
                                    prop="layerCompleteness"
                                    label="完整程度"
                                    width="90"
                                    align="center"
                                >
                                </el-table-column>
                                <el-table-column align="center" prop="layerHardness" label="坚硬程度" width="90">
                                </el-table-column>-->
                <el-table-column align="center" prop="description" label="地层描述">
                </el-table-column>
              </el-table>
            </div>
            <div class="my-pagination">
              <pagination
                  :pagerCount="5"

                  :total="totalNum"
                  v-model:page="currentPage"
                  v-model:limit="pageSize"
                  @pagination="fetchAdjustStratumList"/>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import useProjectStore from "@/store/modules/project";
import {useRoute} from 'vue-router';
import {getZkDesign} from "@/api/project/drillingdata.js";
import {
  updateDesign,
} from "@/api/project/prepare/drillingdesign.js";
import {ElMessage, ElMessageBox} from "element-plus";
import {WarnTriangleFilled} from "@element-plus/icons-vue";
import {getZkMeasureList} from "@/api/project/prepare/drillingmeasure.js";
import {
  cancelAllOperation,
  cancelMergeNyStratum,
  editNyStratum,
  getNyStratum,
  getNyStratumDescriptionList, mergeNyStratum, splitNyStratum
} from "@/api/project/inside/insidestratumdescription.js";
import UkUnionInput from "@/views/project/field/drillingdata/component/UkUnionInput/index.vue";
import {addStratumDescription} from "@/api/project/drillingdata/stratumdescription.js";

const {proxy} = getCurrentInstance() // 获取组件实例
const {borehole_type} = proxy.useDict('borehole_type'); // 从字典中获取钻孔类型数据
const queryBoreTypes = ref(borehole_type); // 响应式地引用钻孔类型数据
const projectInfo = ref(useProjectStore().projectInfo)
const borehole = ref({})
const workingPoint = useProjectStore().singlePointMultiPoint;
const dialogStratumDescription = ref(false)
const splitDialogVisible = ref(false)
const newStratumDescriptionRef = ref(null)
const newSplitStratumDescriptionRef = ref(null)
const newStratumDescription = ref({})
const newSplitStratumDescription = ref({})
// 获取路由实例
const route = useRoute();
const boreholeId = ref(route.query.id)
const formRef = ref(null);
const layerCode1 = ref('');
const layerCode2 = ref('');
const layerCode3 = ref('');
const showOriginalRecords = ref(false)
const stratumDepth = computed(() => `${newStratumDescription.value?.stratumTopDepth}-${newStratumDescription.value?.stratumBottomDepth}`)
const {
  layer_age,
  layer_name_tu,
  layer_name_yan,
  layer_name_kd,
  layer_type,
  layer_color,
  layer_state,
  layer_humidity,
  layer_origin,
  weathering_degree,
  layer_completeness,
  layer_hardness
} = proxy.useDict("layer_age", "layer_name_tu", "layer_name_yan", "layer_name_kd", "layer_type", "layer_color", "layer_state"
    , "layer_humidity", "layer_origin", "weathering_degree", "layer_completeness", "layer_hardness")
const layerNameList = ref([])
const layerAgeList = ref([])
const layerTypeList = ref([])
const layerStateList = ref([])
const layerOriginList = ref([])


const stratumDescriptionRules = {
  layerCode: [
    {
      validator: (rule, value, callback) => {
        if (!layerCode1.value || !layerCode2.value || !layerCode3.value) {
          callback(new Error('所有地层编号字段均不能为空'));
        } else if (!/^[0-9]+$/.test(layerCode1.value) || !/^[0-9]+$/.test(layerCode2.value) || !/^[0-9]+$/.test(layerCode3.value)) {
          callback(new Error('所有地层编号必须为数字'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ],
  stratumType: [
    {required: true, message: '请选择地层类型', trigger: 'blur'}
  ],
  stratumName: [
    {required: true, message: '请输入选择地层名称', trigger: 'blur'}
  ],
  stratumBottomDepth: [
    {
      required: true,
      validator: (rule, value, callback) => {
        if (newStratumDescription.value.startDepth >= newStratumDescription.value.endingDepth) {
          callback(new Error("底深必须大于顶深"));
        } else {
          callback();
        }
      }, trigger: 'blur'
    }
  ]
}

const splitStratumDescriptionRules = {
  layerCode: [
    {
      validator: (rule, value, callback) => {
        if (!layerCode1.value || !layerCode2.value || !layerCode3.value) {
          callback(new Error('所有地层编号字段均不能为空'));
        } else if (!/^[0-9]+$/.test(layerCode1.value) || !/^[0-9]+$/.test(layerCode2.value) || !/^[0-9]+$/.test(layerCode3.value)) {
          callback(new Error('所有地层编号必须为数字'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ],
  stratumType: [
    {required: true, message: '请选择地层类型', trigger: 'blur'}
  ],
  stratumName: [
    {required: true, message: '请输入选择地层名称', trigger: 'blur'}
  ],
  stratumBottomDepth: [
    {required: true, message: '请填写拆分值', trigger: 'blur'}
  ]
}

// 验证规则
const rules = reactive({
  boreholeCode: [
    {required: true, message: '请输入钻孔编号', trigger: 'blur'}
  ],
  boreType: [
    {required: true, message: '请选择钻孔类型'}
  ]
  // 其他字段的验证规则可以在这里添加
});
const currentPage = ref(1)
const pageSize = ref(10)
const totalNum = ref(0)
const selectedIds = ref([])
const selectedStratums = ref([])
const tableData = ref([])
const formType = ref('edit')
// {stratumCode:1},{stratumCode:1},{stratumCode:1},{stratumCode:1}
onMounted(() => {
  fetchData()
})
const fetchData = async () => {
  await fetchDesign()
  await fetchAdjustStratumList()
}

const fetchDesign = async () => {
  let res = await getZkDesign(boreholeId.value)
  if (res.code === 200) {
    borehole.value = res.data
  }
}

const fetchAdjustStratumList = async () => {
  /*  getZkMeasureList(projectId.value, queryPamas.value, currentPage.value, pageSize.value).then((res) => {
      if (res.code === 200) {
        tableData.value = res.rows
        totalNum.value = res.total
      }
    })*/

  let res = await getNyStratumDescriptionList({
    boreholeId: boreholeId.value,
    pageNum: currentPage.value,
    pageSize: pageSize.value,
    showOriginalRecords: showOriginalRecords.value
  })
  if (res.code === 200) {
    tableData.value = res.rows
    totalNum.value = res.total
  }
}

// 使用 watch 函数监控 showOriginalRecords 的变化
watch(showOriginalRecords, (newValue, oldValue) => {

  // 根据 showOriginalRecords 的新值执行相应的逻辑
  // if (newValue) {
  //   console.log("显示原始记录");
  // } else {
  //   console.log("隐藏原始记录");
  // }
  fetchAdjustStratumList()
});

// 表单提交逻辑
const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      updateDesign(borehole.value)
          .then(res => {
            ElMessage.success(res.msg);
            fetchDesign()
          })
          .catch(error => {
            ElMessage.error(error);
          })
    } else {
      ElMessage.error('表单数据有误，请检查!');
    }
  });
};
const handleSelectionChange = (data) => {
  // 使用 map() 方法从每个对象中提取 id，并更新 selectedIds 的值
  selectedIds.value = data.map(item => item.id);
  selectedStratums.value = data
}

function depthFormatter(row, column) {
  // 格式化地层深度显示为 "5.00-6.00"
  const topDepth = row.stratumTopDepth.toFixed(2);
  const bottomDepth = row.stratumBottomDepth.toFixed(2);
  return `${topDepth} - ${bottomDepth}`;
}

const handleTypeChange = (type) => {
  console.log('type', type)
  // if (type === '土层') {
  //   layerNameList.value = layer_name_tu.value
  // } else if (type === '岩层') {
  //   layerNameList.value = layer_name_yan.value
  // } else if (type === '空洞') {
  //   layerNameList.value = layer_name_kd.value
  // }
}

async function editStratum() {
  if (selectedIds.value.length !== 1) {
    ElMessage.warning('请选择一行数据进行编辑')
    return
  }
  // 更新选择框内的值
  updateLists()
  formType.value = 'edit'
  dialogStratumDescription.value = true
  let res = await getNyStratum(selectedIds.value[0])
  if (res.code === 200) {
    newStratumDescription.value = res.data
    const codeArr = res.data.stratumCode.split('-')
    layerCode1.value = codeArr[0] ? codeArr[0] : '';
    layerCode2.value = codeArr[1] ? codeArr[1] : '';
    layerCode3.value = codeArr[2] ? codeArr[2] : '';
  }
}

async function mergeStratum() {
  if (selectedIds.value.length < 2) {
    ElMessage.warning('请至少选择两行数据进行合并')
    return
  }
  // 更新选择框内的值
  updateLists()
  formType.value = 'merge'
  dialogStratumDescription.value = true

  newStratumDescription.value = {...selectedStratums.value[0]}
  newStratumDescription.value.id = null
  // 拼接所有对象的 description 属性
  const combinedDescription = selectedStratums.value
      .map(stratum => stratum.description)
      .join(' ');

  // 设置 newStratumDescription.value 的 description 属性
  newStratumDescription.value.description = combinedDescription;
  const codeArr = selectedStratums.value[0].stratumCode.split('-')
  layerCode1.value = codeArr[0] ? codeArr[0] : '';
  layerCode2.value = codeArr[1] ? codeArr[1] : '';
  layerCode3.value = codeArr[2] ? codeArr[2] : '';
  // 步骤3：设置 newStratumDescription.value 的 stratumBottomDepth 为最后一个对象的 stratumBottomDepth
  if (selectedStratums.value.length > 0) {
    newStratumDescription.value.stratumBottomDepth = selectedStratums.value[selectedStratums.value.length - 1].stratumBottomDepth;
  }
  newStratumDescription.value.mergeSourceIds = selectedIds.value.join(',')
}

const cancelMerge = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要取消合并的地层')
    return
  }
  ElMessageBox.confirm('您确定要取消已选择的合并记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    let res = await cancelMergeNyStratum(selectedIds.value)
    if (res.code === 200) {
      ElMessage.success(res.msg)
      await fetchAdjustStratumList()
    }
  }).catch(() => {
  });
}

const cancelAll = () => {

  ElMessageBox.confirm('您确定要取消全部操作吗？<br><span style="font-size: 12px; color: grey;">取消全部则所有记录都将还原为原始记录，请谨慎操作！</span>', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    dangerouslyUseHTMLString: true  // 允许消息文本作为HTML解析
  }).then(async () => {
    let res = await cancelAllOperation(boreholeId.value)
    if (res.code === 200) {
      ElMessage.success(res.msg)
      await fetchAdjustStratumList()
    }
  }).catch(() => {
  });
}

function splitStratum() {
  if (selectedIds.value.length !== 1) {
    ElMessage.warning('拆分信息只可勾选一条记录！')
    return
  }
  // 更新选择框内的值
  updateLists()
  splitDialogVisible.value = true

  newSplitStratumDescription.value = {...selectedStratums.value[0]}
  newSplitStratumDescription.value.stratumBottomDepth = null

  const codeArr = selectedStratums.value[0].stratumCode.split('-')
  layerCode1.value = codeArr[0] ? codeArr[0] : '';
  layerCode2.value = codeArr[1] ? codeArr[1] : '';
  layerCode3.value = codeArr[2] ? codeArr[2] : '';

}


const submitEditStratum = () => {

  newStratumDescriptionRef.value.validate((valid) => {
    if (valid) {
      if (formType.value === 'edit') {
        editNyStratum({
          ...newStratumDescription.value,
          stratumCode: layerCode1.value + '-' + layerCode2.value + '-' + layerCode3.value
        }).then((res) => {
          if (res.code === 200) {
            proxy.$message({
              message: res.msg,
              type: 'success'
            })
            dialogStratumDescription.value = false
            fetchAdjustStratumList()
          }
        })
      } else {
        mergeNyStratum({
          ...newStratumDescription.value,
          stratumCode: layerCode1.value + '-' + layerCode2.value + '-' + layerCode3.value
        }).then((res) => {
          if (res.code === 200) {
            proxy.$message({
              message: res.msg,
              type: 'success'
            })
            dialogStratumDescription.value = false
            fetchAdjustStratumList()
          }
        })
      }

    }
  })
}


const submitSplitStratum = () => {

  newSplitStratumDescriptionRef.value.validate((valid) => {
    if (valid) {
      splitNyStratum({
        ...newSplitStratumDescription.value,
        stratumCode: layerCode1.value + '-' + layerCode2.value + '-' + layerCode3.value
      }).then((res) => {
        if (res.code === 200) {
          proxy.$message({
            message: res.msg,
            type: 'success'
          })
          splitDialogVisible.value = false
          fetchAdjustStratumList()
        }
      })


    }
  })
}

// 定义行是否可选的函数
function isSelectable(row, index) {
  return row.isMerged !== -1; // 如果 IsMerged 为 -1，则不可选
}

function rowClassName({row}) {
  if (row.isMerged === -1) {
    return 'disabled-row';  // 返回应用于这一行的 CSS 类
  }
  return '';
}

// 方法用于更新所有选择框的值列表
function updateLists() {
  layerTypeList.value = createUniqueList(selectedStratums.value, 'stratumType');
  layerNameList.value = createUniqueList(selectedStratums.value, 'stratumName');
  layerAgeList.value = createUniqueList(selectedStratums.value, 'geologicalEra');
  layerOriginList.value = createUniqueList(selectedStratums.value, 'geologicalOrigin');
  layerStateList.value = createUniqueList(selectedStratums.value, 'stratumStatus');
}

// 辅助函数用于去重和过滤空值
function createUniqueList(items, valueKey) {
  const uniqueValues = new Map();
  items.forEach(item => {
    const value = item[valueKey];
    if (value && !uniqueValues.has(value)) {
      uniqueValues.set(value, {
        id: item.id,
        label: value,
        value: value
      });
    }
  });
  return Array.from(uniqueValues.values());
}
</script>

<style lang="scss" scoped>
.container-title {
  display: flex;
  gap: 25px;
  height: 70px;
  padding: 20px;
  align-items: center;
  border-bottom: 1px solid #f5f5f5;

  .label-color {
    color: #999999;
  }

  .value-color {
    color: #000000;
  }

  .right-buttons {
    display: flex;
    gap: 5px;
    margin-left: auto; /* 将这个元素推到最右侧 */
  }
}

.my-container {
  display: flex;
  width: 100%;
  height: calc(100% - 70px);
  padding: 20px;
}

.container-left {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
}

.bore-info {
  display: flex;
  //flex: 0 0 auto; /* 保持 bore-info 的高度自适应内容 */
}

.stratum-info {
  display: flex;
  flex-direction: column;
  //height: 100%;
  flex-grow: 1;

  //background: black;

  .title {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .red-font {
    color: #ff0000;
    font-size: 12px;
  }
}

.uk_pagination_table {
  //margin-top: 20px;
  width: 100%;
  height: 0;
  flex-grow: 1; /* 填充除分页条之外的所有剩余空间 */
  overflow: auto;
}

/*.uk_pagination ::v-deep .el-pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 32px;
  background: #f5f7fa;
  border-radius: 49px 49px 49px 49px;
}

!* 选中高亮样式 开始*!
.stratum-table ::v-deep .el-table__body-wrapper table .current-row td {
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 800;

  color: #FD6C40;
  background-color: #F5F7FA;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
}

.stratum-table ::v-deep .el-table__body-wrapper table .current-row {
  background-color: #ecf5ff;
  !* background-color: #F5F7FA; *!
  opacity: 1;
}

!* 选中高亮样式 收尾*!


!* 表样式开始 *!
.uk_pagination_table ::v-deep .el-table__header-wrapper table tr {
  background: #f5f7fa;
}

.uk_pagination_table ::v-deep .el-table__header-wrapper table tr th {
  height: 48px;
  padding: 0px;
  !* text-align: center; *!
  font-size: 14px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: rgba(3, 2, 41, 0.5);
  line-height: 16px;
  -webkit-background-clip: text;

  border: none;
}

.uk_pagination_table ::v-deep .el-table__header-wrapper table tr th div {
  height: 24px;
  margin: 12px 0px;
  border-right: 1px solid #d9d9d9;
}

.uk_pagination_table ::v-deep .el-table__header-wrapper table tr th:nth-child(14) div {
  height: 24px;
  margin: 12px 0px;
  border-right: 0px;
}*/

</style>
