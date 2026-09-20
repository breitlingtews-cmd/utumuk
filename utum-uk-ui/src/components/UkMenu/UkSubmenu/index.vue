<template>
  <div>
    <div :class="[isOpen ? 'ukSubMenu_open' : 'ukSubMenu_close']">
      <img
          style="width: 54px; margin-top: 15px"
          :src="icoSrc"
          @click="openUkSubMenu"/>
<!--      <SvgIcon :iconClass="iconName"  @click="openUkSubMenu"/>-->
      <p class="ukItemTitle">{{ groupName }}</p>

      <transition name="el-collapse">
        <div v-if="isOpen">
          <el-divider></el-divider>
          <slot></slot>
          <div class="ukSubMenuPack" @click="closeGroup">
            <i
                class="el-icon-d-arrow-left"
                style="transform: rotate(90deg); cursor: pointer"
            ></i>
          </div>
        </div>
      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue';
import SvgIcon from "@/components/SvgIcon";
import {getMenuIconFile} from "@/utils/pub-use";
const props = defineProps({
  groupName: {
    type: String,
    default: "",
  },
  icoName: {
    type: String,
    default: "",
  },
});

const icoSrc = ref(getMenuIconFile(`${props.icoName}.svg`));
const isOpen = ref(false);
const iconName = ref(props.icoName)

const openUkSubMenu = () => {
  isOpen.value = !isOpen.value;
  if (isOpen.value) {
    // todo

  }
};

const closeGroup = () => {
  isOpen.value = false;
};

watch(isOpen, (newValue) => {
  if (newValue) {
    iconName.value = `${props.icoName}hover`;
    icoSrc.value = getMenuIconFile(`${props.icoName}hover.svg`);
  } else {
    iconName.value = `${props.icoName}`;
    icoSrc.value = getMenuIconFile(`${props.icoName}.svg`);
  }
});

onMounted(() => {
  // todo
});

</script>

<style scoped>
.ukSubMenu_close {
  cursor: pointer;
  margin-top: 15px;
}
.ukSubMenuPack {
  width: 100%;
  height: 21px;
  background: #f5f7fa;
  border-radius: 5px;
}
.ukSubMenu_open {
  cursor: pointer;
  margin-top: 15px;
  background: #ffffff;
  border-radius: 5px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.12), 0 2px 4px rgba(0, 0, 0, 0.12), 0 2px 4px rgba(0, 0, 0, 0.12), 0 0 6px rgba(0, 0, 0, 0.04);
}
.ukSubMenu_open .el-divider--horizontal {
  height: 1px;
  width: 111px;
  margin: 5px 5px;
}
</style>
