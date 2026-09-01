<template>
  <div class="stratum-description-container">

    <!-- 取样记录 -->
    <el-dialog v-model="dialogSampling"
               draggable
               destroy-on-close
               center align-center
               class="new-endingInfo-dialog"
               :lock-scroll="false"
               :modal="false" title="取样记录" width="450px">
      <div style="overflow: auto; hegiht: 80%">
        <el-form :rules="newSmaplingrules" title="取样记录" style="overflow: auto" :model="newSmapling"
                 ref="newSmaplingRef" label-width="100px" class="demo-ruleForm">
          <el-form-item label="取样类型" prop="samplingType">
            <el-select v-model="newSmapling.samplingType" placeholder="请选择" clearable style="width: 80%"
                       @change="samplingTypeChange">
              <el-option v-for="item in sampling_type" :key="item.id" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="取样编号" prop="samplingCode">
            <el-input v-model="newSmapling.samplingCode" style="width: 80%"></el-input>
          </el-form-item>

          <el-form-item label="取样顶深" prop="topDepth" v-if="newSmapling.samplingType != '水样'">
            <el-input-number v-model="newSmapling.topDepth" style="width: 80%" :controls="false" :min="0"
                             :precision="2" :step="0.01"></el-input-number>
            米
          </el-form-item>

          <el-form-item label="取样底深" prop="bottomDepth">
            <el-input-number v-model="newSmapling.bottomDepth" style="width: 80%" :controls="false" :min="0"
                             :precision="2" :step="0.01"></el-input-number>
            米
          </el-form-item>
          <el-form-item label="取土类型" prop="soilSampleType" v-if="newSmapling.samplingType === '土样'">
            <el-select v-model="newSmapling.soilSampleType" placeholder="请选择" clearable style="width: 80%">
              <el-option v-for="item in soil_sample_type" :key="item.id" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="取水类型" prop="soilSampleType" v-if="newSmapling.samplingType === '水样'">
            <el-select v-model="newSmapling.waterSampleType" placeholder="请选择" clearable style="width: 80%">
              <el-option v-for="item in water_sample_type" :key="item.id" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="地层名称" prop="stratumName" v-if="newSmapling.samplingType !== '水样'">
            <el-input v-model="newSmapling.stratumName" style="width: 80%"></el-input>
            <el-tooltip content="匹配地层" placement="top" effect="light">
              <el-icon @click="matchingStratum">
                <Refresh/>
              </el-icon>
            </el-tooltip>
          </el-form-item>

          <el-form-item label="描述" prop="Description" v-if="newSmapling.samplingType !== '水样'">
            <el-input style="width: 80%" type="textarea" :rows="2" placeholder="请输入地层描述"
                      v-model="newSmapling.description">
            </el-input>
          </el-form-item>

          <el-form-item label="附件" prop="imageUrl" >
            <Attach  v-model:attachList="newSmapling.imageUrl"/>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button type="primary" @click="addNewSampling">确认</el-button>
        <el-button @click="dialogSampling=false">取消</el-button>
      </template>
    </el-dialog>

    <div class="add-button">
      <el-badge :value="pendingTemporaryCount" :hidden="pendingTemporaryCount <= 0" class="temporary-badge">
        <el-button type="primary" plain round @click="temporaryDialogRef?.openManage()">待转正式</el-button>
      </el-badge>
      <el-button type="warning" round @click="handleAdd" v-if="zkDesign && zkDesign.boreStatus === 1">添加取样记录
      </el-button>
    </div>
    <TemporarySamplingDialog
      v-if="projectId"
      ref="temporaryDialogRef"
      :project-id="projectId"
      :allow-create="false"
      default-sampling-type="土样"
      @changed="handleTemporaryChanged"
    />
    <el-empty description="暂无记录" style="width: 100%" v-if="SamplingList.length === 0"></el-empty>

    <!--  取样记录  -->
    <div class="infoDiv">
      <el-collapse v-if="SamplingList.length !== 0">
        <el-collapse-item v-for="item in SamplingList" :key="item.id">
          <template #title>
            <div style="width: 100%;">
              <el-descriptions >
                <el-descriptions-item label="取样类型">{{
                    item.samplingType
                  }}
                </el-descriptions-item>
                <el-descriptions-item label="样品编号">{{
                    item.samplingCode
                  }}
                </el-descriptions-item>
                <el-descriptions-item label="取样顶深">{{
                    item.topDepth
                  }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
          <el-descriptions>
            <el-descriptions-item label="取样底深">{{
                item.bottomDepth
              }}
            </el-descriptions-item>
            <el-descriptions-item label="取样工具" :span="3">{{ item.samplingTool }}</el-descriptions-item>
            <el-descriptions-item :span="3" label="样品描述">{{ item.description }}</el-descriptions-item>

            <el-descriptions-item :span="3" label="样品图片" class="image-label">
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
import {computed, getCurrentInstance, ref, watchEffect} from "vue";
import Attach from '@/components/Attach'
import UkUnionInput from '@/views/project/field/drillingdata/component/UkUnionInput';
import {addOpenHole, getOpenHole, getRigTree} from "@/api/project/drillingdata/openhole.js";
import {getZkDesign} from "@/api/project/drillingdata.js";
import useProjectStore from "@/store/modules/project.js";
import useUserStore from "@/store/modules/user.js";
import {
  addStratumDescription,
  getLatestBottomDepth,
  queryStandardStratumList
} from "@/api/project/drillingdata/stratumdescription.js";
import {addSampling, getSamplingList, matchStratum} from "@/api/project/drillingdata/sampling.js";
import {Refresh} from "@element-plus/icons-vue";
import TemporarySamplingDialog from "@/views/project/soiltest/processdata/components/TemporarySamplingDialog.vue";
import {getTemporarySamplingPendingCount} from "@/api/project/soiltest/temporarySampling.js";

const projectId = computed(() => useProjectStore().id)
const {proxy} = getCurrentInstance()
const {
  sampling_type,
  soil_sample_type,
  water_sample_type
} = proxy.useDict("sampling_type", "soil_sample_type", "water_sample_type")
const props = defineProps({
  boreholeId: String,
})
const stratumBottomDepthInfo = ref('')
const queryStratumList = ref([])
const dialogSampling = ref(false)
const innerVisible = ref(false)
const layerCode1 = ref('');
const layerCode2 = ref('');
const layerCode3 = ref('');
const newSmaplingrules = {
  samplingCode: [
    {required: true, message: '请输入样品编号', trigger: 'blur'}
  ],
  topDepth: [
    {required: true, message: '请输入顶层深度', trigger: 'blur'}
  ],
  bottomDepth: [
    {required: true, message: '请输入底层深度', trigger: 'blur'}
  ],

}


const SamplingList = ref([])
const zkDesign = ref({})
const newSmapling = ref({})
const rigList = ref([])
const newSmaplingRef = ref(null)
const temporaryDialogRef = ref(null)
const pendingTemporaryCount = ref(0)
const fetchSamplingList = () => {
  getSamplingList(props.boreholeId).then((res) => {
    if (res.code === 200) {
      SamplingList.value = res.rows
    }
  })

  getZkDesign(props.boreholeId).then((res) => {
    if (res.code === 200) {
      zkDesign.value = res.data
    }
  })
  loadPendingTemporaryCount()
}

const loadPendingTemporaryCount = () => {
  if (!projectId.value) {
    pendingTemporaryCount.value = 0
    return
  }
  getTemporarySamplingPendingCount(projectId.value).then((res) => {
    pendingTemporaryCount.value = Number(res.data?.total || 0)
  }).catch(() => {
    pendingTemporaryCount.value = 0
  })
}

const handleTemporaryChanged = () => {
  fetchSamplingList()
}

watchEffect(() => {
  if (!props.boreholeId) {
    return;
  }
  fetchSamplingList();
});


const handleAdd = () => {
  dialogSampling.value = true
/*  newSmapling.value = {
    samplingType: "土样",
    topDepth: 1,
    bottomDepth: 2,
    soilSampleType: "原状土样",//取土类型
  }*/
}

const resetForm = (refName) => {
  proxy.resetForm(refName)
}

const addNewSampling = () => {
  console.log(newSmapling.value)

  newSmaplingRef.value.validate((valid) => {
    if (valid) {
      newSmapling.value.boreholeId = props.boreholeId
      addSampling({
        ...newSmapling.value,
      }).then((res) => {
        if (res.code === 200) {
          proxy.$message({
            message: res.msg,
            type: 'success'
          })
          dialogSampling.value = false
          fetchSamplingList()
        }
      })
    }
  })
}
const handleChange = (value) => {
  newSmapling.value.rigId = value[1]
}
const samplingTypeChange = () => {
  if (newSmapling.value.samplingType === "土样") {
    newSmapling.value.waterSampleType = null
  } else if (newSmapling.value.samplingType === "岩样") {
    newSmapling.value.waterSampleType = null
    newSmapling.value.soilSampleType = null
  } else if (newSmapling.value.samplingType === "水样") {
    newSmapling.value.soilSampleType = null
    newSmapling.value.topDepth = 1
  }
}
const queryStratum = () => {
  innerVisible.value = true
  queryStandardStratumList(projectId.value).then((res) => {
    if (res.code === 200) {
      queryStratumList.value = res.rows
    }
  })
}

const matchingStratum = () => {
  console.log(newSmapling.value)
  if (newSmapling.value.topDepth === null || newSmapling.value.bottomDepth === null || newSmapling.value.bottomDepth <= newSmapling.value.topDepth) {
    proxy.$message({
      message: '请输入正确的深度',
      type: 'warning'
    })
    return;
  } else {
    newSmapling.value.boreholeId = props.boreholeId
    matchStratum(newSmapling.value).then((res) => {
      if (res.code === 200) {
        proxy.$message({
          message: '匹配成功',
          type: 'success'
        })
        newSmapling.value.stratumName = res.data.stratumName
        newSmapling.value.description = res.data.description
      }
    })
  }
}

const choseStratum = (row, column, event) => {
  newSmapling.value.stratumCode = row.layerCode;
  newSmapling.value.stratumName = row.layerName;
  newSmapling.value.stratumType = row.layerType;
  newSmapling.value.stratumColor = row.layerColor;
  newSmapling.value.stratumStatus = row.layerState;
  newSmapling.value.stratumHumidity = row.layerHumidity;
  newSmapling.value.weatheringDegree = row.weatheringDegree;
  newSmapling.value.completeness = row.layerCompleteness;
  newSmapling.value.hardness = row.layerHardness;
  newSmapling.value.description = row.layerDescription;
  const codeArr = row.layerCode.split('-')
  layerCode1.value = codeArr[0];
  layerCode2.value = codeArr[1];
  layerCode3.value = codeArr[2];
  innerVisible.value = false;
}

function parseImages(images) {
  return JSON.parse(images)
}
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
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
}

.temporary-badge {
  line-height: 1;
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
}
</style>
