<template>
<div class="outcompanies-info">
  <div class="outcompanies-info-container">
<!--    <div class="outcompanies-info-header">-->
<!--      <div class="outcompanies-info-header-title">-->
<!--        外包管理-->
<!--      </div>-->
<!--    </div>-->
    <div class="outcompanies-info-content">
      <div class="outcompanies-info-condition" v-show="showSearch">
        <el-form :model="queryParams" ref="queryRef" :inline="true" >
          <el-form-item label="公司名称" prop="companyName">
            <el-input
                v-model="queryParams.companyName"
                placeholder="请输入公司名称"
                clearable
                style="width: 200px"
                @change="handleQuery"
                @keyup.enter="handleQuery"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search"  v-hasPermi="['system:outcompanies:list']" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="outcompanies-info-condition">
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
                type="primary"
                plain
                icon="Plus"
                v-hasPermi="['system:outcompanies:add']"
                @click="handleAdd"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                type="success"
                plain
                icon="Edit"
                v-hasPermi="['system:outcompanies:edit']"
                :disabled="single"
                @click="handleUpdate"
            >修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                type="danger"
                plain
                icon="Delete"
                v-hasPermi="['system:outcompanies:remove']"
                :disabled="multiple"
                @click="handleDelete"
            >删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
                type="warning"
                plain
                icon="Download"
                v-hasPermi="['system:outcompanies:export']"
                @click="handleExport"
            >导出</el-button>
          </el-col>
          <right-toolbar  v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>

        </el-row>
      </div>

      <el-table class="outcompanies-info-table" v-loading="loading" :data="outCompanyList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="公司名称" width="150" show-overflow-tooltip align="center" prop="companyName" />
        <el-table-column label="信用代码" width="150" show-overflow-tooltip align="center" prop="creditCode" />
        <el-table-column label="联系人姓名" width="150" show-overflow-tooltip align="center" prop="contactName" />

        <el-table-column label="联系人邮箱" align="center" width="200" show-overflow-tooltip  prop="contactEmail" />
        <el-table-column label="联系电话" align="center" width="180" prop="contactPhone" />
        <el-table-column label="公司地址" align="center" width="200" show-overflow-tooltip  prop="address" />
        <el-table-column label="公司描述或备注" align="center" width="200" show-overflow-tooltip  prop="description" />
        <el-table-column label="成立日期" align="center" prop="establishedDate" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.establishedDate,'{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="210" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
<!--            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">修改</el-button>-->
<!--            <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" >删除</el-button>-->
           <div class="operation-buttons">
             <el-tooltip class="item" effect="dark" content="编辑" placement="top">
               <i class="el-icon-my-edit" v-hasPermi="['system:outcompanies:edit']"  @click="handleUpdate(scope.row)"></i>
             </el-tooltip>
             <el-tooltip class="item" effect="dark" content="删除" placement="top">
               <i class="el-icon-my-delete" v-hasPermi="['system:outcompanies:remove']" @click="handleDelete(scope.row)"></i>
             </el-tooltip>
           </div>


          </template>
        </el-table-column>
      </el-table>

      <pagination
          style="height: 5%"
          :pagerCount="5"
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
             class="new-outCompany-dialog"
             :lock-scroll="false">
    <el-form style="overflow: auto" :rules="rules" :model="form" ref="outCompanyRef" label-width="100px" class="demo-ruleForm">
      <el-row>
        <el-col :span="12">
          <el-form-item label="公司名称" prop="companyName">
            <el-input v-model="form.companyName" ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="信用代码" prop="creditCode">
            <el-input v-model="form.creditCode" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row>
        <el-col :span="12">
          <el-form-item label="联系人姓名" prop="contactName">
            <el-input v-model="form.contactName" ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系人邮箱" prop="contactEmail">
            <el-input v-model="form.contactEmail" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row>
        <el-col :span="12">
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="form.contactPhone" ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="公司地址" prop="address">
            <el-input v-model="form.address" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row>
        <el-col :span="12">
          <el-form-item label="成立日期" prop="establishedDate">
            <el-date-picker  type="date" value-format="YYYY-MM-DD" format="YYYY/MM/DD" placeholder="选择日期"
                            v-model="form.establishedDate" style="width: 100%"></el-date-picker>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="公司描述" prop="description">
            <el-input type="textarea" v-model="form.description" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
        <el-button @click="resetForm('outCompanyRef')">重置</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>

    </template>
  </el-dialog>
</div>
</template>

<script setup>
import usePermissionStore from '@/store/modules/permission'
import useUserStore from '@/store/modules/user'

import {RegularExpression} from '@/utils/regularExpression'
import {listCompanies,getCompanies,addCompanies,updateCompanies,delCompanies} from '@/api/home/businessmanage/outsourcingcompanies'
const { proxy } = getCurrentInstance()
const permissionStore = usePermissionStore()
const userStore = useUserStore()

const outCompanyList = ref([]);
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
    companyName: undefined,
    creditCode: undefined,
    contactName: '',
    contactEmail: '',
    contactPhone: '',
    address: '',
    establishedDate: '',
    description: '',
  },
  queryParams: {
    companyName:'',
    pageNum: 1,
    pageSize: 10,
  },
  rules: {
    companyName: [
      { required: true, message: '请输入公司名称', trigger: 'blur' },
      { min: 3, max: 20, message: '长度在 3 到 20个字符', trigger: 'blur' }
    ],
    creditCode: [
      // { required: true, message: '请输入信用代码', trigger: 'blur' },
      // { min: 3, max: 20, message: '长度在 3 到 20个字符', trigger: 'blur' }
        { required: true, message: '请输入信用代码', trigger: 'blur' },
        { pattern: RegularExpression.uscc, message: '请输入正确的信用代码', trigger: 'blur' }
    ],
    contactPhone: [
      { required: true, message: '请输入联系电话', trigger: 'blur' },
      { pattern: RegularExpression.phone, message: '请输入正确的联系电话', trigger: 'blur' }
    ],
    contactEmail : [
      { required: true, message: '请输入联系人邮箱', trigger: 'blur' },
      { pattern: RegularExpression.email, message: '请输入正确的邮箱地址', trigger: 'blur' }
    ]

  }
});

const { queryParams, form, rules } = toRefs(data);

// const deptId = ref(userStore.deptId)





const  company = ref({
  id: -1,
  name: "",
  uscCode: "",
  belongUser: -1
})


onMounted(()=>{
  getList()
})


/** 查询岗位列表 */
function getList() {
  loading.value = true;
  listCompanies(queryParams.value).then(response => {
    outCompanyList.value = response.rows;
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
        companyName: undefined,
        creditCode: undefined,
        contactName: '',
        contactEmail: '',
        contactPhone: '',
        address: '',
        establishedDate: '',
        description: '',
      };
      proxy.resetForm("outCompanyRef");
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
  title.value = "添加外包公司";
}
/** 修改按钮操作 */
function handleUpdate(row) {
  modify.value = true
  updateData = JSON.parse(JSON.stringify(row))
  reset();
  const deviceId = row.id || ids.value;
  getCompanies(deviceId).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "更新外包公司";
  });
}
/** 提交按钮 */
function submitForm() {
  proxy.$refs["outCompanyRef"].validate(valid => {
    if (valid) {
      if (form.value.id != undefined) {
        updateCompanies(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addCompanies(form.value).then(response => {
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
    proxy.$modal.confirm('是否确认删除外包"' + row.companyName + '"的数据项？').then(function() {
      return delCompanies(deviceIds);
    }).then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
    }).catch(() => {});
  } else {
    proxy.$modal.confirm('是否确认删除外包公司id为"' + deviceIds + '"的数据项？').then(function() {
      return delCompanies(deviceIds);
    }).then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
    }).catch(() => {});
  }

}
/** 导出按钮操作 */
function handleExport() {
  proxy.download("system/outcompanies/export", {
    ...queryParams.value
  }, `外包公司_${new Date().getTime()}.xlsx`);
}


</script>

<style scoped lang="scss">
.outcompanies-info{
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
.outcompanies-info-container{
  width: 100%;
  height: 100%;
  background: white;
  border-radius: 20px 20px 20px 20px;
  display: flex;
  flex-direction: column;
}

.outcompanies-info-header{
  height: 10%;
  width: 100%;
  display: flex;
  flex-direction: row;
  justify-content: start;
  align-items: center;
}

.outcompanies-info-header-title{
  //margin-top: 4%;
  margin-left: 2%;
  text-align: left;
  font-size: 20px;
  font-family: PingFang SC-Heavy, PingFang SC;
  font-weight: 800;
  color: #353535;
  -webkit-background-clip: text;
}

.outcompanies-info-content{
  padding-top: 20px;
  height: calc(100% - 20px);
  width: 100%;
  display: flex;
  flex-direction: column;
  //border-top: 1px solid rgba(53, 53, 53, .1);
}

.outcompanies-info-condition{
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

.outcompanies-info-condition-item{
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
.outcompanies-info-condition-item div{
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


.outcompanies-info-table {
  width: 100%;
  height: 75%;
}

.outcompanies-info-table :deep(.el-table__header-wrapper) table tr th div {
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 0.5;
  /* -webkit-text-fill-color: transparent; */
}

.outcompanies-info-table :deep(.el-table__header-wrapper) table tr {
  height: 36px;
}

.outcompanies-info-table :deep(.el-table__body-wrapper) table tr {
  height: 64px;
}

.outcompanies-info-table :deep(.el-table__body-wrapper) table tr td div {
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
  /* -webkit-text-fill-color: transparent; */
}

.outcompanies-info-table :deep(.el-table__body-wrapper) table .current-row td div {
  text-align: center;
  font-size: 14px;
  font-weight: 800;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
}


.outcompanies-info-content :deep(.el-table__header-wrapper) table tr {
  background: #f5f7fa;
}

.outcompanies-info-content :deep(.el-table__header-wrapper) table tr th {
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

.outcompanies-info-content :deep( .el-table__header-wrapper)  table tr th div {
  height: 24px;
  margin: 12px 0px;
  border-right: 1px solid #d9d9d9;
}

.outcompanies-info-content :deep(.el-table__header-wrapper )  table tr th:nth-child(6) div{
  height: 24px;
  margin: 12px 0px;
  border-right: 0px;
}




:deep(.new-outCompany-dialog){
  border-radius: 12px;
  width: 65%;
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