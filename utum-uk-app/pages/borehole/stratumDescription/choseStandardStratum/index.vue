<template>
  <uni-nav-bar status-bar left-icon="left" @clickLeft="useNavBar().back()" title="标准地层列表">
  </uni-nav-bar>
  <view class="w-100">
    <view style="font-size: 16px;display: flex;justify-content: center" v-if="standardStratumList.length== 0">暂无数据
    </view>

    <!-- <uni-search-bar @input="queryByparm" radius="5" placeholder="请输入标准层名称" cancelButton="always" /> -->
    <scroll-view scroll-y="true" class="scroll_y" @scrolltolower="scrolltolower">
      <uni-list>

        <uni-list-item clickable @click="itemClick(item)" :title="item.layerCode"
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
  getCurrentInstance,
  ref,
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

const projectId = ref('')


const standardStratumVo = useRvo().queryStandardStratumRvo

// :note="item.name+'   '+(item.color?item.color:'')+'   '+(item.state?item.state:'')" 
const dealString = (item: any) => {
  console.log(item);
  let arr = ['name', 'color', 'state']
  let str = ''
  for (const e of arr) {
    if (item[e] != null && item[e] != '') {
      str = str + item[e]
    }
  }

}
let more = ref("more");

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

const queryByparm = (e) => {
  standardStratumVo.layerCode = e;
  standardStratumVo.pageNum = 1
  standardStratumVo.pageSize = 20
  list(true)

}

let standardStratumList = ref([])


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
  } else {
    more.value = "more"
  }

}

const scrolltolower = () => {
  if (more.value == "no-more") {
    return
  }
  standardStratumVo.pageNum = standardStratumVo.pageNum + 1
  list(false)
}

/**
 * 钻孔item点击事件 进入详情页面 根据id获取
 */
const {proxy} = getCurrentInstance();
const itemClick = (item: object) => {

  const eventChannel = proxy.getOpenerEventChannel();
  eventChannel.emit("choseStratumEvent", {
    data: item
  })

  uni.navigateBack()
}

onLoad(() => {

})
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
