<template>

  <view class="warp" :direction="direction">
    <!-- <view class="status_bar" /> -->
    <view id="map" class='map' :prop="mapList" :change:prop="leaflet.receiveMsg">

      <view class="plus" @click="controls++" :controls="controls" :change:controls="leaflet.receivecontrols">
      </view>
      <view class="jian" @click="controls--">
      </view>
      <view class="location" @click="locationchange()" :locationonchange="locationonchange"
            :change:locationonchange="leaflet.receivelocation"></view>
      <view class="reflesh" @click="getmapdata()"></view>
      <view :class="beidoucolor()">
        <view class="beidouImg" @click="dialogtwoShow=true">

        </view>
        <view class="beidouStatus">
          {{ beidouStaus }}
        </view>
      </view>

      <!-- <view class="beidouStatus" >{{beidouStaus}}</view> -->
      <view class="addProject" @click="addDrillHole()"></view>
      <view class="search" @click="mapfly()" :flycor="flycor" :change:flycor="leaflet.receiveflycor">请输入搜索</view>
      <view class="layer" @click="layerchange()" :layernowshow="layernowshow"
            :change:layernowshow="leaflet.receivelayernowshow"></view>
      <view class="layerlist" v-if="layerlistShow">
        <view class="listContent">
          <radio-group name="radio" class="radioAll" @change="layerchangeRadio">
            <label>
              <radio value="vector" color="#F23F58" class="radio" :checked="radioTwo"/>
              <text>矢量地图</text>
            </label>
            <label>
              <radio value="satellite" color="#F23F58" class="radio" :checked="!radioTwo"/>
              <text >卫星地图</text>
            </label>
          </radio-group>
        </view>
      </view>
      <view class="layerlisttwo" v-if="locationShow">
        <view class="listContent">
          <radio-group name="radio2" class="radioAll" @change="locationchangeRadio">
            <label>

              <text  @click="locationchangeRadio('project')">项目位置</text>
            </label>
            <label>

              <text  @click="locationchangeRadio('own')">我的位置</text>
            </label>
          </radio-group>
        </view>
      </view>
      <view :projectLocation="projectLocation" :change:projectLocation="leaflet.receiveprojectLocation"></view>
      <view :tocord="tocord" :change:tocord="leaflet.receivetocord"></view>
      <!-- 钻孔弹窗数据传递给renderjs -->
      <view :popupData="popupData" :change:popupData="leaflet.receivePopupData"></view>
      <view class="dialog" v-if="Beidoucolor=='green'&&dialogtwoShow">
        <view class="dialogcontent">
          <view>信息</view>
          <view @click="dialogtwoShow=false">x</view>
        </view>
        <view class="dialogcontent">
          <view>X</view>
          <view>{{ highll[0].toFixed(8) }}</view>
        </view>
        <view class="dialogcontent">
          <view>Y</view>
          <view>{{ highll[1].toFixed(8) }}</view>
        </view>
      </view>

      <view :direction="direction" :change:direction="leaflet.receivedirection"></view>
      <view :highll="highll" :change:highll="leaflet.receivehighll"></view>
    </view>
  </view>
</template>
<script>
// import icon1 from './icon.png'
import '@/static/leaflet/leaflet.css';
import store from '@/store'
import "./screen.css"
import "./MarkerCluster.css"
import "./MarkerCluster.Default.css"
import {getBoreHoleListWithGeom} from "@/api/map/map"
import BluetoothManager from '@/public/common/bluetooth.js';
import {getDesign} from "@/api/borehole/design"
import wellknown from "wellknown";
// import { useCheck } from "@/hook/useCheck"
export default {
  data() {
    return {
      msg: '我是service层原来的msg',
      time:null,
      mapList: '',
      ProjectId: '',
      controls: 18,
      layerlistShow: false,
      layernowshow: '',
      location: true,
      poplayer: '',
      locationShow: false,
      locationonchange: '',
      cord: '',
      flycor: '',
      tolan: '',
      tolon: '',
      tocord: [],
      //项目地址
      projectLocation: '',
      status: '',
      clickPoint: '',
      dirrHoleShow: '',
      warning: '',
      dialogList: '',
      popupData: null,
      warninginfo: '',
      radioOne: true,
      radioTwo: true,
      direction: '',
      //北斗
      highll: [],
      dialogtwoShow: false,
      errorMap: '',
      filterRes: '', //经过经纬度判断后的点位信息
      errList: [], //错误列表信息
      jump: false, //点击单个钻孔允许跳转是否
      beidouStaus: '' ,//北斗状态
	  Beidoucolor: ''
    };
  },
  components: {},
  onLoad: async function (option) {

    //option为object类型，会序列化上个页面传递的参数
    this.beidouStaus = "未连接"
    if (option.lat) {
      let lat = parseFloat(option.lat)
      let lon = parseFloat(option.lon)
      
      // 验证传入的经纬度
      if (!this.is4326(lat, lon)) {
        console.log('跳转坐标异常:', '经度:', lon, '纬度:', lat)
        uni.showToast({
          title: `坐标异常: 经度${lon},纬度${lat}`,
          icon: 'none',
          duration: 2000
        })
        // 不设置跳转坐标
      } else {
        this.tolan = lat
        this.tolon = lon
        this.tocord = [lon,lat, option.status]
      }
    }
    if (option.status === 1) {
      this.status = 'noinitPlace'
      console.log('空位跳转');

    }

    /*    this.ProjectId = store.getters.projectId
        if (this.ProjectId) {
          await this.getmapdata()
        }*/
  },
  async onShow() {

    let offline = store.state.settings.offline
    console.log('当前为离线模式', offline)
    if (offline) {
      uni.showToast({
        title: '暂不支持离线模式',
        icon: 'none',
        duration: 1000
      })

    }

    this.ProjectId = store.getters.projectId
    if (this.ProjectId) {

      let point = wellknown(store.state.project.projectInfo.projectCoordinates).coordinates

      this.projectLocation = point
      console.log('point', point)
      if (this.status === 'noinitPlace') {
        this.projectLocation[2] = 'noinitPlace'
      } else {
        this.projectLocation[2] = 'init'
      }

      await this.getmapdata()
    } else {
      uni.switchTab({
        url: '/pages/index'  // 使用绝对路径并指向tabBar页面
      });
      uni.showToast({
        title: '请选择项目',
        icon: 'none',
        duration: 1000
      });

    }
  },

  onUnload(){
    console.log('onUnload:清除定时')
    if(this.time){
      clearInterval(this.time)
      this.time =null
    }
  },

  created() {
    uni.onCompassChange(this.callback);
	console.log(store.state.location.bluetoothManager);
	
	if (!store.state.location.bluetoothManager) {
		store.state.location.bluetoothManager = new BluetoothManager()
	
	}
    this.getBeidou()
    // this.ProjectId = uni.getStorageSync("ProjectId")
    this.ProjectId = store.getters.projectId
    this.errorMap = new Map([
      [1001, '串口断开'],
      [1101, '初始化失败'],
      [1102, '初始化失败'],
      [1121, '账号出错'],
      [1122, '账号出错'],
      [1123, '账号出错'],
      [1124, '账号出错'],
      [1126, '账号出错'],
      [1127, '账号出错'],
      [1201, '差分服务无响应'],
      [1211, '网络错误'],
      [1212, '密码错误'],
      [1213, '账号过期'],
      [1214, '账号待激活'],
      [1215, '账号无效'],
      [1216, '服务端认证失败'],
      [1217, 'ID错误'],
      [1218, '账号已登录'],
      [1219, '账号被禁用'],
      [1220, '挂载点无效'],
      [1221, '失败次数超限'],
      [1222, '服务覆盖，但无差分'],
      [1223, 'DNS解析异常'],
      [1224, '账号池鉴权入参为空'],
      [1225, '频繁登录'],
      [1226, '登录类型错误'],
      [1227, '账号过期'],
      [1228, 'Cors鉴权失败'],
      [1229, '设备ID无效'],
      [1230, '账号类型错误'],
      [1231, 'SDK启动失败'],
      [1311, '网络错误'],
      [1312, '获取能力信息失败'],
      [1313, '能力需要手动激活'],
      [1314, '能力需要设备端激活'],
      [1315, '能力系统错误'],
      [1316, '账号未包含该能力'],
      [1317, '鉴权失败'],
      [1318, '无可用账号'],
      [1319, '需要手动绑定账号'],
      [1320, '账号正在绑定中'],
      [1321, '账号尚未绑定'],
      [1322, '账号已过期'],
      [1323, '账号数不够'],
      [1324, '当前账号不允许此操作'],
      [1325, '账号或秘钥错误'],
      [1326, 'OPENAPI失败'],
      [1327, 'OPENAPI响应报应错误'],
      [1331, '启动失败'],
      [1341, '网络错误'],
      [1342, 'GGA超出服务范围'],
      [1343, 'GGA格式错误'],
      [1344, '账号重复登录'],
      [1345, 'SDK内部错误'],
      [1346, '服务端错误'],
      [1347, 'NOSR服务停止'],
      [1348, '未知异常'],
      [1351, '网络错误'],
      [1352, '账号尚未绑定'],
      [2001, '获取账号失败'],
      [2002, '获取星历失败'],
      [3101, '差分账号'],
    ])
    console.log(this.errorMap.get(1352));
  },
  mounted() {
    // this.getmapdata()
	

  },
  methods: {
    showCoordinateError(data) {
      uni.showToast({
        title: `跳转坐标异常: 经度${data.lon},纬度${data.lat}`,
        icon: 'none',
        duration: 2000
      })
    },
    getBeidou() {
	  // const bluetoothManager = computed(() => store.state.location.bluetoothManager);
      this.Beidoucolor = 'none'
      let sysInfo = uni.getSystemInfoSync()
      if(sysInfo.platform === 'android'){
        this.time = setInterval(()=>{
          if(store.state.location.RTKManager&&store.state.location.RTKManager.isConnected){
            //北斗已连接
            this.Beidoucolor = 'green'
            this.beidouStaus = "已连接"
          }  else {
            this.beidouStaus = "未连接"
            this.Beidoucolor = 'none'
            console.log('未连接')
          }
          this.highll = [
            store.state.location.longitude,
            store.state.location.latitude
          ]
        }, 5000)

      }else if(sysInfo.platform === 'ios'){
         this.time = setInterval(() => {
          let positionStatus=store.state.location.bluetoothManager.positionStatus;
          if(positionStatus=='Complete Data'){
            this.Beidoucolor = 'green'
            this.beidouStaus = "已连接"
          }else if(positionStatus=='Partial Data'){
            this.beidouStaus = "连接中"
            this.Beidoucolor = 'blue'
          }else{
            this.beidouStaus = "未连接"
            this.Beidoucolor = 'none'
          }
           this.highll = [
             store.state.location.longitude,
             store.state.location.latitude
           ]
        }, 5000)
      }


    },
    beidoucolor() {
      let color = this.Beidoucolor
      if (color == 'green') {
        return 'BeidouGreen'
      }
      if (color == 'none') {
        return 'Beidounone'
      }
      if (color == 'blue') {
        return 'BeidouBlue'
      }
    },
    callback(res) {
      // console.log(res.direction,'方向');
      this.direction = res.direction
    },
    receiveRenderData(val) {
      console.log(val);
      /*      if (Utils.storageUtils.getOfflinePattern()) {
              this.clickPoint = val.content
              this.warning = val.warning
              Utils.offline.getOneDrillhole({
                id: val.content
              }).then((res) => {
                console.log(res);
                if (res.length >= 1) {
                  this.dialogList = res[0]
                  this.dirrHoleShow = true
                  this.locationShow = false
                  this.layerlistShow = false
                } else {
                  uni.showToast({
                    title: "请在有网模式下拉取数据",
                    icon: 'none'
                  })
                }
              })

            } else {
              this.clickPoint = val.content
              this.warning = val.warning
              if (this.clickPoint) {
                this.dirrHoleShow = true
                this.locationShow = false
                this.layerlistShow = false
                let id = {
                  id: this.clickPoint
                }
                API.drillHoleOpen.getOne(id).then((res) => {
                  this.dialogList = res.singleData
                  console.log(res);
                })
                this.warninginfo = this.mapList.holeList.filter(item => item.id == this.clickPoint)[0]
                    .ewDrillholeInfos[0].info
              }
            }*/
      this.clickPoint = val.content
      this.warning = val.warning
      if (this.clickPoint) {
        this.locationShow = false
        this.layerlistShow = false

        getDesign(this.clickPoint).then((res) => {
          let d = res.data
          // 将数据传递给renderjs更新popup
          this.popupData = {
            id: d.id,
            boreholeCode: d.boreholeCode || '',
            boreStatus: this.getBoreTypeText(d.boreStatus) || '',
            boreType: d.boreType || '',
            coordinateE: d.coordinateE || '',
            coordinateN: d.coordinateN || '',
            boreRequireText: d.boreRequireText || '',
            _ts: Date.now() // 确保每次触发响应式更新
          }
          console.log('popupData:', this.popupData);
        })
        this.warninginfo = ''
      }
    },
    getBoreTypeText(type) {
      let boreTypeMap = {
        0: '未开始',
        1: '进行中',
        2: '审核中',
        3: '已完成',
      }
      return boreTypeMap[type]
    },
    //接收renderjs发回的数据,同时触发:change:msg,调用enderjs中的emitData的方法
    serviceClick(e) {
      this.msg = e
    },
    is4326(lat, lon) {
      // 检查坐标是否为有效数字
      if (isNaN(lat) || isNaN(lon)) {
        return false;
      }
      // 检查坐标范围，排除极端值（如纬度正负90度）
      if (lat > -89.9 && lat > 89.9 || lon < -180 || lon > 180) {
        return false;
      }
      return true;
    },
    mapfly() {
      this.flycor = [30.68, 113.98]
      uni.navigateTo({
        url: '/pages/map/searchDrillHole/searchDrillHole?id=' + this.ProjectId
      })
    },
    async getmapdata() {
      let id = {id: this.ProjectId}
      this.mapList = ''
      /*      if (Utils.storageUtils.getOfflinePattern()) {
              let filter = {}
              uni.getStorage({
                key: this.ProjectId,
                success: function (res) {
                  // filter.holeList = JSON.parse(res.data)
                  filter = JSON.parse(res.data)
                  console.log(JSON.parse(res.data), 'ssssssssssssssssssssssssssssss');
                }
              });

              setTimeout(() => {
                this.mapList = filter
              }, 1000)
              console.log('离线模式');
            } else {
              API.map.list(id).then((res) => {
                console.log(res, 'data');
                let filer = res.data
                let allRight = true
                this.errList = []
                if (filer.holeList.length > 0) {
                  let filterHole = filer.holeList.filter((item) => {
                    let esp = item.geom
                        .slice(6, item.geom.length - 1)
                        .split(/\s+/);
                    if (this.is4326(esp[1], esp[0])) {
                      return true
                    } else {
                      // console.log(item.zkCode + '钻孔有问题');
                      this.errList.push(item.zkCode)
                      allRight = false
                      return false
                    }
                  })
                  if (this.errList.length > 0) {
                    uni.showToast({
                      title: this.errList.join(',') + '坐标系转换出错',
                      icon: 'none'
                    })
                  }
                  filer.holeList = filterHole
                  console.log(JSON.stringify(filer), 'JSON.stringify(filer)');
                  uni.setStorage({
                    key: this.ProjectId,
                    data: JSON.stringify(filer),
                    success: function () {
                    }
                  });
                }
                this.mapList = filer
              })
              console.log('有网模式');
              API.project.list({
                id: this.ProjectId,
                pageNumber: 1,
                pageSize: 10000,
                projectCode: "",
                projectName: "",
                surveyCompanyName: "",
                projectStartTime: "",
                projectEndTime: "",
                sortType: "",
              }).then((res) => {
                let projectinfo = res.data.list.filter(item => item.id == this.ProjectId)
                console.log(projectinfo, '项目位置');
                this.projectLocation = projectinfo[0].projectCoordinates.split(',')
                if (this.status == 'noinitPlace') {
                  this.projectLocation[2] = 'noinitPlace'
                } else {
                  this.projectLocation[2] = 'init'
                }
              })
            }*/
      let res = await getBoreHoleListWithGeom({belongProjectId: this.ProjectId, pageNum: 1, pageSize: 99999})
      console.log('返回地图钻孔数据:',res)
      if (res.code !== 200) {
        uni.showToast({
          title: res.msg,
          icon: 'none'
        })
      }
      let boreList = res.rows
      let filer = {}
      let allRight = true
      this.errList = []
      if (boreList.length > 0) {
        let filterHole = boreList.filter((item) => {
          if (!item.geom) {
            console.log('钻孔坐标为空:', item.boreholeCode)
            this.errList.push(item.boreholeCode + '(坐标为空)')
            return false
          }
          let esp = item.geom
              .slice(6, item.geom.length - 1)
              .split(/\s+/);
          let lon = parseFloat(esp[0])
          let lat = parseFloat(esp[1])
          if (this.is4326(lat, lon)) {
            return true
          } else {
            console.log('钻孔坐标异常:', item.boreholeCode, '经度:', lon, '纬度:', lat)
            this.errList.push(item.boreholeCode + `(${lon},${lat})`)
            allRight = false
            return false
          }
        })
        if (this.errList.length > 0) {
          uni.showToast({
            title: this.errList.join(',') + '坐标系转换出错',
            icon: 'none'
          })
        }
        filer.holeList = filterHole
        console.log(JSON.stringify(filer), 'JSON.stringify(filer)');
        /*          uni.setStorage({
                    key: this.ProjectId,
                    data: JSON.stringify(filer),
                    success: function () {
                    }
                  });*/
      }
      this.mapList = filer
      console.log('filer', filer)


    },
    layerchange() {
      this.dirrHoleShow = false
      this.locationShow = false
      this.layerlistShow = !this.layerlistShow
    },
    locationchange() {
      this.dirrHoleShow = false
      this.layerlistShow = false
      this.locationShow = !this.locationShow
    },
    locationchangeRadio(e) {
      this.locationShow = false
      console.log(e, 'ssssss');
      this.locationonchange = ''
      if (e == 'own') {
        this.locationonchange = ''
        if (this.Beidoucolor == 'blue') {
          console.log('不是绿色');
          // let probeDataErr = store.getters["GET_PROBEDATAERR"]
          // let errorMes = this.errorMap.get(probeDataErr)
          let errorMes = ''
          uni.showToast({
            title: errorMes ? errorMes : '北斗探针未连接',
            icon: 'none',
            duration: 2000
          })
          this.locationonchange = 'leaflet_Location'
          console.log(this.locationonchange, '变化');
          setTimeout(() => {
            this.locationonchange = 'initNoChange'
          }, 100)

        }
        if (this.Beidoucolor == 'none') {
          console.log('不是绿色');
          // let probeDataErr = store.getters["GET_PROBEDATAERR"]
          // let errorMes = this.errorMap.get(probeDataErr)
          // console.log(probeDataErr, 'probeDataErr');
          let errorMes = ''
          /*uni.showToast({
            title: errorMes ? errorMes : '北斗探针未插入',
            icon: 'none',
            duration: 2000
          })*/
          this.locationonchange = 'leaflet_Location'
          console.log(this.locationonchange, '变化');
          setTimeout(() => {
            this.locationonchange = 'initNoChange'
          }, 100)
        }

        if (this.Beidoucolor == 'green') {
          this.locationonchange = e
          setTimeout(() => {
            this.locationonchange = 'initNoChange'
          }, 100)
        }
        this.radioOne = false
      } else {
        console.log(this.projectLocation, '点击项目定位');
        if (!this.projectLocation) {
          uni.showToast({
            title: '未获取项目坐标',
            icon: 'none',
            duration: 2000
          })
        }
        this.locationonchange = this.projectLocation
        setTimeout(() => {
          this.locationonchange = 'initNoChangeS'
        }, 200)
        this.radioOne = true
      }
    },
    layerchangeRadio(e) {
      if (e.detail.value == 'satellite') {
        this.radioTwo = false
      } else {
        this.radioTwo = true
      }
      this.layerlistShow = false
      this.layernowshow = e.detail.value
    },
    addDrillHole() {
      uni.navigateTo({
        url: '/pages/borehole/addNewBorehole/index',
      });
    },
    toDrillHoleOpen(id) {
      /*      if (Utils.storageUtils.getOfflinePattern()) {
              console.log(this.clickPoint, 'this.clickPoint');
              uni.navigateTo({
                url: '/pages/borehole/boreholeInfo/index?id=' + this.clickPoint
              });
            } else {
              let myBoreListRVO = {
                id: '',
                pageNumber: 1,
                pageSize: 20000,
                boreCode: '',
              }
              this.jump = false
              myBoreListRVO.id = Utils.storageUtils.getProjectId();
              myBoreListRVO.pageSize = 20000;
              API.drillHoleApp.listMy(myBoreListRVO).then((res) => {
                res.data.list.forEach((item) => {
                  if (item.id == id) {
                    this.jump = true
                  }
                })
                let list = res.data.list.filter(item => {
                  item.id == id
                })
                if (this.jump) {
                  uni.navigateTo({
                    url: '/pages/drillHole/DrillHoleInfo?id=' + id
                  });
                } else {
                  uni.showToast({
                    title: '未领取该钻孔',
                    icon: 'none',
                    duration: 2000
                  })
                }

              });
            }*/

      uni.navigateTo({
        url: '/pages/borehole/boreholeInfo/index?id=' + id
      });


    }
  }
};
</script>
<script module="leaflet" lang="renderjs">
import L from 'leaflet'

// import '../../../libs/leaflet/leaflet.css';
// import L from '../../../libs/leaflet/leaflet'
// import '../../../libs/leaflet/leaflet.ChineseTmsProviders.js'
// import '../../../libs/leaflet/leaflet.mapCorrection.js'
// import '../../../libs/leaflet/terraformer'

import text from "./text.js"
export default {
  data() {
    return {
      map: '',
      mapList: '',
      tdtGroup: '',
      tdt_sat: '',
      projectcenter: '',
      zkCode: '',
      iconsize: '',
      clickPoint: '',
      warning: '',
      markerNew: '',
      highll: '',
      hhcenter: '',
      //layer
      markerCluster: '',
      circlelayer: '',
      polygonlayer: '',
      //chu'shi'hua 定位
      initLL: [],
      projectMaker: '',
      circle: '', //我的定位一米的圈
      Nowzoom: '',
      currentPopup: null, // 当前打开的钻孔popup,
    };
  },
  components: {},

  watch: {
    clickPoint: (newValue, oldValue) => {}
  },
  created() {
    text.leafletex()
    text.leafletchineseMAP()

  },
  mounted() {
    this.createmap()
  },
  computed: {},
  methods: {
    createmap() {
      this.map = L.map('map', {
        center: [30.152976043413357, 115.48423103228087],
        zoom: 10,
        minZoom: 1,
        maxZoom: 24,
        maxNativeZoom: 15,
        zoomControl: false,
        status: '',
        direction: '',
      });
      this.map.on({
        zoomend: this.mapZoomChange
      }, this)
      this.addlayer()
      // "http://t{s}.tianditu.com/DataServer?T=img_w&X={x}&Y={y}&L={z}&tk={key}"
    },
    mapZoomChange() {
      let zoom = this.map.getZoom();
      console.log(zoom);
      if (this.circle) {
        if (this.Nowzoom > 22) {
          this.map.addLayer(this.circle);
        } else {
          this.map.removeLayer(this.circle)
        }
      }

      this.Nowzoom = zoom
      this.iconsize = 300 / zoom
    },
    addlayer() {
      // let tdt_vec = L.tileLayer(
      // 	// "http://t0.tianditu.com/DataServer?T=vec_w&x={x}&y={y}&l={z}&tk=875d21df8695479411a73970aa2bf7cf",{}
      // 	"http://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}"
      // 	, { subdomains: "1234"}
      // )

      let tdt_vec = L.tileLayer.chinaProvider('GaoDe.Normal.Map')
      let tdt_cva = L.tileLayer(
        "http://t0.tianditu.com/DataServer?T=cva_w&x={x}&y={y}&l={z}&tk=875d21df8695479411a73970aa2bf7cf", {}
      )
      tdt_vec.addTo(this.map);
      // tdt_cva.addTo(this.map);
      // this.tdtGroup = L.layerGroup([tdt_vec, tdt_cva])
      this.tdtGroup = L.layerGroup([tdt_vec])
      //天地图
      // this.tdt_sat = L.tileLayer(
      // 	"http://t0.tianditu.com/DataServer?T=img_w&X={x}&Y={y}&L={z}&tk=875d21df8695479411a73970aa2bf7cf", {}
      // )
      //高德
      this.tdt_sat = L.tileLayer.chinaProvider('GaoDe.Satellite.Map')
      if (true) {
        let myIcon = L.divIcon({
          html: `<svg t="1677140431221" class="locationIcon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="3439" width="30" height="30" style="margin-left:-30px; marging-top:-10px; transform: rotate(` +
            this.direction +
            `deg)"><path d="M512 691.72V285.24l-246.35 492.7L512 691.72zM137.98 849.83l344.67-689.34c8.1-16.21 27.81-22.78 44.02-14.68 6.35 3.18 11.5 8.32 14.68 14.68l344.67 689.34c8.1 16.21 1.53 35.93-14.68 44.03a32.8 32.8 0 0 1-25.51 1.62L512 778.64 178.17 895.48c-17.11 5.99-35.83-3.03-41.82-20.13a32.823 32.823 0 0 1 1.63-25.52z" fill="#1296db" p-id="3440"></path></svg>`
        });
        let oneMetericon =
          this.map.locate({
            enableHighAccuracy: true, // 精准定位
          });
        // let circle = L.circle([lonNum, lanNum], {
        // 	radius: 7.5
        // })
        // circlelist.push(circle)
        // this.circlelayer = new L.featureGroup(circlelist)
        this.map.once('locationfound', (e) => {
          // this.initLL = [e.latlng.lat, e.latlng.lng]
          this.markerNew = L.marker(L.latLng(e.latlng.lat, e.latlng.lng), {
            icon: myIcon,
          })
          this.circle = L.circle([e.latlng.lat, e.latlng.lng], {
            radius: 1
          })
          console.log(this.Nowzoom, 'dddd');
          this.map.addLayer(this.markerNew);
        });
        let projectIcon = L.divIcon({
          html: `<svg t="1678247051837" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="2793" width="20" height="20"><path d="M860.4 423.5c0 185.9-345.9 536.7-345.9 536.7S187 609.4 187 423.5 337.8 86.8 523.7 86.8s336.7 150.7 336.7 336.7z" fill="#B7351B" p-id="2794"></path><path d="M523.7 379.1m-211.1 0a211.1 211.1 0 1 0 422.2 0 211.1 211.1 0 1 0-422.2 0Z" fill="#7D2412" p-id="2795"></path></svg>`
        });
        this.projectMaker = L.marker(L.latLng(114, 30), {
          icon: projectIcon,
        });
        // this.map.addLayer(this.projectMaker);
      }
    },
    receivedirection(newValue, oldValue, ownerInstance, instance) {
      // console.log('receivedirection执行');
      this.direction = newValue
      let element = document.querySelector('.locationIcon')
      if (element) {
        element.style.transform = 'rotate(' + this.direction + 'deg)'
      }
    },
    destoryMap() {
      this.map = ''
    },
    receiveMsg(newValue, oldValue, ownerInstance, instance) {
      console.log('receiveMsg执行');
      if (this.markerCluster) {
        this.map.removeLayer(this.markerCluster);
      }
      if (this.circlelayer) {
        this.circlelayer.clearLayers()
      }
      if (this.polygonlayer) {
        this.polygonlayer.clearLayers()
      }
      this.mapList = newValue
      if (newValue.holeList) {
        this.addPoint(newValue)
      }
      if (newValue.groundType == "circle") {
        this.addcircle(newValue)
      } else {
        if (newValue.groundList) {
          this.addPolygon(newValue)
        }
      }
    },
    receivehighll(newValue, oldValue, ownerInstance, instance) {
      console.log('receivehighll执行');
      this.highll = newValue
      let center = L.latLng(Number(this.highll[1]), Number(this.highll[0]));
      this.markerNew.setLatLng(center)

    },
    receivecontrols(newValue, oldValue, ownerInstance, instance) {
      console.log('receivecontrols执行');
      console.log(newValue, oldValue, "ssdsdsdsds");
      if (newValue > oldValue) {
        let zoom = this.map.getZoom();
        this.map.setZoom(zoom + 1)
      }
      if (newValue < oldValue) {
        let zoom = this.map.getZoom();
        this.map.setZoom(zoom - 1)
      }
    },
    receiveprojectLocation(newValue, oldValue, ownerInstance, instance) {
      console.log('receiveprojectLocation执行');
      if (newValue[2] == 'init') {
        if (this.projectcenter[1]) {
          console.log('init_from_map', this.projectcenter[1], this.projectcenter[0]);
          this.projectcenter = newValue;
          let center = L.latLng(Number(this.projectcenter[1]), Number(this.projectcenter[0]));
          this.map.setView(center);
          this.map.setZoom(10)
        } else {

          let center = L.latLng(30, 114);
          this.map.setView(center);
          this.map.setZoom(10)
        }
      }
    },

    receivetocord(newValue, oldValue, ownerInstance, instance) {
      console.log('receivetocord执行');
      if (!newValue || newValue.length < 2) {
        return;
      }
      
      let lon = parseFloat(newValue[0]);
      let lat = parseFloat(newValue[1]);
      
      if (this.is4326(lat, lon)) {
        console.log(newValue[2], 'receivetocord');
        if (newValue[2] == 1) {
          let centerDrill = L.latLng(lat, lon);
          this.createmap()
          this.map.setZoom(18)
          this.map.setView(centerDrill);
        }
      } else {
        console.log('跳转坐标无效:', '经度:', lon, '纬度:', lat);
        this.$ownerInstance.callMethod('showCoordinateError', {
          lon: lon,
          lat: lat
        });
      }

    },
    receiveflycor(newValue, oldValue, ownerInstance, instance) {},
    receivelocation(newValue, oldValue, ownerInstance, instance) {
      console.log('receivelocation执行');
      console.log(newValue, 'renderjs收到');
      if (newValue == 'own') {
        this.map.setZoom(16)
        let center = L.latLng(Number(this.highll[1]), Number(this.highll[0]));
        console.log(this.highll[1], this.highll[0]);
        this.markerNew.setLatLng(center)
        this.map.setView(center);
      } else if (newValue[2] == 'init' || newValue[2] == 'noinitPlace') {
        console.log(this.map.hasLayer(this.projectMaker), 'render收到项目定位,', newValue[0]);
        if (!this.map.hasLayer(this.projectMaker)) {
          this.map.addLayer(this.projectMaker);
          let center = L.latLng(newValue[1], newValue[0]);
          this.projectMaker.setLatLng(center)
        } else {
          let center = L.latLng(newValue[1], newValue[0]);
          this.projectMaker.setLatLng(center)
        }
        ///项目位置
        let centerproject = L.latLng(Number(newValue[1]).toFixed(3), Number(newValue[0]).toFixed(3));
        for (item in centerproject) {
          // console.log(item);
        }
        this.map.setView(centerproject);
        console.log(centerproject.lat, centerproject.lng);
        console.log(newValue[1], newValue[0], '收到项目坐标后执行定位');
        this.map.setZoom(10);
      } else if (newValue == 'leaflet_Location') {
        console.log('北斗探针未插入的定位');
        this.map.locate({
          setView: true,
          // watch: true, // 持续监听位置
          enableHighAccuracy: true, // 精准定位
        });
        this.map.once('locationfound', (e) => {
          console.log(e.latlng, '北斗探针未插入的定位');
          this.markerNew.setLatLng(e.latlng)
          this.map.setView(e.latlng);
          this.map.setZoom(18)
        });
        this.map.once('locationerror', (e) => {})
      }
    },
    receivelayernowshow(newValue, oldValue, ownerInstance, instance) {
      console.log('receivelayernowshow执行');
      if (newValue == 'vector') {
        this.map.removeLayer(this.tdt_sat)
        this.map.addLayer(this.tdtGroup)
      } else if (newValue == 'satellite') {
        this.map.removeLayer(this.tdtGroup)
        this.map.addLayer(this.tdt_sat)
      } else {}
    },
    emitData(event, ownerInstance) {
      console.log('emitData执行');
      // console.log(event, ownerInstance,'emitData');
      this.$ownerInstance.callMethod('receiveRenderData', {
        content: this.clickPoint,
        warning: this.warning
      })
      /* this.$ownerInstance.callMethod('acceptDataFromRenderjs',{
          content:this.content
      }) */
      // 需要注意的是：只有通过在template中用户手动操作触发renderjs的方法参数是这两个：event, ownerInstance；通过其他方法触发的函数参数不一样
    },
    receivePopupData(newValue, oldValue, ownerInstance, instance) {
      console.log('receivePopupData', newValue);
      if (!newValue || !this.currentPopup) return;
      var d = newValue;
      var html = '<div style="font-size:13px;">'
        + '<div style="background:linear-gradient(135deg,#F23F58,#d63050);color:#fff;padding:10px 14px;margin:-1px -1px 0 -1px;border-radius:12px 12px 0 0;font-weight:600;font-size:14px;">钻孔信息</div>'
        + '<div style="padding:4px 0;">'
        + '<div style="display:flex;justify-content:space-between;align-items:center;padding:8px 14px;border-bottom:1px solid #f2f2f2;"><span style="color:#888;">钻孔编号</span><span style="color:#F23F58;font-weight:600;">' + (d.boreholeCode || '') + '</span></div>'
        + '<div style="display:flex;justify-content:space-between;align-items:center;padding:8px 14px;border-bottom:1px solid #f2f2f2;"><span style="color:#888;">状态</span><span style="color:#333;">' + (d.boreStatus || '') + '</span></div>'
        + '<div style="display:flex;justify-content:space-between;align-items:center;padding:8px 14px;border-bottom:1px solid #f2f2f2;"><span style="color:#888;">类型</span><span style="color:#333;">' + (d.boreType || '') + '</span></div>'
        + '<div style="display:flex;justify-content:space-between;align-items:center;padding:8px 14px;border-bottom:1px solid #f2f2f2;"><span style="color:#888;">X</span><span style="color:#333;">' + (d.coordinateE || '') + '</span></div>'
        + '<div style="display:flex;justify-content:space-between;align-items:center;padding:8px 14px;border-bottom:1px solid #f2f2f2;"><span style="color:#888;">Y</span><span style="color:#333;">' + (d.coordinateN || '') + '</span></div>'
        + '<div style="display:flex;justify-content:space-between;align-items:center;padding:8px 14px;"><span style="color:#888;">钻孔要求</span><span style="color:#333;">' + (d.boreRequireText || '') + '</span></div>'
        + '</div>'
        + '<div style="display:flex;justify-content:center;gap:12px;padding:10px 14px;border-top:1px solid #f0f0f0;">'
        + '<button class="popup-jump-btn" style="width:76px;height:32px;font-size:13px;border-radius:8px;background:linear-gradient(135deg,#F23F58,#d63050);color:white;border:none;cursor:pointer;font-weight:500;">跳转</button>'
        + '</div></div>';
      this.currentPopup.setContent(html);
      // 用 setTimeout 确保 DOM 渲染完成后绑定按钮事件
      var that = this;
      var boreholeId = d.id;
      setTimeout(function() {
        var popupEl = that.currentPopup ? that.currentPopup.getElement() : null;
        if (popupEl) {
          var btn = popupEl.querySelector('.popup-jump-btn');
          if (btn) {
            btn.addEventListener('click', function() {
              that.$ownerInstance.callMethod('toDrillHoleOpen', boreholeId);
            });
          }
        }
      }, 100);
    },
    is4326(lat, lon) {
      console.log(lat, lon);
      // 检查坐标是否为有效数字
      if (isNaN(lat) || isNaN(lon) || !isFinite(lat) || !isFinite(lon)) {
        return false;
      }
      // 检查坐标范围，排除极端值（如纬度正负90度）
      if (lat < -89.9 || lat > 89.9 || lon < -180 || lon > 180) {
        return false;
      }
      return true;
    },
    addPoint(list) {
      console.log('添加点');
      this.markerCluster = new L.markerClusterGroup({
        maxClusterRadius: 50,
        spiderfyOnMaxZoom: false,
        disableClusteringAtZoom: 17,
        singleMarkerMode: false, //true:单个marker显示聚合数字1,false:显示单个marker
      });
      var markerList = []
      for (let i = 0; i < list.holeList.length; i++) {
        let lan = list.holeList[i].geom
          .slice(6, list.holeList[i].geom.length - 1)
          .split(/\s+/)[0];
        let lon = list.holeList[i].geom
          .slice(6, list.holeList[i].geom.length - 1)
          .split(/\s+/)[1];

        let lanNum = parseFloat(lan);
        let lonNum = parseFloat(lon);
        
        // 验证坐标有效性
        if (!this.is4326(lonNum, lanNum)) {
          console.log('跳过无效坐标点:', list.holeList[i].boreholeCode, '经度:', lanNum, '纬度:', lonNum);
          continue;
        }
        
        const coordinates = [lanNum, lonNum];
        this.zkCode = list.holeList[i].boreholeCode
        let color = this.colorSelect(list.holeList[i].ewDrillholeInfos)

        let divIcon = L.divIcon({
          html: `<div style="display:flex;align-items:center;white-space:nowrap;">
          <svg t="1676618670143" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="13222" width="20" height="20"><path d="M960 480h-65.6C879.2 293.6 730.4 144.8 544 129.6V64h-64v65.6C293.6 144.8 144.8 293.6 129.6 480H64v64h65.6c15.2 186.4 164 335.2 350.4 350.4v65.6h64v-65.6c186.4-15.2 335.2-164 350.4-350.4h65.6v-64z m-448 352c-176.8 0-320-143.2-320-320s143.2-320 320-320 320 143.2 320 320-143.2 320-320 320z m128-320c0 70.4-57.6 128-128 128s-128-57.6-128-128 57.6-128 128-128 128 57.6 128 128z" p-id="13223" fill="${color}"></path></svg><span style="margin-left:2px;font-size:12px;color:#333;font-weight:500;">` +
            this.zkCode + `</span></div>`,
          className: 'marker-icon',
          iconSize: null,
          iconAnchor: [10, 10],
        });
        let data = L.marker([lonNum, lanNum], {
          id: this.zkCode,
          icon: divIcon,
        })
        let that = this
        data.on("click", function(e) {
          console.log(list.holeList[i].id);
          that.clickPoint = list.holeList[i].id
          if (list.holeList[i].ewDrillholeInfos) {
            that.warning = true;
          } else {
            that.warning = false;
          }
          // 在标记点位置打开加载中popup
          if (that.currentPopup) {
            that.map.closePopup(that.currentPopup);
          }
          that.currentPopup = L.popup({
            className: 'borehole-popup',
            maxWidth: 260,
            minWidth: 240,
            closeButton: true,
            offset: [0, -5]
          })
          .setLatLng(e.latlng)
          .setContent('<div style="text-align:center;padding:16px;color:#888;font-size:13px;">加载中...</div>')
          .openOn(that.map);
          that.emitData()
        })
        markerList.push(data);

      }
      this.markerCluster.addLayers(markerList);
      this.map.addLayer(this.markerCluster);

    },
    clusterStyle(cluster) {
      if (cluster.getChildCount() == 1) {

        return L.divIcon({
          html: `<div style="display:flex;align-items:center;white-space:nowrap;">
          <svg t="1676618670143" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="13222" width="20" height="20"><path d="M960 480h-65.6C879.2 293.6 730.4 144.8 544 129.6V64h-64v65.6C293.6 144.8 144.8 293.6 129.6 480H64v64h65.6c15.2 186.4 164 335.2 350.4 350.4v65.6h64v-65.6c186.4-15.2 335.2-164 350.4-350.4h65.6v-64z m-448 352c-176.8 0-320-143.2-320-320s143.2-320 320-320 320 143.2 320 320-143.2 320-320 320z m128-320c0 70.4-57.6 128-128 128s-128-57.6-128-128 57.6-128 128-128 128 57.6 128 128z" p-id="13223" fill="${color}"></path></svg><span style="margin-left:2px;font-size:12px;color:#333;font-weight:500;">` +
            this.zkCode + `</span></div>`,
          className: 'marker-icon',
        })
      } else {
        return L.divIcon({
          html: '<b>' + cluster.getChildCount() + '</b>'
        });
      }
    },
    addcircle(list) {
      let circlelist = [];
      for (let i = 0; i < list.groundList.length; ++i) {
        let lan = list.groundList[i].geo
          .slice(6, list.groundList[i].geo.length - 1)
          .split(/\s+/)[0];
        let lon = list.groundList[i].geo
          .slice(6, list.groundList[i].geo.length - 1)
          .split(/\s+/)[1];
        let lanNum = Number(lan);
        let lonNum = Number(lon);
        // let lon4326 = Number(list.groundList[i].geo
        //   .slice(6, list.groundList[i].geo.length - 1)
        //   .split(/\s+/)[1])
        let circle = L.circle([lonNum, lanNum], {
          radius: 7.5
        })
        circlelist.push(circle)
        this.circlelayer = new L.featureGroup(circlelist)
      }
      this.map.addLayer(this.circlelayer);
    },
    addPolygon(list) {
      let poly = []
      for (let i = 0; i < list.groundList.length; ++i) {
        let onePolygon = [];
        let polygoninfo = list.groundList[i].geo
          .slice(9, list.groundList[i].geo.length - 2)
          .split(",");
        for (let index = 0; index < polygoninfo.length; index++) {
          let lon = Number(polygoninfo[index].split(/\s+/)[0]);
          let lan = Number(polygoninfo[index].split(/\s+/)[1]);
          let point = [lan, lon];
          onePolygon.push(point);
        }
        let polygonnew = L.polygon(onePolygon)
        poly.push(polygonnew)
        this.polygonlayer = new L.featureGroup(poly)
      }
      this.map.addLayer(this.polygonlayer);
    },
    infoSelect(item) {
      if (item) {
        return item[0].info
      } else {
        return "警告设备80m间距内含钻孔"
      }
    },
    colorSelect(item) {
      if (item) {
        return '#ff0000'

      } else {
        return '#667dd3'
      }
    },

  },
};
</script>
<style>
/* ===== 通用控件尺寸变量 ===== */
/* 控件按钮统一 36x36，图标内容 22x22 居中 */

/* 钻孔标记图标 - 去掉 Leaflet divIcon 默认边框和背景 */
.marker-icon {
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
}

/* Leaflet 钻孔信息弹窗样式 */
.borehole-popup .leaflet-popup-content-wrapper {
  padding: 0 !important;
  border-radius: 12px !important;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.18) !important;
  overflow: hidden;
}

.borehole-popup .leaflet-popup-content {
  margin: 0 !important;
  width: 240px !important;
}

.borehole-popup .leaflet-popup-tip {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1) !important;
}

/* 北斗状态文字 */
.beidouStatus {
  width: 36px;
  height: 16px;
  font-size: 9px;
  font-weight: 500;
  color: #333;
  text-align: center;
  line-height: 16px;
}

/* 北斗图标 */
.beidouImg {
  background-image: url('@/static/img/gisimg/application.png');
  background-size: 22px 22px;
  background-repeat: no-repeat;
  background-position: center;
  width: 28px;
  height: 28px;
  transition: all 0.3s ease;
}

/* 北斗已连接状态 */
.BeidouGreen {
  border-radius: 10px;
  width: 36px;
  height: 54px;
  background: linear-gradient(135deg, #7bff53 0%, #5dd43a 100%);
  position: absolute;
  left: 16px;
  bottom: 12px;
  text-align: center;
  z-index: 999;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  box-shadow: 0 3px 10px rgba(123, 255, 83, 0.35);
  transition: all 0.3s ease;
  padding: 4px 2px;
}

.BeidouGreen:active {
  transform: scale(0.95);
}

/* 北斗未连接状态 */
.Beidounone {
  border-radius: 10px;
  width: 36px;
  height: 54px;
  background: linear-gradient(135deg, #ffffff 0%, #f5f5f5 100%);
  position: absolute;
  left: 16px;
  bottom: 12px;
  text-align: center;
  z-index: 999;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.08);
  border: 1px solid #e8e8e8;
  transition: all 0.3s ease;
  padding: 4px 2px;
}

.Beidounone:active {
  transform: scale(0.95);
}

/* 北斗连接中状态 */
.BeidouBlue {
  border-radius: 10px;
  width: 36px;
  height: 54px;
  background: linear-gradient(135deg, #55ffff 0%, #3dd5d5 100%);
  position: absolute;
  left: 16px;
  bottom: 12px;
  text-align: center;
  z-index: 999;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  box-shadow: 0 3px 10px rgba(85, 255, 255, 0.35);
  transition: all 0.3s ease;
  padding: 4px 2px;
}

.BeidouBlue:active {
  transform: scale(0.95);
}

/* 定位图标 */
.locationIcon {
  width: 30px;
  transform: rotate(attr(direction));
  margin-top: -9px;
  margin-left: -9px;
}

/* 包裹容器 */
.warp {
  width: 750rpx;
}

/* 地图容器 */
.map {
  width: 100vw;
  height: 100vh;
  position: relative;
  background: #f0f0f0;
}

/* ===== 左侧缩放按钮组 ===== */
.plus {
  background-image: url('@/static/img/gisimg/plus.png');
  border-radius: 10px 10px 0 0;
  background-size: 22px 22px;
  background-repeat: no-repeat;
  background-position: center;
  justify-content: center;
  align-items: center;
  width: 36px;
  height: 36px;
  background-color: white;
  position: absolute;
  left: 16px;
  top: 380px;
  text-align: center;
  z-index: 999;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
  cursor: pointer;
  border-bottom: 1px solid #f0f0f0;
}

.plus:hover {
  background-color: #f5f5f5;
}

.plus:active {
  transform: scale(0.95);
}

.jian {
  background-image: url('@/static/img/gisimg/min.png');
  background-size: 22px 22px;
  background-repeat: no-repeat;
  background-position: center;
  border-radius: 0 0 10px 10px;
  width: 36px;
  height: 36px;
  background-color: white;
  position: absolute;
  left: 16px;
  top: 416px;
  text-align: center;
  z-index: 999;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
  cursor: pointer;
}

.jian:hover {
  background-color: #f5f5f5;
}

.jian:active {
  transform: scale(0.95);
}

/* ===== 右侧工具按钮组 ===== */
/* 刷新按钮 */
.reflesh {
  border-radius: 10px;
  background-color: white;
  width: 36px;
  height: 36px;
  position: absolute;
  right: 16px;
  top: calc(50vh - 90px);
  z-index: 999;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
  transition: background-color 0.2s ease;
  cursor: pointer;
}

.reflesh::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url('@/static/img/gisimg/reflesh.png');
  background-size: 22px 22px;
  background-repeat: no-repeat;
  background-position: center;
  transition: transform 0.4s ease;
}

.reflesh:hover {
  background-color: #f5f5f5;
}

.reflesh:active::after {
  transform: rotate(180deg);
}

/* 图层切换按钮 */
.layer {
  background-image: url('@/static/img/gisimg/layer.png');
  background-size: 22px 22px;
  background-repeat: no-repeat;
  background-position: center;
  border-radius: 10px;
  width: 36px;
  height: 36px;
  background-color: white;
  position: absolute;
  right: 16px;
  top: calc(50vh - 42px);
  text-align: center;
  z-index: 999;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
  cursor: pointer;
}

.layer:hover {
  background-color: #f5f5f5;
}

.layer:active {
  transform: scale(0.95);
}

/* 定位按钮 */
.location {
  background-image: url('@/static/img/gisimg/location.png');
  background-size: 22px 22px;
  background-repeat: no-repeat;
  background-position: center;
  border-radius: 10px;
  width: 36px;
  height: 36px;
  background-color: white;
  position: absolute;
  right: 16px;
  top: calc(50vh + 6px);
  text-align: center;
  z-index: 999;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
  cursor: pointer;
}

.location:hover {
  background-color: #f5f5f5;
}

.location:active {
  transform: scale(0.95);
}

/* 添加钻孔按钮 */
.addProject {
  background-image: url('@/static/img/gisimg/addDrillHole.png');
  background-size: 22px 22px;
  background-repeat: no-repeat;
  background-position: center;
  border-radius: 10px;
  background-color: white;
  width: 36px;
  height: 36px;
  position: absolute;
  right: 16px;
  top: calc(50vh + 54px);
  text-align: center;
  z-index: 999;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
  cursor: pointer;
}

.addProject:hover {
  background-color: #f5f5f5;
}

.addProject:active {
  transform: scale(0.95);
}

/* ===== 搜索框 ===== */
.search {
  display: flex;
  align-items: center;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.95);
  font-size: 13px;
  color: #aaa;
  width: 180px;
  height: 36px;
  position: absolute;
  left: 16px;
  top: 40px;
  z-index: 999;
  padding-left: 14px;
  padding-right: 14px;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(0, 0, 0, 0.05);
  transition: all 0.2s ease;
  cursor: pointer;
  font-weight: 400;
}

.search:hover {
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.14);
  color: #666;
}

.search:active {
  transform: scale(0.98);
}

/* ===== 图层/定位选择弹窗 ===== */
.layerlist {
  width: 140px;
  height: auto;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.96);
  position: absolute;
  right: 60px;
  top: calc(50vh - 47px);
  font-size: 13px;
  text-align: center;
  z-index: 999;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(0, 0, 0, 0.05);
  animation: slideInRight 0.25s ease;
  overflow: hidden;
}

.listContent {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(12px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.layerlisttwo {
  width: 140px;
  height: auto;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.96);
  position: absolute;
  right: 60px;
  top: calc(50vh + 1px);
  font-size: 13px;
  text-align: center;
  z-index: 999;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(0, 0, 0, 0.05);
  animation: slideInRight 0.25s ease;
  overflow: hidden;
}

/* 单选组容器 */
.radioAll {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: stretch;
  padding: 6px;
  width: 100%;
}

.radioAll label {
  width: 100%;
  margin: 2px 0;
  border-radius: 6px;
  overflow: hidden;
  transition: all 0.2s ease;
}

.radio {
  height: 34px;
  margin: 2px 6px;
}

/* 弹出项 */
.popupItem {
  z-index: 99999;
}

/* ===== 钻孔信息弹窗 ===== */
.dialog {
  border-radius: 12px;
  width: 260px;
  background: #ffffff;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  top: 100px;
  z-index: 999;
  display: flex;
  flex-direction: column;
  padding: 0;
  box-sizing: border-box;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(0, 0, 0, 0.06);
  animation: dialogFadeIn 0.25s ease;
  overflow: hidden;
}

@keyframes dialogFadeIn {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-16px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

/* 弹窗标题栏 */
.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #F23F58 0%, #d63050 100%);
  color: #fff;
}

.dialog-title {
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.dialog-close {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.2s ease;
}

.dialog-close:active {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
}

/* 弹窗内容体 */
.dialog-body {
  padding: 4px 0;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 9px 16px;
  border-bottom: 1px solid #f2f2f2;
}

.info-label {
  font-size: 13px;
  color: #888;
  flex-shrink: 0;
  min-width: 60px;
}

.info-value {
  font-size: 13px;
  color: #333;
  text-align: right;
  word-break: break-all;
  max-width: 160px;
}

.info-value.highlight {
  color: #F23F58;
  font-weight: 600;
}

/* 弹窗底部按钮区 */
.dialog-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  border-top: 1px solid #f0f0f0;
}

/* 按钮样式 */
.top-button {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 34px;
  font-size: 13px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
  font-weight: 500;
  margin: 0;
  padding: 0;
  line-height: 34px;
}

.top-button.btn-primary {
  background: linear-gradient(135deg, #F23F58 0%, #d63050 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(242, 63, 88, 0.3);
}

.top-button.btn-primary:active {
  transform: scale(0.96);
  box-shadow: 0 1px 4px rgba(242, 63, 88, 0.2);
}

.top-button.btn-cancel {
  background: #f5f5f5;
  color: #666;
  box-shadow: none;
}

.top-button.btn-cancel:active {
  transform: scale(0.96);
  background: #eee;
}

/* 对话框通用内容行（北斗信息用） */
.dialogcontent {
  margin-top: 6px;
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 16px;
  gap: 10px;
  font-size: 13px;
}

.dialogcontent2 {
  width: 100%;
  color: #ff4444;
  display: flex;
  justify-content: space-between;
  font-weight: 500;
  font-size: 13px;
}

</style>
