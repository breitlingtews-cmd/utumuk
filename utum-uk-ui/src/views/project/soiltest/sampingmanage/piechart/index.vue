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
  name: String
});

// provide(THEME_KEY, 'dark');


const option = ref();

watchEffect(() => {
      // console.log('data:', props.data)
      option.value = {
        backgroundColor: "rgba(0, 0, 0, 0)", // 设置透明背景
        title: {
          text: props.title,
          left: "center",
          top: "top",
          textStyle: {
            fontSize: 16 // 设置标题文本的字体大小为16
          }
        },
        tooltip: {
          trigger: "item",
          formatter: function (params) {
            return `${params.name}: ${params.value} (${params.percent}%)`;
          }
        },
        legend: {
          // orient: 'vertical',
          // left: 'left',
          type: "scroll",
          top: "25",
          textStyle: {
            fontSize: 14 // 设置图例文本的字体大小为10
          },
          itemWidth: 14,
          itemHeight: 14,
          icon: "circle" // 设置图例项的图标为圆形
        },
        series: [
          {
            name: props.name,
            type: "pie",
            center: ["50%", "70%"], // 调整饼图的位置
            radius: ["35%", "50%"],
            bottom: 20,
            label: {
              show: true,
              fontSize: 14, // 设置标签的字体大小
            },
            labelLine: {
              length: 5, // 第一段线的长度
              length2: 10, // 第二段线的长度
            },
            data: props.data,
          }
        ]
      };
    }
);
</script>

<style scoped>

</style>
