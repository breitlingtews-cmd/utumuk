<template>

  <view class="container">
    <uni-section title="项目进度" type="line" style="margin-top: 20px;">
      <view class=" fs-5 m-3 d-flex justify-content-between align-items-center">
        <echartsInfo v-if="designInfo" title="" PieText="未开始" PieTextTwo="进行中"
                     PieTextThree="已完成"
                     :data="designInfo['未开始']" :datatow="designInfo['进行中']"
                     :datathree="designInfo['已完成']"></echartsInfo>
        <pie :number_value="finished" :PieStyle="pieStyle" :PieText="finishedPercent"></pie>
      </view>
    </uni-section>
    <uni-section title="取样占比" type="line">
      <view class=" fs-5 m-3 d-flex justify-content-between align-items-center">
        <echartsInfo title="" PieText="土样" PieTextTwo="岩样" PieTextThree="水样"
                     :data="samplingInfo['土样']" :datatow="samplingInfo['岩样']"
                     :datathree="samplingInfo['水样']"></echartsInfo>
        <pie :number_value="soilSample" :PieStyle="pieStyle" :PieText="soilSamplePercent"></pie>
      </view>
    </uni-section>

    <uni-section title="原位试验占比" type="line" style="padding-bottom: 1px">
      <view class=" fs-5 m-3 d-flex justify-content-between align-items-center">
        <echartsInfo title="" PieText="标贯" PieTextTwo="动探"
                     :data="testInfo['标贯']" :datatow="testInfo['动探']"></echartsInfo>
        <pie :number_value="bgTest" :PieStyle="pieStyle" :PieText="bgTestPercent"></pie>
      </view>
    </uni-section>

  </view>

</template>

<script setup lang="ts">
import pie from '@/uni_modules/mushan-pie/components/mushan-pie/mushan-pie.vue';
import echartsInfo from '@/components/echartsInfo/echartsInfo.vue';
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {onMounted, ref} from "vue"
import store from '@/store'
import {
  getBoreInfoByMonth,
  getDesignWithStatus,
  getProjectInfo,
  getSamplingWithType,
  getTestWithType
} from "@/api/home/projectinfo.js";


const testInfo = ref({
  '动探': 0,
  '标贯': 0,
})
const bgTest = ref(0);
const bgTestPercent = ref('')

const projectId = ref('')


const designInfo = ref(    {
  '未开始': 0,
  '进行中': 0,
  '已完成': 0
})
const finished = ref(0);
const finishedPercent = ref('')

const samplingInfo = ref({ '水样': 0,
  '土样': 0,
  '岩样': 0})
const soilSample = ref(0);
const soilSamplePercent = ref()


onLoad(async (option) => {
  projectId.value = store.getters.projectId
  if (!projectId.value) {
    return
  }

  let dRes: any = await getDesignWithStatus(projectId.value)
  console.log('design', dRes.data)
  designInfo.value = dRes.data
  finished.value = dRes.data['已完成'];
  if (finished.value == 0) {
    finishedPercent.value = '0%'
  } else {
    let totalTasks = dRes.data['未开始'] + dRes.data['进行中'] + dRes.data['已完成'];
    let completedPercentage = (dRes.data['已完成'] / totalTasks) * 100;
    finishedPercent.value = completedPercentage === 100 ? '100%' : completedPercentage.toFixed(1) + '%';
  }

  let sRes: any = await getSamplingWithType(projectId.value)
  console.log('sampling', sRes.data)
  samplingInfo.value = sRes.data
  soilSample.value = sRes.data['土样'];
  if (soilSample.value == 0) {
    soilSamplePercent.value = '0%'
  } else {
    let totalTasks = sRes.data['土样'] + sRes.data['岩样'] + sRes.data['水样'];
    let completedPercentage = (sRes.data['土样'] / totalTasks) * 100;
    soilSamplePercent.value = completedPercentage === 100 ? '100%' : completedPercentage.toFixed(1) + '%';
  }


  let tRes: any = await getTestWithType(projectId.value)
  console.log('test', tRes.data)
  testInfo.value = tRes.data
  bgTest.value = tRes.data['标贯'];
  if (bgTest.value == 0) {
    bgTestPercent.value = '0%'
  } else {
    let totalTasks = tRes.data['标贯'] + tRes.data['动探'];
    let completedPercentage = (tRes.data['标贯'] / totalTasks) * 100;
    bgTestPercent.value = completedPercentage === 100 ? '100%' : completedPercentage.toFixed(1) + '%';
  }


})


const pieStyle = ref({
  circular: '180rpx',    // 当前圆的大小
  animite: false,        // 是否要有动画效果
  ring: 0.7,             // 中间是空心的宽度，0是不显示，0.5是半圆大小
  color: '#91CC75',       // 自定义饼图的颜色,
  numberShow: true,       // 是否要显示圆中间的文本
  numberSize: '14px',      // 中间文字大小默认是12px
  numberColor: '#ff8f33',   // 中间文字字体颜色
  rotate: 0,             // 是否需要旋转图形
})
</script>

<style scoped>
.container {
  height: 100vh;
}
</style>
