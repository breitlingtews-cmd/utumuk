<template>
  <div class="open-hole-container">

    <!-- 开孔弹窗 -->
    <el-dialog v-model="dialogopenHole"
               draggable
               center align-center
               class="new-openHole-dialog"
               :lock-scroll="false"
               :modal="false" width="450px">
      <div style="overflow: auto; height: 80%">
        <el-form ref="NewOpenHoleRef" style="overflow: auto" :model="newOpenHoleInfo" :rules="OpenHoleInforules"
                 label-width="100px" class="demo-ruleForm">
          <el-form-item label="选择钻机" prop="rigId">
            <!-- <el-select v-model="newOpenHoleInfo.rigCode" placeholder="请选择" > -->

            <el-cascader v-model="newOpenHoleInfo.rigId" @visible-change="getRigList" @change="handleChange"
                         :options="rigList" :show-all-levels="false" style="width: 160px">
            </el-cascader>

            <!-- <el-option
                v-for="item in rigList"
                :key="item.id"
                :label="item.drillingRigCode"
                :value="item.drillingRigCode"
              >
              </el-option> -->
            <!-- </el-select> -->
          </el-form-item>

          <el-form-item label="是否偏移" prop="isDeviation">
            <el-switch v-model="newOpenHoleInfo.isDeviation" active-value="1" inactive-value="0">
            </el-switch>
          </el-form-item>

          <el-form-item label="偏移方位" prop="deviationAzimuth" v-if="newOpenHoleInfo.isDeviation == 1">
            <el-input v-model="newOpenHoleInfo.deviationAzimuth" style="width: 70%"
                      placeholder="请输入偏移方位"></el-input>
          </el-form-item>

          <el-form-item label="偏移距离(米)" prop="deviationAzimuth" v-if="newOpenHoleInfo.isDeviation == 1">
            <el-input-number style="width: 70%" v-model="newOpenHoleInfo.deviationDistance"
                             controls-position="right" :precision="2" :min="0"></el-input-number>
          </el-form-item>

          <el-form-item label="是否有障碍物" prop="isHinder">
            <el-switch v-model="newOpenHoleInfo.isHinder" active-value="1" inactive-value="0">
            </el-switch>
          </el-form-item>

          <el-form-item label="障碍物描述" prop="barrierDescription" v-if="newOpenHoleInfo.isHinder == 1">
            <el-input style="width: 70%" type="textarea" :rows="2" placeholder="请输入障碍物描述"
                      v-model="newOpenHoleInfo.barrierDescription">
            </el-input>
          </el-form-item>
          <el-form-item label="附件" prop="imageUrl" >
            <Attach  v-model:attachList="newOpenHoleInfo.imageUrl"/>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button type="primary" @click="addNewOpenHole">确认</el-button>
        <el-button @click="dialogopenHole=false">取消</el-button>
      </template>
    </el-dialog>

    <div class="add-button">
      <el-button type="warning" round @click="handleAdd" v-if="zkDesign && zkDesign.boreStatus === 0 && !openHole">
        添加开孔
      </el-button>
    </div>
    <el-empty description="暂无记录" style="width: 100%" v-if="!openHole"></el-empty>
    <!-- 开孔信息 -->
    <el-descriptions :column="1" border v-if="openHole">

      <el-descriptions-item label="开孔时间">
        {{ openHole.createTime }}
      </el-descriptions-item>

      <el-descriptions-item label="钻机编号">
        {{ openHole.rigCode }}
      </el-descriptions-item>

      <el-descriptions-item label="钻机机长">
        <template slot="label"> 钻机机长</template>
        {{ openHole.rigCaptain }}
      </el-descriptions-item>

      <el-descriptions-item v-if="openHole.isDeviation === 1" label="偏移方位">
        {{ openHole.deviationAzimuth }}
      </el-descriptions-item>

      <el-descriptions-item v-if="openHole.isDeviation === 1" label="偏移距离">
        {{ openHole.deviationDistance }}
      </el-descriptions-item>

      <el-descriptions-item v-if="openHole.isHinder === 1" label="障碍物描述">
        {{ openHole.barrierDescription }}
      </el-descriptions-item>

      <el-descriptions-item label="开孔人">
        {{ openHole.openHoleUser }}
      </el-descriptions-item>

      <el-descriptions-item label="开孔图片">
        <Attach :readonly="true" v-model:attachList="openHole.imageList"/>
<!--        <div class="image-info-div" v-if="openHole.imageList && openHole.imageList.length > 0">-->
<!--          <div class="image-div" v-for="(image, index) in openHole.imageList">-->
<!--            <el-image :src="image" style="width: 60px;height: 60px" :previewSrcList="openHole.imageList"></el-image>-->
<!--          </div>-->
<!--        </div>-->
      </el-descriptions-item>


    </el-descriptions>
  </div>
</template>

<script setup>
import {defineProps} from "vue";
import {addOpenHole, getOpenHole, getRigTree} from "@/api/project/drillingdata/openhole.js";
import {getZkDesign} from "@/api/project/drillingdata.js";
import useProjectStore from "@/store/modules/project.js";
import useUserStore from "@/store/modules/user.js";
import {ElMessage} from "element-plus";

import Attach from '@/components/Attach'

const projectId = computed(() => useProjectStore().id)
const {proxy} = getCurrentInstance()
const props = defineProps({
  boreholeId: String,
})
const dialogopenHole = ref(false)
const OpenHoleInforules = {
  rigId: [
    {required: true, message: '请选择钻机', trigger: 'blur'}
  ],

}
const openHole = ref({})
const zkDesign = ref({})
const newOpenHoleInfo = ref({})
const rigList = ref([])
const NewOpenHoleRef = ref(null)
const fetchOpenHole = () => {
  getOpenHole(props.boreholeId).then((res) => {
    if (res.code === 200) {
      openHole.value = res.data
      if (openHole.value && openHole.value.imageUrl) {
        openHole.value.imageList = JSON.parse(res.data.imageUrl)
      }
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
  fetchOpenHole();
});

const getRigList = () => {
  if (!projectId.value) {
    return
  }
  getRigTree(projectId.value).then((res) => {
    if (res.code === 200) {
      // 设置disabled属性
      rigList.value = res.rows.map(item => ({
        ...item,
        disabled: item.children.length === 0 // 如果没有子项，禁用这个选项
      }));
      console.log('rigList', rigList.value)
    }
  })
}
const handleAdd = () => {
  dialogopenHole.value = true
  // newOpenHoleInfo.value = {}
}

const resetForm = (refName) => {
  proxy.resetForm(refName)
}

const addNewOpenHole = () => {
  NewOpenHoleRef.value.validate((valid) => {
    if (valid) {
      newOpenHoleInfo.value.boreholeId = props.boreholeId
      newOpenHoleInfo.value.openHoleUser = useUserStore().name
      addOpenHole(newOpenHoleInfo.value).then((res) => {
        if (res.code === 200) {
          proxy.$message({
            message: res.msg,
            type: 'success'
          })
          dialogopenHole.value = false
          fetchOpenHole()
        }
      })
    }
  })
}
const handleChange = (value) => {
  // console.log(value)
  if (!value[1]) {
    ElMessage.warning('该班组下暂无钻机')
  } else {
    newOpenHoleInfo.value.rigId = value[1]
  }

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
:deep(.new-openHole-dialog){
  border-radius: 12px;
}

</style>
