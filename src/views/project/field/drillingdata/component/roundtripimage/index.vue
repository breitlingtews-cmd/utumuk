<template>
  <div class="open-hole-container">

    <!-- 回尺现场记录弹窗 -->
    <el-dialog v-model="dialogRoundtripImage"  draggable
               center align-center
               destroy-on-close
               title="添加现场回次照片"
               class="new-endingInfo-dialog"
               :lock-scroll="false" :modal="false" width="450px">
      <div style="overflow: auto;">
        <el-form ref="newRoundtripInfoRef" title="回尺现场照片" style="overflow: auto"
                 :model="newRoundtripInfo"
                 :rules="roundtripInforules" label-width="100px" class="demo-ruleForm">
          <el-form-item label="回次照片" prop="imageUrl">
            <Attach   v-model:attachList="newRoundtripInfo.imageUrl"/>
          </el-form-item>

        </el-form>
      </div>
      <template #footer>
        <el-button type="primary" @click="addNewRoundtripImageInfo">确认</el-button>
        <!--            <el-button @click="resetForm('newRoundtripInfoRef')">重置</el-button>-->
        <el-button @click="dialogRoundtripImage=false">取消</el-button>
      </template>
    </el-dialog>

    <div class="add-button">
      <el-button type="warning" round @click="handleAdd" v-if="zkDesign && zkDesign.boreStatus === 1">添加回次现场照片
      </el-button>
    </div>
    <el-empty description="暂无记录" style="width: 100%" v-if="roundtripImageList.length === 0"></el-empty>

    <!-- 回尺记录 -->
    <div class="infoDiv">
      <el-collapse v-if="roundtripImageList.length > 0">
        <el-collapse-item v-for="(item, index) in roundtripImageList" :key="item.id">
          <template #title>
            <div style="width: 95%;">
              <el-descriptions>
                <el-descriptions-item label="序号">{{
                    `第${index+1}张/共${roundtripImageList.length}张`
                  }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
          <el-descriptions style="width: 95%">
            <el-descriptions-item label="附件">
              <Attach v-show="item.imageUrl" :readonly="true"  v-model:attachList="item.imageUrl"/>
            </el-descriptions-item>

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
import {addRoundTripImage, getLastRoundTrip, getRoundTripImageList} from "@/api/project/drillingdata/roundtrip.js";
import Attach from "@/components/Attach/index.vue";

const projectId = computed(() => useProjectStore().id)
const {proxy} = getCurrentInstance()
const {
  round_trip_type,
} = proxy.useDict("round_trip_type", "drilling_type", "dado_type", "drilling_tool_type")
const props = defineProps({
  boreholeId: String,
})
const dialogRoundtripImage = ref(false)
const roundtripInforules = {

}
const openHole = ref({})
const roundtripImageList = ref([])
const zkDesign = ref({})
const newRoundtripInfo = ref({
  id : null,
  boreholeId: props.boreholeId,
  imageUrl: null,
})
const rigList = ref([])
const newRoundtripInfoRef = ref(null)

const roundTripImageQueryParams = ref({
  pageNum: 1,
  boreholeId: props.boreholeId,
  pageSize:  99999,
})
const fetchRoundTripImage = () => {
  getRoundTripImageList(roundTripImageQueryParams.value).then((res) => {
    if (res.code === 200) {
      roundtripImageList.value = res.rows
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
  fetchRoundTripImage();
});


watch(() => roundtripImageList.value, (newValue, oldValue) => {
  console.log('回尺现场照片变化', newValue)
}, {deep: true,immediate: true})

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
  dialogRoundtripImage.value = true
}


const addNewRoundtripImageInfo = () => {
  newRoundtripInfoRef.value.validate((valid) => {
    if (valid) {
      newRoundtripInfo.value.boreholeId = props.boreholeId
      addRoundTripImage(newRoundtripInfo.value).then((res) => {
        if (res.code === 200) {
          proxy.$message({
            message: res.msg,
            type: 'success'
          })
          dialogRoundtripImage.value = false
          fetchRoundTripImage()
        }
      })
    }
  })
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
}
</style>
