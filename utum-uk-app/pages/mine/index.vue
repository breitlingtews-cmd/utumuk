<template>
  <uni-nav-bar  status-bar  title="我的" >
    		<template v-slot:right>
          <view class="app-setting" @click="handleToSetting">
            <view class="iconfont icon-yingyongshezhi menu-icon"></view>
            <view style="font-size: 12px">设置</view>
          </view>
    		</template>
  </uni-nav-bar>
  <view class="mine-container" :style="{height: `${windowHeight}px`}">
    <!--顶部个人信息栏-->
    <view class="header-section">

      <view class="flex padding justify-between">
        <view class="flex align-center">
          <view v-if="!avatar" class="cu-avatar xl round bg-white">
            <view class="iconfont icon-pepple text-gray icon"></view>
          </view>
          <image v-if="avatar" @click="handleToAvatar" :src="avatar" class="cu-avatar xl round" mode="widthFix">
          </image>
          <view v-if="!name" @click="handleToLogin" class="login-tip">
            点击登录
          </view>
          <view v-if="name" @click="handleToInfo" class="user-info">
            <view class="u_title">
              用户名：{{ name }}
            </view>
          </view>
        </view>
        <view @click="handleToInfo" class="flex align-center">
          <text>个人信息</text>
          <view class="iconfont icon-right"></view>
        </view>
      </view>
    </view>

    <view class="content-section">
      <view class="mine-actions grid col-4 text-center">
        <view class="action-item" @click="handleJiaoLiuQun">
          <view class="iconfont icon-shuiqijiaoliuqun text-pink icon"></view>
          <text class="text">交流群</text>
        </view>
        <view class="action-item" @click="handleBuilding">
          <view class="iconfont icon-zaixiankefu text-blue icon"></view>
          <text class="text">在线客服</text>
        </view>
        <view class="action-item" @click="handleFeedBack">
          <view class="iconfont icon-shequ text-mauve icon"></view>
          <text class="text">反馈社区</text>
        </view>
        <view class="action-item" @click="handleBuilding">
          <view class="iconfont icon-icon text-green icon"></view>
          <text class="text">点赞我们</text>
        </view>
      </view>

      <view class="menu-list">
        <view class="list-cell list-cell-arrow" @click="handleToEditInfo">
          <view class="menu-item-box">
            <view class="iconfont icon-bianjiziliao menu-icon"></view>
            <view>编辑资料</view>
          </view>
        </view>
<!--        <view class="list-cell list-cell-arrow" @click="handleHelp">
          <view class="menu-item-box">
            <view class="iconfont icon-help menu-icon"></view>
            <view>常见问题</view>
          </view>
        </view> -->
		<view class="list-cell list-cell-arrow" @click="handleManual">
		  <view class="menu-item-box">
		    <view class="iconfont icon-yonghushouce menu-icon"></view>
		    <view>用户手册</view>
		  </view>
		</view>
        <!-- #ifdef APP-PLUS -->
        <view class="list-cell list-cell-arrow" @click="handleToSync">
          <view class="menu-item-box">
            <view class="iconfont icon-tongbushuju menu-icon"></view>
            <view>同步数据</view>
          </view>
        </view>
        <!-- #endif -->
<!--        <view class="list-cell list-cell-arrow" @click="handleToSetting">-->
<!--          <view class="menu-item-box">-->
<!--            <view class="iconfont icon-yingyongshezhi menu-icon"></view>-->
<!--            <view>应用设置</view>-->
<!--          </view>-->
<!--        </view>-->
        <!-- #ifdef APP-PLUS -->
    		<view class="list-cell list-cell-arrow" @click="bdProbe">
    		  <view class="menu-item-box">
    		    <view class="iconfont icon-beidouqixing menu-icon"></view>
    		    <view>北斗探针连接</view>
    		  </view>
    		</view>
        <!-- #endif -->
        <view class="list-cell list-cell-arrow" @click="handleAbout">
          <view class="menu-item-box">
            <view class="iconfont icon-guanyuwomen menu-icon"></view>
            <view>关于我们</view>
          </view>
        </view>
      </view>

      <view  class="cu-list menu exitBtn">
        <view class="cu-item item-box">
          <view class="content text-center" @click="handleLogout">
            <text class="text-black">退出登录</text>
          </view>
        </view>
      </view>
    </view>


  </view>
  <view>
    <uni-popup ref="popup" type="dialog">
      <uni-popup-dialog   mode="input" title="反馈信息" value=""
                        placeholder="请输入内容" @confirm="feedbackInputConfirm">

      </uni-popup-dialog>
    </uni-popup>
  </view>
  <view>
  <uni-popup ref="message" type="message">
    <uni-popup-message :type="msgType" :message="messageText" :duration="2000"></uni-popup-message>
  </uni-popup>
  </view>

 <view>
	  <uni-popup ref="exitPopup" type="dialog">
	    <uni-popup-dialog type="info" cancelText="关闭" confirmText="退出"
	                      title="通知" content="确定注销并退出系统吗"
	    				  @confirm="dialogConfirm"
	                      @close="dialogClose">
	    </uni-popup-dialog>
	  </uni-popup>
  </view>
</template>

<script setup>
  import storage from '@/utils/storage'
  import {addFeedback} from '@/api/system/feedback'
  import store from '@/store'
  import { ref } from "vue";
  import config from '@/config.js'
  const name=store.state.user.name;
  const version= config.appInfo.version;
  const avatar=ref(store.state.user.avatar);
  const windowHeight=ref(uni.getSystemInfoSync().windowHeight - 50 - uni.getSystemInfoSync().statusBarHeight);
  const popup = ref(null);
  const exitPopup = ref(null);
  const message = ref(null);
  const msgType = ref('success');
  const messageText = ref('');

  uni.$on('refresh', () => {
      avatar.value=store.state.user.avatar;
  }) 
  
  console.log(avatar.value)
  
  function handleToInfo() {
	  uni.navigateTo({
	  	url: '/pages/mine/info/index'
	  });
  };
  function handleToEditInfo() {
	  uni.navigateTo({
	  	url: '/pages/mine/info/edit'
	  });
  };
  function handleToSetting() {
	  uni.navigateTo({
	  	url: '/pages/mine/setting/index'
	  });
  };
  function handleToSync() {
	  uni.navigateTo({
	  	url: '/pages/mine/sync/index'
	  });
  };
  function handleToLogin() {
	  uni.reLaunch({
	  	url: '/pages/login'
	  });
  };
  function handleToAvatar() {
	  uni.navigateTo({
	  	url: '/pages/mine/avatar/index'
	  });
  };
  
  function bdProbe() {

    let sysInfo = uni.getSystemInfoSync()
    if(sysInfo.platform === 'android'){
      uni.navigateTo({
        url: '/pages/mine/bdProbe/RTKindex'
      });
    }else if(sysInfo.platform === 'ios'){

      uni.navigateTo({
        url: '/pages/mine/bdProbe/RTKindex'
      });
    }




  };

  function dialogClose() {
  	//console.log('点击关闭')
  };
  function handleHelp() {
	  uni.navigateTo({
	  	url: '/pages/mine/help/index'
	  });
  };
  function handleManual(){
    uni.navigateTo({
      url: '/pages/mine/manual/index'
    });
  }
  function handleAbout() {
	  uni.navigateTo({
	  	url: '/pages/mine/about/index'
	  });
  };
  function handleJiaoLiuQun() {
	  uni.showToast({
	    title: 'QQ群：133713780',
	    mask: false,
		icon:"none",
	    duration: 1000
	  });
  };
  function handleBuilding() {
	  uni.showToast({
	    title: '模块建设中~',
	    mask: false,
		icon:"none",
	    duration: 1000
	  });
  }

  function handleFeedBack() {
    popup.value.open()

  }

  function feedbackInputConfirm(val){
    console.log('输入反馈内容',val)
    if(!val||!val.trim()){
      msgType.value = 'warn'
      messageText.value = `请输入反馈内容`
      message.value.open()
    } else {
      addFeedback({content:val}).then((res)=>{
        if(res.code == 200) {
          popup.value.close()
          msgType.value = 'success'
          messageText.value = `您的反馈已提交，我们会尽快处理`
          message.value.open()
        } else {
          popup.value.close()
          msgType.value = 'error'
          messageText.value = `反馈失败请稍后再试`
          message.value.open()
        }
      })



    }

  }

  function jumpAppSet(){
    handleToSetting()
  }


  function handleLogout() {
    exitPopup.value.open();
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
  }

</script>

<style lang="scss">
.app-setting{
  //background-color: #00AAFF;
  display: flex;
  color: #000000;
  flex-direction: row;
  justify-content: center;
  align-items: center;
  border-radius: 5px;
  font-size: 12px;
}
.exitBtn{
  margin: 15px 15px;

}
  page {
    background-color: #f5f6f7;
  }

  .mine-container {
    width: 100%;
    height: 100%;


    .header-section {
      padding: 15px 15px 45px 15px;
      background-color: #f35b72;
      color: white;

      .login-tip {
        font-size: 18px;
        margin-left: 10px;
      }

      .cu-avatar {
        border: 2px solid #eaeaea;

        .icon {
          font-size: 40px;
        }
      }

      .user-info {
        margin-left: 15px;

        .u_title {
          font-size: 18px;
          line-height: 30px;
        }
      }
    }

    .content-section {
      position: relative;
      top: -50px;

      .mine-actions {
        margin: 15px 15px;
        padding: 20px 0px;
        border-radius: 8px;
        background-color: white;

        .action-item {
          .icon {
            font-size: 28px;
          }

          .text {
            display: block;
            font-size: 13px;
            margin: 8px 0px;
          }
        }
      }
    }
  }
</style>
