<template>
	<view style="height: 100vh; display: flex; flex-direction: column;">
		<uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" :title="navTitle">

		</uni-nav-bar>
		<view style="height: 200px; width: 100vw;align-items: center;justify-content: center;padding: 10px;position: relative;z-index: 1;">
			<leaflet v-if="boreInfo.coordinateE" :conrdX="boreInfo.coordinateE" :cordY="boreInfo.coordinateN"
				:code="boreInfo.boreholeCode" :epsg="boreInfo.epsg"></leaflet>
		</view>
		<scroll-view scroll-y="true" style="flex-grow: 1;position: relative;z-index: 10;">

			<view class="list-card">
				<view class="list-view">
					<uni-forms ref="addDrillHoleForm" :modelValue="formData" :rules="rules" validate-trigger="blur"
						:label-width="120" :border="true">

					<uni-forms-item required label="封孔材料" name="holeSealingMaterial">

						<uk-select-input v-model="formData.holeSealingMaterial" :fileds="{onlyChose:true}"
							:selectList="boreTypeOptions"></uk-select-input>

					</uni-forms-item>

					<uni-forms-item required label="终孔时间" name="endingTime">
						<uni-datetime-picker v-model="formData.endingTime" type="datetime" return-type="string" 
							:clear-icon="false" />
					</uni-forms-item>

					<uni-forms-item required label="图片" name="imageUrl">
							<view class="image-upload">
								<uk-image-video-input :fileds="{
						workType:'终孔',
						drillHoleCode:boreholeCode?boreholeCode:'未知钻孔',
						userName:userName?userName:'未知用户',
						projectName:currentProject.projectName?currentProject.projectName:'未知项目'
					}" :cameraType="['camera','watermark','file']" v-model="formData.imagesUrls" :requiresVideo="true"></uk-image-video-input>
							</view>
						</uni-forms-item>

						<uni-forms-item label="过程记录" name="processDescription">
							<uni-easyinput type="textarea" v-model="formData.processDescription"
								placeholder="请输入过程记录" />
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
	import { ref, computed } from 'vue'
	import { ZkEnding, DrillDesign } from "@/public/common/objectType";
	import ukImageVideoInputVue from '@/components/uk-image-video-input/uk-image-video-input.vue'
	import { uploadImage } from "@/api/borehole/openhole.js";
	import { getEndingInfo, addEndingInfo, editEndingInfo } from "@/api/borehole/endinghole.js";
	import { onShow, onLoad } from "@dcloudio/uni-app";
	import { useNavBar } from '@/public/hook/useNavBar';
	import { decodeBoreholeCode, formatBoreholeTitle } from '@/utils/boreholeTitle';
	import leaflet from '@/pages/common/smallMap/smallMap.vue';
	import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
	import config from '@/config'
	import store from '@/store/index.js'
	import { getDesign, editDesign } from "@/api/borehole/design";
  import wellknown from 'wellknown';
	const currentProject = ref()
	const boreholeCode = ref('')
	const navTitle = computed(() => formatBoreholeTitle('钻孔终孔', boreholeCode.value))
	const userName = ref('')

	const ukGlobalImageUrl = ref(config.fileUrl);
	let formData = ref({} as ZkEnding);
	const boreInfo = ref({} as DrillDesign);
  const epsg = ref(4326);
	const rules = ref({
		holeSealingMaterial: {
			rules: [
				{
					required: true,
					errorMessage: '封孔材料必填',
				},
			],
		},
		endingTime: {
			rules: [
				{
					required: true,
					errorMessage: '请选择终孔时间',
				},
			],
		},
		processDescription: {
			rules: [
				{
					maxLength: 60,
					errorMessage: '过程记录最多60个字符',
				},
			],
		},
	})

	const addDrillHoleForm = ref(null)
	const fileUrl = ref('')


	const isDataLoaded = ref(false);
	const isDisabled = computed(() => isDataLoaded.value);


	function generateRandomFileName(extension) {
		const randomStr = Math.random().toString(36).substring(2, 15) + Math.random().toString(36).substring(2, 15);
		return randomStr + extension;
	}

	const submit = async () => {
		// if (fileUrl.value) {
		// 	try {
		// 		let fileUrlArray = JSON.parse(fileUrl.value);
		// 		console.log(fileUrlArray)
		// 		const fileNames : string[] = [];
		// 		for (let i = 0; i < fileUrlArray.length; i++) {
		// 			console.log(fileUrlArray[i])
		// 			let res = await uploadImage({ name: 'file', filePath: fileUrlArray[i] });
		// 			if (res.fileName) {
		// 				fileNames.push(res.fileName);
		// 			}
		// 		}
		// 		formData.value.imagesUrls = fileNames.join(',');
		// 	} catch (error) {
		// 		console.error('Error uploading files:', error);
		// 	}
		// }

		// 处理终孔时间：如果只选择了日期没有选择时间，自动拼接 00:00:00
		if (formData.value.endingTime) {
			const timeStr = formData.value.endingTime.trim();
			// 检查是否只有日期部分（格式：YYYY-MM-DD），没有时间部分
			if (/^\d{4}-\d{2}-\d{2}$/.test(timeStr)) {
				formData.value.endingTime = `${timeStr} 00:00:00`;
			}
		}

		const valid = await addDrillHoleForm.value.validate();

		if (valid) {
			
			if (isDataLoaded.value) {
				
				let res = await editEndingInfo(formData.value)
				console.log('终孔编辑结果:', res)
				
				// 检查权限或其他错误
				if (res.code !== 200 && res.code !== undefined) {
					// 错误已经在 offline.ts 中通过 toast 显示了
					return;
				}
				
				useNavBar().back()
			} else {
				
				let res = await addEndingInfo(formData.value)
				console.log('终孔添加结果:', res)
				
				// 检查权限或其他错误
				if (res.code !== 200 && res.code !== undefined) {
					// 错误已经在 offline.ts 中通过 toast 显示了
					return;
				}
				
				if (store.state.settings.offline) {
					const designObj = await getDesign(formData.value.boreholeId);
					console.log(designObj);
					const Obj = designObj.data;
					Obj.boreStatus = 3
					const designEdit = await editDesign(Obj);
				}
				useNavBar().back()
			}

		} else {
			console.log('error submit!!')
			return false
		}
	}



	onLoad(async (options) => {
		currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))
		boreholeCode.value = decodeBoreholeCode(options.boreholeCode)
		let resBore = await getDesign(options.boreholeId)
		boreholeCode.value = resBore.data.boreholeCode
		userName.value = store.getters.name

		console.log('boreholeId:', options.boreholeId);
		formData.value.boreholeId = options.boreholeId;
		if (options.info != null) {
			// boreInfo.value = JSON.parse(options.info)
      let object = JSON.parse(options.info)
      // boreInfo.value = JSON.parse(options.info)
      epsg.value = object.epsg
      //广州2000坐标系
      if(epsg.value === 900914){
        let point = wellknown(object.geomWTK).coordinates
        object.coordinateE = point[0]
        object.coordinateN = point[1]
        object.epsg = 4326
      }
      boreInfo.value = object
		}
		if (options.boreholeId != null) {
			let res = await getEndingInfo({ boreholeId: options.boreholeId })
			if (res.data != null) {
				console.log(res.data)
				isDataLoaded.value = true
				formData.value = res.data
				// 将字符串根据逗号分割成数组，并在每个元素前添加 ukGlobalImageUrl 前缀
				// const urlsArray = res.data.imagesUrls.split(',').map(url => `${ukGlobalImageUrl.value}${url}`);
				// 调用函数进行文件下载和转换
				// downloadFiles(urlsArray).then(tempFileUrls => {
				// 	fileUrl.value = JSON.stringify(tempFileUrls); // 将最终的数组赋值给 fileUrl
				// 	console.log(fileUrl.value); // 输出结果
				// }).catch(error => {
				// 	console.error('Error in downloading files:', error);
				// });
			} else {
				formData.value.endingTime = formatDate(new Date());
			}

		}
	})
	function formatDate(date) {
		const year = date.getFullYear();
		const month = String(date.getMonth() + 1).padStart(2, '0');
		const day = String(date.getDate()).padStart(2, '0');
		const hours = String(date.getHours()).padStart(2, '0');
		const minutes = String(date.getMinutes()).padStart(2, '0');
		const seconds = String(date.getSeconds()).padStart(2, '0');
		return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
	}

	const downloadFile = (url) => {
		return new Promise((resolve, reject) => {
			uni.downloadFile({
				url: url,
				success: (res) => {
					console.log(res)
					if (res.statusCode === 200) {
						// 使用 file: 协议格式化临时文件路径
						resolve(`${res.tempFilePath}`);
					} else {
						reject(`Download failed: ${res.statusCode}`);
					}
				},
				fail: (err) => {
					reject(err);
				}
			});
		});
	};

	const downloadFiles = async (urls) => {
		const tempFileUrls = [];
		for (const url of urls) {
			try {
				const tempFilePath = await downloadFile(url);
				tempFileUrls.push(tempFilePath);
			} catch (error) {
				console.error('Error downloading file:', error);
			}
		}
		console.log(tempFileUrls)
		return tempFileUrls;
	};

	const boreTypeOptions = ref([
		{ text: '原状土', value: '原状土' },
		{ text: '黄泥球', value: '黄泥球' },
		{ text: '水泥浆', value: '水泥浆' },
		{ text: '水玻璃', value: '水玻璃' },
		{ text: '黏土球', value: '黏土球' },
		{ text: '混凝土', value: '混凝土' }
	]);
</script>

<style scoped>

</style>
