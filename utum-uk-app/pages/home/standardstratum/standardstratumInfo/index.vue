<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="标准地层信息" right-icon="compose"
               @clickRight="edit">
    <!--    <template v-slot:right>-->
    <!--      <text @click="edit" class="nav-right-button">编辑</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <scroll-view scroll-y="true" class="scroll_y">


    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="地层编号" :rightText="currentInfo.layerCode"/>
      <uni-list-item title="地层类型" :rightText="currentInfo.layerType"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="地层名称" :rightText="currentInfo.layerName"/>
    </view>

    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="地层成因" :rightText="currentInfo.layerOrigin"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="地层时代" :rightText="currentInfo.layerAge"/>
    </view>


    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="颜色"
                     v-if=" currentInfo.layerType=='土层' || currentInfo.layerType=='岩层' "
                     :rightText="currentInfo.layerColor"/>

      <uni-list-item borderRadius="0px 0px 10px 10px" title="状态"
                     v-if=" false "
                     :rightText="currentInfo.layerState"/>

      <uni-list-item borderRadius="0px 0px 10px 10px" title="密实度"
                     v-if=" currentInfo.layerType=='土层' "
                     :rightText="currentInfo.layerDensity"/>

      <uni-list-item borderRadius="0px 0px 10px 10px" title="可塑性"
                     v-if=" currentInfo.layerType=='土层' "
                     :rightText="currentInfo.layerPlasticity"/>

      <uni-list-item borderRadius="0px 0px 10px 10px" title="湿度"
                     v-if=" currentInfo.layerType=='土层' "
                     :rightText="currentInfo.layerHumidity"/>
    </view>


    <view style=" margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="风化程度"
                     v-if=" currentInfo.layerType=='岩层' "
                     :rightText="currentInfo.weatheringDegree"/>

      <uni-list-item borderRadius="0px 0px 10px 10px" title="完整程度"
                     v-if=" currentInfo.layerType=='岩层' "
                     :rightText="currentInfo.layerCompleteness"/>

      <uni-list-item borderRadius="0px 0px 10px 10px" title="坚硬程度"
                     v-if=" currentInfo.layerType=='岩层' "
                     :rightText="currentInfo.layerHardness"/>

    </view>


    <view style="margin-top: 10px;" class="itemCard">
      <!--      <uni-forms-item label="柱状图颜色" name="histogramColor">
              <l-color-picker v-model="currentInfo.histogramColor" disabled></l-color-picker>
            </uni-forms-item>-->
      <uni-list-item borderRadius="10px" title="柱状图颜色" :rightText="currentInfo.histogramColor"/>
      <uni-list-item borderRadius="10px" title="地层描述"
                     :note="currentInfo.layerDescription"/>

    </view>
    <uni-section title="标准层图片" type="line" class="itemCard" style="border-radius: 10px;margin-top: 10px;">

      <view v-show="currentInfo.imageUrl" class="info-images">
        <uk-image-video-input :style="imageInputStyle" :limit="5"
                              :fileds="{}" :cameraType="['camera','watermark','file']" :readOnly="true"
                              v-model="currentInfo.imageUrl"></uk-image-video-input>
      </view>

    </uni-section>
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
  ref,
  computed
} from "vue"

import {useNavBar} from '@/public/hook/useNavBar';
import {
  DrillStandardStratum
} from "@/public/common/objectType";

import {
  getInfo,
  deleteStandardStratum
} from "@/api/home/standardstratum";


// import UkImageVideoInput from '@/components/uSelectInput/UkImageVideoInput'

const currentId = ref("")
import {useRvo} from "@/public/hook/useRvo";
import UkImageVideoInput from "@/components/uk-image-video-input/uk-image-video-input.vue";

const currentInfo = ref({} as DrillStandardStratum)
onLoad((option) => {
  currentId.value = option.id

  rightText.value = "编辑"

})


/**
 * 初始启动
 */
onShow(() => {
  getStandardStratum();
})


// 计算属性，处理样式
const imageInputStyle = computed(() => {
  if (!currentInfo.value || !currentInfo.value.imageUrl) {
    return {
      background: 'white',
      height: '100px'
    };
  }
  let imageUrlArray = [];
  try {
    imageUrlArray = JSON.parse(currentInfo.value.imageUrl);
  } catch (e) {
    console.error("Error parsing JSON:", e);
  }
  const height = imageUrlArray.length > 3 ? '230px' : '120px';
  return {
    background: 'white',
    height: height
  };
});

/**
 * 查询地层描述
 */
const getStandardStratum = async () => {
  let res = await getInfo(currentId.value) as any
  currentInfo.value = res.data;
}

const rightText = ref("")

const edit = () => {

  /**
   * 执行编辑的跳转事件
   */
  uni.navigateTo({
    url: "/pages/home/standardstratum/standardstratumEdit/index?id=" + currentId.value,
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
        let res: any = await deleteStandardStratum([currentId.value]);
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

