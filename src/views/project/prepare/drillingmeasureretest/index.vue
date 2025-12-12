<template>
  <div class="base-container-out">
    <div class="base-container-in">
      <el-dialog width="400px"
                 v-model="dialogFormVisible"
                 draggable
                 center align-center
                 class="new-zkretest-dialog"
                 :lock-scroll="false"
                 @close="handleCloseDialog"
                 :title="fromType==='add'?'添加钻孔复测':'编辑钻孔复测'">
        <div style="overflow: auto; height: 80%">
          <el-form
              style="overflow: auto"
              :model="newBoresurvey"
              :rules="rules"
              ref="newBoresurveyRef"
              label-width="130px"
              class="demo-ruleForm"
          >
            <el-form-item label="钻孔编号" prop="boreholeId">
              <el-select
                  style="width: 160px"
                  v-if="fromType === 'add'"
                  v-model="newBoresurvey.boreholeId"
                  filterable
                  placeholder="请选择"
                  clearable

              >
                <el-option
                    v-for="item in boreholeList"
                    :key="item.id"
                    :label="item.boreholeCode"
                    :value="item.id"
                >
                </el-option>
              </el-select>

              <el-input
                  style="width: 160px"
                  v-else
                  v-model="newBoresurvey.boreholeCode"
                  disabled
              ></el-input>
            </el-form-item>
            <el-form-item label="钻孔高程" prop="altitude">
              <el-input-number
                  style="width: 160px"
                  :controls="false"
                  v-model="newBoresurvey.altitude"

              ></el-input-number>
            </el-form-item>


            <el-form-item label="坐标系" prop="epsg">
              EPSG:{{ newBoresurvey.epsg }}
            </el-form-item>
            <el-form-item label="投影坐标东/经度" prop="coordinateE">
              <el-input-number
                  style="width: 160px"
                  :controls="false"
                  v-model="newBoresurvey.coordinateE"

              ></el-input-number>
            </el-form-item>
            <el-form-item label="投影坐标北/纬度" prop="coordinateN">
              <el-input-number
                  style="width: 160px"
                  :controls="false"
                  v-model="newBoresurvey.coordinateN"

              ></el-input-number>
            </el-form-item>

            <el-form-item label="里程" prop="mileage">
              <el-input
                  style="width: 160px"
                  v-model="newBoresurvey.mileage"
              ></el-input>
            </el-form-item>

          </el-form>
        </div>
        <template #footer>
          <el-button
              type="primary"
              @click="submitForm">确认
          </el-button>
          <el-button @click="dialogFormVisible = false">取消</el-button>
        </template>
      </el-dialog>

      <el-dialog
          title="导入excel"
          v-model="uploadFileDilog"
          width="400px"
          draggable
          center align-center
          class="new-import-dialog"
          :lock-scroll="false"
      >
        <el-upload
            ref="upload"
            class="upload-demo"
            drag
            multiple
            accept=".xls,.xlsx"
            :on-change="handleChange"
            :on-remove="handleRemove"
            :auto-upload="false"
            :file-list="uploadFileList"
            :limit="1"
            action="void"
        >
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">将文件拖到此处,或<em>点击上传</em></div>
          <div class="el-upload__tip" slot="tip">
            只能上传excel文件,建议单次数据量不超过500条
          </div>
        </el-upload>
        <template #footer>
          <el-button @click="uploadFileDilog = false">取 消</el-button>
          <el-button type="primary" @click="submitUpload">确 定</el-button>
        </template>
      </el-dialog>

      <div class="content-top">
        <div class="left-search">
          <el-input
              v-model="queryPamas"
              placeholder="搜索钻孔编号"
              clearable
              style="width: 180px"
          ></el-input>
          <el-button
              type="primary"
              @click="queryBore"
          >搜索
          </el-button>
          <div class="coordinate-component">
            <ChoseCoordinateSystem/>
          </div>

        </div>
        <div class="right-icon">
          <el-tooltip
              class="item"
              effect="dark"
              content="添加复测"
              placement="top"
          >
            <div class="icon-div">
              <i class="el-icon-my-add-rig" @click="handleAdd"> </i>
              <span>添加复测</span>
            </div>
          </el-tooltip>

          <el-tooltip
              class="item"
              effect="dark"
              content="下载模板"
              placement="top"
          >
            <div class="icon-div">
              <i class="el-icon-my-download" @click="importTemplate">
              </i>
              <span>下载模板</span>
            </div>
          </el-tooltip>

          <el-tooltip
              class="item"
              effect="dark"
              content="上传excel"
              placement="top"
          >
            <div class="icon-div">
              <i class="el-icon-my-upload" @click="uploadFileDilog = true"> </i>
              <span>上传excel</span>
            </div>
          </el-tooltip>

          <el-tooltip
              class="item"
              effect="dark"
              content="删除选中"
              placement="top"
          >
            <div class="icon-div">
              <i class="el-icon-my-delete" @click="batchDeleteMeasure"> </i>
              <span>删除选中</span>
            </div>
          </el-tooltip>
        </div>
      </div>
      <div class="uk_pagination_table">
        <el-table
            class="stratum-table"
            stripe
            :data="tableData"
            @selection-change="handleSelectionChange"
            highlight-current-row
        >
          <el-table-column align="center" type="selection" width="45">
          </el-table-column>
          <el-table-column
              align="center"
              prop="boreholeCode"
              label="钻孔编号"
              width="100"
          >
          </el-table-column>
          <el-table-column
              align="center"
              prop="coordinateE"
              label="投影坐标东/经度"

          >
          </el-table-column>
          <el-table-column
              align="center"
              prop="coordinateN"
              label="投影坐标北/纬度"

          >
          </el-table-column>
          <el-table-column
              align="center"
              prop="altitude"
              label="钻孔高程(m)"
              width="200"
          ></el-table-column>

          <el-table-column
              align="center"
              prop="mileage"
              label="里程"
          >
          </el-table-column>

          <el-table-column
              align="center"
              prop="createTime"
              label="放点时间">
          </el-table-column>

          <el-table-column align="center" label="操作" width="150">
            <template v-slot="scope">
              <div class="row-icon">
                <el-tooltip
                    class="item"
                    effect="dark"
                    content="编辑记录"
                    placement="top"
                >
                  <div class="icon-div-row">
                    <i
                        class="edit-in-row"
                        @click="editBroeSurvey(scope.row)"
                    ></i>
                    <span>编辑记录</span>
                  </div>
                </el-tooltip>

                <el-tooltip
                    class="item"
                    effect="dark"
                    content="删除记录"
                    placement="top"
                >

                  <div class="icon-div-row">
                    <i
                        class="delete-in-row"
                        @click="deleteBroeSurvey(scope.row)"
                    ></i>
                    <span>删除记录</span>
                  </div>
                </el-tooltip>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div class="my-pagination">
        <pagination
            :pagerCount="5"
            v-show="totalNum > 0"
            :total="totalNum"
            v-model:page="currentPage"
            v-model:limit="pageSize"
            @pagination="fetchZkMeasureList"/>
      </div>
    </div>
  </div>
</template>

<script setup>
import useProjectStore from "@/store/modules/project.js";

import {ElMessage, ElMessageBox} from "element-plus";
import {Plus} from "@element-plus/icons-vue";
import {
  getProjectList
} from "@/api/project/drillingrig.js";
import {
  addZkMeasure,
  deleteZkMeasure,
  editZkMeasure,
  getBoreHoleList,
  listFilterAlreadyMeasure,
  listFilterAlreadyMeasureRetest,
  getZkMeasureList, importZkMeasure
} from "@/api/project/prepare/drillingmeasure.js";

import {
  listZkMeasureRetest,
  getZkMeasureRetest,
  addZkMeasureRetest,
  editZkMeasureRetest,
  deleteZkMeasureRetest,
  importZkMeasureRetest
} from "@/api/project/prepare/retest";

import ChoseCoordinateSystem from '@/components/ChoseCoordinate.vue';
import useEpsgStore from '@/store/modules/epsg'

const {proxy} = getCurrentInstance()
const {
  layer_age,
  layer_name_tu,
  layer_name_yan,
  layer_name_kd,
  layer_type,
  layer_color,
  layer_state,
  layer_humidity,
  layer_origin,
  weathering_degree,
  layer_completeness,
  layer_hardness
} = proxy.useDict("layer_age", "layer_name_tu", "layer_name_yan", "layer_name_kd", "layer_type", "layer_color", "layer_state"
    , "layer_humidity", "layer_origin", "weathering_degree", "layer_completeness", "layer_hardness")
const tableData = ref([])
const layerCode1 = ref('');
const layerCode2 = ref('');
const layerCode3 = ref('');
const dialogFormVisible = ref(false);
const dialogMigrationVisible = ref(false);
const uploadFileDilog = ref(false);

const currentPage = ref(1)
const pageSize = ref(10)
const totalNum = ref(0)
const newBoresurvey = ref({})
const lastAddBoresurvey = ref({})
const newBoresurveyRef = ref(null)
const projectId = computed(() => useProjectStore().id)
// const projectId = ref(1)
const projectId4Migration = ref('')
const layerNameList = ref(layer_name_tu)
const fromType = ref('add')
const rules = {
  boreholeId: [
    {required: true, message: '请输入钻孔编号', trigger: 'blur'}
  ],
  epsg: [
    {required: true, message: '请选择坐标系', trigger: 'blur'}
  ],
  altitude: [
    {required: true, message: '请输入高程', trigger: 'blur'}
  ],
  coordinateE: [
    {required: true, message: '请输入投影坐标东/经度', trigger: 'blur'}
  ], coordinateN: [
    {required: true, message: '请输入投影坐标北/纬度', trigger: 'blur'}
  ],

}
const uploadImageUrl = ref('')
const imgFile = ref()
const projectList = ref([])
const uploadFileList = ref([])
const selectedIds = ref([])
const boreholeList = ref([])
const epsg = computed(() => useEpsgStore().epsg)
const queryPamas = ref('')

onMounted(() => {
  fetchData()
})

const queryBore = () => {
  currentPage.value = 1
  fetchZkMeasureList();
}

const fetchData = () => {
  if (!projectId.value) {
    return;
  }
  fetchZkMeasureList()
  fetchBoreholeList()
}
const fetchZkMeasureList = () => {
  if (!projectId.value) {
    return;
  }
  listZkMeasureRetest({
    projectId:projectId.value,
    boreholeCode:queryPamas.value,
    pageNum:currentPage.value,
    pageSize: pageSize.value,
    orderStr: 'borehole_code ASC'
  }).then((res) => {
    if (res.code === 200) {
      tableData.value = res.rows
      totalNum.value = res.total
    }
  })
}

const fetchBoreholeList = () => {
  if (!projectId.value) {
    return;
  }
  listFilterAlreadyMeasureRetest({
    belongProjectId:projectId.value,
    pageNum: 1,
    pageSize: 100000
  }
  ).then((res) => {
    if (res.code === 200) {
      boreholeList.value = res.rows
    }
  })
}

const handleSizeChange = (newSize) => {
  pageSize.value = newSize
  currentPage.value = 1
  fetchZkMeasureList()
}
const handleCurrentChange = (newPage) => {
  currentPage.value = newPage
  fetchZkMeasureList()
}

const editBroeSurvey = (row) => {
  fromType.value = 'edit'
  dialogFormVisible.value = true
  // newBoresurvey.value = row
  // 创建 row 的深拷贝
  newBoresurvey.value = JSON.parse(JSON.stringify(row));
}

const handleAdd = () => {
  console.log('epsg:', epsg.value)
  newBoresurvey.value = JSON.parse(JSON.stringify(lastAddBoresurvey.value))
  newBoresurvey.value.epsg = epsg.value
  dialogFormVisible.value = true
  fromType.value = 'add'
}

const resetForm = (refName) => {
  proxy.resetForm(refName)
}
const submitForm = async () => {
  if (!projectId.value) {
    return;
  }

  newBoresurveyRef.value.validate(async (valid) => {
    if (valid) {
      // 关闭弹窗
      dialogFormVisible.value = false
      // 表单验证通过
      if (fromType.value === 'add') {
        //添加钻孔复测
        addZkMeasureRetest(newBoresurvey.value).then((res) => {
          if (res.code === 200) {
            ElMessage.success("添加钻孔复测成功")
            fetchZkMeasureList()
            fetchBoreholeList()
            // 清空上次添加的钻孔的id 下次不能重复添加
            lastAddBoresurvey.value.boreholeId = ''
          }
        })
      } else {
        // 更新钻孔复测
        editZkMeasureRetest(newBoresurvey.value).then((res) => {
          if (res.code === 200) {
            ElMessage.success("更新钻孔复测成功")
            fetchZkMeasureList()
          }
        });
      }

    }
  });
}



const handleChange = (file, fileList) => {
  uploadFileList.value = fileList;
}

const handleRemove = (file, fileList) => {
  uploadFileList.value = fileList;
}

const submitUpload = () => {
  if (uploadFileList.value.length <= 0) {
    ElMessage.warning('请先选择文件')
    return;
  }
  if (!epsg.value) {
    ElMessage.warning('请先选择坐标系')
    return;
  }
  const formData = new FormData();
  // 添加文件到FormData
  formData.append('file', uploadFileList.value[0].raw);
  formData.append('projectId', projectId.value);
  formData.append('epsg', epsg.value);
  importZkMeasureRetest(formData).then((res) => {
    if (res.code === 200) {
      ElMessage.success(res.msg)
      uploadFileDilog.value = false
      fetchZkMeasureList()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const importTemplate = () => {
  proxy.download("/measure/retest/template", {}, `钻孔复测模板_${new Date().getTime()}.xlsx`);
}


const batchDeleteMeasure = () => {
  if (selectedIds.value.length === 0) {
    return
  }
  ElMessageBox.confirm('此操作将删除选中钻孔复测, 是否继续?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteZkMeasureRetest(selectedIds.value).then((res) => {
      if (res.code === 200) {
        ElMessage.success("删除成功")
        fetchZkMeasureList()
        fetchBoreholeList()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {
    ElMessage({
      type: 'info',
      message: '取消删除'
    });
  });
}

const handleSelectionChange = (data) => {
  // 使用 map() 方法从每个对象中提取 id，并更新 selectedIds 的值
  selectedIds.value = data.map(item => item.id);
}

const deleteBroeSurvey = (row) => {
  ElMessageBox.confirm('此操作将删除该钻孔复测, 是否继续?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 删除复测
    deleteZkMeasureRetest([row.id]).then((res) => {
      if (res.code === 200) {
        ElMessage({
          type: 'success',
          message: '删除成功!'
        });
        // 重新查询标准层
        fetchZkMeasureList()
        fetchBoreholeList()
      }
    })
  }).catch(() => {
    ElMessage({
      type: 'info',
      message: '取消删除'
    });
  });
}


function handleCloseDialog() {
  if (fromType.value === 'add') {
    lastAddBoresurvey.value = JSON.parse(JSON.stringify(newBoresurvey.value))
  }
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
  position: relative;
  flex-direction: column;
  width: calc(100% - 30px);
  height: calc(100% - 30px);
  margin: 15px;
  border-radius: 20px;
  background: #fff;
  overflow: auto;
}

.content-title {
  padding: 0 25px;
  display: flex;
  width: 100%;
  height: 80px;
  min-height: 80px;
  border-bottom: 1px solid #f5f5f5;
  font-size: 20px;
  font-weight: 800;
  color: #353535;
  align-items: center;
}


.content-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  //height: 60px;
  padding: 20px;
}


.left-search {
  display: flex;
  align-items: center;
  //align-self: flex-start; /* 将图标推向容器的右侧 */
  //justify-content: space-between;
  height: 46px;
  //margin-left: 18px;
  //margin-top: 20px;
  gap: 5px;
}

.coordinate-component {
  margin-left: 30px;
}

.right-icon {
  display: flex;
  //align-self: flex-end; /* 将图标推向容器的右侧 */
  //justify-content: space-between;
  height: 46px;
  //margin-right: 18px;
  //margin-top: 20px;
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

.uk_pagination {
  display: flex;
  height: 60px;
  margin-right: 10px; /* 右边距，保持与容器的边界一致 */
  margin-bottom: 10px;
  align-self: flex-end; /* 确保分页条固定在底部 */
}

.uk_pagination ::v-deep .el-pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 32px;
  background: #f5f7fa;
  border-radius: 49px 49px 49px 49px;
}

.uk_pagination_table {
  //margin-top: 20px;
  width: 100%;
  //height: calc(100% - 60px);
  flex-grow: 1; /* 填充除分页条之外的所有剩余空间 */
  overflow: auto;
}

/* 选中高亮样式 开始*/
.stratum-table ::v-deep .el-table__body-wrapper table .current-row td {
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 800;

  color: #FD6C40;
  background-color: #F5F7FA;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
}

.stratum-table ::v-deep .el-table__body-wrapper table .current-row {
  background-color: #ecf5ff;
  /* background-color: #F5F7FA; */
  opacity: 1;
}

/* 选中高亮样式 收尾*/


/* 表样式开始 */
.uk_pagination_table ::v-deep .el-table__header-wrapper table tr {
  background: #f5f7fa;
}

.uk_pagination_table ::v-deep .el-table__header-wrapper table tr th {
  height: 48px;
  padding: 0px;
  /* text-align: center; */
  font-size: 14px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: rgba(3, 2, 41, 0.5);
  line-height: 16px;
  -webkit-background-clip: text;

  border: none;
}

.uk_pagination_table ::v-deep .el-table__header-wrapper table tr th div {
  height: 24px;
  margin: 12px 0px;
  border-right: 1px solid #d9d9d9;
}

.uk_pagination_table ::v-deep .el-table__header-wrapper table tr th:nth-child(14) div {
  height: 24px;
  margin: 12px 0px;
  border-right: 0px;
}

/* 操作栏 动态效果 开始 */
.icon-div-row {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  text-align: center;

  width: 60px;
  height: 46px;
  font-size: 8px;
  font-weight: 500;
  color: #353535;
  line-height: 9px;
  -webkit-background-clip: text;
}

.edit-in-row {
  height: 30px;
  background: url(../../../../assets/images/icon/edit-gray.png) center no-repeat;
}

.delete-in-row {
  height: 30px;
  background: url(../../../../assets/images/icon/delete-gray.png) center no-repeat;
}

.image-in-row {
  height: 30px;
  background: url(../../../../assets/images/icon/image-gray.png) center no-repeat;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 78px;
  height: 78px;
  line-height: 78px;
  text-align: center;
}

:deep(.new-zkretest-dialog){
  border-radius: 12px;
}
:deep(.new-import-dialog){
  border-radius: 12px;
}


</style>
