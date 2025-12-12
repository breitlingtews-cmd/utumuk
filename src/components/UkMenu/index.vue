<template>
  <div class="uk-menu">
    <!-- logo -->
    <slot name="logo">
      <div class="uk-logo" @click="handleClickLogo">
        <img style="width: 110%" :src="appStore.logo" />
      </div>
    </slot>
    <el-divider></el-divider>

    <!-- 菜单栏 -->
    <div class="menuItem">
      <p class="projectName" v-if="appStore.projectName!== ''">{{ appStore.projectName }}</p>
      <slot></slot>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import useAppStore from '@/store/modules/app'
const appStore= useAppStore();

const emit = defineEmits(['clickLogo']);

const currentIndex = ref('')

const handleClickLogo = () => {
  emit('clickLogo');
};

onMounted(() => {
  // emit('groupIndex', {
  //   groupIndex: '',
  // });
});
</script>

<style scoped>
.menuItem::-webkit-scrollbar {
  display: none;
}
.menuItem {
  height: calc(100% - 70px);
  overflow-y: auto;
}
.projectName {
  font-size: 16px;
  font-family: PingFang SC-Heavy, PingFang SC;
  font-weight: 800;
  color: #353535;
  line-height: 19px;
  -webkit-background-clip: text;
}
.uk-logo {
  cursor: pointer;
  width: 110px;
}
.uk-menu {
  padding-left: 10px;
  background-image: url(@/assets/images/siderBarBg.png);
  padding-top: 38px;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}
</style>
