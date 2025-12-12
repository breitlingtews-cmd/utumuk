<template>
  <div
      class="ukItem"
      @mouseover="handleMouseover"
      @mouseleave="handleMouseleave"
      @click="handleClick"
  >
    <img style="width: 54px" :src="icoSrc" />
<!--    <SvgIcon :iconClass="iconName" />-->
    <p class="ukItemTitle" :style="{ color: activeColor }"><slot></slot></p>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue';
import {getMenuIconFile} from "@/utils/pub-use";
import useMenuStore from "@/store/modules/menu";
import SvgIcon from "@/components/SvgIcon";


const props =  defineProps({
  // icon名称
  icoName: {
    type: String,
    default: ''
  } ,
  // 当前item index
  index: {
    type: String,
    default: ''
  },
})

const iconName = ref(props.icoName)

const emit = defineEmits(['click'])

const activeColor = ref("#b6b6c3");
const icoSrc = ref(getMenuIconFile(`${props.icoName}.svg`));

const menuStore = useMenuStore()

const handleMouseover = () => {
  activeColor.value = "#fd6c40";
  iconName.value = `${props.icoName}hover`;
   icoSrc.value = getMenuIconFile(`${props.icoName}hover.svg`);
};

const handleMouseleave = () => {
  if (props.index !== menuStore.menuListIndex) {
    activeColor.value = "#b6b6c3";
    iconName.value = `${props.icoName}`;
    icoSrc.value = getMenuIconFile(`${props.icoName}.svg`);
  }
};

const handleClick = () => {
  menuStore.menuListIndex = JSON.parse(JSON.stringify(props.index));
  emit('click');
};

const menuListIndex = computed(() => menuStore.menuListIndex)

watch(menuListIndex, (newValue) => {
  if (props.index === newValue) {
    activeColor.value = "#fd6c40";
    iconName.value = `${props.icoName}hover`;
    icoSrc.value = getMenuIconFile(`${props.icoName}hover.svg`);
  } else {
    activeColor.value = "#b6b6c3";
    iconName.value = `${props.icoName}`;
    icoSrc.value = getMenuIconFile(`${props.icoName}.svg`);
  }
}, { deep: true });

onMounted(() => {

  if (props.index === menuStore.menuListIndex) {
    activeColor.value = "#fd6c40";
    iconName.value = `${props.icoName}hover`;
    icoSrc.value = getMenuIconFile(`${props.icoName}hover.svg`);
  }
});
</script>

<style scoped lang="scss">
.ukItemTitle {
  font-size: 12px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #b6b6c3;
  line-height: 14px;
  -webkit-background-clip: text;
}
.ukItem {
  margin-top: 30px;
  cursor: pointer;
}
</style>
