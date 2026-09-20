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
					<uni-forms ref="addDrillHoleForm" :model-value="formData" :rules="rules" validate-trigger="blur"
						:label-width="120" :border="true">
						<uni-forms-item required label="钻机编号" name="rigCode">
							<view
								style="display: flex; align-items: center; width: 100%; background-color: rgba(217, 217, 217, 0.2); padding: 5rpx;">
								<text
									style="flex-grow: 1; color: #000; padding-right: 10rpx;">{{ formData.rigCode }}</text>
								<uni-button @click="toDrillRig" type="primary" size="mini" style="padding: 5rpx;background-color: #F23F58">
									选择钻机
								</uni-button>
							</view>
						</uni-forms-item>

					<uni-forms-item required label="钻机机长" name="rigCaptain">
						<uni-easyinput style="width: calc(70vw - 120px);" v-model="formData.rigCaptain" type="text" placeholder="请填写钻机机长" />
					</uni-forms-item>

					<uni-forms-item required label="开孔时间" name="createTime">
						<uni-datetime-picker v-model="formData.createTime" type="datetime" return-type="string" 
							:clear-icon="false" />
					</uni-forms-item>

					<uni-forms-item  required label="孔位照片" name="imageUrl">
							<view class="image-upload">
								<uk-image-video-input :requiresVideo="true" :fileds="{
						workType:'开孔',
						drillHoleCode:boreholeCode?boreholeCode:'未知钻孔',
						userName:userName?userName:'未知用户',
						projectName:currentProject.projectName?currentProject.projectName:'未知项目'
					}" :cameraType="['camera','watermark','file']" v-model="formData.imageUrl"></uk-image-video-input>
							</view>
						</uni-forms-item>

						<!-- <uni-forms-item label="开孔偏离距离" name="deviationDistance">
				<view class="m-1 mt-2 mb-2" :style="{ color: coordinateOffsetDistanceColor }">
					{{ formData.deviationDistance }}米
				</view>
			</uni-forms-item> -->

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
	import { OpenHole, DrillDesign } from "@/public/common/objectType";
	import ukImageVideoInputVue from '@/components/uk-image-video-input/uk-image-video-input.vue'
	import { addOpenHole, getOpenHole, uploadImage, editOpenHole } from "@/api/borehole/openhole.js";
	import { onShow, onLoad } from "@dcloudio/uni-app";
	import store from '@/store/index.js';
	import { useNavBar } from '@/public/hook/useNavBar';
	import { decodeBoreholeCode, formatBoreholeTitle } from '@/utils/boreholeTitle';
	import config from '@/config'
	import leaflet from '@/pages/common/smallMap/smallMap.vue';
	import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
	import { getDesign, editDesign } from "@/api/borehole/design";
  import wellknown from 'wellknown';
	const currentProject = ref()
	const boreholeCode = ref('')
	const navTitle = computed(() => formatBoreholeTitle('钻孔开孔', boreholeCode.value))
	const userName = ref('')
	const ukGlobalImageUrl = ref(config.fileUrl);



	let formData = ref({} as OpenHole);
	const boreInfo = ref({} as DrillDesign);
	const epsg = ref(4326);
	const rules = ref({
		rigCode: {
			rules: [
				{
					required: true,
					errorMessage: '钻机编号必填',
				},
			],
		},
		rigCaptain: {
			rules: [
				{
					required: true,
					errorMessage: '请填写钻机机长',
				},
			],
		},
		createTime: {
			rules: [
				{
					required: true,
					errorMessage: '请选择开孔时间',
				},
			],
		}
	})

	const addDrillHoleForm = ref(null)
	const fileUrl = ref()
	const isDataLoaded = ref(false);

	const isDisabled = computed(() => isDataLoaded.value);

	const submit = async () => {
		console.log(fileUrl.value)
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
		// 		formData.value.imageUrl = fileNames.join(',');
		// 	} catch (error) {
		// 		console.error('Error uploading files:', error);
		// 	}
		// }

		// 处理开孔时间：如果只选择了日期没有选择时间，自动拼接 00:00:00
		if (formData.value.createTime) {
			const timeStr = formData.value.createTime.trim();
			// 检查是否只有日期部分（格式：YYYY-MM-DD），没有时间部分
			if (/^\d{4}-\d{2}-\d{2}$/.test(timeStr)) {
				formData.value.createTime = `${timeStr} 00:00:00`;
			}
		}

		const valid = await addDrillHoleForm.value.validate();

		if (valid) {
			// if(formData.value.imageUrl){
			// 	formData.value.imageUrl=JSON.stringify(formData.value.imageUrl)
				
			// }
			console.log(formData.value.imageUrl)
			if (isDataLoaded.value) {
				
				console.log("进入编辑")
				console.log(formData.value)
				const res = await editOpenHole(formData.value);
				console.log("编辑结果:", res);
				
				// 检查是否有权限错误
				if (res.code && res.code !== 200) {
					// 错误已经在 offline.ts 中通过 toast 显示了
					return;
				}
				
				uni.showToast({
					title: '编辑成功',
					icon: 'success',
					duration: 2000
				});
        uni.showToast({
          duration: 2000,
          icon: "none",
          title: (res as any).msg
        });
				useNavBar().back()
			} else {
				
				const res = await addOpenHole(formData.value)
        console.log('开孔返回',res)
        
        // 检查是否有权限错误
        if (res.code && res.code !== 200) {
        	// 错误已经在 offline.ts 中通过 toast 显示了
        	return;
        }
        
        if(res.code === 200 || res.success){
          // console.log("添加成功");
          // uni.showToast({
          //   title: '添加成功',
          //   icon: 'success',
          //   duration: 2000
          // });
          if (store.state.settings.offline) {
            const designObj = await getDesign(formData.value.boreholeId);
            console.log(designObj);
            const Obj = designObj.data;
            Obj.boreStatus = 1
            const designEdit = await editDesign(Obj);
          }
        }

        uni.showToast({
          duration: 2000,
          icon: "none",
          title: (res as any).msg
        });

				useNavBar().back()
			}

		} else {
			console.log('error submit!!')
			return false
		}
	}

	const toDrillRig = () => {

		console.log("测试")
		uni.navigateTo({
			url: "/pages/borehole/openHole/listrigs",
			events: {
				choseStratumEvent: (data) => {
					console.log("choseStratumEvent", data);
					formData.value.rigCode = data.drillRigCode;
					formData.value.rigId = data.drillRigId;
					formData.value.rigCaptain = data.drillRigCaptain;
				},
			}
		})


	}

	onLoad(async (options) => {
		currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))
		boreholeCode.value = decodeBoreholeCode(options.boreholeCode)
		let resBore = await getDesign(options.boreholeId)
		boreholeCode.value = resBore.data.boreholeCode
		userName.value = store.getters.name

		console.log(currentProject.value)
		formData.value.openHoleUser = store.getters.name
		formData.value.isHinder = 0
		formData.value.isDeviation = 0
		formData.value.createTime = formatDate(new Date())

		console.log('boreholeId:', options.boreholeId);
		formData.value.boreholeId = options.boreholeId;
		if (options.info != null) {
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

		console.log(options)
		if (options.boreholeId != null) {
			let res = await getOpenHole(options.boreholeId)
			console.log('开孔信息',res)
			if (res.data != null) {
				console.log(res.data)
				formData.value = res.data
				console.log(formData.value.imageUrl)
				
				// if (imageUrlString) {
				// 	// 将字符串根据逗号分割成数组，并在每个元素前添加 ukGlobalImageUrl 前缀
				// 	const urlsArray = imageUrlString.split(',').map(url => `${ukGlobalImageUrl.value}${url}`);

				// 	// 调用函数进行文件下载和转换
				// 	downloadFiles(urlsArray).then(tempFileUrls => {
				// 		fileUrl.value = JSON.stringify(tempFileUrls); // 将最终的数组赋值给 fileUrl
				// 		console.log(fileUrl.value); // 输出结果
				// 	}).catch(error => {
				// 		console.error('Error in downloading files:', error);
				// 	});
				// }
				isDataLoaded.value = true;
			} else {
        // formData.value.createTime = formatDate(new Date())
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
    console.log(`时间： ${year}-${month}-${day} ${hours}:${minutes}:${seconds}`);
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
</script>

<style scoped>

</style>
