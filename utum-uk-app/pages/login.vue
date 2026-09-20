<template>
	<view class="normal-login-container">
		<view class="logo-content align-center justify-center flex">
			<image :src="logo" mode="aspectFit" >
			</image>
			<text class="title">优勘</text>
		</view>
		<view class="login-form-content">
			<view class="input-item flex align-center">
				<view class="iconfont icon-yonghu icon"></view>
				<input v-model="loginForm.username" class="input" type="text" placeholder="请输入账号" maxlength="30" />
			</view>
			<view class="input-item flex align-center">
				<view class="iconfont icon-password icon"></view>
				<input v-model="loginForm.password" :type="showPassword ? 'text' : 'password'" class="input password-input" placeholder="请输入密码" maxlength="20" />
				<uni-icons
					:type="showPassword ? 'eye-slash-filled' : 'eye-filled'"
					size="20"
					color="#999"
					class="password-toggle"
					@click="showPassword = !showPassword"
				/>
			</view>
			<view class="input-item flex align-center" style="width: 60%;margin: 0px;" v-if="captchaEnabled">
				<view class="iconfont icon-yanzhengyanzhengma icon"></view>
				<input v-model="loginForm.code" type="number" class="input" placeholder="请输入验证码" maxlength="4" />
				<view class="login-code">
					<image :src="codeUrl" @click="getCode" class="login-code-img"></image>
				</view>
			</view>
			<view class="action-btn">
				<button v-debounce @click="handleLogin" class="login-btn cu-btn block bg-blue lg round" style="background: #F23F58;color: white">登录</button>
        <!-- #ifdef APP-PLUS -->
        <button v-debounce @click="cropWeChatLogin" v-show="weChatEnabled" class="cropwechat-btn cu-btn block bg-blue lg round" style="background: #3875C6;color: white">企业微信</button>
        <button v-debounce @click="cropWeChatQrCodeLogin" v-show="weChatEnabled" class="cropwechat-btn cu-btn block bg-blue lg round" style="background: #c638b3;color: white">二维码登录</button>
				<button v-debounce @click="handleOffline" class="offline-btn cu-btn block  lg round" style="background: grey;color: white">离线进入</button>
        <!-- #endif -->
			</view>
		</view>

		<view class="xieyi text-center">
			<text class="text-grey1">登录即代表同意</text>
			<text @click="handleUserAgrement" class="text-blue">《用户协议》</text>
			<text @click="handlePrivacy" class="text-blue">《隐私协议》</text>
			<!--			<uk-image-video-input :fileds="{-->
			<!--		  workType:'测试类型',-->
			<!--		  drillHoleCode:'测试钻孔',-->
			<!--		  userName:'PXP',-->
			<!--		  projectName:'测试工程123'-->
			<!--	  }" :cameraType="['watermark','file']"></uk-image-video-input>-->

			<!--			<uni-list-item clickable v-for="item in bluetoothList" @click="connetBlue(item.value , item.name)"-->
			<!--				:title="item.name"></uni-list-item>-->
			<!-- store 中获取定位信息 -->
	<!-- 		<view>Longitude: {{ location.longitude }}</view>
			<view>Latitude: {{ location.latitude }}</view>
			<view>Altitude: {{ location.altitude }}</view>
			<view>Accuracy: {{ location.accuracy }}</view>
			<view>Altitude Accuracy: {{ location.altitudeAccuracy }}</view>
			<view>Heading: {{ location.heading }}</view>
			<view>Speed: {{ location.speed }}</view>
			<view>Address: {{ location.address }}</view>
			<view>Source: {{ location.source }}</view>
			<view>Type: {{ location.type }}</view> -->
		</view>

    <!-- 弹窗-->
    <uni-popup ref="popup" type="center" :animation="true" @maskClick="popUpClick">
      <div class="wwLogin_qrcode_box">
<!--        <VueQrcode  :value="auth2Url" width="192" :color="qrCodeColor"></VueQrcode>-->
        <ikun-qrcode
            width="200"
            height="200"
            unit="px"
            :color="qrCodeColor"
            :data="auth2Url"
        />
        <div v-show="auth2QrCodeState === 1" class="wwLogin_qrcode_tips"><div  class="wwLogin_qrcode_tips_cnt">
          <img  src="https://wwcdn.weixin.qq.com/node/wework/images/IconWarn.ebf07b08cd.svg" class="wwLogin_qrcode_tips_icon">
          <h4 >已扫码</h4>
        </div>
        </div>
        <div v-show="auth2QrCodeState === 2" class="wwLogin_qrcode_tips"><div  class="wwLogin_qrcode_tips_cnt">
          <img src="https://wwcdn.weixin.qq.com/node/wework/images/IconWarn.ebf07b08cd.svg" class="wwLogin_qrcode_tips_icon">
          <h4 >二维码已过期</h4> <a @click="cropWeChatQrCodeLogin()"  href="javascript:;">刷新</a>
        </div>
        </div>
        <div v-show="auth2QrCodeState === 3" class="wwLogin_qrcode_tips"><div  class="wwLogin_qrcode_tips_cnt">
          <img  src="https://wwcdn.weixin.qq.com/node/wework/images/IconWarn.ebf07b08cd.svg" class="wwLogin_qrcode_tips_icon">
          <h4 >已授权</h4>
        </div>
        </div>
      </div>

    </uni-popup>
	</view>
</template>

<script setup>
  import VueQrcode from 'vue-qrcode'
	import ukImageVideoInputVue from '@/components/uk-image-video-input/uk-image-video-input.vue'
	import BluetoothManager from '@/public/common/bluetooth.js'
  import IkunQrcode from '@/uni_modules/ikun-qrcode/components/ikun-qrcode/ikun-qrcode.vue'
	import {
		getCodeImg
	} from '@/api/login_bak'
  import {
    computed,
    onMounted,
    ref, watch
  } from "vue";
	import user from '@/store/modules/user'
	import config from '@/config.js'
	import store from '@/store'
  import {
    listConfig
  } from "@/api/home/sysconfig";
  //引入微信登录
  import { cropWeChatLoginSync } from "@/uni_modules/p-crop-wechat"
  import { getAuth2Url ,getAuth2LoginState} from "@/api/login"

  import {encrypt} from "@/utils/jsencrypt.js";

	const codeUrl = ref("");
	const captchaEnabled = ref(true);
	const showPassword = ref(false);
	const globalConfig = ref(config);
	const logo = ref(null);

  const weChatEnabled = ref(false)
	const loginForm = ref({
    type:3,
		username: "",
		password: "",
		code: "",
		uuid: '',
    state:'',
    userId:''
	});
	const qrCodeColor = ref('#000000')
  const popup = ref(null);
	// 隐私协议
	function handlePrivacy() {
		let site = globalConfig.value.appInfo.agreements[0];
		uni.navigateTo({
			url: `/pages/common/webview/index?title=${site.title}&url=${site.url}`
		});
	};
	// 用户协议
	function handleUserAgrement() {
		let site = globalConfig.value.appInfo.agreements[1]
		uni.navigateTo({
			url: `/pages/common/webview/index?title=${site.title}&url=${site.url}`
		});
	};

	// 获取图形验证码
	function getCode() {
		getCodeImg().then(res => {
			// console.log(res);
			captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled
			if (captchaEnabled.value) {
				codeUrl.value = 'data:image/gif;base64,' + res.img
				loginForm.value.uuid = res.uuid
			}
		})
	};

	//离线进入
  async function handleOffline(){
    if(store.state.user.token){
      uni.showLoading({
        title: '离线进入...'
      })
      // 离线进入自动开启离线模式
      store.commit('SET_OFFLINE', true)
      uni.switchTab({
        url: '/pages/index',
        complete: () => {
          uni.hideLoading()
        }
      });
    } else {
      uni.showModal({
        title: '提示',
        content: '系统检测到您没有登录记录，请先登录',
        success: function (res) {
          if (res.confirm) {
            console.log('用户点击确定');
          } else if (res.cancel) {
            console.log('用户点击取消');
            // 可以添加点击取消退出应用
          }
        }
      });
    }

  }

	async function handleLogin() {
		if (loginForm.value.username === "") {
			uni.showToast({
				title: '请输入您的账号',
        icon: 'error',
				mask: false,
				duration: 1000
			});
			//this.$modal.msgError("请输入您的账号")
		} else if (loginForm.value.password === "") {
			uni.showToast({
				title: '请输入您的密码',
        icon: 'error',
				mask: false,
				duration: 1000
			});
			//this.$modal.msgError("请输入您的密码")
		} else if (loginForm.value.code === "" && captchaEnabled.value) {
			uni.showToast({
				title: '请输入验证码',
        icon: 'error',
				mask: false,
				duration: 1000
			});
			//this.$modal.msgError("请输入验证码")
		} else {
			// uni.showToast({
			//   title: '登录中，请耐心等待...',
			//   mask: false,
			//   duration: 1000
			// });
			//this.$modal.loading("登录中，请耐心等待...")
			pwdLogin()
		}
	};
	// 密码登录
	async function pwdLogin() {
		/* this.$modal.closeLoading() */
		//显示加载框
		uni.showLoading({
			title: '登录中...'
		})

    let isStrongPwd = await isStrongPassword(loginForm.value.password)

    let parmas= {...loginForm.value,password: encrypt(loginForm.value.password)}

    console.log('登录参数',parmas);

		store.dispatch('Login', parmas).then(() => {
			uni.hideLoading();
			loginSuccess({isStrongPwd: isStrongPwd})
			//隐藏加载框
		}).catch((err) => {
			console.log(err);
			if (captchaEnabled.value) {
				getCode()
			}
		})
		

	
	};

	function loginSuccess(result = {}) {

		// 设置用户信息
		store.dispatch('GetInfo').then(res => {

			console.log(res);
		  let isStrongPwd = result.isStrongPwd !== undefined ? result.isStrongPwd : true
		  // 设置强密码状态到store
		  store.commit('SET_STRONG_PWD', isStrongPwd)
			uni.switchTab({
				url: '/pages/index',
        success: () => {
          uni.showToast({
            title: '登录成功',
            duration: 2000
          });
			},
			});
		})
	}

	getCode();



	// const bluetoothList = ref([])
	//
	// const connectedDevice = ref(null);
	// const receivedValue = ref('');
	//
	// const bluetoothManager = new BluetoothManager();

	//store中获取定位数据
	// const location = computed(() => store.state.location);	
	// // 需要定位时开启
	// store.dispatch('startLocationUpdates');
	
	// // 离开时关闭
	// store.dispatch('stopLocationUpdates');
	
	
	

	onMounted(() => {


		// bluetoothManager.discoveryDevices((device) => {
		// 	console.log('发现设备:', device);
		// 	// 检查设备是否已经在列表中
		// 	// if (device.name && !bluetoothList.value.some(item => item.value === device.value)) {
		// 		bluetoothList.value.push(device);
		// 	// }
		// });
    initLogo()
    initWeChatLoginEnabled()
	})
  const isOffline = computed(() => store.state.settings.offline)

  watch(()=>isOffline.value , (newValue, oldValue) => {
    console.log('登录页面监听离线状态',newValue)
    if(newValue){
      console.log('离线状态')
    } else {
      console.log('在线状态')
      //未登录状态
      if(!store.state.user.token){
        // 重启当前页面
        uni.reLaunch({
          url: '/pages/login'
        })
      }
    }
  })


	// const connetBlue = (id, name) => {
	// 	bluetoothManager.connDevice(id);
	//
	// 	bluetoothManager.startListenble()
	//
	// 	// 设置每5秒返回一次数据的回调
	// 	bluetoothManager.startDataReturnInterval((data) => {
	// 	    console.log('返回的数据:', data);
	// 	});
	// }

  //企业微信登录
   function cropWeChatLogin(){


     let sysInfo = uni.getSystemInfoSync()
     if(sysInfo.platform === 'android'){
       let res =  cropWeChatLoginSync( {
         AppId : 'wx20e548e69d0f4575',
         agentId: '1000347',
         schema: 'wwauth20e548e69d0f4575000347'
       })
       console.log('测试企业微信结果',res)
       if(res.success){
         if(!res.code||!res.code){
           uni.showToast({
             title: '请切换企业',
             icon: 'error',
             mask: false,
             duration: 2000
           });
           return
         }
         //执行登录操作
         uni.showLoading({
           title: '登录中...'
         })
         //设置移动端企业微信登录参数
         loginForm.value.code = res.code
         loginForm.value.type = 5
         store.dispatch('Login', loginForm.value).then(() => {
           uni.hideLoading();
           loginSuccess()
           //隐藏加载框
         }).catch((err) => {
           console.log(err);
         })

       } else {
         uni.showToast({
           title: res.msg,
           icon: 'error',
           mask: false,
           duration: 2000
         });
       }
     } else if(sysInfo.platform === 'ios'){
       let appid = plus.runtime.appid
       console.log('appid:',appid)
       const pCropWeChatModule = uni.requireNativePlugin('PCropWeChat-PCropWeChatModule');
       // 先注册
       let res =  pCropWeChatModule.registerCropWeChat({
         appid : 'wx20e548e69d0f4575',
         agentid: '1000347',
         schema: 'wwauth20e548e69d0f4575000347'}
       );
       // let res =  pCropWeChatModule.registerCropWeChat({
       //   appid : 'wwaabc6dd143c2a826',
       //   agentid: '1000011',
       //   schema: 'wwauthaabc6dd143c2a826000011'}
       // );

       console.log('企业微信注册结果:',res)
       // 登录
       let res2 =  pCropWeChatModule.loginCropWeChat();
       console.log('企业微信登录结果:',res2);
       //执行登录操作
       uni.showLoading({
         title: '登录中...'
       })
       //设置移动端企业微信登录参数
       loginForm.value.code = res2
       loginForm.value.type = 5
       store.dispatch('Login', loginForm.value).then(() => {
         uni.hideLoading();
         loginSuccess()
         //隐藏加载框
       }).catch((err) => {
         console.log(err);
       })
     }
  }



  //参数
  const auth2Url = ref("")
  const auth2QrCodeState = ref(0)
  const auth2State = ref("");
  const auth2UserId = ref("");
  //dark: '#bbbbbb'  '#363636'
  // const qrCodeColor = ref({ dark: '#363636', light: '#ffffffff' })

  let auth2Timer = null

  //移动端企业微信扫码登录
   function cropWeChatQrCodeLogin(){
     uni.showLoading({
       mask: true,
       title: '获取登录二维码'
     });
     auth2QrCodeState.value = 0
     getAuth2Url().then(res =>{
       console.log('登录授权返回auth2链接',res)
       uni.hideLoading()
       popup.value.open()
       auth2Url.value = res.url
       auth2State.value = res.state
       auth2Timer = setInterval(()=>getAuth2UrlLoginState(),2000)
       qrCodeColor.value = '#363636'
     })
   }

  // 获取当前登录二维码状态
  function getAuth2UrlLoginState(){
    let params = {
      state: auth2State.value
    }
    getAuth2LoginState(params).then(res => {
      console.log('状态返回',res)
      if(res.code === 200){
        auth2QrCodeState.value = res.data.qrcodeState
        auth2UserId.value = res.data.userId
        auth2State.value = res.data.state
      }
      if(auth2QrCodeState.value === 1){
        qrCodeColor.value = '#bbbbbb'
      }
      else if(auth2QrCodeState.value === 2){
        //已过期
        auth2Timer && clearInterval(auth2Timer)
        //重新获取二维码
        qrCodeColor.value = '#bbbbbb'
      }else if(auth2QrCodeState.value === 3){
        //用户已在企业微信授权
        auth2Timer && clearInterval(auth2Timer)
        qrCodeColor.value = '#bbbbbb'
        // 执行登录操作
        popup.value.close()
        cropWechatLogin()
      }
    })
  }

  //企业微信1登录
  function cropWechatLogin() {
    loginForm.value.type = 4
    loginForm.value.state = auth2State.value
    loginForm.value.userId = auth2UserId.value
    uni.showLoading({
      title: '登录中...'
    })
    console.log('企业微信登录参数：{}',loginForm.value)
    store.dispatch('Login', loginForm.value).then(() => {
      uni.hideLoading();
      loginSuccess()
      //隐藏加载框
    }).catch((err) => {
      console.log(err);
    })

  }

  //蒙层点击时间
  function popUpClick(){
    console.log('点击popup')
    // 手动点击蒙层，取消轮训
    auth2Timer && clearInterval(auth2Timer)
  }

  //获取系统配置logo
  function initLogo() {
    listConfig({
      configKey: 'system.companyLogo'
    }).then(res => {
      if (res.code == 200 && res.rows && res.rows.length > 0) {
        console.log('log返回', res.rows[0])
        logo.value = res.rows[0].configResource? globalConfig.value.fileUrl + res.rows[0].configResource :globalConfig.value.appInfo.logo
      } else {
        logo.value = globalConfig.value.appInfo.logo
      }
      console.log('logo url',logo.value)
    })
  }
  function initWeChatLoginEnabled() {
    listConfig({
      configKey: 'sys.corpWeixinLogin'
    }).then(res => {
      if (res.code == 200 && res.rows && res.rows.length>0 ) {
        console.log('sys.corpWeixinLogin返回', res.rows[0].configValue)
        let enabled = res.rows[0].configValue
        weChatEnabled.value = (enabled === 'true')
      } else {
        weChatEnabled.value = false
      }
      console.log('sys.corpWeixinLogin',weChatEnabled.value)
    })
  }


  function  isStrongPassword(value) {
    if (!value) {
      return false;
    }
    // 检查长度
    if (value.length < 10) {
      return false;
    }
    // 检查是否包含数字
    if (!/\d/.test(value)) {
      return false;
    }
    // 检查是否包含小写字母
    if (!/[a-z]/.test(value)) {
      return false;
    }
    // 检查是否包含大写字母
    if (!/[A-Z]/.test(value)) {
      return false;
    }
    // 检查是否包含特殊字符
    if (!/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(value)) {
      return false;
    }
    return true;
  }

</script>

<style lang="scss" >
	page {
		background-color: #ffffff;
	}

	.normal-login-container {
		width: 100%;

		.logo-content {
			width: 100%;
			font-size: 42rpx;
			text-align: center;
			padding-top: 15%;

			image {
				border-radius: 4px;
				width: 200rpx;
				height: 200rpx;
			}

			.title {
				margin-left: 20rpx;
				font-size: 42rpx;
			}
		}

		.login-form-content {
			text-align: center;
			margin: 20px auto;
			margin-top: 12%;
			width: 80%;

			.input-item {
				margin: 20px auto;
				background-color: #f5f6f7;
				height: 45px;
				border-radius: 20px;

				.icon {
					font-size: 38rpx;
					margin-left: 10px;
					color: #999;
				}

				.input {
					width: 100%;
					font-size: 14px;
					line-height: 20px;
					text-align: left;
					padding-left: 15px;
				}

				.password-input {
					flex: 1;
					min-width: 0;
					width: auto;
				}

				.password-toggle {
					flex: 0 0 42px;
					height: 45px;
					line-height: 45px;
					text-align: center;
				}

			}

			.login-btn {
				margin-top: 40px;
				height: 45px;
			}

      .offline-btn {
        margin-top: 15px;
        height: 45px;
      }

      .cropwechat-btn{
        margin-top: 15px;
        height: 45px;
      }

			.xieyi {
				color: #333;
				margin-top: 20px;
			}

			.login-code {
				height: 38px;
				float: right;

				.login-code-img {
					height: 38px;
					position: absolute;
					margin-left: 10px;
					width: 200rpx;
				}
			}
		}
	}

  .wwLogin_qrcode_box {
    background: #fff;
    border: 1px solid rgba(6, 15, 26, .07);
    border-radius: 8px;
    box-sizing: border-box;
    display: inline-flex;
    padding: 8px;
    position: relative;
    //width: 200px;
    //height: 200px;
  }

  .wwLogin_qrcode_img {
    display: block;
    height: 192px;
    width: 192px;
  }

  .wwLogin_qrcode_tips {
    align-items: center;
    bottom: 0;
    display: flex;
    justify-content: center;
    left: 0;
    position: absolute;
    right: 0;
    top: 0;
  }

  .wwLogin_qrcode_tips_cnt {
    align-items: center;
    display: flex;
    flex-direction: column;
    font-size: 13px;
    font-weight: 400;
    justify-content: center;
    line-height: 18px;
    z-index: 1;
  }
  .wwLogin_qrcode_tips_icon {
    display: block;
    margin: 0 auto;
    z-index: 1;
  }

  .wwLogin_qrcode_tips_cnt h4 {
    color: #10141a;
    font-size: 14px;
    line-height: 20px;
    margin: 12px auto;
  }

  .wwLogin_qrcode_tips_cnt a {
    color: #267ef0;
    display: block;
    text-align: center;
  }

  .wwLogin_qrcode_desc {
    color: rgba(11, 18, 26, .6);
    font-size: 14px;
    font-weight: 400;
    line-height: 140%;
    margin-top: 24px;
    text-align: center;
  }

</style>
