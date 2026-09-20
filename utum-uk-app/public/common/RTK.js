// #ifdef APP-ANDROID
import { connectProbeSync,searchProbeSync,getProbeDataSync,stopSearchProbeSync,disConnectProbeSync } from "@/uni_modules/p-beidou-probe";
// #endif


/**
 * 北斗差分
 */
class RTK {
    constructor() {
        // 设备状态
        this.isConnected = false;
        this.name = ""
        this.isTransmitting = false;
        this.isPositioning = false;
        this.data = null
    }

    /**
     * 搜索北斗设备，返回设备列表
     */
    searchProbe(){

        console.log('开始搜索北斗设备')
        let sysInfo = uni.getSystemInfoSync()
        if(sysInfo.platform === 'android'){
            return  searchProbeSync(true)
        } else if(sysInfo.platform === 'ios'){
            const beidouDeviceModule = uni.requireNativePlugin('PBeidouProbePlugin-BeidouDeviceModule')
            let res = beidouDeviceModule.searchProbeSync({'name': '搜索设备'})
            console.log('ios北斗设备返回',res)
			if(res == 'empty'){
				return {deviceList: []}
			} else{
				let arr = res.split(',')
				return {deviceList: arr}
			}
        
        }

    }

    /**
     * 链接北斗设备
     * @param deviceId 设备名称
     */
    connectProbe(deviceId){
        let sysInfo = uni.getSystemInfoSync()
        if(sysInfo.platform === 'android'){
            let res = connectProbeSync({deviceId:deviceId})
            this.isConnected = res.success;
            this.name = deviceId
            return res
        } else if(sysInfo.platform === 'ios'){
            const beidouDeviceModule = uni.requireNativePlugin('PBeidouProbePlugin-BeidouDeviceModule')
            let res = beidouDeviceModule.connectProbeSync({deviceId:deviceId})
            console.log('ios北斗设备连接返回',res)
			this.isConnected = ('success'== res);
			this.name = deviceId
			return res

        }

    }

    /**
     * 停止搜索设备
     */
    stopSearchProbe(){
        let sysInfo = uni.getSystemInfoSync()
        if(sysInfo.platform === 'android'){
            return stopSearchProbeSync()
        } else if(sysInfo.platform === 'ios'){
            const beidouDeviceModule = uni.requireNativePlugin('PBeidouProbePlugin-BeidouDeviceModule')
            let res = beidouDeviceModule.stopSearchProbeSync({'name': '停止搜索设备'})
            console.log('ios停止搜索设备返回',res)

        }

    }




    /**
     * 获取数据
     */
    getProbeData(store){

        let sysInfo = uni.getSystemInfoSync()
        if(sysInfo.platform === 'android'){
            this.data = getProbeDataSync()
            console.log('----数据----',this.data)
            if(this.data){
                this.isTransmitting = true;
                this.isPositioning = true;
            }
            const result = {

                latitude:this.data.latitude,
                longitude:this.data.longitude,
                altitude: this.data.altitude,
                power: this.data.power,
                fixStatus: this.data.fixStatus,
                accuracy: this.data.accuracy,
                altitudeCorr: this.data.altitudeCorr,
                nSatsInView: this.data.nSatsInView,
                nSatsInUse: this.data.nSatsInUse,
                time: this.data.time,
                speed: this.data.speed,
                bearing: this.data.bearing,
                mVerticalAccuracy: this.data.mVerticalAccuracy,
                hdop: this.data.hdop,
                vdop: this.data.vdop,
                pdop: this.data.pdop,
            };


            store.commit('SET_LOCATION_INFO', {
                type: 'BDTZ',
                source: 'BDTZ',
                ...result
            });
            return this.data
        }else if(sysInfo.platform === 'ios'){
            const beidouDeviceModule = uni.requireNativePlugin('PBeidouProbePlugin-BeidouDeviceModule')
            let res = beidouDeviceModule.getProbeDataSync({'name': '获取设备数据'})
            console.log('ios获取设备数据返回返回',res)
			let result = {
			    latitude: res.latitude,
			    longitude: res.longitude,
			    altitude: res.height,
			    power: res.electricity,
			    fixStatus: res.gpsLevelValue,
			    accuracy: res.Dxy,
			    altitudeCorr: res.altitudeExceptionValue,
			    nSatsInView: res.nSatsInView,
			    nSatsInUse: res.nSatsInUse,
			    time: res.UTC,
			    speed: res.speed,
			    bearing: res.bearing,
			    mVerticalAccuracy: res.Dz,
			    hdop: res.hdop,
			    vdop: res.vdop,
			    pdop: res.pdop,
			};
			this.data= result
			if(res){
			    this.isTransmitting = true;
			    this.isPositioning = true;
			}
			store.commit('SET_LOCATION_INFO', {
			    type: 'BDTZ',
			    source: 'BDTZ',
			    ...result
			});
			
        }


    }

    /**
     * 断开当前设备连接
     */
    disConnectProbe(){
        let sysInfo = uni.getSystemInfoSync()
        if(sysInfo.platform === 'android'){
            console.log('开始断开当前设备连接')
            let res = disConnectProbeSync()
            if(res){
                this.isConnected = false
                this.name = ""
                this.isTransmitting = false
                this.isPositioning = false
                this.data = null
            }
        }else if(sysInfo.platform === 'ios'){
            const beidouDeviceModule = uni.requireNativePlugin('PBeidouProbePlugin-BeidouDeviceModule')
            let res = beidouDeviceModule.disConnectProbeSync({'name': '断开设备连接'})
			console.log('ios断开设备连接返回',res)
			if(res == 'success'){
				this.isConnected = false
				this.name = ""
				this.isTransmitting = false
				this.isPositioning = false
				this.data = null
			}
        }
    }
}

// 导出类
export default RTK;