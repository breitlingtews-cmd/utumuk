<template>
  <v-chart :option="option" autoresize/>
</template>

<script setup>
import "echarts";

import VChart, {THEME_KEY} from "vue-echarts";
import {ref, provide} from "vue";

const props = defineProps({
  data: Object,
  title: String,
});

// provide(THEME_KEY, 'dark');


const option = ref();

watchEffect(() => {
      // console.log('data:', props.data)
      option.value = {
        backgroundColor: "rgba(0, 0, 0, 0)", // 设置透明背景
        title: {
          text: props.title,
          left: "left",
          top: "top",
          textStyle: {
            fontSize: 16 // 设置标题文本的字体大小为16
          }
        },
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ["开孔", "终孔", "运行中钻孔", "取样", "回次记录", "原位试验"]
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: Array.from({ length: 31 }, (_, i) => `${i + 1}日`)
        },
        yAxis: {
          type: 'value'
        },
        series: props.data
      };
    }
);
</script>

<style scoped>

</style>
