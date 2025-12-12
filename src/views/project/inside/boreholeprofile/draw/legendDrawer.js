import * as Konva from "konva";

let stratumPatterns = new Map();

const createFillPattern = (index) => {
  const patternSize = 20;
  const group = new Konva.Group({
    width: patternSize,
    height: patternSize,
  });

  // 定义基本图案函数
  const patterns = [
    // 1. 水平线
    () => new Konva.Line({
      points: [0, patternSize / 2, patternSize, patternSize / 2],
      stroke: 'black',
      strokeWidth: 1,
    }),
    // 2. 垂直线
    () => new Konva.Line({
      points: [patternSize / 2, 0, patternSize / 2, patternSize],
      stroke: 'black',
      strokeWidth: 1,
    }),
    // 3. 左斜线
    () => new Konva.Line({
      points: [0, 0, patternSize, patternSize],
      stroke: 'black',
      strokeWidth: 1,
    }),
    // 4. 右斜线
    () => new Konva.Line({
      points: [patternSize, 0, 0, patternSize],
      stroke: 'black',
      strokeWidth: 1,
    }),
    // 5. 点
    () => new Konva.Circle({
      x: patternSize / 2,
      y: patternSize / 2,
      radius: 1,
      fill: 'black',
    }),
    // 6. 圆
    () => new Konva.Circle({
      x: patternSize / 2,
      y: patternSize / 2,
      radius: patternSize / 4,
      stroke: 'black',
      strokeWidth: 1,
    }),
    // 7. 正方形
    () => new Konva.Rect({
      x: patternSize / 4,
      y: patternSize / 4,
      width: patternSize / 2,
      height: patternSize / 2,
      stroke: 'black',
      strokeWidth: 1,
    }),
    // 8. 三角形
    () => new Konva.Line({
      points: [
        patternSize / 2, patternSize / 4,
        patternSize * 3 / 4, patternSize * 3 / 4,
        patternSize / 4, patternSize * 3 / 4
      ],
      closed: true,
      stroke: 'black',
      strokeWidth: 1,
    }),
  ];

  // 选择2-3种基本图案进行组合
  const patternCount = Math.floor(Math.random() * 2) + 2; // 2 或 3
  const selectedPatterns = [];
  for (let i = 0; i < patternCount; i++) {
    let patternIndex;
    do {
      patternIndex = (index + i) % patterns.length;
    } while (selectedPatterns.includes(patternIndex));
    selectedPatterns.push(patternIndex);
  }

  selectedPatterns.forEach((patternIndex) => {
    group.add(patterns[patternIndex]());
  });

  return group;
};

export const analyzeStratums = (boreAndDescriptionList) => {
  stratumPatterns.clear();
  let patternIndex = 0;
  boreAndDescriptionList.forEach((borehole) => {
    borehole.stratumDescriptionList.forEach((stratum) => {
      if (!stratumPatterns.has(stratum.stratumName)) {
        stratumPatterns.set(stratum.stratumName, createFillPattern(patternIndex));
        patternIndex++;
      }
    });
  });
};

export const drawLegend = (stage) => {
  console.log("开始绘制图例");
  const legendLayer = new Konva.Layer();
  const legendItemWidth = 100;
  const legendItemHeight = 30;
  const legendPadding = 5;

  let itemX = legendPadding;
  let itemY = legendPadding;
  let maxY = 0;

  stratumPatterns.forEach((pattern, stratumName) => {
    console.log("绘制图例项：", stratumName);
    const itemGroup = new Konva.Group({
      x: itemX,
      y: itemY,
    });

    const itemRect = new Konva.Rect({
      width: 20,
      height: 20,
      stroke: 'black',
      strokeWidth: 1,
    });
    itemGroup.add(itemRect);

    const patternClone = pattern.clone({
      scaleX: 20 / pattern.width(),
      scaleY: 20 / pattern.height(),
    });
    itemGroup.add(patternClone);

    // 绘制地层名称
    const itemText = new Konva.Text({
      x: 25,
      y: 5,
      text: stratumName,
      fontSize: 12,
      fill: 'black',
    });
    itemGroup.add(itemText);

    legendLayer.add(itemGroup);

    itemX += legendItemWidth;
    
    // 如果超出画布宽度，换行
    if (itemX + legendItemWidth > stage.width()) {
      itemX = legendPadding;
      itemY += legendItemHeight;
    }

    maxY = Math.max(maxY, itemY + legendItemHeight);
  });

  stage.add(legendLayer);
  legendLayer.batchDraw();
  console.log("图例已绘制完成");
  
  return maxY; // 返回图例的总高度，用于调整主画布的其他元素
};

export const fillStratumRect = (layer, stratumName, x, y, width, height) => {
  const pattern = stratumPatterns.get(stratumName);
  if (!pattern) {
    console.error("未找到地层填充模式：", stratumName);
    return;
  }

  const patternGroup = new Konva.Group({
    x: x,
    y: y,
    width: width,
    height: height,
    clipFunc: (ctx) => {
      ctx.rect(0, 0, width, height);
    },
  });

  const patternWidth = pattern.width();
  const patternHeight = pattern.height();
  const repeatX = Math.ceil(width / patternWidth);
  const repeatY = Math.ceil(height / patternHeight);

  for (let i = 0; i < repeatX; i++) {
    for (let j = 0; j < repeatY; j++) {
      const patternClone = pattern.clone({
        x: i * patternWidth,
        y: j * patternHeight,
      });
      patternGroup.add(patternClone);
    }
  }

  layer.add(patternGroup);
};
