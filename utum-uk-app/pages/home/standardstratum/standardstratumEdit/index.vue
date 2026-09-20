<template>
  <uni-nav-bar status-bar left-icon="left" @clickLeft="useNavBar().back()" title="编辑标准层">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">

    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" :model="formData" border :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%">
          <uni-forms-item label="地层编号" name="layerCode" required>
            <view class="d-flex justify-content-around" style="display:flex;justify-content: space-around !important;">
              <standard-stratum-code class="w-80" v-model="formData.layerCode">

              </standard-stratum-code>

            </view>
          </uni-forms-item>
          <uni-forms-item label="地层类型" name="layerType" required>
            <!--            <uni-data-select
                            v-model="formData.layerType"
                            :localdata="layer_type"
                            :clear="false"
                        ></uni-data-select>-->
            <uk-select-input v-model="formData.layerType" :fileds="{onlyChose:true}"
                             :selectList="layer_type"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="地层名称" name="layerName" required>
            <!--            <uni-combox :candidates="layerNameList.map(item => item.value)" placeholder="请选择或输入地层名称"
                                    v-model="formData.layerName"></uni-combox>-->
            <uk-select-input v-model="formData.layerName" :fileds="{}"
                             :selectList="layerNameList"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="地层时代" name="layerAge">
            <!--            <uni-combox :candidates="layer_age.map(item => item.value)" placeholder="请选择或输入地层时代"
                                    v-model="formData.layerAge"></uni-combox>-->
            <uk-select-input v-model="formData.layerAge" :fileds="{}"
                             :selectList="layer_age"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="地层成因" name="layerOrigin">
            <!--            <uni-combox :candidates="layer_origin.map(item => item.value)" placeholder="请选择或输入地层成因"
                                    v-model="formData.layerOrigin"></uni-combox>-->
            <uk-select-input v-model="formData.layerOrigin" :fileds="{}"
                             :selectList="layer_origin"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="颜色" name="layerColor" v-if="formData.layerType == '土层' || formData.layerType == '岩层'">
            <!--            <my-select-input v-model="formData.layerColor" showPlus
                                         :options="layer_color"></my-select-input>-->
            <uk-select-input v-model="formData.layerColor" :fileds="{}"
                             :selectList="layer_color" :showPlus="true"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="状态" name="layerState" v-if="false">

            <!--            <my-select-input v-model="formData.layerState" showPlus
                                         :options="layer_state"></my-select-input>-->
            <uk-select-input v-model="formData.layerState" :fileds="{}"
                             :selectList="layer_state" :showPlus="true"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="可塑性" name="layerPlasticity" v-if="formData.layerType == '土层'">

            <!--            <my-select-input v-model="formData.layerState" showPlus
                                         :options="layer_state"></my-select-input>-->
            <uk-select-input v-model="formData.layerPlasticity" :fileds="{}"
                             :selectList="layer_plasticity" :showPlus="true"></uk-select-input>
          </uni-forms-item>


          <uni-forms-item label="密实度" name="layerDensity" v-if="formData.layerType == '土层'">

            <!--            <my-select-input v-model="formData.layerState" showPlus
                                         :options="layer_state"></my-select-input>-->
            <uk-select-input v-model="formData.layerDensity" :fileds="{}"
                             :selectList="layer_density" :showPlus="true"></uk-select-input>
          </uni-forms-item>


          <uni-forms-item label="湿度" name="layerHumidity" v-if="formData.layerType == '土层'">
            <!--my-select-input v-model="formData.layerHumidity" showPlus
                             :options="layer_humidity"></my-select-input>-->
            <uk-select-input v-model="formData.layerHumidity" :fileds="{}"
                             :selectList="layer_humidity" :showPlus="true"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="风化程度" name="weatheringDegree" v-if="formData.layerType == '岩层'">
            <!--            <my-select-input v-model="formData.weatheringDegree" showPlus
                                         :options="weathering_degree"></my-select-input>-->
            <uk-select-input v-model="formData.weatheringDegree" :fileds="{}"
                             :selectList="weathering_degree" :showPlus="true"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="完整程度" name="layerCompleteness" v-if="formData.layerType == '岩层'">
            <!--            <my-select-input v-model="formData.layerCompleteness" showPlus
                                         :options="layer_completeness"></my-select-input>-->
            <uk-select-input v-model="formData.layerCompleteness" :fileds="{}"
                             :selectList="layer_completeness" :showPlus="true"></uk-select-input>
          </uni-forms-item>

          <uni-forms-item label="坚硬程度" name="layerHardness" v-if="formData.layerType == '岩层'">
            <!--            <my-select-input v-model="formData.layerHardness" showPlus
                                         :options="layer_hardness"></my-select-input>-->
            <uk-select-input v-model="formData.layerHardness" :fileds="{}"
                             :selectList="layer_hardness" :showPlus="true"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="柱状图颜色" name="histogramColor">
            <l-color-picker v-model="formData.histogramColor"></l-color-picker>
          </uni-forms-item>
          <uni-forms-item label="地层描述" name="layerDescription" >
            <uni-easyinput type="textarea" v-model="formData.layerDescription" placeholder="请输入地层描述"/>
          </uni-forms-item>
          <uni-forms-item label="标准层图片" name="imageUrl">
            <uk-image-video-input :requiresVideo="true" style="background: white" :limit="5"
                                  :fileds="{
		            workType:'标准层',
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

import standardStratumCode from '@/components/uForm/standardStratumCode.vue';

import MySelectInput from '@/components/UkSelectInput/MySelectInput.vue';

import {
  addStandardStratum,
  getInfo,
  editStandardStratum
} from "@/api/home/standardstratum.js";
import store from '@/store'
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
  DrillStandardStratum
} from "@/public/common/objectType";
import UkSelectInput from "@/components/UkSelectInput/UkSelectInput.vue";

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
const layer_state = ref([])
const layer_plasticity = ref([]);
const layer_density = ref([]);
const layer_humidity = ref([]);
const layer_origin = ref([]);
const weathering_degree = ref([]);
const layer_completeness = ref([]);
const layer_hardness = ref([]);

const formData = ref({} as DrillStandardStratum);


const currentId = ref('')

const boreholeId = ref('')

const rules = ref({
  layerCode: {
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
  layerType: {
    rules: [
      {
        required: true,
        errorMessage: '请选择地层类型',
      }
    ]
  },
  layerName: {
    rules: [
      {
        required: true,
        errorMessage: '请选择地层名称',
      }
    ]
  },
})

const projectId = ref('')

const layerNameList = ref(layer_name_tu)
const userName = ref('')
const fileUrl = ref()
const currentProject = ref()
onLoad(async (option) => {
  await initDict()
  currentId.value = option.id;
  currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))


  userName.value = store.getters.name
  await getStandardStratumInfo()
})


const getStandardStratumInfo = async () => {
  let res = await getInfo(currentId.value) as any
  formData.value = res.data;
  if (formData.value.layerAge === null) {
    formData.value.layerAge = ''
  }
  if (formData.value.layerOrigin === null) {
    formData.value.layerOrigin = ''
  }
}


watch(() => formData.value.layerType, (newVal, oldVal) => {
  console.log("formData.value.type", newVal)

  if (newVal === '土层') {
    layerNameList.value = layer_name_tu.value
    console.log('layerNameList.value', layerNameList.value)
  } else if (newVal === '岩层') {
    layerNameList.value = layer_name_yan.value
  } else if (newVal === '空洞') {
    layerNameList.value = layer_name_kd.value
  }
})


let currentLayerNameSelectParamType = "10502";


const form = ref(null)


const submit = async () => {

  form.value.validate().then(async response => {
    let res: any = await editStandardStratum(formData.value);
    if (res.code == 200) {
      uni.showToast({
        title: '修改成功',
        duration: 2000
      });
      uni.navigateBack()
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
    url: "/pages/drillHole/stratumDescription/ChoseStandardStratum",
    events: {
      choseStratumEvent: (data) => {
        console.log("choseStratumEvent", data)

        const topDepth = formData.value.topDepth;
        const bottomDepth = formData.value.bottomDepth;
        formData.value.drillHoleId = currentDrillHoleId
        formData.value.drillHoleCode = currentDrillHoleCode
        formData.value.projectId = uni.getStorageSync("ProjectId");

        formData.value.topDepth = topDepth;
        formData.value.bottomDepth = bottomDepth;
        formData.value.code = data.data.code;
        formData.value.age = data.data.age;
        formData.value.type = data.data.type;
        formData.value.color = data.data.color;
        formData.value.state = data.data.state;
        formData.value.name = data.data.name
        formData.value.humidity = data.data.humidity;
        formData.value.description = data.data.description;
        formData.value.weathering = data.data.weatheringDegree;
        formData.value.completeness = data.data.completeness;
        formData.value.hardness = data.data.hardness;
        // for (let key in data.data) {
        // 	console.log(key)
        // 	if (key == 'id') {
        // 		continue;
        // 	}
        // 	if (key == 'topDepth') {
        // 		continue;
        // 	}
        // 	if (!Utils.strUtils.isEmpty(data.data[key])) {
        // 		console.log("data.data[key]", key)
        // 		formData.value[key] = data.data[key];
        // 	}
        // }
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
// 获取字典数据
  const dicts = await useDictSync(
      "layer_age", "layer_name_tu", "layer_name_yan", "layer_name_kd",
      "layer_type", "layer_color", "layer_state","layer_plasticity","layer_density",  "layer_humidity",
      "layer_origin", "weathering_degree", "layer_completeness", "layer_hardness"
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
