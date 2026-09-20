<template>
	<uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" :title="navTitle" />
	<scroll-view scroll-y="true" class="scroll_y">
		<view class="list-card">
			<view class="list-view">
				<uni-forms ref="form" :modelValue="formData" :rules="rules" validate-trigger="blur" :label-width="120"
					:border="true">

					<uni-forms-item required label="地下水类型" name="groundwaterType">
						<uk-select-input v-model="formData.groundwaterType" :fileds="{onlyChose:true}"
							:selectList="waterTypeOptions"></uk-select-input>
					</uni-forms-item>

					<uni-forms-item required label="初见水位" name="firstWaterLevel">
						<view class="input-container">
							<uni-easyinput class="custom-input" v-model.number="formData.firstWaterLevel" type="digit"
								placeholder="请输入初见水位" @blur="event => onInput(event, 'firstWaterLevel', 2)"/>
							<view class="unit">米</view>
						</view>
					</uni-forms-item>

					<uni-forms-item required label="初见日期" name="firstWaterTime">
						<uni-datetime-picker class="custom-input" v-model="formData.firstWaterTime" type="datetime"
							placeholder="请选择初见日期" />
					</uni-forms-item>

					<uni-forms-item required label="稳定水位" name="stableWaterLevel">
						<view class="input-container">
							<uni-easyinput class="custom-input" v-model.number="formData.stableWaterLevel" type="digit"
								placeholder="请输入稳定水位" @blur="event => onInput(event, 'stableWaterLevel', 2)"/>
							<view class="unit">米</view>
						</view>
					</uni-forms-item>

					<uni-forms-item required label="稳定日期" name="stableWaterTime">
						<uni-datetime-picker class="custom-input" v-model="formData.stableWaterTime" type="datetime"
							placeholder="请选择稳定日期" />
					</uni-forms-item>
				</uni-forms>
			</view>
		</view>
		<view class="d-flex mt-2 mb-5">
			<button v-debounce class="primary-button" @click="submit">提交</button>
		</view>

	</scroll-view>
</template>

<script setup lang="ts">
	import moment from '@/public/common/moment.js'
	import { onLoad } from "@dcloudio/uni-app";
	import { computed, ref, getCurrentInstance } from "vue";
	import { useNavBar } from '@/public/hook/useNavBar';
	import { decodeBoreholeCode, formatBoreholeTitle } from '@/utils/boreholeTitle';
	import { DrillWaterLevel } from "@/public/common/objectType";
	import { updateWaterLevel } from "@/api/borehole/waterlevel.js";
	import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
	const _this = getCurrentInstance();
	const formData = ref({} as DrillWaterLevel);
	const boreholeCode = ref('')
	const navTitle = computed(() => formatBoreholeTitle('编辑地下水记录', boreholeCode.value || (formData.value as any).boreholeCode))

	const waterTypeOptions = [
		{ text: "潜水", value: "潜水" },
		{ text: "上层滞水", value: "上层滞水" },
		{ text: "承压水", value: "承压水" },
		{ text: "地表水", value: "地表水" }
		// Add more options as needed
	];

	const rules = ref({
		groundwaterType: {
			rules: [
				{
					required: true,
					errorMessage: "请选择地下水类型"
				}
			]
		},
		firstWaterLevel: {
			rules: [
				{
					required: true,
					errorMessage: "请输入初见水位"
				}
			]
		},
		firstWaterTime: {
			rules: [
				{
					required: true,
					errorMessage: "请选择初见日期"
				}
			]
		},
		stableWaterLevel: {
			rules: [
				{
					required: true,
					errorMessage: "请输入稳定水位"
				}
			]
		},
		stableWaterTime: {
			rules: [
				{
					required: true,
					errorMessage: "请选择稳定日期"
				}
			]
		}
	});

	onLoad((option) => {
		let updateInfo = JSON.parse(option.info);
		boreholeCode.value = decodeBoreholeCode(option.boreholeCode || updateInfo.boreholeCode)
		if (updateInfo.firstWaterTime != null) {
			updateInfo.firstWaterTime = moment(updateInfo.firstWaterTime).format("YYYY-MM-DD HH:mm:ss");
		}
		if (updateInfo.stableWaterTime != null) {
			updateInfo.stableWaterTime = moment(updateInfo.stableWaterTime).format("YYYY-MM-DD HH:mm:ss");
		}
		formData.value = updateInfo;
	});

	const form = ref(null);

	const submit = async () => {
		const valid = await form.value.validate();

		if (valid) {
			function formatDate(dateString) {
				console.log(dateString)
				let date = moment(dateString, "YYYY-MM-DD HH:mm:ss", true);
				if (!date.isValid()) {
					// 尝试仅使用年月日格式解析，并添加默认的时分秒
					date = moment(dateString, "YYYY-MM-DD ", true);
					if (date.isValid()) {
						date = date.startOf('day'); // 添加默认时分秒为00:00:00
					} else {
						return null; // 如果日期无效，返回null或处理无效日期
					}
				}
				return date.format("YYYY-MM-DD HH:mm:ss");
			}
			formData.value.firstWaterTime = formatDate(formData.value.firstWaterTime);
			formData.value.stableWaterTime = formatDate(formData.value.stableWaterTime);
			console.log(formData.value)
			let res : any = await updateWaterLevel(formData.value);
			if (res.code == 200) {
				uni.showToast({
					title: '更新成功',
					duration: 2000
				});
				const instance = _this.proxy;
				const eventChannel = (instance as any).getOpenerEventChannel();
				eventChannel.emit("updateEvent", formData.value);
				uni.navigateBack();
			}
		}

	};
	
	const onInput = (event, fieldName, decimalPlaces) => {
	  let value = event.detail.value;
	  if (value.includes('.')) {
	    const [integerPart, decimalPart] = value.split('.');
	    value = `${integerPart}.${decimalPart.slice(0, decimalPlaces)}`;
	  }
	  formData.value[fieldName] = value;
	};
</script>

<style scoped>
	.input-container {
		display: flex;
		align-items: center;
		width: 100%;
	}

	.custom-input {
		border-radius: 4px;
		min-height: 40px;
		flex-grow: 1;
	}

	.unit {
		margin-left: 8px;
	}
</style>
