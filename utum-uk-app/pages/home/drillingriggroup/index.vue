<template>
  <view class="rigList">

    <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()" title="钻机班组列表" right-icon="plusempty"
                 @clickRight="add">
      <!--      <template v-slot:right>-->
      <!--        <text @click="add" class="nav-right-button">新增</text>-->
      <!--      </template>-->
    </uni-nav-bar>

    <scroll-view scroll-y="true" class="scroll_y" @scrolltolower="scrollToLower">

      <view class="rig_title">
        <text>班组列表</text>
      </view>

      <view class="rig_card" v-for="(item,index) in rigGroupList" @click="itemClick(item)">

        <view class="rig_card_head">
          <view class="group-title">
            {{ item.teamName }}
          </view>
          <view class="rigOpenTarget">
            <text>查看</text>
            <uni-icons type="forward" size="11"></uni-icons>
          </view>
        </view>
        <view class="rig_info">

          <view class="info_item">
            <image src="@/static/images/rigList/rig.png" style="width: 10px;height: 10px;"></image>


            <text style="margin-left: 10rpx;"> {{ item.captain }}</text>
          </view>

          <view class="info_item">
            <image src="@/static/images/rigList/person.png" style="width: 10px;height: 10px;"></image>

            <text style="margin-left: 10rpx;"> {{ item.headcount }}</text>
          </view>


          <view class="info_item">
            <image src="@/static/images/rigList/descript.png" style="width: 10px;height: 10px;"></image>
            <text style="margin-left: 10rpx;">{{ item.description }}</text>
          </view>

        </view>


      </view>

      <view class="mb-1 " style="align-self: flex-end;">
        <uni-load-more :status="more"></uni-load-more>
      </view>
    </scroll-view>

    <uni-popup ref="popup" type="bottom" background-color="#fff">
      <view class="popupItem">
        <text style="font-size: 12px; color: #818181; margin-top: 5px;margin-bottom: 5px;"> 请选择你的操作</text>
        <button v-debounce type="default" style="font-size: 16px;" @click="viewRigList">查看钻机</button>
        <button v-debounce type="default" style="font-size: 16px;" @click="changeGroup">编辑</button>
        <button v-debounce type="default" style="font-size: 16px;" @click="deleteRigGroup">删除</button>
        <button v-debounce type="default" style="font-size: 16px;" @click="popup.close()">取消</button>

      </view>
    </uni-popup>

    <!-- 提示窗示例 -->
    <uni-popup ref="alertDialog" type="dialog">
      <uni-popup-dialog type="warn" cancelText="取消" confirmText="确定" title="通知"
                        content="该操作会删除钻机班组及所包含的所有钻机?"
                        @confirm="confirmDeleteRigGroup" @close="alertDialog.close()"></uni-popup-dialog>
    </uni-popup>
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
  getDrillingRigGroupList,
  deleteDrillingRigGroupByIds
} from "@/api/home/drillingrig";

import store from '@/store'
import {DrillingRigGroup} from "@/public/common/objectType";

const currentProject = ref()

const drillRigVo = useRvo().queryDrillingRigRVO


let rigGroupList = ref([] as Array<DrillingRigGroup>)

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
  console.log("projectId为", projectId.value)
  drillRigVo.pageNum = 1;
  drillRigVo.pageSize = 20;
  drillRigVo.belongProjectId = projectId.value
  getDrillRigGroupList(true)

})

let more = ref("more");

const popup = ref(null);
const alertDialog = ref(null);

const currentItem = ref({} as DrillingRigGroup)

const itemClick = (item) => {
  currentItem.value = item
  popup.value.open()
}

const viewRigList = () => {
  popup.value.close()
  uni.navigateTo({
    url: '/pages/home/drillingrig/index?groupId=' + currentItem.value.id
  });
}

// 添加
const add = () => {
  uni.navigateTo({
    url: '/pages/home/drillingriggroup/drillingriggroupAdd/index?belongProjectId=' + projectId.value
  });
}

// 编辑
const changeGroup = () => {
  popup.value.close()
  uni.navigateTo({
    url: '/pages/home/drillingriggroup/drillingriggroupEdit/index?id=' + currentItem.value.id
  });
}

// 删除
const deleteRigGroup = () => {
  // alertDialog.value.open()
  popup.value.close()
  uni.showModal({
    title: '提示',
    content: '此操作将删除该内容, 是否继续?',
    confirmText: '确定',
    cancelText: '取消',
    success: async function (res) {
      if (res.confirm) {
        let res: any = await deleteDrillingRigGroupByIds([currentItem.value.id])
        if (res.code == 200) {
          drillRigVo.pageNum = 1;
          await getDrillRigGroupList(true)
        }

      }
    }
  })
}

// 确定删除
const confirmDeleteRigGroup = async () => {
  alertDialog.value.close()
  popup.value.close()
  let res = await deleteDrillingRigGroupByIds([currentItem.value.id])
  if (res.code == 200) {
    drillRigVo.pageNum = 1;
    await getDrillRigGroupList(true)
  }
}

const scrollToLower = () => {
  if (more.value == "no-more") {
    return
  }
  console.log(drillRigVo.pageNum);
  drillRigVo.pageNum = drillRigVo.pageNum + 1

  console.log();
  getDrillRigGroupList(false);
}


// 条件查询钻机列表
const queryDrillList = (e) => {
  drillRigVo.drillingRigCode = e;
  console.log(e);
  drillRigVo.pageNum = 1;
  drillRigVo.pageSize = 20;
  getDrillRigGroupList(true);
}

//获取钻机列表
const getDrillRigGroupList = async (type: boolean) => {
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
  let res = await getDrillingRigGroupList(drillRigVo)

  if (type) {
    rigGroupList.value = res.rows
  } else {
    rigGroupList.value = [...rigGroupList.value, ...res.rows]
  }

  if (res.total == rigGroupList.value.length) {
    more.value = "no-more"
  } else {
    more.value = "more"
  }


  // console.log(drillList.value)

}

</script>

<style scoped>
.group-title {
  text-align: center;
  width: 130rpx;
  height: 27px;
  background: #FD6C40;
  border-radius: 10px 0px 10px 0px;
  font-size: 15px;
  font-family: PingFang SC-Medium, PingFang SC !important;
  font-weight: 500;
  color: #FFFFFF;
  line-height: 27px;
}

.info_item {
  margin-top: 10px;
  font-size: 13px;
  font-family: PingFang SC-Medium, PingFang SC !important;
  font-weight: 500;
  color: #333C4F;
  line-height: 15px;
}

.rig_info {
  padding-bottom: 10px;
  margin-top: 10px;
  flex-wrap: wrap;
  padding-left: 18rpx;
  padding-right: 18rpx;
  /* height: 40px; */
  width: calc(100% - 72rpx);
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
}

.rigOpenTarget {
  display: flex;
  flex-direction: row;
  width: 40px;
  height: 15px;
  font-size: 11px;
  font-family: PingFang SC-Bold, PingFang SC !important;
  /* font-weight: 500; */
  color: #353535;
  line-height: 13px;
}

.rig_card_head {
  background: #FFE3DA;
  border-radius: 10px 10px 0px 0px;
  height: 27px;
  width: 100%;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
}

.rig_card {
  padding-bottom: 0px;
  /* background-color: #fff; */
  margin-top: 10px;
  display: flex;
  flex-direction: column;
  width: 710rpx;
  /* height: 74px; */
  margin-left: 20rpx;
  background: #FFFFFF;
  border-radius: 10px 10px 10px 10px;
}

.rig_title {
  font-size: 16px;
  font-family: PingFang SC-Bold, PingFang SC !important;
  margin-top: 11px;
  margin-left: 30rpx;
  color: #333C4F;
}

.popupItem button {
  background-color: #FFFFFF;
  width: 100vw;
  border: 0px;
}

.popupItem {
  width: 100vw;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}
</style>
