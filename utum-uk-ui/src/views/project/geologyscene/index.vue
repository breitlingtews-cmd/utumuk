<template>
  <div style="width: 100%; height: 100%" v-loading="loading">
    <iframe
      :src="src"
      style="width: 100%; height: 100%"
      ref="iframe"
      id="iframe"
    ></iframe>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { getToken } from "../../../utils/auth";
import useProjectStore from "../../../store/modules/project.js";
import { listConfig } from "../../../api/manage/system/config";
// 引入Vuex store模块
const belongProjectId = useProjectStore().id;

const src = ref("");

const iframe = ref(null) as any;

const loading = ref(true);

onMounted(() => {
  listConfig({ configKey: "system.geocsene.url" }).then((res) => {
    if (res.code == 200 && res.rows && res.rows.length > 0) {
      let resUrls = JSON.parse(res.rows[0].configValue);
      // 判断是内网还是外网

      let currentUrl = window.location.href; // 获取当前页面的URL

      // 假设你的内网地址都是以"192.168."开头的
      // 检查当前URL是否属于任何一个内网网段
      if (
        currentUrl.startsWith("http://10.") ||
        (currentUrl >= "http://172.16." && currentUrl <= "http://172.31.") ||
        currentUrl.startsWith("http://192.168.")
      ) {
        // 使用内网URL
        src.value = `${resUrls.internalUrl}?item=${belongProjectId}&token=${getToken()}`;
      } else {
        // 使用外网URL
        src.value = `${resUrls.externalUrl}?item=${belongProjectId}&token=${getToken()}`;
      }
      console.log(src.value);
    }
  });
  //ifram加载完毕函数
  iframe.value.onload = function () {
    console.log("iframe加载完毕");
    loading.value = false;
  };
});
</script>
