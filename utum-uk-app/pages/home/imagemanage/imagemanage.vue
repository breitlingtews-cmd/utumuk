<template>
	<!-- 状态栏的占位符视图 -->
	<!-- <view class="status_bar" /> -->
	<!-- 导航栏，左侧图标是"左箭头"，点击触发 useNavBar().back() 方法，标题是"影像管理" -->
	<uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="影像管理">

	</uni-nav-bar>

	<!-- 影像管理选择输入框组件，双向绑定 selectvalue，字段定义为 field，当选择变化时触发 changeSelect 方法 -->
	<!-- <UkSelectInput class="d-flex justify-content-end" v-model="selectvalue" :fileds="field" @change="changeSelect">
	</UkSelectInput> -->
	<view  style="width: 100vw;">
		<!-- 输入框，绑定了 inputValue，并在输入时触发 onInputChange 方法 -->
		<!-- <input class="input-box" type="text" v-model="inputValue" placeholder="请输入或选择" @input="onInputChange"
			@focus="showDropdown = true" @blur="hideDropdown" /> -->
		<!-- 模糊查询结果列表 -->
		<!-- <ul v-if="showDropdown && filteredOptions.length" class="dropdown-list">
			<li v-for="option in filteredOptions" :key="option" @click="selectOption(option)">
				{{ option }}
			</li>
		</ul> -->
		<!-- 选择器 -->
		<!-- <picker mode="selector" :range="field" :value="selectValueIndex" @change="changeSelect">
			<view class="picker">
				&gt;
			</view>
		</picker> -->



	</view>
	<uk-select-input style="width: 100%;padding-top: 3px;" v-model="selectedText" :fileds="{onlyChose: true}" :selectList="boreCodeTexts"></uk-select-input>
	<!-- 影像种类选择部分 -->
	<uni-section class="mb-10" title="影像种类" type="line">
		<!-- 自定义多选组件，传递 list 数据，颜色和样式定义，选择项变化时触发 chooseItems 方法 -->
		<OwnCheck class="ms-2" :list="list" color="#fff" bgColor="#55aa00" activeTextColor="#fff"
			activeBgColor="#ff5500" type="checkbox" fontSize="30rpx" @chooseItem="chooseItems"></OwnCheck>
	</uni-section>

	<!-- 文件类型选择部分 -->
	<uni-section class="mb-10 align-content-center" title="文件类型" type="line">
		<!-- 自定义多选组件，传递 list1 数据，颜色和样式定义，选择项变化时触发 chooseItems4FileType 方法 -->
		<OwnCheck class="ms-2" :list="list1" color="#fff" bgColor="#55aa00" activeTextColor="#fff"
			activeBgColor="#ff5500" type="checkbox" fontSize="30rpx" @chooseItem="chooseItems4FileType"></OwnCheck>
	</uni-section>

	<!-- 可滚动视图，纵向滚动，滚动到底部时触发 onEndReached 方法 -->
	<scroll-view scroll-y="true" class="scroll_y" @scrolltolower="onEndReached">
		<!-- 影像和视频列表视图 -->
		<view class="m-2">
			<!-- 自定义影像视频组件，双向绑定 imageList，引用名为 ukImageVideo，设置为只读模式 -->
			<UkImageVideo ref="ukImageVideo" dynamic v-model="imageList" :readOnly="true"></UkImageVideo>
		</view>

		<!-- 加载更多组件，根据 loadingStatus 状态显示加载状态 -->
		<uni-load-more :status="loadingStatus" />
	</scroll-view>
</template>



<script setup lang="ts">
	import { onLoad, onShow } from "@dcloudio/uni-app"; // 导入 uni-app 的生命周期钩子
	import { onMounted, ref, computed, watch } from "vue"; // 导入 Vue 3 的组合 API
	import { useNavBar } from '@/public/hook/useNavBar'; // 导入导航栏钩子
	import OwnCheck from '@/components/own-checkBtn/own-check'; // 导入自定义多选组件
	import { selectImageByOptionsData } from "@/api/home/imagemanage.js";
	import UkImageVideo from '@/components/UkSelectInput/UkImageVideo.vue'
	import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
	import store from '@/store/index.js';
	const list = ref([
		{ name: "开孔", id: "开孔", isCheck: true }, // 开孔项，默认选中
		{ name: "回次照片", id: "回次照片", isCheck: true }, // 回次照片项，默认选中
		{ name: "地层", id: "地层", isCheck: true }, // 地层项，默认选中
		{ name: "取样", id: "取样", isCheck: true }, // 取样项，默认选中
		{ name: "原位试验", id: "原位试验", isCheck: true }, // 原位试验项，默认选中
		{ name: "岩芯照片", id: "岩芯照片", isCheck: true }, // 岩芯照片项，默认选中
		{ name: "终孔", id: "终孔", isCheck: true }, // 终孔项，默认选中
	]);

	const list1 = ref([
		{ name: "图片", id: "图片", isCheck: true }, // 图片项，默认选中
		// { name: "视频", id: "视频", isCheck: true } // 视频项，默认选中
	]);

	const loadingStatus = ref('more'); // 定义响应式数据 loadingStatus，用于存储加载状态

	// 定义输入框的值
	const inputValue = ref('');
	// 定义选择器选中的索引
	const selectValueIndex = ref(0);
	// 定义可选项
	const field = ref(["选项1", "选项2", "选项3"]);
	// 定义下拉列表是否显示
	const showDropdown = ref(false);

	// 计算属性，过滤符合输入内容的选项
	const filteredOptions = computed(() => {
		return field.value.filter(option => option.includes(inputValue.value));
	});

// 监听 selectedText 的变化，并根据其值查找 boreCodeOptions 中的对应 id，赋值给 zkDesignId
watch(() => selectedText.value, (newText) => {
	console.log("测试")
    const option = boreCodeOptions.value.find(item => item.value === newText);
    if (option) {
        listImageVO.value.zkDesignId = option.value;
		console.log(option.value)
		getList();
    } else {
        listImageVO.value.zkDesignId = null;
		getList();
    }
});

	// 当输入框内容变化时触发的函数
	const onInputChange = () => {
		// 如果输入的值在选项中，更新选择器的索引
		const index = field.value.indexOf(inputValue.value);
		if (index !== -1) {
			selectValueIndex.value = index;

			listImageVO.value.zkDesignId = boreCodeOptions.value[selectValueIndex.value].value
			getList();
			listImageVO.value.zkDesignId = null
		} else {
			getList();
		}
	};

	// 当从模糊查询列表中选择一个选项时触发的函数
	const selectOption = (option) => {
		// 更新输入框的值和选择器的索引
		inputValue.value = option;
		selectValueIndex.value = field.value.indexOf(option);
		listImageVO.value.zkDesignId = boreCodeOptions.value[selectValueIndex.value].value
		getList();
		listImageVO.value.zkDesignId = null
		showDropdown.value = false;

	};

	// 当从选择器中选择一个选项时触发的函数
	const changeSelect = (e) => {
		// 更新选择器的索引和输入框的值
		selectValueIndex.value = e.detail.value;
		inputValue.value = field.value[selectValueIndex.value];
		listImageVO.value.zkDesignId = boreCodeOptions.value[selectValueIndex.value].value
		getList();
		listImageVO.value.zkDesignId = null
	};

	// 隐藏下拉列表的函数
	const hideDropdown = () => {
		// 使用 setTimeout 以确保点击选项后下拉列表不会立即消失
		setTimeout(() => {
			showDropdown.value = false;
		}, 200);
	};

	const imageList = ref(['/static/img/video.png',
		'path/to/video1.mp4']); // 定义响应式数据 imageList，用于存储影像列表

	const listImageVO = ref({
		pageSize: 12,
		pageNumber: 1,
		projectId: '', // 项目ID
		zkDesignId: null,
		openhole: 1, // 开孔状态
		sampling: 1, // 取样状态
		stratum: 1, // 地层状态
		insituTest: 1, // 原位试验状态
		endingInfo: 1, // 终孔状态
		corePhoto: 1, //岩芯照片
		roundTripImage: 1, //回次照片
		imageOrVideo: 0 // 图片或视频状态
	});

	const boreCodeOptions = ref([]); // 定义响应式数据 boreCodeOptions，用于存储选择输入的选项
	const boreCodeTexts = ref([]); // 定义新的列表存储 boreCodeOptions 的 text 属性
	const selectedText = ref(''); // 定义响应式字段用于存储输入框的内容

	// 页面显示时执行的逻辑
	onShow(async () => {
    if (!store.getters.projectId) {
      uni.navigateBack()
      uni.showToast({
        title: '请先选择项目',
        icon: 'none',
        duration: 2000
      });
      return
    }
		let op = {
			pageSize: 12,
			pageNumber: 1,
			projectId: store.getters.projectId,
			openhole: 1,
			sampling: 1,
			stratum: 1,
			insituTest: 1,
			endingInfo: 1,
			corePhoto: 1,
			roundTripImage: 1,
			imageOrVideo: 0
		};

		// 调用 API 获取影像列表
		let res = await selectImageByOptionsData(op);
		console.log(res.data.boreCodeOptions)
		// 处理返回的数据，映射到 boreCodeOptions
		boreCodeOptions.value = [{ text: '空', value: null }, ...res.data.boreCodeOptions.map(item => {
			const { code, id, ...rest } = item;
			return { text: code, value: id, ...rest };
		})];
		console.log(boreCodeOptions.value)
		 // 提取 text 属性到 boreCodeTexts
		boreCodeTexts.value = boreCodeOptions.value.map(item => ({ text: item.text, value: item.text }));

		console.log("测试")
		const option = boreCodeOptions.value.find(item => item.text === selectedText.value);
		if (option) {
		    listImageVO.value.zkDesignId = option.value;
			console.log(option.value)
			getList();
		} else {
		    listImageVO.value.zkDesignId = null;
			getList();
		}

	});

	// 滚动到底部时加载更多影像
	const onEndReached = () => {
		if (loadingStatus.value == 'more') {
			listImageVO.value.pageNumber++; // 页码加1
			getList(); // 调用 getList 方法加载更多影像
		}
	};



	// 影像种类选择变化时的处理函数
	const chooseItems = (e) => {
		imageList.value = []; // 清空影像列表
		listImageVO.value.pageNumber = 1; // 重置页码为1

		// 根据选择项更新 listImageVO 的状态
		for (let i = 0; i < e.length; i++) {
			if (e[i].name == '开孔') {
				listImageVO.value.openhole = e[i].isCheck ? 1 : 0;
			} else if (e[i].name == '回次照片') {
				listImageVO.value.roundTripImage = e[i].isCheck ? 1 : 0;
			} else if (e[i].name == '地层') {
				listImageVO.value.stratum = e[i].isCheck ? 1 : 0;
			} else if (e[i].name == '取样') {
				listImageVO.value.sampling = e[i].isCheck ? 1 : 0;
			} else if (e[i].name == '原位试验') {
				listImageVO.value.insituTest = e[i].isCheck ? 1 : 0;
			} else if (e[i].name == '岩芯照片') {
				listImageVO.value.corePhoto = e[i].isCheck ? 1 : 0;
			} else if (e[i].name == '终孔') {
				listImageVO.value.endingInfo = e[i].isCheck ? 1 : 0;
			}
		}
		console.log(listImageVO.value)
		getList(); // 重新加载影像列表
	};

	// 文件类型选择变化时的处理函数
	const chooseItems4FileType = (e) => {
		imageList.value = []; // 清空影像列表
		listImageVO.value.pageNumber = 1; // 重置页码为1

		let temp = { image: 0, video: 0 }; // 临时变量存储图片和视频状态

		// 根据选择项更新 temp 的状态
		for (let i = 0; i < e.length; i++) {
			if (e[i].name == '图片') {
				temp.image = e[i].isCheck ? 1 : 0;
			} else if (e[i].name == '视频') {
				temp.video = e[i].isCheck ? 1 : 0;
			}
		}

		// 根据 temp 的状态更新 listImageVO 的 imageOrVideo 状态
		if (temp.image == 1 && temp.video == 1) {
			listImageVO.value.imageOrVideo = 0;
		} else if (temp.image != 1 && temp.video == 1) {
			listImageVO.value.imageOrVideo = 2;
		} else if (temp.image == 1 && temp.video != 1) {
			listImageVO.value.imageOrVideo = 1;
		} else {
			listImageVO.value.imageOrVideo = -1;
		}

		getList(); // 重新加载影像列表
	};

	// 获取影像列表的函数
	const getList = async () => {
		console.log(listImageVO.value)
		let res = await selectImageByOptionsData(listImageVO.value); // 调用 API 获取影像列表
		console.log(res);
		// let tempList = []; // 临时变量存储影像列表

		// 如果 imageList 已有数据，则追加新数据
		// if (imageList.value) {
		// 	tempList = imageList.value;
		// 	tempList = [...tempList, ...res.data.images];
		// 	imageList.value = tempList;
		// } else { // 否则直接赋值新数据
		// tempList = res.data.images;
		// 函数用于清洗图片路径数组
		function cleanImagePaths(images) {
			const cleanedPaths = [];

			images.forEach(path => {
				// 移除不必要的字符
				let cleanedPath = path.replace(/[\[\]"]/g, '');

				// 不再单独处理 specialPaths，而是将所有路径统一处理
				cleanedPaths.push(cleanedPath);
			});

			return cleanedPaths; // 只返回一个数组，包含所有清洗后的路径
		}

		// 清洗接收到的影像数据
		let cleanedData = cleanImagePaths(res.data.images);

		// 如果 imageList 已有数据，则追加新数据

		imageList.value = cleanedData;
		console.log(imageList.value)
		// }

		// let total = res.data.total; // 获取影像总数

		// 根据影像总数和当前影像列表长度更新 loadingStatus
		// if (total == tempList.length) {
		loadingStatus.value = "no-more";
		// } else {
		// 	loadingStatus.value = "more";
		// }
	};
	const currentProject = ref()
	// 页面加载时执行的逻辑
	onLoad(() => {
		listImageVO.value.projectId = store.getters.projectId;
		console.log('onload');
		// getList(); // 调用 getList 方法获取影像列表
	});
</script>


<style scoped>
	.scroll_y {
		height: calc(100vh - var(--status-bar-height) - 260px);
	}

	.d-flex {
		height: 40px;
		display: flex;
		justify-content: space-between;
		align-items: center;
		/* 垂直居中 */
	}

	.input-box {
		flex: 3;
		text-align: left;
		/* 左对齐 */
	}

	.picker {
		flex: 1;
		min-width: 30px;
		/* 设置最小宽度 */

		/* 	  cursor: pointer; */
		display: flex;
		align-items: center;
		/* 垂直居中 */
		justify-content: center;
		/* 水平居中 */
	}

	.dropdown-list {
		position: absolute;
		background: white;
		border: 1px solid #ccc;
		list-style: none;
		margin: 0;
		padding: 0;
		top: calc(var(--status-bar-height) + 80px);
		width: calc(75% - 10px);
		/* 输入框宽度，减去边距 */
		z-index: 1000;
		text-align: left;
		/* 左对齐 */
	}

	.dropdown-list li {
		padding: 8px;
		cursor: pointer;
	}

	.dropdown-list li:hover {
		background: #eee;
	}
</style>
