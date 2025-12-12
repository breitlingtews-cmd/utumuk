class Konva2DXF {
  constructor(stage) {
    this.stage = stage;
    this.dxfData = [];
    this.stageHeight = stage.height();
  }

  // 转换整个Stage
  convertStage() {
    const layers = this.stage.getLayers();
    layers.forEach(layer => this.convertLayer(layer));
  }

  // 转换Layer
  convertLayer(layer) {
    const children = layer.getChildren();
    children.forEach((child) =>{
      console.log(child);
      this.convertObject(child)
    } );
  }

  // 将Konva对象转换为DXF实体
  convertObject(konvaObject) {
    switch(konvaObject.getClassName()) {
      case 'Line':
        this.convertLine(konvaObject);
        break;
      case 'Circle':
        this.convertCircle(konvaObject);
        break;
      case 'Text':
        this.convertText(konvaObject);
        break;
      case 'Rect':
        this.convertRect(konvaObject);
        break;
      case 'Polygon':
        this.convertPolygon(konvaObject);
        break;
      case 'Ellipse':
        this.convertEllipse(konvaObject);
        break;
      // 可以继续添加更多类型...
    }
  }

  // 转换坐标
  convertCoordinates(x, y) {
    return [x, this.stageHeight - y];
  }

  // 转换线条
  convertLine(lineObject) {
    const points = lineObject.points();
    const [startX, startY] = this.convertCoordinates(points[0], points[1]);
    const [endX, endY] = this.convertCoordinates(points[2], points[3]);
    
    this.dxfData.push('0');
    this.dxfData.push('LINE');
    this.dxfData.push('10');
    this.dxfData.push(startX.toFixed(3));
    this.dxfData.push('20');
    this.dxfData.push(startY.toFixed(3));
    this.dxfData.push('11');
    this.dxfData.push(endX.toFixed(3));
    this.dxfData.push('21');
    this.dxfData.push(endY.toFixed(3));
  }

  // 转换圆
  convertCircle(circleObject) {
    const [centerX, centerY] = this.convertCoordinates(
      circleObject.x(),
      circleObject.y()
    );
    const radius = circleObject.radius();

    this.dxfData.push('0');
    this.dxfData.push('CIRCLE');
    this.dxfData.push('10');
    this.dxfData.push(centerX.toFixed(3));
    this.dxfData.push('20');
    this.dxfData.push(centerY.toFixed(3));
    this.dxfData.push('40');
    this.dxfData.push(radius.toFixed(3));
  }

  // 转换文本
  convertText(textObject) {
    const [x, y] = this.convertCoordinates(textObject.x(), textObject.y());
    
    this.dxfData.push('0');
    this.dxfData.push('TEXT');
    this.dxfData.push('10');
    this.dxfData.push(x.toFixed(3));
    this.dxfData.push('20');
    this.dxfData.push(y.toFixed(3));
    this.dxfData.push('40');
    this.dxfData.push(textObject.fontSize().toFixed(3));
    this.dxfData.push('1');
    this.dxfData.push(this.encodeToUnicode(textObject.text()));
    // 添加以下行来指定文本使用Unicode编码
    this.dxfData.push('71');
    this.dxfData.push('1');
  }

  // 添加新方法：将文本转换为Unicode编码
  encodeToUnicode(text) {
    let result = '';
    for (let i = 0; i < text.length; i++) {
      const charCode = text.charCodeAt(i);
      if (charCode > 127) {
        result += '\\U+' + charCode.toString(16).toUpperCase().padStart(4, '0');
      } else {
        result += text.charAt(i);
      }
    }
    return result;
  }

  // 转换矩形
  convertRect(rectObject) {
    const [x, y] = this.convertCoordinates(rectObject.x(), rectObject.y());
    const width = rectObject.width();
    const height = rectObject.height();

    this.dxfData.push('0');
    this.dxfData.push('POLYLINE');
    this.dxfData.push('70');
    this.dxfData.push('1');  // 闭合多边形

    // 添加四个顶点
    this.addVertex(x, y);
    this.addVertex(x + width, y);
    this.addVertex(x + width, y - height);
    this.addVertex(x, y - height);

    this.dxfData.push('0');
    this.dxfData.push('SEQEND');

    // 处理填充
    this.convertFill(rectObject);
  }

  // 新增方法：处理填充
  convertFill(object) {
    const fillColor = object.fill();
    if (fillColor) {
      const colorIndex = this.getColorIndex(fillColor);
      
      this.dxfData.push('0');
      this.dxfData.push('HATCH');
      this.dxfData.push('8');
      this.dxfData.push('0');  // 图层名
      this.dxfData.push('62');
      this.dxfData.push(colorIndex.toString());  // 颜色索引
      this.dxfData.push('70');
      this.dxfData.push('1');  // 实体填充
      // ... 添加更多 HATCH 实体的属性 ...
    }
  }

  // 新增方法：颜色反转
  getColorIndex(color) {
    // 实现一个简单的颜色到 AutoCAD 颜色索引的映射
    // 这里只是一个示例，您可能需要根据实际需求进行调整
    const colorMap = {
      '#FF0000': 1,  // 红色
      '#FFFF00': 2,  // 黄色
      '#00FF00': 3,  // 绿色
      '#00FFFF': 4,  // 青色
      '#0000FF': 5,  // 蓝色
      '#FF00FF': 6,  // 洋红
      // ... 添加更多颜色映射 ...
    };
    return colorMap[color.toUpperCase()] || 7;  // 默认为白色（7）
  }

  // 转换多边形
  convertPolygon(polygonObject) {
    const points = polygonObject.points();

    this.dxfData.push('0');
    this.dxfData.push('POLYLINE');
    this.dxfData.push('70');
    this.dxfData.push('1');  // 闭合多边形

    let minX = Infinity, minY = Infinity, maxX = -Infinity, maxY = -Infinity;

    for (let i = 0; i < points.length; i += 2) {
      const [x, y] = this.convertCoordinates(points[i], points[i + 1]);
      this.addVertex(x, y);

      minX = Math.min(minX, x);
      minY = Math.min(minY, y);
      maxX = Math.max(maxX, x);
      maxY = Math.max(maxY, y);
    }

    this.dxfData.push('0');
    this.dxfData.push('SEQEND');

    // 处理填充图片
    const width = maxX - minX;
    const height = maxY - minY;
    this.convertFillPatternImage(polygonObject, minX, minY, width, height);
  }

  // 处理填充图片
  convertFillPatternImage(object, x, y, width, height) {
    const fillPatternImage = object.fillPatternImage();
    if (fillPatternImage && fillPatternImage instanceof HTMLCanvasElement) {
      this.addImageHatch(x, y, width, height, fillPatternImage);
    }
  }

  // 添加图片填充
  addImageHatch(x, y, width, height, canvas) {
    console.log("canvas", canvas, width, height, x, y);
    const ctx = canvas.getContext('2d');
    const imageData = ctx.getImageData(0, 0, canvas.width, canvas.height);

    this.dxfData.push('0');
    this.dxfData.push('HATCH');
    this.dxfData.push('8');
    this.dxfData.push('0');  // 图层名
    this.dxfData.push('62');
    this.dxfData.push('1');  // 颜色
    this.dxfData.push('70');
    this.dxfData.push('1');  // 实体填充

    // 添加边界
    this.dxfData.push('91');
    this.dxfData.push('1');  // 边界路径数量
    this.dxfData.push('92');
    this.dxfData.push('2');  // 边界类型（多边形）
    this.dxfData.push('72');
    this.dxfData.push('0');  // 无岛屿检测
    this.dxfData.push('73');
    this.dxfData.push('1');  // 封闭路径
    this.dxfData.push('93');
    this.dxfData.push('4');  // 顶点数量

    // 添加边界顶点
    this.addHatchVertex(x, y);
    this.addHatchVertex(x + width, y);
    this.addHatchVertex(x + width, y - height);
    this.addHatchVertex(x, y - height);

    // 添加填充点
    this.dxfData.push('75');
    this.dxfData.push('1');  // 填充样式（用户定义）
    this.dxfData.push('76');
    this.dxfData.push('1');  // 填充图案类型（自定义）

    const step = Math.max(1, Math.floor(Math.min(width, height) / 10));  // 动态调整步长
    let pointCount = 0;

    for (let pixelY = 0; pixelY < canvas.height; pixelY += step) {
      for (let pixelX = 0; pixelX < canvas.width; pixelX += step) {
        const i = (pixelY * canvas.width + pixelX) * 4;
        if (imageData.data[i + 3] > 128) {  // 只处理不透明的像素
          const dxfX = x + (pixelX / canvas.width) * width;
          const dxfY = y - (pixelY / canvas.height) * height;
          this.dxfData.push('10');
          this.dxfData.push(dxfX.toFixed(3));
          this.dxfData.push('20');
          this.dxfData.push(dxfY.toFixed(3));
          pointCount++;
        }
      }
    }

    // 更新点的数量
    this.dxfData.push('98');
    this.dxfData.push(pointCount.toString());
  }

  // 添加填充顶点
  addHatchVertex(x, y) {
    this.dxfData.push('10');
    this.dxfData.push(x.toFixed(3));
    this.dxfData.push('20');
    this.dxfData.push(y.toFixed(3));
  }

  // 辅助方法：添加顶点
  addVertex(x, y) {
    this.dxfData.push('0');
    this.dxfData.push('VERTEX');
    this.dxfData.push('10');
    this.dxfData.push(x.toFixed(3));
    this.dxfData.push('20');
    this.dxfData.push(y.toFixed(3));
  }

  // 生成DXF文件内容
  generateDXF() {
    const header = [
      '0',
      'SECTION',
      '2',
      'HEADER',
      '0',
      'ENDSEC',
      '0',
      'SECTION',
      '2',
      'ENTITIES'
    ];

    const footer = [
      '0',
      'ENDSEC',
      '0',
      'EOF'
    ];

    return [...header, ...this.dxfData, ...footer].join('\n');
  }

  // 导出DXF文件
  exportDXF(filename) {
    this.convertStage();
    const dxfContent = this.generateDXF();
    const blob = new Blob([dxfContent], { type: 'application/dxf' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = filename || 'export.dxf';
    link.click();
  }

  // 添加新方法来处理图例
  convertLegend(legendGroup) {
    legendGroup.getChildren().forEach(child => {
      if (child instanceof Konva.Group) {
        this.convertLegendItem(child);
      }
    });
  }

  convertLegendItem(legendItem) {
    const rect = legendItem.findOne('Rect');
    const text = legendItem.findOne('Text');

    if (rect) {
      this.convertRect(rect);
    }

    if (text) {
      this.convertText(text);
    }
  }
}

export default Konva2DXF;
