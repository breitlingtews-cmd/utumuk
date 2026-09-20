<template>
  <div class="authorityfile-info">
    <div class="authorityfile-info-container">
      <div class="single-main">
        <!-- 控制面板部分 -->
        <div class="single-top-handle">
          <!-- 钻孔类型下拉选择 -->
          <div class="single-top-handle-left">
            钻孔类型：
            <el-select class="type-select" popper-class="select-popper" v-model="queryBoreType"
                       placeholder="请选择" @change="queryConditionChange()" clearable>
              <el-option v-for="item in queryBoreTypes" :key="item.value" :label="item.label"
                         :value="item.value"></el-option>
            </el-select>
          </div>

          <!-- 工点下拉选择 -->
          <!--          <div class="single-top-handle-left" v-if="!workingPoint">
                      工点：
                      <el-select class="type-select" popper-class="select-popper" v-model="queryWorkPoint"
                                 placeholder="请选择" @change="queryConditionChange()" clearable>
                        <el-option v-for="item in workPoints" :key="item" :label="item" :value="item"></el-option>
                      </el-select>
                    </div>-->

          <!-- 状态下拉选择 -->
          <div class="single-top-handle-left">
            钻孔状态：
            <el-select class="type-select" popper-class="select-popper" v-model="queryBoreStatus"
                       placeholder="请选择" @change="queryConditionChange()" clearable>
              <el-option v-for="item in boreStatuses" :key="item.value" :label="item.label"
                         :value="item.value"></el-option>
            </el-select>
          </div>


        </div>
        <!-- 包裹表格和分页的容器 -->
        <div class="uk_no_split__pagination_table_div">
          <!-- 表格容器 -->
          <div class="uk_no_split__pagination_table">
            <!-- 表格定义 -->
            <el-table class="bore-data-table"  stripe @selection-change="handleSelectionChange"
                      :data="tableData" highlight-current-row>
              <!-- 选择列 -->
              <el-table-column align="center" header-align="center" type="selection" width="45">
                <!--                :selectable="selectableRow"-->
              </el-table-column>
              <!-- 钻孔编号列 -->
              <el-table-column align="center" header-align="center" prop="boreholeCode" label="钻孔编号"
                               width="120">
              </el-table-column>
              <!-- 钻孔类型列 -->
              <el-table-column align="center" header-align="center" prop="boreType" label="钻孔类型" width="240">
              </el-table-column>
              <!-- 设计深度列 -->
              <el-table-column align="center" header-align="center" prop="boreDepth" label="设计深度" width="180">
              </el-table-column>
              <!-- 北方向列 -->
              <el-table-column align="center" header-align="center" prop="coordinateN" label="投影坐标北/纬度"
                               width="180">
              </el-table-column>
              <!-- 东方向列 -->
              <el-table-column align="center" header-align="center" prop="coordinateE" label="投影坐标东/经度"
                               width="180">
              </el-table-column>
              <!-- 工点名称列 -->
              <el-table-column v-if="!workingPoint" align="center" header-align="center" prop="stationName"
                               label="工点名称"
                               width="180">
              </el-table-column>
              <!-- 结构物型式列 -->
              <!-- <el-table-column align="center" header-align="center" prop="structureType" label="结构物型式" width="180">
      </el-table-column> -->
              <!-- 状态列 -->
              <el-table-column align="center" header-align="center" prop="boreStatus" label="状态" width="100">
                <template v-slot="{ row }">
                  <el-tag type="info" v-if="row.boreStatus === 0">未开始</el-tag>
                  <el-tag v-if="row.boreStatus === 1">进行中</el-tag>
                  <el-tag type="warning" v-if="row.boreStatus === 2">审核中</el-tag>
                  <el-tag type="success" v-if="row.boreStatus === 3">已完成</el-tag>
                </template>
              </el-table-column>
              <el-table-column align="center" header-align="center" prop="boreRequireText" show-overflow-tooltip label="技术要求">

              </el-table-column>

              <!-- 操作列 -->
              <el-table-column align="center" header-align="center" prop="boreRequireText" label="操作"
                               width="200">
                <template v-slot="{ row }">
                  <div class="row-icon">
                    <!-- 编辑记录 -->
                    <el-tooltip class="item" effect="dark" content="原始记录调整" placement="top">
                      <div class="icon-div-row" @click="toRecordAdjustment(row)">
                        <i class="edit-in-row"></i>
                        <span>原始记录调整</span>
                      </div>
                    </el-tooltip>
                    <!-- 删除记录 -->
                    <el-tooltip class="item" effect="dark" content="恢复原始记录" placement="top">
                      <div class="icon-div-row" @click="recoverOriginalRecord(row)">
                        <i class="delete-in-row"></i>
                        <span>恢复原始记录</span>
                      </div>
                    </el-tooltip>
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <!-- 分页组件 -->
        </div>

        <pagination v-show="totalNum > 0" :total="totalNum" v-model:page="currentPage"
                    v-model:limit="pageSize" @pagination="getBroeDesignList"/>


        <el-dialog :model-value="dialogFormVisible" width="350px" @close="closeUploadDialog">
          <div style="overflow: auto; height: 80%">
            <el-form style="overflow: auto" ref="formRef" :model="newZKdesign" :rules="rules"
                     label-width="100px" class="demo-ruleForm">
              <el-form-item label="钻孔编号" prop="boreholeCode">
                <el-input v-model="newZKdesign.boreholeCode"></el-input>
              </el-form-item>
              <el-form-item label="钻孔类型" prop="boreType">
                <el-select v-model="newZKdesign.boreType" placeholder="请选择">

                  <el-option v-for="item in queryBoreTypes" :key="item.value" :label="item.label"
                             :value="item.value">
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="钻孔深度" prop="boreDepth">
                <el-input-number style="width: 100%" v-model="newZKdesign.boreDepth"
                                 :controls="false"></el-input-number>
              </el-form-item>
              <el-form-item label="坐标系">
                EPSG:{{ newZKdesign.epsg }}
              </el-form-item>
              <el-form-item label="投影坐标北/纬度" prop="coordinateN">
                <el-input-number style="width: 100%" v-model="newZKdesign.coordinateN"
                                 :controls="false"></el-input-number>
              </el-form-item>
              <el-form-item label="投影坐标东/经度" prop="coordinateE">
                <el-input-number style="width: 100%" v-model="newZKdesign.coordinateE"
                                 :controls="false"></el-input-number>
              </el-form-item>
              <el-form-item label="技术要求" prop="boreRequireText">
                <el-input type="textarea" v-model="newZKdesign.boreRequireText"></el-input>
              </el-form-item>
              <el-form-item v-if="!workingPoint" label="工点名称" prop="stationName">
                <el-input v-model="newZKdesign.stationName"></el-input>
              </el-form-item>
              <!-- <el-form-item label="结构物型式" prop="structureType">
          <el-input v-model="newZKdesign.structureType"></el-input>
      </el-form-item> -->
              <el-form-item>
                <el-button type="primary" @click="submitForm()">确认</el-button>
                <el-button @click="dialogFormVisible = false">取消</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-dialog>

      </div>
    </div>
  </div>
</template>

<script setup>
import router from '@/router'
import useEpsgStore from '@/store/modules/epsg'
import useUserStore from '@/store/modules/user'
import {ElMessage, ElMessageBox} from 'element-plus';
import {
  getBroeDesign,
  deleteDesign,
  updateDesign,
  uploadDesignExcel,
  addDesign,
  getWorkPoints
} from "@/api/project/prepare/drillingdesign.js";
import useProjectStore from '@/store/modules/project';
import {cancelAllOperation, pullStratumDescription} from "@/api/project/inside/insidestratumdescription.js";  // 引入Vuex store模块
const belongProjectId = useProjectStore().id;
const workingPoint = useProjectStore().singlePointMultiPoint;
// 使用响应式状态管理查询条件和表单数据
const queryBoreType = ref('');
const queryWorkPoint = ref('');
const queryBoreStatus = ref('');
const dialogFormVisible = ref(false); // 对话框显示状态
const uploadFileDilog = ref(false); // 文件上传对话框显示状态
const uploadFileList = ref([]); // 上传文件列表
const currentPage = ref(1); // 当前页码
const pageSize = ref(10); // 每页显示条数
const totalNum = ref(0); // 总条数
const tableData = ref([]); // 表格数据
const tableRows = ref([]); // 选中的行数据
const editBoxStatus = ref(''); // 编辑框状态（新增或编辑）
// 下拉选项的模拟数据
const {proxy} = getCurrentInstance() // 获取组件实例
const {borehole_type} = proxy.useDict('borehole_type'); // 从字典中获取钻孔类型数据
const queryBoreTypes = ref(borehole_type); // 响应式地引用钻孔类型数据

onMounted(() => {
  getBroeDesignList(); // 组件挂载完成后获取钻孔设计列表
  getWorkPoint();
})

const workPoints = ref([]);  // 工作点数据
const boreStatuses = ref([ // 钻孔状态选项
  {value: 0, label: '未开始'},
  {value: 1, label: '进行中'},
  {value: 2, label: '审核中'},
  {value: 3, label: '已完成'}
]);


const initialAddZKdesign = {
  id: null,
  belongProjectId: belongProjectId,
  boreholeCode: '',
  boreType: '',
  boreDepth: 0,
  epsg: '',
  coordinateE: 0,
  coordinateN: 0,
  boreRequireText: '',
  boreStatus: 0,
  isFrozen: 0,
  boreCreator: '',
  stationName: '',
  structureType: '',
};
const newZKdesign = reactive({...initialAddZKdesign});

const addZKdesign = reactive({...initialAddZKdesign});

const resetAddZKdesign = () => {
  Object.assign(addZKdesign, initialAddZKdesign);
};

function getWorkPoint() {
  getWorkPoints({belongProjectId: newZKdesign.belongProjectId}).then(res => {
    console.log(res.data)
    workPoints.value = res.data.filter(item => item != null && item.trim() !== '');
  })
}

// 导出钻孔设计表
const queryParams = {
  pageNum: 1,
  pageSize: 10000,
}


// 方法定义区域
// 查询条件变化时的处理函数
const queryConditionChange = () => {
  console.log('查询条件已更改');
  getBroeDesignList();
  // 在这里实现查询逻辑
};

// 处理表格选择变化的函数
const handleSelectionChange = (selectedItems) => {
  console.log('选择的项目: ', selectedItems);
  tableRows.value = selectedItems.map(row => row.id);
  console.log(tableRows.value)
  // 在这里实现选择逻辑
};

// 数据获取函数
const getBroeDesignList = () => {
  getBroeDesign({
    pageSize: pageSize.value,
    pageNum: currentPage.value,
    belongProjectId: belongProjectId,
    boreType: queryBoreType.value,
    boreStatus: queryBoreStatus.value,
    stationName: queryWorkPoint.value,
  }).then((res) => {
    tableData.value = res.rows
    totalNum.value = res.total
  }).catch((err) => {
  })
}


// 上传文件处理
const handleChange = (file, fileList) => {
  uploadFileList.value = fileList.slice(-1); // 仅保留最后上传的文件
};

// handleRemove 函数用于处理上传列表中文件的移除
// file 是被移除的文件对象, fileList 是更新后的文件列表
const handleRemove = (file, fileList) => {
  uploadFileList.value = fileList;
  console.log('已移除文件:', file);
};

// submitUpload 函数处理文件上传逻辑
const submitUpload = () => {
  if (uploadFileList.value.length <= 0) {
    ElMessage.warning('请先选择文件')
    return;
  }
  if (useEpsgStore().getEpsg() == null || useEpsgStore().getEpsg() == '') {
    ElMessage.error("请先选择epsg");
    return;
  }
  console.log('正在上传文件:', uploadFileList.value);
  let paramFormData = new FormData();
  let file = uploadFileList.value[0];
  paramFormData.append("file", file.raw);
  paramFormData.append("belongProjectId", belongProjectId);
  paramFormData.append("epsg", useEpsgStore().getEpsg());
  paramFormData.append("boreCreator", useUserStore().name);
  // 在这里实现文件上传逻辑
  uploadDesignExcel(paramFormData).then(res => {
    if (res.code === 200) {
      ElMessage.success(res.msg)
      uploadFileDilog.value = false
      getBroeDesignList()
    } else {
      ElMessage.error(res.msg)
    }
  })
};
// // changeBoreDesign 函数用于处理表格行的编辑
// const changeBoreDesign = (row) => {
//   editBoxStatus.value = 'update'
//   dialogFormVisible.value = true;
//   console.log(row);
//   Object.keys(newZKdesign).forEach(key => {
//     newZKdesign[key] = row[key] !== undefined ? row[key] : newZKdesign[key];
//   });
// }

// changeBoreDesign 函数用于处理表格行的编辑
const toRecordAdjustment = async (row) => {
  if (row.boreStatus !== 3) {
    ElMessage.error("钻孔未完成，不能进行记录调整")
    return
  }
  let res = await pullStratumDescription(row.id)
  console.log(res)
  await router.push({path: '/project/inside/recordadjustment', query: {id: row.id}});
}

const recoverOriginalRecord = (row) => {

  ElMessageBox.confirm('您确定要恢复原始记录吗？<br><span style="font-size: 12px; color: grey;">恢复成功后将覆盖原有内业处理数据，请谨慎操作！</span>', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    dangerouslyUseHTMLString: true  // 允许消息文本作为HTML解析
  }).then(async () => {
    let res = await cancelAllOperation(row.id)
    if (res.code === 200) {
      ElMessage.success(res.msg)
    }
  }).catch(() => {
  });
}

// 验证规则
const rules = reactive({
  boreholeCode: [
    {required: true, message: '请输入钻孔编号', trigger: 'blur'}
  ],
  boreType: [
    {required: true, message: '请选择钻孔类型'}
  ]
  // 其他字段的验证规则可以在这里添加
});

const formRef = ref(null);

// 表单提交逻辑
const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      console.log('提交数据:', newZKdesign);
      if (editBoxStatus.value == 'add') {
        if (newZKdesign.epsg == null || newZKdesign.epsg == '') {
          ElMessage.error("请先设置epsg值")
          return;
        }
        addDesign(newZKdesign)
            .then(res => {
              ElMessage.success(res.msg);
              resetAddZKdesign();
              getBroeDesignList();
            })
            .catch(error => {
              ElMessage.error(error);
            })
      } else if (editBoxStatus.value == 'update') {
        updateDesign(newZKdesign)
            .then(res => {
              ElMessage.success(res.msg);
              getBroeDesignList();
            })
            .catch(error => {
              ElMessage.error(error);
            })
      }
      dialogFormVisible.value = false;

    } else {
      ElMessage.error('表单数据有误，请检查!');
    }
  });
};

// deleteBoreDesign 函数用于处理钻孔设计的删除操作
function deleteBoreDesign(boreDesign) {
  ElMessageBox.confirm('此操作将永久删除选中记录, 是否继续?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const formData = new FormData();
    formData.append("ids", boreDesign.id);
    deleteDesign(formData).then(responses => {
      ElMessage.success('删除完毕');
      // 重新获取更新后的列表
      getBroeDesignList();
    }).catch(error => {
      // 如果至少一个请求失败了
      ElMessage.error('删除失败: ' + error.message);
    });
  }).catch(() => {
    ElMessage.info('已取消删除');
  });
}

// 关闭上传对话框函数
function closeUploadDialog() {
  dialogFormVisible.value = false;
  uploadFileDilog.value = false;
  if (editBoxStatus.value == 'add') {
    Object.assign(addZKdesign, newZKdesign);
  }

}

// 下载模板文件
const downTemplateFile = () => {
  proxy.download("/borehole-design/template", {}, `钻孔设计模板_${new Date().getTime()}.xlsx`);
}

function selectableRow(row, index) {
  // 根据每行的 selectable 属性来决定该行是否可选
  return false;
  // return row.selectable;
}

function getRowClassName({row, rowIndex}) {
  // 根据每行的 selectable 属性来决定该行的样式
  return 'disabled-row';
}
</script>

<style scoped lang="scss">


.dialog-footer {
  width: 100%;
  text-align: center;
}

.authorityfile-info {
  width: 100%;
  height: 100%;
  //min-width: 1280px;
  //min-height: 720px;
  display: flex;
  flex-direction: column;
  padding: 14px;
  overflow: auto;
  //border-radius: 20px 20px 20px 20px;
  background: #f5f7fa;
  cursor: default;
}

.authorityfile-info-container {
  width: 100%;
  height: 100%;
  background: white;
  border-radius: 20px 20px 20px 20px;
  display: flex;
  flex-direction: column;
}

.boreDesign {
  padding: 25px;
}

.el-icon-d-arrow-right {
  position: absolute;
  left: 1px;
  top: 48%;
  background-color: #1ba2eb;
  font-size: 22px;
  color: white;
}

.el-icon-d-arrow-right:hover {
  cursor: pointer;
  color: coral;
}

.openUploadListDiv {
  font-size: 16px;
  height: 25px;
  color: white;
  position: absolute;
  background: #1ba2eb;
  right: 2px;
  bottom: 300px;
  z-index: 999;
}

.el-icon-d-arrow-left:hover {
  cursor: pointer;
  color: coral;
}

.el-icon-d-arrow-left {
  float: right;
  line-height: 25px;
  margin-right: 10px;
}

.right-icon {
  display: flex;
  justify-content: space-between;

  height: 46px;
  width: 355px;
  margin-right: 18px;
  float: right;
}

.icon-div {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  text-align: center;

  width: 84px;
  height: 46px;
  font-size: 8px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  line-height: 9px;
  -webkit-background-clip: text;
}

.single-top-handle {
  //height: 46px;
  margin-left: 10px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.single-top-handle-left {
  //margin-top: 7px;
  //width: 100%;
}
.bore-data-table{
height: 100%;
}

/* 选中高亮样式 开始*/
.bore-data-table ::deep(.el-table__body-wrapper table .current-row td) {
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 800;
  color: #fd6c40;
  background-color: #f5f7fa;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
  height: 100%;
}

.bore-data-table ::deep(.el-table__body-wrapper table .current-row) {
  background-color: #ecf5ff;
  /* background-color: #F5F7FA; */
  opacity: 1;
}


.single-main {
  padding: 20px;
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
}

/* 表样式开始 */
.single-main ::deep(.el-table__header-wrapper table tr) {
  background: #f5f7fa;
}

.single-main ::deep(.el-table__header-wrapper table tr th) {
  height: 48px;
  padding: 0px;
  font-size: 14px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: rgba(3, 2, 41, 0.5);
  line-height: 16px;
  -webkit-background-clip: text;

  border: none;
}

.single-main ::deep(.el-table__header-wrapper table tr th div) {
  height: 24px;
  margin: 12px 0px;
  border-right: 1px solid #d9d9d9;
}

.single-main ::deep(.el-table__header-wrapper table tr th:nth-child(9) div) {
  height: 24px;
  margin: 12px 0px;
  border-right: 0px;
}

.operation-buttons {
  width: 100%;
  display: flex;
  align-content: center;
  justify-content: space-around;
}

/* 表样式收尾 */
.uk_pagination {
  display: flex;
  justify-content: right;
}


/* 表头选中框  列 width="45" */
.single-main ::deep(.el-table__header-wrapper table tr th:nth-child(1) div) {
  padding: 0px 14px;
}

.single-main ::deep(.el-table__header-wrapper table tr th:nth-child(1) div .el-checkbox) {
  margin-top: 0px;
}

.single-main ::deep(.el-table__body-wrapper table tr td) {
  padding: 7px 0px;
}

/* 表头选中框  列 width="45" 结束*/

/* 操作栏 动态效果 开始 */
.icon-div-row {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: center;

  width: 60px;
  height: 46px;
  font-size: 8px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  line-height: 9px;
  -webkit-background-clip: text;
}

.edit-in-row {
  height: 30px;
  background: url(../../../../assets/images/icon/edit-orange.png) no-repeat;
}

.delete-in-row {
  height: 30px;
  background: url(../../../../assets/images/icon/refresh-orange.png) no-repeat;
}


.delete-in-row:before,
.edit-in-row:before,
.image-in-row:before {
  content: "\8d3a";
  font-size: 30px;
  visibility: hidden;
}

.row-icon {
  display: flex;
  justify-content: space-around;
  height: 50px;
  width: 180px;
}

.bore-data-table ::deep(.el-table__body-wrapper table .current-row .row-icon .edit-in-row) {
  height: 30px;
  background: url(../../../../assets/image/icon/edit-orange.png) no-repeat;
}

.bore-data-table ::deep(.el-table__body-wrapper table .current-row .row-icon .delete-in-row) {
  height: 30px;
  background: url(../../../../assets/image/icon/delete-orange.png) no-repeat;
}

.bore-data-table ::deep(.el-table__body-wrapper table .current-row .row-icon .image-in-row) {
  height: 30px;
  background: url(../../../../assets/image/icon/image-orange.png) no-repeat;
}

.bore-data-table ::deep(.el-table__body-wrapper table .el-table__row:not(.current-row) .row-icon .icon-div-row span) {
  display: none;
}

.bore-data-table ::deep(.el-table__body-wrapper table .el-table__row:not(.current-row) .row-icon .icon-div-row) {
  justify-content: center;
}

/* 操作栏 动态效果 结束 */


.uk_no_split__pagination_table_div {
  margin-top: 0px;
  height: calc(100% - 32px - 72px);
}

.uk_no_split__pagination_table {
  /* width: calc(100% - 40px); */
  min-height: 200px;
  margin-top: 10px;
  height: 100%;
  /* margin-left: 20px; */
  /* margin-right: 20px; */
  margin-bottom: 20px;
  // height: calc(100% - 52px - 20px - 10px);
  overflow: auto;
}
</style>
