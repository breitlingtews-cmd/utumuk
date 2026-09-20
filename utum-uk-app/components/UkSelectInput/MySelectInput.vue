<template>
  <div>
    <div v-for="(color, index) in internalColors" :key="index" class="color-input">
      <!-- Conditionally prepend a tilde (~) before the second input -->
      <span v-if="index === 1">~</span>
      <!--      <uni-easyinput type="text" v-model="internalColors[index]" @input="updateValue"/>-->
      <uni-combox :candidates="options.map(item => item.value)" placeholder="请选择或输入"
                  v-model="internalColors[index]" @input="event=>updateValue(event, index)"></uni-combox>
      <div v-if="index === 0" style="margin-left: 5px">
        <button class="add-button"
                v-if="internalColors.length < 2" @click="addColor">+
        </button>
        <button class="add-button" v-if="internalColors.length > 1"
                @click="removeColor">-
        </button>

      </div>
    </div>
  </div>
</template>
<script setup>
import {ref, watch, defineProps, defineEmits} from 'vue';

const props = defineProps({
  modelValue: String,
  showPlus: Boolean,
  options: Object
});

const emits = defineEmits(['update:modelValue']);

const internalColors = ref(props.modelValue ? props.modelValue.split('~') : ['']);

/*const updateValue = () => {
  console.log('internalColors.value',internalColors.value.join('~'))
  emits('update:modelValue', internalColors.value.join('~'));
};*/

const updateValue = (event, index) => {
  internalColors.value[index] = event; // 更新特定索引的颜色值
  console.log('internalColors', internalColors.value.join('~'));
  emits('update:modelValue', internalColors.value.join('~'));
};

const addColor = () => {
  internalColors.value.push('');
};

const removeColor = () => {
  internalColors.value.pop();
  updateValue();
};

watch(() => props.modelValue, (newValue) => {
 if (newValue){
   if (newValue !== internalColors.value.join('~')) {
     internalColors.value = newValue.split('~');
   }
 }

});
</script>

<style>
.color-input {
  display: flex;
  margin-bottom: 8px;
}

.color-input input {
  flex: 1;
}

.add-button {
  height: 35px;
  width: 35px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
