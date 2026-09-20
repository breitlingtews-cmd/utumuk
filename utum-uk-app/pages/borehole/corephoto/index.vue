<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()" :title="navTitle"  right-icon="plusempty"
               @clickRight="add">
<!--    <template v-slot:right>-->
<!--      <text @click="add" class="nav-right-button">新增</text>-->
<!--    </template>-->
  </uni-nav-bar>
  <scroll-view scroll-y="true" class="scroll_y">
    <view class="d-flex flex-row bg-opacity-10 bg-secondary">

      <view style="flex: 2;" class="m-2  text-center ">
        序号
      </view>

      <view style="flex: 3;" class="m-2  text-center ">
        岩芯深度
      </view>

      <view style="flex: 5;" class="m-2  text-center ">
        箱号
      </view>

    </view>

    <view class="bg-secondary bg-opacity-50 mt-25" v-for="(item,index) in wholeHoleCoreList" :key="item.id">
      <uni-collapse-item :style="item.imageType === '1' ? coreStyle:coreStyle2">
        <template #title>
          <view class="d-flex flex-row align-items-center">
            <view style="flex: 2;" class="m-2  text-center " >
              {{ item.imageType === '1' ? item.sort : '整孔' }}
            </view>

            <view style="flex: 5;" class="m-2  text-center ">
              {{ item.startDepth }}m - {{ item.endDepth }}m
            </view>

            <view style="flex: 5;" class="m-2  text-center " >
              {{ item.imageType === '1' ? `第${ index + 1 }箱/共${ binningCoreSize }箱` : "整孔" }}
            </view>
          </view>

        </template>

        <template #default>
          <view class="content">


            <uni-section title="岩芯照片" type="line" class="itemCard"
                         style="border-radius: 10px;margin-top: 10px;">
              <view class="m-4">

                <uk-image-video-input :style="imageInputStyle" :limit="5" :fileds="{
								            workType:'样品',
								  }" :cameraType="['camera','watermark','file']" :readOnly="true" v-model="item.images"></uk-image-video-input>
              </view>

            </uni-section>
            <view style="margin-top: 5px;" class="itemCard">

              <uni-list-item borderRadius="10px" title="岩芯描述" :note="item.description"/>

            </view>
            <view class="itemCard mb-4 d-flex justify-content-around">
              <button class="mini-btn" type="primary" size="mini"
                      @click="editWholeHoleCore(item)">编辑
              </button>
              <button class="mini-btn" type="warn" size="mini" @click="delWholeHoleCore(item)">删除</button>
            </view>

          </view>
        </template>

      </uni-collapse-item>

    </view>

<!--    <view class="d-flex mt-3 pb-3" v-if="currentProject.projectType==='铁路' ">
      <button class="w-75" type="primary" @click="">一键拼接</button>
    </view>-->

    <!-- <view class="d-flex mt-2 mb-5">
      <button class="w-75" :disabled="wholeHoleCoreList.length==0" type="primary" @click="submit()">生成柱状图</button>
    </view>

    <view v-if="wholeHoleCoreList.length!=0" class="d-flex align-items-center justify-content-center">
      <image mode="widthFix" :src="ossUrl+'image/'+ wholeHoleCoreList[0].targetUrl">
      </image>
    </view> -->
  </scroll-view>

  <!-- 提示窗示例 -->
  <uni-popup ref="alertDialog" type="dialog">
    <uni-popup-dialog type="info" cancelText="取消" confirmText="确定" title="照片类型"
                      @confirm="confirmCorePhotoType" @close="alertDialog.close()">
      <uni-data-select
          v-model="corePhotoType"
          :localdata="corePhotoTypeList"
      ></uni-data-select>
    </uni-popup-dialog>
  </uni-popup>
</template>

<script setup lang="ts">
import {computed, ref} from 'vue';
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {
  useNavBar
} from '@/public/hook/useNavBar';
import {appendBoreholeCode, decodeBoreholeCode, formatBoreholeTitle} from '@/utils/boreholeTitle';
import {listPhoto, delPhoto} from '@/api/borehole/corephoto'
import UkImageVideoInput from "@/components/uk-image-video-input/uk-image-video-input.vue";
import {v4 as uuidv4} from 'uuid';
import store from '@/store'

let wholeHoleCoreList = ref([]);

const alertDialog = ref(null);

const  binningCoreSize = ref(0)
const  hasWholeHoleCore = ref(false)

const currentId = ref("")
const boreholeCode = ref("")
const navTitle = computed(() => formatBoreholeTitle('岩芯照片列表', boreholeCode.value))
const currentProject = ref({})

const corePhotoType = ref('1')

const corePhotoTypeList = ref([
      { value: '1', text: "分箱" },
      { value: '2', text: "整孔" },
    ])

const coreStyle =  ref({
  backgroundColor: '#fff',
})
const coreStyle2 = ref({
  backgroundColor: '#F23F58',
  color: "#fff"
})
onLoad((option) => {
  /**
   * 获取钻孔信息
   */
  if (option.boreholeId) {
    currentId.value = option.boreholeId
  }
  boreholeCode.value = decodeBoreholeCode(option.boreholeCode)

  currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))
})

onShow(() => {
  list()
})


const list = async () => {
  let res = await listPhoto({
    boreholeId: currentId.value,
    pageNum:1,
    pageSize: 99999,
  })

  if (res.code == 200) {
    wholeHoleCoreList.value = res.rows
    //查询分箱长度
    binningCoreSize.value = res.rows.filter(item => item.imageType === '1').length
    hasWholeHoleCore.value = res.rows.filter(item => item.imageType === '2').length > 0
    console.log('分箱长度',binningCoreSize.value)
    console.log('整孔照片',hasWholeHoleCore.value)
  }
}


const add = () => {
  alertDialog.value.open()
}

const editWholeHoleCore = (item) => {
  uni.navigateTo({
    url: appendBoreholeCode("/pages/borehole/corephoto/corephotoAdd/index?id=" + currentId.value + "&type=edit" + "&item=" + JSON.stringify(item)+"&imageType="+item.imageType, boreholeCode.value)
  })
}


const delWholeHoleCore = async (item) => {
  console.log(item.id);
  uni.showModal({
    title: '提示',
    content: '是否删除当前岩芯照片，删除后需重新生成柱状图！',
    success: async (res) => {
      if (res.confirm) {
        // console.log('用户点击确定');
        console.log({ids: [item.id]});
        let res: any = await delPhoto({ids: [item.id]})
        if ((res as any).code == 200) {
          console.log(res);
          uni.showToast({
            duration: 2000,
            icon: 'none',
            title: (res as any).msg
          })
          list()
        }
      } else if (res.cancel) {
        // console.log('用户点击取消');
      }
    }
  });

}


//确定选择
const confirmCorePhotoType = async (v) => {
  if(corePhotoType.value){
    // 20250124  岩心合照不能限制只拍一张，很多项目还需要拍摄喷漆的合照，即需要拍摄两张合照
    // if (wholeHoleCoreList.value.length > 0 && corePhotoType.value === '2' && hasWholeHoleCore.value) {
    //   uni.showToast({
    //     title: "整孔照片已存在，不可新增！",
    //     icon: "none"
    //   })
    //   return
    // }
    //当前分箱照片最大序号以及岩芯底深
    let lastItem = null
    let arr = wholeHoleCoreList.value.filter(item => item.imageType === corePhotoType.value)
    if(arr.length > 0){
        lastItem = {
          lastSort:arr[arr.length - 1].sort,
          lastEndDepth:arr[arr.length - 1].endDepth
        }
    }
    if(lastItem===null){
      lastItem = {
        lastSort: corePhotoType.value === '1'? 0 :998,
        lastEndDepth:0
      }
    }
    console.log('当前最大序号项',lastItem)
    uni.navigateTo({
      url: appendBoreholeCode("/pages/borehole/corephoto/corephotoAdd/index?id=" + currentId.value + "&type=add&imageType="+corePhotoType.value+"&lastSort="+lastItem.lastSort+"&lastEndDepth="+lastItem.lastEndDepth, boreholeCode.value)
    })

  } else {
    uni.showToast({
      title: "请选择照片类型",
      duration: 1500,
      icon: 'none',
    })
  }
}
</script>

<style>
</style>
