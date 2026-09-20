<template>

  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="编辑原位试验">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">

    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" border :model="formData" :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%">

          <uni-forms-item label="试验类型" name="testType" required>
            <!--            <uni-data-select
                            v-model="formData.testType"
                            :localdata="insitu_test_type_app"
                            :clear="false"
                        ></uni-data-select>-->
            <uk-select-input v-model="formData.testType" :fileds="{onlyChose:true}"
                             :selectList="insitu_test_type_app"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="试验顶深" name="topDepth" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.topDepth" placeholder="请输入试验顶深" @blur="event => onInput(event, 'topDepth')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="试验底深" name="bottomDepth" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.bottomDepth" placeholder="请输入试验底深" @blur="event => onInput(event, 'bottomDepth')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
                    <uni-forms-item label="试验击数" v-show="formData.testType!=='标贯'" name="blowCount" >
                      <view class="d-flex flex-column align-items-end">
                        <view class="w-100 d-flex flex-column align-items-end" style="text-align: right; ">
                          <uni-number-box class="blowCountList" v-for="item in blowCountList"
                                          style="margin-top: 10rpx; border-bottom: 0.1px solid #ececec; text-align: center;"
                                          @blur="(event)=>{item.v = event.detail.value}"
                                          v-model="item.v" :min='0'  :step="1"/>
                        </view>

                        <view v-if="isDynamicExploration" class="d-flex w-50 justify-content-around">

                          <view class="add-blow-count" @click="addOneblowCount()">
                          </view>
                          <view class="delete-blow-count" @click="subOneblowCount()">
                          </view>

                        </view>
                      </view>
                    </uni-forms-item>

          <uni-forms-item label="总击数" name="totalBlowCount" required>
            <uni-easyinput type="digit" v-model="formData.totalBlowCount" placeholder="请输入总击数" />
          </uni-forms-item>
<!--                    <uni-forms-item label="总杆长" v-show="formData.testType!=='标贯'" name="rodLength" required>-->
                    <uni-forms-item label="总杆长"  name="rodLength" required>
                      <view class="flex-gap5">
                        <uni-easyinput type="digit" v-model="formData.rodLength" placeholder="请输入总杆长" @blur="event => onInput(event, 'rodLength')"/>
                        <view>米</view>
                      </view>
                    </uni-forms-item>

          <uni-forms-item :requiresVideo="true" label="原位试验图片" name="imageUrl">
            <uk-image-video-input style="background: white" :limit="5"
                                  :fileds="{
		            workType:'原位试验',
		            drillHoleCode:boreholeCode?boreholeCode:'未知钻孔',
		            userName:userName?userName:'未知用户',
		            projectName:currentProject.projectName?currentProject.projectName:'未知项目'
          }" :cameraType="['camera','watermark','file']" v-model="formData.imageUrl" :requiresVideo="true"></uk-image-video-input>
          </uni-forms-item>
        </uni-forms>
      </view>
    </view>

    <view class="d-flex mt-3 pb-3">
      <button v-debounce class="primary-button" @click="submit">提交</button>
    </view>

  </scroll-view>
</template>

<script setup lang="ts">
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";

import {
  computed,
  onMounted,
  ref,
  watch
} from "vue"

import {
  uploadStratumDescriptionImage
} from "@/api/borehole/stratumdescription";
import {
  useNavBar
} from '@/public/hook/useNavBar';

import {
  useDict, useDictSync
} from "@/utils/dict";
import {
  DrillInsituTest
} from "@/public/common/objectType";

import {
  getInfo,
  editInsituTest
} from "@/api/borehole/insitutest";

import {
  getDesign
} from "@/api/borehole/design";
import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
import store from '@/store'
import config from '@/config'
import * as math from "mathjs";

const currentProject = ref()
const boreholeCode = ref('')
const userName = ref('')
const fileUrl = ref('')
const ukGlobalImageUrl = ref(config.fileUrl);

/*const {
  insitu_test_type_app
} = useDict("insitu_test_type_app") as any*/

const insitu_test_type_app = ref([]);

const boreholeId = ref("");
const formData = ref({} as DrillInsituTest);
const currentId = ref("");
const isDynamicExploration = ref(false)

const rules = ref({
  testType: {
    rules: [
      {
        required: true,
        errorMessage: '请选择试验类型',
      }
    ]
  },
  topDepth: {
    rules: [{
      required: true,
      errorMessage: '请输入实验顶深',
    }]
  },
  blowCount: {
    rules: [{
      required: false,
      errorMessage: '请输入实验击数',
    }]
  },
  totalBlowCount: {
    rules: [{
      required: true,
      errorMessage: '请输入总击数',
    }]
  },
  rodLength: {
    rules: [{
      required: false,
      errorMessage: '请输入总杆长',
    }]
  },
})


const form = ref(null)

/**
 * 试验击数插槽
 */
const blowCountList = ref([{
  v: '0' as any
}, {
  v: '0' as any
}, {
  v: '0' as any
}]);

onLoad(async (option) => {
  await initDict()
  console.log(option)
  currentId.value = option.id;

  currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))

  userName.value = store.getters.name

  await getInsituTestInfo();
  initBlowCountList(formData.value.blowCount)


  /**
   * 计算总击数的值
   */
  // formData.value.totalBlowCount = computed(() => {
  //   let count = 0;
  //   for (let i = 0; i < blowCountList.value.length; i++) {
  //     count += Number(blowCountList.value[i].v)
  //   }
  //
  //   if (Number(count) == 0) {
  //     return ""
  //   }
  //   return Number(count);
  // }) as any

  /**
   * 计算击数
   */
  // formData.value.blowCount = computed(() => {
  //   let blowCount = "";
  //   for (let i = 0; i < blowCountList.value.length; i++) {
  //     if (i != blowCountList.value.length - 1) {
  //       blowCount += (blowCountList.value[i].v + ',')
  //     } else {
  //       blowCount += (blowCountList.value[i].v)
  //     }
  //   }
  //
  //   console.log('blowCount', blowCount)
  //   return blowCount;
  // }) as any

})

watch(() => blowCountList.value, (newVal) => {
  if(formData.value.testType!=='标贯'){
    let count = 0;
    for (let i = 0; i < newVal.length; i++) {
      count += Number(newVal[i].v)
    }
    formData.value.totalBlowCount = Number(count);

    let blowCount = "";
    for (let i = 0; i < newVal.length; i++) {
      if (i != newVal.length - 1) {
        blowCount += (newVal[i].v + ',')
      } else {
        blowCount += (newVal[i].v)
      }
    }
    formData.value.blowCount = blowCount
    console.log('blowCount', formData.value.blowCount)
    console.log('totalBlowCount', formData.value.totalBlowCount)
  } else {

  }

},{deep:true})

watch(() => formData.value.testType, (newValue, oldValue) => {
  console.log(newValue);
  if (newValue.indexOf("动探") >= 0) {
    isDynamicExploration.value = true
  } else {
    isDynamicExploration.value = false
    blowCountList.value = [{
      v: "0" as any
    }, {
      v: "0" as any
    }, {
      v: "0" as any
    }]
  }
});


const initBlowCountList = (blowCount: string) => {

  if (blowCount) {
    let strList = blowCount.split(',');
    blowCountList.value = [];
    for (let i = 0; i < strList.length; i++) {
      blowCountList.value.push({
        v: Number(strList[i])
      });
      // blowCountList.value[i].v = Number(strList[i])
    }
    console.log(blowCountList.value)

  }


}

const getInsituTestInfo = async () => {
  let res = await getInfo(currentId.value) as any
  formData.value = res.data;
  let resBore = await getDesign(res.data.boreholeId)
  boreholeCode.value = resBore.data.boreholeCode
  /*  if (res.data.imageUrl) {
      /!* fileUrl.value = JSON.stringify([(ukGlobalImageUrl.value + res.data.imageUrl)])
       console.log('fileUrl.value', fileUrl.value)*!/

      // 将字符串根据逗号分割成数组，并在每个元素前添加 ukGlobalImageUrl 前缀
      const urlsArray = res.data.imageUrl.split(',').map(url => `${ukGlobalImageUrl.value}${url}`);
      // 调用函数进行文件下载和转换
      downloadFiles(urlsArray).then(tempFileUrls => {
        fileUrl.value = JSON.stringify(tempFileUrls); // 将最终的数组赋值给 fileUrl
        console.log(fileUrl.value); // 输出结果
      }).catch(error => {
        console.error('Error in downloading files:', error);
      });
    }*/
}
const submit = async () => {

  // if (formData.value.testType.indexOf("标贯") >= 0 && formData.value.totalBlowCount > 50) {
  //   uni.showToast({
  //     title: "标贯总击数不能大于50",
  //     icon: "none"
  //   })
  //   return;
  // }

  console.log(formData.value)
  form.value.validate().then(async response => {
    /*    if (fileUrl.value) {
          try {
            let fileUrlArray = JSON.parse(fileUrl.value);
            console.log('fileUrl.value', fileUrlArray)
            const fileNames: string[] = [];

            for (let i = 0; i < fileUrlArray.length; i++) {
              console.log(fileUrlArray[i])
              let res = await uploadStratumDescriptionImage({name: 'file', filePath: fileUrlArray[i]});
              if (res.fileName) {
                fileNames.push(res.fileName);
              }
            }
            formData.value.imageUrl = fileNames.join(',');

          } catch (e) {
            console.error('Error parsing JSON:', e);
          }
        }*/
    let res: any = await editInsituTest(formData.value);
    if (res.code == 200) {
      uni.showToast({
        title: '修改成功',
        duration: 2000
      });
      uni.navigateBack()
    } else {
      uni.showToast({
        title: res.msg,
        icon: "none",
        duration: 2000
      });
    }
  }).catch(err => {
    console.log(err)
  })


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


const addOneblowCount = () => {
  let temp = {
    v: '0' as any

  };
  blowCountList.value.push(temp);
}
const subOneblowCount = () => {
  blowCountList.value.pop();
  console.log(blowCountList.value)
}


/*watch(() => formData.value.topDepth, (newVal) => {

  if (formData.value.testType.indexOf("标贯") >= 0 && formData.value.topDepth != null) {
    const topDepthNumber = Number(formData.value.topDepth);
    formData.value.bottomDepth = Number((topDepthNumber + 0.45).toFixed(2));
    console.log(formData.value.bottomDepth)
  }
})*/


watch(() => formData.value.topDepth, (newVal) => {

  // if ( formData.value.topDepth &&formData.value.testType) {
  //   const topDepthNumber = Number(formData.value.topDepth);
  //   if(formData.value.testType === '标贯'){
  //     formData.value.bottomDepth = Number((topDepthNumber + 0.30).toFixed(2));
  //     //自动计算杆长
  //     // 顶深度加上2.3m
  //     formData.value.rodLength = math.format(math.add(math.bignumber(topDepthNumber),math.bignumber(2.3)))
  //   } else if(formData.value.testType.indexOf('动探') != -1 )  {
  //     formData.value.bottomDepth = Number((topDepthNumber + 0.30).toFixed(2));
  //     // 自动计算杆长
  //     // 底深度加上2.0m
  //     formData.value.rodLength = math.format(math.add(math.bignumber(formData.value.bottomDepth),math.bignumber(2.0)))
  //   }
  //   console.log(formData.value.bottomDepth)
  // }
})

watch(() => formData.value.bottomDepth, (newVal) => {

  // if ( formData.value.bottomDepth &&formData.value.testType) {
  //   if(formData.value.testType === '标贯'){
  //     //自动计算杆长
  //     // 顶深度加上2.3m
  //     if(formData.value.topDepth){
  //       formData.value.rodLength = math.format(math.add(math.bignumber(formData.value.topDepth),math.bignumber(2.3)))
  //     }
  //   } else if(formData.value.testType.indexOf('动探') != -1 ) {
  //     // 自动计算杆长
  //     // 底深度加上2.0m
  //     formData.value.rodLength = math.format(math.add(math.bignumber(formData.value.bottomDepth),math.bignumber(2.0)))
  //   }
  // }
})


async function initDict() {
// 获取字典数据
  const dicts = await useDictSync("insitu_test_type_app");

  // 赋值给响应式数据
  insitu_test_type_app.value = dicts.insitu_test_type_app

}

const onInput = (event, fieldName, decimalPlaces = 2) => {
  let value = event.detail.value;
  if (value.includes('.')) {
    const [integerPart, decimalPart] = value.split('.');
    value = `${integerPart}.${decimalPart.slice(0, decimalPlaces)}`;
  }
  formData.value[fieldName] = value;
  if(fieldName === 'topDepth'){
    // 自动计算杆长
    if ( formData.value.topDepth&&formData.value.testType) {
      const topDepthNumber = Number(formData.value.topDepth);
      if(formData.value.testType === '标贯'){
        formData.value.bottomDepth = Number((topDepthNumber + 0.30).toFixed(2));
        //自动计算杆长
        // 顶深度加上2.3m
        formData.value.rodLength = math.format(math.add(math.bignumber(topDepthNumber),math.bignumber(2.3)))
      } else if(formData.value.testType.indexOf('动探') != -1 ) {
        formData.value.bottomDepth = Number((topDepthNumber + 0.30).toFixed(2));
        // 自动计算杆长
        // 底深度加上2.0m
        formData.value.rodLength = math.format(math.add(math.bignumber(formData.value.bottomDepth),math.bignumber(2.0)))
      }
    }
  } else if(fieldName === 'bottomDepth'){
    // 自动计算杆长
    if ( formData.value.bottomDepth &&formData.value.testType) {
      if(formData.value.testType === '标贯'){
        //自动计算杆长
        // 顶深度加上2.3m
        if(formData.value.topDepth){
          formData.value.rodLength = math.format(math.add(math.bignumber(formData.value.topDepth),math.bignumber(2.3)))
        }
      } else if(formData.value.testType.indexOf('动探') != -1 ) {
        // 自动计算杆长
        // 底深度加上2.0m
        formData.value.rodLength = math.format(math.add(math.bignumber(formData.value.bottomDepth),math.bignumber(2.0)))
      }
    }
  }

}
</script>

<style scoped>
.add-blow-count {
  /* border-bottom: 0.5px; */
  width: 40px;
  height: 40px;
  background: url(@/static/images/ico/add-dark.png);
}

.delete-blow-count {
  width: 40px;
  height: 40px;
  background: url(@/static/images/ico/delete-dark.png);
}

.blowCountList >>> .uni-numbox__value {
  text-align: center !important;
}

.example {
  padding: 15px;
}
</style>
