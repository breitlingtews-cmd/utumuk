<template>
  <div class="user-info">
    <div class="user-info-container">

        <div class="user-info-menu">
          <div class="operation-type">
            <div><span>管理类型</span></div>
          </div>
          <el-menu :default-active="activeIndex" @select="handleSelect" class="operation-type-menu">
            <el-menu-item index="2" class="operation-type-menu-item">
              <div>项目人员</div>
            </el-menu-item>
            <el-menu-item index="1" class="operation-type-menu-item">
              <div>用户搜索</div>
            </el-menu-item>

        
          </el-menu>

<!--          <div class="user-search">-->
<!--            用户搜索-->
<!--          </div>-->
<!--          <div class="project-member">-->
<!--            项目人员-->
<!--          </div>-->


        </div>
        <div class="user-info-user">
          <component :is="currentComp"/>
        </div>
    </div>
  </div>
</template>

<script setup>
import {listCompany} from '@/api/home/businessmanage/usermanage'
import usePermissionStore from '@/store/modules/permission'
import useUserStore from '@/store/modules/user'
import useProjectStore from '@/store/modules/project'

import UserSearch from './UserSelect'
import ProjectMember from './ProjectMember'

const permissionStore = usePermissionStore()
const userStore = useUserStore()
const projectStore = useProjectStore()

// const deptId = ref(userStore.deptId)

const companyQueryParmas = ref({
  deptId: userStore.deptId
})

const currentComp = ref(ProjectMember)

const  company = ref({
  id: -1,
  name: "",
  uscCode: "",
  belongUser: -1
})

const activeIndex = ref('2')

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

})

function deleteCompany(){

}

//
function handleSelect(key, keyPath) {
  activeIndex.value = key;
  if (key == "1") {
    activeIndex.value == "1"
    currentComp.value = UserSearch

  } else if (key == "2") {
    activeIndex.value == "2"
    currentComp.value = ProjectMember

  }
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
  flex-direction: row;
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
  padding-top: 20px;
  height: 100%;
  width: 100%;
  display: flex;
  flex-direction: row;
  //border-top: 1px solid rgba(53, 53, 53, .1);
}

.user-info-menu{
  display: flex;
  flex-direction: column;
  width: 250px;
  border-right: 1px solid rgba(53, 53, 53, .1);
}

.operation-type{
  display: flex;
  flex-direction: row;
  margin-left: 5%;
  margin-right: 5%;
  height: 8%;
  padding-left: 1%;
  padding-right: 1%;
  justify-content: center;
  align-items:  center;
  align-content: center;
  font-weight: bold;

  //padding-top: 5%;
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
  flex: 1 ;
  min-width: 560px;
  height: 100%;
  padding: 20px;
}

.companyName {
  font-size: 14px;
}


/* 菜单子元素样式开始 */
//.user-info-menu :deep(.el-menu-item) {
//  margin-left: 18px;
//  padding: 0 !important;
//  width: 84px;
//  height: 26px;
//}
//
//.user-info-menu :deep(.is-active div) {
//  background: linear-gradient(90deg, #fd6c40 0%, #fd8f40 100%);
//  box-shadow: inset 0px 4px 4px 0px #ffa78c;
//  border-radius: 2px 2px 2px 2px;
//  opacity: 1;
//
//  color: #fff !important;
//
//}
//
//.user-info-menu :deep(.el-menu-item div) {
//  width: 92px;
//  height: 26px;
//  margin-top: 15px;
//  display: flex;
//  align-items: center;
//  justify-content: center;
//  font-size: 14px;
//  font-family: PingFang SC-Medium, PingFang SC;
//  font-weight: 500;
//  color: rgba(53, 53, 53, 0.7);
//  line-height: 16px;
//}
//
//:deep(.operation-type-menu){
//width: 100%;
//  display: flex;
//  justify-content: center;
//  flex-direction: column;
//}
//
//:deep(.operation-type-menu-item){
//  display: flex;
//  justify-content: center;
//  align-items: center;
//  margin-top: 5px;
//  margin-bottom: 5px;
//}

:deep(.operation-type-menu){
  border: 0;
}
:deep(.operation-type-menu-item){
  display: flex;
  justify-content: center;
}
</style>