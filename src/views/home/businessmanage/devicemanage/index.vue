<template>
<div class="device-info">
  <div class="device-info-container">
<!--    <div class="device-info-header">-->
<!--      <div class="device-info-header-title">-->
<!--        设备管理-->
<!--      </div>-->
<!--    </div>-->
    <div class="device-info-content">
      <div class="device-info-condition" v-show="showSearch">
        <el-form :model="queryParams" ref="queryRef" :inline="true" >
          <el-form-item label="设备类型" prop="deviceType">
            <el-select v-model="queryParams.deviceType" @change="handleQuery" placeholder="设备类型" clearable style="width: 200px">
              <el-option
                  v-for="dict in uk_device_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="设备名称" prop="deviceName">
            <el-input
                v-model="queryParams.deviceName"
                placeholder="请输入设备名称"
                clearable
                style="width: 200px"
                @change="handleQuery"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" v-hasPermi="['device:device:list']" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="device-info-condition">
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
                type="primary"
                plain
                v-hasPermi="['device:device:add']"
                icon="Plus"
                @click="handleAdd"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                type="success"
                plain
                icon="Edit"
                v-hasPermi="['device:device:edit']"
                :disabled="single"
                @click="handleUpdate"
            >修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                type="danger"
                plain
                icon="Delete"
                v-hasPermi="['device:device:remove']"
                :disabled="multiple"
                @click="handleDelete"
            >删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                type="warning"
                plain
                icon="Download"
                v-hasPermi="['device:device:export']"
                @click="handleExport"
            >导出</el-button>
          </el-col>
          <right-toolbar  v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>

        </el-row>
      </div>

      <el-table class="device-info-table" v-loading="loading" :data="deviceList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="设备名称" align="center" prop="deviceName" />
        <el-table-column label="管理编号" align="center" prop="deviceCode" />
        <el-table-column label="设备类型" align="center" prop="deviceType" >
          <template #default="scope">
            <span>{{ getDeviceType(scope.row.deviceType)}}</span>
          </template>
        </el-table-column>
        <el-table-column label="设备制造商" align="center" width="200" show-overflow-tooltip  prop="manufacturer" />
        <el-table-column label="设备状态" align="center" prop="deviceStatus" />
        <el-table-column label="设备备注" align="center" show-overflow-tooltip  prop="deviceRemark" />
        <el-table-column label="购入日期" align="center" prop="purchaseDate" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.purchaseDate,'{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
<!--            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">修改</el-button>-->
<!--            <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" >删除</el-button>-->
           <div class="operation-buttons">
             <el-tooltip class="item" effect="dark" content="编辑" placement="top">
               <i class="el-icon-my-edit" v-hasPermi="['device:device:edit']"  @click="handleUpdate(scope.row)"></i>
             </el-tooltip>
             <el-tooltip class="item" effect="dark" content="删除" placement="top">
               <i class="el-icon-my-delete" v-hasPermi="['device:device:remove']" @click="handleDelete(scope.row)"></i>
             </el-tooltip>
           </div>


          </template>
        </el-table-column>
      </el-table>

      <pagination
          :pagerCount="5"
          style="height: 5%"
          v-show="total > 0"
          :total="total"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          @pagination="getList"/>
      
    </div>
  </div>
  <!-- 添加或修改岗位对话框 -->
  <el-dialog :title="title"
             v-model="open"
             draggable
             @closed="handleTempData"
             center align-center
             class="new-device-dialog"
             :lock-scroll="false">

    <el-form style="overflow: auto" :model="form" :rules="rules" ref="deviceRef" label-width="100px"
             >
      <el-row>
        <el-col :span="12">
          <el-form-item label="设备名称" prop="deviceName">
            <el-input v-model="form.deviceName" ></el-input> </el-form-item></el-col>
        <el-col :span="12">
          <el-form-item label="设备类型" prop="deviceType" style="text-align: left">
            <el-select v-model="form.deviceType"  placeholder="请选择一设备类型">
              <el-option v-for="item in uk_device_type" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select> </el-form-item></el-col>
      </el-row>


      <el-row>
        <el-col :span="12">
          <el-form-item label="设备编码" prop="deviceCode">
            <el-input v-model="form.deviceCode" ></el-input> </el-form-item></el-col>
        <el-col :span="12">
          <el-form-item label="设备厂商" prop="manufacturer">
            <el-input v-model="form.manufacturer" ></el-input> </el-form-item></el-col>
      </el-row>

      <el-row>
        <el-col :span="12">


          <el-form-item label="购买时间" prop="projectPlanStartTime">
            <el-date-picker  type="date" value-format="YYYY-MM-DD" format="YYYY/MM/DD" placeholder="选择日期"
                            v-model="form.purchaseDate" style="width: 100%"></el-date-picker>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="设备状态" prop="deviceStatus" style="text-align: left">
            <el-select v-model="form.deviceStatus"  placeholder="请选择设备状态">
              <el-option v-for="item in uk_device_status" :key="item.value" :label="item.label"
                         :value="item.value">
              </el-option>
            </el-select> </el-form-item></el-col>
      </el-row>


      <el-row>
        <el-col :span="12">
          <el-form-item label="备注" prop="deviceRemark">
            <el-input type="textarea" v-model="form.deviceRemark" ></el-input> </el-form-item></el-col>
        <el-col :span="12"> </el-col>
      </el-row>
    </el-form>
    <template #footer>
        <el-button @click="reset()">重置</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>

    </template>
  </el-dialog>
</div>
</template>

<script setup>
import usePermissionStore from '@/store/modules/permission'
import useUserStore from '@/store/modules/user'
import useProjectStore from '@/store/modules/project'
import {listDevice,getDevice,addDevice,updateDevice,delDevice} from '@/api/home/businessmanage/device'
const { proxy } = getCurrentInstance()
const permissionStore = usePermissionStore()
const userStore = useUserStore()

const deviceList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const modify = ref(false);
let updateData = {}
let addData = {}

const data = reactive({
  form: {
    id: undefined,
    deviceName: undefined,
    deviceCode: undefined,
    deviceType: '',
    purchaseDate: '',
    manufacturer: '',
    deviceStatus: '',
    deviceRemark: '',
  },
  queryParams: {
    deviceName:'',
    deviceType:'',
    pageNum: 1,
    pageSize: 10,
  },
  rules: {
    deviceName: [
      { required: true, message: '请输入设备名称', trigger: 'blur' },
      { min: 3, max: 20, message: '长度在 3 到 20个字符', trigger: 'blur' }
    ],
    deviceCode: [
      { required: true, message: '请输入设备编号', trigger: 'blur' },
      { min: 3, max: 20, message: '长度在 3 到 20个字符', trigger: 'blur' }
    ],
    deviceType: [
      { required: true, message: '请选择设备类别', trigger: 'change' }
    ],

  }
});

const { queryParams, form, rules } = toRefs(data);

// const deptId = ref(userStore.deptId)


const { uk_device_type } = proxy.useDict("uk_device_type")
const { uk_device_status } = proxy.useDict("uk_device_status")




const  company = ref({
  id: -1,
  name: "",
  uscCode: "",
  belongUser: -1
})


onMounted(()=>{
  getList()
})

function getDeviceType(value){
  // 返回匹配的元素
  return uk_device_type.value.filter(item => item.value == value)==null?'' : uk_device_type.value.filter(item => item.value == value)[0].label

}

/** 查询岗位列表 */
function getList() {
  loading.value = true;
  listDevice(queryParams.value).then(response => {
    deviceList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}
/** 取消按钮 */
function cancel() {
  open.value = false;
  reset();
}
/** 表单重置 */
function reset() {
  if(modify.value){
    form.value = JSON.parse(JSON.stringify(updateData))
  } else {
    if(addData){
      form.value = JSON.parse(JSON.stringify(addData))
      addData = null
    } else {
      form.value = {
        id: undefined,
        deviceName: undefined,
        deviceCode: undefined,
        purchaseDate: undefined,
        deviceType: '',
        manufacturer: '',
        deviceStatus: '',
        deviceRemark: '',
      };
      proxy.resetForm("deviceRef");
    }
  }
}

//关闭时处理临时输入数据
function handleTempData(){
  if(modify.value){

  } else {
    addData = JSON.parse(JSON.stringify(form.value))
  }
}
/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}
/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}
/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}
/** 新增按钮操作 */
function handleAdd() {
  modify.value = false
  reset();
  open.value = true;
  title.value = "添加设备";
}
/** 修改按钮操作 */
function handleUpdate(row) {
  modify.value = true
  updateData = JSON.parse(JSON.stringify(row))
  reset();
  const deviceId = row.id || ids.value;
  getDevice(deviceId).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "更新设备";
  });
}
/** 提交按钮 */
function submitForm() {
  proxy.$refs["deviceRef"].validate(valid => {
    if (valid) {
      if (form.value.id != undefined) {
        updateDevice(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addDevice(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}
/** 删除按钮操作 */
function handleDelete(row) {
  const deviceIds = row.id || ids.value;
  if(row.id){
    proxy.$modal.confirm('是否确认删除设备"' + row.deviceName + '"的数据项？').then(function() {
      return delDevice(deviceIds);
    }).then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
    }).catch(() => {});
  } else {
    proxy.$modal.confirm('是否确认删除设备id为"' + deviceIds + '"的数据项？').then(function() {
      return delDevice(deviceIds);
    }).then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
    }).catch(() => {});
  }

}
/** 导出按钮操作 */
function handleExport() {
  proxy.download("device/device/export", {
    ...queryParams.value
  }, `设备_${new Date().getTime()}.xlsx`);
}


</script>

<style scoped lang="scss">
.device-info{
  width:100%;
  height: 100%;
  //min-width: 1280px;
  //min-height: 720px;
  display: flex;
  flex-direction: column;
  padding: 14px;
  overflow: auto;
  //border-radius: 20px 20px 20px 20px;
  background: #f5f7fa ;
  cursor: default;
}
.device-info-container{
  width: 100%;
  height: 100%;
  background: white;
  border-radius: 20px 20px 20px 20px;
  display: flex;
  flex-direction: column;
}

.device-info-header{
  height: 10%;
  width: 100%;
  display: flex;
  flex-direction: row;
  justify-content: start;
  align-items: center;
}

.device-info-header-title{
  //margin-top: 4%;
  margin-left: 2%;
  text-align: left;
  font-size: 20px;
  font-weight: 800;
  color: #353535;
  -webkit-background-clip: text;
}

.device-info-content{
  padding-top: 20px;
  height: calc(100% - 20px);
  width: 100%;
  display: flex;
  flex-direction: column;
  //border-top: 1px solid rgba(53, 53, 53, .1);
}

.device-info-condition{
  padding-left: 1%;
  padding-right: 1%;
  padding-top: 1%;
  padding-bottom: 1%;
  width: 100%;
  height: 10%;
  display: flex;
  flex-direction: row;
  justify-content: start;
  align-content: center;

}

.device-info-condition-item{
  margin-left: 1%;
  margin-right: 1%;
  vertical-align: middle ;
  font-size: 14px;
  height: 100%;
  font-weight: 500;
  color: #353535;
  display: flex;
  flex-direction: row;
  align-content: center;
  justify-content: center;
}
.device-info-condition-item div{
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-left: 2px;
}

.primary-button {
  float: right;
  border: none;
  margin-right: 20px;
  width: 72px;
  height: 28px;
  background: linear-gradient(90deg, #fd6c40 0%, #fd8f40 100%);
  box-shadow: inset 0px 4px 4px 0px #ffa78c;
  border-radius: 4px 4px 4px 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 500;
  color: #ffffff;
  line-height: 16px;
  opacity: 1;
}


.device-info-table {
  width: 100%;
  height: 75%;
}

.device-info-table :deep(.el-table__header-wrapper) table tr th div {
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 0.5;
  /* -webkit-text-fill-color: transparent; */
}

.device-info-table :deep(.el-table__header-wrapper) table tr {
  height: 36px;
}

.device-info-table :deep(.el-table__body-wrapper) table tr {
  height: 64px;
}

.device-info-table :deep(.el-table__body-wrapper) table tr td div {
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
  /* -webkit-text-fill-color: transparent; */
}

.device-info-table :deep(.el-table__body-wrapper) table .current-row td div {
  text-align: center;
  font-size: 14px;
  font-weight: 800;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
}

/* 项目名称下划线 */
.table-project-name:hover,
.device-info-table :deep(.el-table__body-wrapper)  table .current-row .table-project-name {
  width: fit-content;
  font-size: 14px;
  font-weight: 800;
  color: #fd6c40;
  border-bottom: 2px solid #fd6c40;
  padding-bottom: 3px;
}

.device-info-content :deep(.el-table__header-wrapper) table tr {
  background: #f5f7fa;
}

.device-info-content :deep(.el-table__header-wrapper) table tr th {
  height: 48px;
  padding: 0px;
  text-align: center;
  font-size: 14px;
  font-weight: bold;
  color: rgba(3, 2, 41, 0.5);
  line-height: 16px;
  -webkit-background-clip: text;

  border: none;
}

.device-info-content :deep( .el-table__header-wrapper)  table tr th div {
  height: 24px;
  margin: 12px 0px;
  border-right: 1px solid #d9d9d9;
}

.device-info-content :deep(.el-table__header-wrapper )  table tr th:nth-child(6) div {
  height: 24px;
  margin: 12px 0px;
  border-right: 0px;
}

:deep(.new-device-dialog){
  border-radius: 12px;
  width: 50%;
}

.operation-buttons {
  width: 100%;
  display: flex;
  align-content: center;
  justify-content: space-around;
}
//弹框样式
:deep(.el-dialog__body){
  padding: 15px calc(var(--el-dialog-padding-primary) + 1px);
  animation: scale 0.32s ease ; // 动画
  @keyframes scale {
    0% {
      opacity: 0;
      transform: scale3d(0, 0, 0);
    }
    30% {
      opacity: 0.3;
      transform: scale3d(0, 0.3, 0.3);
    }
    60% {
      opacity: 0.6;
      transform: scale3d(0, 0.6, 0.6);
    }
    100% {
      opacity: 1;
      transform: scale3d(1, 1, 1);
    }
  }
}

</style>