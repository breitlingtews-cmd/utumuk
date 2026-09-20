<template>
	<!-- <view class="status_bar" /> -->
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" :title="navTitle" right-icon="plusempty"
               @clickRight="add">
    <!--		<template v-slot:right>-->
    <!--			<text @click="add" class="nav-right-button">新增</text>-->
    <!--		</template>-->
  </uni-nav-bar>
	<scroll-view scroll-y="true" class="scroll_y">

		<view class="w-100">
			<uni-list>
				<uni-list-item v-for="(item,index) in drillWaterLevelList" clickable @click="itemClick(item)" showArrow>

					<template #header>
						<view class="w-80 ">
							<view class="w-100">{{'序号: ' + Number(index + 1) }}</view>
							<view class="mt-1 w-100 fs-6 text-black-50">
								{{'初见时间: ' +  moment(item.firstWaterTime).format("YYYY-MM-DD") + '   初见水位:' + item.firstWaterLevel + 'm'}}
							</view>
						</view>
					</template>

					<template #footer>
						<view class="d-flex justify-content-center align-items-center  ">
							{{ item.groundwaterType }}
						</view>
					</template>

				</uni-list-item>
			</uni-list>
		</view>

	</scroll-view>
</template>

<script setup lang="ts">
	import store from '@/store/index'
	import { onLoad, onShow } from "@dcloudio/uni-app";
	import { computed, onMounted, ref } from "vue";
	import moment from '@/public/common/moment.js';
	import { useNavBar } from '@/public/hook/useNavBar';
	import { appendBoreholeCode, decodeBoreholeCode, formatBoreholeTitle } from '@/utils/boreholeTitle';
	import { getWaterLevelInfo } from "@/api/borehole/waterlevel.js";
	import { DrillWaterLevel } from "@/public/common/objectType";
	
	const code = ref()
	const boreholeId = ref('')
	const boreholeCode = ref('')
	const navTitle = computed(() => formatBoreholeTitle('地下水列表', boreholeCode.value))
	const drillWaterLevelList = ref([] as Array<DrillWaterLevel>)


	onLoad((option) => {
		boreholeId.value = option.boreholeId
		boreholeCode.value = decodeBoreholeCode(option.boreholeCode)
	})
	/**
	 * 标准层列表列表请求
	 */
	const list = async () => {
		let res = await getWaterLevelInfo({boreholeId:boreholeId.value}) as any
		console.log(res.data)
		drillWaterLevelList.value = res.data
	}


	/**
	 * 钻孔item点击事件 进入详情页面 根据id获取
	 */
	const itemClick = (item) => {
		uni.navigateTo({
			url: appendBoreholeCode("/pages/borehole/waterLevel/info?info=" + JSON.stringify(item), boreholeCode.value)
		})
	}


	/**
	 * 初始启动
	 */
	onShow(() => {
		list();
	})

	/**
	 * 添加地下水记录
	 */
	const add = () => {
		uni.navigateTo({
			url: appendBoreholeCode("/pages/borehole/waterLevel/add?boreholeId=" + boreholeId.value, boreholeCode.value)
		})
	}
</script>

<style scoped>
	.content {
		text-align: center;
		height: 400upx;
		margin-top: 200upx;
	}
</style>
