<template>
  <view class="setting-container" :style="{height: `${windowHeight}px`}">
    <view class="menu-list">
      <view class="list-cell" >
        <view class="menu-item-box">
          <view class="setting-item-left">
            <view class="iconfont icon-lixianmoshi menu-icon"></view>
            <view>离线模式</view>
          </view>
          <view class="setting-item-right">
            <switch color="#F23F58" :checked="offlinePatternValue" @change="offlinePattern"/>
          </view>
        </view>
      </view>

      <view class="list-cell" >
        <view class="menu-item-box">
          <view class="setting-item-left">
            <view class="iconfont icon-zidongshangchuan menu-icon"></view>
            <view>照片自动上传</view>
          </view>
          <view class="setting-item-right">
            <switch color="#F23F58" :checked="imageAutoUploadValue" @change="imageAutoUpload"/>
          </view>
        </view>
      </view>

      <view class="list-cell" >
        <view class="menu-item-box">
          <view class="setting-item-left">
            <view class="iconfont icon-zidongshangchuan menu-icon"></view>
            <view>视频自动上传</view>
          </view>
          <view class="setting-item-right">
            <switch color="#F23F58" :checked="videoAutoUploadValue" @change="videoAutoUpload"/>
          </view>
        </view>
      </view>

      <view class="list-cell" >
        <view class="menu-item-box">
          <view class="setting-item-left">
            <view class="iconfont icon-shijian menu-icon"></view>
            <view>视频时长限制</view>
          </view>
          <view class="setting-item-right">
<!--            <text>{{videoTimeLimit}}s</text>-->
            <input type="number" style="width: 50px"  v-model="videoTimeLimit"/><text>s</text>
          </view>
        </view>
      </view>

      <view class="list-cell" >
        <view class="menu-item-box">
          <view class="setting-item-left">
            <view class="iconfont icon-compress-video menu-icon"></view>
            <view>视频是否压缩</view>
          </view>
          <view class="setting-item-right">
            <switch color="#F23F58" :checked="compressVideo" @change="videoCompress"/>
          </view>
        </view>
      </view>

      <view class="list-cell list-cell-arrow" @click="handleToPwd">
        <view class="menu-item-box">
          <view class="iconfont icon-password menu-icon"></view>
          <view>修改密码</view>
        </view>
      </view>
      <view class="list-cell list-cell-arrow" @click="handleToUpgrade">
        <view class="menu-item-box">
          <view class="iconfont icon-refresh menu-icon"></view>
          <view>检查更新</view>
        </view>
      </view>
<!--      <view class="list-cell list-cell-arrow" @click="handleCleanTmp">-->
<!--        <view class="menu-item-box">-->
<!--          <view class="iconfont icon-clean-o menu-icon"></view>-->
<!--          <view>清理缓存</view>-->
<!--        </view>-->
<!--      </view>-->
    </view>
    <view class="cu-list menu">
      <view class="cu-item item-box">
        <view class="content text-center" @click="handleLogout">
          <text class="text-black">退出登录</text>
        </view>
      </view>
    </view>
  </view>
  <view>
  	  <uni-popup ref="popup" type="dialog">
  	    <uni-popup-dialog type="info" cancelText="关闭" confirmText="退出"
  	                      title="通知" content="确定注销并退出系统吗" 
  	    				  @confirm="dialogConfirm"
  	                      @close="dialogClose">
  	    </uni-popup-dialog>
  	  </uni-popup>
  </view>
</template>

<script setup>
  import { ref, onMounted,watch} from "vue";
  import store from '@/store'
  import app_upgrade from '@/uni_modules/app-upgrade/js_sdk/index.js'
  import {
    listConfig
  } from "@/api/home/sysconfig";

  import config from '@/config.js'
  const windowHeight=ref(uni.getSystemInfoSync().windowHeight) ;
  const popup = ref(null);
  const offlinePatternValue = ref(store.state.settings.offline)
  const imageAutoUploadValue = ref(store.state.settings.imageAutoUpload)
  const videoAutoUploadValue = ref(store.state.settings.videoAutoUpload)
  const compressVideo = ref(store.state.settings.videoCompress)
  /**
   * 视频时长限制
   */
  const videoTimeLimit = ref(store.state.settings.videoTimeLimit);

  onMounted(() => {

    console.log('store.state.settings.offline',store.state.settings.offline)
    console.log('store.state.settings.imageAutoUpload',store.state.settings.imageAutoUpload)
    console.log('store.state.settings.videoAutoUpload',store.state.settings.videoAutoUpload)
    console.log('store.state.settings.videoCompress',store.state.settings.videoCompress)
    console.log('store.state.settings.videoTimeLimit',store.state.settings.videoTimeLimit)

  })


  function offlinePattern(event){
    offlinePatternValue.value = event.detail.value
    store.commit('SET_OFFLINE', event.detail.value)
  }


  function imageAutoUpload(event){
    imageAutoUploadValue.value = event.detail.value
    store.commit('SET_IMAGE_AUTO_UPLOAD', event.detail.value)
  }

  function videoAutoUpload(event){
    videoAutoUploadValue.value = event.detail.value
    store.commit('SET_VIDEO_AUTO_UPLOAD', event.detail.value)
  }

  function videoCompress(event){
    compressVideo.value = event.detail.value
    store.commit('SET_VIDEO_COMPRESS', event.detail.value)
  }

  // function videoTimeLimitChange(e){
  //   console.log('视频时间数值',e)
  //   videoTimeLimit.value = e.target.value
  //   store.commit('SET_VIDEO_TIME_LIMIT', e.target.value)
  // }

  watch(videoTimeLimit, (newValue, oldValue) => {
     console.log('视频时间数值变化',newValue)
      videoTimeLimit.value = newValue
      store.commit('SET_VIDEO_TIME_LIMIT', newValue)
  })

  
  function handleToPwd() {
	  uni.navigateTo({
	  	url: '/pages/mine/pwd/index'
	  });
  };
  
  function handleToUpgrade() {
	  // uni.showToast({
	  //   title: '模块建设中~',
	  //   mask: false,
	  // 	icon:"none",
	  //   duration: 1000
	  // });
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
          uni.showToast({
            title:'当前已是最新版',
            icon:'none'
          })
        }
      } else {
        uni.showToast({
          title:'当前已是最新版',
          icon:'none'
        })
      }
    },1)

  };
  
  function handleCleanTmp() {
    uni.showToast({
      title: '模块建设中~',
      mask: false,
    	icon:"none",
      duration: 1000
    });
  };
  function handleLogout() {
  	  popup.value.open();
  };
  function dialogConfirm() {
  	//console.log('----------------点击确认------------')


    if(store.state.settings.offline){
      store.dispatch('LogOutOffLine').then(() => {
        //清除当前store的项目信息
        store.dispatch('clearProject')
        uni.reLaunch({
          url: '/pages/login'
        });
      })
    } else {
      store.dispatch('LogOut').then(() => {
        //清除当前store的项目信息
        store.dispatch('clearProject')
        uni.reLaunch({
          url: '/pages/login'
        });
      })
    }



  };
  function dialogClose() {
  	//console.log('点击关闭')
  };
</script>

<style lang="scss" scoped>
  .page {
    background-color: #f8f8f8;
  }

  .item-box {
    background-color: #FFFFFF;
    margin: 30rpx;
    display: flex;
    flex-direction: row;
    justify-content: center;
    align-items: center;
    padding: 10rpx;
    border-radius: 8rpx;
    color: #303133;
    font-size: 32rpx;
  }
  .setting-item-left{
    width: 50%;
    display: flex;
    flex-direction: row;
    justify-content: start;
    align-content: center;
    align-items: center;

  }
  .setting-item-right{
    width: 50%;
    display: flex;
    flex-direction: row;
    justify-content: end;
    align-items: center;

  }
  .uni-input{
    width: 50rx;
  }

  :deep(uni-switch .uni-switch-input:before){
    background-color: #F23F58;
  }
</style>
