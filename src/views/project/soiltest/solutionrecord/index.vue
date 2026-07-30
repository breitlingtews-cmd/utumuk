<template>
  <div class="base-container-out">
    <div class="base-container-in">
      <div class="content-header">
        <div class="content-title">溶液管理</div>
      </div>

      <div class="content-main-div">
        <div class="top-nav">
          <button
            v-for="item in navItems"
            :key="item.key"
            type="button"
            :class="['nav-item', { active: activeNav === item.key }]"
            @click="activeNav = item.key"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </button>
        </div>

        <div class="content-area">
          <CalibrationList v-if="activeNav === 'calibration'" />
          <PreparationList v-else />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Checked, Files } from '@element-plus/icons-vue'
import CalibrationList from './components/CalibrationList.vue'
import PreparationList from './components/PreparationList.vue'

const activeNav = ref('calibration')
const navItems = [
  { key: 'calibration', label: '标准溶液标定', icon: Checked },
  { key: 'preparation', label: '溶液配制记录', icon: Files }
]
</script>

<style lang="scss" scoped>
.content-header {
  width: 100%;
  height: 100px;
  padding: 0 25px;
  display: flex;
  align-items: center;
  border-bottom: 1px solid #f5f5f5;
}

.content-title {
  font-size: large;
  font-weight: 600;
}

.content-main-div {
  width: 100%;
  height: calc(100% - 100px);
  padding: 10px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.top-nav {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 15px;
  background: #fff;
  border-radius: 4px;
  flex-shrink: 0;
}

.nav-item {
  height: 34px;
  padding: 0 16px;
  border: 0;
  border-radius: 4px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  background: #f5f7fa;
  cursor: pointer;
  font-size: 13px;

  &:hover {
    color: var(--el-color-primary);
    background: var(--el-color-primary-light-9);
  }

  &.active {
    color: #fff;
    background: var(--el-color-primary);
  }
}

.content-area {
  min-height: 0;
  flex: 1;
  overflow: hidden;
  background: #fff;
  border-radius: 4px;
}
</style>
