<template>
<div class="user-info">
  <div class="user-info-container">
    <div class="user-info-header">
      <div class="user-info-header-title">
        人员管理 <span class="companyName">[{{ company.name }}]</span>
      </div>
    </div>
    <div class="user-info-content">
      <div class="user-info-company">
        <div class="company-operation">
          <div><span>组织结构</span></div>
          <div>
            <span style="font-size: 10px;">[{{choseCompany.name }}]</span>
          </div>

            <el-tooltip class="item" effect="dark" content="当前组织信息" placement="top">
              <i style="margin-left: 1%" class="el-icon-my-info-mini" @click="dialogInfoVisible = true"></i>
            </el-tooltip>


            <el-tooltip class="item" effect="dark" content="添加组织" placement="top">
            <i  style="margin-left: 1%" @click="addDialogInfoVisible = true" class="el-icon-my-add-mini"></i>
            </el-tooltip>


            <el-tooltip class="item" effect="dark" content="删除当前组织" placement="top">
              <i style="margin-left: 1%" @click="deleteCompany" class="el-icon-my-delete-mini"></i>
            </el-tooltip>


        </div>

        <div class="company-tree">
          <el-tree @node-click="choseCompanyFun" :data="companyTree" :default-expand-all="true"
                   :expand-on-click-node="false" node-key="id" :props="defaultProps"></el-tree>
        </div>


      </div>
      <div class="user-info-user"></div>
    </div>
  </div>
</div>
</template>

<script setup>
import {listCompany} from '@/api/home/businessmanage/usermanage'
import usePermissionStore from '@/store/modules/permission'
import useUserStore from '@/store/modules/user'
import useProjectStore from '@/store/modules/project'

const permissionStore = usePermissionStore()
const userStore = useUserStore()
const projectStore = useProjectStore()

// const deptId = ref(userStore.deptId)

const companyQueryParmas = ref({
  deptId: userStore.deptId
})

const  company = ref({
  id: -1,
  name: "",
  uscCode: "",
  belongUser: -1
})

const companyTree = ref([])

const defaultProps = ref({
      children: 'children',
      label: 'name'
    })

const choseCompany = ref({
  id: -1,
  name: "",
  type: "",
  creditCode: "",
  address: "",
  principalName: "",
  principalNumber: ""
})

const dialogInfoVisible = ref(false)

onMounted(()=>{
  listCompany(companyQueryParmas.value).then((res)=>{
    console.log('--------公司部门返回--------',res)
  })
})

function deleteCompany(){

}
</script>

<style scoped lang="scss">
.user-info{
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
.user-info-container{
  width: 100%;
  height: 100%;
  background: white;
  border-radius: 20px 20px 20px 20px;
  display: flex;
  flex-direction: column;
}

.user-info-header{
  height: 10%;
  width: 100%;
  display: flex;
  flex-direction: row;
  justify-content: start;
  align-items: center;
}

.user-info-header-title{
  //margin-top: 4%;
  margin-left: 2%;
  text-align: left;
  font-size: 20px;
  font-family: PingFang SC-Heavy, PingFang SC;
  font-weight: 800;
  color: #353535;
  -webkit-background-clip: text;
}

.user-info-content{
  height: 90%;
  width: 100%;
  display: flex;
  flex-direction: row;
  border-top: 1px solid rgba(53, 53, 53, .1);
}

.user-info-company{
  display: flex;
  flex-direction: column;
  width: 25%;
  border-right: 1px solid rgba(53, 53, 53, .1);
}

.company-operation{
  display: flex;
  flex-direction: row;
  justify-content: start;
  margin-left: 5%;
  margin-right: 5%;
  height: 8%;
  padding-left: 1%;
  padding-right: 1%;
  align-items:  flex-start;
  align-content: center;
  padding-top: 5%;
  font-family: PingFang SC-Bold, PingFang SC;
  //font-weight: bold;
  color: #353535;
  border-bottom: 1px solid rgba(53, 53, 53, .1);
  line-height: 19px;
  -webkit-background-clip: text;

}

.company-tree{
  height: 92%;
}

.user-info-user{
  display: flex;
  flex-direction: column;
  width: 75%;
}

.companyName {
  font-size: 14px;
}
</style>