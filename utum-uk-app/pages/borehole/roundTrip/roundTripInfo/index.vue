<template>
  <view class="status_bar"/>
  <uni-nav-bar left-icon="left" @clickLeft="useNavBar().back()" title="回次记录" right-icon="compose"
               @clickRight="edit">
    <!--    <template v-slot:right>-->
    <!--      <text @click="edit" class="nav-right-button">编辑</text>-->
    <!--    </template>-->
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">


    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="工作类型" :rightText="currentInfo.roundTripType"/>
      <uni-list-item title="起始深度" :rightText="currentInfo.startDepth + ' 米'"/>
      <uni-list-item title="终止深度" :rightText="currentInfo.endingDepth + ' 米'"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="进尺"
                     :rightText="(currentInfo.endingDepth - currentInfo.startDepth) + ' 米'"/>
    </view>


    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="钻杆总长"
                     :rightText="currentInfo.drillPipeLength  + ' 米'"/>
      <uni-list-item title="机上余尺" :rightText="currentInfo.drillPiperRemainLength + ' 米'"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="钻具长度"
                     :rightText="currentInfo.drillingToolLength + ' 米'"/>

    </view>

    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="钻具类型" :rightText="currentInfo.drillingToolType"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="钻具直径" :rightText="currentInfo.drillingToolDiameter"/>

    </view>


    <view style="margin-top: 10px;" class="itemCard">
      <uni-list-item borderRadius="10px" title="钻进详情记录" :note="currentInfo.drillingDescription"/>
    </view>


    <view class="d-flex mt-3 pb-3">
      <button class="w-75" type="warn" @click="del">删除</button>
    </view>
  </scroll-view>
</template>

<script setup lang="ts">
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {
  ref
} from "vue"

import {
  useNavBar
} from '@/public/hook/useNavBar';
import {
  DrillRoundTrip
} from "@/public/common/objectType";

import {
  getInfo,
  deleteRoundTrip
} from "@/api/borehole/roundtrip";

const currentInfo = ref({} as DrillRoundTrip)

const currentId = ref('')
const rightText = ref('')

onLoad((option) => {
  console.log(option);
  // currentInfo.value = JSON.parse(option.info)
  currentId.value = option.id

  rightText.value = "编辑"

})

/**
 * 初始启动
 */
onShow(() => {
  getRoundTripInfo();
})

/**
 * 查询回次记录
 */
const getRoundTripInfo = async () => {
  let res = await getInfo(currentId.value) as any
  currentInfo.value = res.data;
}


const edit = () => {
  /**
   * 执行编辑的跳转事件
   */
  uni.navigateTo({
    url: "/pages/borehole/roundTrip/roundTripEdit/index?id=" + currentId.value,
    events: {
      updateEvent: (data) => {
        console.log("updateEvent", data);
        currentInfo.value = data;
      }
    }

  })

}

const del = async () => {

  uni.showModal({
    title: '提示',
    content: '此操作将删除该内容, 是否继续?',
    confirmText: '确定',
    cancelText: '取消',
    success: async function (res) {
      if (res.confirm) {
        let res: any = await deleteRoundTrip([currentId.value]);
        if (res.code == 200) {
          uni.navigateBack();
        }

      }
    }
  })

}
</script>

<style scoped>
.content {
  text-align: center;
  height: 400upx;
  margin-top: 200upx;
}
</style>
