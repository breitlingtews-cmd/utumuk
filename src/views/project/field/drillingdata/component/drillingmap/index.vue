<template>
  <div class="projectMap">
    <!-- 气泡弹窗 -->
    <div id="popup" class="ol-popup" v-show="popupShow">
      <a href="#" id="popup-closer" class="ol-popup-closer"> </a>
      <div id="popup-content"></div>
    </div>
    <!--    设计对比-->
    <div class="design-compare">
      <span>钻孔测量</span>
      <el-switch
          v-model="showMeasure"
          style="--el-switch-on-color: #fd6c40;"
          size="small"
      />
    </div>

    <div class="compBoreInfoDiglog">


    </div>
    <div class="project_map" id="project_map" ref="container"></div>
    <!-- 底图切换卡片 -->
    <div class="basemap-switcher"
         @mouseenter="basemapExpanded = true"
         @mouseleave="basemapExpanded = false">
      <div
        v-for="bm in basemapOptions" :key="bm.value"
        class="basemap-card"
        :class="{
          active: bm.value === mapType,
          collapsed: !basemapExpanded && bm.value !== mapType,
        }"
        :title="bm.label"
        @click="mapType = bm.value"
      >
        <img :src="basemapThumbUrl(bm.value)" :alt="bm.label" class="basemap-thumb" />
        <span class="basemap-label">{{ bm.label }}</span>
      </div>
    </div>
  </div>
</template>
<script setup>

//地图容器
import {Map, View} from "ol";
import XYZ from "ol/source/XYZ";
import TileLayer from "ol/layer/Tile";
import VectorSource from "ol/source/Vector";
import Cluster from "ol/source/Cluster";
import {Vector as VectorLayer} from "ol/layer";
import {Circle as CircleStyle, Icon, Style} from "ol/style";
import Stroke from "ol/style/Stroke";
import Feature from "ol/Feature";
import Fill from "ol/style/Fill";
import Text from "ol/style/Text";
import Overlay from "ol/Overlay";
import Point from "ol/geom/Point";
import Select from "ol/interaction/Select";
import {altKeyOnly, click} from 'ol/events/condition';
import Draw, {
  createBox,
  createRegularPolygon,
} from 'ol/interaction/Draw';
import {Circle, Geometry} from "ol/geom";
import Polygon from 'ol/geom/Polygon';
import LineString from 'ol/geom/LineString';

const {proxy} = getCurrentInstance()
import wellknown from 'wellknown';

import iconZH_hover from '@/assets/gisIco/gis_zh_hover.png'
import iconZK_Design from '@/assets/images/icon.png'
import iconZK_Measure from '@/assets/images/icon_hover.png'
import iconZH from '@/assets/gisIco/gis_zh.png'
import useProjectStore from "@/store/modules/project";
import {
  QueryBoreByCircle,
  QueryBoreByPolygon,
  DrawLineBuffer,
  GenerateMileage,
  ReadKml
} from "@/api/home/businessmap/drillingmap";
import {getBoreHoleListWithGeom, getZkMeasureListWithGeom} from "@/api/project/drillingdata.js";
import {defineProps} from "vue";
import {ElMessage} from "element-plus";

import useSettingsStore from '@/store/modules/settings'
const settingsStore = useSettingsStore()


const projectStore = useProjectStore()
const showMeasure = ref(false)

const drawTarget = ref(false);
//地图容器
let map

let view
//矢量地图
let baseMapLayer
//中文标记
let annotateMapLayer


// 绘画元素交互类
let drawColletion
// 绘画图展示图层
let drawLayer
//绘制的矢量资源类
let drawVectorSource
//气泡
let popup
//  气泡窗是否显示
const popupShow = ref(false);

const kmlDialogVisible = ref(false)

//KML文件
const fileList = ref([])
const uploadKmlBtn = ref(false)

const fileItem = ref(null)

//缓冲区资源
let bufferSource;
//缓冲区图层
let bufferLayer;


// 桩号图层
let mileageSource
let mileageLayer


// kml 图层
let kmlSource
let kmlLayer

//钻孔，开孔后钻孔 图层
let drillHoleSource;
let drillHoleLayer;


//钻孔，设计钻孔 图层
let drillDesignSource;
let drillDesignLayer

let lineString

let mileagePoint

let drillHolePointList = []
let zkMeasurePointList = []

const lineRange = ref(10)
const mileageBufferDistance = ref(100);
const mileage = ref(100);

const props = defineProps({
  boreholeId: String,
  extraAttr: Object
})
const emit = defineEmits(['click_borehole'])

// 添加地图类型控制变量
const mapType = ref('vector') // 'vector', 'image', 'terrain'
const basemapExpanded = ref(false)
const basemapOptions = [
  { value: 'vector', label: '矢量' },
  { value: 'image', label: '影像' },
  { value: 'terrain', label: '地形' },
]

function basemapThumbUrl(type) {
  const mapT = {
    'vector': 'vec',
    'image': 'img',
    'terrain': 'ter'
  }
  return `https://t0.tianditu.gov.cn/DataServer?T=${mapT[type]}_w&x=6&y=3&l=3&tk=26d2e97bdbaa68c5a47117f95eff0d98`
}

onMounted(() => {
  setTimeout(() => {
    initMap()
  })
  watchEffect(() => {
    if (props.boreholeId && props.extraAttr) {
      // 飞到中心点 先判断是否有设计坐标 再判断是否有测量坐标
      const designPoint = drillHolePointList.find(item => item.id === props.boreholeId);
      const measurePoint = zkMeasurePointList.find(item => item.boreholeId === props.boreholeId);

      if (designPoint && designPoint.geom) {
        let coordinates = wellknown(designPoint.geom).coordinates
        console.log('coordinates', coordinates)
        flyTo(coordinates[0], coordinates[1])
      } else if (measurePoint && measurePoint.geom) {
        console.log('measurePoint', measurePoint)
        showMeasure.value = true
        let coordinates = wellknown(measurePoint.geom).coordinates
        console.log('coordinates', coordinates)
        flyTo(coordinates[0], coordinates[1])
      } else {
        ElMessage.warning('该钻孔没有坐标信息')
      }
    }
  })
})

// 监听showMeasure的变化
watch(showMeasure, (newValue, oldValue) => {
  if (newValue) {
    addMeasureFeatures();  // 当showMeasure为true时，添加特征
  } else {
    removeAllMeasureTypeFeatures();  // 当showMeasure为false时，移除特征
  }
});

// 初始化地图
function initMap() {
  view = new View({
    projection: "EPSG:3857", //使用这个坐标系
    center: [11891522.70151938, 4188905.113274649],
    zoom: 5,
    maxZoom: 24,
    minZoom: 1,
  })
  map = new Map({
    target: 'project_map',
    view: view,
    controls: [],
  })

  //tdtxyz
  let url = 'https://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}'
  url = `${url}&T=vec_w&tk=26d2e97bdbaa68c5a47117f95eff0d98`
  const source = new XYZ({
    url: url,
    projection: "EPSG:3857",
  })
  baseMapLayer = new TileLayer({
    source: source
  })

  let url2 = "https://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}";
  url2 = `${url2}&T=cva_w&tk=26d2e97bdbaa68c5a47117f95eff0d98`;
  const sourceCVA = new XYZ({
    url: url2,
    projection: "EPSG:3857",
  })

  annotateMapLayer = new TileLayer({
    source: sourceCVA
  })
  map.addLayer(baseMapLayer)
  map.addLayer(annotateMapLayer)

  //  绘画图层
  drawVectorSource = new VectorSource();
  drawLayer = new VectorLayer({
    source: drawVectorSource,
    style: new Style({
      stroke: new Stroke({
        color: '#fd6c40',
        lineCap: 'round',       // 设置线的两端为圆头
        width: 1
      }),

      fill: new Fill({
        color: '#ffffff81'
      })
    })
  })
  map.addLayer(drawLayer)


  // 缓冲区图层
  bufferSource = new VectorSource();
  bufferLayer = new VectorLayer({
    source: bufferSource,
    style: new Style({
      stroke: new Stroke({
        color: 'red',
        lineCap: 'round',       // 设置线的两端为圆头
        width: 2
      }),

      fill: new Fill({
        color: '#ff000010'
      })
    })

  })
  map.addLayer(bufferLayer)


  // kml图层
  kmlSource = new VectorSource();
  kmlLayer = new VectorLayer({
    source: kmlSource,
    style: new Style({
      stroke: new Stroke({
        color: 'red',
        lineCap: 'round',       // 设置线的两端为圆头
        width: 2
      }),

      fill: new Fill({
        color: '#ffffff81'
      })
    })
  })
  map.addLayer(kmlLayer)


  //设置点击效果
  const selectClick = new Select({
    layers: [kmlLayer],
    condition: click,
    style: new Style({
      stroke: new Stroke({
        color: '#fff700',
        lineCap: 'round',       // 设置线的两端为圆头
        width: 4
      }),
      fill: new Fill({
        color: '#ffffff81'
      })
    })
  });
  map.addInteraction(selectClick);
  selectClick.on("select", (e) => {
    if (e.selected[0]) {
      lineString = e.selected[0].getGeometry()
    } else {
      lineString = null;
    }
  });


  // 桩号图层
  mileageSource = new VectorSource();
  mileageLayer = new VectorLayer({
    source: mileageSource,
  })
  map.addLayer(mileageLayer)
  //设置点击效果
  const selectClickBymileage = new Select({
    layers: [mileageLayer],
    condition: click,
    style: MileageStyle,

  });
  map.addInteraction(selectClickBymileage);
  selectClickBymileage.on("select", cickMileage);


  //移入元素时触发事件 变手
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
    stopEvent: false,
  });
  map.addOverlay(popup);
  // 点击地图事件  返回数据点击处所包含的 要素
  map.on('click', (evt) => {
    const feature = map.forEachFeatureAtPixel(evt.pixel, function (feature) {
      return feature;

    });
    if (feature) {
      // feature
      if (feature.values_) {
        console.log('地图点击事件-钻孔', feature)
        if (feature.values_.id) {
          emit('click_borehole', feature.values_.id)
        }

      }
    } else {
      popup.setPosition(undefined);
    }
  });

  // 钻孔 图层
  drillHoleSource = new VectorSource();
  console.log('drillHoleSource', drillHoleSource)
  drillHoleLayer = new VectorLayer({
    source: drillHoleSource
  })

  map.addLayer(drillHoleLayer)

  // 去掉了点击时的样式

  // const selectClickBydrillHole = new Select({
  //   layers: [drillHoleLayer],
  //   condition: click,
  //   style: drillHoleStyle,
  //
  // });
  // selectClickBydrillHole.on("select", cickDrillHole);
  // map.addInteraction(selectClickBydrillHole);


  // 设计 钻孔图层
  drillDesignSource = new VectorSource();
  drillDesignLayer = new VectorLayer({
    source: drillDesignSource
  })
  map.addLayer(drillDesignLayer)


  // 查询所有钻孔,画出钻孔
  getBoreHoleListWithGeom(projectStore.id).then((res) => {
    console.log('初始钻孔列表', res)
    if (res.code === 200) {
      drillHolePointList = res.data
      mergeDrillHoleList(res.data)
    }
  })

  // 查询所有钻孔测量,画出钻孔
  getZkMeasureListWithGeom(projectStore.id).then((res) => {
    console.log('初始钻孔测量列表', res)
    if (res.code === 200) {
      zkMeasurePointList = res.data
    }
  })

  // 先添加底图和注记图层
  let vecUrl = 'https://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}&tk=26d2e97bdbaa68c5a47117f95eff0d98&T=vec_w'
  const vecSource = new XYZ({
    url: vecUrl,
    projection: "EPSG:3857",
  })
  baseMapLayer = new TileLayer({
    source: vecSource,
    visible: mapType.value === 'vector',
    zIndex: 0  // 设置最低层级
  })

  let imgUrl = 'https://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}&tk=26d2e97bdbaa68c5a47117f95eff0d98&T=img_w'
  const imgSource = new XYZ({
    url: imgUrl,
    projection: "EPSG:3857",
  })
  const imgLayer = new TileLayer({
    source: imgSource,
    visible: mapType.value === 'image',
    zIndex: 0  // 设置最低层级
  })

  let vecAnnoUrl = "https://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}&tk=26d2e97bdbaa68c5a47117f95eff0d98&T=cva_w"
  const vecAnnoSource = new XYZ({
    url: vecAnnoUrl,
    projection: "EPSG:3857",
  })
  annotateMapLayer = new TileLayer({
    source: vecAnnoSource,
    visible: mapType.value === 'vector',
    zIndex: 1  // 注记层级高于底图
  })

  let imgAnnoUrl = "https://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}&tk=26d2e97bdbaa68c5a47117f95eff0d98&T=cia_w"
  const imgAnnoSource = new XYZ({
    url: imgAnnoUrl,
    projection: "EPSG:3857",
  })
  const imgAnnoLayer = new TileLayer({
    source: imgAnnoSource,
    visible: mapType.value === 'image',
    zIndex: 1  // 注记层级高于底图
  })

  let terUrl = 'https://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}&tk=26d2e97bdbaa68c5a47117f95eff0d98&T=ter_w'
  const terSource = new XYZ({
    url: terUrl,
    projection: "EPSG:3857",
  })
  const terLayer = new TileLayer({
    source: terSource,
    visible: mapType.value === 'terrain',
    zIndex: 0
  })

  let terAnnoUrl = "https://t{0-5}.tianditu.gov.cn/DataServer?x={x}&y={y}&l={z}&tk=26d2e97bdbaa68c5a47117f95eff0d98&T=cta_w"
  const terAnnoSource = new XYZ({
    url: terAnnoUrl,
    projection: "EPSG:3857",
  })
  const terAnnoLayer = new TileLayer({
    source: terAnnoSource,
    visible: mapType.value === 'terrain',
    zIndex: 1
  })

  // 添加所有图层时调整顺序
  map.addLayer(terLayer)
  map.addLayer(imgLayer)
  map.addLayer(baseMapLayer)
  map.addLayer(terAnnoLayer)
  map.addLayer(imgAnnoLayer)
  map.addLayer(annotateMapLayer)

  // 其他矢量图层设置更高的 zIndex
  drawLayer.setZIndex(10);
  bufferLayer.setZIndex(11);
  kmlLayer.setZIndex(12);
  mileageLayer.setZIndex(13);
  drillHoleLayer.setZIndex(14);  // 钻孔图层放在最上层
  drillDesignLayer.setZIndex(15);

  // 监听地图类型切换
  watch(mapType, (newVal) => {
    baseMapLayer.setVisible(newVal === 'vector')
    annotateMapLayer.setVisible(newVal === 'vector')
    imgLayer.setVisible(newVal === 'image')
    imgAnnoLayer.setVisible(newVal === 'image')
    terLayer.setVisible(newVal === 'terrain')
    terAnnoLayer.setVisible(newVal === 'terrain')
  })

}

// 飞向中心点x
function flyTo(x, y) {
  console.log("x", x, "y", y)
  map.getView().animate({ // 只设置需要的属性即可
    center: [x, y], // 中心点
    zoom: 15, // 缩放级别
    rotation: undefined, // 缩放完成view视图旋转弧度
    duration: 2000 // 缩放持续时间，默认不需要设置
  })

}

// 点击桩号触发事件
function cickMileage(e) {

  // let coordinate = e.mapBrowserEvent.coordinate; //获取选择的坐标
  // let properties = e.selected[0].getProperties(); //获取当前要素的所有属性
  // console.log(e.selected[0].style)
  if (e.selected[0]) {
    mileagePoint = e.selected[0].getGeometry()
  } else {
    mileagePoint = null;
  }

}

// 点击钻孔触发事件
function cickDrillHole(e) {
  if (e.selected[0]) {
    console.log(e.selected[0])

    // axios.get("/survey_system/getBoreCoordinate", {
    //   params: {
    //     boreId: e.selected[0].values_.belongDesginId
    //   }
    // }).then((res) => {
    //
    //   this.currentBore = res.data.data.zkMeasure;
    //   this.dialogFormVisible = true;
    //
    //
    // }).catch((err) => {
    //
    // })
  }
}


// 桩号点击样式
function MileageStyle(feature) {

  return [new Style({
    image: new Icon({
      src: iconZH_hover,
      scale: map.getView().getZoom() / 16
    }),
    text: new Text({
      //对齐方式
      textAlign: 'center',
      //文本基线
      textBaseline: 'middle',
      //字体样式
      font: 'normal 10px 微软雅黑',
      //文本内容
      text: "K" + feature.values_.id + "-000",
      //填充样式
      fill: new Fill({
        color: '#aa3300'
      }),
      offsetY: 25 * map.getView().getZoom() / 8,
      //笔触
      stroke: new Stroke({
        color: '#ffcc33',
        width: 2
      }),
      scale: map.getView().getZoom() / 8
    })

  })];
}


// 钻孔设计样式
function drillHoleStyle(feature) {
  return [new Style({
    image: new Icon({
      src: iconZK_Design,
      scale: map.getView().getZoom() / 14
    }),
    text: new Text({
      //对齐方式
      textAlign: 'center',
      //文本基线
      textBaseline: 'middle',
      //字体样式
      font: 'normal 7px 微软雅黑',
      //文本内容
      text: feature.values_.boreholeCode,
      //填充样式
      fill: new Fill({
        color: settingsStore.theme
      }),
      offsetY: 20 * map.getView().getZoom() / 7,
      //笔触
      stroke: new Stroke({
        color: '#ffcc33',
        width: 2
      }),
      scale: map.getView().getZoom() / 7
    })

  })
  ];
}

// 钻孔测量样式
function drillHoleMeasureStyle(feature) {
  return [new Style({
    image: new Icon({
      src: iconZK_Measure,
      scale: map.getView().getZoom() / 14
    }),
    text: new Text({
      //对齐方式
      textAlign: 'center',
      //文本基线
      textBaseline: 'middle',
      //字体样式
      font: 'normal 10px 微软雅黑',
      //文本内容
      text: feature.values_.boreholeCode,
      //填充样式
      fill: new Fill({
        color: '#aa3300'
      }),
      offsetY: 20 * map.getView().getZoom() / 7,
      //笔触
      stroke: new Stroke({
        color: '#ffcc33',
        width: 2
      }),
      scale: map.getView().getZoom() / 7
    })

  })
  ];
}

// 画图
function draw(type) {
  console.log('绘制中')
  if (type == 'LineString') {
    proxy.$message.info("绘制多段线,双击结束!")
  }
  map.removeInteraction(drawColletion);
  drawVectorSource.clear();
  let geometryFunction;
  if (type == "Box") {
    geometryFunction = createBox();
    drawColletion = new Draw({
      source: drawVectorSource,
      geometryFunction: geometryFunction,
      type: "Circle",
    });
  } else {
    drawColletion = new Draw({
      source: drawVectorSource,
      type: type,
    });
  }

  //   map.addInteraction(draw);

  map.addInteraction(drawColletion);

  //  绘制完成时触发事件
  drawColletion.addEventListener('drawend', e => {
    console.log('绘制完成')
    map.removeInteraction(drawColletion);
    let geGeometry = e.feature.getGeometry()
    console.log(e.feature.getGeometry() instanceof Circle)
    // 圆查询
    if (geGeometry instanceof Circle) {
      console.log('圆形区域查询')
      let radius = geGeometry.getRadius();
      QueryBoreByCircle({
        projectId: projectStore.id,
        point: JSON.stringify(geGeometry.getCenter()),
        radius: radius
      }).then((res) => {
        console.log('圆形生成数据', res)
        if (res.code == 200) {
          drillHolePointList = res.pointList
          mergeDrillHoleList(res.pointList)
        }
      })
      // 多边形查询
    } else if (geGeometry instanceof Polygon) {
      console.log('多边形区域查询')

      QueryBoreByPolygon({
        projectId: projectStore.id,
        polygon: geGeometry['flatCoordinates'],
      }).then((res) => {
        console.log('多边形生成数据', res)
        if (res.code == 200) {
          mergeDrillHoleList(res.pointList)
        }
      })
    } else if (geGeometry instanceof LineString) {
      console.log('绘制线段完成')
      proxy.$message.info("绘制多段线,双击结束!")
      lineString = geGeometry;
      console.log(geGeometry);
      console.log(drawVectorSource)
    }
  })
}

// 清除绘制
function clearDraw(type) {

  switch (type) {
    case "draw":
      map.removeInteraction(drawColletion);
      drawVectorSource.clear();
      break;
    case "kml":
      map.removeInteraction(drawColletion);
      kmlSource.clear();
      drawVectorSource.clear();
      break;
    case "buffer":
      bufferSource.clear();
      break;
    case "mileage":
      mileageSource.clear();
      break;
    default:
      break;
  }
}

// 绘制缓冲区
function drawLineBuffer() {
  console.log('绘制缓冲区')
  if (!lineString) {
    proxy.$message.error("未选择线元素")
    return;
  }

  DrawLineBuffer({
    lineString: lineString['flatCoordinates'],
    lineRange: lineRange.value
  }).then((res) => {
    if (res.code == 200) {
      let polygonArrary = res.lineBuffer;

      let pointArry = []
      for (let index = 0; index < polygonArrary.length; index++) {
        let point = [+polygonArrary[index].y, +polygonArrary[index].x]
        pointArry.push(point)
      }
      let polygon = [pointArry]
      var feature = new Feature({
        geometry: new Polygon(polygon),
        id: "polygonbuffer"
      });
      QueryBoreByPolygon({
        projectId: projectStore.id,
        polygon: new Polygon(polygon)['flatCoordinates'],
      }).then((res) => {
        console.log('多边形生成数据', res)
        if (res.code == 200) {
          mergeDrillHoleList(res.pointList)
        }
      })
      bufferSource.addFeature(feature)
    }
  })
}


// 生成桩
function generateMileage() {
  console.log(map.getView().getCenter())
  if (!lineString) {
    proxy.$message.error("未选择线元素")
    return;
  }

  GenerateMileage({
    lineString: lineString['flatCoordinates'],
    mileage: mileage.value
  }).then((res) => {
    let mileagePoints = res.mileagePoints
    for (let index = 0; index < mileagePoints.length; index++) {
      const mileagePoint = mileagePoints[index];
      const iconFeature = new Feature({
        geometry: new Point([mileagePoint['x'], mileagePoint['y']]),
        id: index,
      });
      iconFeature.setStyle((resolution) => {
        return [new Style({
          image: new Icon({
            src: iconZH,
            scale: map.getView().getZoom() / 16
          }),
          text: new Text({
            //对齐方式
            textAlign: 'center',
            //文本基线
            textBaseline: 'middle',
            //字体样式
            font: 'normal 10px 微软雅黑',
            //文本内容
            text: "K" + index + "-000",
            //填充样式
            fill: new Fill({
              color: '#aa3300'
            }),
            offsetY: 25 * map.getView().getZoom() / 8,
            //笔触
            stroke: new Stroke({
              color: '#ffcc33',
              width: 2
            }),
            scale: map.getView().getZoom() / 8
          })
        })
        ];

      });
      mileageSource.addFeature(iconFeature);
    }


  })
}

// 桩位缓冲区
function mileageBuufer() {
  if (!mileagePoint) {
    proxy.$message.error("未选择桩位")
    return;
  }
  console.log(mileagePoint)
  const circleFeature = new Feature({
    geometry: new Circle(mileagePoint.flatCoordinates, mileageBufferDistance.value),
  });

  bufferSource.addFeature(circleFeature)

  QueryBoreByCircle({
    projectId: projectStore.id,
    point: JSON.stringify(mileagePoint.flatCoordinates),
    radius: mileageBufferDistance.value
  }).then((res) => {
    console.log('圆形生成数据', res)
    if (res.code == 200) {
      drillHolePointList = res.pointList
      mergeDrillHoleList(res.pointList)
    }
  })

}


// 查询钻孔合并去重
function mergeDrillHoleList(resultList) {
  let newJson = drillHolePointList.concat(resultList);

  // let newJson:object[] = []; //盛放去重后数据的新数组
  drillHolePointList = [];
  newJson.forEach(element1 => {
    let flag = true;  //建立标记，判断数据是否重复，true为不重复
    drillHolePointList.forEach(element2 => {
      if (element1['boreholeCode'] == element2['boreholeCode']) { //让json数组对象的内容与新数组的内容作比较，相同的话，改变标记为false
        flag = false;
      }
    });
    if (flag) { //判断是否重复
      drillHolePointList.push(element1); //不重复的放入新数组。  新数组的内容会继续进行上边的循环。
    }
  });
  drillHoleLayerSetPoint()
}


// 查询钻孔测量合并去重
function mergeZkMeasureList(resultList) {
  let newJson = zkMeasurePointList.concat(resultList);

  // let newJson:object[] = []; //盛放去重后数据的新数组
  zkMeasurePointList = [];
  newJson.forEach(element1 => {
    let flag = true;  //建立标记，判断数据是否重复，true为不重复
    zkMeasurePointList.forEach(element2 => {
      if (element1['boreholeCode'] == element2['boreholeCode']) { //让json数组对象的内容与新数组的内容作比较，相同的话，改变标记为false
        flag = false;
      }
    });
    if (flag) { //判断是否重复
      zkMeasurePointList.push(element1); //不重复的放入新数组。  新数组的内容会继续进行上边的循环。
    }
  });
  zkMeasureLayerSetPoint()
}


function drillHoleLayerSetPoint() {
  // console.log('drillHoleSource',drillHoleSource);
  // drillHoleSource.clear();
  for (let index = 0; index < drillHolePointList.length; index++) {
    const dillerHole = drillHolePointList[index];
    if (dillerHole.geom) {
      let coordinates = wellknown(dillerHole.geom).coordinates
      console.log('coordinates', coordinates)
      const iconFeature = new Feature({
        geometry: new Point([coordinates[0], coordinates[1]]),
        id: dillerHole['id'],
        boreholeCode: dillerHole['boreholeCode'],
        type: 'design'
      });
      iconFeature.setStyle(drillHoleStyle);
      drillHoleSource.addFeature(iconFeature);
    }

  }
}

function zkMeasureLayerSetPoint() {

  // drillHoleSource.clear();
  for (let index = 0; index < zkMeasurePointList.length; index++) {
    const zkMeasure = zkMeasurePointList[index];
    if (zkMeasure.geom) {
      let coordinates = wellknown(zkMeasure.geom).coordinates
      console.log('coordinates', coordinates)
      const iconFeature = new Feature({
        geometry: new Point([coordinates[0], coordinates[1]]),
        id: zkMeasure['boreholeId'],
        boreholeCode: zkMeasure['boreholeCode'],
        type: 'measure'
      });
      iconFeature.setStyle(drillHoleMeasureStyle);
      drillHoleSource.addFeature(iconFeature);
    }

  }
}


function addMeasureFeatures() {
  // 查询所有钻孔测量,画出钻孔
  getZkMeasureListWithGeom(projectStore.id).then((res) => {
    console.log('初始钻孔测量列表', res)
    if (res.code === 200) {
      zkMeasurePointList = res.data
      mergeZkMeasureList(res.data)
    }
  })
}

function removeAllMeasureTypeFeatures() {
  // 获取所有特征
  const allFeatures = drillHoleSource.getFeatures();

  // 过滤出类型为 'measure' 的特征
  const measureFeatures = allFeatures.filter(feature => feature.get('type') === 'measure');

  // 从源中移除所有 'measure' 类型的特征
  measureFeatures.forEach(feature => {
    drillHoleSource.removeFeature(feature);
  });

  console.log('所有测量点类型的特征已被移除');
}

// kml文件变化
function handleChange(file, fileList) {
  fileList.value = fileList;
  fileItem.value = file;
}

// 读取kml
function readKml() {
  uploadKmlBtn.value = true;
  let paramFormData = new FormData();
  paramFormData.append("file", fileItem.value['raw']);

  ReadKml(paramFormData).then((res) => {
    console.log('kmlres', res)
    if (res.code == 200) {
      let lineList = res.coordinates
      lineList.forEach(element => {
        let lineFeature = new Feature({
              geometry: new LineString(element),
              id: 'roadLine', // 指定type属性，用于匹配style，以及在feature点击事件中做出不同的操作
            }
        );
        lineFeature.setStyle(new Style({
          stroke: new Stroke({
            width: 2, 		  // 线宽
            color: 'green', // 线的颜色
          })

        }))
        kmlSource.addFeature(lineFeature);
      });
    }
    kmlDialogVisible.value = false;
    uploadKmlBtn.value = false;
  })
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
  content: "✖";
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
  //min-width: 1280px;
  overflow: auto;
  border-radius: 20px 20px 20px 20px;
  background: #f5f7fa;
}

.basicQuery {
  align-items: center;
  justify-content: center;
  display: flex
}

:deep(.kmlDialog) {
  border-radius: 12px;
  min-width: 400px;
  width: 36%;
}

.basemap-switcher {
  position: absolute;
  bottom: 24px;
  right: 20px;
  z-index: 99;
  display: flex;
  flex-direction: row-reverse;
  align-items: center;
  gap: 6px;
  min-width: 64px;
  min-height: 64px;
}

.basemap-card {
  width: 64px;
  height: 64px;
  max-width: 64px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid rgba(255, 255, 255, 0.7);
  background:
    radial-gradient(circle at 30% 20%, rgba(255, 255, 255, 0.18), transparent 44%),
    linear-gradient(135deg, rgba(36, 54, 72, 0.92), rgba(13, 22, 34, 0.9));
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.25);
  flex-shrink: 0;
  opacity: 1;
  margin-left: 0;
  transition: max-width 0.35s cubic-bezier(0.4, 0, 0.2, 1),
              opacity 0.3s ease,
              margin-left 0.35s cubic-bezier(0.4, 0, 0.2, 1),
              border-width 0.35s ease,
              transform 0.2s ease,
              box-shadow 0.2s ease,
              border-color 0.2s ease;
}

.basemap-card.collapsed {
  max-width: 0;
  opacity: 0;
  margin-left: -6px;
  border-width: 0;
  pointer-events: none;
}

.basemap-card.active {
  border-color: #fd6c40;
}

.basemap-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.35);
}

.basemap-thumb {
  position: relative;
  z-index: 1;
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  background: rgba(255, 255, 255, 0.3);
}

.basemap-label {
  position: absolute;
  z-index: 2;
  bottom: 0;
  left: 0;
  right: 0;
  text-align: center;
  font-size: 11px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.65));
  padding: 10px 0 3px;
  line-height: 1;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}
</style>




