<template>


	<view class="status_bar" />
	<uni-nav-bar left-icon="left" @clickLeft="useNavBar().back()" title="钻机列表">

	</uni-nav-bar>
	<view class="w-100">
		<!-- 		<uni-search-bar v-model="drillRigVo.rigCode" @input="queryDrillList" radius="5" placeholder="请输入钻机名称"
			cancelButton="always" /> -->

		<scroll-view scroll-y="true" class="scroll-Y">
			<uni-list>
				<uni-list-item clickable @click="itemClick(item)" :title="item.drillingRigCode"
					:note="item.drillingRigType" :rightText="item.drillingRigCaptain"
					v-for="(item,index) in drillList" :key="index" showArrow>

				</uni-list-item>
			</uni-list>
			<view class="mb-1 " style="align-self: flex-end;">
				<uni-load-more :status="more"></uni-load-more>
			</view>
		</scroll-view>

	</view>


</template>

<script setup lang="ts">
	import {
		onLoad,
		onShow
	} from "@dcloudio/uni-app";
	import {
		onMounted,
		reactive,
		ref,
		getCurrentInstance
	} from "vue";
	import {
		useNavBar
	} from '@/public/hook/useNavBar';
	import { getDrillingRigListLikeDrillCode } from '@/api/home/drillingrig.js'
import {
  useRvo
} from '@/public/hook/useRvo';
import store from '@/store/index.js'
	let drillList = ref([])
const projectId = ref('')

	onShow(() => {
if (!projectId.value) {
    uni.navigateBack()
    uni.showToast({
      icon: "none",
      title: "请先选择项目"
    })
    return
  }
  console.log("projectId为", projectId.value)
  drillRigVo.pageNum = 1;
  drillRigVo.pageSize = 999;
  drillRigVo.belongProjectId = projectId.value
		getDrillRigList(true)
	})
	onLoad(() => {
	  projectId.value = store.getters.projectId
	})

	const drillRigVo = useRvo().queryDrillingRigRVO
	let more = ref("more");
	//获取钻机列表
	//获取钻机列表
	const getDrillRigList = async (type : boolean) => {
		more.value = "loading"
		console.log("联网模式");
		let res = await getDrillingRigListLikeDrillCode(drillRigVo)
		console.log(res.rows);
		drillList.value = res.rows;
		
		

		more.value = "no-more"

	}

	const _this = getCurrentInstance();
	const itemClick = (item : any) => {

		console.log("getCurrentInstance()", _this)

		const instance = _this.proxy
		const eventChannel = (instance as any).getOpenerEventChannel();
		eventChannel.emit("choseStratumEvent", {
			drillRigCode: item.drillingRigCode,
			drillRigId: item.id,
			drillRigCaptain: item.drillingRigCaptain
		})

		uni.navigateBack()
	}
</script>

<style scoped>
	.scroll-Y {
		height: calc(100vh - 150px);
	}
</style>