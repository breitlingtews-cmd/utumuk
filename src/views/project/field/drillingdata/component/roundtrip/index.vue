<template>
  <div class="open-hole-container">

    <!-- 回尺记录弹窗 -->
    <el-dialog v-model="dialogRoundtrip"  draggable
               center align-center
               title="新增回尺记录"
               destroy-on-close
               class="new-endingInfo-dialog"
               :lock-scroll="false" :modal="false" >
      <div style="overflow: auto;">
        <el-form ref="newRoundtripInfoRef" title="回尺记录" style="overflow: auto"
                 :model="newRoundtripInfo"
                 :rules="roundtripInforules" label-width="100px" class="demo-ruleForm">

          <el-row>
            <el-col :span="12">
              <el-form-item label="工作类型" prop="roundTripType">
                <el-select v-model="newRoundtripInfo.roundTripType" placeholder="请选择" clearable style="width: 45%">
                  <el-option v-for="item in round_trip_type" :key="item.value" :label="item.label" :value="item.label">
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="护壁类型" prop="dadoType">
                <el-select v-model="newRoundtripInfo.dadoType" placeholder="请选择" style="width: 80%" clearable>
                  <el-option v-for="item in dado_type" :key="item.value" :label="item.label" :value="item.label">
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>


          <el-row>
            <el-col :span="12">
              <el-form-item label="起始深度" prop="startDepth">
                <el-input-number :disabled="true" v-model="newRoundtripInfo.startDepth" style="width: 45%"
                                 controls-position="right" :min="0" :precision="2" :step="0.1"></el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="终止深度" prop="endingDepth">
                <el-input-number v-model="newRoundtripInfo.endingDepth" style="width: 45%"
                                 controls-position="right" :min="0" :precision="2" :step="0.1"></el-input-number>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <el-form-item label="钻进类型" prop="drillingType">
                <el-select v-model="newRoundtripInfo.drillingType" placeholder="请选择" clearable style="width: 50%">
                  <el-option v-for="item in drilling_type" :key="item.value" :label="item.label" :value="item.label">
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="钻头型号" prop="drillingToolType">
                <el-select v-model="newRoundtripInfo.drillingToolType" placeholder="请选择" clearable
                           style="width: 50%">
                  <el-option v-for="item in drilling_tool_type" :key="item.value" :label="item.label" :value="item.label">
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <el-form-item label="钻杆长度" prop="drillPipeLength">
                <el-input-number v-model="newRoundtripInfo.drillPipeLength" style="width: 50%"
                                 controls-position="right" :min="0" :precision="2" :step="0.1"></el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="机上余尺" prop="drillPiperRemainLength">
                <el-input-number v-model="newRoundtripInfo.drillPiperRemainLength" style="width: 50%"
                                 controls-position="right" :min="0" :precision="2" :step="0.1"></el-input-number>
              </el-form-item>
            </el-col>
          </el-row>



          <el-row>
            <el-col :span="12">
              <el-form-item label="钻具直径" prop="drillingToolDiameter">
                <el-input-number v-model="newRoundtripInfo.drillingToolDiameter" style="width: 50%"
                                 controls-position="right" :min="0" :precision="2" :step="0.1"></el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="钻具长度" prop="drillingToolLength">
                <el-input-number v-model="newRoundtripInfo.drillingToolLength" style="width: 50%"
                                 controls-position="right" :min="0" :precision="2" :step="0.1"></el-input-number>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="24">
              <el-form-item label="钻进情况描述" prop="drillingDescription">
                <el-input style="width: 100%" type="textarea" :rows="2" placeholder="请输入障碍物描述"
                          v-model="newRoundtripInfo.drillingDescription">
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>



        </el-form>
      </div>
      <template #footer>
        <el-button type="primary" @click="addNewRoundtripInfo">确认</el-button>
        <!--            <el-button @click="resetForm('newRoundtripInfoRef')">重置</el-button>-->
        <el-button @click="dialogRoundtrip=false">取消</el-button>
      </template>
    </el-dialog>

    <div class="add-button">
      <el-button type="warning" round @click="handleAdd" v-if="zkDesign && zkDesign.boreStatus === 1">添加回次记录
      </el-button>
    </div>
    <el-empty description="暂无记录" style="width: 100%" v-if="roundtripList.length === 0"></el-empty>

    <!-- 回尺记录 -->
    <div class="infoDiv">
      <el-collapse v-if="roundtripList.length > 0">
        <el-collapse-item v-for="item in roundtripList" :key="item.id">
          <template #title>
            <div style="width: 95%;">
              <el-descriptions>
                <el-descriptions-item label="起始深度(米)">{{
                    item.startDepth
                  }}
                </el-descriptions-item>
                <el-descriptions-item label="终止深度(米)">{{
                    item.endingDepth
                  }}
                </el-descriptions-item>
                <el-descriptions-item label="回尺类型">{{
                    item.roundTripType
                  }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
          <el-descriptions style="width: 95%">
            <el-descriptions-item label="护壁类型">{{
                item.dadoType
              }}
            </el-descriptions-item>
            <el-descriptions-item label="钻进类型">{{ item.drillingType }}</el-descriptions-item>
            <el-descriptions-item label="钻杆长度">{{ item.drillPipeLength }}</el-descriptions-item>
            <el-descriptions-item label="机上余尺">{{ item.drillPiperRemainLength }}</el-descriptions-item>
            <el-descriptions-item label="钻具类型">{{ item.drillingToolType }}</el-descriptions-item>
            <el-descriptions-item label="钻具直径">{{ item.drillingToolDiameter }}</el-descriptions-item>
            <el-descriptions-item label="钻具长度" :span="3">{{ item.drillingToolLength }}</el-descriptions-item>

            <el-descriptions-item :span="3" label="钻进情况描述">{{ item.drillingDescription }}</el-descriptions-item>

          </el-descriptions>
        </el-collapse-item>
      </el-collapse>
    </div>

  </div>
</template>

<script setup>
import {defineProps} from "vue";
import {addOpenHole, getOpenHole, getRigTree} from "@/api/project/drillingdata/openhole.js";
import {getZkDesign} from "@/api/project/drillingdata.js";
import useProjectStore from "@/store/modules/project.js";
import useUserStore from "@/store/modules/user.js";
import {addRoundTrip, getLastRoundTrip, getRoundTripList} from "@/api/project/drillingdata/roundtrip.js";
import SvgIcon from "@/components/SvgIcon/index.vue";

const projectId = computed(() => useProjectStore().id)
const {proxy} = getCurrentInstance()
const {
  round_trip_type,
  drilling_type,
  dado_type,
  drilling_tool_type
} = proxy.useDict("round_trip_type", "drilling_type", "dado_type", "drilling_tool_type")
const props = defineProps({
  boreholeId: String,
})
const dialogRoundtrip = ref(false)
const roundtripInforules = {
  roundTripType: [
    {required: true, message: '请选择工作类型', trigger: 'blur'}
  ],
  startDepth: [
    {required: true, message: '请填写起始深度', trigger: 'blur'}
  ],
  endingDepth: [
    {required: true, message: '请填写终止深度', trigger: 'blur'}
  ],

}
const openHole = ref({})
const roundtripList = ref([])
const zkDesign = ref({})
const newRoundtripInfo = ref({})
const rigList = ref([])
const newRoundtripInfoRef = ref(null)
const fetchRoundTrip = () => {
  getRoundTripList(props.boreholeId).then((res) => {
    if (res.code === 200) {
      roundtripList.value = res.rows
      console.log(openHole.value)
    }
  })

  getZkDesign(props.boreholeId).then((res) => {
    if (res.code === 200) {
      zkDesign.value = res.data
    }
  })
}

watchEffect(() => {
  if (!props.boreholeId) {
    return;
  }
  fetchRoundTrip();
});

const getRigList = () => {
  if (!projectId.value) {
    return
  }
  getRigTree(projectId.value).then((res) => {
    if (res.code === 200) {
      rigList.value = res.rows
    }
  })
}
const handleAdd = () => {
  dialogRoundtrip.value = true
  getLatestRoundTrip()
}
const getLatestRoundTrip = () => {
  getLastRoundTrip(props.boreholeId).then((res) => {
    if (res.code === 200) {
      if (!res.data) {
        newRoundtripInfo.value = {
          startDepth: 0
        }
      } else {
        newRoundtripInfo.value = res.data
        newRoundtripInfo.value.id = null
        newRoundtripInfo.value.startDepth = res.data.endingDepth
      }

    }
  })
}
const resetForm = (refName) => {
  const startDepth = newRoundtripInfo.value.startDepth
  proxy.resetForm(refName)
  newRoundtripInfo.value.startDepth = startDepth
}

const addNewRoundtripInfo = () => {
  newRoundtripInfoRef.value.validate((valid) => {
    if (valid) {
      newRoundtripInfo.value.boreholeId = props.boreholeId
      addRoundTrip(newRoundtripInfo.value).then((res) => {
        if (res.code === 200) {
          proxy.$message({
            message: res.msg,
            type: 'success'
          })
          dialogRoundtrip.value = false
          fetchRoundTrip()
        }
      })
    }
  })
}
const handleChange = (value) => {
  newRoundtripInfo.value.rigId = value[1]
}
</script>

<style lang="scss" scoped>
.open-hole-container {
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
</style>
