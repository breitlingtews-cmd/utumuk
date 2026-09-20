<template>

  <div class="handle-title">
    <span>用户搜索</span>
  </div>

    <div class="user-info-condition" v-show="showSearch">
      <el-form :model="queryParams" ref="queryRef" :inline="true" >
        <el-form-item label="搜索条件" prop="searchText">
          <el-input
              v-model="queryParams.searchText"
              placeholder="用户名、真实姓名、手机号码"
              clearable
              style="width: 300px"
              @keyup.enter="handleQuery"
              @change="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="user-info-condition" style="border-top: 0px; margin-top:0px;">
      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
              type="primary"
              plain
              :disabled="ids.length===0"
              icon="Plus"
              v-hasPermi="['project:user:batchAdd']"
              @click="handleAdd()"
          >添加成员</el-button>
        </el-col>
        <right-toolbar  v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>
    </div>

    <div class="user-info-table">
    
    <el-table  v-loading="loading" :data="userList" @selection-change="handleSelectionChange">


      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="用户名" align="center" prop="userName" />
      <el-table-column label="真实姓名" align="center" width="150" prop="nickName" />
      <el-table-column label="用户邮箱" align="center" width="150" prop="email" show-overflow-tooltip />
      <el-table-column label="手机号码" align="center" width="200" show-overflow-tooltip  prop="phonenumber" />
      <el-table-column label="状态" align="center" prop="status" >
        <template #default="scope">
          <div class="operation-buttons">
            <el-tag type="success" v-if="scope.row.status == 0" disable-transitions>可用</el-tag>
            <el-tag v-if="scope.row.state == 1" type="danger" disable-transitions>不可用</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <div class="operation-buttons">
            <el-tooltip class="item" effect="dark" content="添加" placement="top">
              <i class="el-icon-my-add" v-hasPermi="['project:user:add']" @click="handleAdd(scope.row)"></i>
            </el-tooltip>
          </div>
        </template>
      </el-table-column>
    </el-table>
    </div>


    <pagination
        style="height: 5%"
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"/>





</template>

<script setup>

import {getProjectUserList,addProjectMember,addProjectMemberBatch} from '@/api/project/manage/member'
import useProjectStore from "@/store/modules/project";

const { proxy } = getCurrentInstance()

const queryParams = ref({
  pageNum: 1, pageSize: 10,
  searchText: undefined,  })

const userList = ref([])

const  showSearch = ref(true)

const total = ref(0)

const loading = ref(false)

const ids = ref([]);


onMounted(()=>{
  getList()
})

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
  ids.value = selection.map(item => item.userId);
}

function getList() {
  loading.value = true
  console.log(queryParams.value)
  getProjectUserList({...queryParams.value}).then((res)=>{
    console.log(res)
    if(res.code == 200){
      userList.value = res.rows
      total.value = res.total
    }
    loading.value = false
  })
}

// 添加成员
function handleAdd(row) {
  if(row){
    addProjectMember({projectId: useProjectStore().id,userId: row.userId}).then((res)=>{
      if(res.code == 200){
        proxy.$message({
          message: '添加成功',
          type: 'success'
        })
      }
    })
  } else {
    if(ids.value.length>0){
      console.log('用户ids', ids.value)
      addProjectMemberBatch({projectId: useProjectStore().id,userIds: ids.value.join(',')}).then((res)=>{
        if(res.code == 200){
          proxy.$message({
            message: res.msg,
            type: 'success'
          })
        }
      })

    }

  }


}
</script>

<style scoped lang="scss">

.user-info-table{
  flex: 1;
  overflow-y: auto;
}

.user-info-condition{
  height: 50px;
  width: 100%;
  display: flex;
  flex-direction: row;
  margin-top: 20px;
  border-top: 1px solid rgba(53, 53, 53, 0.1);
  padding: 10px;
}

.handle-title{
  font-size: 16px;
  font-weight: 800;
  line-height: 20px;
}
.user-info-table :deep(.el-table__header-wrapper) table tr th div {
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 0.5;
  /* -webkit-text-fill-color: transparent; */
}

.user-info-table :deep(.el-table__header-wrapper) table tr {
  height: 36px;
}

.user-info-table :deep(.el-table__body-wrapper) table tr {
  height: 64px;
}

.user-info-table :deep(.el-table__body-wrapper) table tr td div {
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
  /* -webkit-text-fill-color: transparent; */
}

.user-info-table :deep(.el-table__body-wrapper) table .current-row td div {
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 800;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
}

/* 项目名称下划线 */
.table-project-name:hover,
.user-info-table :deep(.el-table__body-wrapper)  table .current-row .table-project-name {
  width: fit-content;
  font-size: 14px;
  font-family: PingFang SC-Heavy, PingFang SC;
  font-weight: 800;
  color: #fd6c40;
  border-bottom: 2px solid #fd6c40;
  padding-bottom: 3px;
}

.user-info-content :deep(.el-table__header-wrapper) table tr {
  background: #f5f7fa;
}

.user-info-content :deep(.el-table__header-wrapper) table tr th {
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

.user-info-content :deep( .el-table__header-wrapper)  table tr th div {
  height: 24px;
  margin: 12px 0px;
  border-right: 1px solid #d9d9d9;
}

.user-info-content :deep(.el-table__header-wrapper )  table tr th:nth-child(6) div {
  height: 24px;
  margin: 12px 0px;
  border-right: 0px;
}
</style>