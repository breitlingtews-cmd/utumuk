<template>

  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="编辑回次记录">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">

    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" :model="formData" border :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%">
          <uni-forms-item label="工作类型" name="roundTripType" required>
            <!--            <uni-data-select
                            v-model="formData.roundTripType"
                            :localdata="round_trip_type"
                            :clear="false"
                        ></uni-data-select>-->
            <uk-select-input v-model="formData.roundTripType" :fileds="{onlyChose:true}"
                             :selectList="round_trip_type"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="起始深度" name="startDepth" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.startDepth" placeholder="请输入起始深度"
                             @blur="event => onInput(event, 'startDepth')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="终止深度" name="endingDepth" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.endingDepth" placeholder="请输入终止深度"
                             @blur="event => onInput(event, 'endingDepth')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="钻杆长度" name="drillPipeLength" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.drillPipeLength" placeholder="请输入钻杆长度"
                             @blur="event => onInput(event, 'drillPipeLength')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="机上余尺" name="drillPiperRemainLength" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.drillPiperRemainLength" placeholder="请输入机上余尺"
                             @blur="event => onInput(event, 'drillPiperRemainLength')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="钻具长度" name="drillingToolLength" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.drillingToolLength" placeholder="请输入钻具长度"
                             @blur="event => onInput(event, 'drillingToolLength')"/>
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="钻具类型" name="drillingToolType" required>
            <!--            <uni-combox :candidates="drilling_tool_type.map(item => item.value)" placeholder="请选择或输入钻具类型"
                                    v-model="formData.drillingToolType"></uni-combox>-->
            <uk-select-input v-model="formData.drillingToolType" :fileds="{}"
                             :selectList="drilling_tool_type"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="钻具直径" name="drillingToolDiameter" required>
            <!--            <uni-combox :candidates="drilling_tool_diameter.map(item => item.value)" placeholder="请选择或输入钻具直径"
                                    v-model="formData.drillingToolDiameter"></uni-combox>-->
            <uk-select-input v-model="formData.drillingToolDiameter" :fileds="{}"
                             :selectList="drilling_tool_diameter"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="钻进情况记录" name="drillingDescription">
            <uni-easyinput type="textarea" v-model="formData.drillingDescription" placeholder="请输入钻具长度(米)"/>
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
  onMounted,
  ref,
} from "vue"

import {
  useNavBar
} from '@/public/hook/useNavBar';
import {
  DrillRoundTrip
} from "@/public/common/objectType";

import {
  editRoundTrip,
  getInfo,
} from "@/api/borehole/roundtrip";

import {
  useDict, useDictSync
} from "@/utils/dict";
import UkSelectInput from "@/components/UkSelectInput/UkSelectInput.vue";

/*const {
  round_trip_type,
  drilling_tool_type,
  drilling_tool_diameter
} = useDict("round_trip_type", "drilling_tool_type", "drilling_tool_diameter") as any*/

const round_trip_type = ref([]);
const drilling_tool_type = ref([]);
const drilling_tool_diameter = ref([]);

const formData = ref({} as DrillRoundTrip);

const currentId = ref('')

const rules = ref({
  roundTripType: {
    rules: [
      {
        required: true,
        errorMessage: '请选择工作类型',
      }
    ]
  },
  startDepth: {
    rules: [
      {
        required: true,
        errorMessage: '请输入起始深度',
      }
    ]
  },
  endingDepth: {
    rules: [{
      required: true,
      errorMessage: '请输入终止深度',
    }]
  },
  drillPipeLength: {
    rules: [{
      required: true,
      errorMessage: '请输入钻杆长度',
    }]
  },
  drillPiperRemainLength: {
    rules: [{
      required: true,
      errorMessage: '请输入机上余尺',
    }]
  },
  drillingToolLength: {
    rules: [{
      required: true,
      errorMessage: '请输入钻具长度',
    }]
  },
  drillingToolType: {
    rules: [{
      required: true,
      errorMessage: '请输入钻具类型',
    }]
  },
  drillingToolDiameter: {
    rules: [{
      required: true,
      errorMessage: '请输入钻具直径',
    }]
  },
})

onLoad(async (option) => {
  await initDict()
  currentId.value = option.id
  await getRoundTripInfo();
})

/**
 * 查询回次记录
 */
const getRoundTripInfo = async () => {
  let res = await getInfo(currentId.value) as any
  formData.value = res.data;
}

const form = ref(null)

const submit = async () => {

  /*if (Utils.storageUtils.getOfflinePattern()) {
    Utils.offline.updateDrillRoundtrip(formData.value);
    Utils.synchronization.insertOfflineOperation(formData.value.id, "drill_roundtrip", "UPDATE");
    const instance = _this.proxy
    const eventChannel = (instance as any).getOpenerEventChannel();
    eventChannel.emit("updateEvent", formData.value)
    uni.navigateBack()
  } else {
    let res: any = await API.drillRoundtrip.update(formData.value)
    if (res.code == 200) {
      uni.showToast({
        title: '更新成功',
        duration: 2000
      });
      Utils.offline.updateDrillRoundtrip(formData.value)
      const instance = _this.proxy
      const eventChannel = (instance as any).getOpenerEventChannel();
      eventChannel.emit("updateEvent", formData.value)
      uni.navigateBack()
    }
  }*/

  form.value.validate().then(async response => {
    let res: any = await editRoundTrip(formData.value);
    if (res.code == 200) {
      uni.showToast({
        title: '更新成功',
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

async function initDict() {
  // 获取钻探相关的字典数据
  const dicts = await useDictSync(
      "round_trip_type", "drilling_tool_type", "drilling_tool_diameter"
  );

  // 赋值给响应式数据
  round_trip_type.value = dicts.round_trip_type;
  drilling_tool_type.value = dicts.drilling_tool_type;
  drilling_tool_diameter.value = dicts.drilling_tool_diameter;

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
.content {
  text-align: center;
  height: 400upx;
  margin-top: 200upx;
}

.example {
  padding: 15px;
}
</style>
