<template>
  <view class="d-flex align-items-center layerCode">

    <uni-easyinput  v-model="code1" @blur="inputBlur1" placeholder="主层"
                   :disabled="disabled"></uni-easyinput>
    -
    <uni-easyinput  v-model="code2" @blur="inputBlur2" placeholder="亚层"
                   :disabled="disabled"></uni-easyinput>
    -
    <uni-easyinput  v-model="code3" @blur="inputBlur3" placeholder="次亚层"
                   :disabled="disabled"></uni-easyinput>

  </view>
</template>

<script lang="ts" setup>
import {
  onMounted,
  ref,
  watch
} from "vue"

const props = defineProps({
  modelValue: {
    type: String,
    default: ""
  },
  disabled: {
    type: Boolean,
    default: false
  },
})
const emit = defineEmits(['update:modelValue'])


const code = ref("")
const code1 = ref("")
const code2 = ref("")
const code3 = ref("")

const inputBlur1 = () => {
  if (code1.value == "") {
    uni.showToast({
      icon: "none",
      title: "主层必填"
    })
  }

}


const inputBlur2 = () => {

  if (code2.value == "") {
    code2.value = "0"
  }


}


const inputBlur3 = () => {


  if (code3.value == "") {
    code3.value = "0"
  }
}


watch(code1, (newval) => {
  code.value = code1.value + '-' + code2.value + '-' + code3.value
})

watch(code2, (newval) => {
  code.value = code1.value + '-' + code2.value + '-' + code3.value
})

watch(code3, (newval) => {
  code.value = code1.value + '-' + code2.value + '-' + code3.value
})

watch(code, (newval) => {

  emit('update:modelValue', newval)
})


watch(() => props.modelValue, (newval) => {
  console.log('newval', newval);
  let codeList = props.modelValue?.split("-");
  if (codeList)
    for (let index = 0; index < codeList?.length; index++) {
      if (index == 0) {
        code1.value = codeList[index]
      }
      if (index == 1) {
        code2.value = codeList[index]
      }
      if (index == 2) {
        code3.value = codeList[index]
      }
    }
})


onMounted(() => {


  let codeList = props.modelValue?.split("-");

  if (codeList)
    for (let index = 0; index < codeList?.length; index++) {
      if (index == 0) {
        code1.value = codeList[index]
      }
      if (index == 1) {
        code2.value = codeList[index]
      }
      if (index == 2) {
        code3.value = codeList[index]
      }

    }
})
</script>

<style scoped>
.layerCode >>> uni-easyinput {
  width: 120rpx;
}

.layerCode >>> .uni-easyinput {
  text-align: center !important;
}

.layerCode >>> .uni-easyinput__content {
  min-height: 14px;
}

.layerCode >>> .content-clear-icon {
  color: #999999;
}

.layerCode >>> .is-input-border {
  border-top: 0px;
  border-left: 0px;
  border-right: 0px;
  border-bottom: 1px solid #080809;
}

.layerCode {
  display: flex;
  align-items: center;
}

</style>
