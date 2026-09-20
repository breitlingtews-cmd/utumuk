<template>
  <uni-nav-bar left-icon="left" :fixed="true" status-bar @clickLeft="useNavBar().back()" title="钻机管理" right-icon="plusempty"
               @clickRight="add">
    <!--    <template v-slot:right>-->
    <!--      <text @click="add" class="nav-right-button">新增</text>-->
    <!--    </template>-->
  </uni-nav-bar>
  <view class="w-100">
    <uni-search-bar v-model="drillRigVo.drillingRigCode" @input="queryDrillList" radius="5" placeholder="请输入钻机名称"
                    cancelButton="always"/>

    <scroll-view scroll-y="true" class="scroll-have-search" @scrolltolower="scrolltolower">
      <uni-list>
        <uni-list-item clickable @click="itemClick(item)" :title="item.drillingRigCode"
                       :note="item.drillingRigType+'   '+item.drillingRigModel" :rightText="item.drillingRigCaptain"
                       v-for="(item,index) in drillList" :key="index" showArrow>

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
  useNavBar
} from '@/public/hook/useNavBar';

import {
  useRvo
} from '@/public/hook/useRvo';


import {
  getDrillingRigListLikeDrillCode
} from "@/api/home/drillingrig";

import store from '@/store'

const currentProject = ref()

const drillRigVo = useRvo().queryDrillingRigRVO


let drillList = ref([])

const projectId = ref('')
const groupId = ref('')

onLoad((option) => {
  projectId.value = store.getters.projectId
  groupId.value = option.groupId
})

onShow(() => {

  drillRigVo.pageNum = 1;
  drillRigVo.pageSize = 20;
  drillRigVo.belongDrillingGroupId = groupId.value
  getDrillRigList(true)

})

let more = ref("more");


const itemClick = (item) => {

  uni.navigateTo({
    url: '/pages/home/drillingrig/drillingrigInfo/index?id=' + item.id
  });
}

// 添加
const add = () => {
  uni.navigateTo({
    url: `/pages/home/drillingrig/drillingrigAdd/index?belongProjectId=${projectId.value}&groupId=${groupId.value}`
  });
}


const scrolltolower = () => {
  if (more.value == "no-more") {
    return
  }
  console.log(drillRigVo.pageNum);
  drillRigVo.pageNum = drillRigVo.pageNum + 1

  console.log();
  getDrillRigList(false);
}


// 条件查询钻机列表
const queryDrillList = (e) => {
  drillRigVo.drillingRigCode = e;
  console.log(e);
  drillRigVo.pageNum = 1;
  drillRigVo.pageSize = 20;
  getDrillRigList(true);
}

//获取钻机列表
const getDrillRigList = async (type: boolean) => {
  more.value = "loading"


  /*  if (Utils.storageUtils.getOfflinePattern()) {
      console.log("离线模式");


      let vo = useRvo().listRvo
      vo.pageNum = drillRigVo.pageNum
      vo.pageSize = drillRigVo.pageSize
      let whereStr;
      if(!Utils.strUtils.isEmpty(drillRigVo.rigCode)){
        whereStr = "rig_code LIKE '%" + drillRigVo.rigCode + "%' ";
      }else{
        whereStr = {}
      }

      let res: any = await Utils.offline.getListDrillRig(vo, whereStr)

      console.log(res)
      if (type) {
        drillList.value = (res as any).list
      } else {
        (res as any).data.list.forEach(item => {
          drillList.value.push(item)
        })
      }


      more.value = "more"
      if ((res as any).data.list.length === 0) {
        more.value = "no-more"
      }


    } else {
      console.log("联网模式");
      let res = await API.drillRig.list(drillRigVo)

      if (type) {
        drillList.value = (res as any).data.list
      } else {
        (res as any).data.list.forEach(item => {
          drillList.value.push(item)
        })
      }
      more.value = "more"
      if ((res as any).data.list.length === 0) {
        more.value = "no-more"
      }
    }*/

  console.log("联网模式");
  let res = await getDrillingRigListLikeDrillCode(drillRigVo)

  if (type) {
    drillList.value = res.rows
  } else {
    drillList.value = [...drillList.value, ...res.rows]
  }

  if (res.total == drillList.value.length) {
    more.value = "no-more"
  } else {
    more.value = "more"
  }


  // console.log(drillList.value)

}
</script>

<style scoped>
.scroll-Y {
  height: calc(100vh - 150px);
}
</style>
