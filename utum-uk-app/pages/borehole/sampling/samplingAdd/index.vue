<template>

  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" :title="pageTitle">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">

    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" :model="formData" border :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%">

          <uni-forms-item v-if="conversionMode" label="所属钻孔" name="boreholeId" required>
            <picker mode="selector" :range="boreholeOptions" range-key="boreholeCode"
                    :value="selectedBoreholeIndex" @change="onBoreholeChange">
              <view class="borehole-picker">
                <text :class="{ placeholder: !formData.boreholeId }">{{ selectedBoreholeLabel }}</text>
                <uni-icons type="right" size="16" color="#9aa1a9" />
              </view>
            </picker>
          </uni-forms-item>

          <uni-forms-item v-if="conversionMode" label="取样日期" name="samplingTime" required>
            <uni-datetime-picker class="full-click-date" v-model="samplingDateText" type="date"
                                 placeholder="请选择实际取样日期" />
          </uni-forms-item>

          <uni-forms-item label="取样类型" name="samplingType" required>
            <!--            <uni-data-select
                            v-model="formData.samplingType"
                            :localdata="sampling_type"
                            :clear="false"
                        ></uni-data-select>-->
            <uk-select-input v-model="formData.samplingType" :fileds="{onlyChose:true}"
                             :selectList="sampling_type"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="取样编号" name="samplingCode" required>
            <uni-easyinput type="text" v-model="formData.samplingCode" placeholder="请输入取样编号"/>
          </uni-forms-item>
          <uni-forms-item label="取样顶深" name="topDepth" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.topDepth" placeholder="请输入取样顶深"
                             @blur="event => onInput(event, 'topDepth')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="取样底深" name="bottomDepth" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.bottomDepth" placeholder="请输入取样底深"
                             @blur="event => onInput(event, 'bottomDepth')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="地层名称" name="stratumName" required v-if="formData.samplingType!='水样'">
            <view style="display: flex;gap: 10px">

              <uni-easyinput class="w-75" v-model="formData.stratumName"></uni-easyinput>

              <view @click="getLayerName" class="match-orange ms-1 "></view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="样品码:">
            <view class="flex-gap5">
              <uni-easyinput  v-model="formData.sampleRqCode"
                             placeholder="请扫描样品二维码/条形码"/>
              <view class="scan" @click="scanQrCode()"></view>
            </view>

          </uni-forms-item>
          <uni-forms-item label="取土类型" name="soilSampleType" required v-if="formData.samplingType=='土样'">
            <!--            <uni-combox :candidates="soil_sample_type.map(item => item.value)" placeholder="请选择或输入取土类型"
                                    v-model="formData.soilSampleType"></uni-combox>-->
            <uk-select-input v-model="formData.soilSampleType" :fileds="{}"
                             :selectList="soil_sample_type"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="取水类型" name="waterSampleType" required v-if="formData.samplingType=='水样'">
            <!--            <uni-combox :candidates="water_sample_type.map(item => item.value)" placeholder="请选择或输入取水类型"
                                    v-model="formData.waterSampleType"></uni-combox>-->
            <uk-select-input v-model="formData.waterSampleType" :fileds="{}"
                             :selectList="water_sample_type"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="取样工具" name="samplingTool" v-if="formData.samplingType=='土样'">
            <!--            <uni-combox :candidates="sampling_tool.map(item => item.value)" placeholder="请选择或输入取样工具"
                                    v-model="formData.samplingTool"></uni-combox>-->
            <uk-select-input v-model="formData.samplingTool" :fileds="{}"
                             :selectList="sampling_tool"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="样品描述" name="description">
            <uni-easyinput type="textarea" v-model="formData.description" placeholder="请输入样品描述"/>
          </uni-forms-item>
          <uni-forms-item label="样品图片" name="imageUrl">
            <uk-image-video-input style="background: white" :limit="5"
                                  :fileds="{
		            workType:'取样',
		            drillHoleCode:boreholeCode?boreholeCode:'未知钻孔',
		            userName:userName?userName:'未知用户',
		            projectName:currentProject.projectName?currentProject.projectName:'未知项目'
          }" :cameraType="['camera','watermark','file']" v-model="formData.imageUrl" :requiresVideo="true" ></uk-image-video-input>
          </uni-forms-item>
        </uni-forms>
      </view>
    </view>
    <view class="d-flex mt-3 pb-3" :class="{ 'conversion-actions': conversionMode }">
      <button v-if="conversionMode" class="cancel-button" @click="saveTemporaryDraft">保存临时信息</button>
      <button v-debounce class="primary-button" @click="submit">{{ conversionMode ? '转为正式取样' : '提交' }}</button>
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
  useDict, useDictSync
} from "@/utils/dict";


import {
  getDesign,
  getBoreHoleList
} from "@/api/borehole/design";

import {
  uploadStratumDescriptionImage
} from "@/api/borehole/stratumdescription";

import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
import store from '@/store'
import {
  useNavBar
} from '@/public/hook/useNavBar';
import {
  DrillSampling
} from "@/public/common/objectType";

import {
  addSampling,
  matchStratum,
  getNextSamplingCode
} from "@/api/borehole/sampling";

import {
  useRvo
} from '@/public/hook/useRvo';
import {v4 as uuidv4} from 'uuid';

import * as math from 'mathjs'
import { scan as hwScan } from '@/uni_modules/hw-scankit'
import { getTemporarySampling, convertTemporarySampling, updateTemporarySampling } from '@/api/soiltest/temporarySampling'

const currentProject = ref()
const boreholeCode = ref('')
const userName = ref('')
const fileUrl = ref()
const formData = ref({} as DrillSampling)
const conversionMode = ref(false)
const temporaryId = ref('')
const backDelta = ref(2)
const boreholeOptions = ref([])
const pageTitle = computed(() => conversionMode.value ? '补全并转正式取样' : '添加取样记录')
const selectedBoreholeIndex = computed(() => Math.max(0, boreholeOptions.value.findIndex(item => item.id === formData.value.boreholeId)))
const selectedBoreholeLabel = computed(() => boreholeOptions.value.find(item => item.id === formData.value.boreholeId)?.boreholeCode || '请选择所属钻孔')
const samplingDateText = computed({
  get: () => formatSamplingDate(formData.value.samplingTime),
  set: date => {
    formData.value.samplingTime = date ? `${date} 00:00:00` : ''
  }
})

/*const {
  sampling_type,
  soil_sample_type,
  water_sample_type,
  sampling_tool
} = useDict("sampling_type", "soil_sample_type", "water_sample_type", "sampling_tool") as any*/

const sampling_type = ref([]);
const soil_sample_type = ref([]);
const water_sample_type = ref([]);
const sampling_tool = ref([]);

const rules = ref({
  samplingType: {
    rules: [
      {
        required: true,
        errorMessage: '请选择取样类型',
      }
    ]
  },
  samplingCode: {
    rules: [
      {
        required: true,
        errorMessage: '请输入取样编号',
      }
    ]
  },
  topDepth: {
    rules: [{
      required: true,
      errorMessage: '请输入顶深',
    }]
  },
  bottomDepth: {
    rules: [{
      required: true,
      errorMessage: '请输入底深',
    }]
  },
  stratumName: {
    rules: [{
      required: true,
      errorMessage: '请输入地层名称',
    }]
  },
  soilSampleType: {
    rules: [{
      required: true,
      errorMessage: '请选择或输入取土类型',
    }]
  },
  waterSampleType: {
    rules: [{
      required: true,
      errorMessage: '请选择或输入取水类型',
    }]
  },
  boreholeId: {
    rules: [{ required: true, errorMessage: '请选择所属钻孔' }]
  },
  samplingTime: {
    rules: [{ required: true, errorMessage: '请选择取样日期' }]
  }
})


const boreholeId = ref("");
onLoad(async (option) => {
  await initDict()
  currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))
  userName.value = store.getters.name
  if (option.temporaryId) {
    conversionMode.value = true
    temporaryId.value = decodeURIComponent(option.temporaryId)
    backDelta.value = Number(option.backDelta || 2)
    const [temporaryRes, boreholeRes] = await Promise.all([
      getTemporarySampling(temporaryId.value),
      getBoreHoleList(store.getters.projectId)
    ])
    boreholeOptions.value = boreholeRes?.rows || []
    formData.value = { ...(temporaryRes.data || {}) } as DrillSampling
    boreholeId.value = formData.value.boreholeId || ''
    if (boreholeId.value) {
      const resBore = await getDesign(boreholeId.value)
      boreholeCode.value = resBore?.data?.boreholeCode || ''
      if (!formData.value.samplingCode) await refreshFormalSamplingCode()
    }
    return
  }

  boreholeId.value = option.boreholeId
  formData.value.boreholeId = boreholeId.value
  formData.value.samplingType = '土样'
  const resBore = await getDesign(boreholeId.value)
  boreholeCode.value = resBore.data.boreholeCode
})


const form = ref(null)

const submit = async () => {
  if (conversionMode.value && !formData.value.samplingTime) {
    uni.showToast({
      title: "请选择取样日期",
      icon: "none"
    })
    return;
  }

  if (Number(formData.value.bottomDepth) <= Number(formData.value.topDepth)) {
    uni.showToast({
      title: "底深需要大于顶深",
      icon: "none"
    })
    return;
  }

  /*  if (Utils.storageUtils.getOfflinePattern()) {
      console.log("离线模式");
      Utils.offline.insertDrillSample(formData.value);
      Utils.synchronization.insertOfflineOperation(formData.value.id, "drill_sample", "INSERT");
      uni.showToast({
        title: '离线添加成功',
        duration: 2000
      });
      uni.navigateBack()
    } else {
      let res: any = await API.drillSample.add(formData.value)
      if (res.code == 200) {
        uni.showToast({
          title: '添加成功',
          duration: 2000
        });
        Utils.offline.insertDrillSample(formData.value);
        uni.navigateBack()
      }

    }*/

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
    let res: any
    if (conversionMode.value) {
      res = await convertTemporarySampling(temporaryId.value, formData.value)
    } else {
      formData.value.id = uuidv4().replace(/-/g, '') // 生成 UUID 并去除所有的破折号
      res = await addSampling(formData.value)
    }
    if (res.code == 200) {
      uni.showToast({
        title: conversionMode.value ? '已转为正式取样' : '添加成功',
        duration: 2000
      });
      uni.navigateBack({ delta: conversionMode.value ? backDelta.value : 1 })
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


/*const getLayerName = async () => {
  if (!formData.value.topDepth) {
    uni.showToast({
      title: "顶深为空",
      icon: "none"
    })
    return;
  }

  if (!formData.value.bottomDepth) {
    uni.showToast({
      title: "底深为空",
      icon: "none"
    })
    return;
  }

  if (formData.value.bottomDepth <= formData.value.topDepth) {
    uni.showToast({
      title: "底深需要大于顶深",
      icon: "none"
    })
    return;
  }
  const sample = formData.value
  let res: any = await matchStratum(sample)
  console.log('res', res)
  if (res.code == 200) {
    formData.value.stratumName = res.data.stratumName;
    uni.showToast({
      title: "匹配成功",
      icon: "success",
      duration: 2000
    })
  } else if (res.code == 600) {
    uni.showToast({
      title: res.msg,
      icon: "none",
      duration: 2000
    })
  } else {
    return
  }


}*/

const getLayerName = () => {
  if (!formData.value.topDepth) {
    uni.showToast({
      title: "顶深为空",
      icon: "none"
    })
    return;
  }

  if (!formData.value.bottomDepth) {
    uni.showToast({
      title: "底深为空",
      icon: "none"
    })
    return;
  }

  if (Number(formData.value.bottomDepth) <= Number(formData.value.topDepth)) {
    uni.showToast({
      title: "底深需要大于顶深",
      icon: "none"
    })
    return;
  }
  const sample = formData.value
  matchStratum(sample).then(res => {
    if (res.code == 200) {
      formData.value.stratumName = res.data.stratumName;
      uni.showToast({
        title: "匹配成功",
        icon: "success",
        duration: 2000
      })
    } else if (res.code == 600) {
      uni.showToast({
        title: res.msg,
        icon: "none",
        duration: 2000
      })
    }
  })

}

/*watch(() => formData.value.topDepth, (newval, oldval) => {
  if (newval) {
    if (formData.value.samplingType == '土样') {
      formData.value.bottomDepth = Number(formData.value.topDepth) + 0.2

    } else if (formData.value.samplingType == '岩样') {
      formData.value.bottomDepth = Number(formData.value.topDepth) + 0.2

    }
  }

})*/
// 监听顶深

// watch(() => formData.value.topDepth, (newVal, oldVal) => {
//   //取样顶深 土样自动增加20
//   if (formData.value.samplingType.indexOf("土") != -1 && (newVal != null)) {
//     formData.value.bottomDepth = Number(newVal) + 20
//   }
// })


// 监听取样类型
watch(() => formData.value.samplingType, (newVal, oldVal) => {
  if (!newVal) return
  console.log("formData.value.samplingType")

  if (newVal.indexOf("土") != -1) {
    formData.value.waterSampleType = ''

  } else if (newVal.indexOf("岩") != -1) {
    formData.value.waterSampleType = ''
    formData.value.soilSampleType = ''
    formData.value.samplingTool = ''

  } else if (newVal.indexOf("水") != -1) {
    formData.value.soilSampleType = ''
    formData.value.stratumName = ''
    formData.value.samplingTool = ''
  }

  // 取样编号自动生成
  if (boreholeId.value) refreshFormalSamplingCode()

})

async function refreshFormalSamplingCode() {
  if (!boreholeId.value || !formData.value.samplingType) return
  const res: any = await getNextSamplingCode({ boreholeId: boreholeId.value, samplingType: formData.value.samplingType })
  if (res.code === 200) formData.value.samplingCode = res.samplingCode || ''
}

async function saveTemporaryDraft() {
  const res: any = await updateTemporarySampling(formData.value)
  if (res.code === 200) {
    formData.value = { ...(res.data || formData.value) } as DrillSampling
    boreholeId.value = formData.value.boreholeId || ''
    uni.showToast({ title: '临时信息已保存', icon: 'success' })
  }
}

async function onBoreholeChange(event) {
  const selected = boreholeOptions.value[Number(event.detail.value)]
  if (!selected) return
  boreholeId.value = selected.id
  formData.value.boreholeId = selected.id
  boreholeCode.value = selected.boreholeCode || ''
  await refreshFormalSamplingCode()
}

function formatSamplingDate(value) {
  if (!value) return ''
  return String(value).slice(0, 10)
}

async function initDict() {
  // 获取采样相关的字典数据
  const dicts = await useDictSync(
      "sampling_type", "soil_sample_type", "water_sample_type", "sampling_tool"
  );

  // 赋值给响应式数据
  sampling_type.value = dicts.sampling_type;
  soil_sample_type.value = dicts.soil_sample_type;
  water_sample_type.value = dicts.water_sample_type;
  sampling_tool.value = dicts.sampling_tool;
}

const onInput = (event, fieldName, decimalPlaces = 2) => {
  let value = event.detail.value;
  if (value.includes('.')) {
    const [integerPart, decimalPart] = value.split('.');
    value = `${integerPart}.${decimalPart.slice(0, decimalPlaces)}`;
  }
  formData.value[fieldName] = value;
  // 对应试验顶深
  if(fieldName === 'topDepth'){
    //岩样自动增加30cm,其他类型(土样等)自动增加20cm,使用mathjs库计算，保证精度准确
    const increment = formData.value.samplingType === '岩样' ? 0.3 : 0.2
    formData.value.bottomDepth = math.format(math.add(math.bignumber(value),math.bignumber(increment)))
    // formData.value.bottomDepth = Number(value) + 0.2

  }
}

function scanQrCode() {
  hwScan({titleType: 0, ScanType: 'FORMAT_UNKNOWN'}, (res) => {
    console.log('取样扫码返回', JSON.stringify(res))
    if (res.code === 0 && res.data.scanType === "QR_CODE") {
      let qrObj;
      try {
        qrObj = JSON.parse(res.data.originalValue)
        console.log('二维码信息', qrObj)
      } catch (e) {
        uni.showToast({
          duration: 2000,
          icon: 'none',
          title: "请扫描正确的二维码"
        })
        return
      }

      let codeType = qrObj.codeType;

      if (codeType == "water" && formData.value.samplingType == '水样') {
        formData.value.sampleRqCode = qrObj.sampleQRCode;
      } else if (codeType == "rockOrSoil" && (formData.value.samplingType == '土样' || formData.value.samplingType == '岩样')) {
        formData.value.sampleRqCode = qrObj.sampleQRCode;
      } else {
        uni.showToast({
          duration: 2000,
          icon: 'none',
          title: "请扫描正确的二维码"
        })
      }
    } else if(res.code === 0 && res.data.scanType === "CODE128_CODE"){
      //条形码 无法存储复制数据，只能存一段字符串 格式为 codeType#code
      let strText = res.data.originalValue
      let arr = null
      let codeType = null
      let code = null
      if(strText){
        try {
          arr = strText.split('#')
          codeType   = arr[0]
          code = arr[1]
          console.log('解析条形码成功:',codeType,code)
        } catch (e) {
          uni.showToast({
            duration: 2000,
            icon: 'none',
            title: "请扫描正确的条形码"
          })
          return
        }
        if (codeType == "0" || codeType == "1") {
          formData.value.sampleRqCode = code;
        } else {
          uni.showToast({
            duration: 2000,
            icon: 'none',
            title: "请扫描正确的条形码"
          })
        }
      } else {
        uni.showToast({
          duration: 2000,
          icon: 'none',
          title: "条形码中数据为空"
        })
      }
    }
  });
}
</script>

<style scoped>
.content {
  text-align: center;
  height: 400upx;
  margin-top: 200upx;
}

.match-orange {
  width: 70px;
  height: 40px;
  background: url(@/static/images/ico/match-orange.png) center no-repeat;

}

.example {
  padding: 15px;
}

.scan {
  margin-left: 14px;
  width: 14px;
  height: 14px;
  background: url(@/static/images/ico/scan-orange.png) center no-repeat;
}

.borehole-picker {
  min-height: 72rpx;
  padding: 0 20rpx;
  border: 1px solid #e5e5e5;
  border-radius: 5px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #303133;
  font-size: 28rpx;
}

.borehole-picker .placeholder {
  color: #999;
}

.full-click-date {
  width: 100%;
}

.full-click-date :deep(.uni-date-editor),
.full-click-date :deep(.uni-date-editor--x),
.full-click-date :deep(.uni-date-x) {
  width: 100%;
}

.full-click-date :deep(.uni-date__x-input) {
  pointer-events: none;
}

.conversion-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18rpx;
  padding-left: 30rpx;
  padding-right: 30rpx;
}

.conversion-actions button {
  width: 100%;
  margin: 0;
}
</style>
