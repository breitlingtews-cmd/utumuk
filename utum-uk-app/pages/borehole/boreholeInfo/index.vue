<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="钻探" right-icon="more"
               @clickRight="detail">
    <!--    <template v-slot:right>-->
    <!--      <text @click="detail" class="nav-right-button">详情</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <scroll-view scroll-y="true" class="scroll_y">
    <view class="bore-info-card">

      <view class="bore-info-first-row d-flex align-items-center">
        <view class="bore-code-title">
          {{ boreInfo.boreholeCode + getBoreTypeText(boreInfo.boreStatus) }}
        </view>

      </view>


      <view class="bore-info-list-view">
        <view class="row">
          <view class="left">
            类型
          </view>
          <view class="right">
            {{ boreInfo.boreType }}
          </view>
        </view>
        <view class="row">
          <view class="left">
            设计深度(m)
          </view>
          <view class="right">
            {{ boreInfo.boreDepth }}
          </view>
        </view>
        <view class="row">
          <view class="left">
            坐标X
          </view>
          <view class="right">
            {{ boreInfo.coordinateE }}
          </view>
        </view>
        <view class="row">
          <view class="left">
            坐标Y
          </view>
          <view class="right">
            {{ boreInfo.coordinateN }}
          </view>
        </view>
        <view class="row">
          <view class="left">
            孔口设计标高(m)
          </view>
          <view class="right">
            {{ boreInfo.orificeElevation }}
          </view>
        </view>
        <view class="row">
          <view class="left">
            孔口直径(mm)
          </view>
          <view class="right">
            {{ boreInfo.holeDiameter }}
          </view>
        </view>
        <view v-show="MultiPoint" class="row">
          <view class="left">
            里程
          </view>
          <view class="right">
            {{ boreInfo.stationName }}
          </view>
        </view>
        <view class="row">
          <view class="left">
            设计要求
          </view>
        </view>
        <view class="row_auto" v-if="boreInfo.boreRequireText">
          <view class="right">
            {{ boreInfo.boreRequireText }}
          </view>
        </view>
      </view>

    </view>


    <view class="bore-operation-card">
      <view class="bore-info-first-row">
        <view class="bore-code-title">
          钻孔操作
        </view>
      </view>


      <view class="boreData-menu-list">
        <view class="boreData-button" style="" @click="toDrillHoleMeasure()">

          <image class="boreData-button-image" src="@/static/images/boreData/bore-examine.png">
          </image>
          钻孔测量
        </view>

        <view class="boreData-button" style="" @click="toDrillHoleOpen()">

          <image class="boreData-button-image" src="@/static/images/boreData/open-bore-info.png">
          </image>
          开孔
        </view>


        <view class="boreData-button" style="" @click="toDrillHoleEnd()">

          <image class="boreData-button-image" src="@/static/images/boreData/end-bore-info.png">
          </image>
          终孔
        </view>
		
        <view v-if="boreInfo.boreType != '静力触探孔'"  class="boreData-button" style="" @click="toBoreholeHistogram()">

          <image class="boreData-button-image" src="@/static/images/boreData/bore-log.png">
          </image>
          柱状图
        </view>
        <!--        <view v-if="boreInfo.boreType != '静力触探孔'" class="boreData-button" style="" @click="toWholeHoleCore()">
        
                  <image class="boreData-button-image" src="@/static/images/boreData/bore-log.png">
                  </image>
                  整孔岩芯
                </view>-->

      </view>
    </view>

    <view class="bore-operation-card">
      <view class="bore-info-first-row">
        <view class="bore-code-title">
          钻孔编录
        </view>
      </view>

      <view class="boreData-menu-list">
        <view v-if="boreInfo.boreType != '静力触探孔'" class="boreData-button" style="" @click="toRoundTrip()">

          <image class="boreData-button-image" src="@/static/images/boreData/round-trip.png">
          </image>
          回次记录
        </view>

        <view v-if="boreInfo.boreType != '静力触探孔'" class="boreData-button" style=""
              @click="toStratumDescription()">

          <image class="boreData-button-image" src="@/static/images/boreData/stratum-info.png">
          </image>
          地层描述
        </view>

        <view v-if="boreInfo.boreType != '静力触探孔'" class="boreData-button" style="" @click="toInsituTest()">

          <image class="boreData-button-image" src="@/static/images/boreData/insitu-test.png">
          </image>
          原位试验
        </view>

        <view v-if="boreInfo.boreType != '静力触探孔'" class="boreData-button" style="" @click="toSample()">

          <image class="boreData-button-image" src="@/static/images/boreData/sample-info.png">
          </image>
          取样记录
        </view>

        <view v-if="boreInfo.boreType != '静力触探孔'" class="boreData-button" style="" @click="toWaterLevel()">

          <image class="boreData-button-image" src="@/static/images/boreData/water-record.png">
          </image>
          地下水记录
        </view>
		
		
		<view v-if="boreInfo.boreType != '静力触探孔'" class="boreData-button" style="" @click="toCorePhoto()">
		
		  <image class="boreData-button-image" src="@/static/images/boreData/bore-log.png">
		  </image>
		  岩芯拍照
		</view>

        <view v-if="boreInfo.boreType != '静力触探孔'" class="boreData-button" style="" @click="toManualReceive()">
          <image class="boreData-button-image" src="@/static/images/boreData/sample-info.png">
          </image>
          手动收样
        </view>
      </view>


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
  provide, computed
} from "vue"

import {
  getDesign,
} from "@/api/borehole/design";

import {
  useNavBar
} from '@/public/hook/useNavBar';
import {
  useRvo
} from "@/public/hook/useRvo";
import {
  appendBoreholeCode
} from '@/utils/boreholeTitle';
import {
  DrillDesign
} from "@/public/common/objectType";
import store from '@/store/index.js'
const MultiPoint = computed(() => {
  return  '铁路,地铁,公路,水运'.indexOf(store.state.project.projectInfo.projectType)!==-1
});
let currentId = ref('')

onLoad((option) => {
  console.log(option);
  /**
   * 获取钻孔信息
   */
  currentId.value = option.id;

})


const boreInfo = ref({} as DrillDesign)
const currentBoreholeCode = computed(() => boreInfo.value?.boreholeCode || '')
const getBoreholeUrl = (url: string) => appendBoreholeCode(url, currentBoreholeCode.value)

onShow(async () => {

  /*  if (Utils.storageUtils.getOfflinePattern()) {
      console.log("离线模式");
      /!**
       * 测试连本地数据库
       *!/
      let res = await Utils.offline.getOneDrillhole({
        id: currentId.value
      });
      console.log(currentId.value)
      boreInfo.value = res[0]
      /!**
       * 将钻孔存在store中去
       *!/
      store.commit("SET_CURRENTBORE", boreInfo.value);
      if (boreInfo.value.type == '静力触探孔') {
        boreInfo.value.isStaticSounding = 1
      }

    } else {
      console.log("联网模式");
      let res = await API.drillHole.info({
        id: currentId.value
      }) as any
      boreInfo.value = res.singleData
      console.log(boreInfo.value);
      store.commit("SET_CURRENTBORE", boreInfo.value);
      if (boreInfo.value.type == '静力触探孔') {
        boreInfo.value.isStaticSounding = 1
      }
    }*/

  if (currentId.value) {
    let res = await getDesign(currentId.value) as any
    boreInfo.value = res.data
    console.log(boreInfo.value);

    // if (boreInfo.value.type == '静力触探孔') {
    //   boreInfo.value.isStaticSounding = 1
    // }
  }


})

const detail = () => {
  uni.navigateTo({
    url: getBoreholeUrl("/pages/borehole/designInfo/index?info=" + JSON.stringify(boreInfo.value))
  })
}

/**
 * 跳转钻孔测量
 */
const toDrillHoleMeasure = () => {

  uni.navigateTo({
    url: getBoreholeUrl(`/pages/borehole/measure/index?boreholeId=${currentId.value}`)
  })
}

/**
 * 跳转钻孔开孔
 */
const toDrillHoleOpen = () => {
  uni.navigateTo({
    url: getBoreholeUrl(`/pages/borehole/openHole/index?boreholeId=${currentId.value}&info=${JSON.stringify(boreInfo.value)}`)
  })
}

/**
 * 跳转回次
 */
const toRoundTrip = () => {
  if (boreInfo.value.boreStatus !== 0) {
    uni.navigateTo({
      url: getBoreholeUrl("/pages/borehole/roundTrip/index?boreholeId=" + currentId.value)
    })
  } else {
    uni.showToast({
      title: "尚未开孔",
      icon: "none"
    })
  }

}

/**
 * 跳转地层描述
 */
const toStratumDescription = () => {
  // if (boreInfo.value.boreStatus !== 0) {
  //   uni.navigateTo({
  //     url: "/pages/borehole/stratumDescription/index?boreholeId=" + currentId.value
  //   })
  // } else {
  //   uni.showToast({
  //     title: "尚未开孔",
  //     icon: "none"
  //   })
  // }
  uni.navigateTo({
    url: getBoreholeUrl("/pages/borehole/stratumDescription/index?boreholeId=" + currentId.value)
  })
}

/**
 * 跳转原位试验
 */
const toInsituTest = () => {
  if (boreInfo.value.boreStatus !== 0) {
    uni.navigateTo({
      url: getBoreholeUrl("/pages/borehole/insituTest/index?boreholeId=" + currentId.value)
    })
  } else {
    uni.showToast({
      title: "尚未开孔",
      icon: "none"
    })
  }

}

/**
 * 跳转样品
 */
const toSample = () => {
  if (boreInfo.value.boreStatus != 0) {
    uni.navigateTo({
      url: getBoreholeUrl("/pages/borehole/sampling/index?boreholeId=" + currentId.value)
    })
  } else {
    uni.showToast({
      title: "尚未开孔",
      icon: "none"
    })
  }

}

/**
 * 跳转地下水
 */
const toWaterLevel = () => {

  if (boreInfo.value.boreStatus !== 0) {
    uni.navigateTo({
      url: getBoreholeUrl("/pages/borehole/waterLevel/index?boreholeId=" + currentId.value)
    })
  } else {
    uni.showToast({
      title: "尚未开孔",
      icon: "none"
    })
  }


}
/**
 * 跳转岩芯拍照
 */
const toCorePhoto = ()=>{
	if (boreInfo.value.boreStatus !== 0) {
	  uni.navigateTo({
	    url: getBoreholeUrl("/pages/borehole/corephoto/index?boreholeId=" + currentId.value)
	  })
	} else {
	  uni.showToast({
	    title: "尚未开孔",
	    icon: "none"
	  })
	}
}

/**
 * 跳转手动收样
 */
const toManualReceive = () => {
  if (boreInfo.value.boreStatus !== 0) {
    uni.navigateTo({
      url: getBoreholeUrl(`/pages/borehole/manualReceive/index?source=borehole&boreholeId=${currentId.value}`)
    })
  } else {
    uni.showToast({
      title: "尚未开孔",
      icon: "none"
    })
  }
}

/**
 * 跳转钻孔柱状图预览
 */
const toBoreholeHistogram = () => {
  // if (boreInfo.value.boreStatus === 3) {
    uni.navigateTo({
      url: getBoreholeUrl(`/pages/borehole/boreholeHistogram/index?boreholeId=${currentId.value}`)
    })
  // } else {
  //   uni.showToast({
  //     title: "钻孔尚未完成",
  //     icon: "none"
  //   })
  // }
}

/**
 * 跳转终孔
 */
const toDrillHoleEnd = async () => {
  if (boreInfo.value.boreStatus == 0) {
    uni.showToast({
      title: "尚未开孔",
      icon: "none"
    })
    return
  }

  const listVo = ref(useRvo().listRvo)

  // todo 此处判断该钻孔是否有地层描述，没有则不跳转
  // uni.showToast({
  //   title: "请添加地层描述",
  //   icon: "none"
  // })

  uni.navigateTo({
    url: getBoreholeUrl(`/pages/borehole/endingInfo/index?boreholeId=${currentId.value}&info=${JSON.stringify(boreInfo.value)}`)
  })
}


const getBoreTypeText = (type: number) => {
  const boreTypeMap = {
    0: '未开始',
    1: '进行中',
    2: '审核中',
    3: '已完成',
  }
  return `(${boreTypeMap[type]})`
}
</script>

<style lang="scss" scoped>
.customBar {
  width: 100vw;
}

.boreInfoView {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
}

/*  #ifdef MP-WEIXIN  */
::v-deep .uni-popup-message {
  margin-top: var(--message-height);
}

/*  #endif  */

.boreData-button {

  font-size: 13px;
  // font-size: var(--ssssss);
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #333C4F;
  // color: var(--color);
  width: 170rpx;
  height: 160rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: space-around;

  padding-top: 5rpx;
  padding-bottom: 5rpx;


}

.boreData-button-image {
  width: 80rpx;
  height: 80rpx;

}


.bore-info-first-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}


.bore-info-card {
  width: 820rpx;
  height: 421px;
  margin-left: 15rpx;
  margin-top: 10px;
  background-color: white;
  border-radius: 10px;
}

.bore-info-first-row {
  margin: 20rpx 40rpx 20rpx 40rpx;

}

.bore-code-not-start,
.bore-code-runing,
.bore-code-under-review,
.bore-code-end,
.bore-code-title {
  margin-top: 20rpx;

}

.bore-code-not-start,
.bore-code-runing,
.bore-code-under-review,
.bore-code-end {
  font-size: 12px;
  padding: 3px 7px;
  font-size: 12px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;

  border-radius: 3px 3px 3px 3px;
}

.bore-code-not-start {
  background-color: #898a73;
  color: #e9e9e9;


}

.bore-code-runing {
  background-color: #1aa034;
  color: #e9e9e9;

}

.bore-code-under-review {
  background-color: #ffd151;
  color: #e9e9e9;


}

.bore-code-end {
  background-color: #0081ff;
  color: #e9e9e9;
}

.bore-info-list-view {

  width: 680rpx;
  margin-left: 20rpx;
  background-color: #E1E1E1;
  display: flex;
  justify-content: center;
  flex-direction: column;
  align-items: center;
  background-color: rgba(225, 225, 225, 0.17);
  border-radius: 10px;

}


.row {
  height: 40px;
  width: 640rpx;
  display: flex;
  justify-content: space-between;

  border-bottom: 1px solid rgba(51, 60, 79, 0.1);
}

.row_auto {
  // height: 43px;
  height: 90rpx;
  width: 640rpx;
  display: flex;
  justify-content: space-between;

  border-bottom: 1px solid rgba(51, 60, 79, 0.1);
  //border-bottom: 1px solid rgba(51, 60, 79, 0.1);
}

.row-big {
  height: 60px;
  font-size: 12px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #333C4F;
  padding: 5px 5px 0 5px;
}

.bogcontent {
  font-size: 10px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #000000;
  font-weight: bold;
  line-height: 15px;
  // padding-top: 11px;
}

.row-end {
  height: 43px;
  width: 640rpx;
  display: flex;
  justify-content: space-between;
}

.left {
  font-size: 13px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #333C4F;
  padding-top: 11px;
}

.right {
  font-size: 13px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #333C4F;
  line-height: 15px;
  padding-top: 11px;
}

.center {
  height: 300rpx;
  overflow: hidden;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #333C4F;
  padding-top: 11px;
}

.bore-operation-card {
  width: 720rpx;


  margin-left: 15rpx;
  margin-top: 20rpx;
  padding-bottom: 20rpx;
  background-color: white;
  border-radius: 10px;
}


.boreData-menu-list {
  width: 680rpx;

  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  justify-content: flex-start;
  margin-left: 20rpx;
  background-color: #E1E1E1;

  background-color: rgba(225, 225, 225, 0.17);
  border-radius: 10px;
}

/* .uni-popup.top{
top: 80px;
} */
</style>
