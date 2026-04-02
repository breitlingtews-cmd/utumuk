<template>
  <div v-if="props.show">
  <el-dialog :lock-scroll="false"
             title="选择位置"
             class="location-select-dialog"
             v-model="dialogShow"
             @closed="closeModal"
             :show-close="true"
             center align-center
             destroy-on-close>
    <div  class="location-choose-container">
      <div class="location-address">
        <el-form  ref="queryRef" :inline="true" >
          <el-form-item label="地址名称">
            <el-input
                v-model="address"
                placeholder="请输入地址名称"
                clearable
                style="width: 200px"/>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="queryAddress(true)">搜索</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div v-show="address" class="address-list">
        <ul v-infinite-scroll="load" :infinite-scroll-immediate="false" :infinite-scroll-distance="20" class="infinite-list" style="overflow: auto">
          <li v-for="item in addressList"  :key="item.address" @click="flyToAddress(item)" class="infinite-list-item">{{ item.address }}</li>
          <div class="more-title"><span>{{more == 'more'?'下拉加载更多':'暂无更多数据'}}</span></div>
        </ul>
      </div>

      <div class="project_map" id="project_map" ref="container" >
      </div>
      <div style="  display: flex; flex-direction: row;">
        当前选择详细的地址:{{ projectLocation }}
      </div>
      <div  style="display: flex; flex-direction: row;">
        当前选择详细的经纬度:{{ projectCoordinates }}
      </div>
      <el-button type="primary"   style="position: absolute; z-index: 99; bottom: 3px; right: 5px"
                 @click="confirmLocation()">确定
      </el-button>
    </div>
  </el-dialog>
  </div>
</template>

<script setup>
import {defineProps, ref, watch} from "vue";
import { inject, onMounted } from "vue";
import 'ol/ol.css'
import { Map, View } from 'ol'
import TileLayer from 'ol/layer/Tile'
import WMTSSource from 'ol/source/WMTS'
import WMTSTileGrid from 'ol/tilegrid/WMTS'
import {get} from 'ol/proj'
import {getWidth ,getTopLeft}from 'ol/extent'
import GeoJSON from 'ol/format/GeoJSON'
import VectorSource from 'ol/source/Vector'
import XYZ from 'ol/source/XYZ'
import { Vector as VectorLayer } from 'ol/layer'
import { createEmpty, extend , boundingExtent } from 'ol/extent' // 导入ol.extent模块
import Feature from 'ol/Feature'
import Point from "ol/geom/Point"
import { MultiPoint } from 'ol/geom'
import Overlay from 'ol/Overlay'
import WKT from 'ol/format/WKT'
import { Circle as CircleStyle, Icon, Style } from 'ol/style'
import Text from 'ol/style/Text'
import Stroke from 'ol/style/Stroke'
import Fill from 'ol/style/Fill'
import axios from 'axios'
const emit = defineEmits(['update:show','confirm'])
const props = defineProps({
  show: Boolean,
})
const dialogShow = ref(false)

const address = ref(null)

const addressList=ref([])
const total = ref(0)
const pageSize = ref(10)
const pageNum= ref(1)
const zoomLevel= ref(12)
const more= ref("more")

import location from '@/assets/gisIco/location.png'
import {defaults, FullScreen, Rotate, Zoom, ZoomSlider} from "ol/control";

//位置描述
const projectLocation = ref('')
// 经纬度坐�?
const projectCoordinates = ref('')
const projectArea = ref('')
let view = null
let map = null
let xyzBaseMapLayer = null
let annotateMapLayer = null
let chosePositionLayer = null
let chosePositionSource = null
const count = ref(0)
const load = async () => {
  if(more.value == 'more'){
    pageNum.value +=1
    await queryAddress(false)
  }

}

async function queryAddress(first){
  if(first){
    pageNum.value = 1
  }
  console.log('查询地址')
  let url = `http://api.tianditu.gov.cn/v2/search?postStr={'keyWord':"${address.value}",'level':${zoomLevel.value < 12 ? 12 : zoomLevel.value},'mapBound':"73.66,3.86,135.05,53.55",'queryType':"2",'start':${(pageNum.value-1) * pageSize.value},'count':${pageSize.value}}&type=query&tk=875d21df8695479411a73970aa2bf7cf`;
  let res = await  axios.get(url)
   if(res){
     addressList.value = res.data.pois
     total.value = Number(res.data.count)
     if(total.value>(pageNum.value*pageSize.value)){
       more.value = 'more'
     } else {
       more.value = 'noMore'
     }
   }
}

watch(()=>props.show,(newValue)=>{
  dialogShow.value = newValue;
  if(newValue){
    setTimeout(() => {initMap()},1000)
  }
})

watch(()=>address.value,(newValue)=>{
  if(newValue){
    console.log('地址变化')
    queryAddress(true)
  }
})


onMounted(() => {

})

function initMap() {
  console.log('----------加载位置地图--------------')
  view = new View({
    projection: 'EPSG:4326', // 使用这个坐标�?
    center: [114.280485, 30.280073],
    zoom: 5,
    maxZoom: 23,
    minZoom: 1,
    // 1.设置缩放级别为整�?
    // constrainResolution: true,
    // 2.关闭无级缩放地图
    // smoothResolutionConstraint: false
  })
  map = new Map({
    target: 'project_map',
    view: view,
    // controls:defaults({
    //   zoom:true,
    //   rotate:false,
    //   attribution:false,
    // }).extend([//添加新控�?
    //   new Rotate,
    //   new Zoom(),
    // ])
  })

  //tdtxyz
  let url = 'http://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}'
  url = `${url}&T=vec_c&tk=26d2e97bdbaa68c5a47117f95eff0d98`
  const source = new XYZ({
    url: url,
    projection: 'EPSG:4326'
  })
  xyzBaseMapLayer = new TileLayer({
    source: source
  })

  let url2 = "http://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}";
  url2 = `${url2}&T=cva_c&tk=26d2e97bdbaa68c5a47117f95eff0d98`;
  const sourceCVA = new XYZ({
    url: url2,
    projection: "EPSG:4326",
  })

  annotateMapLayer = new TileLayer({
    source: sourceCVA
  })
  map.addLayer(xyzBaseMapLayer)
  map.addLayer(annotateMapLayer)
  // 绑定点击事件
  map.on("click", (evt) => {
    chosePositionSource.clear()
    let rectangs = evt.coordinate;
    const iconFeature = new Feature({
      geometry: new Point([rectangs[0], rectangs[1]]),
    });
    iconFeature.setStyle((resolution) => {
      return [new Style({
        image: new Icon({
          src: location
        }),
      })

      ];

    });
    chosePositionSource.addFeature(iconFeature)
    queryLoctionParms(rectangs[0], rectangs[1])
  });

  // 初始当前位置
  let rectangs = [114.280485, 30.280073]
    map.getView().animate({ // 只设置需要的属性即�?
    center: [rectangs[0], rectangs[1]], // 中心�?
    zoom: 12, // 缩放级别
    rotation: undefined, // 缩放完成view视图旋转弧度
    duration: 1000 // 缩放持续时间，默认不需要设�?
  })
  queryLoctionParms(rectangs[0], rectangs[1])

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
        src: location,
      }),
    })
    ];

  });
  chosePositionSource.addFeature(iconFeature)


  map.getView().on('change:resolution',function (e) {

    let zoom = map.getView().getZoom();
    console.log('地图zoom改变',zoom)
    //整数校验
    zoomLevel.value = Math.floor(Number(zoom))
  });


}

function handleQuery(){
  console.log('----------查询地址--------------',address.value)
}

function flyToAddress(address){
  if(address.lonlat){
    let rectangs = address.lonlat.split(',')

    chosePositionSource.clear()
    const iconFeature = new Feature({
      geometry: new Point([Number(rectangs[0]), Number(rectangs[1])]),
    });
    iconFeature.setStyle((resolution) => {
      return [new Style({
        image: new Icon({
          src: location
        }),
      })
      ];
    });
    chosePositionSource.addFeature(iconFeature)

    map.getView().animate({ // 只设置需要的属性即�?
      center: [Number(rectangs[0]), Number(rectangs[1])], // 中心�?
      zoom: 12, // 缩放级别
      rotation: undefined, // 缩放完成view视图旋转弧度
      duration: 1000 // 缩放持续时间，默认不需要设�?
    })
    queryLoctionParms(Number(rectangs[0]), Number(rectangs[1]))
  }

}



/**
 * 位置确定
 */
function confirmLocation(){
  emit('confirm',{projectLocation: projectLocation.value,projectCoordinates: projectCoordinates.value,projectArea: projectArea.value})
  closeModal()
}

function closeModal() {
  // 在子组件内部关闭弹窗
  dialogShow.value = false
  emit('update:show',false)
}


function queryLoctionParms(x, y) {

  axios.get("http://api.tianditu.gov.cn/geocoder?postStr={'lon':" + x + ",'lat':" + y + ",'ver':1}&type=geocode&tk=875d21df8695479411a73970aa2bf7cf").then((response) => {
    // console.log(response)
    if(response.status == 200){
      projectLocation.value =   response.data.result.formatted_address
      projectCoordinates.value =   `${response.data.result.location.lon},${response.data.result.location.lat}`
      projectArea.value =    response.data.result.addressComponent.province + "," + response.data.result.addressComponent.city
    }
  })

  // $.ajax({
  //   type:"GET",
  //   url : "http://api.tianditu.gov.cn/geocoder?postStr={'lon':" + x + ",'lat':" + y + ",'ver':1}&type=geocode&tk=875d21df8695479411a73970aa2bf7cf",
  //   contentType: "application/x-www-form-urlencoded; charset=utf-8",
  //   success:(res)=>{
  //     res = JSON.parse(res)
  //     this.newProject.projectLocation = res.result.formatted_address
  //     this.newProject.projectArea = res.result.addressComponent.province + "," + res.result.addressComponent.city
  //     this.newProject.projectCoordinates = x + "," + y
  //
  //     this.coordinatesX = x ;
  //     this.coordinatesY = y;
  //   }
  // });
}

</script>

<style scoped lang="scss">
:deep(.location-select-dialog){
  border-radius: 12px;
  width: 60%;
  min-height: 520px;
}

:deep(.el-dialog__body){
  padding: 5px calc(var(--el-dialog-padding-primary) + 1px);
  animation: scale 0.32s ease ; // 动画
  @keyframes scale {
    0% {
      opacity: 0;
      transform: scale3d(0, 0, 0);
    }
    30% {
      opacity: 0.3;
      transform: scale3d(0, 0.3, 0.3);
    }
    60% {
      opacity: 0.6;
      transform: scale3d(0, 0.6, 0.6);
    }
    100% {
      opacity: 1;
      transform: scale3d(1, 1, 1);
    }
  }
}

.bounce-enter-active {
  animation: bounce-in 0.3s;
}
.bounce-leave-active {
  animation: bounce-in 0.3s reverse;
}
@keyframes bounce-in {
  0% {
    transform: scale(0);
  }
  50% {
    transform: scale(0.5);
  }
  100% {
    transform: scale(1);
  }
}


.project_map{
  width: 100%; 
  height: 420px ; 
  z-index:999;
  border-radius: 8px;
  
}

:deep(.project_map .ol-zoom) {
  top: 10px;
  left: auto;
  right: 10px;
}


.location-choose-container{
  position: relative;
  border-radius: 12px
}

.location-address{
  height: 50px;
}
.address-list{
  position: absolute;
  top: 50px;
  left: 0;
  height: 320px;
  width: 60%;
  overflow: auto;
  background-color: rgba(241, 246, 252, 0.6);
  border: 1px solid rgba(241, 246, 252, 0.8);
  border-radius:  0 0 15px 15px;
  z-index: 9999;
}
.more-title{
  height: 20px;
  width: 100%;
  display: flex;
  flex-direction: row;
  justify-content: center;
  align-items: center;
}

.infinite-list {
  height: 100%;
  padding: 0;
  margin: 0;
  list-style: none;
}

.infinite-list .infinite-list-item {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 60px;
  overflow: auto;
  border-bottom: 1px solid rgba(229, 238, 250, 0.8);
  //background: var(--el-color-primary-light-9);
  //background-color: rgba(241, 246, 252, 0.2);
  color: var(--el-color-primary);
}
.infinite-list .infinite-list-item + .list-item {
  margin-top: 10px;
}

::-webkit-scrollbar {
  width: 0px;
  height: 0px;
}
</style>