<template>

  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="添加原位试验">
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
              <uni-easyinput type="digit" v-model="formData.topDepth" placeholder="请输入试验顶深"
                             @blur="event => onInput(event, 'topDepth')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="试验底深" name="bottomDepth" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.bottomDepth" placeholder="请输入试验底深"
                             @blur="event => onInput(event, 'bottomDepth')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
                    <uni-forms-item v-show="formData.testType!=='标贯'" label="试验击数" name="blowCount" >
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
<!--                    <uni-forms-item label="总杆长" v-show="formData.testType!=='标贯'" name="rodLength" >-->
                    <uni-forms-item label="总杆长"  name="rodLength" >
                      <view class="flex-gap5">
                        <uni-easyinput type="digit" v-model="formData.rodLength" placeholder="请输入总杆长"
                                       @blur="event => onInput(event, 'rodLength')"/>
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
  useNavBar
} from '@/public/hook/useNavBar';

import {
  useDict, useDictSync
} from "@/utils/dict";

import {
  getDesign
} from "@/api/borehole/design";

import {
  uploadStratumDescriptionImage
} from "@/api/borehole/stratumdescription";

import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
import store from '@/store'
import {
  DrillInsituTest
} from "@/public/common/objectType";

import {
  addInsituTest,
} from "@/api/borehole/insitutest";
import {v4 as uuidv4} from 'uuid';
import * as math from "mathjs";

const currentProject = ref()
const boreholeCode = ref('')
const userName = ref('')
const fileUrl = ref()

/*const {
  insitu_test_type_app
} = useDict("insitu_test_type_app") as any*/

const insitu_test_type_app = ref([]);

const boreholeId = ref("");
const formData = ref({} as DrillInsituTest);

onLoad(async (option) => {
  await initDict()
  console.log(option)
  boreholeId.value = option.boreholeId;
  formData.value.boreholeId = boreholeId.value

  formData.value.testType = ""

  formData.value.rodLength = 0

  currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))
  let resBore = await getDesign(boreholeId.value)
  boreholeCode.value = resBore.data.boreholeCode
  userName.value = store.getters.name

  console.log(currentProject.value)
})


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
    formData.value.id = uuidv4().replace(/-/g, '') // 生成 UUID 并去除所有的破折号
    let res: any = await addInsituTest(formData.value);
    if (res.code == 200) {
      uni.showToast({
        title: '添加成功',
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

const num_add = (num1, num2) => {
  var r1, r2, m;
  try {
    r1 = num1.toString().split('.')[1].length;
  } catch (e) {
    r1 = 0;
  }
  try {
    r2 = num2.toString().split(".")[1].length;
  } catch (e) {
    r2 = 0;
  }
  m = Math.pow(10, Math.max(r1, r2));
  return Math.round(num1 * m + num2 * m) / m;
}
const num_subtract = (num1, num2) => {
  var r1, r2, m, n;
  try {
    r1 = num1.toString().split('.')[1].length;
  } catch (e) {
    r1 = 0;
  }
  try {
    r2 = num2.toString().split(".")[1].length;
  } catch (e) {
    r2 = 0;
  }
  m = Math.pow(10, Math.max(r1, r2));
  n = (r1 >= r2) ? r1 : r2;
  return Number((Math.round(num1 * m - num2 * m) / m).toFixed(n));
}
/**
 * 试验击数插槽
 */
const blowCountList = ref([{
  v: "0" as any
}, {
  v: "0" as any
}, {
  v: "0" as any
}]);

const addOneblowCount = () => {
  let temp = {
    v: "0" as any

  };
  blowCountList.value.push(temp);
  // 动探类型下，击数项目变化时重新计算底深
  calculateBottomDepthForDynamicExploration();
}
const subOneblowCount = () => {
  blowCountList.value.pop();
  // 动探类型下，击数项目变化时重新计算底深
  calculateBottomDepthForDynamicExploration();
}

/**
 * 动探类型下计算底深：顶深 + 击数项目数量 × 0.1
 */
const calculateBottomDepthForDynamicExploration = () => {
  if (formData.value.testType && formData.value.testType.indexOf('动探') !== -1 && formData.value.topDepth) {
    const topDepthNumber = math.bignumber(formData.value.topDepth);
    const blowCountLength = math.bignumber(blowCountList.value.length);
    // 底深 = 顶深 + 击数项目数量 × 0.1
    const bottomDepth = math.add(topDepthNumber, math.multiply(blowCountLength, math.bignumber(0.1)));
    formData.value.bottomDepth = Number(math.format(bottomDepth));
    // 自动计算杆长：底深度加上2.0m
    formData.value.rodLength = math.format(math.add(bottomDepth, math.bignumber(2.0)));
  }
}

const isDynamicExploration = ref(false)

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

watch(() => blowCountList.value, (newVal) => {
  if(formData.value.testType!=='标贯'){
  let count = 0;
  for (let i = 0; i < newVal.length; i++) {
    count += Number(newVal[i].v)
  }
  formData.value.totalBlowCount = Number(count);

  }

},{deep:true})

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


watch(() => formData.value.topDepth, (newVal) => {

  // if ( formData.value.topDepth&&formData.value.testType) {
  //   const topDepthNumber = Number(formData.value.topDepth);
  //   if(formData.value.testType === '标贯'){
  //     formData.value.bottomDepth = Number((topDepthNumber + 0.30).toFixed(2));
  //     //自动计算杆长
  //     // 顶深度加上2.3m
  //     formData.value.rodLength = math.format(math.add(math.bignumber(topDepthNumber),math.bignumber(2.3)))
  //   } else if(formData.value.testType.indexOf('动探') != -1 ) {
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


/**
 * 计算击数
 */
formData.value.blowCount = computed(() => {
  let blowCount = "";
  for (let i = 0; i < blowCountList.value.length; i++) {
    if (i != blowCountList.value.length - 1) {
      blowCount += (blowCountList.value[i].v + ',')
    } else {
      blowCount += (blowCountList.value[i].v)
    }
  }


  return blowCount;
}) as any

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
        // 动探类型：底深 = 顶深 + 击数项目数量 × 0.1
        const blowCountLength = math.bignumber(blowCountList.value.length);
        const bottomDepth = math.add(math.bignumber(topDepthNumber), math.multiply(blowCountLength, math.bignumber(0.1)));
        formData.value.bottomDepth = Number(math.format(bottomDepth));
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
