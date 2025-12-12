<template>
  <div class="VariableInput">
    <el-input-number
        v-for="(item, i) in inputValues"
        :key="`input-number-${i}`"
        :value="item"
        @change="updateValue(i, $event)"
        style="width: 60px; margin-left: 5px"


        :controls="false"
        :min="0"
        :precision="0"
    ></el-input-number>
    <el-button


        v-if="isVariable"
        style="font-size: 14px; padding: 5px"
        @click="addInput()"
    >
      <el-icon>
        <Plus/>
      </el-icon>
    </el-button>
    <el-button


        v-if="isVariable"
        style="font-size: 14px; padding: 5px"
        @click="reduceInput()"
    >
      <el-icon>
        <Minus/>
      </el-icon>
    </el-button>
  </div>
</template>
<script setup>

import {ref, watch, onMounted} from 'vue'
import {Plus} from "@element-plus/icons-vue";

// 定义 props
const props = defineProps({
  modelValue: String,
  inputCount: {
    type: Number,
    default: 3
  },
  isVariable: {
    type: Boolean,
    default: true
  }
})

// 定义 emit
const emit = defineEmits(['update:modelValue'])

// 使用 ref 创建响应式变量
const inputValues = ref(Array(props.inputCount).fill("0"))

const updateValue = (index, newValue) => {
  console.log('index:', index, 'newValue:', newValue)
  const newValues = [...inputValues.value]
  newValues[index] = newValue
  inputValues.value = newValues

  nextTick(() => {
    // 在这里做一些界面更新后的操作
    returnValues()
  });
}


// 监听 inputCount 的变化来更新 inputValues 数组
watch(() => props.inputCount, (newVal, oldVal) => {
  inputValues.value = Array(newVal).fill('0')
}, {immediate: true})

watch(() => props.modelValue, (newVal, oldVal) => {
  console.log('old:', oldVal, 'newVal:', newVal)
  if (oldVal && !newVal) {
    inputValues.value = Array(props.inputCount).fill('0')
    // inputValues.value = [...Array(props.inputCount).fill('0')];
    console.log('重置后返回')
    console.log('inputValues.value', inputValues.value)
    // 在这里做一些界面更新后的操作
    returnValues()
  }
}, {immediate: true})


// 组件挂载时的逻辑
// onMounted(() => {
//   inputValues.value = Array(props.inputCount).fill("0")
// })

// 添加输入框
const addInput = () => {
  inputValues.value.push("0")
  returnValues()
}

// 减少输入框
const reduceInput = () => {
  if (inputValues.value.length === 1) {
    alert("至少一个") // 在 Vue 3 中，你可以使用浏览器的 alert 或自定义弹窗
  } else {
    inputValues.value.pop()
  }
  returnValues()
}

// function resetInput() {
//   inputValues.value = Array(props.inputCount).fill(0)  // 重置逻辑
// }
// 组合并返回 inputValues
const returnValues = () => {
  console.log(inputValues.value)
  const valueTemp = inputValues.value.join(",")
  console.log(valueTemp)
  emit('update:modelValue', valueTemp)
}

</script>

<style scoped>
.VariableInput {
  width: 100%;
  height: 100%;
}
</style>
