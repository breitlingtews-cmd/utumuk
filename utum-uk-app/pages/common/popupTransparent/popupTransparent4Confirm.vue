<template>
<view class="content d-flex flex-column justify-content-end" @click="useNavBar().back()" >
		<!-- 页面遮罩层  type=='OPERATION'-->
		<view class="modal" style="z-index: -1" ></view>
		
		<!-- 页面内容 -->
		<view class="page-content" >
			<text class="text-primary-spg text-center w-100">当前有新文件未提交，确认返回？</text>
			
			<view class="popupItem">
				<button type="primary" class="m-2 fs-5" 
					@click="confirmBack()">确定返回</button>

				<button type="default" class="m-2 fs-5 mb-4" @click="closePopup()">取消</button>
			</view>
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
	import {
		useNavBar
	} from '@/public/hook/useNavBar';
	
	const _this = getCurrentInstance();

	const readOnly = ref(false)
	const type = ref("ADD" as "ADD"|"OPERATION")
	const imageType = ref("watermark")
	const imageLimit = ref(9)
	onLoad((option)=>{

		
	})
	
	/**
	 * 这个页面只负责把指令传送上一个页面。
	 */
	
	const closePopup = () => {
		uni.navigateBack();
	}
	
	const confirmBack = () => {
		const instance = _this.proxy
		const eventChannel = (instance as any).getOpenerEventChannel();  
		uni.navigateBack();
		eventChannel.emit("confirmEnvent", "confirm");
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

