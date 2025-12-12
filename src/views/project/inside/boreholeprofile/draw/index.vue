<template>
  <div class="draw" id="draw" ref="drawRef"></div>
  <el-button type="primary" @click="exportToDxf" class="export-button">导出DXF</el-button>
</template>

<script setup>
import { onMounted, ref, watch } from "vue";
import * as Konva from "konva";
import { getBoreHoleListAndDescriptionByIds } from "@/api/project/drillingdata.js";
import wellknown from "wellknown";
import { analyzeStratums, drawLegend, fillStratumRect } from "./legendDrawer.js";

// 初始化 Konva 的 Stage 和 Layer
const drawRef = ref(null);

const boreAndDescriptionList = ref([]);

onMounted(() => {
  console.log("画布尺寸：", drawRef.value.clientWidth, drawRef.value.clientHeight);
  initKonva();
  getData();
});

const props = defineProps({
  modelValue: String,
  currentBoreholeId: Array,
});

const maxDepth = ref(0);

let leftaxisLayer = null;

let padding = 50; // 设置内边距

const boreholeWidth = 20;
const stratumSpacing = 2;
const axisStartY = padding + 40;
const screenHeight = ref(0);
const roundedMaxDepth = ref(0);
let averageDistance = 0;

let scale = 0;

// 添加新的引用
const stratumPatterns = ref(new Map());

// 修改 drawBoreHole 函数
const drawBoreHole = () => {
  if (!layer) {
    console.error("图层未初始化");
    return;
  }

  layer.destroyChildren(); // 清除现有的图形

  // 获取画布宽度
  const canvasWidth = drawRef.value.clientWidth - 2 * padding;

  // 计算有间距钻孔的平均间距
  averageDistance = calculateAverageDistance();
  console.log("平均间距：", averageDistance);
  if (averageDistance == 0) {
    averageDistance = 50;
  }
  // 计算比例尺
  scale = canvasWidth / (averageDistance * boreAndDescriptionList.value.length);
  console.log("scale", scale);
  boreAndDescriptionList.value[0].distance = averageDistance / 2;
  let currentX = padding; // 第一个钻孔相对坐标轴偏移20

  boreAndDescriptionList.value.forEach((borehole, index) => {
    console.log("绘制钻孔：", borehole.boreholeCode, "位置：", currentX);
    const distance = (borehole.distance ? borehole.distance : averageDistance) * scale;
    // 绘制钻孔名称
    const nameText = new Konva.Text({
      x: currentX + distance - boreholeWidth / 2 - boreholeWidth,
      y: padding,
      text: `${borehole.boreholeCode}`,
      fontSize: 12,
      fill: "black",
      align: "center",
      width: boreholeWidth * 3,
    });
    layer.add(nameText);

    if (index > 0) {
      // 绘制与前一个钻孔的距离
      const distanceText = new Konva.Text({
        x: currentX,
        y: padding + 20,
        text: `${
          borehole.distance ? borehole.distance.toFixed(2) : averageDistance.toFixed(2)
        }m`,
        fontSize: 10,
        fill: "black",
        align: "center",
        width: distance,
      });
      layer.add(distanceText);

      // 绘制距离线
      const distanceLine = new Konva.Line({
        points: [currentX, padding + 30, currentX + distance, padding + 30],
        stroke: "black",
        strokeWidth: 1,
      });
      layer.add(distanceLine);

      // 绘制两端的短竖线
      const leftVerticalLine = new Konva.Line({
        points: [currentX, padding + 28, currentX, padding + 32],
        stroke: "black",
        strokeWidth: 1,
      });
      layer.add(leftVerticalLine);

      const rightVerticalLine = new Konva.Line({
        points: [currentX + distance, padding + 28, currentX + distance, padding + 32],
        stroke: "black",
        strokeWidth: 1,
      });
      layer.add(rightVerticalLine);
    }

    // 绘制地层
    let accumulatedDepth = 0;
    if (Array.isArray(borehole.stratumDescriptionList)) {
      borehole.stratumDescriptionList.forEach((stratum, stratumIndex) => {
        if (!stratum) {
          console.error("地层数据为空");
          return;
        }
        const stratumHeight =
          (stratum.stratumBottomDepth / roundedMaxDepth.value) * screenHeight.value;

        const stratumRect = new Konva.Rect({
          x: currentX + distance - boreholeWidth / 2,
          y: axisStartY + accumulatedDepth + (stratumIndex > 0 ? stratumSpacing : 0),
          width: boreholeWidth,
          height: stratumHeight - accumulatedDepth - stratumSpacing,
          stroke: "black",
          strokeWidth: 1,
          fillPatternImage: stratumPatterns.value.get(stratum.stratumName),
          fillPatternRepeat: "repeat",
        });

        layer.add(stratumRect);
        // 填充地层矩形
        fillStratumRect(
          layer,
          stratum.stratumName,
          currentX + distance - boreholeWidth / 2,
          axisStartY + accumulatedDepth + (stratumIndex > 0 ? stratumSpacing : 0),
          boreholeWidth,
          stratumHeight - accumulatedDepth - stratumSpacing
        );
        accumulatedDepth = stratumHeight;
      });
    } else {
      console.error("钻孔没有地层数据或数据格式不正确", borehole);
    }

    currentX += distance;
  });
  // 刷新图层
  layer.batchDraw();
  console.log("图层已刷新");
};
// 计算钻孔的平均间距
const calculateAverageDistance = () => {
  let totalDistance = 0;
  let validBoreholes = 0;
  console.log("钻孔数据：", boreAndDescriptionList.value);

  // 确保至少有两个钻孔
  if (boreAndDescriptionList.value.length < 2) {
    console.warn("钻孔数量不足，无法计算平均间距");
    return 0;
  }

  for (let i = 1; i < boreAndDescriptionList.value.length; i++) {
    const currentBorehole = boreAndDescriptionList.value[i - 1];
    const nextBorehole = boreAndDescriptionList.value[i];

    // 检查是否有坐标
    if (currentBorehole.geom && nextBorehole.geom) {
      try {
        console.log("currentBorehole.geom", currentBorehole.geom);
        const currentPoint = wellknown(currentBorehole.geom);
        const nextPoint = wellknown(nextBorehole.geom);

        if (
          currentPoint &&
          nextPoint &&
          currentPoint.coordinates &&
          nextPoint.coordinates
        ) {
          const distance = Math.sqrt(
            Math.pow(nextPoint.coordinates[0] - currentPoint.coordinates[0], 2) +
              Math.pow(nextPoint.coordinates[1] - currentPoint.coordinates[1], 2)
          );
          totalDistance += distance;
          nextBorehole.distance = distance;
          validBoreholes++;
        }
      } catch (error) {
        console.error("解析钻孔坐标时出错:", error);
      }
    }
  }

  if (validBoreholes === 0) {
    console.warn("没有有效的钻孔坐标，无法计算平均间距");
    return 0;
  }

  return totalDistance / validBoreholes;
};

// 画布左边的坐标轴
const drawLeftAxis = () => {
  // 如果图层已经存在，清空其内容
  if (leftaxisLayer) {
    leftaxisLayer.destroyChildren();
  } else {
    // 如果图层不存在，创建一个新图层
    leftaxisLayer = new Konva.Layer();
    stage.add(leftaxisLayer);
  }

  // 获取屏幕高度
  const screenHeight = drawRef.value.clientHeight - 20 - 2 * padding; // 减去上下的内边距

  // 将最大深度四舍五入到10的倍数
  const roundedMaxDepth = Math.ceil(maxDepth.value / 10) * 10;

  // 计算每个刻度在屏幕上的高度位置
  const tickHeight = screenHeight / 10; // 10个刻度，每个刻度的屏幕高度

  // 计算每个刻度代表的深度值
  const tickDepth = roundedMaxDepth / 10; // 每个刻度的深度值

  const textHeight = 40; // 与 drawBoreHole 中的 textHeight 保持一致
  const axisStartY = padding + textHeight;
  const axisHeight = screenHeight;

  // 调整坐标轴的起始 x 坐标
  const axisStartX = padding;

  // 绘制黑白交替的柱状图
  for (let i = 0; i < 10; i++) {
    const yPosition = axisStartY + i * (axisHeight / 10);

    // 根据奇偶性来设置矩形的颜色
    const rectColor = i % 2 === 0 ? "black" : "#F0F0F0";

    // 绘制矩形
    const rect = new Konva.Rect({
      x: axisStartX, // 从左边开始绘制，添加内边距
      y: yPosition, // 矩形的起点Y坐标
      width: 10, // 矩形宽度
      height: axisHeight / 10, // 矩形高度等于刻度间距
      fill: rectColor, // 矩形填充颜色
    });
    leftaxisLayer.add(rect);
  }

  // 绘制刻度线和刻度值
  for (let i = 0; i <= 10; i++) {
    // 计算刻度的屏幕位置（Y坐标）
    const yPosition = axisStartY + i * (axisHeight / 10);

    // 绘制刻度线
    const tickLine = new Konva.Line({
      points: [axisStartX, yPosition, axisStartX + 10, yPosition],
      stroke: "black",
      strokeWidth: 2,
    });
    leftaxisLayer.add(tickLine);

    // 绘制刻度值（深度值）
    const tickLabel = new Konva.Text({
      x: axisStartX + 15,
      y: yPosition - 10,
      text: `${Math.round(i * tickDepth)} m`,
      fontSize: 14,
      fill: "black",
    });
    leftaxisLayer.add(tickLabel);
  }

  // 重新绘制图层
  leftaxisLayer.draw();
};

function initKonva() {
  // 初始化 Konva 的 Stage，用于绘制画布
  stage = new Konva.Stage({
    container: "draw", // 画布所在容器的ID
    width: drawRef.value.clientWidth, // 设置画布的宽度减去两侧的内边距
    height: drawRef.value.clientHeight - 20, // 设置画布的高度减去上下的内边距
    draggable: true, // 启用画布拖拽功能
    x: padding, // 初始化时将舞台移到内边距区域
    y: padding, // 初始化时将舞台移到内边距区域
  });

  // 创建绘图层（参与缩放）
  layer = new Konva.Layer();
  stage.add(layer); // 添加绘图层

  // 监听缩放事件，但不缩放背景
  stage.on("wheel", (e) => {
    e.evt.preventDefault(); // 阻止默认的滚动行为

    const scaleBy = 1.1; // 缩放比例
    const oldScale = stage.scaleX(); // 获取当前缩放比例
    const mousePointTo = {
      x: stage.getPointerPosition().x / oldScale - stage.x() / oldScale,
      y: stage.getPointerPosition().y / oldScale - stage.y() / oldScale,
    };

    // 修正缩放方向：向下滚动时缩小，向上滚动时放大
    const newScale = e.evt.deltaY < 0 ? oldScale * scaleBy : oldScale / scaleBy;

    // 限制缩放比例（可选）
    const minScale = 0.5;
    const maxScale = 5;
    const finalScale = Math.max(minScale, Math.min(maxScale, newScale));

    stage.scale({ x: finalScale, y: finalScale });

    const newPos = {
      x: -(mousePointTo.x - stage.getPointerPosition().x / finalScale) * finalScale,
      y: -(mousePointTo.y - stage.getPointerPosition().y / finalScale) * finalScale,
    };
    stage.position(newPos);

    // 只对绘图层进行缩放和移动调整
    layer.batchDraw();
  });

  screenHeight.value = drawRef.value.clientHeight - 20 - 2 * padding;
}

watch(
  () => props.currentBoreholeId,
  (newval) => {
    getData();
  }
);

const getData = async () => {
  try {
    maxDepth.value = 0;
    // 获取数据
    let res = await getBoreHoleListAndDescriptionByIds({ ids: props.currentBoreholeId });
    if (res && res.data) {
      boreAndDescriptionList.value = res.data;
      console.log(
        "获取到的钻孔数据：",
        JSON.stringify(boreAndDescriptionList.value, null, 2)
      );

      // 计算最大深度
      boreAndDescriptionList.value.forEach((bore) => {
        if (bore && Array.isArray(bore.stratumDescriptionList)) {
          let boreDepth = 0;
          bore.stratumDescriptionList.forEach((stratum) => {
            boreDepth = Math.max(boreDepth, stratum.stratumBottomDepth);
          });
          maxDepth.value = Math.max(maxDepth.value, boreDepth);
        }
      });

      console.log("计算得到的最大深度：", maxDepth.value);
      roundedMaxDepth.value = Math.ceil(maxDepth.value / 10) * 10;

      // 在这里调用 analyzeStratums
      analyzeStratums(boreAndDescriptionList.value);
      console.log("地层分析完成");

      drawLeftAxis();
      drawBoreHole();
      // 在 getData 函数中
      drawLegend(stage, padding);
    } else {
      console.error("获取钻孔数据失败", res);
    }
  } catch (error) {
    console.error("获取钻孔数据时发生错误", error);
  }
};

const emit = defineEmits(["update:modelValue"]);

let stage = null;
let layer = null;

import Konva2DXF from "./knova2dxf.js";
const exportToDxf = () => {
  const konva2Dxf = new Konva2DXF(stage);
  konva2Dxf.exportDXF("drawing.dxf");
};
</script>

<style lang="scss" scoped>
.draw {
  height: 100%;
  width: 100%;
}
</style>
