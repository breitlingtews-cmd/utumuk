<template>
  <div class="ukunionInputComp">
    <div v-if="target">
      <div>
        <el-select
            v-model="value1"
            placeholder="请选择"

            style="width: 70%; float: left"
            filterable
            @blur="selectBlur1"
            @clear="selectClear1"
            @change="selectChange1"
        >
          <el-option
              v-for="(item,index) in options"
              :key="index+30086"
              :label="item.label"
              :value="item.label"
          />
        </el-select>
      </div>

      &nbsp;~&nbsp;
      <div>
        <el-select
            v-model="value2"
            placeholder="请选择"

            style="width: 70%; float: left"
            filterable
            @blur="selectBlur2"
            @clear="selectClear2"
            @change="selectChange2"
        >
          <el-option
              v-for="(item,index) in options"
              :key="index+20086"
              :label="item.label"
              :value="item.label"
          />
        </el-select>
      </div>
    </div>
    <div v-if="!target">
      <div>
        <el-select
            v-model="value3"
            placeholder="请选择"

            style="width: 70%; float: left"
            filterable
            @blur="selectBlur3"
            @clear="selectClear3"
            @change="selectChange3"
        >
          <el-option
              v-for="(item,index) in options"
              :key="index+10086"
              :label="item.label"
              :value="item.label"
          />
        </el-select>
      </div>
    </div>
    <a
        href="javascript:void(0);"
        @click="targetChange()"
        v-if="!target"
        class="unin-font">范围</a>
    <a
        href="javascript:void(0);"
        @click="targetChange()"
        v-if="target"
       class="unin-font">单个</a>
  </div>
</template>
<script setup>
import {ref, watch} from 'vue'

// 接收 props
const props = defineProps({
  modelValue: String,
  options: Object
})
const emit = defineEmits(['update:modelValue'])
// 使用 ref 创建响应式变量
const value1 = ref("");
const value2 = ref("");
const value3 = ref("");
const target = ref(false);

// 使用 watch 监听 props.modelValue 的变化
watch(() => props.modelValue, (newVal, oldVal) => {
  if (newVal){
    if (newVal.indexOf("~") === -1) {
      target.value = false;
      value3.value = newVal;
      value1.value = newVal;
      value2.value = "";
    } else {
      const valueArray = newVal.split('~');
      target.value = true;
      value1.value = valueArray[0];
      value2.value = valueArray[1];
    }
  }else {
    value1.value = "";
    value2.value = "";
    value3.value = "";
  }


}, {immediate: true});

// 组件挂载后的逻辑
onMounted(() => {
  if (props.modelValue ){
    if (props.modelValue.indexOf("~") === -1) {
      value3.value = props.modelValue;
      value1.value = props.modelValue;
    } else {
      const valueArray = props.modelValue.split('~');
      target.value = true;
      value1.value = valueArray[0];
      value2.value = valueArray[1];
    }
  }

});


function selectBlur1(e) {
  // 意见类型
  if (e.target.value !== '') {
    value1.value = e.target.value ;
    clickme()
       // 强制更新
  }
}
function selectClear1() {
  value1.value = ''
  clickme()
  
}
function selectChange1(val) {
  value1.value = val
  clickme()
  
}

function selectBlur2(e) {
  // 意见类型
  if (e.target.value !== '') {
    value2.value = e.target.value ;
    clickme()

  }
}
function selectClear2() {
  value2.value = ''
  clickme()
  
}
function selectChange2(val) {
  value2.value = val
  clickme()
  
}

function clickme() {

  const newval = value1.value + "~" + value2.value;
  console.log('change',newval)
  emit('update:modelValue', newval);
}

function selectBlur3(e) {
  // 意见类型
  if (e.target.value !== '') {
    value3.value = e.target.value ;
    emit('update:modelValue', value3.value);
  }
}
function selectClear3() {
  value3.value = ''
  emit('update:modelValue', value3.value);

  
}
function selectChange3(val) {

  value3.value = val
  emit('update:modelValue', value3.value);
  
}
function targetChange(){
  target.value = !target.value
  //    value1=value3;

  if(target.value){
    value1.value = value3.value
    clickme()

  }else{

    value3.value = value1.value
    emit('update:modelValue', value3.value);
  }

}

</script>


<style scoped lang="scss">
.ukunionInputComp {
  text-align: center;
  width: 100%;
  height: 100%;
}
.unin-font{
  float: left;
  margin-left: 10%;
  color: var(--el-color-primary)
}
</style>
