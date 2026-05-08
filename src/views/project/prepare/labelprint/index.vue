<template>
  <div class="base-container-out">
    <div class="base-container-in">
      <div class="label-meue">
        <h3>标签打印</h3>
        <el-divider></el-divider>
        <el-menu
          class="label-meue-item"
          :default-active="templateNum"
          @select="handleSelect"
        >
          <el-menu-item :index="1">
            <div>土样标签</div>
          </el-menu-item>

          <el-menu-item :index="2">
            <div>水样标签</div>
          </el-menu-item>

          <el-menu-item :index="3">
            <div>地层标签</div>
          </el-menu-item>

          <el-menu-item :index="4">
            <div>钻机标签</div>
          </el-menu-item>
        </el-menu>
      </div>

      <div class="label-content">
        <div class="label-content-handle">
        <div class="print-all">
          <!-- 土样标签和水样标签的码类型选择 -->
          <span v-show="templateNum === 1 || templateNum === 2" style="margin-right: 10px;">码类型 </span>
          <el-radio-group v-show="templateNum === 1 || templateNum === 2" v-model="codeType" style="margin-right: 20px;">
            <el-radio :label="'QR'">二维码</el-radio>
            <el-radio :label="'BARCODE'">条形码</el-radio>
          </el-radio-group>
          
          <span style="">打印总张数 </span>
          <el-input-number v-model="pageNum" :min="1"></el-input-number>

          <el-button class="download-button" @click="download1" type="primary">下载</el-button>
        </div>
        <div class="print-all" v-show="templateNum===1||templateNum===2">
          <span style="">打印特定页码 </span>
          <el-input-number placeholder="开始页" v-model="pageStartNum" :min="1" :max="pageEndNum"></el-input-number>
          <el-input-number  placeholder="结束页" v-model="pageEndNum" :min="pageStartNum"></el-input-number>
          
          <el-button class="download-button" @click="download2" type="primary">下载</el-button>
        </div>
          <div v-show="templateNum===1||templateNum===2" class="print-bt">特点页码生成的编号区间: <span class="print-ft" >{{ sampleCodeStart }} </span > 至 <span class="print-ft" > {{ sampleCodeEnd }}</span></div>




        </div>
        <div class="label-content-show">
          <el-card v-if="templateNum == 1" class="box-card-main">
            <div class="main-item-left-top" :style="{ backgroundImage: backgroundImage }">
              <div class="projectName-rock">{{ rockProjectNameLine1 }}</div>
              <div class="projectName-rock-sub">{{ rockProjectNameLine2 }}</div>

              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-right-top"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="projectName-rock">{{ rockProjectNameLine1 }}</div>
              <div class="projectName-rock-sub">{{ rockProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-inner-left"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="projectName-rock">{{ rockProjectNameLine1 }}</div>
              <div class="projectName-rock-sub">{{ rockProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-inner-right"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="projectName-rock">{{ rockProjectNameLine1 }}</div>
              <div class="projectName-rock-sub">{{ rockProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-inner-left"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="projectName-rock">{{ rockProjectNameLine1 }}</div>
              <div class="projectName-rock-sub">{{ rockProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-inner-right"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="projectName-rock">{{ rockProjectNameLine1 }}</div>
              <div class="projectName-rock-sub">{{ rockProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-left-bottom"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="projectName-rock">{{ rockProjectNameLine1 }}</div>
              <div class="projectName-rock-sub">{{ rockProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-right-bottom"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="projectName-rock">{{ rockProjectNameLine1 }}</div>
              <div class="projectName-rock-sub">{{ rockProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
          </el-card>
          <el-card v-if="templateNum == 2" class="box-card-main">
            <div class="main-item-left-top" :style="{ backgroundImage: backgroundImage }">
              <div :class="waterProjectNameClass">{{ waterProjectNameLine1 }}</div>
              <div :class="waterProjectNameSubClass">{{ waterProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-right-top"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div :class="waterProjectNameClass">{{ waterProjectNameLine1 }}</div>
              <div :class="waterProjectNameSubClass">{{ waterProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-inner-left"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div :class="waterProjectNameClass">{{ waterProjectNameLine1 }}</div>
              <div :class="waterProjectNameSubClass">{{ waterProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-inner-right"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div :class="waterProjectNameClass">{{ waterProjectNameLine1 }}</div>
              <div :class="waterProjectNameSubClass">{{ waterProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-inner-left"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div :class="waterProjectNameClass">{{ waterProjectNameLine1 }}</div>
              <div :class="waterProjectNameSubClass">{{ waterProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-inner-right"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div :class="waterProjectNameClass">{{ waterProjectNameLine1 }}</div>
              <div :class="waterProjectNameSubClass">{{ waterProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-left-bottom"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div :class="waterProjectNameClass">{{ waterProjectNameLine1 }}</div>
              <div :class="waterProjectNameSubClass">{{ waterProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
            <div
              class="main-item-right-bottom"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div :class="waterProjectNameClass">{{ waterProjectNameLine1 }}</div>
              <div :class="waterProjectNameSubClass">{{ waterProjectNameLine2 }}</div>
              <div class="randomCode">{{ randomCode }}</div>
            </div>
          </el-card>

          <el-card v-if="templateNum == 3" class="box-card-main">
            <div class="main-item-left-top" :style="{ backgroundImage: backgroundImage }">
              <div class="companyName-stratum">{{ companyName }}</div>
            </div>
            <div
              class="main-item-right-top"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="companyName-stratum">{{ companyName }}</div>
            </div>
            <div
              class="main-item-inner-left"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="companyName-stratum">{{ companyName }}</div>
            </div>
            <div
              class="main-item-inner-right"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="companyName-stratum">{{ companyName }}</div>
            </div>
            <div
              class="main-item-inner-left"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="companyName-stratum">{{ companyName }}</div>
            </div>
            <div
              class="main-item-inner-right"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="companyName-stratum">{{ companyName }}</div>
            </div>
            <div
              class="main-item-left-bottom"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="companyName-stratum">{{ companyName }}</div>
            </div>
            <div
              class="main-item-right-bottom"
              :style="{ backgroundImage: backgroundImage }"
            >
              <div class="companyName-stratum">{{ companyName }}</div>
            </div>
          </el-card>

          <el-card v-if="templateNum == 4" class="box-card-main">
            <div class="main-item-dirll" :style="{ backgroundImage: backgroundImage }">
              <div class="companyName-dirll">{{ companyName }}</div>
            </div>
            <div class="main-item-dirll" :style="{ backgroundImage: backgroundImage }">
              <div class="companyName-dirll">{{ companyName }}</div>
            </div>
            <div class="main-item-dirll" :style="{ backgroundImage: backgroundImage }">
              <div class="companyName-dirll">{{ companyName }}</div>
            </div>
          </el-card>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref } from "vue";
import useProjectStore from "@/store/modules/project";
//模板编号选择
const templateNum = ref(1);

const randomCode = ref("");
const { proxy } = getCurrentInstance(); // 获取组件实例

const wsUrl = ref(
  `${window.location.protocol === "https:" ? "https:" : "http:"}//${
    window.location.host
  }/profile/template/`
);
// const wsUrl = ref(`http://192.168.1.91/profile/template/`);
// 默认codeType为BARCODE，所以初始使用条形码背景图
const backgroundImage = ref('url("' + wsUrl.value + 'rockOrSoil-barCode.png")');

const projectStore = useProjectStore();

const projectName = computed(() => projectStore.projectInfo.projectName || "");

const splitProjectName = (name, firstLineLength) => {
  if (!name || name.length <= firstLineLength) {
    return { first: name || "", second: "" };
  }
  return {
    first: name.substring(0, firstLineLength),
    second: name.substring(firstLineLength)
  };
};

const rockProjectNameLines = computed(() => {
  if (codeType.value === "BARCODE") {
    return splitProjectName(projectName.value, 15);
  }
  return { first: projectName.value, second: "" };
});

const rockProjectNameLine1 = computed(() => rockProjectNameLines.value.first);
const rockProjectNameLine2 = computed(() => rockProjectNameLines.value.second);

const waterProjectNameLines = computed(() => {
  return splitProjectName(projectName.value, codeType.value === "BARCODE" ? 15 : 10);
});

const waterProjectNameLine1 = computed(() => waterProjectNameLines.value.first);
const waterProjectNameLine2 = computed(() => waterProjectNameLines.value.second);
const waterProjectNameClass = computed(() =>
  codeType.value === "BARCODE"
    ? "projectName-water projectName-water-barcode"
    : "projectName-water"
);
const waterProjectNameSubClass = computed(() =>
  codeType.value === "BARCODE"
    ? "projectName-water-sub projectName-water-barcode-sub"
    : "projectName-water-sub"
);

const projectInfo = computed(() => {
  return projectStore.projectInfo
})

//标签的选择
const handleSelect = (key, keyPath) => {
  if (key == 1) {
    rock();
  } else if (key == 2) {
    water();
  } else if (key == 3) {
    stratum();
  } else if (key == 4) {
    dirll();
  }
};

const rock = () => {
  console.log("rock");
  templateNum.value = 1;
  updateBackgroundImage();
};

const water = () => {
  console.log("water");
  templateNum.value = 2;
  updateBackgroundImage();
};

const stratum = () => {
  console.log("stratum");
  templateNum.value = 3;
  backgroundImage.value = 'url("' + wsUrl.value + 'stratum.png")';
};

const dirll = () => {
  console.log("dirll");
  templateNum.value = 4;
  backgroundImage.value = 'url("' + wsUrl.value + 'dirll.png")';
};

// 根据模板类型和码类型更新背景图片
const updateBackgroundImage = () => {
  if (templateNum.value === 1) {
    // 土样标签
    if (codeType.value === 'BARCODE') {
      backgroundImage.value = 'url("' + wsUrl.value + 'rockOrSoil-barCode.png")';
    } else {
      backgroundImage.value = 'url("' + wsUrl.value + 'rockOrSoil.png")';
    }
  } else if (templateNum.value === 2) {
    // 水样标签
    if (codeType.value === 'BARCODE') {
      backgroundImage.value = 'url("' + wsUrl.value + 'water-barCode.png")';
    } else {
      backgroundImage.value = 'url("' + wsUrl.value + 'water.png")';
    }
  }
};

const pageNum = ref(1);
const pageStartNum = ref(1);
const pageEndNum = ref(1);

const sampleCodeStart = ref("")
const sampleCodeEnd = ref("")

// 码类型：QR(二维码)或BARCODE(条形码)，默认为二维码
const codeType = ref('BARCODE')

// 获取项目代码后4位，不足4位补0，转大写
const getLastFourDigits = (code) => {
  if (!code) return '0000';
  const str = String(code);
  const lastFourDigits = str.length >= 4 ? 
    str.substring(str.length - 4) : 
    str.padStart(4, '0');
  return lastFourDigits.toUpperCase();
}

//标签下载
const download1 = () => {
  const params = {
    templateNum: templateNum.value,
    pageStartNum: 1,
    pageEndNum: pageNum.value,
    belongProjectId: projectStore.id,
  };
  
  // 对土样标签(templateNum === 1)和水样标签(templateNum === 2)添加码类型参数
  if (templateNum.value === 1 || templateNum.value === 2) {
    params.codeType = codeType.value;
  }
  
  proxy.download(
    "/project/label/download",
    params,
    `标签_${new Date().getTime()}.pdf`
  );
};

//标签下载
const download2 = () => {
  const params = {
    templateNum: templateNum.value,
    pageStartNum: pageStartNum.value,
    pageEndNum: pageEndNum.value,
    belongProjectId: projectStore.id,
  };
  
  // 对土样标签(templateNum === 1)和水样标签(templateNum === 2)添加码类型参数
  if (templateNum.value === 1 || templateNum.value === 2) {
    params.codeType = codeType.value;
  }
  
  proxy.download(
      "/project/label/download",
      params,
      `标签_${new Date().getTime()}.pdf`
  );
};

onMounted(()=>{
  console.log('当前项目信息',projectInfo.value)
})

watchEffect(() => {
  // 获取处理后的项目代码后4位
  const processedProjectCode = getLastFourDigits(projectInfo.value.id);
  
  //土样和岩样
  if(templateNum.value === 1){
    sampleCodeStart.value = processedProjectCode + '-' + ((pageStartNum.value-1)*8+1)
    sampleCodeEnd.value = processedProjectCode + '-' + ((pageEndNum.value-1)*8+8)

  } else if(templateNum.value === 2){
    //水样
    sampleCodeStart.value = processedProjectCode + '-S-' + ((pageStartNum.value-1)*8+1)
    sampleCodeEnd.value = processedProjectCode + '-S-' + ((pageEndNum.value-1)*8+8)

  }
})

// 监听码类型变化，更新背景图片
watch(codeType, () => {
  // 只有在土样标签和水样标签时才根据码类型更新背景图
  if (templateNum.value === 1 || templateNum.value === 2) {
    updateBackgroundImage();
  }
});

</script>

<style lang="scss" scoped>
.base-container-in {
  flex-direction: row;
  padding: 20px;

  .label-meue {
    height: 100%;
    width: 120px;
    font-weight: 600;

    .label-meue-item {
      height: calc(100% - 80px);
    }
  }

  .label-content {
    flex: 1;
    flex-direction: column;
    display: flex;

    .label-content-handle {
      text-align: center;
      font-size: 18px;
      font-weight: bold;
      color: #353535;
      line-height: 16px;
      vertical-align: middle;
      .print-all{
        margin-top: 2px;

      }
      .print-bt{
        font-size: 11px;
        margin-top: 5px;
        .print-ft{
          font-size: 12px;
          color: var(--el-color-primary);

        }
      }
    }

    .label-content-show {
      flex: 1;
      overflow-y: auto;
      margin-top: 20px;
      margin-left: 20px;
      .box-card-main {
        width: 794px;
        height: 1123px;
        margin: 0px auto;
      }

      .main-item-left-top,
      .main-item-right-top,
      .main-item-inner-left,
      .main-item-inner-right,
      .main-item-left-bottom,
      .main-item-right-bottom {
        width: 340px;
        height: 240px;
        background-size: cover;
        position: relative;
        /* background-image: url("http://192.168.31.25/images/water.png"); */
      }

      .main-item-left-bottom,
      .main-item-inner-left,
      .main-item-left-top {
        margin-left: 24px;
        float: left;
      }

      .main-item-right-bottom,
      .main-item-inner-right,
      .main-item-right-top {
        margin-right: 48px;
        float: right;
      }

      .main-item-right-top,
      .main-item-left-top {
        margin-top: 50px;
      }

      .companyName {
        width: 220px;
        margin-left: 5px;
        margin-right: 20px;
        margin-top: 12px;
        font-size: 18px;
        text-align: center;
      }

      .projectName-rock {
        width: 210px;
        line-height: 14px;
        position: absolute;
        left: 94px;
        top: 39px;
        margin: 0;
        font-size: 12px;
        text-align: left;
        white-space: nowrap;
        overflow: hidden;
      }

      .projectName-rock-sub {
        width: 286px;
        line-height: 14px;
        position: absolute;
        left: 22px;
        top: 64px;
        margin: 0;
        font-size: 12px;
        text-align: left;
        white-space: nowrap;
        overflow: hidden;
      }

      .projectName-water {
        width: 145px;
        line-height: 14px;
        position: absolute;
        left: 94px;
        top: 73px;
        margin: 0;
        font-size: 12px;
        text-align: left;
        white-space: nowrap;
        overflow: hidden;
      }

      .projectName-water-sub {
        width: 300px;
        line-height: 14px;
        position: absolute;
        left: 12px;
        top: 96px;
        margin: 0;
        font-size: 12px;
        text-align: left;
        white-space: nowrap;
        overflow: hidden;
      }

      .projectName-water-barcode {
        width: 220px;
        left: 86px;
        top: 40px;
      }

      .projectName-water-barcode-sub {
        width: 305px;
        left: 12px;
        top: 68px;
      }

      .companyName-stratum {
        width: 220px;
        margin-left: 64px;
        margin-right: 20px;
        margin-top: 40px;
        font-size: 18px;
        text-align: center;
      }

      .randomCode {
        width: 100px;
        font-size: 10px;
        margin-left: 235px;
        margin-right: 20px;
        margin-top: 50px;
        text-align: center;
      }

      .main-item-dirll {
        width: 794px;
        height: 371px;
        background-size: cover;
      }

      .companyName-dirll {
        font-size: 30px;
        color: #2169ae;
        padding-top: 315px;
        font-weight: bold;
        letter-spacing: 6px;
        text-align: center;
      }

      .companyNameIsNull {
        width: 100%;
        height: 30px;
      }
    }

    .download-button {
      margin-left: 20px;
    }
  }
}
</style>
