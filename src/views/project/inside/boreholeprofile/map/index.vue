<template>
  <div class="projectMap">
    <!-- 气泡弹窗 -->
    <div id="popup" class="ol-popup" v-show="popupShow">
      <a href="#" id="popup-closer" class="ol-popup-closer"> </a>
      <div id="popup-content"></div>
    </div>

    <div class="compBoreInfoDiglog"></div>

    <div class="project_map" id="project_map" ref="container"></div>
  </div>
</template>
<script setup>
//地图容器
import { Map, View } from "ol";
import XYZ from "ol/source/XYZ";
import TileLayer from "ol/layer/Tile";
import VectorSource from "ol/source/Vector";
import Cluster from "ol/source/Cluster";
import { Vector as VectorLayer } from "ol/layer";
import { Circle as CircleStyle, Icon, Style } from "ol/style";
import Stroke from "ol/style/Stroke";
import Feature from "ol/Feature";
import Fill from "ol/style/Fill";
import Text from "ol/style/Text";
import Overlay from "ol/Overlay";
import Point from "ol/geom/Point";
import Select from "ol/interaction/Select";
import { altKeyOnly, click } from "ol/events/condition";
import Draw, { createBox, createRegularPolygon } from "ol/interaction/Draw";
import { Circle, Geometry } from "ol/geom";
import Polygon from "ol/geom/Polygon";
import LineString from "ol/geom/LineString";

import wellknown from "wellknown";

import iconZH_hover from "@/assets/gisIco/gis_zh_hover.png";
import iconZK_Design from "@/assets/images/icon.png";
import iconZK_Measure from "@/assets/images/icon_hover.png";
import iconZH from "@/assets/gisIco/gis_zh.png";
import useProjectStore from "@/store/modules/project";
import { getBoreHoleListWithGeom } from "@/api/project/drillingdata.js";
import { defineProps } from "vue";
import { ElMessage } from "element-plus";

const projectStore = useProjectStore();
const { proxy } = getCurrentInstance();

//地图容器
let map;

let view;
//矢量地图
let baseMapLayer;
//中文标记
let annotateMapLayer;

// 绘画元素交互�?
let drawColletion;
// 绘画图展示图�?
let drawLayer;
//绘制的矢量资源类
let drawVectorSource;

//  气泡窗是否显�?
const popupShow = ref(false);

//钻孔图层
let drillHoleSource;
let drillHoleLayer;

let drillHolePointList = [];

const props = defineProps({
  currentBoreholeId: Array,
  drillHolePointList: Array,
});

const emit = defineEmits(["click_borehole"]);

onMounted(() => {
  setTimeout(() => {
    initMap();
  });
});

// 监视 currentBoreholeId 的变�?
watch(
  () => props.currentBoreholeId,
  (newIds) => {
    console.log("发生变化�?, newIds);
    drawVectorSource.clear();
    if (newIds && newIds.length > 0) {
      // 查找并排序钻�?
      const sortedPoints = newIds
        .map((id) => drillHolePointList.find((dh) => dh.id === id))
        .filter((dh) => dh); // 过滤未找到的�?

      // 创建 LineString
      if (sortedPoints.length > 1) {
        const coordinates = sortedPoints
          .map((dh) => {
            const parsedGeom = wellknown.parse(dh.geom);
            if (parsedGeom && parsedGeom.coordinates) {
              return parsedGeom.coordinates;
            }
            return null;
          })
          .filter((coord) => coord !== null); // 过滤无效或无坐标的结�?
        const lineString = new LineString(coordinates);
        const feature = new Feature(lineString);

        // 设置样式（可根据需要调整）
        feature.setStyle(
          new Style({
            stroke: new Stroke({
              color: "green", // 线颜�?
              width: 3, // 线宽
            }),
          })
        );

        // 清除先前的线要素并添加新的线要素

        drawVectorSource.addFeature(feature);
      }
    }
  }
);

watch(
  () => props.drillHolePointList,
  (val) => {
    mergeDrillHoleList(props.drillHolePointList);
  }
);

// 初始化地�?
function initMap() {
  view = new View({
    projection: "EPSG:3857", //使用这个坐标�?
    center: [11891522.70151938, 4188905.113274649],
    zoom: 5,
    maxZoom: 23,
    minZoom: 1,
  });
  map = new Map({
    target: "project_map",
    view: view,
  });

  //tdtxyz
  let url = "http://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}";
  url = `${url}&T=vec_w&tk=26d2e97bdbaa68c5a47117f95eff0d98`;
  const source = new XYZ({
    url: url,
    projection: "EPSG:3857",
  });
  baseMapLayer = new TileLayer({
    source: source,
  });

  let url2 = "http://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}";
  url2 = `${url2}&T=cva_w&tk=26d2e97bdbaa68c5a47117f95eff0d98`;
  const sourceCVA = new XYZ({
    url: url2,
    projection: "EPSG:3857",
  });

  annotateMapLayer = new TileLayer({
    source: sourceCVA,
  });
  map.addLayer(baseMapLayer);
  map.addLayer(annotateMapLayer);

  //  绘画图层
  drawVectorSource = new VectorSource();
  drawLayer = new VectorLayer({
    source: drawVectorSource,
    style: new Style({
      stroke: new Stroke({
        color: "#fd6c40",
        lineCap: "round", // 设置线的两端为圆�?
        width: 1,
      }),

      fill: new Fill({
        color: "#ffffff81",
      }),
    }),
  });
  map.addLayer(drawLayer);

  // 钻孔 图层
  drillHoleSource = new VectorSource();
  drillHoleLayer = new VectorLayer({
    source: drillHoleSource,
  });

  map.addLayer(drillHoleLayer);

  const selectClickBydrillHole = new Select({
    layers: [drillHoleLayer],
    condition: click,
    style: drillHoleClickStyle,
  });
  selectClickBydrillHole.on("select", cickDrillHole);
  map.addInteraction(selectClickBydrillHole);
  //移入元素时触发事�?变手
  map.on("pointermove", (evt) => {
    map.getTargetElement().style.cursor = map.hasFeatureAtPixel(evt.pixel)
      ? "pointer"
      : "";
  });
}

// 飞向中心点x
function flyTo(x, y) {
  console.log("x", x, "y", y);
  map.getView().animate({
    // 只设置需要的属性即�?
    center: [x, y], // 中心�?
    zoom: 15, // 缩放级别
    rotation: undefined, // 缩放完成view视图旋转弧度
    duration: 2000, // 缩放持续时间，默认不需要设�?
  });
}

// 点击钻孔触发事件
function cickDrillHole(e) {
  if (e.selected[0]) {
    console.log(e.selected[0]);
    let feature = e.selected[0];
    emit("click_borehole", [feature.values_.id]);
  }
}

// 钻孔样式
function drillHoleStyle(feature) {
  return [
    new Style({
      image: new Icon({
        src: iconZK_Design,
        scale: map.getView().getZoom() / 14,
      }),
      text: new Text({
        //对齐方式
        textAlign: "center",
        //文本基线
        textBaseline: "middle",
        //字体样式
        font: "normal 10px 微软雅黑",
        //文本内容
        text: feature.values_.boreholeCode,
        //填充样式
        fill: new Fill({
          color: "#aa3300",
        }),
        offsetY: (20 * map.getView().getZoom()) / 7,
        //笔触
        stroke: new Stroke({
          color: "#ffcc33",
          width: 2,
        }),
        scale: map.getView().getZoom() / 7,
      }),
    }),
  ];
}

function drillHoleClickStyle(feature) {
  return [
    new Style({
      image: new Icon({
        src: iconZK_Measure,
        scale: map.getView().getZoom() / 14,
      }),
      text: new Text({
        //对齐方式
        textAlign: "center",
        //文本基线
        textBaseline: "middle",
        //字体样式
        font: "normal 10px 微软雅黑",
        //文本内容
        text: feature.values_.boreholeCode,
        //填充样式
        fill: new Fill({
          color: "#aa3300",
        }),
        offsetY: (20 * map.getView().getZoom()) / 7,
        //笔触
        stroke: new Stroke({
          color: "#ffcc33",
          width: 2,
        }),
        scale: map.getView().getZoom() / 7,
      }),
    }),
  ];
}

// 查询钻孔合并去重
function mergeDrillHoleList(resultList) {
  let newJson = drillHolePointList.concat(resultList);

  // let newJson:object[] = []; //盛放去重后数据的新数�?
  drillHolePointList = [];
  newJson.forEach((element1) => {
    let flag = true; //建立标记，判断数据是否重复，true为不重复
    drillHolePointList.forEach((element2) => {
      if (element1["boreholeCode"] == element2["boreholeCode"]) {
        //让json数组对象的内容与新数组的内容作比较，相同的话，改变标记为false
        flag = false;
      }
    });
    if (flag) {
      //判断是否重复
      drillHolePointList.push(element1); //不重复的放入新数组�? 新数组的内容会继续进行上边的循环�?
    }
  });
  drillHoleLayerSetPoint();
}

function drillHoleLayerSetPoint() {
  for (let index = 0; index < drillHolePointList.length; index++) {
    const dillerHole = drillHolePointList[index];
    if (dillerHole.geom) {
      let coordinates = wellknown(dillerHole.geom).coordinates;
      console.log("coordinates", coordinates);
      const iconFeature = new Feature({
        geometry: new Point([coordinates[0], coordinates[1]]),
        id: dillerHole["id"],
        boreholeCode: dillerHole["boreholeCode"],
        type: "design",
      });
      iconFeature.setStyle(drillHoleStyle);
      drillHoleSource.addFeature(iconFeature);
    }
  }
}
</script>
<style scoped lang="scss">
.lineBuffer .el-input-number.is-without-controls .el-input__inner {
  padding-left: 3px;
  padding-right: 3px;
}

.lineRange {
  align-items: center;
  justify-content: center;
  margin-top: 10px;
  display: flex;
  flex-direction: row;
}

.lineBuffer button {
  margin-left: 10px;
}

.lineBuffer p {
  margin-top: 10px;
  margin-bottom: 10px;
  text-align: left;
  width: 100%;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: rgba(53, 53, 53, 0.7);
  line-height: 16px;
}

.lineBuffer {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 10px;
  width: auto;
  height: auto;
  display: flex;
  z-index: 9999;
  position: absolute;
  top: 24px;
  right: 36px;
  flex-direction: column;
}

.el-icon-top-right {
  float: right;
}

.el-icon-top-right:hover {
  color: #fd6c40;
}

.lineBuffer .el-icon-search {
  margin-right: 10px;
  margin-left: 10px;
}

.lineBuffer .el-icon-search:hover {
  color: #fd6c40;
}

.lineBuffer .el-icon-d-arrow-right:hover {
  color: #fd6c40;
}

.lineBuffer .el-button--default {
  background: #ffffff00;
  border: 0px;
}

.design-compare {
  font-size: 12px;
  align-items: center;
  justify-content: center;
  display: flex;
  gap: 5px;
  background: white;
  border-radius: 5px;
  position: absolute;
  top: 24px;
  left: 50px;
  z-index: 9;
  width: 100px;
  height: 30px;
}

.mapHander {
  font-size: 12px;
  align-items: center;
  justify-content: center;
  display: flex;
  /* background: #60aaff7d; */
  border-radius: 5px;
  height: 32px;
  /* width: 200px; */
  position: absolute;
  top: 24px;
  right: 32px;
  z-index: 999999;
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
  width: 320px;
}

.ol-popup:after,
.ol-popup:before {
  top: 100%;
  border: solid transparent;
  content: "";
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

.project_map {
  padding: 0;
  margin: 0;
  width: 100%;
  height: 100%;
}

.projectMap {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: auto;
  border-radius: 0px 0px 20px 20px;
  background: #f5f7fa;
}

.basicQuery {
  align-items: center;
  justify-content: center;
  display: flex;
}

:deep(.kmlDialog) {
  border-radius: 12px;
  min-width: 400px;
  width: 36%;
}
</style>
