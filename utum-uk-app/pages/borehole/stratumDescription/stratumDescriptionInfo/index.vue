<template>
  <view class="status_bar"/>
  <uni-nav-bar left-icon="left" @clickLeft="useNavBar().back()" title="地层描述" right-icon="compose"
               @clickRight="edit">
    <!--    <template v-slot:right>-->
    <!--      <text @click="edit" class="nav-right-button">编辑</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <scroll-view scroll-y="true" class="scroll_y">


    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="地层编号" :rightText="currentInfo.stratumCode"/>
      <uni-list-item title="地层类型" :rightText="currentInfo.stratumType"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="地层名称" :rightText="currentInfo.stratumName"/>
    </view>

    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="层顶深度" :rightText="currentInfo.stratumTopDepth+' 米'"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="层底深度"
                     :rightText="currentInfo.stratumBottomDepth+ ' 米'"/>
    </view>
    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px" title="是否变层"
                     :rightText="currentInfo.stratumIsChange == '1' ? '变层' : '无变层'"/>

    </view>

    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item v-if="currentInfo.stratumType =='土层' || currentInfo.stratumType =='岩层'" borderRadius="10px 10px 0px 0px" title="颜色"
                     :rightText="currentInfo.stratumColor"/>
      <uni-list-item v-if=" false " borderRadius="0px 0px 10px 10px" title="状态"
                     :rightText="currentInfo.stratumStatus"/>
      <uni-list-item v-if=" currentInfo.stratumType=='土层' " borderRadius="0px 0px 10px 10px" title="密实度"
                     :rightText="currentInfo.density"/>
      <uni-list-item v-if=" currentInfo.stratumType=='土层' " borderRadius="0px 0px 10px 10px" title="可塑性"
                     :rightText="currentInfo.plasticity"/>

      <uni-list-item v-if=" currentInfo.stratumType=='土层' " borderRadius="0px 0px 10px 10px" title="湿度"
                     :rightText="currentInfo.stratumHumidity"/>
    </view>


    <view style=" margin-top: 10px;" class="itemCard">

      <uni-list-item v-if=" currentInfo.stratumType=='岩层' " borderRadius="10px 10px 0px 0px" title="风化程度"
                     :rightText="currentInfo.weatheringDegree"/>
      <uni-list-item v-if=" currentInfo.stratumType=='岩层' " borderRadius="0px 0px 10px 10px" title="完整程度"
                     :rightText="currentInfo.completeness"/>
      <uni-list-item v-if=" currentInfo.stratumType=='岩层' " borderRadius="0px 0px 10px 10px" title="坚硬程度"
                     :rightText="currentInfo.hardness"/>

      <uni-list-item v-if=" currentInfo.stratumType=='岩层' " borderRadius="0px 0px 10px 10px" title="RQD"
                     :rightText="currentInfo.rockRqd?currentInfo.rockRqd+'%':''"/>

      <uni-list-item v-if=" currentInfo.stratumType=='岩层'||currentInfo.stratumType=='土层' " borderRadius="0px 0px 10px 10px" title="取芯率"
                     :rightText="currentInfo.recoveryRatio?currentInfo.recoveryRatio+'%':''"/>

    </view>


    <view style="margin-top: 10px;" class="itemCard" >

      <uni-list-item borderRadius="10px" title="地层描述" :note="currentInfo.description"/>

    </view>


    <uni-section title="地层图片" type="line" class="itemCard" style="border-radius: 10px;margin-top: 10px;">

      <!--      <view v-if="imageUrls.length > 0" class="info-images">
              <image v-for="(imageUrl, index) in imageUrls" :key="index" :src="imageUrl"
                     @click="previewImage(imageUrl)"
                     style="border-radius: 5px; width: 140rpx; height: 140rpx;"></image>
            </view>-->
      <view v-show="currentInfo.imageUrl" class="info-images">
        <uk-image-video-input  :style="imageInputStyle" :limit="5"
                              :fileds="{
		            workType:'地层描述',

          }" :cameraType="['camera','watermark','file']" :readOnly="true" v-model="currentInfo.imageUrl"></uk-image-video-input>
      </view>
    </uni-section>


    <view class="d-flex mt-3 pb-3">
      <button class="del-btn"  @click="del">删除</button>
      <button class="add-btn"  @click="add">插入</button>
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
  DrillStratumDescription
} from "@/public/common/objectType";

import {
  getInfo,
  deleteStratumDescription
} from "@/api/borehole/stratumdescription";
import {useRvo} from "@/public/hook/useRvo";

import UkImageVideoInput from '@/components/uk-image-video-input/uk-image-video-input.vue'

import config from '@/config'

const ukGlobalImageUrl = ref(config.fileUrl);
const currentId = ref("")
const imageUrls = ref([])
const currentInfo = ref({} as DrillStratumDescription)
onLoad((option) => {
  currentId.value = option.id

  rightText.value = "编辑"

})


/**
 * 初始启动
 */
onShow(() => {
  getStratumDescription();
})

/**
 * 查询地层描述
 */
const getStratumDescription = async () => {
  let res = await getInfo(currentId.value) as any
  currentInfo.value = res.data;
  if (res.data.imageUrl) {
    imageUrls.value = res.data.imageUrl.split(',').map(url => `${ukGlobalImageUrl.value}${url}`)
  }
  console.log('currentInfo.value', currentInfo.value)
}

const rightText = ref("")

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
const edit = () => {

  /**
   * 执行编辑的跳转事件
   */
  uni.navigateTo({
    url: "/pages/borehole/stratumDescription/stratumDescriptionEdit/index?id=" + currentId.value,
    events: {
      updateEvent: (data) => {
        console.log("updateEvent", data);
        currentInfo.value = data;
      }
    }
  })


}

function previewImage(imageUrl) {
  uni.previewImage({
    urls: [imageUrl], // 可以传入一个图片 URL 数组，当前只需要预览一张图片
    current: imageUrl, // 当前显示图片的 URL
    fail(err) {
      console.error('Preview Image failed:', err);
    }
  });
}

const del = async () => {

  uni.showModal({
    title: '提示',
    content: '此操作将删除该内容, 是否继续?',
    confirmText: '确定',
    cancelText: '取消',
    success: async function (res) {
      if (res.confirm) {
        let res: any = await deleteStratumDescription([currentId.value]);
        if (res.code == 200) {
          uni.navigateBack();
        } else {
          uni.showToast({
            title: res.msg,
            icon: "none",
            duration: 2000
          });
        }

      }
    }
  })

}

const add = async () => {
  uni.showModal({
    title: '提示',
    content: '此操作将插入(拆分)当前层, 是否继续?',
    confirmText: '确定',
    cancelText: '取消',
    success: async function (res) {
      if (res.confirm) {
        uni.navigateTo({
          url: "/pages/borehole/stratumDescription/stratumDescriptionSplit/index?id=" + currentId.value,
          events: {
            updateEvent: (data) => {
              console.log("updateEvent", data);
              currentInfo.value = data;
            }
          }
        })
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

.del-btn{
  margin: 5rpx 55rpx;
  width: 350rpx;
  height: 51px;
  background: red;
  box-shadow: 0px 4px 8px 0px rgba(253, 108, 64, 0.25);
  border-radius: 73px 73px 73px 73px;
  opacity: 1;
  font-size: 15px;
  font-weight: 500;
  color: #FFFFFF;
  display: flex;
  justify-content: center;
  align-items: center;
}
.add-btn{
  margin: 5rpx 55rpx;
  width: 350rpx;
  height: 51px;
  background: blue;
  box-shadow: 0px 4px 8px 0px rgba(253, 108, 64, 0.25);
  border-radius: 73px 73px 73px 73px;
  opacity: 1;
  font-size: 15px;
  font-weight: 500;
  color: #FFFFFF;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>

