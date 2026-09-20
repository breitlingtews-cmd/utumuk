<template>
  <uni-nav-bar left-icon="left" :fixed="true" status-bar @clickLeft="useNavBar().back()" :title="navTitle" right-icon="plusempty"
               @clickRight="add">
    <!--    <template v-slot:right>-->
    <!--      <text @click="add" class="nav-right-button">新增</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <view class="w-100">
    <scroll-view scroll-y="true" class="scroll_y">
<!--      <view style="font-size: 16px;display: flex;justify-content: center" v-if="roundTripList.length== 0">暂无数据-->
<!--      </view>-->
      <uni-section class="mb-10" title="回次记录" sub-title="手写列表" type="line"></uni-section>
      <uni-list>
        <uni-list-item v-for="(item,index) in roundTripList" clickable @click="itemClick(item)" showArrow>
          <template #header>
            <view class="w-80 ">
              <view class="w-100">{{ '序号: ' + Number(index + 1) }}</view>
              <view class="mt-1 w-100 fs-6 text-black-50">
                {{ '工作类型: ' + item.roundTripType + '   终止深度:' + item.endingDepth + 'm' }}
              </view>
            </view>

          </template>

          <template v-slot:footer>
            <view class="d-flex justify-content-center align-items-center  ">
              {{ '进尺：' + (item.endingDepth - item.startDepth) + 'm' }}
            </view>
          </template>

        </uni-list-item>

      </uni-list>
      <uni-section class="mb-10" title="回次记录" sub-title="回次照片" type="line"></uni-section>

      <view class="imageListItem" v-for="(item,index) in imageList" :key="item.id">
        <uni-collapse-item>
          <template #title>
            <view class="d-flex flex-row align-items-center">
              <view style="flex: 1;" class="m-2  text-center ">
                第{{ index + 1 }}张/共{{ imageList.length }}张
              </view>
            </view>
          </template>
          <template #default>
            <view class="imagePreview">
              <uk-image-video-input  :limit="3"  :readOnly="true" v-model="item.imageUrl"></uk-image-video-input>
            </view>
            <view class="itemCard mb-4 d-flex justify-content-around">
                <button class="mini-btn" type="primary" size="mini"
                        @click="editRoundTripImagePage(item)">编辑
                </button>
                <button class="mini-btn" type="warn" size="mini" @click="deleteRoundTripImagePage(item)">删除</button>
              </view>
          </template>
        </uni-collapse-item>
      </view>


      <view class="mb-1 " style="align-self: flex-end;">
        <uni-load-more :status="more"></uni-load-more>
      </view>

    </scroll-view>
    <uni-fab ref="fab" :pattern="{
					color: '#7A7E83',
					backgroundColor: '#fff',
					selectedColor: '#F23F58',
					buttonColor: '#F23F58',
					iconColor: '#fff'
				}" :content="content" :horizontal="horizontal" :vertical="vertical"
             :direction="direction" @trigger="trigger" @fabClick="fabClick" />
  </view>
</template>

<script setup lang="ts">

import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {
  computed,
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
  DrillRoundTrip
} from "@/public/common/objectType";

import {
  getRoundTripList,getRoundTripImageList,deleteRoundTripImage
} from "@/api/borehole/roundtrip";

const more = ref("no-more");

const content = ref( [{
  iconPath: '/static/images/upload-image.png',
  selectedIconPath: '/static/images/upload-image.png',
  text: '上传照片',
  active: false
}
])
const  horizontal = ref('right')
const  vertical = ref('bottom')
const  direction=  ref('horizontal')
const  imageList=  ref([])

const listVo = ref(useRvo().queryBoreListRVO)

const boreholeId = ref('')
const boreholeCode = ref('')
const navTitle = computed(() => formatBoreholeTitle('回次记录列表', boreholeCode.value))

const roundTripList = ref([] as Array<DrillRoundTrip>)

onLoad((option) => {
  boreholeId.value = option.boreholeId
  boreholeCode.value = decodeBoreholeCode(option.boreholeCode)
  console.log('onload')
})


/**
 * 初始启动
 */
onShow(() => {
  console.log('onshow')
  list();
})

/**
 * 回次列表请求
 */
const list = async () => {
  listVo.value.pageSize = 99999
  listVo.value.boreholeId = boreholeId.value
  listVo.value.orderStr = 'ending_depth asc'
  let res = await getRoundTripList(listVo.value) as any
  roundTripList.value = res.rows;

  let res2  = await getRoundTripImageList(listVo.value)
  console.log('回次照片:',res2)
  imageList.value = res2.rows
  // if(roundTripList.value.length === 0)  {
  //   more.value = 'no-more'
  // }

}


/**
 * 钻孔item点击事件 进入详情页面 根据id获取
 */
const itemClick = (item) => {
  // console.log(JSON.stringify(item));
  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/roundTrip/roundTripInfo/index?id=" + item.id, boreholeCode.value)
  })
}


/**
 * 添加回次记录
 */
const add = () => {

  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/roundTrip/roundTripAdd/index?boreholeId=" + boreholeId.value, boreholeCode.value)
  })
}

function fabClick(){

}

function trigger(item){
  console.log(item)
  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/roundTrip/roundTripImageAdd/index?boreholeId=" + boreholeId.value, boreholeCode.value)
  })
}

function editRoundTripImagePage(item){
  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/roundTrip/roundTripImageEdit/index?id=" + item.id, boreholeCode.value)
  })
}

function deleteRoundTripImagePage(item){

  uni.showModal({
    title: '提示',
    content: '此操作将删除该回次照片, 是否继续?',
    confirmText: '确定',
    cancelText: '取消',
    success: async function (res) {
      if (res.confirm) {
        deleteRoundTripImage([item.id]).then(res =>{
          if(res.code === 200){
            list()
            uni.showToast({
              title: '删除成功',
              duration: 2000,
            })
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
.imageListItem{
  width: 100%;
  background-color: white;
  color: black;
}
.imagePreview{
  display: flex;
  flex-direction: row;
  justify-content: center;
  align-items: center;
  margin-bottom: 10px;

}
</style>
