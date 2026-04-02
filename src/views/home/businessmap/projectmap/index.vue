<template>
  <div class="projectMap">
    <div id="popup" class="ol-popup" v-show="popupShow">
      <a id="popup-closer" class="ol-popup-closer" @click="popupShow = false">
      </a>
      <div id="popup-content">
        <el-descriptions
            style="margin-top: 10px"
            :column="1"
            border
            v-if="popupType == 'UNIQUE'">
          <el-descriptions-item
              width="150px"
          >
            <template #label>
<!--              <i class="el-icon-user"></i>-->
              <el-icon :size="16">
                <takeaway-box />
              </el-icon>

              项目名称
            </template>
            {{ popupProjectInfo.projectName }}
          </el-descriptions-item>
          <el-descriptions-item>
            <template #label>
<!--              <i class="el-icon-mobile-phone"></i>-->
              <el-icon :size="16">
                <Tickets />
              </el-icon>
              项目编号
            </template>
            {{ popupProjectInfo.projectCode }}
          </el-descriptions-item>

          <el-descriptions-item>
            <template #label>
              <el-icon :size="16">
                <user-filled />
              </el-icon>
              项目负责�?
            </template>
            {{ popupProjectInfo.professionalLeaderName }}
          </el-descriptions-item>

          <el-descriptions-item>
            <template #label>
<!--              <i class="el-icon-location-outline"></i>-->
              <el-icon :size="16">
                <location-filled />
              </el-icon>
              项目地址
            </template>
            {{ popupProjectInfo.projectLocation }}
          </el-descriptions-item>
          <el-descriptions-item>
            <template #label>
<!--              <i class="el-icon-tickets"></i>-->
              <el-icon :size="16">
                <tickets />
              </el-icon>
              项目状�?
            </template>
            <el-tag
                type="info"
                v-if="popupProjectInfo.projectStage == '未开�?"
            >未开�?/el-tag
            >
            <el-tag  v-if="popupProjectInfo.projectStage == '进行�?"
            >进行�?/el-tag
            >
            <el-tag
                type="warning"
                v-if="popupProjectInfo.projectStage == '暂停�?"
            >暂停�?/el-tag
            >
            <el-tag
                type="success"
                v-if="popupProjectInfo.projectStage == '已完�?"
            >已完�?/el-tag
            >
          </el-descriptions-item>
          <el-descriptions-item>
            <template #label>
<!--              <i class="el-icon-office-building"></i>-->
              <el-icon :size="16">
                <office-building />
              </el-icon>
              项目开始时�?
            </template>
            {{ popupProjectInfo.projectPlanStartTime? parseTime(popupProjectInfo.projectPlanStartTime) : '' }}
          </el-descriptions-item>
          <el-descriptions-item>
            <template #label>
<!--              <i class="el-icon-office-building"></i>-->
              <el-icon :size="16">
                <office-building />
              </el-icon>

              项目结束时间
            </template>
            {{ popupProjectInfo.projectPlanEndTime? parseTime(popupProjectInfo.projectPlanEndTime) : '' }}
          </el-descriptions-item>
          <el-descriptions-item style="text-align: center">
            <template #label>
<!--              <i class="el-icon-location-outline"></i>-->
              <el-icon :size="16">
                <fold />
              </el-icon>
              操作
            </template>
            <!-- <el-button type="success" >保存当前坐标</el-button> -->
            <el-button
                type="primary"
                @click="enterProject(popupProjectInfo)"
            >进入项目</el-button
            >
          </el-descriptions-item>
        </el-descriptions>
        <el-table
            v-if="popupType == 'MULTIPLE'"

            :data="paginatedClusterList"
            style="width: 100%; pading: 0px; margin-top: 10px"
            :header-cell-style="{
            ' color': ' #333',
            'background-color': '#f4f4f4',
            'border-bottom': '1px RGBA(199, 199, 199, 1) solid',
          }"
        >
          <el-table-column prop="measureBoreId" label="缩略�? width="80">
            <template #default="scope">
              <div style="text-align: center; width: 100%">
                <el-image
                    style="width: 24px; height: 24px"
                    :src="scope.row.values_.projectImageUrl"
                >
                </el-image>
              </div>
            </template>
          </el-table-column>
          <el-table-column min-width="180" label="项目名称">
            <template #default="scope">
              <p @click="flyToByMap(scope.row)" class="projectNameTtile">
                {{ scope.row.values_.projectName }}
              </p>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="popupType == 'MULTIPLE' && cilikFeatureList.length > 5" class="popup-pagination">
          <el-pagination
              background
              layout="prev, pager, next"
              :total="cilikFeatureList.length"
              :page-size="clusterPageSize"
              :current-page="clusterPageNum"
              :small="true"
              :pager-count="3"
              @current-change="handleClusterPageChange"/>
        </div>
      </div>

    </div>
    
    <!-- 顶部项目搜索�?-->
    <div class="project-search-container">
      <div class="search-box">
        <el-input
            v-model="searchKeyword"
            placeholder="请输入项目名称搜�?
            clearable
            @input="handleSearch"
            @clear="handleSearchClear"
            prefix-icon="Search"
            size="large">
        </el-input>
      </div>
      
      <!-- 搜索结果列表 -->
      <div v-if="searchResultList.length > 0 && searchKeyword" class="search-result-list">
        <div class="result-header">
          <span>搜索结果（{{ searchResultList.length }}�?/span>
          <el-icon @click="handleSearchClear" class="close-icon"><Close /></el-icon>
        </div>
        <div class="result-items">
          <div
              v-for="(item, index) in searchResultList"
              :key="index"
              class="result-item"
              @click="handleSearchResultClick(item)">
            <div class="result-item-main">
              <div class="result-item-name">
                <el-icon><Location /></el-icon>
                <span>{{ item.projectName }}</span>
              </div>
              <div class="result-item-info">
                <el-tag size="small" type="primary">{{ item.projectType }}</el-tag>
                <span class="result-item-location">{{ item.projectLocation }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 无结果提�?-->
      <div v-if="searchKeyword && searchResultList.length === 0" class="search-no-result">
        <el-empty description="未找到匹配的项目" :image-size="80"></el-empty>
      </div>
    </div>
    
    <div class="searchProjectBg"></div>
    <div class="searchProject">
      <div class="project-filter-section">
        <div class="bore-list-tiltle">项目类别</div>
        <div class="handler">
          <el-checkbox-group
              v-model="projectTypeArr"
              @change="list()"
              >
            <el-checkbox
                v-for="(item, index) in uk_project_type"
                :key="index"
                :label="item.value"
            >{{item.label}}</el-checkbox>
          </el-checkbox-group>
        </div>

        <div class="bore-list-tiltle">项目进度</div>
        <div class="handler">
          <div class="poccesHandler">
            <el-checkbox-group
                @change="list()"
                v-model="projectStageArr"
                >
              <el-checkbox v-for="(item, index) in uk_project_status" :label="item.value">{{item.label}}</el-checkbox>
            </el-checkbox-group>
          </div>
        </div>
      </div>

      <div class="boreTable">
        <div class="bore-list-tiltle" >项目列表</div>
        <div class="mapPjList">
          <div class="listItem">
            <div class="itemimage">缩略�?/div>
            <div class="itemPjName">项目名称</div>
          </div>

          <div
              class="listItem"
              v-for="(item, index) in projectList"
              :key="index">
            <div class="itemimage">
              <el-image
                  style="width: 34px; height: 34px"
                  :src="item.projectImageUrl">
              </el-image>
            </div>
            <div
                class="itemPjName"
                style="
                font-weight: 550;
                color: #ffffff;
                line-height: 16px;
                font-size: 13px;
              ">
              <p @click="flyToByList(item)">{{ item.projectName }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="project_map" id="project_map" ref="container"></div>
  </div>
</template>
<script setup>
import "ol/ol.css"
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
import Cluster from 'ol/source/Cluster';


import wellknown from 'wellknown';
import usePermissionStore from '@/store/modules/permission'
import useUserStore from '@/store/modules/user'
import useProjectStore from '@/store/modules/project'
import {listProject,delProject,addProject,updateProject} from "@/api/home/projectmanage/myproject"

import  icon from '@/assets/gisIco/ico_pro.png'
import {parseTime} from "../../../../utils/ruoyi.js";

const { proxy } = getCurrentInstance()

const { uk_project_type } = proxy.useDict("uk_project_type")
const { uk_project_status } = proxy.useDict("uk_project_status")

const projectStore = useProjectStore()
const router = useRouter()

//地图容器
let map
let view
//矢量地图
let baseMapLayer
//中文标记
let annotateMapLayer

let vectorSource
// 矢量数据,
let vectorLayer
//矢量资源�?
//气泡
let popup

const popupType = ref('UNIQUE')

// 聚合点列�?
const cilikFeatureList = ref([])
// 聚合气泡分页参数
const clusterPageNum = ref(1)
const clusterPageSize = ref(5)

// 聚合气泡分页后的列表
const paginatedClusterList = computed(() => {
  const start = (clusterPageNum.value - 1) * clusterPageSize.value
  const end = start + clusterPageSize.value
  return cilikFeatureList.value.slice(start, end)
})

// 气泡窗项目信�?
const popupProjectInfo = ref({
  projectId: -1,
  projectType: "",
  projectCoordinates: "",
  projectName: "",
  projectCode: "",
  projectLocation: "",
})

const styleCache = {};

const popupShow = ref(false)

const queryProject = ref({
  projectType: '',
  projectStage: '',
  coProjectQuery: false,
  pageNum: 1,
  pageSize: 99999,
})
const totalNum = ref(0)

const projectStageArr = ref([])
const projectTypeArr = ref([])

const projectList = ref([])

// 搜索相关
const searchKeyword = ref('')
const searchResultList = ref([])

onMounted(() => {
  setTimeout(() => {
    initMap()
  })
})

// 初始化地�?
function initMap() {
  view = new View({
    projection: "EPSG:4326", //使用这个坐标�?
    center: [114.280485, 30.280073],
    zoom: 5,
    maxZoom: 18,
    minZoom: 1,
    //1.设置缩放级别为整�?
    constrainResolution: true,
    //2.关闭无级缩放地图
    smoothResolutionConstraint: false,
  })
  map = new Map({
    target: 'project_map',
    view: view
  })

  //tdtxyz
  let url = 'http://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}'
  url = `${url}&T=vec_c&tk=26d2e97bdbaa68c5a47117f95eff0d98`
  const source = new XYZ({
    url: url,
    projection: 'EPSG:4326'
  })
  baseMapLayer = new TileLayer({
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
  map.addLayer(baseMapLayer)
  map.addLayer(annotateMapLayer)

  //
  vectorSource = new VectorSource();
  let cluster = new Cluster({
    source: vectorSource,
    distance: 100
  })

  //创建矢量图层
  vectorLayer = new VectorLayer({
    source: cluster,
    style: function (feature, resolution) {
      let size = feature.get('features').length;
      if (size == 1) {
        return new Style({
          image: new Icon({
            src: icon
          })
        })
      }
      else {
        return new Style({
          image: new CircleStyle({
            radius: 20,
            stroke: new Stroke({
              color: 'white'
            }),
            fill: new Fill({
              color: '#fd6c40'
            })
          }),
          text: new Text({
            text: size.toString(),
            fill: new Fill({
              color: 'white'
            })
          })
        })
      }
    }
  });

  // 矢量图层
  map.addLayer(vectorLayer)

  // map添加事件
  //移入元素时触发事�?
  map.on('pointermove', (evt) => {
    map.getTargetElement().style.cursor = map.hasFeatureAtPixel(evt.pixel)
        ? 'pointer'
        : '';
  });

  // 气泡弹窗
  const container = document.getElementById('popup');
  const content = document.getElementById('popup-content');
  popup = new Overlay({
    element: container,
    positioning: 'bottom-center',
    stopEvent: true,  // 改为 true，阻止事件穿透到地图
  });
  map.addOverlay(popup);

  // 绑定点击事件
  // 点击地图事件  返回数据点击处所包含�?要素
  map.on('click', (evt) => {
    const feature = map.forEachFeatureAtPixel(evt.pixel, function (feature) {
      return feature;
    });
    if (feature) {
      const features = feature.getProperties("values").features;
      if (features.length == 1) {
        popupType.value = "UNIQUE";
        const coordinate = evt.coordinate;
        popup.setPosition(coordinate);
        popupShow.value = true;
        popupProjectInfo.value = (projectList.value.find(function (item, index, arr) {
          return item['id'] == features[0].getId();
        }));
      } else {
        popupType.value = "MULTIPLE";
        const coordinate = evt.coordinate;
        popup.setPosition(coordinate);
        popupShow.value = true;

        cilikFeatureList.value = features;
        // 重置分页到第一�?
        clusterPageNum.value = 1;

      }
    } else {
      popup.setPosition(undefined);
      popupShow.value = false;
    }
  });

  list()

}

/**
 * 查询项目
 */
function list(){
  queryProject.value.projectStage = projectStageArr.value.join(',')
  queryProject.value.projectType = projectTypeArr.value.join(',')
  listProject(queryProject.value).then(res => {
    console.log('返回',res)
    if(res.code == 200){
      projectList.value = res.rows
      totalNum.value = res.total

      vectorSource.clear()

      projectList.value.forEach(element => {
        setPoint(element);
      });

    }

  })
}

function setPoint(projecInfo) {
  console.log('----地图项目信息----',projecInfo)
  let point = wellknown(projecInfo.projectCoordinates).coordinates
  console.log('point',point);
  let coordinates = [Number(point[0]), Number(point[1])];
  let feature = new Feature(new Point(coordinates));
  feature.setId(projecInfo.id)
  feature.setProperties({ projectImageUrl: projecInfo.projectImageUrl})
  feature.setProperties({ projectName: projecInfo.projectName})
  vectorSource.addFeature(feature);
}

/**
 * 聚合气泡分页处理
 */
function handleClusterPageChange(page) {
  clusterPageNum.value = page
  // paginatedClusterList 会自动更�?
}

/**
 * 进入项目
 * @param row
 */
function enterProject(project){

  // console.log('进入项目',row)
  projectStore.id = project.id
  projectStore.setProjectInfo(project)
  console.log('-------进入项目信息-------',projectStore.projectInfo)
  jumpToProjectInfo()
}
function jumpToProjectInfo() {
  router.push('/project')
}

/**
 * 项目搜索处理
 */
function handleSearch() {
  if (!searchKeyword.value || searchKeyword.value.trim() === '') {
    searchResultList.value = []
    return
  }
  
  // 本地模糊检�?
  const keyword = searchKeyword.value.trim().toLowerCase()
  searchResultList.value = projectList.value.filter(project => {
    return project.projectName && project.projectName.toLowerCase().includes(keyword)
  })
}

/**
 * 清空搜索
 */
function handleSearchClear() {
  searchKeyword.value = ''
  searchResultList.value = []
}

/**
 * 点击搜索结果�?
 */
function handleSearchResultClick(project) {
  // 关闭搜索结果
  handleSearchClear()
  
  // 飞向项目位置并显示气�?
  flyToByList(project)
}


function flyToByList(projectInfo){
  let point = wellknown(projectInfo.projectCoordinates).coordinates
  flyTo(Number(point[0]),Number(point[1]))
  popupType.value = "UNIQUE";

  popup.setPosition([Number(point[0]),Number(point[1])]);

  popupShow.value = true;
  popupProjectInfo.value = projectInfo
}


//巡航到项目项�?
function flyToByMap(value){
  console.log("value",value)
  flyTo(value.values_.geometry.extent_[0],value.values_.geometry.extent_[1])
  popupType.value = "UNIQUE";

  popup.setPosition([value.values_.geometry.extent_[0],value.values_.geometry.extent_[1]]);

  popupShow.value = true;
  popupProjectInfo.value = (projectList.value.find(function (item, index, arr) {
    return item['id'] == value.getId();
  }))
  console.log("项目信息",popupProjectInfo.value)

}

// 飞向中心点x
function flyTo(x,y){
  console.log("x",x,"y",y)
  map.getView().animate({ // 只设置需要的属性即�?
    center: [x,y], // 中心�?
    zoom: 15, // 缩放级别
    rotation: undefined, // 缩放完成view视图旋转弧度
    duration:2000 // 缩放持续时间，默认不需要设�?
  })

}

</script>

<style scoped lang="scss">
.el-checkbox-group {
  text-align: left;
}
.el-checkbox {
  margin-top: 12px;
  color: #353535;
  margin-right: 25px;
}
.el-checkbox__input.is-checked + .el-checkbox__label {
  color: #353535;
}
.el-checkbox__input.is-checked .el-checkbox__inner,
.el-checkbox__input.is-indeterminate .el-checkbox__inner {
  background-color: #fd6c40;
  border-color: #fd6c40;
}
</style>

<style scoped>
p:hover {
  cursor: pointer;
  color: #fd6c40;
}
.itemimage {
  display: flex;
  justify-content: center;
  align-items: center;
  text-align: left;
  flex: 2;
}
.itemPjName {
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  flex: 6;
}
.listItem {
  margin-bottom: 15px;
  margin-left: 23px;
  margin-right: 25px;
  font-size: 14px;
  font-weight: 800;
  color: #000000;
  line-height: 16px;
  display: flex;
  height: 100px;
  border-bottom: 1px solid rgb(255, 255, 255)
}
.mapPjList {
  overflow-y: auto;
  flex: 1;
  margin-top: 16px;
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
  /* 隐藏滚动�?- Webkit 浏览器（Chrome、Safari�?*/
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE �?Edge */
}
.mapPjList::-webkit-scrollbar {
  display: none; /* Webkit 浏览�?*/
}
.poccesHandler :deep(.el-checkbox) {
  margin-right: 12px;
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
  content: "�?;
}
.popup-pagination {
  margin-top: 10px;
  margin-bottom: 5px;
  display: flex;
  justify-content: center;
  width: 100%;
}
.popup-pagination :deep(.el-pagination) {
  justify-content: center;
}
.popup-pagination :deep(.el-pagination.is-background .btn-next),
.popup-pagination :deep(.el-pagination.is-background .btn-prev),
.popup-pagination :deep(.el-pagination.is-background .el-pager li) {
  min-width: 24px;
  height: 24px;
  line-height: 24px;
  margin: 0 2px;
  font-size: 12px;
}
.projectNameTtile {
  text-align: center;
}
.projectNameTtile:hover {
  cursor: pointer;
  color: var(--el-color-primary);
}
.projectCard {
  height: 200px;
  width: 100%;
}
.handler {
  margin-left: 20px;
  margin-top: 5px;
}
.boreTable >>> .el-table__body tr {
  line-height: 12px;
  font-size: 12px;
  height: 26px;
}
.boreTable >>> .el-table__body td {
  line-height: 12px;
  font-size: 12px;
  height: 30px;
}
.boreTable >>> .el-table__header th {
  margin: 0px;
  padding: 0px;
  height: 20px;
}

.boreTable >>> .el-table__header tr {
  margin: 0px;
  padding: 0px;
  height: 20px;
}

.boreTable >>> .el-table--mini .el-table__cell {
  padding: 0px;
  margin: 0px;
  height: 20px;
}



.listSelct >>> .el-input__inner {
  width: 80px;
  padding: 0px;
  padding-left: 3px;
  border: 0px solid rgb(220, 223, 230);
  margin-top: 5px;
}

.listSelct >>> .el-input__suffix {
  right: 15px;
  -webkit-transition: all 0.3s;
  transition: all 0.3s;
}
.bore-list-tiltle {
  padding-top: 21px;
  padding-left: 21px;
  text-align: left;
  font-size: 20px;

  font-weight: bold;
}
.boreTable {
  margin-top: 24px;
  width: 335px;
  /* height: 56%; 移除固定高度，通过 flexbox 自动计算 */
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  background: rgba(0, 42, 255, 0.142);
  border-radius: 20px 20px 0px 19px;
  opacity: 1;
}
.searchProjectBg {
  backdrop-filter: blur(30px);
  /* filter: blur(3px); */
  position: absolute;
  border-radius: 20px 0px 0px 20px;
  background: rgba(255, 255, 255, 0.2);
  z-index: 998;
  right: 10px;
  /*top: 50px;*/
  width: 338px;
  /*height: 832px;*/
  height: 100%;
}
.searchProject {
  /* background: rgba(201, 223, 249, 0.489); */
  border-radius: 20px 0px 20px 20px;
  position: absolute;
  z-index: 999;
  right: 10px;
  /*top: 50px;*/
  width: 338px;
  height: 100%;
  /* border: 1px solid #ffffff; */
  /* height: 80%; */
  /* min-height: 600px; */
  /* background-color: #ededed; */
  display: flex;
  flex-direction: column;
}
.project-filter-section {
  flex-shrink: 0;
}
/* 项目搜索容器 */
.project-search-container {
  position: absolute;
  top: 20px;
  left: 50%;
  transform: translateX(-90%);
  z-index: 1000;
  width: 400px;
  max-width: 90%;
}
.search-box {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
.search-box :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
/* 搜索结果列表 */
.search-result-list {
  margin-top: 10px;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  max-height: 400px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #e0e0e0;
  font-weight: 600;
  font-size: 14px;
  color: #333;
  background: #f8f9fa;
  border-radius: 12px 12px 0 0;
}
.close-icon {
  cursor: pointer;
  font-size: 16px;
  color: #666;
  transition: color 0.3s;
}
.close-icon:hover {
  color: #409eff;
}
.result-items {
  overflow-y: auto;
  max-height: 340px;
  /* 隐藏滚动�?*/
  scrollbar-width: thin;
  scrollbar-color: rgba(0, 0, 0, 0.2) transparent;
}
.result-items::-webkit-scrollbar {
  width: 6px;
}
.result-items::-webkit-scrollbar-track {
  background: transparent;
}
.result-items::-webkit-scrollbar-thumb {
  background-color: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}
.result-items::-webkit-scrollbar-thumb:hover {
  background-color: rgba(0, 0, 0, 0.3);
}
.result-item {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
}
.result-item:last-child {
  border-bottom: none;
}
.result-item:hover {
  background-color: #f5f7fa;
}
.result-item-main {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.result-item-name {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 500;
  color: #333;
}
.result-item-name .el-icon {
  color: #409eff;
  font-size: 16px;
}
.result-item-info {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: #666;
}
.result-item-location {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
/* 无结果提�?*/
.search-no-result {
  margin-top: 10px;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  padding: 20px;
}
.project_map {
  padding: 0;
  margin: 0;
  width: 100%;
  height: 100%;
}
.projectMap {
  /* margin-top: 10px; */
  width: 100%;
  height: 100%;
  min-width: 1280px;
  overflow: auto;
  border-radius: 20px 20px 20px 20px;
  background: #f5f7fa;
}
</style>

