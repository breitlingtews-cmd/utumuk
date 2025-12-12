<template>
  <div
      class="UkSubMenuItem"
      @mouseover="handleMouseover"
      @mouseleave="handleMouseleave"
      @click="handleClick"
  >
    <p class="ukItemTitle" :style="{ color: activeColor }"><slot></slot></p>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import useMenuStore from "@/store/modules/menu";
const menuStore = useMenuStore()

const props = defineProps({
  index: {
    type: String,
    default: ''
  }
})

const menuListIndex = computed(() => menuStore.menuListIndex)

const emit = defineEmits(['click'])

const activeColor = ref("#b6b6c3");

const handleClick = () => {
  menuStore.menuListIndex = JSON.parse(JSON.stringify(props.index));
  emit('click');
};

const handleMouseover = () => {
  activeColor.value = "#fd6c40";
};

const handleMouseleave = () => {
  if (props.index !== menuStore.menuListIndex) {
    activeColor.value = "#b6b6c3";
  }
};

watch(menuListIndex, (newValue) => {
  if (props.index === newValue) {
    activeColor.value = "#fd6c40";
  } else {
    activeColor.value = "#b6b6c3";
  }
});

</script>

<style scoped>
.ukItemTitle {
  font-size: 12px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #b6b6c3;
  line-height: 14px;
  -webkit-background-clip: text;
}
.UkSubMenuItem {
  padding: 5px;
  cursor: pointer;
}
</style>
