 <template>
    <view class="w-100 ">

      <view class="w-100" v-if="RTKManager&&RTKManager.isConnected">
        <uni-card :title="RTKManager.name"
                  :extra="RTKManager.isPositioning?'正在定位....':RTKManager.isTransmitting?'数据传输中....':RTKManager.isConnected?'已连接':'连接中'"
                  thumbnail="/static/images/bdProbe/bdProbe.png"> 
          <view v-if="RTKManager.isTransmitting">
            <view v-for="(value, key) in location" :key="key" class="data-row">
              <text class="title">{{ key }}</text>
              <text class="value">{{ value }}</text>
            </view>
          </view>
		  <view class="disconnect-btn" v-if="RTKManager.isConnected||RTKManager.isPositioning">
		    <button v-debounce class="p-button" @click="connetOrDisconnectBlue(RTKManager.name)">断开连接</button>
		  </view>
        </uni-card>
      </view>
      <uni-list-item clickable v-for="item in bluetoothList" @click="connetOrDisconnectBlue(item)"
                     :title="item"></uni-list-item>


    </view>

  </template>
  <!-- 北斗探针设备蓝牙连接 -->
  <script setup>
  import {computed, onMounted, ref, watch} from "vue";
  import {onHide, onShow, onUnload} from "@dcloudio/uni-app";
  import store from '@/store'
  import RTK from "@/public/common/RTK";

  const RTKManager = computed(() => {
      return store.state.location.RTKManager
    });

  const fixstatusName = {
    '0': "无法定位",
    '1': "单点定位",
    '4': "固定定位",
    '5': "浮点定位"
  }
  const location = computed(() => {
    return {
      "电量(%)": store.state.location.RTKManager.data.power,
      "定位状态": fixstatusName[`${store.state.location.RTKManager.data.fixStatus}`],
      "高层": store.state.location.RTKManager.data.altitude,
      "纬度": store.state.location.RTKManager.data.latitude,
      "经度": store.state.location.RTKManager.data.longitude,
      "高程异常值": store.state.location.RTKManager.data.altitudeCorr,
      "卫星数": store.state.location.RTKManager.data.nSatsInView,
      "参与解算卫星数": store.state.location.RTKManager.data.nSatsInUse,
      "时间戳": store.state.location.RTKManager.data.time,
      "速度(米/秒)": store.state.location.RTKManager.data.speed,
      "速度方向": store.state.location.RTKManager.data.bearing,
      "定位水平精度(米)": store.state.location.RTKManager.data.accuracy,
      "定位垂直精度(米)": store.state.location.RTKManager.data.mVerticalAccuracy,
      "hdop": store.state.location.RTKManager.data.hdop,
      "vdop": store.state.location.RTKManager.data.vdop,
      "pdop": store.state.location.RTKManager.data.pdop,
    }
  })
    let timer

    let dataTimer

    const displayData = ref({})


    const bluetoothList = ref([])

    onMounted(()=>{

    })

    onHide(()=>{
      console.log('onHide')
      // clearInterval(timer)
      // timer = null
      // store.state.location.RTKManager.stopSearchProbe()
      // 清除定时
      clearInterval(timer)
      timer = null
      // clearInterval(dataTimer)
      // dataTimer = null
      // 停止搜索北斗设备
      store.state.location.RTKManager.stopSearchProbe()
    })

    onUnload(()=>{
      console.log('onUnload')
      // 清除定时
      clearInterval(timer)
      timer = null
      // clearInterval(dataTimer)
      // dataTimer = null
      // 停止搜索北斗设备
      store.state.location.RTKManager.stopSearchProbe()
    })

    onShow(()=>{
      console.log('onShow')
      if(!store.state.location.RTKManager){
        store.state.location.RTKManager = new RTK()
         //轮询北斗设备
        timer = setInterval(() => {
          let res = store.state.location.RTKManager.searchProbe()
          console.log('北斗设备返回',res)
          bluetoothList.value = res.deviceList
        }, 2500); // 每秒获取一次

      } else {
        //轮询北斗设备
        timer = setInterval(() => {
          let res = store.state.location.RTKManager.searchProbe()
          console.log('北斗设备返回',res)
          bluetoothList.value = res.deviceList
        }, 2500); // 每秒获取一次
      }
    })

  /**
   * 连接或断开北斗差分设备
   * @param deviceId  北斗设备名称
   */
  function connetOrDisconnectBlue(deviceId){
      if(store.state.location.RTKManager.name == deviceId){
        //断开链接
        store.state.location.RTKManager.disConnectProbe()
        store.dispatch('stopLocationUpdates')
      } else {
        //链接设备
        store.state.location.RTKManager.connectProbe(deviceId)
        store.dispatch('startLocationUpdates')
      }
    }

    // watch(() => store.state.location.RTKManager, (newVal, oldVal) => {
    //   if(newVal.isConnected){
    //     console.log('开始获取数据')
    //     if(!dataTimer){
    //       dataTimer = setInterval(() => {
    //         displayData.value = store.state.location.RTKManager.getProbeData()
    //       }, 1000); // 每秒获取一次
    //     }
    //   } else {
    //     if(dataTimer){
    //       clearInterval(dataTimer)
    //       dataTimer = null
    //     }
    //   }
    // },{deep:true})

  </script>

  <style scoped>
    .data-row {
      display: flex;
      justify-content: space-between;
      padding: 10px;
      border-bottom: 1px solid #ccc;
    }
	
	.disconnect-btn{
		margin-top: 10px;
	}

    .title {
      font-weight: bold;
    }

    .value {
      text-align: right;
    }
  </style>
