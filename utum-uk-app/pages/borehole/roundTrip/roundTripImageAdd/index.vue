<template>
  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="添加回次记录照片">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">

    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" border :model="formData" :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%">
          <uni-forms-item label="回次图片" name="imageUrl">
            <uk-image-video-input  style="background: white" :limit="3"
                                  :cameraType="['camera','camera','file']" v-model="formData.imageUrl"></uk-image-video-input>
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
  ref
} from "vue"

import {
  useNavBar
} from '@/public/hook/useNavBar';

import {
  useDict, useDictSync
} from "@/utils/dict";
import {
  DrillRoundTrip
} from "@/public/common/objectType";

import {
  addRoundTripImage
} from "@/api/borehole/roundtrip";

import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';
import {v4 as uuidv4} from 'uuid';
/*const {
  round_trip_type,
  drilling_tool_type,
  drilling_tool_diameter
} = useDict("round_trip_type", "drilling_tool_type", "drilling_tool_diameter") as any*/

const round_trip_type = ref([]);
const drilling_tool_type = ref([]);
const drilling_tool_diameter = ref([]);


const formData = ref({} as DrillRoundTrip);

const rules = ref({
  imageUrl: {
    rules: [
      {
        required: true,
        errorMessage: '请上传图片',
      }
    ]
  },
})

onLoad(async (option) => {
  formData.value.boreholeId = option.boreholeId
})

const form = ref(null)

const submit = async () => {

  console.log(formData.value);

  form.value.validate().then(async response => {
    formData.value.id = uuidv4().replace(/-/g, '') // 生成 UUID 并去除所有的破折号
    let res: any = await addRoundTripImage(formData.value);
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
