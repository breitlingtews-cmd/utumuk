<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="钻机信息" right-icon="compose"
               @clickRight="edit">
    <!--    <template v-slot:right>-->
    <!--      <text @click="edit" class="nav-right-button">编辑</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <scroll-view scroll-y="true" class="scroll_y">


    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="钻机编号" :rightText="currentInfo.drillingRigCode"/>
      <uni-list-item title="设备类型" :rightText="currentInfo.drillingRigType"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="设备型号" :rightText="currentInfo.drillingRigModel"/>
    </view>

    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="机台高" :rightText="currentInfo.drillingRigHeight"/>
      <uni-list-item title="钻机班组" :rightText="teamName"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="机长" :rightText="currentInfo.drillingRigCaptain"/>
    </view>


    <view class="d-flex mt-3 pb-3">
      <button v-debounce class="w-75" type="warn" @click="del">删除</button>
    </view>

  </scroll-view>

</template>

<script setup lang="ts">

import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {
  onMounted,
  ref
} from "vue"

import {useNavBar} from '@/public/hook/useNavBar';
import {
  DrillingRig
} from "@/public/common/objectType";

import {
  getInfo,
  deleteDrillingRig,
  getDrillingRigGroup
} from "@/api/home/drillingrig";


// import UkImageVideoInput from '@/components/uSelectInput/UkImageVideoInput'

const currentId = ref("")
import {useRvo} from "@/public/hook/useRvo";

const currentInfo = ref({} as DrillingRig)
onLoad((option) => {
  currentId.value = option.id

  rightText.value = "编辑"

})


/**
 * 初始启动
 */
onShow(async () => {
  await getDrillingRig();
  await getDrillingRigGroupName()
})

/**
 * 查询地层描述
 */
const getDrillingRig = async () => {
  let res = await getInfo(currentId.value) as any
  currentInfo.value = res.data;
}
const teamName = ref("")

const getDrillingRigGroupName = async () => {
  if (currentInfo.value.belongDrillingGroupId) {
    let res = await getDrillingRigGroup(currentInfo.value.belongDrillingGroupId) as any
    teamName.value = res.data.teamName;
  }

}


const rightText = ref("")

const edit = () => {

  /**
   * 执行编辑的跳转事件
   */
  uni.navigateTo({
    url: "/pages/home/drillingrig/drillingrigEdit/index?id=" + currentId.value,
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
        let res: any = await deleteDrillingRig([currentId.value]);
        if (res.code == 200) {
          uni.navigateBack();
        }

      }
    }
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

