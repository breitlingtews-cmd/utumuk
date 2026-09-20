<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="取样记录" right-icon="compose"
               @clickRight="edit">
    <!--    <template v-slot:right>-->
    <!--      <text @click="edit" class="nav-right-button">编辑</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <scroll-view scroll-y="true" class="scroll_y">


    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="取样类型" :rightText="currentInfo.samplingType"/>
      <!-- <uni-list-item title="取样编号" :rightText="currentInfo.code" /> -->
      <uni-list-item borderRadius="0px 0px 10px 10px" title="取样编号" :rightText="currentInfo.samplingCode"/>
    </view>

    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 0px 0px" title="取样顶深"
                     :rightText="currentInfo.topDepth + '米'"/>
      <uni-list-item borderRadius="0px 0px 10px 10px" title="取样底深"
                     :rightText="currentInfo.bottomDepth+ ' 米'"/>
    </view>


    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px 10px 10px 10px " title="地层名称" :rightText="currentInfo.stratumName"
                     v-if="currentInfo.samplingType!='水样'"/>
      <uni-list-item v-if="currentInfo.samplingType=='土样'" borderRadius="10px 10px  10px 10px" title="取土类型"
                     :rightText="currentInfo.soilSampleType"/>
      <uni-list-item v-if="currentInfo.samplingType=='水样'" borderRadius="10px 10px 10px 10px" title="取水类型"
                     :rightText="currentInfo.waterSampleType"/>
      <uni-list-item borderRadius="10px 10px 10px 10px" v-if="currentInfo.samplingType=='土样'" title="取样工具"
                     :rightText="currentInfo.samplingTool"/>
      <uni-list-item borderRadius="10px 10px 10px 10px"  title="绑定样品"
                     :rightText="currentInfo.sampleRqCode"/>
    </view>

    <view style="margin-top: 10px;" class="itemCard">

      <uni-list-item borderRadius="10px" title="样品描述" :note="currentInfo.description"/>

    </view>

    <uni-section title="样品图片" type="line" class="itemCard" style="border-radius: 10px;margin-top: 10px;">
      <!--      <view v-if="imageUrls.length > 0" class="info-images">
              <image v-for="(imageUrl, index) in imageUrls" :key="index" :src="imageUrl"
                     @click="previewImage(imageUrl)"
                     style="border-radius: 5px; width: 140rpx; height: 140rpx;"></image>

            </view>-->
      <view v-show="currentInfo.imageUrl" class="info-images">
        <uk-image-video-input :style="imageInputStyle" :limit="5"
                              :fileds="{
		            workType:'样品',

          }" :cameraType="['camera','watermark','file']" :readOnly="true" v-model="currentInfo.imageUrl"></uk-image-video-input>
      </view>
    </uni-section>
    <view>
      <!-- 提示窗示例 -->
      <uni-popup ref="alertDialog" type="dialog">
        <uni-popup-dialog type="warn" cancelText="关闭" confirmText="确定" title="收样" @confirm="dialogConfirm"
                          @close="alertDialog.close()" style="height: auto;">
          <view style="display: flex; flex-direction: column; gap: 10px; padding: 10px;">
            <view style="display: flex;align-items: center;gap: 15px;">
              <view>包装是否完整</view>
              <view>
                <radio-group @change="onChangePackage">
                  <label class="radio-label">
                    <radio value="0" :checked="currentPackage==='0' ">完整</radio>
                  </label>
                  <label class="radio-label">
                    <radio value="1" :checked="currentPackage==='1' ">不完整</radio>
                  </label>
                </radio-group>
              </view>
            </view>
            <view style="display: flex;align-items: center;gap: 15px;">
              <view>标签是否完整</view>
              <view>
                <radio-group @change="onChangeLabel">
                  <label class="radio-label">
                    <radio value="0" :checked="currentLabel==='0' ">完整</radio>
                  </label>
                  <label class="radio-label">
                    <radio value="1" :checked="currentLabel==='1' ">不完整</radio>
                  </label>
                </radio-group>
              </view>
            </view>
          </view>
        </uni-popup-dialog>
      </uni-popup>
    </view>
    <view class="d-flex mt2" v-if="isReceiving">
      <button class="primary-button"  @click="alertDialog.open()">收样</button>
    </view>
    <view class="d-flex mt-2">
      <button class="primary-button"  @click="del">删除</button>
    </view>

  </scroll-view>

</template>

<script setup lang="ts">
import store from '@/public/store/index'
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

// import UkImageVideoInput from '@/components/uSelectInput/UkImageVideoInput'
import {useRvo} from "@/public/hook/useRvo";

import {
  DrillSampling
} from "@/public/common/objectType";

import {
  getInfo,
  deleteSampling
} from "@/api/borehole/sampling";
import {
  receiveSampling,
} from "@/api/soiltest/entrustsamping";
import config from '@/config'

const ukGlobalImageUrl = ref(config.fileUrl);
const currentId = ref('')

const currentInfo = ref({} as DrillSampling)
const imageUrls = ref([])
const isReceiving = ref(false)
const alertDialog = ref(null)
const currentPackage = ref('0')
const currentLabel = ref('0')
onLoad((option) => {
  console.log(option);
  // currentInfo.value = JSON.parse(option.info)
  currentId.value = option.id
  if (option.isReceiving === 'true') {
    console.log('扫码跳转此页面收样：',option.isReceiving )
    isReceiving.value = true
  }
})

/**
 * 初始启动
 */
onShow(() => {
  getSamplingInfo();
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
const getSamplingInfo = async () => {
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
    url: "/pages/borehole/sampling/samplingEdit/index?id=" + currentId.value,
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
        let res: any = await deleteSampling([currentId.value]);
        if (res.code == 200) {
          uni.navigateBack();
        }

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

function onChangePackage(event) {
  currentPackage.value = event.detail.value;
}

function onChangeLabel(event) {
  currentLabel.value = event.detail.value;
}

async function dialogConfirm() {
  let res = await receiveSampling({
    sampingId: currentId.value,
    isPackagingIntact: currentPackage.value,
    areLabelsComplete: currentLabel.value
  })
  if (res.code == 200) {
    uni.showToast({
      title: '收样成功',
      duration: 2000,
    })
    isReceiving.value = false
  }
}
</script>

<style scoped>
.file-picker__box-content {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  margin: 5px;
  border: 1px #eee solid;
  border-radius: 5px;
  overflow: hidden;
}


.is-add {
  /* #ifndef APP-NVUE */
  display: flex;
  /* #endif */
  align-items: center;
  justify-content: center;
}

.icon-add {
  width: 50px;
  height: 5px;
  background-color: #f1f1f1;
  border-radius: 2px;
}

.rotate {
  position: absolute;
  transform: rotate(90deg);
}

.uni-file-picker__container {
  /* #ifndef APP-NVUE */
  display: flex;
  box-sizing: border-box;
  /* #endif */
  flex-wrap: wrap;
  margin: -5px;
}

.file-picker__box {
  position: relative;
  width: 33.3%;
  height: 0;
  padding-top: 33.33%;
  /* #ifndef APP-NVUE */
  box-sizing: border-box;
  /* #endif */
}

.file-image {
  width: 100%;
  height: 100%;
}
</style>
