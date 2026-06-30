<template>
  <div class="authorityfile-info">
    <div class="authorityfile-info-container">
      <div class="single-main">
        <!-- 控制面板部分 -->
        <div class="single-top-handle">

          <!-- 钻孔编号 -->
          <div class="single-top-handle-left">钻孔编号：
            <el-input class="type-select"  v-model="queryBoreCode"
                        @change="queryConditionChange()">
            </el-input>
          </div>

          <!-- 钻孔类型下拉选择 -->
          <div class="single-top-handle-left">钻孔类型：
            <el-select class="type-select" popper-class="select-popper" v-model="queryBoreType"
                       placeholder="请选择" @change="queryConditionChange()" clearable>
              <el-option v-for="item in queryBoreTypes" :key="item.value" :label="item.label"
                         :value="item.value"></el-option>
            </el-select>
          </div>


          <!-- 工点下拉选择 -->

          <div v-if="MultiPoint" class="single-top-handle-left"> 里程：
            <el-select class="type-select" popper-class="select-popper" v-model="queryWorkPoint"
                       placeholder="请选择" @change="queryConditionChange()" clearable>
              <el-option v-for="item in workPoints" :key="item" :label="item" :value="item"></el-option>
            </el-select>
          </div>


          <!-- 状态下拉选择 -->


          <div class="single-top-handle-left">状态：
            <el-select class="type-select" popper-class="select-popper" v-model="queryBoreStatus"
                       placeholder="请选择" @change="queryConditionChange()" clearable>
              <el-option v-for="item in boreStatuses" :key="item.value" :label="item.label"
                         :value="item.value"></el-option>
            </el-select>
          </div>
          <div class="single-top-handle-left" style="flex: 1;">
            <!-- 自定义组件，用于选择坐标系统 -->
            <ChoseCoordinateSystem></ChoseCoordinateSystem>
          </div>



          <!-- 功能图标区 -->
          <div class="right-icon">

            <!-- 添加记录的提示工具 -->
            <el-tooltip class="item" effect="dark" content="批量编辑" placement="top">
              <div class="icon-div" @click="editDillHoleBatch()">
                <i class="el-icon-my-edit" style="height: 100%;"></i>
                <span>批量编辑</span>
              </div>
            </el-tooltip>

            <!-- 添加记录的提示工具 -->
            <el-tooltip class="item" effect="dark" content="添加钻孔" placement="top">
              <div class="icon-div" @click="openAddBoreDesign()">
                <i class="el-icon-my-migration" style="height: 100%;"></i>
                <span>添加钻孔</span>
              </div>
            </el-tooltip>

            <!-- 上传excel的提示工具 -->
            <el-tooltip class="item" effect="dark" content="上传excel" placement="top">
              <div class="icon-div" @click="uploadFileDilog = true">
                <i class="el-icon-my-excel" style="height: 100%;"></i>
                <span>上传excel</span>
              </div>
            </el-tooltip>

            <!-- 下载模板的提示工具 -->
            <el-tooltip class="item" effect="dark" content="下载模板" placement="top">
              <div class="icon-div" @click="downTemplateFile()">
                <i class="el-icon-my-download" style="height: 100%;"></i>
                <span>下载模板</span>
              </div>
            </el-tooltip>

            <!-- 删除选中的提示工具 -->
            <el-tooltip class="item" effect="dark" content="删除选中" placement="top">
              <div class="icon-div" @click="batchDeleteDesign()">
                <i class="el-icon-my-delete" style="height: 100%;"></i>
                <span>删除选中</span>
              </div>
            </el-tooltip>

            <el-tooltip class="item" effect="dark" content="导出数据" placement="top">
              <div class="icon-div" @click="exportBoreDesign()">
                <i class="el-icon-my-enter" style="height: 100%;"></i>
                <span>导出数据</span>
              </div>
            </el-tooltip>
          </div>
        </div>

        <!-- 表格容器 -->
        <div class="uk_no_split__pagination_table">
          <!-- 表格定义 -->
          <el-table class="bore-data-table"  stripe @selection-change="handleSelectionChange"
                    :data="tableData" highlight-current-row>
            <!-- 选择列 -->
            <el-table-column align="center" header-align="center" type="selection" width="45">
            </el-table-column>
            <!-- 钻孔编号列 -->
            <el-table-column align="center" header-align="center" prop="boreholeCode" label="钻孔编号"
                             width="100">
            </el-table-column>
            <!-- 钻孔类型列 -->
            <el-table-column align="center" header-align="center" prop="boreType" label="钻孔类型" width="180">
            </el-table-column>
            <!-- 钻孔性质列 -->
            <el-table-column align="center" header-align="center" prop="boreholeProperty" label="钻孔性质"
                             width="180">
            </el-table-column>
            <!-- 设计深度列 -->
            <el-table-column align="center" header-align="center" prop="boreDepth" label="设计深度" width="180">
            </el-table-column>
            <!-- 孔口直径列 -->
            <el-table-column align="center" header-align="center" prop="holeDiameter" label="孔口直径(mm)" width="120">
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
            <el-table-column v-if="MultiPoint" align="center" header-align="center" prop="stationName"
                             label="里程" width="180">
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
            <el-table-column align="center" header-align="center" prop="boreRequireText" show-overflow-tooltip  label="技术要求">

            </el-table-column>

            <!-- 操作列 -->
            <el-table-column align="center" header-align="center" prop="boreRequireText" label="操作"
                             width="200">
              <template v-slot="{ row }">
                <div class="row-icon">
                  <!-- 编辑记录 -->
                  <el-tooltip class="item" effect="dark" content="编辑记录" placement="top">
                    <div class="icon-div-row" @click="changeBoreDesign(row)">
                      <i class="edit-in-row"></i>
                      <span>编辑记录</span>
                    </div>
                  </el-tooltip>
                  <!-- 删除记录 -->
                  <el-tooltip class="item" effect="dark" content="删除记录" placement="top">
                    <div class="icon-div-row" @click="deleteBoreDesign(row)">
                      <i class="delete-in-row"></i>
                      <span>删除记录</span>
                    </div>
                  </el-tooltip>
                </div>
              </template>
            </el-table-column>
          </el-table>

        </div>


        <!-- 分页组件 -->

        <pagination v-show="totalNum > 0" :total="totalNum" v-model:page="currentPage" v-model:limit="pageSize"
                    @pagination="getBroeDesignList"/>


        <el-dialog :model-value="dialogFormVisible"
                   width="350px"
                   draggable
                   center align-center
                   class="new-zkdesign-dialog"
                   :lock-scroll="false"
                   @close="closeUploadDialog">
          <div style="overflow: auto; height: 80%">
            <el-form style="overflow: auto" ref="formRef" :model="newZKdesign" :rules="rules"
                     label-width="120px" class="demo-ruleForm">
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

              <el-form-item label="钻孔性质" prop="boreholeProperty">
                <el-select v-model="newZKdesign.boreholeProperty" placeholder="请选择">

                  <el-option v-for="item in bore_property" :key="item.value" :label="item.label"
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
              <el-form-item label="孔口直径" prop="holeDiameter">
                <el-input-number style="width: 100%" v-model="newZKdesign.holeDiameter"
                                 :controls="false"></el-input-number>
              </el-form-item>
              <el-form-item label="技术要求" prop="boreRequireText">
                <el-input type="textarea" v-model="newZKdesign.boreRequireText"></el-input>
              </el-form-item>
              <el-form-item v-if="MultiPoint" label="里程" prop="stationName">
                <el-input v-model="newZKdesign.stationName"></el-input>
              </el-form-item>
              <!-- <el-form-item label="结构物型式" prop="structureType">
          <el-input v-model="newZKdesign.structureType"></el-input>
      </el-form-item> -->
            </el-form>
          </div>
          <template #footer>
            <el-button type="primary" @click="submitForm()">确认</el-button>
            <el-button @click="dialogFormVisible = false">取消</el-button>
          </template>
        </el-dialog>

        <el-dialog title="导入excel"
                   :model-value="uploadFileDilog"
                   draggable
                   center align-center
                   class="zkdesign-excel-dialog"
                   :lock-scroll="false"
                   width="400px" @close="closeUploadDialog">
          <el-alert
              class="coordinate-reference-system-tip"
              :title="coordinateReferenceSystemTip"
              :type="currentEpsg ? 'warning' : 'error'"
              show-icon
              :closable="false"
          />
          <el-upload ref="upload" class="upload-demo" drag multiple accept=".xls,.xlsx"
                     :on-change="handleChange" :on-remove="handleRemove" :auto-upload="false"
                     :file-list="uploadFileList" :limit="1" action="void">
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">将文件拖到此处,或<em>点击上传</em></div>
            <div class="el-upload__tip" slot="tip">只能上传<em>单个</em>excel文件,建议单次数据量不超过500条</div>
          </el-upload>
          <template #footer>
            <el-button type="primary" @click="submitUpload">确 定</el-button>
            <el-button @click="uploadFileDilog = false">取 消</el-button>
          </template>
        </el-dialog>

      </div>
    </div>
    <DrillHoleBatchUpdateDialog v-model:show="updateDrillShow" @confirm="confirmBatchUpdate" />
  </div>
</template>

<script setup>
import ChoseCoordinateSystem from '@/components/ChoseCoordinate.vue';
import useEpsgStore from '@/store/modules/epsg'
import useUserStore from '@/store/modules/user'
import {ElMessage, ElMessageBox} from 'element-plus';
import DrillHoleBatchUpdateDialog from "./DrillHoleBatchUpdateDialog/index.vue"
import {
  getBroeDesign,
  deleteDesign,
  updateDesign,
  uploadDesignExcel,
  addDesign,
  getWorkPoints,
  batchUpdateDesign,
  getBroeDesignLikeBoreholeCode
} from "@/api/project/prepare/drillingdesign.js";

import useProjectStore from '@/store/modules/project';  // 引入Vuex store模块
const MultiPoint = computed(() => {
  //根据项目名称来判断是否多工点
 return  '铁路,地铁,公路,水运'.indexOf(useProjectStore().projectInfo.projectType)!==-1
})
const belongProjectId = useProjectStore().id;
// 使用响应式状态管理查询条件和表单数据
const queryBoreType = ref('');
const queryBoreCode = ref('');
const queryWorkPoint = ref('');
const queryBoreStatus = ref('');
const epsgStore = useEpsgStore();
const currentEpsg = computed(() => epsgStore.getEpsg());
const coordinateReferenceSystemTip = computed(() => {
  return currentEpsg.value
      ? `坐标参考系统：EPSG:${currentEpsg.value}，上传前请先检查设置坐标系`
      : '坐标参考系统未设置，上传前请先检查设置坐标系'
});
const dialogFormVisible = ref(false); // 对话框显示状态
const uploadFileDilog = ref(false); // 文件上传对话框显示状态
const uploadFileList = ref([]); // 上传文件列表
const currentPage = ref(1); // 当前页码
const pageSize = ref(10); // 每页显示条数
const totalNum = ref(0); // 总条数
const tableData = ref([]); // 表格数据
const tableRows = ref([]); // 选中的行数据
const editBoxStatus = ref(''); // 编辑框状态（新增或编辑）
const updateDrillShow = ref(false); // 编辑框状态（新增或编辑）
// 下拉选项的模拟数据
const {proxy} = getCurrentInstance() // 获取组件实例
const {borehole_type, bore_property} = proxy.useDict('borehole_type', 'bore_property'); // 从字典中获取钻孔类型数据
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


// 表单数据的响应式对象
// const newZKdesign = reactive({
//     id: 0,
//     belongProjectId: belongProjectId,
//     boreholeCode: '',
//     boreType: '',
//     boreDepth: 0,
//     epsg: '',
//     coordinateE: 0,
//     coordinateN: 0,
//     boreRequireText: '',
//     boreStatus: 0,
//     isFrozen: 0,
//     boreCreator: '',
//     stationName: '',
//     structureType: '',

// });

const initialAddZKdesign = {
  id: null,
  belongProjectId: belongProjectId,
  boreholeCode: '',
  boreType: '',
  boreholeProperty: '',
  boreDepth: 0,
  holeDiameter: 0,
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

function exportBoreDesign() {
  proxy.download("borehole-design/export", {
    ...queryParams,
    belongProjectId: belongProjectId
  }, `钻孔设计表_${new Date().getTime()}.xlsx`);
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

// 处理分页大小变更的函数
const handleSizeChange = (newSize) => {
  pageSize.value = newSize
  getBroeDesignList();
};

// 处理当前页码变更的函数
const currentChange = (newCurrentPage) => {
  currentPage.value = newCurrentPage
  getBroeDesignList();
};

// 数据获取函数
const getBroeDesignList = () => {
  getBroeDesignLikeBoreholeCode({
    pageSize: pageSize.value,
    pageNum: currentPage.value,
    belongProjectId: belongProjectId,
    boreType: queryBoreType.value,
    boreholeCode: queryBoreCode.value,
    boreStatus: queryBoreStatus.value,
    stationName: queryWorkPoint.value,
  }).then((res) => {
    tableData.value = res.rows
    totalNum.value = res.total
  }).catch((err) => {
  })
}

// 打开添加钻孔设计的对话框
const openAddBoreDesign = () => {
  editBoxStatus.value = 'add'; // 设置状态为添加
  dialogFormVisible.value = true; // 打开对话框
  // 初始化表单数据
  addZKdesign.boreStatus = 0;
  addZKdesign.isFrozen = 0;
  addZKdesign.epsg = useEpsgStore().getEpsg();
  addZKdesign.boreCreator = useUserStore().name;
  Object.assign(newZKdesign, addZKdesign);
  console.log(newZKdesign)
};

const editDillHoleBatch = ()=>{
  // 验证用户是否选择了钻孔
  if (tableRows.value.length === 0) {
    ElMessage.warning('请先选择要编辑的钻孔记录');
    return;
  }
  updateDrillShow.value = true;
  console.log('选中的钻孔ID:', tableRows.value);
  // TODO: 在这里添加批量编辑的逻辑
}

// 批量删除设计的函数
const batchDeleteDesign = () => {
  ElMessageBox.confirm('确认删除所选记录吗?', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const formData = new FormData();
    formData.append("ids", tableRows.value);
    deleteDesign(formData).then(responses => {
      ElMessage.success('删除完毕');
      // 重新获取更新后的列表
      getBroeDesignList();
    }).catch(error => {
      // 如果至少一个请求失败了
      ElMessage.error('删除失败');
    });
  }).catch(() => {
    ElMessage({
      type: 'info',
      message: '已取消删除'
    });
  });
};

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
  if (currentEpsg.value == null || currentEpsg.value == '') {
    ElMessage.error("上传前请先检查设置坐标系");
    return;
  }
  console.log('正在上传文件:', uploadFileList.value);
  let paramFormData = new FormData();
  let file = uploadFileList.value[0];
  paramFormData.append("file", file.raw);
  paramFormData.append("belongProjectId", belongProjectId);
  paramFormData.append("epsg", currentEpsg.value);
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
// changeBoreDesign 函数用于处理表格行的编辑
const changeBoreDesign = (row) => {
  editBoxStatus.value = 'update'
  dialogFormVisible.value = true;
  console.log(row);
  Object.keys(newZKdesign).forEach(key => {
    newZKdesign[key] = row[key] !== undefined ? row[key] : newZKdesign[key];
  });
}

// 验证规则
const rules = reactive({
  boreholeCode: [
    {required: true, message: '请输入钻孔编号', trigger: 'blur'}
  ],
  boreType: [
    {required: true, message: '请选择钻孔类型'}
  ],
  boreholeProperty: [
    {required: true, message: '请选择钻孔性质'}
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
      } else if (editBoxStatus.value == 'update') {
        updateDesign(newZKdesign)
            .then(res => {
              ElMessage.success(res.msg);
              getBroeDesignList();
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
  // 根据项目类型下载不同模版
  let params = {
    projectType: useProjectStore().projectInfo.projectType
  }

  proxy.download("/borehole-design/template", params, `钻孔设计模板_${new Date().getTime()}.xlsx`);
}

const confirmBatchUpdate = (data)=>{
  console.log('批量修改钻孔属性',data.updateData)
  console.log('批量修改钻孔Ids',tableRows.value)
  console.log('批量修改钻孔项目Id',useProjectStore().id)
  let params = {
    updateData:data.updateData,
    projectId: useProjectStore().id,
    drillHoleIds:tableRows.value
  }
  batchUpdateDesign(params)
      .then(res => {
        if(res.code === 200) {
          ElMessage.success('更新成功');
          getBroeDesignList();
        }
      })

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
  align-self: flex-end;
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
  width: 100%;
  display: flex;

  align-items: center;

  // justify-content: space-between;

}

.single-top-handle-left {
  margin-left: 15px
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
  height: 100%;
}

/* 页码置于全局不起效 只有内部起效 */
.uk_pagination ::deep(.el-pagination .el-pager .active) {
  color: #fd8f40;
}

.uk_pagination ::deep(.el-pagination) {
  display: flex;
  align-items: center;
  justify-content: center;

  margin-top: 12px;
  margin-right: 5px;

  /* width: 216px; */
  /* height: 37px; */

  background: #f5f7fa;
  border-radius: 49px 49px 49px 49px;
}

.uk_pagination ::deep(.el-pagination button,
    ul,
    button) {
  background: transparent;
}

.uk_pagination ::deep(.el-pagination .el-pager li) {
  background: transparent;
}

.uk_pagination ::deep(.el-pagination .el-pagination__sizes .el-select .el-input input) {
  background: transparent;
  border: none;

  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  line-height: 16px;
  -webkit-background-clip: text;
}

.uk_pagination ::deep(.el-pagination .el-pagination__sizes .el-select .el-input .el-select__caret::before) {
  /*content: "\e78f"*/
  content: "";
  background: url(../../../../../assets/images/PolygonGray.png) no-repeat;
  position: absolute;
  width: 10px;
  height: 10px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

/* 页码收尾 */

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
  background: url(../../../../assets/images/icon/edit-gray.png) no-repeat;
}

.delete-in-row {
  height: 30px;
  background: url(../../../../assets/images/icon/delete-gray.png) no-repeat;
}

.image-in-row {
  height: 30px;
  background: url(../../../../assets/image/icon/image-gray.png) no-repeat;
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
.pagination-container {
  margin-top: 0px;
}

.uk_no_split__pagination_table{
  height: calc(100% - 46px - 72px) ;
}

.uk_no_split__pagination_table_div {
  margin-top: 0px;

}

.uk_no_split__pagination_table {
  flex: 1;
  margin-top: 10px;
  // overflow: auto;
  height: calc(100% - 46px - 72px - 10px) ;
}
:deep(.new-zkdesign-dialog){
  border-radius: 12px;
}
:deep(.zkdesign-excel-dialog){
  border-radius: 12px;
}

.coordinate-reference-system-tip {
  margin-bottom: 12px;
  text-align: left;
}

.type-select{
  width: 150px;
}

</style>
