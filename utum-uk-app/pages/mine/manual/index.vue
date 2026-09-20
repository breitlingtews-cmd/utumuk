<template>
  <view>
      <web-view class="web-view" :src="pdfUrl" @message="onMessage" :update-title="false"></web-view>
  </view>
</template>

<script setup>
import { ref, onMounted,computed } from 'vue';
import store from '@/store'

const statusBarHeight = computed(() => {
  console.log('statusBar',store.getters.statusbar)
  return store.getters.statusbar
});
const customBarHeight = computed(() => {
  console.log('customBar',store.getters.custombar)
  return store.getters.custombar
});
const navBarHeight =computed(() => {
  console.log('navBarHeight',store.getters.custombar - store.getters.statusbar)
  return store.getters.custombar - store.getters.statusbar
});

const pdfUrl = ref('');


function onMessage(e) {
  if (e.data.type === 'viewerLoaded') {
    const script = `
      try {
        const viewer = window.PDFViewerApplication;
        viewer.eventBus.on('toolbarReady', () => {
          viewer.hideToolbar();
        });
      } catch (error) {
        console.error(error);
      }
    `;
    const webview = document.querySelector('.web-view');
    webview.postMessage({ type: 'execScript', data: script });
  }
}

function back() {
  uni.navigateBack({ delta: 1 });
}

onMounted(() => {
  pdfUrl.value = './static/manual/manual.html';
});
</script>

<style scoped>
.customBar {
  width: 100vw;
}
</style>
