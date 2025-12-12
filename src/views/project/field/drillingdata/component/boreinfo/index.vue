<template>
  <div class="info-container">
    <div class="bore-name">
      <div>
        <span class="top-font">{{ zkDesign.boreholeCode }}</span>
      </div>
      <div>
        <el-tag :type="getTagType(zkDesign.boreStatus)">
          <span>{{ getStatusText(zkDesign.boreStatus) }}</span>
        </el-tag>
      </div>

    </div>
    <div class="design-info">
      <span class="info-title">基本信息</span>
      <div class="design-content">
        <div>
          <span>钻孔类型：</span>
          <span>{{ zkDesign.boreType }}</span>
        </div>
        <div>
          <span>坐标东方向：</span>
          <span>{{ zkDesign.coordinateE }}</span>
        </div>
        <div>
          <span>坐标北方向：</span>
          <span>{{ zkDesign.coordinateN }}</span>
        </div>
        <div>
          <span>孔口设计标高(m)：</span>
          <span>{{ zkDesign.orificeElevation }}</span>
        </div>
        <div>
          <span>设计深度(m)：</span>
          <span>{{ zkDesign.boreDepth }}</span>
        </div>
        <div>
          <span>孔口直径(mm)：</span>
          <span>{{ zkDesign.holeDiameter }}</span>
        </div>
        <div v-show="MultiPoint">
          <span>里程：</span>
          <span>{{ zkDesign.stationName }}</span>
        </div>
        <div>
          <span>技术要求：</span>
          <span>{{ zkDesign.boreRequireText }}</span>
        </div>
      </div>
    </div>
    <div v-show="zkMeasure&&zkMeasure.coordinateE" class="measure-info">
      <span class="info-title">测量信息</span>
      <div class="design-content">
        <div>
          <span>经度：</span>
          <span>{{ zkMeasure ? zkMeasure.coordinateE : '' }}</span>
        </div>
        <div>
          <span>纬度：</span>
          <span>{{ zkMeasure ? zkMeasure.coordinateN : '' }}</span>
        </div>
        <div>
          <span>孔口高程：</span>
          <span>{{ zkMeasure ? zkMeasure.altitude : '' }}</span>
        </div>
      </div>
    </div>
    <div v-show="zkMeasureRetest&&zkMeasureRetest.coordinateE" class="measure-info">
      <span class="info-title">复测信息</span>
      <div class="design-content">
        <div>
          <span>经度：</span>
          <span>{{ zkMeasureRetest ? zkMeasureRetest.coordinateE : '' }}</span>
        </div>
        <div>
          <span>纬度：</span>
          <span>{{ zkMeasureRetest ? zkMeasureRetest.coordinateN : '' }}</span>
        </div>
        <div>
          <span>孔口高程：</span>
          <span>{{ zkMeasureRetest ? zkMeasureRetest.altitude : '' }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {defineProps} from "vue";
import {getZkMeasure} from "@/api/project/prepare/drillingmeasure.js";
import {getZkDesign} from "@/api/project/drillingdata.js";

import {
  getZkMeasureRetestByBoreholeId
} from "@/api/project/prepare/retest";

import useProjectStore from '@/store/modules/project';  // 引入Vuex store模块
const MultiPoint = computed(() => {
  //根据项目名称来判断是否多工点
  return  '铁路,地铁,公路,水运'.indexOf(useProjectStore().projectInfo.projectType)!==-1
})

const props = defineProps({
  boreholeId: String,
})

const zkDesign = ref({})
const zkMeasure = ref({})
const zkMeasureRetest = ref({})

const fetchBoreholeInfo = () => {
  zkMeasure.value = {}
  zkMeasureRetest.value = {}
  getZkDesign(props.boreholeId).then((res) => {
    if (res.code === 200) {
      zkDesign.value = res.data
    }
  })

  getZkMeasure(props.boreholeId).then((res) => {
    if (res.code === 200) {
      zkMeasure.value = res.data
    }
  })

  getZkMeasureRetestByBoreholeId(props.boreholeId).then((res) => {
    if (res.code === 200 && res.data) {
      zkMeasureRetest.value = res.data
    }
  })
}

watchEffect(() => {
  if (!props.boreholeId) {
    return;
  }
  fetchBoreholeInfo();
});

const getTagType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'primary',
    2: 'warning',
    3: 'success'
  }
  return typeMap[status] || 'info'; // 默认为 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    0: '未开始',
    1: '进行中',
    2: '审核中',
    3: '已完成'
  }
  return statusMap[status] || '未开始'
}
</script>

<style lang="scss" scoped>
.info-container {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  gap: 30px;
}

.bore-name {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.design-info {
  display: flex;
  flex-direction: column;
  width: 100%;

  .design-content {
    display: flex;
    flex-direction: column;
    width: 100%;
    background-color: rgb(232, 237, 255);
    padding: 20px;
    gap: 5px;
    border-radius: 10px;
  }

  .info-title {
    font-size: 18px;
  }
}

.measure-info {
  display: flex;
  flex-direction: column;
  width: 100%;

  .design-content {
    display: flex;
    flex-direction: column;
    width: 100%;
    background-color: rgb(232, 237, 255);
    //padding: 20px;
    padding-bottom: 10px;
    padding-top: 10px;
    padding-left: 20px;
    padding-right: 20px;
    gap: 5px;
    border-radius: 10px;
  }

  .info-title {
    font-size: 18px;
  }
}

.top-font {
  font-size: 18px;
}
</style>
