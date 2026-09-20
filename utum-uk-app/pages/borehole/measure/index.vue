<template>
	<view style="height: 100vh; display: flex; flex-direction: column;">
		<uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" :title="navTitle">

		</uni-nav-bar>
		<scroll-view scroll-y="true" class="scroll_y" style="flex-grow: 1;">
			<view class="list-card">
				<view class="list-view">
					<uni-forms ref="addDrillHoleForm" :modelValue="formData" :rules="rules" validate-trigger="blur"
						:label-width="120" :border="true">

						<uni-forms-item required label="钻孔编号" prop="boreholeCode">

							<template v-if="hasBoreholeCode">
								<uni-easyinput class="custom-input disabled-input" v-model="formData.boreholeCode"
									disabled />
							</template>
							<template v-else>
								<uk-select-input v-model="formData.boreType" :fileds="{onlyChose:true}"
									:selectList="boreTypeOptions"></uk-select-input>
							</template>

						</uni-forms-item>

						<uni-forms-item label="获取定位" prop="codeLocation">

							<button size="mini" @click="getLocation()">获取定位</button>

						</uni-forms-item>

						<uni-forms-item required label="测量坐标x" prop="coordinateN">
							<uni-easyinput class="custom-input" v-model.number="formData.coordinateE" type="digit"
								placeholder="请点击定位按钮" @focus="stopLocationUpdates" @blur="event => onInput(event, 'coordinateE', 8)"/>
						</uni-forms-item>

						<uni-forms-item required label="测量坐标y" prop="coordinateE">
							<uni-easyinput class="custom-input" v-model.number="formData.coordinateN" type="digit"
								placeholder="请点击定位按钮" @focus="stopLocationUpdates" @blur="event => onInput(event, 'coordinateN', 8)"/>
						</uni-forms-item>

						<uni-forms-item required label="孔口高程" prop="altitude">
							<view class="input-container">
								<uni-easyinput class="custom-input" v-model.number="formData.altitude" type="digit"
									placeholder="请输入孔口高程" @focus="stopLocationUpdates" @blur="event => onInput(event, 'altitude', 2)"/>
								<view class="unit">米</view>
							</view>

						</uni-forms-item>


					</uni-forms>
				</view>
			</view>
			<view class="d-flex mt-2 mb-5">
				<button v-debounce class="primary-button" @click="submit()">提交</button>
			</view>
		</scroll-view>
	</view>
</template>

<script setup lang="ts">
	import { DrillMeasure } from "@/public/common/objectType";
	import { ref, reactive, computed, watch } from "vue";
	import { onShow, onLoad ,onUnload} from "@dcloudio/uni-app";
	import UuidUtil from '@/utils/strUtils';
	import { getBoreHoleList } from "@/api/borehole/design";
	import { getZkMeasure, addZkMeasure, editZkMeasure } from "@/api/borehole/measure.js";
	import { useNavBar } from '@/public/hook/useNavBar';
	import { decodeBoreholeCode, formatBoreholeTitle } from '@/utils/boreholeTitle';
	import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
	import store from '@/store/index.js'

	const hasBoreholeCode = ref(false)
	const boreholeCode = ref('')
	// const hasBoreholeCode = ref("2eea10f3d54143fbb33e6ef205359740")

  const formData = ref({} as DrillMeasure);
	const navTitle = computed(() => formatBoreholeTitle('钻孔测量', boreholeCode.value || formData.value.boreholeCode))

	const boreTypeOptions = ref([])

	const insertOrUpdate = ref(true); //如果为true则是添加反之为更新
	const rules = ref({
		boreholeCode: { required: true, message: '请选择钻孔编号', trigger: 'change' },
		coordinateN: { required: true, message: '请点击定位按钮获取坐标x', trigger: 'blur' },
		coordinateE: { required: true, message: '请点击定位按钮获取坐标y', trigger: 'blur' },
		altitude: { required: true, message: '请输入设计深度', trigger: 'blur' },
	})

	const addDrillHoleForm = ref(null)
	
	const longitude = computed(() => store.state.location.longitude);
	const latitude = computed(() => store.state.location.latitude);
	const altitude = computed(() => store.state.location.altitude);
	watch(longitude, (newValue, oldValue) => {
		console.log('longitude updated:', newValue);
		(formData.value as any).coordinateE = newValue;
	});
	watch(latitude, (newValue, oldValue) => {
		console.log('latitude updated:', newValue);
		(formData.value as any).coordinateN = newValue;
	});
	watch(altitude, (newValue, oldValue) => {
		console.log('altitude updated:', newValue);
		(formData.value as any).altitude = newValue;
	});
	const getLocation = () => {
		store.dispatch('startLocationUpdates')
		// uni.getLocation({
		// 	success: (res) => {
		// 		(formData.value as any).coordinateN = res.longitude;
		// 		(formData.value as any).coordinateE = res.latitude;
		// 		(formData.value as any).altitude = res.altitude;
		// 	}
		// })
	};
	const stopLocationUpdates = () => {
	    store.dispatch('stopLocationUpdates');
	};

	const submit = async () => {
		console.log("测试")
		
		const valid = await addDrillHoleForm.value.validate();

		if (valid) {
			store.dispatch('stopLocationUpdates');
			if (insertOrUpdate.value) {
				formData.value.id = UuidUtil.uuid32();
				formData.value.epsg = 4326
				let res = await addZkMeasure(formData.value)
				uni.showToast({
					duration: 2000,
					icon: "none",
					title: (res as any).message
				});
				useNavBar().back();

			} else {
				let res = editZkMeasure(formData.value)
				uni.showToast({
					duration: 2000,
					icon: "none",
					title: (res as any).message
				});
				useNavBar().back();

			}
		}
	};
	onLoad(async (options) => {
		console.log('boreholeId:', options.boreholeId);
		console.log('boreholeCode:', options.boreholeCode);
		boreholeCode.value = decodeBoreholeCode(options.boreholeCode)
		if (options.boreholeId && options.boreholeCode) {
			console.log("测试");
			formData.value.boreholeId = options.boreholeId;
			formData.value.boreholeCode = boreholeCode.value;
			hasBoreholeCode.value = true;
		} else {
			hasBoreholeCode.value = false;
		}
		if (!hasBoreholeCode.value) {
			getBoreHoleList(store.getters.projectId).then(response => {
				boreTypeOptions.value = response.rows.map(item => ({
					text: item.boreholeCode,
					value: item.id
				}))
			})
		} else {
			console.log("获取钻孔数据")
			let response = await getZkMeasure(formData.value.boreholeId)
			console.log(response)
			if (response.data != null) {
				formData.value = response.data;
				boreholeCode.value = formData.value.boreholeCode || boreholeCode.value
				// boreTypeOptions.value.push({
				// 	text: formData.value.boreholeCode,
				// 	value: formData.value.boreholeId
				// })
				insertOrUpdate.value = false;
				console.log(formData.value);
			}

		}
	});

  onUnload(()=>{
    console.log('onUnload')
    store.dispatch('stopLocationUpdates');
  })
	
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
		flex-grow: 1;
	}

	.custom-input {
		border-radius: 4px;
		min-height: 40px;
		width: calc(70vw - 120px);

	}

	.unit {
		margin-left: 8px;
	}
</style>
