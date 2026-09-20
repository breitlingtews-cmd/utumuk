<template>
  <!--  <div class="container">
      <div class="content-container">-->
  <div class="base-container-out">
    <div class="base-container-in">
      <el-dialog
          title="钻孔数据详情导出"
          width="500px"
          top="20vh"
          v-model="dialogFormVisible"
      >
        <el-form>
          <el-form-item label="钻孔编号">
            <el-select v-model="boreId" filterable placeholder="请选择钻孔编号" @change="handleSelectChange">
              <el-option
                  v-for="item in boreCodeOptions"
                  :key="item.id"
                  :label="item.boreholeCode"
                  :value="item.id"
              >
              </el-option>
            </el-select>
          </el-form-item>
        </el-form>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisible = false">取 消</el-button>
          <el-button type="primary" @click="downExportZkData">确 定</el-button>
        </div>
      </el-dialog>
      <div class="content-title">
        打印导出
      </div>
      <div class="content-rig">
        <div class="content-left">
          <div class="left-title">
            <span>导出方式</span>
          </div>
          <div class="rig-group-list">
            <el-menu
                class="my-el-menu"
                @select="handleSelect"
                :default-active="activeIndex"
            >
              <el-menu-item
                  class="el-menu-item-style"
                  index="1"
              >
                <div>导出EXCEL</div>
              </el-menu-item>
              <el-menu-item
                  class="el-menu-item-style"
                  index="2"
              >
                <div>自定义导出</div>
              </el-menu-item>
            </el-menu>
          </div>
        </div>
        <div class="content-right">
          <div class="export-excel" v-if="activeIndex==='1'">
            <div class="data-export-download-item" @click="dialogFormVisible=true">
              <div class="bore-data"></div>
              <h2>钻孔数据表</h2>
            </div>
            <div class="data-export-download-item" @click="exportZkMeasure">
              <div class="bore-measure"></div>

              <h2>钻孔测量表</h2>
            </div>
            <div class="data-export-download-item" @click="exportBoreDesign">
              <div class="bore-design"></div>
              <h2>钻孔设计表</h2>
            </div>
            <div
                class="data-export-download-item"
                @click="exportZkStandardStratum"
            >
              <div class="stratum"></div>

              <h2>标准层配置表</h2>
            </div>
          </div>
          <div class="export-pdf" v-if="activeIndex==='2'">

            <div class="right-top">
              <div class="left-search">
                <el-select
                    class="type-select"
                    popper-class="select-popper"
                    v-model="boreId"
                    filterable
                    multiple
                    collapse-tags
                    placeholder="请选择钻孔编号"
                >
                  <el-option
                      v-for="item in boreCodeOptions"
                      :key="item.id"
                      :label="item.boreholeCode"
                      :value="item.id"
                  >
                  </el-option>
                </el-select>

                <el-select
                    class="type-select"
                    popper-class="select-popper"
                    v-model="exportType"
                    placeholder="请选择导出方式"
                >
                  <el-option
                      v-for="(item,index) in exportTypeOptions"
                      :key="index"
                      :label="item.label"
                      :value="item.value"
                  >
                  </el-option>
                </el-select>
                <el-checkbox v-model="allDrillHole" :label="'全选'" size="large" />
              </div>
              <div class="right-icon">
                <div class="adjustment-container"></div>
                <el-checkbox-group v-model="adjustments">
                  <el-checkbox :label="false" class="adjustment-container-checkbox"  >内业</el-checkbox>
                  <el-checkbox :label="true" class="adjustment-container-checkbox"  >外业</el-checkbox>
                </el-checkbox-group>
                <el-button
                    @click="exportDrillFile"
                    :disabled="buttonDisabled"
                    type="primary"

                >导出选中
                </el-button>
              </div>
            </div>

            <div class="right-bottom">
              <el-checkbox-group
                  class="data-export-download-pdf-checkbox"
                  v-model="checkList"
              >
                <div class="data-export-download-item">
                  <el-checkbox label="1" value="1">
                    <div class="bore-data"></div>
                    <h2>岩土工程地质钻探编录</h2></el-checkbox>
                </div>

                <div class="data-export-download-item">
                  <el-checkbox label="2" value="2">

                    <div class="bore-design"></div>
                    <h2>岩土工程钻探现场记录</h2></el-checkbox>
                </div>

<!--                <div class="data-export-download-item">-->
<!--                  <el-checkbox label="3" value="3">-->
<!--                    <div class="adjust-bore-data"></div>-->
<!--                    <h2>调整后岩土工程地质钻探编录</h2></el-checkbox>-->
<!--                </div>-->

              </el-checkbox-group>
            </div>

          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {getBoreList} from "@/api/project/drillinghistogram.js";
import {ElMessage} from "element-plus";
import useUserStore from "@/store/modules/user";
import useProjectStore from "@/store/modules/project.js";
import {exportFile} from "@/utils/request.js";
import {ref} from "vue";

const {proxy} = getCurrentInstance()

const projectId = computed(() => useProjectStore().id)
// const projectId = ref(1)
const activeIndex = ref('1')
const boreCodeOptions = ref([])
const boreId = ref('')
const dialogFormVisible = ref(false)
const exportType = ref('')
const handleSelect = (index) => {
  activeIndex.value = index
  boreId.value = ''
}
const queryParams = {
  pageNum: 1,
  pageSize: 10000,
  boreStatus: 3,
}
const exportTypeOptions = [{
  label: '导出Pdf',
  value: '岩土工程钻探Pdf'
}, {
  label: '导出Excel',
  value: '岩土工程钻探Excel'
}]
const checkList = ref([])
const selectBore = ref()
const buttonDisabled = computed(() => {
  return (checkList.value.length === 0 || boreId.value === '' || exportType.value === '')
})
const allDrillHole = ref(false)
// 默认导出内业
const adjustments = ref([false])

onMounted(() => {
  fetchData()
})


watch(()=>allDrillHole.value,(newValue)=>{
  //全选
  if(newValue){
   boreId.value =  boreCodeOptions.value.map(item=>item.id)
  }else{
    boreId.value = []
  }
})

const fetchData = () => {
  if (!projectId.value) {
    return;
  }
  fetchBoreList()
}

const fetchBoreList = () => {
  getBoreList(projectId.value).then(res => {
    if (res.code === 200) {
      boreCodeOptions.value = res.rows
    }
  })
}

// 导出钻孔数据
function downExportZkData() {
  if (!boreId.value) {
    ElMessage.warning('请选择钻孔编号')
    return
  }
  dialogFormVisible.value = false
  proxy.download("borehole-design/export/allBoreData", {
    ...queryParams,
    id: boreId.value
  }, `${selectBore.value.boreholeCode}_${new Date().getTime()}.xlsx`);
}

// 导出钻孔测量表
function exportZkMeasure() {
  proxy.download("borehole/measure/export", {
    ...queryParams,
    projectId: projectId.value
  }, `钻孔测量表_${new Date().getTime()}.xlsx`);
}

// 导出钻孔设计表
function exportBoreDesign() {
  proxy.download("borehole-design/export", {
    ...queryParams,
    belongProjectId: projectId.value
  }, `钻孔设计表_${new Date().getTime()}.xlsx`);
}

// 导出标准层配置表
function exportZkStandardStratum() {
  proxy.download("stratum/standardstratum/export", {
    ...queryParams,
    belongProjectId: projectId.value
  }, `标准层配置表_${new Date().getTime()}.xlsx`);
}

const exportDrillFile = () => {
  if (checkList.value.length === 0) {
    ElMessage.error('请选择要导出的文件')
    return
  }
  if (!boreId.value) {
    ElMessage.error('请选择钻孔')
    return
  }
  if (!exportType.value) {
    ElMessage.error('请选择导出的文件类型')
    return
  }
  if(adjustments.value.length===0){
    ElMessage.error('请选择是否导出外业或内业数据')
    return
  }

  if (exportType.value === '岩土工程钻探Pdf') {
    for(let i = 0;i<adjustments.value.length;i++){
      let fileName = adjustments.value[i] ? `岩土工程钻探(外业)${new Date().getTime()}.pdf` : `岩土工程钻探(内业)${new Date().getTime()}.pdf`
      exportFile(`${fileName}`, {
        projectId: projectId.value,
        boreholeIds: boreId.value,
        type: exportType.value,
        adjustment: adjustments.value[i],
        userId: useUserStore().id,
        checkList: checkList.value
      })
    }


  } else if (exportType.value === '岩土工程钻探Excel') {
    for(let i = 0;i<adjustments.value.length;i++){
      let fileName = adjustments.value[i] ? `岩土工程钻探(外业)${new Date().getTime()}.xlsx` : `岩土工程钻探(内业)${new Date().getTime()}.xlsx`
      exportFile(`${fileName}`, {
        projectId: projectId.value,
        boreholeIds: boreId.value,
        type: exportType.value,
        adjustment: adjustments.value[i],
        userId: useUserStore().id,
        checkList: checkList.value
      })
    }

  }


}
const handleSelectChange = (selectedId) => {
// 在数组中找到选中的项
  selectBore.value = boreCodeOptions.value.find(item => item.id === selectedId);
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
  width: 155px;
  height: 100%;
  padding: 0 10px;
  //min-height: 400px;
  border-right: 1px solid #f5f5f5;

  .left-title {
    width: 134px;
    height: 65px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-bottom: 1px solid #f5f5f5;
    font-size: 16px;
    font-weight: 700;
    color: #353535;
    line-height: 19px;
  }
}

.content-right {
  display: flex;
  flex-direction: column;
  width: calc(100% - 155px);
  height: 100%;
  //min-height: 400px;
  position: relative;
  overflow: auto;
}

.export-excel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 50px;
  flex-wrap: wrap;
  width: 100%;
  height: 100%;
  gap: 20px;
}

.export-pdf {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
}

.right-top {
  display: flex;
  width: 100%;
  height: 96px;
  align-items: center;
  justify-content: space-between;
}

.right-bottom {
  display: flex;
  //align-items: center;
  width: 100%;
  height: calc(100% - 96px);
  //flex-grow: 1;
}

.data-export-download-pdf-checkbox {
  width: calc(100%);
  height: 100%;
  display: flex;
  justify-content: space-around;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.left-search {
  display: flex;
  gap: 20px;
  align-self: flex-start; /* 将图标推向容器的右侧 */
  align-items: center;
  height: 46px;
  margin-left: 25px;
  margin-top: 20px;
  margin-bottom: 10px;
}

.right-icon {
  display: flex;
  align-self: flex-start; /* 将图标推向容器的右侧 */
  align-items: center;
  height: 46px;
  margin-right: 25px;
  margin-top: 20px;
  margin-bottom: 10px;
}
.adjustment-container{
  margin-right: 15px;
}
.adjustment-container-checkbox{
  margin-right: 16px;
}

.my-el-menu {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: center;
  margin-top: 20px;
  border-right: none;
}

.my-el-menu .is-active {
  background: linear-gradient(90deg, #fd6c40 0%, #fd8f40 100%);
  box-shadow: inset 0px 4px 4px 0px #ffa78c;
  border-radius: 2px 2px 2px 2px;
  opacity: 1;
  color: #fff !important;
}

.el-menu-item-style {
  display: flex;
  justify-content: center;
  width: 92px;
  height: 26px;
  font-size: 14px;
  font-weight: 500;
  color: rgba(53, 53, 53, .7);
}

.stratum {
  width: 275px;
  height: 305px;
  margin-bottom: 5px;
  background: url(../../../assets/images/data/data-deep-orange.png) center no-repeat;
}

.bore-data {
  width: 275px;
  height: 305px;
  margin-bottom: 5px;
  background: url(../../../assets/images/data/data-log-orange.png) center no-repeat;
}

.adjust-bore-data {
  width: 275px;
  height: 305px;
  margin-bottom: 5px;
  background: url(../../../assets/images/data/data-deep-orange.png) center no-repeat;
}

.bore-design {
  width: 275px;
  height: 305px;
  margin-bottom: 5px;
  background: url(../../../assets/images/data/data-light-blue.png) center no-repeat;
}

.bore-measure {
  width: 275px;
  height: 305px;
  margin-bottom: 5px;
  background: url(../../../assets/images/data/data-pen-green.png) center no-repeat;
}

.data-export-download-item {
  height: 335px;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-direction: column;
  font-size: 18px;
  font-weight: bold;
  color: #353535;
  text-align: center;
}

.data-export-download-item:hover {
  color: #fd8f40;
  cursor: pointer;
}

.data-export-download-item ::v-deep .is-checked .el-checkbox__label {
  color: #fd6c40;
}


.data-export-download-item ::v-deep .is-focus .el-checkbox__label {
  color: #fd6c40;
}


.data-export-download-item ::v-deep .el-checkbox__input.is-focus .el-checkbox__inner {
  border-color: #fd6c40;
}
</style>
