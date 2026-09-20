<template>
  <uni-nav-bar left-icon="left" :fixed="true" status-bar @clickLeft="useNavBar().back()" title="标准地层列表" right-icon="plusempty"
               @clickRight="add">
    <!--    <template v-slot:right>-->
    <!--      <text @click="add" class="nav-right-button">新增</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <view class="w-100">

    <uni-search-bar @input="queryByParam" radius="5" placeholder="请输入标准层编号" cancelButton="always"/>
    <scroll-view scroll-y="true" class="scroll-have-search" @scrolltolower="scrolltolower">
      <uni-list>

        <uni-list-item clickable @click="itemClick(item.id)" :title="item.layerCode"
                       :note="item.layerName+'   '+(item.layerColor?item.layerColor:'')+'   '+(item.layerState?item.layerState:'')"
                       :rightText="item.layerType"
                       v-for="(item,index) in standardStratumList" :key="index" showArrow>
        </uni-list-item>
      </uni-list>

      <view class="mb-1 " style="align-self: flex-end;">
        <uni-load-more :status="more"></uni-load-more>
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {
  onMounted,
  reactive,
  ref
} from "vue";

import {
  useRvo
} from '@/public/hook/useRvo';

import {
  useNavBar
} from '@/public/hook/useNavBar';

import {
  DrillStandardStratum
} from "@/public/common/objectType";

import {
  listAllLikeLayerCode
} from "@/api/home/standardstratum";


import store from '@/store'

const standardStratumVo = useRvo().queryStandardStratumRvo

const standardStratumList = ref([] as Array<DrillStandardStratum>)

let more = ref("more");

const projectId = ref('')
onLoad(() => {
  projectId.value = store.getters.projectId
})
onShow(() => {
  if (!projectId.value) {
    uni.navigateBack()
    uni.showToast({
      icon: "none",
      title: "请先选择项目"
    })
    return
  }
  standardStratumVo.pageNum = 1
  standardStratumVo.pageSize = 20
  // standardStratumVo.orderByColumn = 'layer_code'
  list(true)
})

const queryByParam = (e) => {
  standardStratumVo.layerCode = e;
  standardStratumVo.pageNum = 1
  standardStratumVo.pageSize = 20
  list(true)

}


/**
 * 标准层列表列表请求
 */
const list = async (type: boolean) => {
  more.value = "loading"
  standardStratumVo.belongProjectId = projectId.value

  /* if (Utils.storageUtils.getOfflinePattern()) {
     console.log("离线模式");
     let res = await Utils.offline.getListStandardStratum(standardStratumVo, {})
     console.log(res);
     if (type) {
       standardStratumList.value = (res as any).list
     } else {
       (res as any).data.list.forEach(item => {
         standardStratumList.value.push(item)
       })
     }

     more.value = "more"
     if ((res as any).data.list.length === 0) {
       more.value = "no-more"
     }

   } else {
     console.log("联网模式");
     let res = await API.standardStratum.list(standardStratumVo)
     console.log(res);
     if (type) {
       standardStratumList.value = (res as any).data.list
     } else {
       (res as any).data.list.forEach(item => {
         console.log(item.name);
         standardStratumList.value.push(item)
       })
     }

     more.value = "more"
     if ((res as any).data.list.length === 0) {
       more.value = "no-more"
     }

   }*/

  let res = await listAllLikeLayerCode(standardStratumVo)
  console.log(res);
  if (type) {
    standardStratumList.value = res.rows
  } else {
    standardStratumList.value = [...standardStratumList.value, ...res.rows]
    /*res.rows.forEach(item => {
      console.log(item.name);
      standardStratumList.value.push(item)
    })*/

  }

  /*more.value = "more"
  if ((res as any).rows.length === 0) {
    more.value = "no-more"
  }*/

  if (res.total == standardStratumList.value.length) {
    more.value = "no-more"
    console.log("到底了")
  } else {
    more.value = "more"
  }

}


const scrolltolower = () => {
  console.log('滑动底部执行')
  if (more.value == "no-more") {
    return
  }
  standardStratumVo.pageNum = standardStratumVo.pageNum + 1
  list(false)
}

/**
 * 钻孔item点击事件 进入详情页面 根据id获取
 */
const itemClick = (id: string) => {
  uni.navigateTo({
    url: "/pages/home/standardstratum/standardstratumInfo/index?id=" + id
  })
}


// 添加
const add = () => {
  uni.navigateTo({
    url: '/pages/home/standardstratum/standardstratumAdd/index?belongProjectId=' + projectId.value
  });
}
</script>

<style scoped>
.content {
  text-align: center;
  height: 400upx;
  margin-top: 200upx;
}

.scroll-Y {
  height: calc(100vh - 150px);
}
</style>
