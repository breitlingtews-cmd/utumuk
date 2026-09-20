<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" :title="navTitle" right-icon="compose"
               @clickRight="edit()">
    <!--		<template v-slot:right>-->
    <!--			<text @click="edit()" class="nav-right-button">编辑</text>-->
    <!--		</template>-->
  </uni-nav-bar>

	<scroll-view scroll-y="true" class="scroll_y">


		<view style="margin-top: 10px;" class="itemCard">
			<uni-list-item borderRadius="10px 10px 0px 0px" title="钻孔编号"
				:rightText="formData.boreholeCode ? formData.boreholeCode : '无'" />
			<uni-list-item title="钻孔类型" :rightText="formData.boreType ? formData.boreType : '无'" />
			<uni-list-item title="里程" v-if="MultiPoint" :rightText="formData.stationName ? formData.stationName : ''" />
			<!-- <uni-list-item borderRadius="0px 0px 10px 10px" title="结构物型式"
				:rightText="formData.structureType ? formData.structureType : ''" /> -->
		</view>


		<view style="margin-top: 10px;" class="itemCard">
			<uni-list-item borderRadius="10px 10px 0px 0px" title="钻孔设计深度"
				:rightText="formData.boreDepth ? formData.boreDepth +' 米': ''" />
			<uni-list-item title="坐标东方向(X)" :rightText="formData.coordinateE" />
			<uni-list-item borderRadius="0px 0px 10px 10px" title="坐标北方向(Y)" :rightText="formData.coordinateN+' '" />
      <uni-list-item borderRadius="0px 0px 10px 10px" title="孔口标高"
                     :rightText="formData.orificeElevation ? formData.orificeElevation + ' 米' : ''" />
      <uni-list-item borderRadius="0px 0px 10px 10px" title="孔口直径"
                     :rightText="formData.holeDiameter ? formData.holeDiameter + ' 毫米' : ''" />
		</view>

		<!-- <view style="margin-top: 10px;" class="itemCard">
			<uni-list-item borderRadius="10px 10px 0px 0px" title="偏移量"
				:rightText="formData.offsetValue ? formData.offsetValue + ' 米' : ''" />
			<uni-list-item borderRadius="0px 0px 10px 10px" title="孔口标高"
				:rightText="formData.orificeElevation ? formData.orificeElevation + ' 米' : ''" />
			<uni-list-item borderRadius="10px 10px 0px 0px" title="水面标高"
				:rightText="formData.waterLevel ? formData.waterLevel + ' 米' : ''" />
			<uni-list-item borderRadius="0px 0px 10px 10px" title="探井深度"
				:rightText="formData.wellDepth ? formData.wellDepth + ' 米' : ''" />
			<uni-list-item borderRadius="10px 10px 0px 0px" title="钻孔直径"
				:rightText="formData.holeDiameter ? formData.holeDiameter + ' 米' : ''" />
		</view> -->



		<view style="margin-top: 10px;height: auto;" class="itemCard">
			<uni-list-item borderRadius="10px" style="height: auto;" title="技术要求"
				:note="formData.boreRequireText ? formData.boreRequireText : ''" />
		</view>



		<view class="d-flex flex-column mt-2 mb-5">
			<button class="w-75 mt-25 mb-10" type="warn" @click="deleteDrillHole()">删除</button>
		</view>


	</scroll-view>
</template>

<script setup lang="ts">
	// 引入Vue和Uniapp的相关模块
  import {ref, onMounted, computed} from 'vue';
	import { useNavBar } from '@/public/hook/useNavBar';
	import { formatBoreholeTitle } from '@/utils/boreholeTitle';
	import { DrillDesign } from "@/public/common/objectType";
	import { onLoad, onShow } from "@dcloudio/uni-app";
	import { delDesign } from "@/api/borehole/design.js";
	import store from '@/store/index.js'
	const formData = ref({} as DrillDesign);
	const navTitle = computed(() => formatBoreholeTitle('钻孔设计信息', formData.value.boreholeCode))
  const MultiPoint = computed(() => {
    return  '铁路,地铁,公路,水运'.indexOf(store.state.project.projectInfo.projectType)!==-1
  });




	onLoad((option) => {
		// workingPoint.value = store.state.project.singlePointMultiPoint
		console.log(store.state.project.singlePointMultiPoint)
		formData.value = JSON.parse(option.info)

		console.log(formData.value)

	})

	// 编辑按钮点击事件处理函数
	const edit = () => {
		console.log("开始编辑")
		// 处理编辑逻辑，可以跳转到编辑页面或打开编辑模式
		uni.navigateTo({
			url: "/pages/borehole/addNewBorehole/index?info=" + JSON.stringify(formData.value),
			events: {
				updateEvent: (data) => {
					console.log("updateEvent", data);
					formData.value = data;
				}
			}
		})
	};

	// 删除钻孔的函数
	const deleteDrillHole = () => {
		uni.showModal({
			title: '提示',
			content: '此操作将删除该部分内容, 是否继续?',
			confirmText: '确定',
			cancelText: '取消',
			success: function (res) {
				if (res.confirm) {
					delDesign({ ids: formData.value.id })
					uni.showToast({
						title: '删除成功',
						icon: 'success',
						duration: 2000
					});
					uni.switchTab({
						url: '/pages/borehole/index'  // 使用绝对路径并指向tabBar页面
					});
				} else if (res.cancel) {
					// 用户点击取消按钮后的处理
					uni.showToast({
						title: '已取消删除',
						icon: 'none'
					});
				}
			}
		});


	};
</script>

<style scoped>
	.itemCard {
		.uni-list-item {
			color: #333C4F;
			border-radius: 10px;
			height: 60px;
		}
	}
</style>
