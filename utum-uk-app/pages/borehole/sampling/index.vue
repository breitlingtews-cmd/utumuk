<template>
  <uni-nav-bar left-icon="left" :fixed="true" status-bar @clickLeft="useNavBar().back()" :title="navTitle" right-icon="plusempty"
               @clickRight="add">
    <!--    <template v-slot:right>-->
    <!--      <text @click="add" class="nav-right-button">新增</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <view class="w-100">
    <scroll-view scroll-y="true" class="scroll_y">
      <view style="font-size: 16px;display: flex;justify-content: center" v-if="drillSampleList.length== 0">暂无数据
      </view>

      <uni-list>
        <uni-list-item v-for="(item,index) in drillSampleList" clickable @click="itemClick(item)" showArrow>
          <template #header>
            <view class="w-80 ">
              <view class="w-100">{{ '取样编号: ' + item.samplingCode }}</view>
              <view class="mt-1 w-100 fs-6 text-black-50">
                {{ '取样底深: ' + item.bottomDepth + 'm' }}
              </view>
            </view>

          </template>

          <template v-slot:footer>
            <view class="d-flex justify-content-center align-items-center  ">
              {{ item.samplingType }}
            </view>
          </template>

        </uni-list-item>

      </uni-list>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import store from '@/public/store/index'
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {
  computed,
  onMounted,
  ref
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
  DrillSampling
} from "@/public/common/objectType";

import {
  getSamplingList,
} from "@/api/borehole/sampling";

const listVo = ref(useRvo().queryBoreListRVO)

const boreholeId = ref('')
const boreholeCode = ref('')
const navTitle = computed(() => formatBoreholeTitle('取样记录列表', boreholeCode.value))

const drillSampleList = ref([] as Array<DrillSampling>)
onLoad((option) => {
  boreholeId.value = option.boreholeId
  boreholeCode.value = decodeBoreholeCode(option.boreholeCode)
  console.log('onload')
})




/**
 * 取样列表列表请求
 */
const list = async () => {
  listVo.value.pageSize = 99999
  listVo.value.boreholeId = boreholeId.value
  listVo.value.orderStr = 'bottom_depth asc'
  /*  if (Utils.storageUtils.getOfflinePattern()) {
      console.log("离线模式");
      /!**
       * 测试连本地数据库
       *!/
      let whereCondition = {
        drillHoleId: listVo.value.id
      }

      let res: any = await Utils.offline.getListDrillSample(listVo.value, whereCondition);
      drillSampleList.value = res.list;
    } else {
      console.log("有网络");
      let res = await API.drillSample.list(listVo.value) as any
      drillSampleList.value = res.data.list;

    }

    console.log(drillSampleList.value);*/

  let res = await getSamplingList(listVo.value) as any
  drillSampleList.value = res.rows;


}


/**
 * 钻孔item点击事件 进入详情页面 根据id获取
 */
const itemClick = (item) => {
  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/sampling/samplingInfo/index?id=" + item.id, boreholeCode.value)
  })
}

onShow(() => {
  list();
})
/**
 * 初始启动
 */
onMounted(() => {
})

/**
 * 添加取样记录
 */
const add = () => {

  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/sampling/samplingAdd/index?boreholeId=" + boreholeId.value, boreholeCode.value)
  })
}
</script>

<style>
.content {
  text-align: center;
  height: 400upx;
  margin-top: 200upx;
}
</style>
