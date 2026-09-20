<template>
  <uni-nav-bar left-icon="left"
               status-bar
               :fixed="true"
               @clickLeft="useNavBar().back()" :title="navTitle" right-icon="plusempty"
               @clickRight="add">
    <!--    <template v-slot:right>-->
    <!--      <text @click="add" class="nav-right-button">新增</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <view class="w-100">
    <scroll-view scroll-y="true" class="scroll_y">
      <view style="font-size: 16px;display: flex;justify-content: center" v-if="drillInsituTestList.length== 0">暂无数据
      </view>

      <uni-list>
        <uni-list-item v-for="(item,index) in drillInsituTestList" clickable @click="itemClick(item)" showArrow>
          <template #header>
            <view class="w-80 ">
              <view class="w-100">{{ '序号: ' + Number(index + 1) }}</view>
              <view class="mt-1 w-100 fs-6 text-black-50">
                {{ '试验顶深: ' + item.topDepth + 'm   试验底深:' + item.bottomDepth + 'm' }}
              </view>
            </view>

          </template>

          <template v-slot:footer>
            <view class="d-flex justify-content-center align-items-center  ">
              {{ item.testType }}
            </view>
          </template>

        </uni-list-item>

      </uni-list>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {
  onMounted,
  ref,
  computed
} from "vue";
import {
  useRvo
} from '@/public/hook/useRvo';

import {
  useNavBar
} from '@/public/hook/useNavBar';
import {
  appendBoreholeCode,
  decodeBoreholeCode,
  formatBoreholeTitle
} from '@/utils/boreholeTitle';


import {
  DrillInsituTest
} from "@/public/common/objectType";

import {
  getInsituTestList,
} from "@/api/borehole/insitutest";

const drillInsituTestList = ref([] as Array<DrillInsituTest>)
const listVo = ref(useRvo().queryBoreListRVO)
const boreholeId = ref('')
const boreholeCode = ref('')
const navTitle = computed(() => formatBoreholeTitle('原位试验列表', boreholeCode.value))
onLoad((option) => {
  boreholeId.value = option.boreholeId
  boreholeCode.value = decodeBoreholeCode(option.boreholeCode)
})


/**
 * 原位列表列表请求
 */
const list = async () => {
  listVo.value.pageSize = 99999
  listVo.value.boreholeId = boreholeId.value
  listVo.value.orderStr = 'bottom_depth asc'
  let res = await getInsituTestList(listVo.value) as any
  drillInsituTestList.value = res.rows
}


/**
 * 原位item点击事件 进入详情页面 根据id获取
 */
const itemClick = (item) => {

  console.log(JSON.stringify(item));
  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/insituTest/insituTestInfo/index?id=" + item.id, boreholeCode.value)
  })
}


const add = () => {

  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/insituTest/insituTestAdd/index?boreholeId=" + boreholeId.value, boreholeCode.value)
  })
}

onShow(() => {
  list();
})

/**
 * 初始启动
 */
onMounted(() => {
  // list();
})


</script>

<style>
.content {
  text-align: center;
  height: 400upx;
  margin-top: 200upx;
}
</style>
