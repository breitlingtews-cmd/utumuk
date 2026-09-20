<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()"  :title="navTitle" right-icon="compose"
               @clickRight="edit">
    <!--		<template v-slot:right>-->
    <!--			<text @click="edit" class="nav-right-button">{{ rightText }}</text>-->
    <!--		</template>-->
  </uni-nav-bar>
	<scroll-view scroll-y="true" class="scroll_y">




		<view style="margin-top: 10px;" class="itemCard">
			<uni-list-item borderRadius="10px" title="地下水类型" :rightText="currentInfo.groundwaterType" />
		</view>


		<view style="margin-top: 10px;" class="itemCard">

			<uni-list-item borderRadius="10px 10px 0px 0px" title="初见水位"
				:rightText="currentInfo.firstWaterLevel?currentInfo.firstWaterLevel+ ' 米':''" />
			<uni-list-item borderRadius="0px 0px 10px 10px" title="初见日期" :rightText="
					strUtils.isEmpty(currentInfo.firstWaterTime)? '':
					moment(currentInfo.firstWaterTime).format('YYYY-MM-DD HH:mm:ss') " />
		</view>


		<view style=" margin-top: 10px;" class="itemCard">

			<uni-list-item borderRadius="10px 10px 0px 0px" title="稳定水位"
				:rightText="currentInfo.stableWaterLevel?currentInfo.stableWaterLevel+ ' 米':''" />
			<uni-list-item borderRadius="0px 0px 10px 10px" title="稳定日期" :rightText="	strUtils.isEmpty(currentInfo.stableWaterTime)? '':
						moment(currentInfo.stableWaterTime).format('YYYY-MM-DD HH:mm:ss')" />
		</view>




		<view class="d-flex mt-2 mb-5">
			<button class="w-75" type="warn" @click="del">删除</button>
		</view>

	</scroll-view>

</template>

<script setup lang="ts">
	import store from '@/store/index'
	import {
		onLoad,
		onShow
	} from "@dcloudio/uni-app";
	import moment from '@/public/common/moment.js';
	import {
		computed,
		onMounted,
		ref
	} from "vue"
	import { useNavBar } from '@/public/hook/useNavBar';
	import { appendBoreholeCode, decodeBoreholeCode, formatBoreholeTitle } from '@/utils/boreholeTitle';
	import { DrillWaterLevel } from "@/public/common/objectType";
	import { useRvo } from "@/public/hook/useRvo";
	import strUtils from '@/utils/strUtils';
	import { delWaterLevel } from "@/api/borehole/waterlevel.js";

	const currentInfo = ref({} as DrillWaterLevel)
	const boreholeCode = ref('')
	const navTitle = computed(() => formatBoreholeTitle('地下水信息', boreholeCode.value || (currentInfo.value as any).boreholeCode))

	onLoad((option) => {
		currentInfo.value = JSON.parse(option.info)
		boreholeCode.value = decodeBoreholeCode(option.boreholeCode || (currentInfo.value as any).boreholeCode)
		if (true) {
			rightText.value = "编辑"
		}
		console.log(currentInfo.value)

	})


	const rightText = ref("")


	const edit = () => {
		uni.navigateTo({
			url: appendBoreholeCode("/pages/borehole/waterLevel/edit?info=" + JSON.stringify(currentInfo.value), boreholeCode.value),
			events: {
				updateEvent: (data) => {
					console.log("updateEvent", data);
					currentInfo.value = data;
				}
			}
		})

	}


	const del = async () => {

		uni.showModal({
			title: '提示',
			content: '此操作将删除该部分内容, 是否继续?',
			confirmText: '确定',
			cancelText: '取消',
			success: function (res) {
				if (res.confirm) {
					delWaterLevel({ id: currentInfo.value.id })
					uni.showToast({
						title: '删除成功',
						icon: 'success',
						duration: 2000
					});
					useNavBar().back()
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
</script>

<style>
	.content {
		text-align: center;
		height: 400upx;
		margin-top: 200upx;
	}
</style>
