<template>

  <uni-nav-bar left-icon="left" :fixed="true" status-bar @clickLeft="useNavBar().back()" title="添加地层描述">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">

    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" :model="formData" border :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%">
          <uni-forms-item label="地层编号" name="stratumCode" required>
            <view class="d-flex justify-content-around" style="display:flex;justify-content: space-around !important;">
              <standardStratumCode class="w-80" v-model="formData.stratumCode"
                                   :disabled="isStandardLayerStronglyAssociated">

              </standardStratumCode>

              <view @click="toStandardStratum" class="magnifying-glass ms-1 "></view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="地层类型" name="stratumType" required>
            <!--            <uni-data-select
                            v-model="formData.stratumType"
                            :localdata="layer_type"
                            :clear="false"
                        ></uni-data-select>-->
            <uk-select-input v-model="formData.stratumType" :fileds="{onlyChose:true}"
                             :selectList="layer_type"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="地层名称" name="stratumName" required>
            <!--            <uni-combox :candidates="layerNameList.map(item => item.value)" placeholder="请选择或输入地层名称"
                                    v-model="formData.stratumName"></uni-combox>-->
            <uk-select-input v-model="formData.stratumName"
                             :fileds="isStandardLayerStronglyAssociated?{onlyChose:true}:{}" :selectList="layerNameList"
                             :disabled="isStandardLayerStronglyAssociated"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="层顶深度" name="stratumTopDepth" required>
            <uni-easyinput disabled type="digit" v-model="formData.stratumTopDepth" placeholder="请输入层顶深度(米)"
                           @blur="event => onInput(event, 'stratumTopDepth')"/>
          </uni-forms-item>
          <uni-forms-item label="层底深度" name="stratumBottomDepth" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.stratumBottomDepth" placeholder="请输入层底深度"
                             @blur="event => onInput(event, 'stratumBottomDepth')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="颜色" name="stratumColor" v-if="formData.stratumType == '土层' || formData.stratumType == '岩层'">
            <!--            <my-select-input v-model="formData.stratumColor" showPlus
                                         :options="layer_color"></my-select-input>-->
            <uk-select-input v-model="formData.stratumColor" :fileds="{}" :showPlus="true"
                             :selectList="layer_color"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="状态" name="stratumStatus" v-if="false">
            <!--            <my-select-input v-model="formData.stratumStatus" showPlus
                                         :options="layer_state"></my-select-input>-->
            <uk-select-input v-model="formData.stratumStatus" :fileds="{}" :showPlus="true"
                             :selectList="layer_state"></uk-select-input>
          </uni-forms-item>


          <uni-forms-item label="可塑性" name="plasticity" v-if="formData.stratumType == '土层'">
            <uk-select-input v-model="formData.plasticity" :fileds="{}"
                             :selectList="layer_plasticity" :showPlus="true"></uk-select-input>
          </uni-forms-item>


          <uni-forms-item label="密实度" name="density" v-if="formData.stratumType == '土层'">
            <uk-select-input v-model="formData.density" :fileds="{}"
                             :selectList="layer_density" :showPlus="true"></uk-select-input>
          </uni-forms-item>


          <uni-forms-item label="湿度" name="stratumHumidity" v-if="formData.stratumType == '土层'">
            <!--            <my-select-input v-model="formData.stratumHumidity" showPlus
                                         :options="layer_humidity"></my-select-input>-->
            <uk-select-input v-model="formData.stratumHumidity" :fileds="{}" :showPlus="true"
                             :selectList="layer_humidity"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="是否变层" name="stratumIsChange">
            <uni-data-checkbox v-model="formData.stratumIsChange"
                               :localdata="checkData"></uni-data-checkbox>
          </uni-forms-item>

          <uni-forms-item label="风化程度" name="weatheringDegree" v-if="formData.stratumType == '岩层'">
            <!--            <my-select-input v-model="formData.weatheringDegree" showPlus
                                         :options="weathering_degree"></my-select-input>-->
            <uk-select-input v-model="formData.weatheringDegree" :fileds="{}" :showPlus="true"
                             :selectList="weathering_degree"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="完整程度" name="completeness" v-if="formData.stratumType == '岩层'">
            <!--            <my-select-input v-model="formData.completeness" showPlus
                                         :options="layer_completeness"></my-select-input>-->
            <uk-select-input v-model="formData.completeness" :fileds="{}" :showPlus="true"
                             :selectList="layer_completeness"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="坚硬程度" name="hardness" v-if="formData.stratumType == '岩层'">
            <!--            <my-select-input v-model="formData.hardness" showPlus
                                         :options="layer_hardness"></my-select-input>-->
            <uk-select-input v-model="formData.hardness" :fileds="{}" :showPlus="true"
                             :selectList="layer_hardness"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="RQD" name="rockRqd" v-if="formData.stratumType == '岩层'">
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.rockRqd" placeholder="请输入RQD"/>
              <view>%</view>
            </view>
          </uni-forms-item>

          <uni-forms-item label="取芯率" name="recoveryRatio" v-if="formData.stratumType == '岩层'||formData.stratumType == '土层'">
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.recoveryRatio" placeholder="请输入取芯率"/>
              <view>%</view>
            </view>
          </uni-forms-item>

          <uni-forms-item label="地层描述" name="description" >
            <uni-easyinput type="textarea" v-model="formData.description" placeholder="请输入地层描述"/>
          </uni-forms-item>

          <uni-forms-item label="地层描述图片" name="imageUrl">
            <uk-image-video-input :requiresVideo="true" style="background: white" :limit="5"
                                  :fileds="{
		            workType:'地层描述',
		            drillHoleCode:boreholeCode?boreholeCode:'未知钻孔',
		            userName:userName?userName:'未知用户',
		            projectName:currentProject.projectName?currentProject.projectName:'未知项目'
          }" :cameraType="['camera','watermark','file']" v-model="formData.imageUrl"></uk-image-video-input>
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

import standardStratumCode from '@/components/uForm/standardStratumCode';
import ukImageVideoInputVue from '@/components/uk-image-video-input/uk-image-video-input'
import MySelectInput from '@/components/UkSelectInput/MySelectInput.vue';
import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';

import {
  getLatestBottomDepth,
  addStratumDescription,
  uploadStratumDescriptionImage
} from "@/api/borehole/stratumdescription";

import {
  getDesign
} from "@/api/borehole/design";
import {
  onMounted,
  ref,
  watch,
  getCurrentInstance
} from "vue"
import {
  useDict, useDictSync
} from "@/utils/dict";

import {
  useNavBar
} from '@/public/hook/useNavBar';

import {
  DrillStratumDescription
} from "@/public/common/objectType";

import store from '@/store'
import {v4 as uuidv4} from 'uuid';

const layerCode1 = ref('');
const layerCode2 = ref('');
const layerCode3 = ref('');


const checkData = ref([{text: '变层', value: 1}, {text: '未变层', value: 0}])
/*const {
  layer_age,
  layer_name_tu,
  layer_name_yan,
  layer_name_kd,
  layer_type,
  layer_color,
  layer_state,
  layer_humidity,
  layer_origin,
  weathering_degree,
  layer_completeness,
  layer_hardness
} = useDict("layer_age", "layer_name_tu", "layer_name_yan", "layer_name_kd", "layer_type", "layer_color", "layer_state"
    , "layer_humidity", "layer_origin", "weathering_degree", "layer_completeness", "layer_hardness") as any*/

const layer_age = ref([]);
const layer_name_tu = ref([]);
const layer_name_yan = ref([]);
const layer_name_kd = ref([]);
const layer_type = ref([]);
const layer_color = ref([]);
const layer_state = ref([]);
const layer_plasticity = ref([]);
const layer_density = ref([]);
const layer_humidity = ref([]);
const layer_origin = ref([]);
const weathering_degree = ref([]);
const layer_completeness = ref([]);
const layer_hardness = ref([]);

const currentProject = ref()
const boreholeCode = ref('')
const userName = ref('')

const formData = ref({} as DrillStratumDescription);

const boreholeId = ref('')
const isStandardLayerStronglyAssociated = ref(false);
const rules = ref({
  stratumCode: {
    rules: [
      {
        required: true,
        errorMessage: '请输入地层编号',
      },
      {
        validateFunction: function (rule, value, data, callback) {
          // 正则表达式校验地层编号格式是否为 1-2-6
          // const pattern = /^\d+-\d+-\d+$/;
          // 支持数字、字母及带圈数字（如①②③）
          const pattern = /^[a-zA-Z0-9①-⑳⓪]+-[a-zA-Z0-9①-⑳⓪]+-[a-zA-Z0-9①-⑳⓪]+$/;
          if (!pattern.test(value)) {
            callback('地层编号格式不正确，每层编号均需填写');
          }
          return true
        }
      }
    ]
  },
  stratumType: {
    rules: [
      {
        required: true,
        errorMessage: '请选择地层类型',
      }
    ]
  },
  stratumName: {
    rules: [
      {
        required: true,
        errorMessage: '请选择地层类型',
      }
    ]
  },
  stratumBottomDepth: {
    rules: [{
      required: true,
      errorMessage: '请输入层底深度',
    }]
  },
  stratumIsChange: {
    rules: [{
      required: true,
      errorMessage: '请选择是否变层',
    }]
  },
})

const layerNameList = ref([])

const fileUrl = ref()

onLoad(async (option) => {
  await initDict()
  currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))

  isStandardLayerStronglyAssociated.value = store.state.project.isStandardLayerStronglyAssociated
  console.log('store.state.project.isStandardLayerStronglyAssociated', store.state.project.isStandardLayerStronglyAssociated)

  console.log(currentProject.value)
  boreholeId.value = option.boreholeId;

  let resBore = await getDesign(boreholeId.value)
  boreholeCode.value = resBore.data.boreholeCode
  userName.value = store.getters.name
  console.log('boreholeCode.value', boreholeCode.value)
  let res = await getLatestBottomDepth(boreholeId.value)

  formData.value.boreholeId = boreholeId.value
  formData.value.stratumTopDepth = res.data
  // formData.value.stratumBottomDepth = res.data
  formData.value.stratumBottomDepth = null
  formData.value.stratumType = '土层'
  formData.value.stratumIsChange = 0

})

watch(() => formData.value.stratumType, (newVal, oldVal) => {
  console.log("formData.value.type", newVal)

  if (newVal === '土层') {
    layerNameList.value = layer_name_tu.value
  } else if (newVal === '岩层') {
    layerNameList.value = layer_name_yan.value
  } else if (newVal === '空洞') {
    layerNameList.value = layer_name_kd.value
  }
})

/*watch(() => formData.value.imageUrl, (newVal, oldVal) => {
  if (newVal) {
    console.log('imgUrl:', newVal)
  }
})*/


let currentLayerNameSelectParamType = "10502";


const form = ref(null)


const submit = async () => {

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
    let res: any = await addStratumDescription(formData.value);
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


/**
 * 跳转去选择标准层页面
 */
const toStandardStratum = () => {
  uni.navigateTo({
    url: "/pages/borehole/stratumDescription/choseStandardStratum/index",
    events: {
      choseStratumEvent: (data) => {
        console.log("choseStratumEvent", data.data)

        formData.value.stratumCode = data.data.layerCode;
        formData.value.stratumType = data.data.layerType;

        formData.value.stratumColor = data.data.layerColor;
        formData.value.stratumStatus = data.data.layerState;
        formData.value.stratumName = data.data.layerName

        formData.value.stratumHumidity = data.data.layerHumidity;
        formData.value.description = data.data.layerDescription;

        formData.value.weatheringDegree = data.data.weatheringDegree;
        formData.value.completeness = data.data.layerCompleteness;
        formData.value.hardness = data.data.layerHardness;
        formData.value.density = data.data.layerDensity;
        formData.value.plasticity = data.data.layerPlasticity;
        if (isStandardLayerStronglyAssociated.value) {
          formData.value.standardStratumId = data.data.id
        }
        // console.log(formData.value)

      },
    }
  })
}


const excludedFields = ref([])


const radioChange = (selectObj) => {
  console.log(selectObj);

  formData.value.stratumChange = selectObj.detail.value;
}

async function initDict() {
  // 获取地质层字典数据
  const dicts = await useDictSync(
      "layer_age", "layer_name_tu", "layer_name_yan", "layer_name_kd", "layer_type",
      "layer_color", "layer_state","layer_plasticity","layer_density", "layer_humidity", "layer_origin",
      "weathering_degree", "layer_completeness", "layer_hardness"
  );

  // 赋值给响应式数据
  layer_age.value = dicts.layer_age;
  layer_name_tu.value = dicts.layer_name_tu;
  layer_name_yan.value = dicts.layer_name_yan;
  layer_name_kd.value = dicts.layer_name_kd;
  layer_type.value = dicts.layer_type;
  layer_color.value = dicts.layer_color;
  layer_state.value = dicts.layer_state;
  layer_density.value = dicts.layer_density;
  layer_plasticity.value = dicts.layer_plasticity;
  layer_humidity.value = dicts.layer_humidity;
  layer_origin.value = dicts.layer_origin;
  weathering_degree.value = dicts.weathering_degree;
  layer_completeness.value = dicts.layer_completeness;
  layer_hardness.value = dicts.layer_hardness;
}

const onInput = (event, fieldName, decimalPlaces = 2) => {
  let value = event.detail.value;
  if (value.includes('.')) {
    const [integerPart, decimalPart] = value.split('.');
    value = `${integerPart}.${decimalPart.slice(0, decimalPlaces)}`;
  }
  formData.value[fieldName] = value;
}
</script>

<style scoped>
.magnifying-glass {

  width: 70px;
  height: 40px;
  background: url(@/static/images/ico/magnifying-glass-orange.png) center no-repeat;
}

.example {
  padding: 15px;
}
</style>
