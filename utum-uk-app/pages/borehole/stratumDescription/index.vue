<template>
  <uni-nav-bar left-icon="left" :fixed="true" status-bar @clickLeft="useNavBar().back()" :title="navTitle" right-icon="plusempty"
               @clickRight="add">
    <!--    <template v-slot:right>-->
    <!--      <text @click="add" class="nav-right-button">新增</text>-->
    <!--    </template>-->

  </uni-nav-bar>
  <view class="w-100">
    <scroll-view scroll-y="true" class="scroll_y">
      <view style="font-size: 16px;display: flex;justify-content: center" v-if="drillStratumDescriptionList.length== 0">
        暂无数据
      </view>
      <uni-list>
        <uni-list-item v-for="(item,index) in drillStratumDescriptionList" clickable @click="itemClick(item)" showArrow>
          <template #header>
            <view class="w-80 ">
              <view class="w-100">{{ '编号: ' + item.stratumCode }}</view>
              <view class="mt-1 w-100 fs-6 text-black-50">
                {{ '地层名称: ' + item.stratumName + ' 地层底深:' + item.stratumBottomDepth + 'm' }}
              </view>
            </view>

          </template>

          <template v-slot:footer>
            <view class="d-flex justify-content-center align-items-center  ">
              {{ item.stratumType }}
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
  DrillStratumDescription
} from "@/public/common/objectType";

import {
  getStratumDescriptionList,
} from "@/api/borehole/stratumdescription";


const code = ref()
const listVo = ref(useRvo().queryBoreListRVO)

const boreholeId = ref('')
const boreholeCode = ref('')
const navTitle = computed(() => formatBoreholeTitle('地层描述列表', boreholeCode.value))

const drillStratumDescriptionList = ref([] as Array<DrillStratumDescription>)

/**
 * 地层列表列表请求
 */
onLoad((option) => {
  boreholeId.value = option.boreholeId
  boreholeCode.value = decodeBoreholeCode(option.boreholeCode)
})

/**
 * 地层列表列表请求
 */
const list = async () => {
  listVo.value.pageSize = 99999
  listVo.value.boreholeId = boreholeId.value
  listVo.value.orderStr = 'stratum_bottom_depth asc'

  /*  if (Utils.storageUtils.getOfflinePattern()) {
      console.log("离线模式");
      /!**
       * 测试连本地数据库
       *!/
      let whereCondition = {
        drillHoleId: listVo.value.id
      }

      let res: any = await Utils.offline.getListDrillStratum(listVo.value, whereCondition);
      drillStratum.value = res.list;
      findMaxBottom()
    } else {

      console.log("有网络");
      let res = await API.drillStratum.list(listVo.value) as any
      drillStratum.value = res.data.list
      findMaxBottom()
    }*/
  let res = await getStratumDescriptionList(listVo.value) as any
  drillStratumDescriptionList.value = res.rows
}


/**
 * 钻孔item点击事件 进入详情页面 根据id获取
 */
const itemClick = (item) => {
  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/stratumDescription/stratumDescriptionInfo/index?id=" + item.id, boreholeCode.value)
  })
}

/**
 * 添加回次记录
 */
const add = () => {

  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/stratumDescription/stratumDescriptionAdd/index?boreholeId=" + boreholeId.value, boreholeCode.value)
  })
}

/**
 * 初始启动
 */
onShow(() => {
  list();
})


</script>

<style>
.content {
  text-align: center;
  height: 400upx;
  margin-top: 200upx;
}
</style>
