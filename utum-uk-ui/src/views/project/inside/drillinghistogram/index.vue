<template>
  <!--  <div class="container">-->
  <!--    <div class="content-container">-->
  <div class="base-container-out">
    <div class="base-container-in">
      <el-dialog v-model="dialogVisibleForPdf" width="80%">
        <iframe :src="pdfUrl" frameborder="0" style="width: 100%; height: 70vh"></iframe>
        <span slot="footer" class="dialog-footer">
          <el-button @click="dialogVisibleForPdf = false">关闭</el-button>
        </span>
      </el-dialog>
      <div class="content-title">
        钻孔柱状图
      </div>
      <div class="content-rig">
        <div class="content-left">
          <div class="left-title">
            <span>模板列表</span>
          </div>
          <div class="left-content">
            <el-collapse accordion @change="setTemplate" v-model="choseTemplate">
              <div v-for="(item, index) in templateList" :key="index">
                <el-collapse-item :title="item.templateName" :name="item.type">
                  <div class="el-collapse-item-left">
                    <div class="el-collapse-item-div">
                      模板编号：<span class="info-inner">{{ item.templateCode }}</span>
                    </div>
                    <div class="el-collapse-item-div">
                      模板类型：<span class="info-inner">{{ item.templateType }}</span>
                    </div>
                    <div class="el-collapse-item-div">
                      模板名称：<span class="info-inner">{{ item.templateName }}</span>
                    </div>
                  </div>
                </el-collapse-item>
              </div>
            </el-collapse>
          </div>
        </div>
        <div class="content-right">
          <div class="right-top">
            <div class="left-search">
              <span style="width: 100px;">钻孔编号</span>

              <el-input placeholder="请输入编号筛选" @input="codeSeach" v-model="codeFilter" clearable>
              </el-input>
              <div class="drill-all-select">
                <el-checkbox v-model="allDrillHole" :label="'全选'" size="large" />
              </div>
            </div>

            <div class="right-icon">
              <el-radio-group class="adjustment-container" v-model="adjustment">
                <el-radio :label="false" class="adjustment-container-radio"  >内业</el-radio>
                <el-radio :label="true" class="adjustment-container-radio">外业</el-radio>
              </el-radio-group>

              <el-button class="right-button" @click="isCoordinateReversed=!isCoordinateReversed" type="primary"
              >{{ isCoordinateReversed ? '取消反转' : '坐标反转' }}
              </el-button>
              <el-button :disabled="buttonDisabled" class="right-button" @click="preview" type="primary"
              >预览
              </el-button>
              <el-button :disabled="buttonDisabled" class="right-button" @click="download" type="primary"
              >下载
              </el-button>
            </div>
          </div>

          <div class="right-bore-list">
            <el-empty :image-size="220" class="empty-style" v-show="boreList.length===0"
                      description="此项目暂无已完成钻孔"></el-empty>
            <div class="bore-list" v-show="chooseBoreList.length>0">
              <el-checkbox-group v-model="checkList" @change="checkboxChange">
                <el-checkbox v-for="(item, index) in chooseBoreList" :key="index" :label="item.id">{{
                    item.boreholeCode
                  }}
                </el-checkbox>
              </el-checkbox-group>
            </div>

          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import useProjectStore from "@/store/modules/project.js";

import {ElMessage, ElMessageBox} from "element-plus";
import {getBoreList} from "@/api/project/drillinghistogram.js";
import {exportFile, getExportFileUrl} from "@/utils/request.js";

const {proxy} = getCurrentInstance()
const buttonDisabled = computed(() => checkList.value.length === 0 || !choseTemplate.value)
const projectId = computed(() => useProjectStore().id)
const boreList = ref([])
const chooseBoreList = ref([])
const checkList = ref([])
//全选
const allDrillHole = ref(false)
// 默认打印原始数据
const adjustment = ref(false)
// const projectId = ref(1)

// const choseTemplate = ref('钻孔柱状图')
const choseTemplate = ref('房建柱状图')
const {
  borehole_log_template
} = proxy.useDict("borehole_log_template")

const templateList = ref([])
const activeName = ref('钻孔柱状图')
const templateCode = ref('0')
const codeFilter = ref('')
const dialogVisibleForPdf = ref(false)
const pdfUrl = ref('')
const isCoordinateReversed = ref(false)
onMounted(() => {
  fetchData()

})

watch(()=>allDrillHole.value,(newValue)=>{
  //全选
  if(newValue){
    checkList.value = chooseBoreList.value.map(item=>item.id)
  }else{
    checkList.value = []
  }
})


const parseTemplate = () => {
  console.log('解析模板')
  // 检查 borehole_log_template 是否存在并且是数组
  if (Array.isArray(borehole_log_template.value) && borehole_log_template.value.length > 0) {
    // 遍历数组，并解析每个item的value属性
    borehole_log_template.value.forEach(item => {
      if (item.value) {
        try {
          // 尝试解析value字符串为JSON对象
          const parsedValue = JSON.parse(item.value);
          // 将解析后的对象推入到templateList中
          templateList.value.push(parsedValue);
        } catch (error) {
          console.error('Error parsing JSON:', error);
        }
      }
    });
  }
}

watchEffect(() => {
  if (Array.isArray(borehole_log_template.value)) {
    parseTemplate();
  }
});


const codeSeach = () => {
  chooseBoreList.value = boreList.value.filter(bore => bore.boreholeCode.toLowerCase().includes(codeFilter.value.toLowerCase()));
}

const setTemplate = (val) => {
  console.log(val)
  // templateCode.value = val
}

const fetchData = () => {
  if (!projectId.value) {
    return;
  }
  fetchBoreList()
}

const fetchBoreList = () => {
  getBoreList(projectId.value).then(res => {
    if (res.code === 200) {
      boreList.value = res.rows
      chooseBoreList.value = boreList.value
    }
  })
}

const checkboxChange = () => {
  // buttonDisabled.value = checkList.value.length === 0;

}

const preview = async () => {
  if (checkList.value.length === 0) {
    ElMessage.error('请选择钻孔')
    return
  }
  if (!choseTemplate.value) {
    ElMessage.error('请选择模板')
    return
  }
  try {
    const fileUrl = await getExportFileUrl({
      projectId: projectId.value,
      boreholeIds: checkList.value,
      type: choseTemplate.value,
      adjustment: adjustment.value,
      isCoordinateReversed: isCoordinateReversed.value
    })
    if (fileUrl) {
      console.log('fileUrl', fileUrl)
      dialogVisibleForPdf.value = true;
      pdfUrl.value = fileUrl
    }
  } catch (err) {
    ElMessage.error(err)
  }


}

const download = () => {
  if (checkList.value.length === 0) {
    ElMessage.error('请选择钻孔')
    return
  }
  if (!choseTemplate.value) {
    ElMessage.error('请选择模板')
    return
  }
  // proxy.download("/transfer/export", {
  //   projectId: projectId.value, boreholeIds: checkList.value, type: "钻孔柱状图"
  // }, `钻孔柱状图_${new Date().getTime()}.pdf`);
  exportFile(`钻孔柱状图_${new Date().getTime()}.pdf`, {
    projectId: projectId.value,
    boreholeIds: checkList.value,
    adjustment: adjustment.value,
    type: choseTemplate.value,
    isCoordinateReversed: isCoordinateReversed.value
  })

}

</script>

<style lang="scss" scoped>
.container {
  display: flex;
  width: calc(100% - 20px);
  margin: 10px;
  height: calc(100vh - 84px - 20px);
  border-radius: 20px;
  background: #f5f7fa;
}

.content-container {
  display: flex;
  flex-direction: column;
  width: calc(100% - 30px);
  height: calc(100% - 30px);
  margin: 15px;
  border-radius: 20px;
  background: #fff;
  overflow: auto;
}

.content-rig {
  display: flex;
  width: 100%;
  height: calc(100% - 80px);
}

.content-title {
  padding: 0 25px;
  display: flex;
  width: 100%;
  height: 80px;
  border-bottom: 1px solid #f5f5f5;
  font-size: 20px;
  font-weight: 800;
  color: #353535;
  align-items: center;
}

.content-left {
  display: flex;
  flex-direction: column;
  width: 243px;
  height: 100%;
  padding: 0 10px;
  min-height: 400px;
  border-right: 1px solid #f5f5f5;

  .left-title {
    width: 223px;
    height: 65px;
    display: flex;
    align-items: center;
    gap: 5px;
    border-bottom: 1px solid #f5f5f5;
    font-size: 16px;
    font-weight: 700;
    color: #353535;
  }

  .left-content {
    display: flex;
    flex-direction: column;
    width: 100%;
    height: calc(100% - 65px);
  }
}

.content-right {
  display: flex;
  flex-direction: column;
  width: calc(100% - 243px);
  height: 100%;
  min-height: 400px;
  position: relative;
  //background-color: black;
}

.right-bore-list {
  display: flex;
  width: 100%;
  height: calc(100%);
  margin-bottom: 20px;
  overflow: auto;
}

.empty-style {
  width: 100%;
  height: 100%;
}

.bore-list {
  display: flex;
  width: 100%;
  height: 100%;
  padding: 0 20px;
}

.right-top {
  display: flex;
  //height: 96px;
  align-items: center;
  justify-content: space-between;
}

.left-search {
  display: flex;
  align-self: flex-start; /* 将图标推向容器的右侧 */
  align-items: center;
  //height: 46px;
  //margin-left: 25px;
  //margin-top: 20px;
  //margin-bottom: 10px;
  padding: 20px;
}
.drill-all-select{
  margin-left: 10px;
}

.right-icon {
  display: flex;
  align-self: flex-start; /* 将图标推向容器的右侧 */
  align-items: center;
  //height: 46px;
  //margin-right: 25px;
  //margin-top: 20px;
  //margin-bottom: 10px;
  padding: 20px;
}

.adjustment-container{
  margin-right: 15px;
}
.adjustment-container-radio{
  margin-right: 16px;
}

.icon-div {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  text-align: center;

  width: 84px;
  height: 46px;
  font-size: 8px;
  font-weight: 500;
  color: #353535;
  line-height: 9px;
  -webkit-background-clip: text;
}

.icon-div i {
  height: 30px;
}

.info-inner {
  font-size: 10px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #fd6c40;
  line-height: 12px;
  -webkit-background-clip: text;
}

.el-collapse-item-left {
  float: left;
  width: 180px;
  height: 70px;
}

.el-collapse-item-div {
  margin-top: 7px;
  font-size: 10px;
  font-weight: 500;
  color: #353535;
  line-height: 12px;
  -webkit-background-clip: text;
}

.left-content ::v-deep .el-collapse-item__arrow.is-active {
  transform: rotate(0deg);
  background: url(../../../../assets/images/icon/down-orange-12.png) center no-repeat;
}

.left-content ::v-deep .el-collapse-item__arrow.is-active:before {
  content: "\8d3a";
  font-size: 12px;
  visibility: hidden;
}

.left-content ::v-deep .el-collapse-item__arrow:not(.is-active) {
  transform: rotate(270deg);
}

.left-content ::v-deep .el-collapse-item__header {
  border: none;
}

.el-collapse {
  border: none;
}

.el-collapse-item ::v-deep .el-collapse-item__wrap {
  border: none;
}

.el-collapse-item {
  margin-top: 10px;
  background: white;
  padding-left: 11px;
}

.el-collapse-item ::v-deep .el-collapse-item__header {
  font-size: 10px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  line-height: 12px;
  -webkit-background-clip: text;
}

</style>
