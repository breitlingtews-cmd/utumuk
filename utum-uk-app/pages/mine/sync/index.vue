<template>
<view class="container">
			<view class="button-list">
				
				<button :loading="dictLoading"  v-debounce  class="sync-button" @click="dictionarySynchronization">拉取字典数据</button>
				
			</view>
			<view class="button-list">
				<button v-debounce :loading="upadteLoading" class="sync-button" @click="surveyDataSynchronization">拉取云端数据</button>
			</view>
			<view class="button-list">
				<button v-debounce  class="sync-button" :disabled="uploadCacheDataDisabled" @click="uploadCacheData">上传缓存数据</button>
			</view>
			
			<view class="button-list">
				<button v-debounce  class="sync-button" :disabled="uploadCacheDataDisabled" @click="deleteCacheData">清除缓存数据</button>
			</view>
			
			<view class="button-list">
				<button v-debounce class="sync-button"  @click="uploadFileData">缓存照片视频</button>
			</view>

		</view>
		
		
		<!-- 输入框示例 -->
		<uni-popup ref="passwordDialog" type="dialog">
			<uni-popup-dialog ref="inputClose"   title="输入密码"  @confirm="dialogInputConfirm">
			<uni-easyinput  v-model="password" placeholder="请输入密码!" type="password" />	
			</uni-popup-dialog>
		</uni-popup>

		
</template>

<script setup lang="ts">
	import {
		onLoad,
		onShow
	} from "@dcloudio/uni-app";
	import {
		onMounted,
		ref
	} from "vue"
  import store from '@/store'

  import type {OfflineOperation,FileOperation} from '@/utils/synchronization'
  import synchronization from '@/utils/synchronization'

  import strUtils from "@/utils/strUtils";
  import offline from "../../../utils/offline";
  import {getNetworkOk} from "@/utils/network";



	const uploadCacheDataDisabled = ref(false)
	const uploadFileDataDisabled = ref(false)

  const upadteLoading = ref(false)
  const dictLoading = ref(false)

	onMounted(() => {
    refresh()
	})



  // 拉取字典数据
	const dictionarySynchronization = async () => {
    dictLoading.value = true
    let networkOk = await getNetworkOk();
    let offlineFlag = 0
    if(networkOk){
      if(store.state.settings.offline){
        offlineFlag = 1
        store.commit('SET_OFFLINE', false)
      }
      await offline.dictionarySynchronization();
      dictLoading.value = false
      // 恢复离线模式

      uni.showToast({
        title: '字典拉取成功',
        icon: 'success',
        duration: 1000
      })
      if(offlineFlag == 1){
        store.commit('SET_OFFLINE', true)
      }
    }
	}

	// 拉取云端数据
	const surveyDataSynchronization = async () => {
    upadteLoading.value = true
	  // if(store.state.settings.offline){
	  //   uni.showToast({
    //     title: '请先关闭离线模式',
    //     icon: 'none',
    //     duration: 1000
    //   })
    //   upadteLoading.value = false
    //   return;
    // }
    let networkOk = await getNetworkOk();
    let offlineFlag = 0
    if(networkOk){

      if(store.state.settings.offline){
        offlineFlag = 1
        store.commit('SET_OFFLINE', false)
      }
      uni.showLoading({
        title: '拉取数据中,请稍后...',
        mask: true
      });

      let projectId = store.state.project.projectId;

      /**
       * 先判断是否有db  如果没有db先创建db
       */
      let dbIsExist = await offline.projectDbIsExist(projectId);

      if(!dbIsExist){
        await offline.initProjectDb(projectId);
      }

      /**
       * 判断是否有缓存数据待上传
       */

      let hasOfflineDataOrFile = synchronization.hasOfflineDataOrFile();
      console.log('有无缓存',hasOfflineDataOrFile)

      // 不存在缓存数据或文件
      if(!hasOfflineDataOrFile){
        /**
         * 加载云端数据
         */
        await offline.initProjectData();
        uni.showToast({
          title: "同步成功！",
          icon: "success",
          duration: 2000
        })
        // 恢复离线模式
        if(offlineFlag == 1){
          store.commit('SET_OFFLINE', true)
        }
      }else {
        uni.showToast({
          title: "项目尚有缓存数据或文件，请先上传或删除",
          icon: "none",
          duration: 2000
        })
      }

      uni.hideLoading()
      upadteLoading.value = false
    }else {
      uni.showToast({
        title: "当前无网络连接",
        icon: "error",
        duration: 1500
      })
      upadteLoading.value = false
    }

  }

  // 上传离线数据
	const uploadCacheData = async () => {

    uni.showModal({
      title: '提示',
      content: '是否上传离线缓存记录?',
      confirmText: '确定',
      cancelText: '取消',
      success: async function (res) {
        if (res.confirm) {
          uni.showLoading({
            title: '正在上传离线数据...',
            mask: true
          });
          if(checkAuthorization()){
            await synchronization.handleOfflineOperationList();
            refresh()
          }
          uni.hideLoading()
          uni.showToast({
            title: '同步离线成功',
            icon: 'success',
            duration: 1000
          })
        } else if (res.cancel) {
          // 用户点击取消按钮后的处理
          uni.showToast({
            title: '已取消上传',
            icon: 'none'
          });
        }
      }
    });

	}
	

	// 上传缓存照片视频
	const uploadFileData = async () => {
    uni.navigateTo({
      url:"/pages/mine/sync/filedata/index"
    })

	}

	//清除缓存操作列表
	const deleteCacheData = async () => {

    uni.showModal({
      title: '提示',
      content: '此操作将删除离线缓存记录, 是否继续?',
      confirmText: '确定',
      cancelText: '取消',
      success: async function (res) {
        if (res.confirm) {
          uni.showLoading({
            title: '正在清除缓存...',
            mask: true
          });
          // 清除缓存
          await synchronization.deleteCacheData()
          // 加载云端数据
          let networkOk = await getNetworkOk();
          let offlineFlag = 0
          if(networkOk){
            // 关闭离线模式拉取数据
            if(store.state.settings.offline){
              offlineFlag = 1
              store.commit('SET_OFFLINE', false)
            }
            await offline.initProjectData();
            // 恢复离线模式
            if(offlineFlag == 1){
              store.commit('SET_OFFLINE', true)
            }
          }
          uni.hideLoading()
          refresh()
          uni.showToast({
            title: '清除缓存成功',
            icon: 'success',
            duration: 1000
          })
        } else if (res.cancel) {
          // 用户点击取消按钮后的处理
          uni.showToast({
            title: '已取消删除',
            icon: 'none'
          });
        }
      }
    });

	}
	
	
	const password = ref();
	
	
	const dialogInputConfirm = async () => {

		
	}
	
	
	
	const passwordDialog = ref(null)
	const checkAuthorization = () => {
    return true
    // let authorization = store.state.user.token;
    let authorization = null;

    if(strUtils.isEmpty(authorization)){
      password.value = ""
      passwordDialog.value.open();
      return false;
    }else{
      return true;
    }
	}

	function refresh(){
    let projectId = store.state.project.projectId;
    let offlineOperations:Array<OfflineOperation> =  uni.getStorageSync(projectId + synchronization.projectOfflineOperationSuffix);
    let fileOperations:Array<FileOperation> =  uni.getStorageSync(projectId + synchronization.projectFileOperationSuffix);
    uploadCacheDataDisabled.value = (strUtils.isEmpty(offlineOperations as any) || offlineOperations.length == 0);
    uploadFileDataDisabled.value = (strUtils.isEmpty(fileOperations as any) || fileOperations.length == 0);
	}

	
</script>

<style scoped lang="scss">
.container{
  padding-top: 24rpx;
}
	.button-list{
    width: 100%;

    margin-top: 10rpx;
    //margin-right: 15rpx;
    //margin-left: 15rpx;
    margin-bottom: 10rpx;
  }

		
</style>
