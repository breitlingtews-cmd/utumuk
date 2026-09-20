<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" :title="navBarTitle">
  </uni-nav-bar>
  <scroll-view scroll-y="true" class="scroll_y">
    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="addDrillHoleForm" :modelValue="formData" :rules="rules" validate-trigger="blur"
                   :label-width="120" :border="true">
          <uni-forms-item required label="钻孔编号" name="boreholeCode">
            <uni-easyinput class="custom-input" v-model="formData.boreholeCode" type="text"
                           placeholder="请输入钻孔编号"/>
          </uni-forms-item>

          <uni-forms-item required label="钻孔类型" name="boreType">
            <!-- <view style="width: 90%;">
              <uni-data-select :localdata="boreTypeOptions" v-model="formData.boreType"
                placeholder="请选择钻孔类型" />
            </view> -->
            <uk-select-input v-model="formData.boreType" :fileds="{onlyChose:true}"
                             :selectList="boreTypeOptions"></uk-select-input>

          </uni-forms-item>

          <uni-forms-item required label="钻孔性质" name="boreholeProperty">
            <!-- <view style="width: 90%;">
              <uni-data-select :localdata="boreTypeOptions" v-model="formData.boreType"
                placeholder="请选择钻孔类型" />
            </view> -->
            <uk-select-input v-model="formData.boreholeProperty" :fileds="{onlyChose:true}"
                             :selectList="boreProperty"></uk-select-input>

          </uni-forms-item>

          <uni-forms-item required label="设计深度" name="boreDepth">
            <view class="input-container">
              <uni-easyinput class="custom-input" v-model.number="formData.boreDepth" type="digit"
                             placeholder="请输入设计深度" @blur="event => onInput(event, 'boreDepth', 2)"/>
              <view class="unit">米</view>
            </view>
          </uni-forms-item>

          <uni-forms-item label="获取定位" name="codeLocation">

            <button size="mini" class="w-50" @click="getLoation()">获取定位</button>

          </uni-forms-item>

          <uni-forms-item required label="坐标东方向(X)" name="coordinateE">
            <uni-easyinput class="custom-input" v-model.number="formData.coordinateE" type="digit"
                           placeholder="请点击定位按钮" @focus="stopLocationUpdates"
                           @blur="event => onInput(event, 'coordinateE', 8)"/>
          </uni-forms-item>

          <uni-forms-item required label="坐标北方向(Y)" name="coordinateN">
            <uni-easyinput class="custom-input" v-model.number="formData.coordinateN" type="digit"
                           placeholder="请点击定位按钮" @focus="stopLocationUpdates"
                           @blur="event => onInput(event, 'coordinateN', 8)"/>
          </uni-forms-item>

          <uni-forms-item required label="孔口标高" name="orificeElevation">
            <view class="input-container">
              <uni-easyinput class="custom-input" v-model.number="formData.orificeElevation" type="digit"
                             placeholder="请输入孔口标高值" @focus="stopLocationUpdates"
                             @blur="event => onInput(event, 'orificeElevation', 2)" />
              <view class="unit">米</view>
            </view>
          </uni-forms-item>

          <uni-forms-item required label="EPSG" name="epsg" v-if="isUpDate">
            <view class="input-container">
              <uni-easyinput class="custom-input" v-model.number="formData.epsg" type="digit"
                             placeholder="请输入EPSG值"/>
            </view>
          </uni-forms-item>

          <!-- <uni-forms-item label="偏移值" name="offsetValue">
            <view class="input-container">
              <uni-easyinput class="custom-input" v-model.number="formData.offsetValue" type="digit"
                placeholder="请输入偏移值" />
              <view class="unit">米</view>
            </view>
          </uni-forms-item>



          <uni-forms-item label="水面标高" name="waterLevel">
            <view class="input-container">
              <uni-easyinput class="custom-input" v-model.number="formData.waterLevel" type="digit"
                placeholder="请输入水面标高值" />
              <view class="unit">米</view>
            </view>
          </uni-forms-item>

          <uni-forms-item label="探井深度" name="wellDepth">
            <view class="input-container">
              <uni-easyinput class="custom-input" v-model.number="formData.wellDepth" type="digit"
                placeholder="请输入探井深度值" />
              <view class="unit">米</view>
            </view>
          </uni-forms-item>-->

          <uni-forms-item required label="孔口直径" name="holeDiameter">
            <view class="input-container">
              <uni-easyinput class="custom-input" v-model.number="formData.holeDiameter" type="digit"
                placeholder="请输入孔口直径值" />
              <view class="unit">毫米</view>
            </view>
          </uni-forms-item>

          <uni-forms-item label="里程" v-if="MultiPoint" name="stationName">
            <uni-easyinput type="textarea" class="custom-input" v-model="formData.stationName"
                           placeholder="请输入里程"/>
          </uni-forms-item>

          <!-- <uni-forms-item label="结构物型式" name="structureType">
            <uni-easyinput type="textarea" class="custom-input" v-model="formData.structureType"
              placeholder="请输入结构物型式" />
          </uni-forms-item> -->

          <uni-forms-item label="技术要求" name="boreRequireText">
            <uni-easyinput type="textarea" class="custom-input" v-model="formData.boreRequireText"
                           placeholder="请输入技术要求"/>
          </uni-forms-item>
        </uni-forms>
      </view>
    </view>
    <view class="d-flex mt-2 mb-5">
      <button v-debounce class="primary-button" @click="submit()">提交</button>
    </view>
  </scroll-view>
</template>


<script setup lang="ts">
import {onLoad} from "@dcloudio/uni-app";
import {ref, reactive, computed, getCurrentInstance, watch} from "vue";
import {useNavBar} from '@/public/hook/useNavBar';
// import API from '@/public/network/api/index';
import UuidUtil from '@/utils/strUtils';
import useUserStore from '@/store/modules/user'
// import store from '@/public/store/index';
import {DrillDesign, ProbeData} from "@/public/common/objectType";
import {addDesign, editDesign} from "@/api/borehole/design";
import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
import store from '@/store/index.js'
// import { ProjectInfoRVO } from "@/public/hook/useRvo";

import {
  useDict, useDictSync
} from "@/utils/dict";

const _this = getCurrentInstance();
let formData = ref({} as DrillDesign);
// 是否多工点改为项目类型判断
const MultiPoint = computed(() => {
  return  '铁路,地铁,公路,水运'.indexOf(store.state.project.projectInfo.projectType)!==-1
});
const boreProperty = ref([]);
const rules = ref({
  boreholeCode: {
    rules: [
      {
        required: true,
        errorMessage: '请输入钻孔编号',
      },
    ],
  },
  boreType: {
    rules: [
      {
        required: true,
        errorMessage: '请选择钻孔类型',
      },
    ],
  },
  boreholeProperty: {
    rules: [
      {
        required: true,
        errorMessage: '请选择钻孔性质',
      },
    ],
  },
  boreDepth: {
    rules: [
      {
        required: true,
        errorMessage: '请输入设计深度',
      },
    ],
  },
  coordinateN: {
    rules: [
      {
        required: true,
        errorMessage: '请点击定位按钮获取坐标',
      },
    ],
  },
  coordinateE: {
    rules: [
      {
        required: true,
        errorMessage: '请点击定位按钮获取坐标',
      },
    ],
  },
  epsg: {
    rules: [
      {
        required: true,
        errorMessage: '请输入EPSG值',
      },
    ],
  },
  offsetValue: {
    rules: [
      {
        required: false,
        errorMessage: '请输入偏移值',
      },
    ],
  },
  orificeElevation: {
    rules: [
      {
        required: true,
        errorMessage: '请输入孔口标高值',
      },
    ],
  },
  waterLevel: {
    rules: [
      {
        required: false,
        errorMessage: '请输入水面标高值',
      },
    ],
  },
  wellDepth: {
    rules: [
      {
        required: false,
        errorMessage: '请输入探井深度值',
      },
    ],
  },
  holeDiameter: {
    rules: [
      {
        required: false,
        errorMessage: '请输入钻孔直径值',
      },
    ],
  },
  stationName: {
    rules: [
      {
        required: false,
        errorMessage: '请输入里程',
      },
    ],
  },
  structureType: {
    rules: [
      {
        required: false,
        errorMessage: '请输入结构物型式',
      },
    ],
  },
  boreRequireText: {
    rules: [
      {
        required: false,
        errorMessage: '请输入技术要求',
      },
    ],
  },
});
const currentProject = ref()
const isUpDate = ref(false);
const navBarTitle = computed(() => isUpDate.value ? "编辑钻孔" : "添加钻孔");
onLoad(async (option) => {
  await initDict()
  // workingPoint.value = store.state.project.singlePointMultiPoint
  console.log(store.state.project.singlePointMultiPoint)
  formData.value.belongProjectId = store.getters.projectId;
  currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))
  console.log(currentProject.value)
  if (option.info) {
    formData.value = JSON.parse(option.info);
    console.log(formData.value)
    isUpDate.value = true;
  } else {
    if (formData.value.epsg == null) {
      formData.value.epsg = 4326;
    }

  }
});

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
  (formData.value as any).orificeElevation = newValue;
});

const getLoation = () => {
  store.dispatch('startLocationUpdates')
  // uni.getLocation({
  // 	success: (res) => {
  // 		(formData.value as any).coordinateE = res.longitude;
  // 		(formData.value as any).coordinateN = res.latitude;
  // 		formData.value.epsg=4326
  // 	}
  // })
};
const stopLocationUpdates = () => {
  store.dispatch('stopLocationUpdates');
};


const addDrillHoleForm = ref(null);

const submit = async () => {

    console.log("测试")
    const valid = await addDrillHoleForm.value.validate();

    if (valid) {
      store.dispatch('stopLocationUpdates');
      if (!isUpDate.value) {
        console.log("测试")
        formData.value.id = UuidUtil.uuid32();
        formData.value.boreCreator = useUserStore.state.name;
        formData.value.boreStatus = 0;
        formData.value.isFrozen = 0;
        console.log(formData.value)
        let res: any = await addDesign(formData.value);
          console.log(res)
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

      } else {
        let res: any = await editDesign(formData.value)
        if (res.code == 200) {
          uni.showToast({
            title: '更新成功',
            duration: 2000
          });
          const instance = _this.proxy;
          const eventChannel = (instance as any).getOpenerEventChannel();
          eventChannel.emit("updateEvent", formData.value);
          uni.navigateBack();
        } else {

        }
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

const boreTypeOptions = ref([
  {text: '鉴别孔', value: '鉴别孔'},
  {text: '取土试样钻孔', value: '取土试样钻孔'},
  {text: '取水试样钻孔', value: '取水试样钻孔'},
  {text: '标准贯入试验孔', value: '标准贯入试验孔'},
  {text: '圆锥动力触探试验孔', value: '圆锥动力触探试验孔'},
  {text: '十字板剪切试验孔', value: '十字板剪切试验孔'},
  {text: '波速试验孔', value: '波速试验孔'},
  {text: '旁压试验孔', value: '旁压试验孔'},
  {text: '电阻率测试孔', value: '电阻率测试孔'},
  {text: '地温测试孔', value: '地温测试孔'},
  {text: '物探点', value: '物探点'},
  {text: '取土、取水试样钻孔', value: '取土、取水试样钻孔'},
  {text: '取土标贯钻孔', value: '取土标贯钻孔'},
  {text: '取土、取水标贯钻孔', value: '取土、取水标贯钻孔'},
  {text: '抽水试验孔', value: '抽水试验孔'},
  {text: '注水试验孔', value: '注水试验孔'},
  {text: '压水试验孔', value: '压水试验孔'},
  {text: '长期观测孔', value: '长期观测孔'},
  {text: '探井', value: '探井'},
  {text: '探槽（坑）', value: '探槽（坑）'},
  {text: '取土井孔', value: '取土井孔'},
  {text: '取水井孔', value: '取水井孔'},
  {text: '取土、取水井孔', value: '取土、取水井孔'},
  {text: '静力触探孔', value: '静力触探孔'},
  {text: '标准贯入孔', value: '标准贯入孔'},
  {text: '取土样钻孔', value: '取土样钻孔'}
]);


async function initDict() {
  // 获取地质层字典数据
  const dicts = await useDictSync(
      "bore_property"
  );

  // 赋值给响应式数据
  boreProperty.value = dicts.bore_property
}
</script>


<style scoped>
/* .custom-input {
  border-radius: 4px;
  min-height: 40px;
  width: calc(100% - 80px) !important;
}
 */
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
