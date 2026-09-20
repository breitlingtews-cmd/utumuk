<template>
  <!--  <uni-nav-bar :fixed="true" status-bar title="钻孔">-->
  <!--    <template v-slot:left>-->
  <!--      <image v-if="!offline" @click="showToast4network(true)"-->
  <!--             style="width: 24px; height: 24px;" src="@/static/images/tabbar/network.png"></image>-->

  <!--      <image v-if="offline" @click="showToast4network(false)"-->
  <!--             style="width: 24px; height: 24px;" src="@/static/images/tabbar/offline.png"></image>-->
  <!--    </template>-->
  <!--    <template v-slot:right>-->
  <!--      <text @click="addNewDrillHole" class="nav-right-button">新增</text>-->
  <!--    </template>-->
  <!--  </uni-nav-bar>-->

  <uni-nav-bar :fixed="true" status-bar title="钻孔" right-icon="plusempty"
               @clickRight="addNewDrillHole">
    <template v-slot:left>
      <image v-if="networkType === '2g'" @click="showToast4network()"
             style="width: 24px; height: 24px;" src="@/static/images/signal-2g.png"></image>
      <image v-if="networkType === '3g'" @click="showToast4network()"
             style="width: 24px; height: 24px;" src="@/static/images/signal-3g.png"></image>
      <image v-if="networkType === '4g'" @click="showToast4network()"
             style="width: 24px; height: 24px;" src="@/static/images/signal-4g.png"></image>
      <image v-if="networkType === 'wifi'" @click="showToast4network()"
             style="width: 24px; height: 24px;" src="@/static/images/signal-wifi.png"></image>
      <image v-if="networkType === 'unknown'" @click="showToast4network()"
             style="width: 24px; height: 24px;" src="@/static/images/signal-unknown.png"></image>
      <image v-if="networkType === 'none'" @click="showToast4network()"
             style="width: 24px; height: 24px;" src="@/static/images/signal-offline.png"></image>
    </template>
  </uni-nav-bar>
  <uni-search-bar v-model="boreListQueryVo.boreholeCode" @input="confirmSearch" radius="5"
                  placeholder="请输入钻孔名称"
                  cancelButton="always"/>


  <scroll-view scroll-y="true" class="scroll-have-search" style="background: #f7f7f7;"
               @scrolltolower="onEndReached">

    <uni-section class="mb-10" title="最近使用钻孔" type="line">

      <view class="bore-code-list-view-card" v-if="latestDesignList.length>0">


        <view class="bore-code-view" v-for="item in latestDesignList">
          <button v-if="item.boreStatus == 0 || item.boreStatus == null || item.boreStatus == '' "
                  class="bore-code-not-start" @click="toDrillHoleInfo(item)">
            {{ handleCharLength(item.boreholeCode) }}
          </button>
          <button v-if="item.boreStatus == 1 " class="bore-code-runing"
                  @click="toDrillHoleInfo(item)">{{ handleCharLength(item.boreholeCode) }}
          </button>
          <button v-if="item.boreStatus == 3 " class="bore-code-end"
                  @click="toDrillHoleInfo(item)">{{ handleCharLength(item.boreholeCode) }}
          </button>
          <button v-if="item.boreStatus == 2 " class="bore-code-exception"
                  @click="toDrillHoleInfo(item)">{{ handleCharLength(item.boreholeCode) }}
          </button>

        </view>


      </view>
    </uni-section>


    <uni-section class="mb-10" title="钻孔列表" type="line">
      <view class="w-50" @click="openSelectStatus" style="width: 40%;margin-left: 10px">
        <uni-data-select class="m-2" :placeholder="selectValue" :disabled="true">
        </uni-data-select>
      </view>
      <view class="bore-none" v-if="drillHoleList.length == 0">
        <view class="bore-none-text" style="margin-left: 10px">
          暂无数据~
        </view>
      </view>
      <view class="bore-code-list-view-card">
        <view class="bore-code-view" v-for="item in drillHoleList">
          <button v-if="item.boreStatus == 0 || item.boreStatus == null || item.boreStatus == '' "
                  class="bore-code-not-start" @click="toDrillHoleInfo(item)">
            {{ handleCharLength(item.boreholeCode) }}
          </button>
          <button v-if="item.boreStatus == 1 " class="bore-code-runing"
                  @click="toDrillHoleInfo(item)">
            {{ handleCharLength(item.boreholeCode) }}
          </button>
          <button v-if="item.boreStatus == 3 " class="bore-code-end"
                  @click="toDrillHoleInfo(item)">
            {{ handleCharLength(item.boreholeCode) }}
          </button>
          <button v-if="item.boreStatus == 2 " class="bore-code-exception"
                  @click="toDrillHoleInfo(item)">
            {{ handleCharLength(item.boreholeCode) }}
          </button>

        </view>


      </view>
    </uni-section>

    <uni-load-more v-if="drillHoleList.length != 0" :status="loadingStatus"/>
  </scroll-view>
  <uni-popup ref="popup" type="bottom" background-color="#fff">
    <view class="popupItem">
      <button type="default" class="m-2 fs-5" @click="selectStatus('全部')">全部</button>
      <button type="default" style="background-color:#898a73; color:white" class="m-2 fs-5" @click="selectStatus('未开始')">未开始</button>
      <button type="default" style="background-color:#F23F58; color:white" class="m-2 fs-5" @click="selectStatus('进行中')">进行中</button>
      <button type="default" style="background-color:#1aa034; color:white" class="m-2 fs-5" @click="selectStatus('已完成')">已完成</button>
      <button type="default" class="m-2 fs-5" @click="closePopup()">取消</button>
    </view>
  </uni-popup>

</template>


<script setup lang="ts">
import {
  ref,
  computed
} from "vue";
import {
  useRvo
} from '@/public/hook/useRvo';
import {
  onShow,
  onLoad,
  onHide
} from "@dcloudio/uni-app";
import {
  DrillDesign
} from "@/public/common/objectType";

import {
  getDesignList,
  listAllLikeBoreholeCode
} from "@/api/borehole/design";
// import Utils from '@/public/common/index';
// import store from '@/public/store/index'

import store from '@/store'

const networkIcon = ref("@/static/images/tabbar/network")
const projectId = ref('')

const drillHoleList = ref([] as Array<DrillDesign>)

const latestDesignList = ref([] as Array<DrillDesign>)
const total = ref(0)
const offline = computed(() =>
    store.state.settings.offline
)
const networkType = computed(() =>
    store.state.networkstatus.status
)
onHide(() => {
  popup.value.close();
  drillHoleList.value = []
})

const boreListQueryVo = ref(useRvo().queryBoreListRVO)

onLoad(() => {

})

onShow(async () => {
  console.log('offline', offline.value)
  console.log(' store.state.settings.offline', store.state.settings.offline)

  projectId.value = store.getters.projectId
  if (!projectId.value) {
    uni.switchTab({
      url: '/pages/index'  // 使用绝对路径并指向tabBar页面
    });
    uni.showToast({
      icon: "none",
      title: "请先选择项目"
    })
    return
  }
  latestDesignList.value = store.getters.latestDesignList

  drillHoleList.value = []
  console.log('latestDesignList.value', latestDesignList.value)


  loadingStatus.value = "more";

  // listVo.value.id = Utils.storageUtils.getProjectId()
  boreListQueryVo.value.belongProjectId = projectId.value
  boreListQueryVo.value.pageSize = 32
  boreListQueryVo.value.pageNum = 1
  boreListQueryVo.value.orderBy = "borehole_code asc"
  if (projectId.value) {
    await list();
  }


  // store.commit("SET_CURRENTBORE", {});
})


const selectValue = ref("请选择钻孔状态")


const toBoreDataInfo = (boreId: string) => {

}


/**
 * 选择钻孔状态
 */
const popup = ref(null);
const openSelectStatus = () => {
  popup.value.open();
}

const selectStatus = (status: string) => {
  const selectMap = {
    '全部': '',
    '未开始': '0',
    '进行中': '1',
    '已完成': '3',
  }
  console.log(status);
  /**
   * 执行筛选操作
   */
  selectValue.value = status;
  boreListQueryVo.value.boreStatus = selectMap[status];
  boreListQueryVo.value.pageNum = 1;
  drillHoleList.value = [];
  list();
  popup.value.close();
}

const closePopup = () => {
  popup.value.close();
}

const addNewDrillHole = () => {
  if (!store.getters.projectId) {
    // uni.navigateBack()
    uni.showToast({
      icon: "none",
      title: "请先选择项目"
    })
    return
  }
  uni.navigateTo({
    url: "/pages/borehole/addNewBorehole/index"
  })
}

/**
 * 进入钻探页面
 */
const toDrillHoleInfo = async (item) => {
  console.log("toDrillHoleInfo")

  // 设置最近使用钻孔
  let latestList = store.getters.latestDesignList
  // 最近使用为空，则直接添加进去
  if (!latestList || latestList.length == 0) {
    latestList = [item]
  } else {
    // 过滤掉id相等的钻孔，再存入
    latestList = latestList.filter(bore => {
      return bore.id != item.id
    })
    latestList.unshift(item)
  }

  // 存入store
  await store.dispatch('setLatestDesignList', latestList)

  uni.navigateTo({
    url: "/pages/borehole/boreholeInfo/index?id=" + item.id
  })
}


/**
 * 钻孔列表到底，分页
 */
const loadingStatus = ref('more');

const onEndReached = () => {
  console.log(loadingStatus.value)
  if (loadingStatus.value == 'more') {
    boreListQueryVo.value.pageNum++
    list();
  }
}

/**
 * 获取钻孔列表
 */

const list = async () => {
  loadingStatus.value = "loading"

  /*  if (Utils.storageUtils.getOfflinePattern()) {
      console.log("离线模式开启");
      /!**
       * 测试连本地数据库
       *!/
      let vo = useRvo().listRvo
      vo.pageNum = listVo.value.pageNum
      vo.pageSize = listVo.value.pageSize
      let whereStr;
      if (!Utils.strUtils.isEmpty(listVo.value.boreCode)) {
        whereStr = "code LIKE '%" + listVo.value.boreCode + "%' ";

        if (!Utils.strUtils.isEmpty(listVo.value.boreStatus)) {

          whereStr = "status = '" + listVo.value.boreStatus + "' AND code LIKE '%" + listVo.value
              .boreCode + "%' ";
        }


      } else {
        whereStr = {}
        if (!Utils.strUtils.isEmpty(listVo.value.boreStatus)) {
          whereStr = {
            status: listVo.value.boreStatus
          };
        }
      }

      let res: any = await Utils.offline.getListDrillhole(vo, whereStr)
      // if(Utils.storageUtils.getProjectId()===""){
      // 		res=''
      // }
      console.log(res.list, 'listsssssssssssssssssssssss')
      drillHoleList.value = [...drillHoleList.value, ...res.list]
      total.value = res.total;

      if (total.value == drillHoleList.value.length) {
        loadingStatus.value = "no-more"
      } else {
        loadingStatus.value = "more"
      }

    } else {
      console.log("联网模式");
      let res: any = await API.drillHoleApp.list(listVo.value);
      if (Utils.storageUtils.getProjectId() === "") {
        drillHoleList.value = []
      }
      drillHoleList.value = [...drillHoleList.value, ...res.data.list];

      total.value = res.data.total;

      if (total.value == drillHoleList.value.length) {
        loadingStatus.value = "no-more"
      } else {
        loadingStatus.value = "more"
      }
    }*/

  let res: any = await listAllLikeBoreholeCode(boreListQueryVo.value);

  drillHoleList.value = [...drillHoleList.value, ...res.rows];

  total.value = res.total;

  if (total.value == drillHoleList.value.length) {
    loadingStatus.value = "no-more"
  } else {
    loadingStatus.value = "more"
  }
  console.log('list', loadingStatus.value)
  console.log('drillHoleList.value.length', drillHoleList.value.length)
  console.log('total.value', total.value)

  //每次查询完都需要更新最近使用钻孔的状态到最新状态
  // 更新 latestDesignList
  if (latestDesignList.value) {
    latestDesignList.value = latestDesignList.value.map(latestDesign => {
      // 查找与 latestDesign.id 相同 id 的 drillHole 对象
      const matchingDrillHole = drillHoleList.value.find(drillHole => drillHole.id === latestDesign.id);

      // 如果找到匹配的 drillHole，返回更新后的对象，否则返回原对象
      return matchingDrillHole ? matchingDrillHole : latestDesign;
    });
  }

}

/**
 * 确定搜索
 */
const confirmSearch = async (e) => {
  boreListQueryVo.value.boreholeCode = e;
  boreListQueryVo.value.pageNum = 1;
  drillHoleList.value = [];
  await list();
}


/**
 * 离线模式相关控制
 */
const offlineOrNetwork = ref(false);

// const initNetworkOrOffline = () => {
//   offlineOrNetwork.value = Utils.storageUtils.getOfflinePattern();
// }


const showToast4network = (flag: boolean) => {

  switch (networkType.value) {
    case 'wifi':
      uni.showToast({
        title: '当前使用WIFI',
        icon: 'none',
        duration: 1000
      })
      break;
    case '2g':
      uni.showToast({
        title: '当前使用2G网络',
        icon: 'none',
        duration: 1000
      })
      break;
    case '3g':
      uni.showToast({
        title: '当前使用3G网络',
        icon: 'none',
        duration: 1000
      })
      break;
    case '4g':
      uni.showToast({
        title: '当前使用4G网络',
        icon: 'none',
        duration: 1000
      })
      break;
    case 'unknown':
      uni.showToast({
        title: '未知的网络状态',
        icon: 'none',
        duration: 1000
      })
      break;
    case 'none':
      uni.showToast({
        title: '当前无网络连接',
        icon: 'none',
        duration: 1000
      })
      break;
    default:
      uni.showToast({
        title: '离线模式',
        icon: 'none',
        duration: 1000
      })
  }
}

function handleCharLength(code){
  //
  return code.length>10?code.substring(0,10)+'...':code

}
</script>

<style scoped lang="scss">
//.button {
//  font-size: 14px;
//  width: 50px;
//  text-align: center;
//  background: linear-gradient(137deg, #FD6C40 0%, #FF7F58 100%);
//  border-radius: 34rpx;
//  border: 1px solid #FFD6D6;
//  height: 25px;
//  color: #ffffff;
//  line-height: 25px;
//}

.bore-code-not-start,
.bore-code-runing,
.bore-code-unclaimed,
.bore-code-end,
.bore-code-exception {
  //width: 220rpx;
  width: 90%;
  height: 80rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  //文本超过宽度时显示省略号
  text-align: center; /* 居中对齐文本 */
  overflow: hidden; /* 隐藏溢出内容 */
  white-space: nowrap; /* 禁止换行 */
}

.bore-code-not-start {

  background-color: #898a73;
  color: #e9e9e9;
  font-size: 15px;


}

.bore-code-runing {

  //background-color: #0081ff;
  background-color: #F23F58;
  color: #e9e9e9;
  font-size: 15px;


}

.bore-code-unclaimed {

  background-color: #ffd151;
  color: #e9e9e9;
  font-size: 15px;


}

.bore-code-end {


  //background-color: #1aa034;
  background-color: #1aa034;
  color: #e9e9e9;
  font-size: 15px;


}

.bore-code-exception {
  background-color: #ff5500;
  color: #e9e9e9;
  font-size: 15px;
}

.bore-code-view {
  width: 33%;
  height: 100rpx;
  display: flex;
  justify-content: center;
  align-items: center;

}

.bore-code-list-view-card {
  width: 720rpx;
  margin-left: 15rpx;
  background-color: rgba(225, 225, 225, 0.17);
  border-radius: 10px;
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-start;
  align-items: center;
}

.scroll-Y {
  height: calc(100vh - 124px);
}
</style>
