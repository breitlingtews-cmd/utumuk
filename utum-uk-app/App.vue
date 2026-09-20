<script>
import {getNetworkOk} from "@/utils/network";
import store from '@/store'
import storage from '@/utils/storage'
import constant from '@/utils/constant'
import app_upgrade from '@/uni_modules/app-upgrade/js_sdk/index.js'
import {
  listConfig
} from "@/api/home/sysconfig";

import config from '@/config.js'

let tryNet = 0; // 记录尝试的次数
const MAX_TRY_NET = 40;
	export default {
		onLaunch: async function () {
      console.log('App Launch')
      // 设置App不允许横屏
      // #ifdef APP-PLUS
      plus.screen.lockOrientation("portrait-primary")
      // #endif
      //开启网络检测
      store.dispatch('startNetWorkUpdates');
      if(store.state.settings.offline && store.getters.token){
        uni.switchTab({
          url: '/pages/index'
        });
      } else {
        let sysInfo = uni.getSystemInfoSync()
        if(sysInfo.platform === 'android'){
          uni.showLoading({
            title: '加载中'
          });
          let timer = setInterval(async () => {
            let netOk = await getNetworkOk();
            // 有网络，非离线模式
            if (netOk) {
              // 检测更新
              app_upgrade(async (versionCode)=>{
                //查询是否更新
                console.log('当前应用版本号',versionCode);
               let updateRes =  await listConfig({configKey: 'system.app.android'})
                if (updateRes.code == 200 && updateRes.rows && updateRes.rows.length > 0) {
                  let path = config.fileUrl + updateRes.rows[0].configResource
                  let info = JSON.parse(updateRes.rows[0].remark)
                  console.log('最新应用信息',info)
                  if(info&&(info.versionCode>versionCode)){
                    console.log('应用需要更新')
                    //更新应用
                    return {
                      changelog: info.changelog,
                      status: 1, // 0 无新版本 | 1 有新版本
                      path: path // 新apk地址
                    }
                  } else {
                    console.log('应用不需要更新')
                    return {
                      changelog:'',
                      status:0, // 0 无新版本 | 1 有新版本
                      path:'' // 新apk地址
                    }
                  }
                } else {
                    return {
                      changelog:'',
                      status:0, // 0 无新版本 | 1 有新版本
                      path:'' // 新apk地址
                    }
                }
              })

              //隐藏加载框
              uni.hideLoading();
              // 用户授权网络后跳转默认登录页
              clearInterval(timer);
              if (store.getters.token) {
                store.dispatch('GetInfo').then(res => {
                  console.log(res);
                  uni.switchTab({
                    url: '/pages/index'
                  });
                })
              } else {
                uni.reLaunch({
                  url: '/pages/login'
                })
              }
            }
            tryNet++;
            if (tryNet > MAX_TRY_NET) {
              clearInterval(timer);
              uni.showModal({
                title: '提示',
                content: '系统检测到您的网络存在问题，请点击确定重启应用或离线模式',
                success: function (res) {
                  if (res.confirm) {
                    console.log('用户点击确定');
                    // #ifdef APP-PLUS
                    plus.runtime.restart();
                    // #endif
                    // #ifdef H5
                    window.location.replace();
                    // #endif
                  } else if (res.cancel) {
                    console.log('用户点击取消');
                    // 可以添加点击取消退出应用
                  }
                }
              });
            }
          }, 500);
        } else if(sysInfo.platform === 'ios'){
          console.log('苹果platform')
          uni.showLoading({
            title: '加载中'
          });
          let timer = setInterval(async () => {
            let netOk = await getNetworkOk();
            // 有网络，非离线模式
            console.log('苹果网络状态', netOk)
            if (netOk) {
              //隐藏加载框
              uni.hideLoading();
              // 用户授权网络后跳转默认登录页
              clearInterval(timer);
              if (store.getters.token) {
                store.dispatch('GetInfo').then(res => {
                  console.log(res);
                  uni.switchTab({
                    url: '/pages/index'
                  });
                })
              } else {
                uni.reLaunch({
                  url: '/pages/login'
                })
              }
            }
            tryNet++;
            if (tryNet > MAX_TRY_NET) {
              clearInterval(timer);
              uni.hideLoading();
              uni.showModal({
                title: '提示',
                content: '系统检测到您的网络存在问题，请点击确定重启应用或离线模式',
                success: function (res) {
                  if (res.confirm) {
                    console.log('用户点击确定');
                    // #ifdef APP-PLUS
                    plus.runtime.restart();
                    // #endif
                    // #ifdef H5
                    window.location.replace();
                    // #endif
                  } else if (res.cancel) {
                    console.log('用户点击取消');
                    // 可以添加点击取消退出应用
                  }
                }
              });
            }
          }, 500);
        }
      }
      console.log('设置初始同步时间',storage.get(constant.lastUpdateTime))
      // 设置初始同步时间
      if(!storage.get(constant.lastUpdateTime)){
        console.log("设置初始同步时间")
        store.commit('SET_LAST_UPDATE_TIME',new Date().getTime());
      }
    },
		onShow: function() {
			console.log('App Show')
      // app 状态栏高度页面增加margin
      uni.getSystemInfo({
        success: (e) => {
          console.log('系统信息:',e)
          let statusBar = 0
          let customBar = 0
          // #ifdef MP
          statusBar = e.statusBarHeight
          customBar = e.statusBarHeight + 45
          // #endif
          // #ifdef MP-WEIXIN
          statusBar = e.statusBarHeight
          // @ts-ignore
          const custom = wx.getMenuButtonBoundingClientRect()
          customBar = custom.bottom + custom.top - e.statusBarHeight
          // #endif

          // #ifdef MP-ALIPAY
          statusBar = e.statusBarHeight
          customBar = e.statusBarHeight + e.titleBarHeight
          // #endif
          // #ifdef APP-PLUS
          statusBar = e.statusBarHeight
          if (e.platform === 'android') {
            store.commit('SET_IOSANDROID', false)
            customBar = e.statusBarHeight + 50
          } else if (e.platform === 'ios') {
            store.commit('SET_IOSANDROID', true)
            customBar = e.statusBarHeight + 60
          }
          // #endif

          // #ifdef H5
          statusBar = 0
          customBar = e.statusBarHeight + 45
          // #endif

          // 这里你可以自己决定存放方式，建议放在store中，因为store是实时变化的

          store.commit('SET_STATUSBAR', statusBar)
          store.commit('SET_CUSTOMBAR', customBar)
          store.commit('SET_SYSINFO', e)

        }
      })
      // 1.系统自带定位
      // const appAuthorizeSetting = uni.getAppAuthorizeSetting()
      // console.log('系统位置权限',appAuthorizeSetting.locationAuthorized)
      // console.log('苹果精确位置权限',appAuthorizeSetting.locationReducedAccuracy)
      // uni.startLocationUpdate({
      //   type: 'wgs84',
      //   success: res => console.log('开启接收位置消息成功'),
      //   fail: err => console.error('开启接收位置消息失败：', err),
      //   complete: msg => console.log('调用开启接收位置消息 API 完成')
      // })
      // uni.onLocationChange(this.reciveDeviceLocationChange)
      // uni.offLocationChange(this.reciveDeviceLocationChange)
	  

		
		
	   

		},
		onHide: function() {
			console.log('App Hide')
      // uni.offLocationChange(this.reciveDeviceLocationChange)
      // store.dispatch('stopNetWorkUpdates');
		},
    methods: {
		  getLocation() {
          uni.getLocation({
            type: 'wgs84',
            success: (res) => {
              console.log('获取位置成功',res)
              store.commit('SET_LOCATION_INFO',{type:'wgs84',source:'gps',...res})
            },
            fail: (err) => {
              console.log('获取位置失败',err)
            }
          })
        },
      reciveDeviceLocationChange (result) {
        console.log('location change',result)
        store.commit('SET_LOCATION_INFO',{type:'wgs84',source:'gps',...result})
      }
    }
	}
</script>

<style lang="scss">
  @import '@/static/scss/index.scss';
  @import '@/static/scss/main.css'
</style>
