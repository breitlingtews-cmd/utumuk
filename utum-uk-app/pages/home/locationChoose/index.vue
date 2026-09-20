<template>
   <view class="locationChoose">
    <view class="statusBar" :style="{ height: statusBarHeight + 'rpx'}" style="width: 100%; background-color: #FFF;">
    </view>
    <view class="customBar" :style="{ height: navBarHeight + 'rpx'}">
      <uni-nav-bar :height="navBarHeight+'px'" @clickLeft="navback" left-icon="back" right-icon="checkmarkempty" @clickRight="confirmLocation" title="位置选择">
      </uni-nav-bar>
    </view>
    <view class="scroolV" :style="{height: 'calc(100vh - ' + (statusBarHeight + navBarHeight  ) + 'rpx)'}">

     <view class="projectMapContainer">
       <view v-show="searchShow" class="address-search-area">
         <view class="searchBar">
           <uni-search-bar placeholder="输入地址" v-model="address" bgColor="#eeeeee"
                           @confirm="queryAddress(true)" clearButton="always" cancelButton="always" radius="50"/>
         </view>
         <view class="splitLine"></view>

         <scroll-view scroll-y="true" @scrolltolower="scrolltolower" class="scroolV2">
           <view class="addressInfo" v-for="item in addressList" :key="item.id" @click="flyToAddress(item)">
<!--             <uni-tooltip class="item" :content="item.address" placement="bottom">-->
               <view class="addressInfo-text">
                 {{item.address}}
               </view>
<!--             </uni-tooltip>-->

           </view>
           <view class="mb-1 " style="align-self: flex-end;">
             <uni-load-more :status="more"></uni-load-more>
           </view>
         </scroll-view>

       </view>

       <view id="project_map" :info="info" :change:info="olMap.receiveCoordinate"  class="project_map"></view>

         <uni-fab ref="fab" :pattern="pattern" :content="content" :horizontal="horizontal" :vertical="vertical"
                  :direction="direction" @trigger="trigger" @fabClick="fabClick" />

     </view>
     <view class="location-detail">
        <uni-card :is-shadow="true" >
          <text class="uni-body">详细地址:{{ projectLocation }}</text>
        </uni-card>
        <uni-card :is-shadow="true" >
          <text class="uni-body"> 经纬度:{{ projectCoordinates }}</text>
        </uni-card>
      </view>


    </view>
  </view>
</template>
<!--module="olMap" lang="renderjs"-->
<script >
import { ref, onMounted, reactive,computed } from 'vue';
import {
  onLoad,
  onShow,onPullDownRefresh
} from "@dcloudio/uni-app";

import store from '@/store'

export default {
  name: "locationChoose",
  data() {
    return {
      address: '',
      searchShow:false,
      horizontal: 'left',
      vertical: 'bottom',
      direction: 'vertical',
      zoomLevel:12,
      queryType:'2',
      content: [{
        iconPath: '/static/images/mylocation.png',
        selectedIconPath: '/static/images/mylocation_selected.png',
        text: '当前位置',
        active: false
      },{
        iconPath: '/static/images/addres_search.png',
        selectedIconPath: '/static/images/addres_search_selected.png',
        text: '搜索地名',
        active: false
      }
      ],
      pattern: {
        color: '#7A7E83',
        backgroundColor: '#fff',
        selectedColor: '#F23F58',
        buttonColor: 'F23F58',
        iconColor: '#fff'
      },
      projectLocation: '',
      projectCoordinates:'',
      projectArea:'',
      info: '',
      addressList: [] ,
      total: 0 ,
      pageSize:5,
      pageNum:1,
      more: 'more'
    };
  },
  methods: {
    // 接收renderjs发回的数据
    receiveRenderData(val) {
      console.log('renderjs返回的值-->', val);
      if(val.x&&val.y){
        uni.request({
          url: "http://api.tianditu.gov.cn/geocoder?postStr={'lon':" + val.x + ",'lat':" + val.y + ",'ver':1}&type=geocode&tk=875d21df8695479411a73970aa2bf7cf", //仅为示例，并非真实接口地址。
          success: (res) => {
            console.log('请求结果：',res)
            if(res.statusCode == 200){
              console.log('请求成功')
              this.projectLocation =   res.data.result.formatted_address
              this.projectCoordinates =   `${res.data.result.location.lon},${res.data.result.location.lat}`
              this.projectArea =    res.data.result.addressComponent.province + "," + res.data.result.addressComponent.city+ "," + res.data.result.addressComponent.county
            }
          }
        });
      }
    },
    confirmLocation ()  {
      console.log('确定位置')
      const eventChannel = this.getOpenerEventChannel();
      eventChannel.emit('locationEventData', {projectLocation: this.projectLocation,projectCoordinates:this.projectCoordinates,projectArea:this.projectArea});
      uni.navigateBack({ delta: 1 });
    },
    changeInfo (val) {
      console.log('地图返回的值-->', val);
      this.info = val
    },
    navback ()  {
      uni.navigateBack({ delta: 1 });
    },
    trigger(e) {
      console.log(e)
      this.content[e.index].active = !e.item.active
      // uni.showModal({
      //   title: '提示',
      //   content: `您${this.content[e.index].active ? '选中了' : '取消了'}${e.item.text}`,
      //   success: function(res) {
      //     if (res.confirm) {
      //       console.log('用户点击确定')
      //     } else if (res.cancel) {
      //       console.log('用户点击取消')
      //     }
      //   }
      // })
      let that = this
      // 定位当前位置
      if(e.index == 0){
        if(store.state.location.longitude){
          console.log('存在位置信息')
          this.info =  `${store.state.location.longitude},${store.state.location.latitude}`
          this.receiveRenderData({x:Number(store.state.location.longitude),y:Number(store.state.location.latitude)})
          this.content[e.index].active = false
        } else {
          uni.getLocation({
            type: 'wgs84',
            geocode:true,//设置该参数为true可直接获取经纬度及城市信息
            success: function (res) {
              console.log('位置信息返回',res)
              that.receiveRenderData({x:Number(res.longitude),y:Number(res.latitude)})
              that.changeInfo(`${res.longitude},${res.latitude}`)
              that.content[e.index].active = false
            },
            fail: function () {
              uni.showToast({
                title: '获取地址失败，将导致部分功能不可用',
                icon:'none'
              });
            }
          });
        }
      }

      if(e.index == 1){
        if(this.searchShow == true){
          this.content[e.index].active = false
          this.searchShow =false
        } else {
          this.content[e.index].active = true
          this.searchShow =true
        }

      }

    },
    fabClick() {
    },
    queryAddress(first){
      if(first){
        this.pageNum = 1
      }
      let _this = this
      console.log('查询地址')
      let url = `http://api.tianditu.gov.cn/v2/search?postStr={'keyWord':"${this.address}",'level':${this.zoomLevel < 12 ? 12 : this.zoomLevel},'mapBound':"73.66,3.86,135.05,53.55",'queryType':"${this.queryType}",'start':${(this.pageNum-1) * this.pageSize},'count':${this.pageSize}}&type=query&tk=875d21df8695479411a73970aa2bf7cf`;
      uni.request({
        url: url,
        success: (res) => {
          console.log('地址请求成功',res)
          this.addressList = res.data.pois
          _this.total = Number(res.data.count)
          if(_this.total>_this.pageNum*_this.pageSize){
            _this.more = 'more'
          } else {
            _this.more = 'noMore'
          }
        }
      });

    },
    scrolltolower(){
      console.log('滚动到底部')
      this.pageNum++
      this.queryAddress()

    },
    flyToAddress(address){
     console.log('当前地址',address)
      if(address.lonlat){
        let arr = address.lonlat.split(',')
        this.info =  `${arr[0]},${arr[1]}`
      }

    },
    receiveZoom(zoom){
      console.log('检测缩放等级',zoom)
      this.zoomLevel = Math.floor(Number(zoom))
    }
  },
  mounted(){
    console.log('位置选择')
    let that = this
    if(store.state.location.longitude){
      console.log('存在位置信息')
      this.info =  `${store.state.location.longitude},${store.state.location.latitude}`
      this.receiveRenderData({x:Number(store.state.location.longitude),y:Number(store.state.location.latitude)})
    } else {
      uni.getLocation({
        type: 'wgs84',
        geocode:true,//设置该参数为true可直接获取经纬度及城市信息
        success: function (res) {
          console.log('位置信息返回',res)
          that.receiveRenderData({x:Number(res.longitude),y:Number(res.latitude)})
          that.changeInfo(`${res.longitude},${res.latitude}`)
        },
        fail: function () {
          uni.showToast({
            title: '获取地址失败，将导致部分功能不可用',
            icon:'none'
          });
        }
      });
    }
  },
  watch: {
    address: function(newVal, oldVal) {

      this.queryAddress(true)
    }
  },
  computed: {
    statusBarHeight(){
      console.log('statusBar', store.getters.statusbar)
      return store.getters.statusbar
    },
    customBarHeight() {
      console.log('customBar', store.getters.custombar)
      return store.getters.custombar
    },
    navBarHeight(){
      console.log('customBar', store.getters.custombar - store.getters.statusbar);
      return store.getters.custombar - store.getters.statusbar;
    },
    location(){
      return store.state.location
    }
  },
  onShow:function(){
    console.log('位置选择OnSHOW')

  },
  onLoad: function () {
    // store.dispatch('startLocationUpdates')
    const eventChannel = this.getOpenerEventChannel();
    eventChannel.emit('locationEventData', {});
  },
  onHide: function () {
    console.log('位置选择OnHide')
    // store.dispatch('stopLocationUpdates')
    console.log('hide')
  },
}
// renderjs访问静态资源 直接根目录访问 如图片 ./static/images/location.png
 </script>


<script module="olMap" lang="renderjs">
import { Feature, Map, View } from 'ol'
import TileLayer from 'ol/layer/Tile'
import XYZ from 'ol/source/XYZ'
import { defaults as defaultControls } from 'ol/control'
import Point from "ol/geom/Point";
import {Icon, Style} from "ol/style";
import VectorSource from "ol/source/Vector";
import {Vector as VectorLayer} from "ol/layer";
let map = null
let  view=null
let  xyzBaseMapLayer =null
let  annotateMapLayer = null
let  chosePositionLayer =null
let  chosePositionSource =null
export default {
	name: 'c-ol-map',
	data() {
		return {
		x:'',
		y:'',
		}
	},
	mounted() {

		this.initMap();
	},
	methods: {
	  receiveCoordinate(val) {
      console.log('接送当前位置val',val)
      if(val){
      let cc = val.split(',')
      this.x = Number(cc[0])
      this.y = Number(cc[1])
      // 初始当前位置
      let rectangs
      if(this.x&&this.y){
      rectangs = [this.x, this.y]
      } else{
       rectangs = [114.280485, 30.280073]
      }
      if(map){
        map.getView().animate({ // 只设置需要的属性即可
        center: [rectangs[0], rectangs[1]], // 中心点
        zoom: 12, // 缩放级别
        rotation: undefined, // 缩放完成view视图旋转弧度
        duration: 1000 // 缩放持续时间，默认不需要设置
      })
      this.$ownerInstance.callMethod('receiveRenderData', {x:rectangs[0],y:rectangs[1]})
      // 设计 钻孔图层
      if(chosePositionSource==null){
       chosePositionSource = new VectorSource();
      }
      chosePositionSource.clear()

      if(chosePositionLayer == null){
          chosePositionLayer = new VectorLayer({
          source: chosePositionSource
        })
      }
        const iconFeature = new Feature({
          geometry: new Point([rectangs[0], rectangs[1]]),
        });
        iconFeature.setStyle((resolution) => {
          return [new Style({
            image: new Icon({
              src: './static/images/location.png'
              //src: 'http://192.168.1.6/profile/images/location.png'
            }),
          })
          ];
        });
        chosePositionSource.addFeature(iconFeature)
      }
   }
    },
    initMap() {
			var tdt = new TileLayer({
				source: new XYZ({
					url: 'http://t2.tianditu.gov.cn/DataServer?T=img_w&x={x}&y={y}&l={z}&tk=26d2e97bdbaa68c5a47117f95eff0d98',
				}),
			})
			var tdtLabel = new TileLayer({
				source: new XYZ({
					url: 'http://t2.tianditu.gov.cn/DataServer?T=cia_w&x={x}&y={y}&l={z}&tk=26d2e97bdbaa68c5a47117f95eff0d98',
				}),
			})
			map = new Map({
				controls: defaultControls({
					attribution: false,
					zoom: false,
					rotate: false,
				}),
				target: 'project_map',
				layers: [tdt, tdtLabel],
				view: new View({
					projection: "EPSG:4326",
					center: [118.0313, 27.7608],
					minZoom: 5,
					maxZoom: 20,
					zoom: 13
				}),
			})
      // 绑定点击事件
      map.on("click", (evt) => {
      console.log('地图点击事件')
        chosePositionSource.clear()
        let rectangs = evt.coordinate;
        const iconFeature = new Feature({
          geometry: new Point([rectangs[0], rectangs[1]]),
        });
        iconFeature.setStyle((resolution) => {
          return [new Style({
            image: new Icon({
              src: './static/images/location.png'
            }),
          })
          ];
        });
        chosePositionSource.addFeature(iconFeature)
        this.x=rectangs[0]
        this.y=rectangs[1]
        this.$ownerInstance.callMethod('receiveRenderData', {x:this.x,y:this.y})
      })

      chosePositionSource = new VectorSource();
      chosePositionLayer = new VectorLayer({
        source: chosePositionSource
      })
      map.addLayer(chosePositionLayer)


       let _this = this
      //监测地图zoom改变
      map.getView().on('change:resolution',function (e) {

          let zoom = map.getView().getZoom();
          console.log('地图zoom改变',zoom)
          //整数校验
          _this.$ownerInstance.callMethod('receiveZoom',zoom )

      });

		},
		onClick(event, ownerInstance) {
       setTimeout(() => {
        this.$ownerInstance.callMethod('receiveRenderData', {x:this.x,y:this.y})
       },50)
    }
}
}
</script>

<style scoped lang="scss">
@import url("@/static/ol/index.css");
.customBar {
  width: 100vw;
}
.pjInfo {
  margin-left: 5rpx;
  margin-top: 5px;
  display: flex;
}

.project-location{
  font-size: 20rpx;
  margin-left: 4rpx;
  font-weight: 500;
  color: #A7A9AD;
  line-height: 20rpx;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.projectStage {
  margin-left: 12rpx;
  background: #17B51D;
  border-radius: 2px;
  font-size: 8px;
  font-weight: 500;
  color: #FFFFFF;
  line-height: 9px;
  padding: 6rpx;
}
.projectNameText {
  font-size: 28rpx;

  font-weight: bold;
  color: #333C4F;
  line-height: 32rpx;
}
.projectName {
  display: flex;
  flex-direction: column;
  margin-left: 12rpx;
}
.projeImage {
  margin-top: 13px;
  margin-left: 24rpx;
  display: flex;
  flex-direction: row;
}
.currentProjectTitle {
  font-size: 32rpx;

  font-weight: bold;
  color: #333C4F;
  line-height: 19px;
}
.projectInfo {
  height: 170rpx;
  margin: 0px 24rpx;
  border-bottom: 2rpx solid #F2F3F5;
  display: flex;
}

.screeningV {
  height: 44rpx;
  background: #FFF;
  width: 100%;
}
.splitLine {
  width: 100%;
  height: 1rpx;
  background: #F2F3F5;
}

.popupItem {
  height: 144rpx;
  display: flex;
  padding-top: 2rpx;
  padding-bottom: 2rpx;
  flex-direction: column;
  justify-content: space-around;
  align-items: center;
}
.project-choose-btn{
  width: 100%;
  height: 50%;
  font-size: 16px;
  background: white;
  border-radius: 0;
}
.project_map{
  width: 100%;
  height: 100%;
}
.projectMapContainer{
  position: relative;
  width: 100%;
  height: 75%;
  overflow: auto;
  border-radius: 20rpx 20rpx 20rpx 20rpx;
}
.address-search-area{
  z-index: 9999;
  width: 100%;
  height: 300px;
  position: absolute;
  //background-color: rgba(255, 255, 255, 0.5); /* 红色，50% 透明度 */
  top: 0;
}
.map-fab{
  position: absolute;
  top: 10px;
  right: 10px;
}
.location-detail{
  width: 100%;
  height: 25%;
  overflow-y: scroll;
}

.searchBar {
  width: 100%;
  //margin-left: 4%;
  //margin-right: 4%;
  height: 54px;
  //background: #f6f3f3;
  background-color: rgba(246, 243, 243, 0.8);
}



.splitLine {
  width: 100%;
  height: 1px;
  background: #F2F3F5;
}

.scroolV{
  padding-top: 32rpx;
  background-color: #FFF;
  border-radius: 25rpx;
}

.scroolV2{
  width: 100%;
  //margin-left: 4%;
  //margin-right: 4%;
  height: 295px;
  //background: #f6f3f3;
  background-color: rgba(246, 243, 243, 0.8);
  border-radius: 0 0 5px 5px;
}
.addressInfo{
  width: 100%;
  height: 53px;
  padding: 3px 6px;
  display: flex;
  flex-direction: row;
}
.addressInfo-text{
  // 文本超过宽度自动省略号
  display: flex;
  flex-direction: row;
  align-items: center;
  height: 100%;
}
//.fly-to{
//  width: 20%;
//  height: 100%;
//  display: flex;
//  flex-direction: row;
//  align-items: center;
//  justify-content: center;
//}
</style>
