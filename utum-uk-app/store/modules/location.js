import systemLocation from '@/public/common/systemLocation.js'
import BluetoothManager from '@/public/common/bluetooth.js'
import RTK from '@/public/common/RTK.js'
import store from "../index";

const location = {
  state: {
    /**
     * 经度，描述地理坐标系统的横向度量。
     */
    longitude: '',
    /**
     * 纬度，描述地理坐标系统的纵向度量。
     */
    latitude: '',
    /**
     * 高度，表示位置的海拔高度。
     */
    altitude: '',
    /**
     * 精度，描述定位数据的准确性。
     */
    accuracy: '',
    /**
     * 电量，描述设备电量。
     */
    power: null,

    /**
     * 定位状态，描述定位数据的状态。
     */
    fixStatus:null,

    /**
     * 高程异常值 正常高=大地高-高程异常值
     */
    altitudeCorr:null,

    /**
     * 卫星数
     */
    nSatsInView: null,

    /**
     * 卫星数
     */
    nSatsInUse: null,

    /**
     * 方向，指明移动方向或传感器面对的方向。
     */
    bearing: null,

    /**
     * 垂直精度，描述位置的精度。
     */
    mVerticalAccuracy: null,
    /**
     * 水平精度，描述位置的精度。
     */
    hdop: null,
    /**
     * 垂直精度，描述海拔高度数据的准确性。
     */
    vdop: null,

    /**
     * 垂直精度，描述位置的精度。
     */
    pdop: null,

    /**
     * 高度精度，描述海拔高度数据的准确性。
     */
    altitudeAccuracy: '',
    /**
     * 方向，指明移动方向或传感器面对的方向。
     */
    heading: '',
    /**
     * 速度，表示位置移动的速度。
     */
    speed: '',
    /**
     * 地址，根据地理位置反向解析得到的地址信息。
     */
    address: '',
	
	/**
	 * 类型，描述位置信息的类型，如GPS坐标、北斗等 。
	 */
	type: '',
    /**
     * 数据来源，例如GPS、网络等。GPS  / BDTZ 北斗探针
     */
    source: '',
 
    
    timer: null, // 定时器句柄
    bluetoothManager: null,
    RTKManager:null
  },
  mutations: {
    SET_LOCATION_INFO: (state, info) => {
	  console.log('位置更新',info);
      state.longitude = info?.longitude
      state.latitude = info?.latitude
      state.altitude = info?.altitude
      state.accuracy = info?.accuracy
      state.altitudeAccuracy = info?.altitudeAccuracy
      state.heading = info?.heading
      state.speed = info?.speed
      state.address = info?.address
      state.type = info?.type
      state.source = info?.source
      state.power = info?.power
      state.fixStatus = info?.fixStatus
      state.altitudeCorr = info?.altitudeCorr
      state.nSatsInView = info?.nSatsInView
      state.nSatsInUse = info?.nSatsInUse
      state.time = info?.time
      state.bearing = info?.bearing
      state.mVerticalAccuracy = info?.mVerticalAccuracy
      state.hdop = info?.hdop
      state.vdop = info?.vdop
      state.pdop = info?.pdop
    },
    SET_TIMER: (state, timer) => {
      state.timer = timer;
    },
    CLEAR_TIMER: (state) => {
      if (state.timer) {
        clearInterval(state.timer);
        state.timer = null;
      }
    },
    SET_MODE: (state, mode) => {
      state.mode = mode;
    },
	SET_BLUE_TOOTH: (state) => {
	  state.bluetoothManager = new BluetoothManager();
	},
    SET_RTK: (state) => {
      state.RTKManager = new RTK();
    },
  },
  actions: {
    startLocationUpdates({ commit, state, dispatch }) {
      commit('CLEAR_TIMER');
      if (state.mode === 'system') {
        console.log("-----------停止定位---------------")
        if(store.state.settings.offline){
          commit('CLEAR_TIMER');
        } else {
          systemLocation.stopLocationUpdates();
        }
      } else if (state.mode === 'bluetooth') {
        // Add any necessary cleanup for bluetooth mode here
      		commit('CLEAR_TIMER');
      } else {
            commit('CLEAR_TIMER');
      }
      
      let mode = 'system';
      if (state.bluetoothManager && state.bluetoothManager.positionStatus === "Complete Data") {
        mode = 'bluetooth';
      }

      //北斗连接状态，使用rtk模式
      if(state.RTKManager&&state.RTKManager.isConnected){
        mode = 'rtk';
      }

      commit('SET_MODE', mode);

      if (mode === 'system') {
        if(store.state.settings.offline){
          //离线模式下使用系统定位
          const timer = setInterval(() => {
            systemLocation.getLocation(this)
          }, 1000); // 每秒获取一次
          commit('SET_TIMER', timer);
        } else {
          // 使用位置更新（需要网络）
         systemLocation.startLocationUpdates(this);
        }
      } else if (mode === 'bluetooth') {
		  console.log("开启蓝牙")
        const timer = setInterval(() => {
          state.bluetoothManager.getDataReturn(this)
        }, 1000); // 每秒获取一次
        commit('SET_TIMER', timer);
      } else {
        const timer = setInterval(() => {
          state.RTKManager.getProbeData(this)
        }, 1000); // 每秒获取一次
        commit('SET_TIMER', timer);
      }
    },
    stopLocationUpdates({ commit, state }) {
      commit('CLEAR_TIMER');
      if (state.mode === 'system') {
		console.log("-----------停止定位---------------")
        if(store.state.settings.offline){
          commit('CLEAR_TIMER');
        } else {
          systemLocation.stopLocationUpdates();
        }


      } else if (state.mode === 'bluetooth') {
        // Add any necessary cleanup for bluetooth mode here
		commit('CLEAR_TIMER');
      } else if (state.mode === 'rtk') {
        commit('CLEAR_TIMER');
      }
    }
  }
}

export default location;
