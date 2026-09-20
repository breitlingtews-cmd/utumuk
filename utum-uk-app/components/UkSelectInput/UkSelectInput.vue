<template>
  <view class="uk-select-input w-100 d-flex flex-column" :class="{'uk-select-input--compact': compact}">
    <view class="uk-select-input-row d-flex align-items-center">
      <uni-easyinput :inputBorder="false" :disabled="disabled||fileds.onlyChose"
                     class="uk-select-input-control float-start" style="flex: 1;"
                     v-model="currentValue"
                     :placeholder="fileds.onlyChose?'请选择':'请选择或输入'"
                     :focus="focus"
                     :confirm-type="confirmType"
                     :confirm-hold="confirmHold"
                     :cursor-spacing="cursorSpacing"
                     @focus="handleFocus"
                     @confirm="handleConfirm"/>
      <uni-icons v-if="!disabled" type="forward" size="26" color="#4f4f4f" @click="choseItem()">
      </uni-icons>

      <uni-icons v-if="!disabled && showPlus" :type="plusemptyOrCloseempty" size="26" color="#4f4f4f"
                 @click="addChoseItem()"></uni-icons>
    </view>

    <view class="mt-2 d-flex align-items-center " style="margin-right: 50rpx;" v-if="secondChoseItemVisible">
      ~
      <uni-easyinput :inputBorder="false" :placeholder="fileds.onlyChose?'请选择':'请选择或输入'"
                     :disabled="disabled||fileds.onlyChose" class="float-start" style="flex: 1;" v-model="currentValue2"
      />
      <uni-icons type="forward" size="26" color="#4f4f4f" @click="choseItem2()"></uni-icons>
    </view>

  </view>

</template>

<script setup lang="ts">
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {
  onMounted,
  ref,
  watch,
  defineProps,
  defineEmits
} from "vue"


const props = defineProps({
  modelValue: {
    type: String,
    default: ""
  },
  showPlus: {
    type: Boolean,
    default: false
  },
  disabled: {
    type: Boolean,
    default: false
  },
  compact: {
    type: Boolean,
    default: false
  },
  focus: {
    type: Boolean,
    default: false
  },
  confirmType: {
    type: String,
    default: "done"
  },
  confirmHold: {
    type: Boolean,
    default: false
  },
  cursorSpacing: {
    type: [Number, String],
    default: 0
  },
  fileds: {
    type: Object,
    default: () => ({})
  },
  selectList: {
    type: Array,
    default: () => {
      return []
    }
  }
})


const currentValue = ref("")
const currentValue2 = ref("")
const whichItem = ref(1)
const alreadyLoad = ref(false)
const emit = defineEmits(['update:modelValue', 'change', 'focus', 'confirm'])

const handleFocus = (event) => {
  emit('focus', event)
}

const handleConfirm = (event) => {
  emit('confirm', event)
}
watch(() => currentValue, () => {
  console.log('UKchanUKchangeUKchangeUKchangeUKchangeUKchangege');
  emit('change', currentValue.value)
})
watch(() => props.modelValue, () => {
  console.log('UKchanUKchangeUKchangeUKchangeUKchangeUKchangege');
  emit('change', currentValue.value)
})
watch(() => props.modelValue, (newval) => {

  if (secondChoseItemVisible.value) {

    let valueAry = newval.split("~")
    console.log(valueAry);

    if (valueAry.length > 1) {
      currentValue.value = newval.split("~")[0];
      currentValue2.value = newval.split("~")[1];
    } else {
      currentValue.value = newval.split("~")[0];
    }

  } else {
    currentValue.value = newval
  }
})

watch(currentValue, () => {
  if (secondChoseItemVisible.value && currentValue2.value) {
    emit('update:modelValue', currentValue.value + "~" + currentValue2.value)
  } else {
    emit('update:modelValue', currentValue.value)
  }
})

watch(currentValue2, () => {
  if (secondChoseItemVisible.value && currentValue2) {
    emit('update:modelValue', currentValue.value + "~" + currentValue2.value)
  } else {
    emit('update:modelValue', currentValue.value)
  }
})

const choseItem = () => {
  if ((props as any).selectList.length > 0) {
    uni.navigateTo({
      url: "/pages/common/selectItemList/SelectList?selectValue=" + JSON.stringify((props as any).selectList),
      events: {
        someEvent: (data) => {
          currentValue.value = data.data
        }
      }

    })
  }
  /*  else if ((props.fileds as any).selectParam.type) {
      uni.navigateTo({
        url: "/pages/common/selectItemList/SelectList?id=" + props.fileds.selectParam.type,
        events: {
          someEvent: (data) => {
            currentValue.value = data.data
          }
        }

      })
    }*/
  else {
    uni.showToast({
      duration: 2000,
      title: "无选择值"
    })
  }

}

const choseItem2 = () => {
  whichItem.value = 2;
  if ((props as any).selectList.length > 0) {
    uni.navigateTo({
      url: "/pages/common/selectItemList/SelectList?selectValue=" + JSON.stringify((props as any).selectList),
      events: {
        someEvent: (data) => {
          currentValue2.value = data.data
        }
      }

    })
  }
  /*  else if (props.fileds.selectParam.type) {
      console.log('跳转 跳转');
      uni.navigateTo({
        url: "/pages/common/selectItemList/SelectList?id=" + props.fileds.selectParam.type,
        events: {
          someEvent: (data) => {
            currentValue2.value = data.data
          }
        }

      })
    }*/
  else {
    uni.showToast({
      duration: 2000,
      title: "无选择值"
    })
  }
}

const secondChoseItemVisible = ref(false)
const plusemptyOrCloseempty = ref("plusempty")

/**
 * 更替展开按钮
 */
const addChoseItem = () => {
  secondChoseItemVisible.value = !secondChoseItemVisible.value;

  /**
   * 如果当前将要不显示第二个输入框了，那么 就将第二个输入框的值设置为空
   */
  if (!secondChoseItemVisible.value) {
    currentValue2.value = ""
  }

  /**
   * 更替按钮样式，加号或者是叉号
   */
  if (plusemptyOrCloseempty.value == "plusempty") {
    plusemptyOrCloseempty.value = "closeempty"
  } else {
    plusemptyOrCloseempty.value = "plusempty"
  }
}

onShow(() => {
  // console.log("组件触发");
  // if (whichItem.value == 1) {
  // 	currentValue.value = Utils.storageUtils.getCurrentChoseValue();
  // } else {
  // 	currentValue2.value = Utils.storageUtils.getCurrentChoseValue();
  // }


  // console.log("currentValue.value",currentValue.value)
})

// watch(() => props.value, (newValue, oldValue) => {

// 	console.log(newValue);
// 	currentValue.value = newValue


// })


onMounted(() => {
  // console.log(props);

  // 延迟函数
  setTimeout(() => {
    currentValue.value = props.modelValue
    console.log('currentValue.value', currentValue.value)
    if (props.modelValue && props.modelValue.includes('~')) {
      console.log('组件加载', props.modelValue)
      console.log('包含~')
      let valueAry = props.modelValue.split("~")
      console.log(valueAry);

      if (valueAry.length > 1) {
        currentValue.value = props.modelValue.split("~")[0];
        currentValue2.value = props.modelValue.split("~")[1];
      } else {
        currentValue.value = props.modelValue.split("~")[0];
      }
      addChoseItem()
    }
  }, 300)

})
</script>

<style>
.uk-select-input {
  margin-right: 100rpx;
}

.uk-select-input-row {
  width: 100%;
}

.uk-select-input--compact {
  min-width: 0;
  margin-right: 0;
}

.uk-select-input--compact .uk-select-input-row {
  box-sizing: border-box;
  height: 70rpx;
  padding-left: 6rpx;
  border: 1px solid #e2e5e8;
  border-radius: 4px;
  background: #fff;
  overflow: hidden;
}

.uk-select-input--compact .uk-select-input-control {
  min-width: 0;
}

.content {
  text-align: center;
  height: 400upx;
  margin-top: 200upx;
}
</style>
