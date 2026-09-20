<template>
  <v-chart :option="option" autoresize/>
</template>

<script setup>
import "echarts";

import VChart from "vue-echarts";
import {ref} from "vue";

const props = defineProps({
  data: {
    type: Array,
    default: () => []
  },
  title: String,
  name: String
});

const option = ref();

watchEffect(() => {
  const chartData = Array.isArray(props.data) ? props.data : [];
  const names = chartData.map((item) => item.name);
  const values = chartData.map((item) => item.value);

  option.value = {
    backgroundColor: "rgba(0, 0, 0, 0)",
    title: {
      text: props.title,
      left: "center",
      top: "top",
      textStyle: {
        fontSize: 16
      }
    },
    tooltip: {
      trigger: "axis",
      axisPointer: {
        type: "shadow"
      },
      formatter: function (params) {
        const item = params && params.length ? params[0] : null;
        return item ? `${item.name}: ${item.value}` : "";
      }
    },
    grid: {
      left: 18,
      right: 18,
      top: 58,
      bottom: 18,
      containLabel: true
    },
    xAxis: {
      type: "value",
      minInterval: 1,
      axisLine: {
        show: false
      },
      splitLine: {
        lineStyle: {
          color: "#edf0f5"
        }
      }
    },
    yAxis: {
      type: "category",
      data: names,
      axisTick: {
        show: false
      },
      axisLabel: {
        width: 86,
        overflow: "truncate",
        fontSize: 10
      }
    },
    series: [
      {
        name: props.name,
        type: "bar",
        data: values,
        barMaxWidth: 14,
        itemStyle: {
          borderRadius: [0, 8, 8, 0],
          color: "#5b75d6"
        },
        label: {
          show: true,
          position: "right",
          fontSize: 12,
          color: "#333"
        }
      }
    ]
  };
});
</script>

<style scoped>

</style>
