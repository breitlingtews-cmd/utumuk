<template>
  <div class="base-container-out">
    <div class="base-container-in">

      <div class="content-header">
        <div class="content-title">成果数据</div>
      </div>
      
      <div class="content-main-div">
        <div class="content-area">
          <div class="content-main">
            <ProjectResultList />
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import ProjectResultList from './components/ProjectResultList.vue'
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