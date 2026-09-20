<template>
	<view :style="{ '--message-height': (statusBarHeight + navBarHeight) +'px'}">
		<view class="statusBar" :style="{ height: statusBarHeight + 'px'}" style="background-color: #FFF;"></view>
		<view class="customBar" :style="{ height: navBarHeight + 'px'}">
			<uni-nav-bar  :height="navBarHeight+'px'" @clickLeft="back()" left-icon="back" title="添加项目"></uni-nav-bar>
		</view>
		<scroll-view scroll-y="true" :style="{height:'calc(100vh - '+(statusBarHeight+navBarHeight)+'px)'}">
			<view class="list-card">
				<view class="list-view">

					<uni-forms :border='true' ref="projectForm" :modelValue="newProject" :rules="rules" label-width='120' style="width: 100%">
						<!-- 项目名称 -->
						<uni-forms-item label="项目名称:"  name="projectName">
							<uni-easyinput v-model="newProject.projectName" placeholder="请输入项目名称"></uni-easyinput>
						</uni-forms-item>
            <!-- 项目名称 -->
            <uni-forms-item label="项目图片:">
              <uni-file-picker
                  :auto-upload="false"
                  :limit="1"
                  ref="fileRef"
                  @select="upload"
                  fileMediatype="image" :image-styles="imageStyles"
                  :del-icon="true"
                  return-type="object"
              ></uni-file-picker>
            </uni-forms-item>

						<!-- 项目代码 -->
						<uni-forms-item label="项目代码:" name="projectCode">
							<uni-easyinput v-model="newProject.projectCode" placeholder="请输入项目代码"></uni-easyinput>
						</uni-forms-item>

						<!-- 项目类型 -->
						<uni-forms-item label="项目类型:" name="projectType">
<!--							<uni-easyinput v-model="newProject.projectType" placeholder="请输入项目类型"></uni-easyinput>-->
<!--              <uni-data-select-->
<!--                  v-model="newProject.projectType"-->
<!--                  :localdata="uk_project_type"-->
<!--              ></uni-data-select>-->
<!--              <picker @change="projectTypePickerChange" :value="index" :range="projectTypeList">-->
<!--                <uni-easyinput  disabled v-model="newProject.projectType" placeholder="请选择项目类型"></uni-easyinput>-->
<!--              </picker>-->
              <uk-select-input v-model="newProject.projectType" :fileds="{}"
                               :selectList="uk_project_type"></uk-select-input>
						</uni-forms-item>

						<!-- 计划开始时间 -->
						<uni-forms-item label="计划开始时间:" name="projectPlanStartTime">
							<uni-datetime-picker v-model="newProject.projectPlanStartTime" type="date"
								placeholder="请选择开始时间"></uni-datetime-picker>
						</uni-forms-item>

						<!-- 计划结束时间 -->
						<uni-forms-item label="计划结束时间:" name="projectPlanEndTime">
							<uni-datetime-picker v-model="newProject.projectPlanEndTime" type="date"
								placeholder="请选择结束时间"></uni-datetime-picker>
						</uni-forms-item>

						<!-- 所在区域 -->
<!--						<uni-forms-item label="所在区域:" name="projectArea">-->
<!--							<uni-easyinput v-model="newProject.projectArea" placeholder="请输入所在区域"></uni-easyinput>-->
<!--						</uni-forms-item>-->

						<!-- 详细地址 -->
						<uni-forms-item label="项目位置:" name="projectLocation" >
							<uni-easyinput  v-model="newProject.projectLocation" placeholder="请输入详细地址" suffixIcon="location-filled" @iconClick="chooseLocation" ></uni-easyinput>
						</uni-forms-item>

						<!-- 项目经纬度 -->
<!--						<uni-forms-item label="项目经纬度:" name="projectCoordinates">-->
<!--							<uni-easyinput v-model="newProject.projectCoordinates"-->
<!--								placeholder="请输入项目经纬度"></uni-easyinput>-->
<!--						</uni-forms-item>-->

						<!-- 勘察单位 -->
						<uni-forms-item label="勘察单位:" name="surveyCompany">
<!--							<uni-easyinput v-model="newProject.surveyCompany" placeholder="请输入勘察单位"></uni-easyinput>-->
              <uk-select-input v-model="newProject.surveyCompany" :fileds="{}" :showPlus="false"
                               :selectList="outCompanyList"></uk-select-input>
						</uni-forms-item>

						<!-- 土工试验单位 -->
						<uni-forms-item label="土工试验单位:" name="soilTestCompany">
<!--							<uni-easyinput v-model="newProject.soilTestCompany" placeholder="请输入土工试验单位"></uni-easyinput>-->
              <uk-select-input v-model="newProject.soilTestCompany" :fileds="{}" :showPlus="false"
                               :selectList="outCompanyList"></uk-select-input>
						</uni-forms-item>

						<!-- 业主单位 -->
						<uni-forms-item label="业主单位:" name="ownerCompany">
<!--							<uni-easyinput v-model="newProject.ownerCompany" placeholder="请输入业主单位"></uni-easyinput>-->
              <uk-select-input v-model="newProject.ownerCompany" :fileds="{}" :showPlus="false"
                               :selectList="outCompanyList"></uk-select-input>
						</uni-forms-item>

						<!-- 分包单位 -->
						<uni-forms-item label="分包单位:" name="subpackageCompany">
<!--							<uni-easyinput v-model="newProject.subpackageCompany" placeholder="请输入分包单位"></uni-easyinput>-->
              <uk-select-input v-model="newProject.subpackageCompany" :fileds="{}" :showPlus="false"
                               :selectList="outCompanyList"></uk-select-input>
						</uni-forms-item>

						<!-- 项目描述 -->
						<uni-forms-item label="项目描述:" name="projectDescription">
							<uni-easyinput type="textarea" v-model="newProject.projectDescription"
								placeholder="请输入项目描述"></uni-easyinput>
						</uni-forms-item>

						<!-- 项目图片 URL，假设使用文件上传按钮或图片选择器 -->

					</uni-forms>
				</view>
			</view>
			<button v-debounce  class="primary-button" @click="submit('projectForm')">提交</button>
		</scroll-view>
	</view>
</template>

<script setup>
import { ref, reactive ,computed,onMounted,watch} from 'vue';
import store from '@/store'
import {useDict,useDictSync} from "@/utils/dict";
import {
  onLoad,
  onShow,onPullDownRefresh,onHide
} from "@dcloudio/uni-app";
import {uploadProjectImage,addProject,listCompanies} from "@/api/home/project";
import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
import config from '@/config'
import {getToken} from "@/utils/auth";


const index = ref(0)
const fileRef = ref(null)
const outCompanyList = ref([])
const statusBarHeight = computed(() => {
  console.log('statusBar',store.getters.statusbar)
  return store.getters.statusbar
});
const customBarHeight = computed(() => {
  console.log('customBar',store.getters.custombar)
  return store.getters.custombar
});
const navBarHeight =computed(() => {
  console.log('navBarHeight',store.getters.custombar - store.getters.statusbar)
  return store.getters.custombar - store.getters.statusbar
});


const imageStyles=ref({
  width:64,
  height:64,
  border:{
    color:"#ff5a5f",
    width:2,
    style:'dashed',
    radius:'2px'
  }
})

const newProject = ref({
  projectName: '',
  projectCode: '',
  projectLeader: -1,
  projectPlanStartTime: '',
  projectPlanEndTime: '',
  projectType: '',
  projectStage: "未开始",
  projectLocation: '',
  projectArea: '',
  projectCoordinates: '',
  surveyCompany: '',
  soilTestCompany: '',
  ownerCompany: '',
  subpackageCompany: '',
  projectDescription: '',
  projectImageUrl: '',
});

const file = ref()

const uk_project_type = ref([]);

const rules = ref({
  projectName: {
    // name 字段的校验规则
    rules:[
      // 校验 name 不能为空
      {
        required: true,
        errorMessage: '项目名称',
      },
      // 对name字段进行长度验证
      {
        minLength: 3,
        maxLength: 20,
        errorMessage: '项目名称长度在 {minLength} 到 {maxLength} 个字符',
      }
    ],
    validateTrigger:'submit'
  },
  projectCode: {
    // name 字段的校验规则
    rules:[
      // 校验 name 不能为空
      {
        required: true,
        errorMessage: '请输入项目编号',
      },
      // 对name字段进行长度验证
      {
        minLength: 3,
        maxLength: 20,
        errorMessage: '项目编号在 {minLength} 到 {maxLength} 个字符',
      }
    ],
    validateTrigger:'submit'
  },
  projectPlanStartTime: {
    // name 字段的校验规则
    rules:[
      // 校验 name 不能为空
      {
        required: true,
        errorMessage: '请输入项目结束时间',
      },
    ],
    validateTrigger:'submit'
  },
  projectPlanEndTime: {
    // name 字段的校验规则
    rules:[
      // 校验 name 不能为空
      {
        required: true,
        errorMessage: '请输入项目开始时间',
      },
    ],
    validateTrigger:'submit'
  },
  projectType: {
    // name 字段的校验规则
    rules:[
      // 校验 name 不能为空
      {
        required: true,
        errorMessage: '请选择项目类型',
      },
    ],
    validateTrigger:'submit'
  },
  projectLocation: {
    // name 字段的校验规则
    rules:[
      // 校验 name 不能为空
      {
        required: true,
        errorMessage: '请输入项目位置',
      },
      // 对name字段进行长度验证
      {
        minLength: 3,
        maxLength: 64,
        errorMessage: '项目位置在 {minLength} 到 {maxLength} 个字符',
      }
    ],
    validateTrigger:'submit'
  },
})

const projectForm = ref(null);
const tempFilePaths = ref([])

onShow(()=>{

  console.log('项目新增')
})

onHide((()=>{

}))




onMounted(async () => {
 await initDict()
  initOutCompanyList()
})

async function initDict() {
// 获取字典数据
  const dicts = await useDictSync(
      "uk_project_type"
  );
  // 赋值给响应式数据
  uk_project_type.value = dicts.uk_project_type;
}

function initOutCompanyList(){

  listCompanies({
    companyName:"",
    pageNum: 1,
    pageSize: 99999,
  }).then(response => {
    if(response.rows){
      let  list = response.rows.map(item => {
        return {
          text: item.companyName,
          value: item.companyName
        }
      })
      outCompanyList.value = list
    }
  });

}


const submit = (ref) => {
  projectForm.value.validate().then( async () => {
    // 处理表单提交
    console.log('项目提交信息:', newProject.value);
    console.log('路径信息:', tempFilePaths.value);
    if(tempFilePaths.value[0]){
      console.log('tempFilePaths.value[0]',tempFilePaths.value[0])
      let res = await uploadProjectImage({name:'file',filePath: tempFilePaths.value[0]})
      console.log('上传结果',res)
      if(res.code == 200){
        newProject.value.projectImageUrl = res.fileName
      }
    } else {
      uni.showToast({
        title: '项目图片未上传',
        icon: 'error',
        duration: 1500,
      })
      return
    }
    addProject(newProject.value).then(res => {
      if(res.code == 200){
        uni.showToast({
          title: '新增项目成功',
          icon: 'success',
          duration: 2000,
          success: () => {
            setTimeout(() => {
              uni.navigateBack({
                delta: 1
              })
            }, 2000);
          }
        })
        // uni.navigateBack({
        //   delta: 1
        // })
      }
     })
  }).catch((error) => {
    console.log('校验失败',error)
  })
};



function upload(event) {
  // console.log('event',event)
  // if (event.detail && event.detail.tempFiles) {
  //   file.value = event.detail.tempFiles[0];
  //   console.log('文件变化',this.file)
  // }
  // const tempFilePaths = event.tempFilePaths;
  // //获取图片临时路径
  // const imgUrl=tempFilePaths[0]
  // uni.uploadFile({
  //   //图片上传地址
  //   url: `${config.baseUrl}/common/upload`,
  //   file: imgUrl,
  //   //上传名字，注意与后台接收的参数名一致
  //   //设置请求头
  //   header:{"Content-Type": "multipart/form-data"},
  //   //请求成功，后台返回自己服务器上的图片地址
  //   success: (uploadFileRes) => {
  //     console.log('uploadFileRes',uploadFileRes);
  //   }
  // })
  tempFilePaths.value = JSON.parse(JSON.stringify(event.tempFilePaths));//e是获取的图片源
  // uni.uploadFile({
  //   url: `${config.baseUrl}/common/upload`, //上传图片的后端接口
  //   filePath: tempFilePaths.value[0],
  //   name: 'file',
  //   header: {"Content-Type": "multipart/form-data", "Authorization": "Bearer " + getToken()},
  //   success: res => {
  //     console.log('上传成功:', JSON.parse(res.data))
  //     let img = JSON.parse(res.data)
  //     newProject.value.projectImageUrl = img.fileName ? img.fileName : '';
  //   }
  // })
}

// const header = ref({ Authorization: "Bearer " + getToken() })

const back = () => {
  uni.navigateBack({
    delta: 1,
  });
};

function chooseLocation(){

  uni.navigateTo({
    url: '/pages/home/locationChoose/index',
    events: {
      // 为指定事件添加一个监听器，获取被打开页面传送到当前页面的数据
      locationEventData: function(data) {
        console.log('位置选择页面数据',data)
        if(data.projectCoordinates){
          let coordinates = data.projectCoordinates.split(',')
          newProject.value.projectLocation = data.projectLocation;
          newProject.value.projectCoordinates =`POINT(${coordinates[0]} ${coordinates[1]} 0)`;
          newProject.value.projectArea = data.projectArea;
        }
      }
    }
  });
}
</script>

<style scoped lang="scss">
	/*  #ifdef MP-WEIXIN  */
	:deep(.uni-popup-message) {
		margin-top: var(--message-height);
	}

	/*  #endif  */

	.customBar {
		width: 100vw;
	}

	.form-content {

		width: 450rpx;
		display: flex;

		flex-wrap: wrap;
	}



	:deep(.uni-forms-item__label .label-text) {
		font-size: 16px;
		color: #181717;
	}

	:deep(.uni-forms-item__content) {
		padding-right: 20rpx;
		width: 100%;
		box-sizing: border-box;
		min-height: 36px;
		flex: 1;
		display: flex;
		justify-content: flex-end;
		align-items: center;
	}

	.item-textarea {
		width: 750rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.stratumCode-item {
		flex-grow: 1;
		background-color: #F0EFF5;
		border-radius: 1px;
	}

	.stratumCode-view {
		width: 350rpx;
		display: flex;
		font-size: 14px;
		justify-content: space-around;
	}



	// 2022年8月30日
	// 2022年8月30日
	// 2022年8月30日
	// 2022年8月30日
	// 2022年8月30日


	.list-card {
		width: 720rpx;
		margin-left: 15rpx;
		margin-top: 20rpx;
		padding: 20rpx 0rpx;
		background-color: white;
		border-radius: 10px;
	}


	.list-view {
		width: 680rpx;
		margin-left: 20rpx;
		background-color: white;
    padding-left: 10px;
    padding-right: 1px;
		display: flex;
		justify-content: center;
		flex-direction: column;
		align-items: center;

		border-radius: 10px;
	}


	:deep(uni-forms) {
		margin-left: 55rpx;
		width: 640rpx;
	}

	:deep(.is-required) {
		color: transparent;
		background: url(@/static/images/ico/star-orange.png) center no-repeat;
		width: 10px;
		height: 8px;
		margin-left: -10px;
	}

	:deep(.uni-forms-item__label .label-text) {
		font-size: 13px;
		font-family: PingFang SC-Medium, PingFang SC;
		font-weight: 500;
		color: rgba(51, 60, 79, 0.7);
		line-height: 15px;
	}

	:deep(.uni-forms-item) {
		padding: 7px 0px;
	}

	.magnifying-glass {

		width: 16px;
		height: 36px;
		// padding-top: 10px;

		background: url(@/static/images/ico/magnifying-glass-orange.png) center no-repeat;
	}






	.list-view-gray-bg {
		width: 680rpx;
		margin-left: 20rpx;
		display: flex;
		justify-content: center;
		flex-direction: column;
		align-items: center;
		border-radius: 10px;
		background-color: rgba(225, 225, 225, 0.17);
	}

	.description {

		width: 640rpx;
		font-size: 13px;
		font-family: PingFang SC-Bold, PingFang SC;
		font-weight: bold;
		color: #333C4F;
		line-height: 15px;

	}

	.image-title {
		font-size: 13px;
		font-family: PingFang SC-Medium, PingFang SC;
		font-weight: 500;
		color: #333C4F;
		padding-top: 11px;
		margin-left: 40rpx;
	}


	.images-view-list {
		width: 700rpx;
		display: flex;
		justify-content: flex-start;
		align-content: space-around;
		flex-wrap: wrap;
		background-color: #FFFFFF;
		margin: 20rpx 40rpx;

	}

	.image {
		width: 300rpx;
		height: 300rpx;
		border-radius: 10px;
	}

	.images-view {

		width: 310rpx;
		height: 310rpx;
		border-radius: 10px;
		padding: 10rpx;
	}

	.list-view-white-bg {
		width: 680rpx;
		margin-left: 20rpx;
		background-color: white;
		display: flex;
		justify-content: center;
		flex-direction: column;
		align-items: center;
		border-radius: 10px;
	}

	.orange-button {
		margin: 20rpx 55rpx;
		width: 640rpx;
		height: 51px;
		background: #FD6C40;
		box-shadow: 0px 4px 8px 0px rgba(253, 108, 64, 0.25);
		border-radius: 73px 73px 73px 73px;
		opacity: 1;

		font-size: 15px;
		font-family: PingFang SC-Medium, PingFang SC;
		font-weight: 500;
		color: #FFFFFF;

		display: flex;
		justify-content: center;
		align-items: center;
	}

	:deep(.file-picker__box-content.is-add) {
		background: url(@/static/images/boreData/image-add-bg.png) repeat center;
	}

	:deep(.is-add .icon-add) {
		background-color: transparent;
	}


	.uni-file-picker-body {
		// border-width: 1px;
		// border-style: inset;
		// border-color: #f1f1f1;
		width: 310rpx;
		height: 310rpx;
		border-radius: 10px;
		padding: 10rpx;
		display: flex;
		justify-content: space-around;
		align-content: space-around;
	}
</style>
