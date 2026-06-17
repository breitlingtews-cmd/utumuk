<template>
  <div class="base-container-out">
    <div class="base-container-in">

      <div class="content-header">
        <div class="content-title">过程数据</div>
      </div>
      
      <div class="content-main-div">
        <!-- 顶部横向导航 -->
        <div class="top-nav">
          <div 
            v-for="item in navItems" 
            :key="item.key"
            :class="['nav-item', { active: activeNav === item.key }]"
            @click="handleNavClick(item.key)"
          >
            <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
            <span class="nav-text">{{ item.label }}</span>
          </div>
        </div>
        
        <!-- 内容区域 -->
        <div class="content-area">
          <div class="content-main">
            <SoilTestData v-if="activeNav === 'soil_test'" />
            <RockUniaxialData v-else-if="activeNav === 'rock_uniaxial'" />
            <RockPointLoadData v-else-if="activeNav === 'rock_point_load'" />
            <WaterCorrosionData v-else-if="activeNav === 'water_corrosion'" />
            <WaterSaltData v-else-if="activeNav === 'water_salt'" />
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import IconSoilTest from '@/components/icons/processdata/IconSoilTest.vue'
import IconRockUniaxial from '@/components/icons/processdata/IconRockUniaxial.vue'
import IconRockPointLoad from '@/components/icons/processdata/IconRockPointLoad.vue'
import IconWaterCorrosion from '@/components/icons/processdata/IconWaterCorrosion.vue'
import IconWaterSalt from '@/components/icons/processdata/IconWaterSalt.vue'
import SoilTestData from './components/SoilTestData.vue'
import RockUniaxialData from './components/RockUniaxialData.vue'
import RockPointLoadData from './components/RockPointLoadData.vue'
import WaterCorrosionData from './components/WaterCorrosionData.vue'
import WaterSaltData from './components/WaterSaltData.vue'

const activeNav = ref('soil_test')

const navItems = [
  { key: 'soil_test', label: '土工试验数据', icon: IconSoilTest },
  { key: 'rock_uniaxial', label: '岩石-单轴抗压', icon: IconRockUniaxial },
  { key: 'rock_point_load', label: '岩石-点荷载', icon: IconRockPointLoad },
  { key: 'water_corrosion', label: '水工-水腐蚀性(S)', icon: IconWaterCorrosion },
  { key: 'water_salt', label: '水工-土的易溶盐(Z)', icon: IconWaterSalt }
]

function handleNavClick(key) {
  activeNav.value = key
}
</script>

<style lang="scss" scoped>
.content-header {
  padding: 0 25px;
  display: flex;
  flex-direction: row;
  width: 100%;
  height: 100px;
  border-bottom: 1px solid #f5f5f5;
  font-size: large;
  font-weight: 600;
  align-items: center;
}

.content-title {
  display: flex;
  height: 100%;
  width: 20%;
  font-size: large;
  font-weight: 600;
  align-items: center;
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
  flex-direction: row;
  align-items: center;
  gap: 8px;
  padding: 10px 15px;
  background: #fff;
  border-radius: 4px;
  flex-shrink: 0;
  overflow-x: auto;
  
  &::-webkit-scrollbar {
    height: 0;
  }
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  cursor: pointer;
  color: #606266;
  transition: all 0.3s;
  border-radius: 4px;
  background: #f5f7fa;
  white-space: nowrap;

  &:hover {
    background: var(--el-color-primary-light-9);
    color: var(--el-color-primary);
  }

  &.active {
    background: var(--el-color-primary);
    color: #fff;
    
    .nav-icon {
      color: #fff;
    }
  }

  .nav-icon {
    margin-right: 6px;
    font-size: 16px;
  }

  .nav-text {
    font-size: 13px;
  }
}

.content-area {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.content-main {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  background: #fff;
  border-radius: 4px;
  overflow: hidden;
}
</style>
