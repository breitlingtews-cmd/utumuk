<template>
	<!-- 状态栏 -->
	<view class="status_bar" />

	<!-- 导航栏 -->
  <uni-nav-bar left-icon="left" @clickLeft="useNavBar().back()" right-icon="plusempty" title="钻孔测量" @clickRight="add">
  </uni-nav-bar>

	<!-- 主内容区 -->
	<view class="w-100">
		<!-- 搜索栏 -->
		<uni-search-bar v-model="listVo.boreholeCode" @input="queryByParm" radius="5" placeholder="请输入钻孔名称"
			cancelButton="always" />

		<!-- 滚动视图 -->
		<scroll-view scroll-y="true" class="scroll-Y" @scrolltolower="scrolltolower">

			<!-- 列表 -->
			<uni-list>
				<!-- 列表项 -->
				<uni-list-item clickable @click="itemClick(item.boreholeId,item.boreholeCode)" :title="item.boreholeCode" 
					 v-for="(item,index) in boreHoleList" :key="index" showArrow>
				</uni-list-item>
			</uni-list>

			<!-- 加载更多 -->
			<view class="mb-1" style="align-self: flex-end;">
				<uni-load-more :status="more"></uni-load-more>
			</view>
		</scroll-view>
	</view>
</template>

<script setup lang="ts">
	import { onShow,onLoad } from "@dcloudio/uni-app";
	import { ref } from "vue";  // 引入Vue组合API
	import { useNavBar } from '@/public/hook/useNavBar';  // 引入自定义导航栏hook
	import { getZkMeasureList } from "@/api/borehole/measure.js";
	import store from '@/store/index.js';
	// 定义响应式变量
	const listVo = ref({
		ProjectId: '',
		boreholeCode:null,
		pageSize:0,
		pageNum:0
	});  
	
	const currentProject = ref()
	onLoad(() => {
		listVo.value.ProjectId = store.getters.projectId;
		currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))
		console.log(currentProject.value)
	});

	// 定义响应式变量用于存储钻孔列表和总数
	let boreHoleList = ref([]);  // 钻孔列表，初始值为空数组


	/**
	 * 获取钻孔列表
	 * @param {boolean} type - 是否为首次加载（true为首次加载，false为加载更多）
	 */
	const getBoreHoleList = async (type : boolean) => {
		more.value = "loading";  // 设置加载状态为"loading"

		let res = await getZkMeasureList(listVo.value);  // 请求数据
		more.value = "more";  // 设置加载状态为"more"
		console.log(res);
		if (type) {
			// 如果是首次加载，覆盖列表数据
			boreHoleList.value = res.rows;
		} else {
			// 如果是加载更多，追加列表数据
			boreHoleList.value = [...boreHoleList.value, ...res.rows];
		}

		if (res.rows.length === 0) {
			// 如果没有更多数据，设置加载状态为"no-more"
			more.value = "no-more";
		}

	}

	/**
	 * 根据参数查询
	 * @param {Event} e - 输入事件
	 */
	const queryByParm = (e) => {
		listVo.value.boreholeCode = e;  // 更新查询条件中的boreCode
		listVo.value.pageNum = 1;  // 重置页码
		getBoreHoleList(true);  // 重新请求列表数据
	}

	/**
	 * 滚动到底部加载更多
	 */
	const scrolltolower = () => {
		listVo.value.pageNum += 1;  // 增加页码
		getBoreHoleList(false);  // 加载更多数据
	}

	// 定义加载状态的响应式变量
	let more = ref("more");

	/**
	 * 页面显示时触发的生命周期钩子函数
	 */
	onShow(() => {
		listVo.value.pageNum = 1;  // 初始化页码
		listVo.value.pageSize = 20;  // 初始化页面大小
		getBoreHoleList(true);  // 首次加载列表数据
	});

	/**
	 * 列表项点击事件处理函数
	 * @param {string} id - 列表项的ID
	 */
	const itemClick = (id : string,boreholeCode : string) => {
		uni.navigateTo({
		  url: `/pages/borehole/measure/index?boreholeId=${id}&boreholeCode=${boreholeCode}`
		})

	}

	/**
	 * 新增设计钻孔处理函数
	 */
	const add = () => {
		uni.navigateTo({
			url: "/pages/borehole/measure/index"  // 跳转到新增页面
		});
	}
</script>


<style scoped>
	.scroll-Y {
		height: calc(100vh - 150px);
		/* 设置滚动视图的高度 */
	}
</style>