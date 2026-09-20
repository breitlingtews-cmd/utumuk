<template>
<view class="content d-flex flex-column justify-content-end" @click="useNavBar().back()" >
		<!-- 页面遮罩层  type=='OPERATION'-->
		<view class="modal" style="z-index: -1" ></view>
		
		<!-- 页面内容 -->
		<view class="page-content" >
			<view class="popupItem"  >
				<button v-if="type=='ADD' && (imageType == 'watermark' || imageType == 'watermarkOnly' || imageType == 'watermarkOnlyOne') " type="primary" style="background-color:#F23F58" class="m-2 fs-5"
					@click="openWatermark()">水印照片</button>
				<button v-if="type=='ADD' && imageType == 'coreOnly' "  type="primary" style="background-color:#F23F58" class="m-2 fs-5"
					@click="goCorePhotosCamrea()">岩芯拍照</button>
				<button v-if="type=='ADD' && imageType == 'watermark'"  type="default" style="background-color:#F23F58" class="m-2 fs-5"
					@click="openVideo()">拍摄视频</button>
					
					<button v-if="type=='OPERATION'"  type="primary" style="background-color:#F23F58" class="m-2 fs-5"
						@click="prviewImage()">预览影像</button>
					<button v-if="!readOnly && type=='OPERATION'" type="primary" style="background-color:#F23F58" class="m-2 fs-5"
						@click="delFile()">删除影像</button>
				<button type="default" class="m-2 fs-5 mb-4" @click="closePopup()">取消</button>
			</view>
			
			<!-- <view class="popupItem" v-else>

					
					<button  type="primary" class="m-2 fs-5"
						@click="prviewImage()">预览影像</button>

				<button type="default" class="m-2 fs-5 mb-4" @click="closePopup()">取消</button>
			</view> -->
		</view>
	</view>

</template>

<script setup lang="ts">
	import {
		onLoad,
		onShow
	} from "@dcloudio/uni-app";
	import {
		onMounted,
		ref,
		inject,
		reactive,
		getCurrentInstance
	} from "vue"
	import store from '@/store/index'
	import {
		useNavBar
	} from '@/public/hook/useNavBar';
	
	const _this = getCurrentInstance();

	const readOnly = ref(false)
	const type = ref("ADD" as "ADD"|"OPERATION")
	const imageType = ref("watermark")
	const imageLimit = ref(9)
	onLoad((option)=>{
		console.log(option);
		imageType.value = option.imageType?option.imageType:"watermark";
		type.value = option.type ;
		readOnly.value = (option.readOnly == 'true');
		
	})
	
	/**
	 * 这个页面只负责把指令传送上一个页面。
	 */
	
	const closePopup = () => {
		uni.navigateBack();
	}
	

	const goCorePhotosCamrea = () => {
		const instance = _this.proxy
		const eventChannel = (instance as any).getOpenerEventChannel();  
		uni.navigateBack()
		eventChannel.emit("clickEnvent", "goCorePhotosCamrea");
	}
	
	const openVideo = () => {
		console.log("openVideo")
		const instance = _this.proxy
		const eventChannel = (instance as any).getOpenerEventChannel();  
		uni.navigateBack()
		eventChannel.emit("clickEnvent", "openVideo");
	}

	/**
	 * 发送事件给上一个页面
	 */
	const prviewImage = () => {
		
		const instance = _this.proxy
		const eventChannel = (instance as any).getOpenerEventChannel();
		uni.navigateBack()
		eventChannel.emit("clickEnvent", "prviewImage");
	}
	
	/**
	 * 发送事件给上一个页面
	 */
	const delFile = () => {
		const instance = _this.proxy
		const eventChannel = (instance as any).getOpenerEventChannel();  
		uni.navigateBack()
		eventChannel.emit("clickEnvent", "delFile");

		
	}
	
	const openWatermark = () => {

		const instance = _this.proxy
		const eventChannel = (instance as any).getOpenerEventChannel();  
		uni.navigateBack()
		eventChannel.emit("clickEnvent", "openWatermark");
		
	}
	
</script>

<style>
	page {
		background: transparent;
	}
</style>


<style scoped lang="scss">
	.content {
		
		width: 100%;
		height: 100%;
		z-index: -1;
		// 这个样式是给页面增加一个灰度的透明遮罩层
		.modal {
			position: fixed;
			top: 0;
			bottom: 0;
			left: 0;
			right: 0;
			background-color: rgba(0, 0, 0, 0.25);
		}
		
		.page-content {
					position: 'fixed';
					left: 0;
					right: 0;
					bottom: 0;
					paddingBottom: 50px;
					background-color: white;
					z-index: 1;
				}
	}
</style>

