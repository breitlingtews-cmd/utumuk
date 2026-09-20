<template>
  <view class="about-container">
    <view class="header-section text-center">
      <image style="width: 150rpx;height: 150rpx;" src="/static/logo200.png" mode="widthFix">
      </image>
      <uni-title type="h2" title="优勘移动端"></uni-title>
      <view class="company-name">武汉优土优木科技有限公司</view>
    </view>

    <view class="content-section">
      <view class="menu-list">
        <view class="list-cell list-cell-arrow">
          <view class="menu-item-box">
            <view>版本信息</view>
            <view class="text-right">v{{ version }}</view>
          </view>
        </view>
        <view class="list-cell list-cell-arrow">
          <view class="menu-item-box">
            <view>官方邮箱</view>
            <view class="text-right">utum@utum.cn</view>
          </view>
        </view>
        <view class="list-cell list-cell-arrow">
          <view class="menu-item-box">
            <view>服务热线</view>
            <view class="text-right">027-5976-4518</view>
          </view>
        </view>
        <view class="list-cell list-cell-arrow">
          <view class="menu-item-box">
            <view>公司网站</view>
            <view class="text-right">
              <uni-link :href="url" :text="url" showUnderLine="false"></uni-link>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="copyright">
      <view>Copyright &copy; 2023 武汉优土优木科技有限公司 All Rights Reserved.</view>
    </view>
  </view>
</template>

<script setup>
	import {onHide, onShow, onUnload} from "@dcloudio/uni-app";
	import {computed, onMounted, ref, watch} from "vue";
	import config from '@/config.js'
	const url=config.appInfo.site_url;
	const version = ref('');
	
	// 获取应用版本信息
	const getAppVersion = () => {
		// #ifdef APP-PLUS
		// 获取manifest.json中的versionName
		const systemInfo = uni.getSystemInfoSync();
		const appVersionInfo = plus.runtime.version;
		version.value = appVersionInfo;
		// #endif
		
		// #ifndef APP-PLUS
		// 非APP环境使用config中的版本
		version.value = config.appInfo.version;
		// #endif
	}
	
	onMounted(() => {
		getAppVersion();
	})
	
	onShow(()=>{

	}) 
	 
	

  
</script>

<style lang="scss">
  page {
    background-color: #f8f8f8;
  }

  .copyright {
    margin-top: 50rpx;
    text-align: center;
    line-height: 60rpx;
    color: #999;
  }

  .header-section {
    display: flex;
    padding: 30rpx 0 0;
    flex-direction: column;
    align-items: center;
  }
  .company-name {
    margin-top: 8rpx;
    font-size: 26rpx;
    color: #666;
  }
</style>
