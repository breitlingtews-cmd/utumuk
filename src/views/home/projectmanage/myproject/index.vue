<template>
<!--<div @click="jumpToProjectInfo" style="width: 100px;height: 100px;background: #48D1CC">我的项目</div>-->
  <div class="main-home">
    <div class="single-main">
<!--      <div class="project-info-header">-->
<!--        <div class="project-info-header-title">-->
<!--          我的项目-->
<!--        </div>-->
<!--      </div>-->

      <div class="project-info-content">
        <div class="project-info-condition" >
          <el-form class="project-query-form" :model="queryProject" ref="queryRef" :inline="true" >
            <el-form-item label="项目状态" >
              <el-select  popper-class="select-popper"
                          clearable
                          v-model="queryProject.projectStage" placeholder="请选择"
                          @change="list">
                <el-option v-for="item in uk_project_status" :key="item.value" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="项目类型" >
              <el-select  popper-class="select-popper"
                          clearable
                          v-model="queryProject.projectType" placeholder="请选择"
                          @change="list">
                <el-option v-for="item in uk_project_type" :key="item.value" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="项目名称">
              <el-input @change="list" v-model="queryProject.projectName"  style="width: 60%;"></el-input>
            </el-form-item>
          </el-form>
          <div class="new-project-btn">
            <el-button type="primary" icon="Plus"   v-hasPermi="['project:project:add']"   style="float: right;margin-right: 25px" @click="newProjectShow = true">新建</el-button>
          </div>
        </div>

                <div class="uk_no_split__pagination_table">
                  <el-table :data="tableData" v-loading="loading" stripe>
                    <el-table-column align="center" prop="projectCode" label="项目编号" width="180">
                    </el-table-column>
                    <el-table-column align="center" prop="projectImageUrl" label="缩略图
                    " width="150">
                      <template #default="scope">
                        <div style="text-align: center; width: 100%">
                          <el-image style="width: 32px; height: 32px" :src="scope.row.projectImageUrl">
                          </el-image>
                        </div>
                      </template>
                    </el-table-column>
                    <el-table-column align="center" min-width="180" label="项目名称">

                      <template #default="scope">
                        <p @click="enterProject(scope.row)" class="projectNameTtile">
                          {{ scope.row.projectName }}
                        </p>
                      </template>
                    </el-table-column>

                    <el-table-column align="center" min-width="180" label="合同名称">
                      <template #default="scope">
                        <p  class="projectNameTtile">
                          {{ scope.row.contractName&&scope.row.contractItem?`${scope.row.contractName}-${scope.row.contractItem}`:scope.row.contractName }}
                        </p>
                      </template>
                    </el-table-column>

                    <el-table-column align="center" prop="projectArea" label="所在区域" width="200">
                    </el-table-column>
                    <el-table-column align="center" prop="projectType" label="项目类型" width="200">
                    </el-table-column>
                    <el-table-column align="center" prop="specialtyLeaderName" label="专业负责人" width="140">
                    </el-table-column>
                    <el-table-column align="center" prop="siteLeaderName" label="现场负责人" width="140">
                    </el-table-column>
                    <!-- el-icon-position -->
                    <el-table-column align="center" label="操作" width="210">

                      <template #default="scope">
                        <div class="operation-buttons">
                          <el-tooltip class="item" effect="dark" content="进入项目" placement="top">
                            <i class="el-icon-my-enter" @click="enterProject(scope.row)"></i>
                          </el-tooltip>
                          <el-tooltip class="item" effect="dark" content="修改项目" placement="top">
                            <i class="el-icon-my-edit" v-hasPermi="['project:project:edit']"   @click="modifyProject(scope.row)"></i>
                          </el-tooltip>
                          <el-tooltip class="item" effect="dark" content="匹配合同" placement="top">
                            <i class="el-icon-my-contract" @click="matchContract(scope.row)"></i>
                          </el-tooltip>
                          <el-tooltip class="item" effect="dark" content="删除项目" placement="top">
                            <i class="el-icon-my-delete" v-hasPermi="['project:project:add']"  @click="deleteProject(scope.row)"></i>
                          </el-tooltip>
                        </div>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>

        <pagination
            style="height: 5%"
            :pagerCount="5"
            v-show="totalNum > 0"
            :total="totalNum"
            v-model:page="queryProject.pageNum"
            v-model:limit="queryProject.pageSize"
            @pagination="list"/>
      </div>

      <!-- 修改合同匹配弹框 -->
      <el-dialog
        v-model="contractDialogVisible"
        :title="`当前项目 - ${currentProject?.projectName || ''}`"
        width="50%"
        draggable
        :close-on-click-modal="false"
        class="contract-dialog"
      >
        <!-- 添加合同查询条件 -->
        <div class="contract-query-form">
          <el-form :model="contractQuery" ref="contractQueryRef" :inline="true">
            <el-form-item label="合同编号">
              <el-input 
                v-model="contractQuery.contractCode" 
                placeholder="请输入合同编号"
                clearable
                @keyup.enter="getContractList"
              />
            </el-form-item>
            <el-form-item label="合同名称">
              <el-input 
                v-model="contractQuery.contractName" 
                placeholder="请输入合同名称"
                clearable
                @keyup.enter="getContractList"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="getContractList">查询</el-button>
              <el-button @click="resetContractQuery">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="contract-dialog-content">
          <div class="table-container">
            <el-table 
              :data="contractList" 
              v-loading="contractLoading" 
              stripe
              height="400"
              highlight-current-row
              @current-change="handleContractSelect">
              <el-table-column type="radio" label="匹配" align="center" width="72">
                <template #default="scope">
                  <el-radio 
                    v-model="selectedContract" 
                    :label="scope.row"
                  >&nbsp;</el-radio>
                </template>
              </el-table-column>
              <el-table-column prop="contractCode" label="合同编号" align="center">
              </el-table-column>
              <el-table-column prop="contractName" label="合同名称" align="center">
              </el-table-column>
              <el-table-column prop="projectName" label="项目名称" align="center">
              </el-table-column>
              <el-table-column prop="customer" label="客户信息" align="center">
              </el-table-column>
            </el-table>
          </div>
          
          <div class="contract-pagination">
            <pagination
              :pagerCount="5"
              v-show="contractTotal > 0"
              :total="contractTotal"
              v-model:page="contractQuery.pageNum"
              v-model:limit="contractQuery.pageSize"
              @pagination="getContractList"
            />
          </div>
        </div>
        
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="contractDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="confirmContract">确认</el-button>
          </span>
        </template>
      </el-dialog>

      <!-- 添加确认弹框 -->
      <el-dialog
        v-model="confirmDialogVisible"
        title="确认合同信息"
        width="30%"
        draggable
        :close-on-click-modal="false"
        class="confirm-dialog"
      >
        <el-form :model="confirmForm" label-width="100px">
          <el-form-item label="匹配项目">
            <span>{{ currentProject?.projectName || '' }}</span>
          </el-form-item>
          <el-form-item label="合同名称">
            <span>{{ selectedContract?.contractName || '' }}</span>
          </el-form-item>
          <el-form-item label="合同编号">
            <span>{{ selectedContract?.contractCode || '' }}</span>
          </el-form-item>
          <el-form-item label="分项名称">
            <el-input 
              v-model="confirmForm.contractItem" 
              placeholder="请输入分项名称（选填）"
              clearable
            />
          </el-form-item>
        </el-form>
        
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="confirmDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleConfirmSubmit">确认</el-button>
          </span>
        </template>
      </el-dialog>

    </div>
    <NewProject v-model:show="newProjectShow"  @refresh="list" />
    <ModifyProject v-model:show="modifyProjectShow" :data="modifyProjectData"  @refresh="list" />
  </div>


</template>

<script setup>
import usePermissionStore from '@/store/modules/permission'
import useUserStore from '@/store/modules/user'
import useProjectStore from '@/store/modules/project'
import {listProject,delProject,addProject,updateProject} from "@/api/home/projectmanage/myproject"
import { getKCContracts } from "@/api/project/projectinfo"
import NewProject from './NewProject'
import ModifyProject from './ModifyProject'


const { proxy } = getCurrentInstance()
const { uk_project_type } = proxy.useDict("uk_project_type")
const { uk_project_status } = proxy.useDict("uk_project_status")


const permissionStore = usePermissionStore()
const userStore = useUserStore()
const projectStore = useProjectStore()
const router = useRouter()

const dialogFormVisible = ref(false)
const innerVisible = ref(false)
const newProjectShow = ref(false)
const modifyProjectShow = ref(false)
const modifyProjectData = ref(null)

const imageUrl = ref('')

const ids = ref()

const queryProject = ref({
  projectName: '',
  projectType: '',
  projectStage: '',
  coProjectQuery: false,
  userId: userStore.id,
  orderByColumn: 'createTime',
  isAsc: 'desc',
  pageNum: 1,
  pageSize: 20,
})

const totalNum = ref(0)

const tableData = ref([])

const loading = ref(true);

// 合同相关数据
const contractDialogVisible = ref(false)
const contractList = ref([])
const contractLoading = ref(false)
const contractTotal = ref(0)
const currentProject = ref(null)

// 合同查询参数
const contractQuery = ref({
  pageNum: 1,
  pageSize: 10,
  contractName: '',
  contractCode: ''
})

// 添加选中合同数据
const selectedContract = ref(null)

// 添加确认弹框相关数据
const confirmDialogVisible = ref(false)
const confirmForm = ref({
  contractItem: ''
})

onMounted(() => {
  list()
  // rest写法拼接全部
  // uk_project_type.value = [uk_project_type.value,{label:'全部',value:''}]
  // // uk_project_type.value = uk_project_type.value.unshift({label:'全部',value:''})
  // uk_project_status.value= uk_project_status.value.unshift({label:'全部',value:''})

})


function handleSizeChange(){
 list()
}


function currentChange(){
list()
}

// 修改项目
function modifyProject(project){
  console.log('修改项目',project)
  modifyProjectData.value = JSON.parse(JSON.stringify(project))
  modifyProjectShow.value = true

}

/**
 * 进入项目
 * @param row
 */
function enterProject(row){

  // console.log('进入项目',row)
  projectStore.id = row.id
  projectStore.setProjectInfo(row)
  console.log('-------进入项目信息-------',projectStore.projectInfo)
  jumpToProjectInfo()
}
function jumpToProjectInfo() {
  router.push('/project')
}


/**
 * 删除项目
 * @param row
 */
function deleteProject(row){

  const ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除项目编号为"' + row.projectCode + '"的数据项？').then(function() {
     delProject(ids).then(res => {
       if(res.code == 200){
         list();
         proxy.$modal.msgSuccess("删除成功");
       } else {
         list();
         proxy.$modal.msgError("删除失败");
       }
     })
  })
}

/**
 * 重置合同查询条件
 */
function resetContractQuery() {
  contractQuery.value = {
    pageNum: 1,
    pageSize: 10,
    contractName: '',
    contractCode: ''
  }
  getContractList()
}

/**
 * 匹配合同
 * @param row
 */
function matchContract(row) {
  currentProject.value = row
  contractDialogVisible.value = true
  // 重置查询参数
  resetContractQuery()
}

/**
 * 获取合同列表
 */
function getContractList() {
  contractLoading.value = true
  getKCContracts({
    pageNum: contractQuery.value.pageNum,
    pageSize: contractQuery.value.pageSize,
    contractCode: contractQuery.value.contractCode,
    contractName: contractQuery.value.contractName
  }).then(res => {
    if (res.code === 200 && res.data) {
      // 转换返回的数据结构
      const dataList = res.data.list || []
      contractList.value = dataList.map(item => ({
        contractCode: item.contractCode || '',
        contractName: item.projectName || '', // 使用项目名称作为合同名称
        contractID: item.contractID || '', 
        customer: item.customer || '',
        projectCode: item.projectCode || '',
        projectName: item.projectName || '', // 添加项目名称字段
        projectID: item.projectID || '', // 添加项目ID
        aid: item.aid || '' // 添加aid字段
      }))
      contractTotal.value = res.data.total || 0
    } else {
      contractList.value = []
      contractTotal.value = 0
      proxy.$message.error(res.msg || '获取合同列表失败')
    }
    contractLoading.value = false
  }).catch(() => {
    contractList.value = []
    contractTotal.value = 0
    contractLoading.value = false
    proxy.$message.error('获取合同列表失败')
  })
}

/**
 * 处理合同选择
 * @param row
 */
function handleContractSelect(row) {
  selectedContract.value = row
}

/**
 * 确认选择合同
 */
function confirmContract() {
  if (!selectedContract.value) {
    proxy.$message.warning('请选择合同')
    return
  }
  confirmDialogVisible.value = true
}

/**
 * 处理确认提交
 * 更新项目合同匹配信息
 */
function handleConfirmSubmit() {
  console.log('合同信息：', {
    contractName: selectedContract.value.contractName,
    contractCode: selectedContract.value.contractCode,
    contractItem: confirmForm.value.contractItem,
    projectId: currentProject.value.id
  })
  let obj = {
    ...currentProject.value,
    id: currentProject.value.id,
    projectCode: selectedContract.value.contractCode,
    extraParams:{
      contractName: selectedContract.value.contractName,
      contractItem: confirmForm.value.contractItem,
    },

  }
  console.log('最后更新的项目',obj)
  updateProject(obj).then(res => {
    if(res.code ==200){
      confirmDialogVisible.value = false
      contractDialogVisible.value = false
      proxy.$message.success('合同匹配成功')
      // 刷新项目列表
      list()
    } else {
      proxy.$message.error('合同已匹配或分项名已存在')
    }
  })
}

/**
 * 查询项目
 */
function list(){
  loading.value = true;
  listProject(queryProject.value).then(res => {
    console.log('返回',res)
    if(res.code == 200){
      tableData.value = res.rows
      totalNum.value = res.total
      loading.value = false;
    }

  })
}


</script>

<style scoped lang="scss">

//.main-home {
//
//  width: 100%;
//  margin-top:10px;
//  height: calc(100% - 20px);
//  //height: 100% ;
//  min-width: 1280px;
//  min-height: 720px;
//  overflow: auto;
//  border-radius: 20px 20px 20px 20px;
//  background: #F5F7FA;
//
//}

.main-home{
  width:100%;
  height: 100%;
  //min-width: 1280px;
  //min-height: 720px;
  display: flex;
  min-width: 1068px;
  flex-direction: column;
  padding: 14px;
  overflow: auto;
  //border-radius: 20px 20px 20px 20px;
  background: #f5f7fa ;
  cursor: default;
}

.single-main {
  //margin: 13px;
  //width: calc(100% - 26px);
  //height: calc(100% - 46px);
  //min-width: calc(1280px - 26px);
  //min-height: calc(720px - 26px);
  //overflow: auto;
  //border-radius: 20px 20px 20px 20px;
  //box-shadow: 0 0 17px 0 rgba(0,0,0,0.07);
  //background: #FFF
  width: 100%;
  height: 100%;
  background: white;
  border-radius: 20px 20px 20px 20px;
  display: flex;
  flex-direction: column;
}





.el-card__body {
  padding: 5px;
}


.home-title {
  margin-top: 20px;
  margin-left: 21px;

  float: left;
  width: 80px;
  height: 10%;
  font-size: 20px;
  font-family: PingFang SC-Heavy, PingFang SC;
  font-weight: 800;
  color: #353535;
  line-height: 23px;
  -webkit-background-clip: text;
}



.single-main-line {
  margin-top: calc(20px + 28px + 18px);
  width: 100%;
  height: 1px;
  background: #353535;
  border-radius: 0 0 0 0;
  opacity: 0.1;
}


.single-top-handle {
  width: 100%;
  height: 24px;
  margin-top: 12px;
}

.single-top-handle-left {
  vertical-align: middle ;
  margin-left: 21px;
  float: left;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
}



.uk_no_split__pagination_table {
  width: 100%;
  //min-height: 200px;
  height: 85%;
  /* width: calc(100% - 40px); */
  //min-height: 200px;
  //margin-top: 10px;
  /* margin-left: 20px; */
  /* margin-right: 20px; */
  //margin-bottom: 20px;
  overflow: auto;
}

.el-image__error {
  color: transparent;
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
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #ffffff;
  line-height: 16px;
  opacity: 1;
}

.single-main :deep(.el-table__header-wrapper) table tr {
  background: #f5f7fa;
}

.single-main :deep(.el-table__header-wrapper) table tr th {
  height: 48px;
  padding: 0px;
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: rgba(3, 2, 41, 0.5);
  line-height: 16px;
  -webkit-background-clip: text;

  border: none;
}

.single-main :deep( .el-table__header-wrapper)  table tr th div {
  height: 24px;
  margin: 12px 0px;
  border-right: 1px solid #d9d9d9;
}

.single-main :deep(.el-table__header-wrapper )  table tr th:nth-child(6) div{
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

.projectNameTtile:hover {
  color: #FD6C40;
  cursor: pointer;
}

.uk_no_split__pagination_table :deep(.el-image .el-image__error) {
  color: transparent;
}

.project-info-header{
  height: 10%;
  width: 100%;
  display: flex;
  flex-direction: row;
  justify-content: start;
  align-items: center;
}

.project-info-header-title{
  //margin-top: 4%;
  margin-left: 2%;
  text-align: left;
  font-size: 20px;
  font-family: PingFang SC-Heavy, PingFang SC;
  font-weight: 800;
  color: #353535;
  -webkit-background-clip: text;
}

.project-info-content{
  padding-top: 20px;
  height:calc(100% - 20px);
  width: 100%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  //border-top: 1px solid rgba(53, 53, 53, .1);
}

.project-info-condition{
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

.project-query-form{
  display: flex;
  flex: 0 0 auto;
}
.new-project-btn{
  display: flex;
  flex: 1 1 auto;
  justify-content: flex-end;
}

.project-info-condition-item{
  margin-left: 1%;
  margin-right: 1%;
  vertical-align: middle ;
  font-size: 14px;
  height: 100%;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  display: flex;
  flex-direction: row;
  align-content: center;
  justify-content: center;
}
.project-info-condition-item div{
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-left: 2px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  //margin-top: 20px;
}

:deep(.contract-dialog) {
  border-radius: 15px;
  .el-dialog {
    border-radius: 25px;
    
    .el-dialog__header {
      margin: 0;
      padding: 20px 24px;
      border-bottom: 1px solid #EBEEF5;
    }
    
    .el-dialog__body {
      padding: 20px 24px;
      height: 600px; // 固定高度，使用具体像素值可能更可靠
      max-height: 70vh; // 最大高度限制
    }
    
    .el-dialog__footer {
      padding: 20px 24px;
      border-top: 1px solid #EBEEF5;
    }
  }
}

.contract-dialog-content {
  height: calc(100% - 60px); // 减去查询表单的高度
  display: flex;
  flex-direction: column;
}

.table-container {
  flex: 1;
  overflow: hidden;
  margin-bottom: 15px;
}

.contract-pagination {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
}

// 调整单选框样式
:deep(.el-radio) {
  margin-right: 0;
  margin-bottom: 0;
}

.contract-query-form {
  margin-bottom: 20px;
  
  :deep(.el-form-item) {
    margin-bottom: 0;
  }
  
  :deep(.el-input) {
    width: 200px;
  }
}

:deep(.confirm-dialog) {
  border-radius: 15px;
  .el-dialog {
    border-radius: 25px;
    overflow: hidden;
    
    .el-dialog__header {
      margin: 0;
      padding: 20px 24px;
      border-bottom: 1px solid #EBEEF5;
    }
    
    .el-dialog__body {
      padding: 20px 24px;
    }
    
    .el-dialog__footer {
      padding: 20px 24px;
      border-top: 1px solid #EBEEF5;
    }
  }
}
</style>
