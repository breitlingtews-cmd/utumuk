<template>
  <div class="base-container-out">
    <div class="base-container-in">

      <div class="content-header">
        <div class="content-title">成果数据</div>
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
            <ProjectResultList 
              v-if="activeNav === 'soilTest'"
              :business-type="1" 
              business-name="岩土试验"
            />
            <ProjectResultList 
              v-else-if="activeNav === 'rockUniaxial'"
              :business-type="2" 
              business-name="岩石单轴"
            />
            <ProjectResultList 
              v-else-if="activeNav === 'rockPointLoad'"
              :business-type="3" 
              business-name="岩石点荷载"
            />
            <SampleResultList 
              v-else-if="activeNav === 'waterCorrosion'"
              :business-type="4" 
              business-name="水腐蚀性"
            />
            <SampleResultList 
              v-else-if="activeNav === 'soilSalt'"
              :business-type="5" 
              business-name="土可溶盐"
            />
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Document, Coin, Ticket, Stamp, Collection } from '@element-plus/icons-vue'
import ProjectResultList from './components/ProjectResultList.vue'
import SampleResultList from './components/SampleResultList.vue'

const activeNav = ref('soilTest')

const navItems = [
  { key: 'soilTest', label: '岩土试验', icon: Document },
  { key: 'rockUniaxial', label: '岩石-单轴抗压', icon: Coin },
  { key: 'rockPointLoad', label: '岩石-点荷载', icon: Ticket },
  { key: 'waterCorrosion', label: '水腐蚀性(S)', icon: Stamp },
  { key: 'soilSalt', label: '土可溶盐(Z)', icon: Collection }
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