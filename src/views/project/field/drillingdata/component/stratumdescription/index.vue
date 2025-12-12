<template>
  <div class="stratum-description-container">

    <!--地层描述弹窗  -->
    <el-dialog v-model="dialogStratumDescription"
               draggable
               center align-center
               destroy-on-close
               class="new-endingInfo-dialog"
               :lock-scroll="false"
               :modal="false" title="添加地层描述"
               @close="handleDialogClose">
      <el-dialog width="300px" style="cursor: pointer" v-model="innerVisible" append-to-body>
        <el-table @row-click="choseStratum" :show-header="false" :data="queryStratumList"
                  style="width: 100%; margin: 0">
          <el-table-column prop="layerCode" label="地层编号" width="130">
          </el-table-column>
          <el-table-column prop="layerName" label="地层名称" width="130">
          </el-table-column>
        </el-table>
      </el-dialog>
      <div style="overflow: auto;">
        <el-form ref="newStratumDescriptionRef" title="地层描述" style="overflow: auto"
                 :model="newStratumDescription" :rules="stratumDescriptionrules" label-width="100px"
                 class="demo-ruleForm">

          <el-row>
            <el-col :span="12">
              <el-form-item label="地层类型" prop="stratumType">
                <el-select v-model="newStratumDescription.stratumType" placeholder="请选择" clearable style="width: 50%"
                           @change="handleTypeChange">
                  <el-option v-for="item in layer_type" :key="item.id" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="地层编号" prop="layerCode">
                <el-input v-model="layerCode1" :disabled="isStandardLayerStronglyAssociated" style="width: 54px"></el-input>&nbsp;-&nbsp;<el-input
                  v-model="layerCode2" :disabled="isStandardLayerStronglyAssociated" style="width: 54px"></el-input>&nbsp;-&nbsp;<el-input
                  v-model="layerCode3" :disabled="isStandardLayerStronglyAssociated"
                  style="width: 54px"></el-input>

                <a href="javascript:void(0);" class="layerCode-choose" @click="queryStratum">选择</a>
              </el-form-item>
            </el-col>
          </el-row>
          

          <el-row>
            <el-col :span="12">
              <el-form-item label="地层名称" prop="stratumName">
                <el-select filterable allow-create v-model="newStratumDescription.stratumName" placeholder="请选择"
                           :disabled="isStandardLayerStronglyAssociated"
                           clearable
                           style="width: 50%">
                  <el-option v-for="item in layerNameList" :key="item.id" :label="item.label" :value="item.label">
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="层底深度" prop="stratumBottomDepth">
                <el-input-number :placeholder="stratumBottomDepthInfo" v-model="newStratumDescription.stratumBottomDepth"
                                 style="width: 50%" controls-position="right" :min="0" :precision="2"
                                 :step="0.01"></el-input-number>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <el-form-item label="地层成因" prop="geologicalOrigin">
                <el-select
                    style="width:50%"
                    clearable
                    filterable
                    allow-create
                    v-model="newStratumDescription.geologicalOrigin"
                    placeholder="请选择">
                  <el-option
                      v-for="item in layer_origin"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  >
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="是否变层" prop="stratumIsChange">
                <el-switch v-model="newStratumDescription.stratumIsChange" active-value="1" inactive-value="0">
                </el-switch>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <el-form-item label="地层年代" prop="geologicalEra">
                <el-select
                    style="width:50%"
                    clearable
                    filterable
                    allow-create
                    v-model="newStratumDescription.geologicalEra"
                    placeholder="请选择">
                  <el-option
                      v-for="item in layer_age"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  >
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row v-if="newStratumDescription.stratumType === '土层'">
            <el-col :span="12">
              <el-form-item label="颜色" prop="stratumColor" >
                <ukUnionInput style="width: 50%; " :options="layer_color"
                              v-model="newStratumDescription.stratumColor"></ukUnionInput>
              </el-form-item>
            </el-col>
            <el-col :span="12" v-show="false">
              <!-- 地层状态 -->
              <el-form-item label="状态" prop="stratumStatus" >
                <ukUnionInput style="width: 50%; " :options="layer_state"
                              v-model="newStratumDescription.stratumStatus"></ukUnionInput>
              </el-form-item>
            </el-col>

            <el-col :span="12">
              <!-- 密实度 -->
              <el-form-item label="密实度" prop="density" >
                <ukUnionInput style="width: 50%; " :options="layer_density"
                              v-model="newStratumDescription.density"></ukUnionInput>
              </el-form-item>
            </el-col>



          </el-row>
          
          <el-row>
            <el-col :span="12">
              <!-- 风化程度 -->
              <el-form-item label="风化程度" prop="weatheringDegree" v-if="newStratumDescription.stratumType === '岩层'">
                <ukUnionInput style="width: 50%;" :options="weathering_degree"
                              v-model="newStratumDescription.weatheringDegree"></ukUnionInput>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <!-- 完整程度 -->
              <el-form-item label="完整程度" prop="completeness" v-if="newStratumDescription.stratumType === '岩层'">
                <ukUnionInput style="width: 50%;" :options="layer_completeness"
                              v-model="newStratumDescription.completeness"></ukUnionInput>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <!-- 坚硬程度 -->
              <el-form-item label="坚硬程度" prop="hardness" v-if="newStratumDescription.stratumType === '岩层'">
                <ukUnionInput style="width: 50%; " :options="layer_hardness"
                              v-model="newStratumDescription.hardness"></ukUnionInput>
              </el-form-item>

            </el-col>
            <el-col :span="12">
              <!-- RQD -->
              <el-form-item label="RQD" prop="rockRqd" v-if="newStratumDescription.stratumType === '岩层'">
                <el-input-number v-model="newStratumDescription.rockRqd" style="width: 50%"
                                 controls-position="right" :min="0" :max="100" :precision="0" :step="1"></el-input-number>
                <span>%</span>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <!-- 湿度 -->
              <el-form-item label="湿度" prop="stratumHumidity" v-if="newStratumDescription.stratumType === '土层'">
                <ukUnionInput style="width: 50%;" :options="layer_humidity"
                              v-model="newStratumDescription.stratumHumidity"></ukUnionInput>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <!-- 采取率 -->
              <el-form-item label="取芯率" prop="recoveryRatio" v-if="newStratumDescription.stratumType === '岩层' || newStratumDescription.stratumType === '土层'">
                <el-input-number v-model="newStratumDescription.recoveryRatio" style="width: 50%"
                                 controls-position="right" :min="0" :max="100" :precision="0" :step="1"></el-input-number>
                <span>%</span>
              </el-form-item>
            </el-col>
          </el-row>



          <el-row v-if="newStratumDescription.stratumType === '空洞' &&(newStratumDescription.stratumName === '溶洞-半填充' ||newStratumDescription.stratumName === '溶洞-全填充')">
            <el-col :span="12">
              <el-form-item label="填充物名称" prop="fillerName">
                <el-input style="width: 60%"   placeholder="填充物名称"
                          v-model="newStratumDescription.fillerName">
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="填充物描述" prop="fillerDescription" >
                <el-input style="width: 60%" type="textarea" :rows="2" placeholder="填充物种类、状态"
                          v-model="newStratumDescription.fillerDescription">
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row v-if="newStratumDescription.stratumType === '土层'">
            <el-col :span="24">
              <!-- 可塑性 -->
              <el-form-item label="可塑性" prop="plasticity" >
                <ukUnionInput style="width: 50%; " :options="layer_plasticity"
                              v-model="newStratumDescription.plasticity"></ukUnionInput>
              </el-form-item>
            </el-col>
          </el-row>

<!--          <el-row v-if="newStratumDescription.stratumType !== '空洞'">-->
            <el-row >
            <el-col :span="24">
              <el-form-item label="描述" prop="Description" >
                <el-input style="width: 100%" type="textarea" :rows="2" placeholder="请输入地层描述"
                          v-model="newStratumDescription.description">
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>


          <el-row >
            <el-col :span="24">
              <el-form-item label="附件" prop="imageUrl" >
                <Attach  v-model:attachList="newStratumDescription.imageUrl"/>
              </el-form-item>
            </el-col>
          </el-row>



        </el-form>
      </div>
      <template #footer>
        <el-button type="primary" @click="addNewStratumDescription">确认</el-button>
        <el-button @click="handleCancel">取消</el-button>
      </template>
    </el-dialog>

    <div class="add-button">
      <el-button type="warning" round @click="handleAdd" v-if="zkDesign">添加地层描述
      </el-button>
    </div>
    <el-empty description="暂无记录" style="width: 100%" v-if="stratumDescriptionList.length === 0"></el-empty>

    <!-- 地层描述 -->
    <div class="infoDiv">
      <el-collapse v-if="stratumDescriptionList.length > 0">
        <el-collapse-item v-for="item in stratumDescriptionList" :key="item.id">
          <template #title>
            <div style="width: 95%;">
              <el-descriptions style="background: #f5f5f5">
                <el-descriptions-item label="地层编号">{{
                    item.stratumCode
                  }}
                </el-descriptions-item>
                <el-descriptions-item label="地层名称">{{
                    item.stratumName
                  }}
                </el-descriptions-item>
                <el-descriptions-item label="深度(米)">{{
                    item.stratumBottomDepth
                  }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
          <el-descriptions style="width: 95%">
            <el-descriptions-item  label="成因">{{
                item.geologicalOrigin
              }}
            </el-descriptions-item>
            <el-descriptions-item  v-if="item.stratumType == '土层'||item.stratumType === '岩层'" label="颜色">{{
                item.stratumColor
              }}
            </el-descriptions-item>
            <el-descriptions-item v-if="false" label="状态">{{
                item.stratumStatus
              }}
            </el-descriptions-item>

            <el-descriptions-item v-if="item.stratumType == '土层'" label="密实度">{{
                item.density
              }}
            </el-descriptions-item>

            <el-descriptions-item v-if="item.stratumType == '土层'" label="可塑性">{{
                item.plasticity
              }}
            </el-descriptions-item>

            <el-descriptions-item v-if="item.stratumType == '土层'" label="湿度">{{
                item.stratumHumidity
              }}
            </el-descriptions-item>
            <el-descriptions-item v-if="item.stratumType == '土层'" :span="3" label="是否变层">{{
                item.stratumIsChange === 0 ? '否' : '是'
              }}
            </el-descriptions-item>
            <el-descriptions-item v-if="item.stratumType == '岩层'" label="风化程度">{{
                item.weatheringDegree
              }}
            </el-descriptions-item>
            <el-descriptions-item v-if="item.stratumType == '岩层'" label="完整程度">{{
                item.completeness
              }}
            </el-descriptions-item>
            <el-descriptions-item v-if="item.stratumType == '岩层'" label="坚硬程度">{{
                item.hardness
              }}
            </el-descriptions-item>
            <el-descriptions-item v-if="item.stratumType == '岩层'" label="RQD指数">{{
                `${item.rockRqd}%`
              }}
            </el-descriptions-item>
            <el-descriptions-item v-if="item.stratumType == '岩层' || item.stratumType == '土层'" :span="3" label="取芯率">{{
                item.recoveryRatio? `${item.recoveryRatio}%`: ''
              }}
            </el-descriptions-item>
            <el-descriptions-item v-if="item.stratumType == '空洞'" :span="3" label="填充物名称">{{
                item.fillerName
              }}
            </el-descriptions-item>
            <el-descriptions-item v-if="item.stratumType == '空洞'" :span="3" label="填充物描述">{{
                item.fillerDescription
              }}
            </el-descriptions-item>

            <el-descriptions-item :span="3" label="地层描述">{{ item.description }}</el-descriptions-item>
            <el-descriptions-item :span="3" label="地层描述图片" class="image-label">
<!--              <div class="image-info-div" v-if="item.imageUrl">-->
<!--                <div class="image-div" v-for="(el, index) in parseImages(item.imageUrl)" :key="index">-->
<!--                  <el-image :src="el" style="width: 60px;height: 60px"-->
<!--                            :previewSrcList="parseImages(item.imageUrl)"></el-image>-->
<!--                </div>-->
<!--              </div>-->
              <Attach :readonly="true" v-model:attachList="item.imageUrl"/>
            </el-descriptions-item>
          </el-descriptions>
        </el-collapse-item>
      </el-collapse>
    </div>

  </div>
</template>

<script setup>
import {defineProps} from "vue";
import UkUnionInput from '@/views/project/field/drillingdata/component/UkUnionInput';
import {addOpenHole, getOpenHole, getRigTree} from "@/api/project/drillingdata/openhole.js";
import {getZkDesign} from "@/api/project/drillingdata.js";
import useProjectStore from "@/store/modules/project.js";
import useUserStore from "@/store/modules/user.js";
import {
  addStratumDescription,
  getLatestBottomDepth,
  getStratumDescriptionList, queryStandardStratumList
} from "@/api/project/drillingdata/stratumdescription.js";
import Attach from '@/components/Attach'
const projectId = computed(() => useProjectStore().id)
const isStandardLayerStronglyAssociated = computed(() => useProjectStore().isStandardLayerStronglyAssociated)
const {proxy} = getCurrentInstance()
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
  layer_hardness,
  layer_density,
  layer_plasticity
} = proxy.useDict("layer_age", "layer_name_tu", "layer_name_yan", "layer_name_kd", "layer_type", "layer_color", "layer_state"
    , "layer_humidity", "layer_origin", "weathering_degree", "layer_completeness", "layer_hardness","layer_density","layer_plasticity")
const props = defineProps({
  boreholeId: String,
})
const stratumBottomDepthInfo = ref('')
const queryStratumList = ref([])
const dialogStratumDescription = ref(false)
const innerVisible = ref(false)
const layerCode1 = ref('');
const layerCode2 = ref('');
const layerCode3 = ref('');
const stratumDescriptionrules = {
  layerCode: [
    {
      validator: (rule, value, callback) => {
        const pattern2 = /^[a-zA-Z0-9]+$/;
        if (!layerCode1.value || !layerCode2.value || !layerCode3.value) {
          callback(new Error('所有地层编号字段均不能为空'));
        } else if (!pattern2.test(layerCode1.value) || !pattern2.test(layerCode2.value) || !pattern2.test(layerCode3.value)) {
          callback(new Error('所有地层编号必须为数字或字母'));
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
      validator: (rule, value, callback) => {
        if (newStratumDescription.value.startDepth >= newStratumDescription.value.endingDepth) {
          callback(new Error(stratumBottomDepthInfo.value));
        } else {
          callback();
        }
      }, trigger: 'blur'
    }
  ],

}
const openHole = ref({})
const layerNameList = ref(layer_name_tu)
const stratumDescriptionList = ref([])
const zkDesign = ref({})
const newStratumDescription = ref({})
const rigList = ref([])
const newStratumDescriptionRef = ref(null)

const fetchStratumDescriptionList = () => {
  getStratumDescriptionList(props.boreholeId).then((res) => {
    if (res.code === 200) {
      stratumDescriptionList.value = res.rows
    }
  })

  getZkDesign(props.boreholeId).then((res) => {
    if (res.code === 200) {
      zkDesign.value = res.data
    }
  })
}
const handleTypeChange = (type) => {
  console.log('type', type)
  if (type === '土层') {
    layerNameList.value = layer_name_tu.value
  } else if (type === '岩层') {
    layerNameList.value = layer_name_yan.value
  } else if (type === '空洞') {
    layerNameList.value = layer_name_kd.value
  }
}
watchEffect(() => {
  if (!props.boreholeId) {
    return;
  }
  fetchStratumDescriptionList();
});


const handleAdd = () => {
  console.log('isStandardLayerStronglyAssociated.value', isStandardLayerStronglyAssociated.value)
  dialogStratumDescription.value = true
  getLatestBottom()
}
const getLatestBottom = () => {
  getLatestBottomDepth(props.boreholeId).then((res) => {
    if (res.code === 200) {
      newStratumDescription.value.startDepth = res.data
    }
  })
}
const resetForm = (refName) => {
  proxy.resetForm(refName)
  layerCode1.value = '';
  layerCode2.value = '';
  layerCode3.value = '';
  selectedStandardStratumId.value = '';
  // 重置newStratumDescription对象的所有字段
  newStratumDescription.value = {
    stratumCode: '',
    stratumName: '',
    stratumType: '',
    stratumColor: '',
    stratumStatus: '',
    stratumHumidity: '',
    weatheringDegree: '',
    completeness: '',
    hardness: '',
    description: '',
    geologicalEra: '',
    geologicalOrigin: '',
    stratumBottomDepth: null,
    stratumIsChange: 0
  }
}

// 重置除深度外的所有字段
const resetFormExceptDepth = () => {
  // 保存当前的深度值
  const currentBottomDepth = newStratumDescription.value.stratumBottomDepth
  const currentStartDepth = newStratumDescription.value.startDepth
  
  // 重置表单验证状态
  if (newStratumDescriptionRef.value) {
    newStratumDescriptionRef.value.clearValidate()
  }
  
  // 重置layerCode
  layerCode1.value = '';
  layerCode2.value = '';
  layerCode3.value = '';
  selectedStandardStratumId.value = '';
  
  // 重置除深度外的所有字段
  newStratumDescription.value = {
    stratumCode: '',
    stratumName: '',
    stratumType: '',
    stratumColor: '',
    stratumStatus: '',
    stratumHumidity: '',
    weatheringDegree: '',
    completeness: '',
    hardness: '',
    description: '',
    geologicalEra: '',
    geologicalOrigin: '',
    stratumIsChange: 0,
    // 保留深度字段
    stratumBottomDepth: currentBottomDepth,
    startDepth: currentStartDepth
  }
}

const addNewStratumDescription = () => {
  // console.log(newStratumDescription.value)
  newStratumDescriptionRef.value.validate((valid) => {
    if (valid) {
      newStratumDescription.value.boreholeId = props.boreholeId
      if (isStandardLayerStronglyAssociated.value) {
        newStratumDescription.value.standardStratumId = selectedStandardStratumId.value
      }
      addStratumDescription({
        ...newStratumDescription.value,
        stratumCode: layerCode1.value + '-' + layerCode2.value + '-' + layerCode3.value
      }).then((res) => {
        if (res.code === 200) {
          proxy.$message({
            message: res.msg,
            type: 'success'
          })
          dialogStratumDescription.value = false
          resetFormExceptDepth() // 重置除深度外的字段
          fetchStratumDescriptionList()
        }
      })
    }
  })
}
const handleChange = (value) => {
  newStratumDescription.value.rigId = value[1]
}
const queryStratum = () => {
  innerVisible.value = true
  queryStandardStratumList(projectId.value).then((res) => {
    if (res.code === 200) {
      queryStratumList.value = res.rows
    }
  })
}

const selectedStandardStratumId = ref('')

const choseStratum = (row, column, event) => {
  // 先重置除深度外的表单数据，清除之前填入的内容
  resetFormExceptDepth()
  
  // 然后填入标准地层的数据
  newStratumDescription.value.stratumCode = row.layerCode;
  newStratumDescription.value.stratumName = row.layerName;
  newStratumDescription.value.stratumType = row.layerType;
  newStratumDescription.value.stratumColor = row.layerColor;
  newStratumDescription.value.stratumStatus = row.layerState;
  newStratumDescription.value.stratumHumidity = row.layerHumidity;
  newStratumDescription.value.weatheringDegree = row.weatheringDegree;
  newStratumDescription.value.completeness = row.layerCompleteness;
  newStratumDescription.value.hardness = row.layerHardness;
  newStratumDescription.value.description = row.layerDescription;
  newStratumDescription.value.geologicalEra = row.layerAge;
  newStratumDescription.value.geologicalOrigin = row.layerOrigin;
  const codeArr = row.layerCode.split('-')
  layerCode1.value = codeArr[0];
  layerCode2.value = codeArr[1];
  layerCode3.value = codeArr[2];
  innerVisible.value = false;
  selectedStandardStratumId.value = row.id
}

function parseImages(images) {
  return JSON.parse(images)
}

const handleDialogClose = () => {
  // 对话框关闭时不重置数据，保持用户输入的内容
}

const handleCancel = () => {
  dialogStratumDescription.value = false;
  // 取消时不重置数据，保持用户输入的内容
};
</script>

<style lang="scss" scoped>
.stratum-description-container {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  gap: 30px;
}

.add-button {
  margin-top: 10px;
  width: 60px;
}

.infoDiv .infoHeader {
  flex-direction: row;
  background-color: #fff;
}

.infoDiv {
  float: left;
  text-align: center;
  height: calc(100% - 210px);
  width: 100%;
  /* overflow: auto; */
}

:deep .title-width .el-descriptions .el-descriptions__body .el-descriptions__table .el-descriptions__cell {
  width: 30%;
}

:deep .el-descriptions__cell {
  padding-bottom: 0px !important;
  font-size: 16px !important;
  color: #353535 !important;
  font-family: PingFang SC-Medium, PingFang SC;
}

:deep .el-descriptions__table {
  flex-wrap: nowrap;

}

:deep .el-descriptions__body .el-descriptions__table .el-descriptions__table {
  text-align: center;
}

:deep .el-collapse-item.is-active .el-descriptions__label:not(.is-bordered-label) {
  color: rgba(53, 53, 53, 0.5) !important;
}

:deep .el-collapse-item .el-descriptions__label:not(.is-bordered-label) {
  color: #353535 !important;
}

:deep .el-collapse-item__header.is-active {
  background: #F2F2F2;
}

:deep .el-collapse-item__header.is-active .el-descriptions .el-descriptions__body .el-descriptions__table .el-descriptions__cell {
  background: #F2F2F2;
  color: rgba(53, 53, 53, 0.5) !important;
}
:deep(.new-endingInfo-dialog){
  border-radius: 12px;
  width: 65%;
  min-width: 720px;
  max-width: 840px;

}

.layerCode-choose{
  margin-left: 5px;
  color: var(--el-color-primary)
}
</style>
