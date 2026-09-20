<template>
   <view class="locationChoose">
    <view class="statusBar" :style="{ height: statusBarHeight + 'rpx'}" style="width: 100%; background-color: #FFF;">
    </view>
    <view class="customBar" :style="{ height: navBarHeight + 'rpx'}">
      <uni-nav-bar :height="navBarHeight+'px'" @clickLeft="navback" left-icon="back" title="项目地图">
      </uni-nav-bar>
    </view>
    <view class="scroolV" :style="{height: 'calc(100vh - ' + (statusBarHeight + navBarHeight  ) + 'rpx)'}">

     <view class="projectMapContainer">
       <view id="popup" class="ol-popup" v-show="popupShow">


         <view class="project-data-item">
           <view style="min-width: 150rpx">项目图标:</view>
           <img style="width: 32px;height: 100% " :src="popupProject?imageBaseUrl+popupProject.projectImageUrl:null"/>
         </view>
         <view class="project-data-item">
           <view style="min-width: 150rpx">项目名称:</view>
           <view>{{popupProject?.projectName}}</view>
         </view>
         <view class="project-data-item">
           <view style="min-width: 150rpx">项目位置:</view>
           <view>{{popupProject?.projectLocation}}</view>
         </view>

         

         <a id="popup-closer" class="ol-popup-closer" @click="popupShow = false">
         </a>
       </view>
       <view class="zoom-container"></view>
       <view id="project_map" :info="info" :change:info="olPMap.receiveProjectInfo"  class="project_map"></view>
     </view>
    </view>
  </view>
</template>
<script >
import { ref, onMounted, reactive,computed } from 'vue';
import {
  onLoad,
  onShow,onPullDownRefresh
} from "@dcloudio/uni-app";
import wellknown from 'wellknown';
import config from '@/config'


import store from '@/store'

export default {
  name: "projectMap",
  data() {
    return {
      projectLocation: '',
      projectCoordinates:'',
      projectArea:'',
      popupShow: false,
      imageBaseUrl:config.fileUrl,
      info: "",
      popupProject: store.state.project.projectInfo
    };
  },
  methods: {
    // 接收renderjs发回的数据
    receiveRenderData(val) {

      console.log('接收来自renderjs数据-->', val);
      if(val){
        this.popupShow = val.popupShow
      }

    },
    changeInfo (val) {
      console.log('地图返回的值-->', val);
      this.info = val
    },
    navback ()  {
      uni.navigateBack({ delta: 1 });
    }
  },
  mounted(){
    console.log('位置选择')
    console.log('当前项目信息',store.state.project.projectInfo)
    if(store.state.project.projectInfo.projectCoordinates){
      let point = wellknown(store.state.project.projectInfo.projectCoordinates).coordinates
      let pointCoors=  `${point[0]},${point[1]}`
      setTimeout(() => {
        this.info = JSON.stringify({
          coordinates: pointCoors,...store.state.project.projectInfo
        })
        console.log('传入renderjs项目信息',this.info)
      },800)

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
    }
  },
  onShow:function(){
  },
  onLoad: function () {

  }
}
//  module="olMap" lang="renderjs" renderjs访问静态资源 直接根目录访问 如图片 ./static/images/location.png
 </script>


<script  module="olPMap" lang="renderjs">
import { Feature, Map, View } from 'ol'
import TileLayer from 'ol/layer/Tile'
import XYZ from 'ol/source/XYZ'
import { defaults as defaultControls } from 'ol/control'
import Point from "ol/geom/Point";
import Overlay from 'ol/Overlay'
import {Icon, Style} from "ol/style";
import VectorSource from "ol/source/Vector";
import {Vector as VectorLayer} from "ol/layer";
var container = null
let map = null
let  view = null
let  popup = null
let  xyzBaseMapLayer =null
let  annotateMapLayer = null
let  chosePositionLayer =null
let  chosePositionSource =null
export default {
	name: 'p-ol-map',
	data() {
		return {
		x:'',
		y:'',
    project:{}
		}
	},
	mounted() {
	  console.log('地图组件mounted')
		this.initMap();
	},
	methods: {
	  receiveProjectInfo(val) {
      console.log('接送当前项目val',val)
      if(val){
      this.project = JSON.parse(val)
      let projectObject = JSON.parse(val)
      let cc = projectObject.coordinates.split(',')
      this.x = Number(cc[0])
      this.y = Number(cc[1])
      // 初始当前位置
      let rectangs
      if(this.x&&this.y){
      rectangs = [this.x, this.y]
      } else{
       rectangs = [114.298572, 30.584355]
      }
      if(map){
        console.log('地图初始化跳转项目位置')
        map.getView().animate({ // 只设置需要的属性即可
        center: [rectangs[0], rectangs[1]], // 中心点
        zoom: 12, // 缩放级别
        rotation: undefined, // 缩放完成view视图旋转弧度
        duration: 1000 // 缩放持续时间，默认不需要设置
      })
      // 设计 钻孔图层
        chosePositionSource = new VectorSource();
        chosePositionLayer = new VectorLayer({
          source: chosePositionSource
        })
        map.addLayer(chosePositionLayer)
        const iconFeature = new Feature({
          geometry: new Point([rectangs[0], rectangs[1]]),

        });
        iconFeature.setStyle((resolution) => {
          return [new Style({
            image: new Icon({
              src: './static/images/ico_pro.png'
            }),
          })
          ];
        });
        iconFeature.setId(projectObject.id)
        iconFeature.setProperties({ projectImageUrl: projectObject.projectImageUrl})
        iconFeature.setProperties({ projectName: projectObject.projectName})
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
					center: [114.298572, 30.584355],
					minZoom: 5,
					maxZoom: 20,
					zoom: 13
				}),
			})

	  container = document.getElementById('popup');
    popup = new Overlay({
    element: container,
    positioning: 'bottom-center',
    stopEvent: false,
     });
    map.addOverlay(popup);


      // 绑定点击事件
    map.on("click", (evt) => {
      console.log('触发项目地图点击事件')
        const feature = map.forEachFeatureAtPixel(evt.pixel, function (feature) {
          return feature;
        });
        console.log('项目地图点击事件',feature)
        if(feature){
            const coordinate = evt.coordinate;
            popup.setPosition(coordinate);
            this.$ownerInstance.callMethod('receiveRenderData', {popupShow:true, projectInfo:this.project})
        }
      })

      chosePositionSource = new VectorSource();
      chosePositionLayer = new VectorLayer({
        source: chosePositionSource
      })
      map.addLayer(chosePositionLayer)
      console.log('地图初始完成')
		},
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
.scroolV {
  padding-top: 32rpx;
  background-color: #FFF;
  border-radius: 25rpx;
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
.searchBar {
  width: 92%;
  margin-left: 4%;
  margin-right: 4%;
  height: 102rpx;
  background: #f6f3f3;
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
  width: 100%;
  height: 100%;
  overflow: auto;
  border-radius: 20rpx 20rpx 20rpx 20rpx;
}
.zoom-container{
  position: absolute;
  z-index: 999;
  left: 24rpx;
  top:50%;
  height: 184rpx;
  width: 72rpx;
  border-radius: 5rpx;

}
.location-detail{
  width: 100%;
  height: 25%;
  overflow-y: scroll;
}

.ol-popup {
  position: absolute;
  background-color: white;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.2);
  padding: 15px;
  border-radius: 10px;
  border: 1px solid #cccccc;
  bottom: 12px;
  left: -160px;
  width: 360px;
}
.ol-popup:after,
.ol-popup:before {
  top: 100%;
  border: solid transparent;
  content: " ";
  height: 0;
  width: 0;
  position: absolute;
  pointer-events: none;
}
.ol-popup:after {
  border-top-color: white;
  border-width: 10px;
  left: 158px;
  margin-left: -10px;
}
.ol-popup:before {
  border-top-color: #cccccc;
  border-width: 11px;
  left: 158px;
  margin-left: -11px;
}
.ol-popup-closer {
  text-decoration: none;
  position: absolute;
  color: var(--el-color-primary);
  top: 2px;
  right: 8px;
}
.ol-popup-closer:after {
  content: "✖";
}

.project-data-item{
  display: flex;
  flex-direction: row;
  align-content: center;
  align-items: center;
  justify-content: start;
}
</style>
