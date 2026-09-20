<template>
  <view>
    <uni-nav-bar status-bar left-icon="left" @clickLeft="useNavBar().back()" title="查找钻孔">
    </uni-nav-bar>
    <view class="w-100">
      <uni-search-bar v-model="listVo.boreholeCode" @input="confirmSearch" radius="5" placeholder="请输入钻孔名称"
                      cancelButton="always"/>
    </view>
    <uni-section class="mb-10" title="钻孔列表" type="line">

      <view class="bore-code-list-view-card">

        <view class="bore-none" v-if="drillHoleList.length == 0">
          <view class="bore-none-text">
            暂无数据~
          </view>
        </view>

        <!-- 				<view class="bore-code-view"  v-for="item in drillHoleList">
                  <button v-if="item.status == '未开始' || item.status == null || item.status == '' " class="bore-code-not-start"
                    @click="toBoreDataInfo(item.id)">{{item.code}}</button>
                  <button v-if="item.status == '进行中' " class="bore-code-runing"
                    @click="toBoreDataInfo(item.id)">{{item.code}}</button>
                  <button v-if="item.status == '未领取' " class="bore-code-unclaimed"
                    @click="toBoreDataInfo(item.id)">{{item.code}}</button>
                  <button v-if="item.status == '已完成' " class="bore-code-end"
                    @click="toBoreDataInfo(item.id)">{{item.code}}</button>
                </view> -->
        <view class="bore-code-view" v-for="item in drillHoleList">
          <button v-debounce v-if="item.boreStatus == 0 || item.boreStatus == null || item.boreStatus == '' "
                  class="bore-code-not-start"
                  @click="toBoreDataInfo(item)">{{ handleCharLength(item.boreholeCode) }}
          </button>
          <button v-debounce v-if="item.boreStatus == 1 " class="bore-code-runing"
                  @click="toBoreDataInfo(item)">{{ handleCharLength(item.boreholeCode) }}
          </button>
          <button v-debounce v-if="item.boreStatus == 3 " class="bore-code-end"
                  @click="toBoreDataInfo(item)">{{ handleCharLength(item.boreholeCode) }}
          </button>
          <button v-debounce v-if="item.boreStatus == 2 " class="bore-code-exception"
                  @click="toBoreDataInfo(item)">{{ handleCharLength(item.boreholeCode) }}
          </button>

        </view>
        <uni-pagination class="page" title="标题文字" @change="list" show-icon="true" :total="total" :pageSize="24"
                        :current="current"></uni-pagination>
      </view>
    </uni-section>
  </view>
</template>


<script setup lang="ts">
import {
  onMounted,
  ref
} from "vue";
import {
  DrillDesign
} from "@/public/common/objectType";
import {
  useRvo
} from '@/public/hook/useRvo';
import {
  onLoad,
  onShow,
  onHide
} from "@dcloudio/uni-app";
import {
  getDesignList,
  listAllLikeBoreholeCode
} from "@/api/borehole/design";
import {getBoreHoleListWithGeom} from "@/api/map/map"
import {useNavBar} from "@/public/hook/useNavBar";

const listVo = ref(useRvo().queryBoreListRVO)
onLoad((option) => {
  listVo.value.belongProjectId = option.id
  list('init');
})

onShow(() => {
  // list()
})
onMounted(() => {
})

onHide(() => {
})
let current = ref()
let total = ref()
let idRvo = useRvo().idRvo;
let lat = ref()
let lon = ref()
/**
 * 获取钻孔列表
 */
let drillHoleList = ref([] as Array<DrillDesign>)
const confirmSearch = async (e) => {
  listVo.value.boreholeCode = e;
  listVo.value.pageNum = 1;
  drillHoleList.value = [];
  await list('init');
}

const list = async (e: any) => {

  // loadingStatus.value = "loading"

  /*
    if (Utils.storageUtils.getOfflinePattern()) {
      console.log("离线模式开启");
      /!**
       * 测试连本地数据库
       *!/
      let vo = useRvo().listRvo
      listVo.value.pageSize = 24
      listVo.value.pageNum = 1
      if (e !== 'init') {
        listVo.value.pageNum = e.current
      }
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
      // drillHoleList.value = [...drillHoleList.value, ...res.list]
      drillHoleList.value = res.list
      total.value = res.total;

      // if (total.value == drillHoleList.value.length) {
      // 	loadingStatus.value = "no-more"
      // } else {
      // 	loadingStatus.value = "more"
      // }

    } else {
      console.log("联网模式");
      // let res : any = await API.drillHoleApp.list(listVo.value);
      if (Utils.storageUtils.getProjectId() === "") {
        drillHoleList.value = []
      }
      listVo.value.pageSize = 24
      listVo.value.pageNum = 1
      if (e !== 'init') {
        listVo.value.pageNum = e.current
      }
      let res = await API.drillHoleApp.list(listVo.value) as any
      drillHoleList.value = res.data.list
      total.value = res.data.total
      // 	drillHoleList.value = [...drillHoleList.value, ...res.data.list];

      // 	total.value = res.data.total;

      // if (total.value == drillHoleList.value.length) {
      // 	loadingStatus.value = "no-more"
      // } else {
      // 	loadingStatus.value = "more"
      // }
    }
  */

  console.log("联网模式");

  listVo.value.pageSize = 24
  listVo.value.pageNum = 1
  if (e !== 'init') {
    listVo.value.pageNum = e.current
  }
  let res = await getBoreHoleListWithGeom(listVo.value) as any

  drillHoleList.value = res.rows
  console.log(' drillHoleList.value', drillHoleList.value)
  total.value = res.total


}


// listVo.value.pageSize=24
// listVo.value.pageNum=1
// if(e!=='init'){
// 	listVo.value.pageNum=e.current
// }
//  let res =  await API.drillHole.list(listVo.value) as any
//  drillHoleList.value=res.data.list
//  total.value=res.data.total	


const toBoreDataInfo = async (item: any) => {
  /*  if (Utils.storageUtils.getOfflinePattern()) {
      console.log(item);
      lan = item.coordinateDesignX
      lon = item.coordinateDesignY
      uni.reLaunch({
        url: '/pages/tabbar/map/Map?lan=' + lan + '&lon=' + lon + '&status=1'
        // url:'/pages/tabbar/map/Map'
      })

      uni.$emit('update', {lan: lan, lon: lon, status: 1})
    } else {
      idRvo.id = item.id
      let res = await API.map.info(idRvo) as any
      console.log(res.singleData.geom);
      let geom = res.singleData.geom
      lan = geom.slice(6, geom.length - 1).split(/\s+/)[0];
      lon = geom.slice(6, geom.length - 1).split(/\s+/)[1];
      uni.reLaunch({
        url: '/pages/tabbar/map/Map?lan=' + lan + '&lon=' + lon + '&status=1'
        // url:'/pages/tabbar/map/Map'
      })

      uni.$emit('update', {lan: lan, lon: lon, status: 1})
    }*/


  /*  uni.showToast({
      icon: "none",
      title: "开发中"
    })*/

  let geom = item.geom

  lon = geom.slice(6, geom.length - 1).split(/\s+/)[0];
  lat = geom.slice(6, geom.length - 1).split(/\s+/)[1];
  console.log('跳转时的lon和lat', geom, lon,lat)
  uni.reLaunch({
    url: '/pages/map/index?lat=' + lat + '&lon=' + lon + '&status=1'
    // url:'/pages/tabbar/map/Map'
  })


  uni.$emit('update', {lat: lat, lon: lon, status: 1})

}

function handleCharLength(code){
  //
  return code.length>10?code.substring(0,10)+'...':code

}

</script>

<style scoped>
.content {
  text-align: center;
  height: 400upx;
  margin-top: 200upx;
}

.bore-code-not-start,
.bore-code-runing,
.bore-code-unclaimed,
.bore-code-end,
.bore-code-exception {
  width: 220rpx;
  height: 80rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;           /* 隐藏溢出的文本 */
  white-space: nowrap;        /* 防止文本换行 */
  text-overflow: ellipsis;    /* 显示省略号 */


}

.bore-code-not-start {

  background-color: #898a73;
  color: #e9e9e9;
  padding-left: 0px;
  padding-right: 0px;
  font-size: 15px;


}

.bore-code-runing {

  background-color: #1aa034;
  //background-color: #0081ff;
  color: #e9e9e9;
  padding-left: 0px;
  padding-right: 0px;
  font-size: 15px;


}

.bore-code-unclaimed {

  background-color: #ffd151;
  color: #e9e9e9;
  padding-left: 0px;
  padding-right: 0px;
  font-size: 15px;


}

.bore-code-end {
  background-color: red;
  //background-color: #1aa034;

  color: #e9e9e9;
  padding-left: 0px;
  padding-right: 0px;
  font-size: 15px;


}

.bore-code-exception {
  background-color: #ff5500;
  color: #e9e9e9;
  padding-left: 0px;
  padding-right: 0px;
  font-size: 15px;
}

.bore-code-view {
  width: 240rpx;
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

.page {
  width: 31.5rem;
}

.bore-code-list-view-card {
  width: 720rpx;
  margin-left: 15rpx;
  background-color: rgba(225, 225, 225, 0.17);
  border-radius: 10px;
  display: flex;
  flex-wrap: wrap;
  justify-content: start;
  align-items: center;
}


</style>
