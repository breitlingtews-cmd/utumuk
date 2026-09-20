<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="原位试验" right-icon="compose"
               @clickRight="edit">
    <!--    <template v-slot:right>-->
    <!--      <text @click="edit" class="nav-right-button">编辑</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <scroll-view scroll-y="true" class="scroll_y">


    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="试验类型" :rightText="currentInfo.testType"/>
      <uni-list-item title="试验顶深" :rightText="currentInfo.topDepth + ' 米'"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="试验底深" :rightText="currentInfo.bottomDepth + ' 米'"/>
    </view>


    <view style="margin-top: 10px;" class="itemCard">

            <uni-list-item v-show="currentInfo.testType!=='标贯'" borderRadius="10px 10px 0px 0px" title="试验击数" :rightText="currentInfo.blowCount"/>
      <uni-list-item title="总击数" :rightText="currentInfo.totalBlowCount"/>
            <uni-list-item  borderRadius="0px 0px 10px 10px" title="总杆长"
                           :rightText="currentInfo.rodLength?currentInfo.rodLength + ' 米':''"/>
    </view>


    <uni-section title="原位试验图片" type="line" class="itemCard"
                 style="border-radius: 10px;margin-top: 10px;">
      <!--      <view v-if="imageUrls.length > 0" class="info-images">
              <image v-for="(imageUrl, index) in imageUrls" :key="index" :src="imageUrl"
                     @click="previewImage(imageUrl)"
                     style="border-radius: 5px; width: 140rpx; height: 140rpx;"></image>
            </view>-->
      <view v-show="currentInfo.imageUrl" class="info-images">
        <uk-image-video-input :style="imageInputStyle" :limit="5"
                              :fileds="{
		            workType:'原位试验',

          }" :cameraType="['camera','watermark','file']" :readOnly="true" v-model="currentInfo.imageUrl"></uk-image-video-input>
      </view>
    </uni-section>


    <view class="d-flex mt-3 pb-3">
      <button class="w-75" type="warn" @click="del">删除</button>
    </view>

  </scroll-view>

</template>

<script setup lang="ts">
import {
  onLoad,
  onShow,
  onHide
} from "@dcloudio/uni-app";
import {
  onMounted,
  ref,
  computed
} from "vue"

import {useNavBar} from '@/public/hook/useNavBar';

import config from '@/config'
import {
  DrillInsituTest
} from "@/public/common/objectType";
// import UkImageVideoInput from '@/components/uSelectInput/UkImageVideoInput'
import {useRvo} from "@/public/hook/useRvo";
import {
  getInfo,
  deleteInsituTest
} from "@/api/borehole/insitutest";
import UkImageVideoInput from "@/components/uk-image-video-input/uk-image-video-input.vue";

const ukGlobalImageUrl = ref(config.fileUrl);


const currentInfo = ref({} as DrillInsituTest)


const currentId = ref('')

const imageUrls = ref([])

onLoad((option) => {
  console.log(option);
  // currentInfo.value = JSON.parse(option.info)
  currentId.value = option.id

})

/**
 * 初始启动
 */
onShow(() => {
  getInsituTestInfo();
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
 * 查询回次记录
 */
const getInsituTestInfo = async () => {
  let res = await getInfo(currentId.value) as any
  currentInfo.value = res.data;
  if (res.data.imageUrl) {
    imageUrls.value = res.data.imageUrl.split(',').map(url => `${ukGlobalImageUrl.value}${url}`)
  }
}


const rightText = ref("编辑")


const edit = () => {

  /**
   * 执行编辑的跳转事件
   */
  uni.navigateTo({
    url: "/pages/borehole/insituTest/insituTestEdit/index?id=" + currentId.value,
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
        let res: any = await deleteInsituTest([currentId.value]);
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
