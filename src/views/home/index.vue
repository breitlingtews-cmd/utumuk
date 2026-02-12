<template>
  <div class="homeInfo">
    <div class="top-main">
      <div class="box-carousel">
        <el-carousel
            :interval="400000"
            trigger="click"
            height="100%"
            width="100%">
          <el-carousel-item v-for="item in rotatePic" :key="item">
<!--            <a href="http://www.utum.cn/" target="_blank">-->
            <a href="http://www.gdadri.com/" target="_blank">
              <el-image
                  :src="item"
                  fit="cover"
                  style="height: 100%; width: 100%">
              </el-image>
            </a>
          </el-carousel-item>
        </el-carousel>
      </div>

      <div class="feedback-screen">
        <div class="right-card-feedback">
          <div class="feedback-left" @click="feedbackVisible = true"></div>
          <div class="feedback-right" @click="enterBigScreen"></div>
        </div>
        <div class="right-card-notice">
          <div class="icon-notice"></div>
          <div class="text-notice">系统公告</div>
          <div class="list-notice">
            <ul class="ul-notice">
              <li v-for="item in noticeList">
                <div class="point"></div>
                <p class="report_text"
                   @click="showNoticeContent(item)"
                >{{item.noticeTitle}}</p>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>
    <div class="project-table">
      <div class="my-project-title">
        <div class="title-table">我的项目</div>
        <div class="search-input">
          <el-input
              @change="list"
              placeholder="请输入项目名称"
              v-model="queryProject.projectName"
              class="input-with-search"
              clearable>
          </el-input>
        </div>
      </div>

      <el-table
          class="home-info-table"
          ref="singleTable"
          stripe
          v-loading="loading"
          :data="tableData"
          highlight-current-row>
        <el-table-column
            type="index"
            label="序号"
            width="161"
        >
        </el-table-column>
        <el-table-column
            prop="projectLeaderName"
            label="项目负责人"
            width="228"
        >
        </el-table-column>
        <el-table-column
            prop="projectName"
            label="项目名称"
            width="360"
            show-overflow-tooltip
        >
          <template #default="scope">
            <div class="div-project-name">
              <p @click="enterProject(scope.row)" class="table-project-name">
                {{ scope.row.projectName }}
              </p>
            </div>
          </template>
        </el-table-column>
        <el-table-column
            prop="projectLocation"
            label="项目所在地"
            width="445"
            show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
            show-overflow-tooltip
            label="起止时间"
            class="endCol"
        >  <template #default="scope">
          <div class="div-project-name">
            <p class="table-project-name">
              {{ `${formatJavaDateString(scope.row.projectPlanStartTime,'yyyy-MM-dd')}~${formatJavaDateString(scope.row.projectPlanEndTime,'yyyy-MM-dd')}` }}

            </p>
          </div>
        </template>
        </el-table-column>
      </el-table>


    </div>

    <el-dialog
        title="意见反馈"
        :lock-scroll="false"
        class="new-feedback-dialog"
        v-model="feedbackVisible"
        center align-center>
      <el-form>
        <el-form-item >
          <textarea
              class="el-form-textarea"
              rows="6" cols="33"
              v-model="feedback.content"
          ></textarea>

        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <button class="confirm-button" v-hasPermi="['system:feedback:add']" @click="submitFeedback">提交</button>
          <el-button class="cancel-button" @click="feedbackVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>


    <el-dialog
        style="--el-dialog-title-font-size: 14px;"
        :title="currentNoticeTitle"
        :lock-scroll="false"
        class="new-notice-dialog"
        v-model="noticeVisible"
        center align-center>
      <editor v-model="currentNoticeContent" :readOnly="true" :min-height="192"/>
      <template #footer>
        <div class="dialog-footer">
          <el-button class="cancel-button" @click="noticeVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import usePermissionStore from '@/store/modules/permission'
import useUserStore from '@/store/modules/user'
import useProjectStore from '@/store/modules/project'
import {
  listProject,
  delProject,
  addProject,
  updateProject,
  listMyAndCoProject
} from "@/api/home/projectmanage/myproject"
import {addFeedback} from "@/api/home/projectmanage/feedback"
import {listNotice} from "@/api/home/projectmanage/notice"
import {formatJavaDateString} from '@/utils/pub-use'
import Cookies from "js-cookie"

import { getConfigKey,listConfig } from "@/api/manage/system/config";

const { proxy } = getCurrentInstance()
const { uk_project_type } = proxy.useDict("uk_project_type")
const { uk_project_status } = proxy.useDict("uk_project_status")

const permissionStore = usePermissionStore()
const userStore = useUserStore()
const projectStore = useProjectStore()
const router = useRouter()
const route = useRoute();
const tableData = ref([])
const feedbackVisible = ref(false)
const rotatePic = ref([])
const noticeList = ref([])

const noticeVisible = ref(false)
const currentNoticeTitle = ref('')
const currentNoticeContent = ref('')

//默认轮播
import C1 from '@/assets/images/carousel/c_1.png'
import C2 from '@/assets/images/carousel/c_2.png'
import C3 from '@/assets/images/carousel/c_3.png'
import C4 from '@/assets/images/carousel/c_4.png'
import {delAuthorityFile} from "@/api/home/authorityfile/authorityfile.js";
// 反馈表单
const feedback = ref({
  content: '',
})

const isAdmin = computed(() => userStore.roles.includes('admin'))


const loading = ref(false)

// 项目查询参数
const queryProject = ref({
  projectName: '',
  userId: userStore.id,
  coProjectQuery: false,
  orderByColumn: 'createTime',
  isAsc: 'desc',
  pageNum: 1,
  pageSize: 100000,
})


onMounted(()=>{
  carousel()
  list()
  notice()
})

watch(route, (newRoute) => {
  //监听路由参数
  console.log('首页监听路由参数',newRoute.query)
  if(newRoute.query.strongPassword && newRoute.query.strongPassword !== 'true'){
    // 检查cookie是否设置了"不再提示"标志
    const skipWeakPasswordWarning = Cookies.get('skipWeakPasswordWarning_' + userStore.id)
    if (skipWeakPasswordWarning === 'true') {
      console.log('用户已设置不再提示弱密码警告')
      return
    }
    
    proxy.$modal.confirm('检测到当前密码强度较弱，是否前往个人中心修改?').then(function() {
      router.push({path:'/user/profile',query:{modifyPassword:true}})
    }).catch(() => {
      // 用户点击取消，询问是否下次不再提示
      proxy.$modal.confirm('是否下次登录时不再提示此警告?').then(function() {
        // 用户选择不再提示，设置cookie（有效期365天）
        Cookies.set('skipWeakPasswordWarning_' + userStore.id, 'true', { expires: 365 })
        proxy.$modal.msgSuccess('已设置下次不再提示')
      }).catch(() => {
        // 用户选择仍然提示，不做任何操作
      })
    });
  }
}, {immediate: true});


//查询轮播
function carousel(){
  listConfig({configKey:'home.carousel'}).then(res => {
    if(res.code == 200 && res.rows && res.rows.length > 0){
      console.log('轮播返回',res.rows[0])
      rotatePic.value = res.rows[0].configResource?.split(',')
    } else {
      rotatePic.value = [C1,C2,C3,C4]
    }
  })
}

/**
 * 查询项目
 */
function list(){
  loading.value = true;
  if(!isAdmin.value){
    queryProject.value.coProjectQuery = false
    listProject(queryProject.value).then(res => {
      console.log('返回',res)
      if(res.code == 200){
        tableData.value = res.rows
      }
      loading.value = false;
    }).catch(e => {
      loading.value = false;
    })
  } else {
    queryProject.value.coProjectQuery = true
    listMyAndCoProject(queryProject.value).then(res => {
      console.log('返回',res)
      if(res.code == 200){
        tableData.value = res.rows
      }
      loading.value = false;
    }).catch(e => {
      loading.value = false;
    })
  }


}


// 进入大屏
function enterBigScreen(){
  proxy.$message.warning('暂未开放')
}

// 公告查询
function notice(){
  listNotice().then(res => {
    if(res.code == 200){
      // 按createTime降序排序，最新的排在最上面
      noticeList.value = res.rows.sort((a, b) => {
        return new Date(b.createTime) - new Date(a.createTime)
      })
    }
  })
}


 // 提交反馈
 function submitFeedback(){

   addFeedback(feedback.value).then(res => {
     if(res.code == 200){
       feedbackVisible.value = false
       feedback.value.content = ''
       proxy.$message.success('您的反馈已提交，我们会尽快处理')
     }
   })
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

function showNoticeContent(notice){
  console.log('通知公告',notice)
  if(notice){
    currentNoticeTitle.value = notice.noticeTitle
    currentNoticeContent.value = notice.noticeContent
    noticeVisible.value = true
  }
}
</script>

<style scoped lang="scss">
.homeInfo {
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



.top-main {
  background: transparent;
  width: 100%;
  height: 58%;
  border-radius: 20px 20px 20px 20px;
  //min-width: calc(1280px - 152px);
  display: flex;
  flex-direction: row;

}

.box-carousel {

  width: 60%;
  //background: #1c84c6;
  min-width: calc(1280px - 746px);
  //margin: 2px;
  border-radius: 15px;
}

.feedback-screen{
  width: 38%;
  margin-left: 2%;
  //background: #1c84c6;
  //min-width: calc(1280px - 746px);
  //margin: 2px;
  display: flex;
  flex-direction: column;

  border-radius: 15px;
}

.right-card-feedback {

  height: 36%;
  width: 100%;
  background: #ffffff;
  border-radius: 20px 20px 20px 20px;
  opacity: 1;
  margin-bottom: 2%;
  display: flex;
  padding: 2% 4%;
  flex-direction: row;
}

.right-card-notice {
  height: 62%;
  background-color: #ffffff;
  border-radius: 20px 20px 20px 20px;
  opacity: 1;
}


.project-table{
  background: white;
  width: 100%;
  height: 42%;
  margin-top: 1%;
  margin-bottom: 1%;
  border-radius: 20px 20px 20px 20px;
  //min-width: calc(1280px - 180px);
  //min-height: 320px;
  box-shadow: 0px 0px 17px 0px rgba(0, 0, 0, 0.07);
  display: flex;
  flex-direction: column;
}

.my-project-title{
  padding-left: 2%;
  padding-right: 2%;
  display: flex;
  flex-direction: row;
  min-height: 56px;
  height: 15%;
  width: 100%;
  justify-content: space-between;
  align-items: center;
  align-content: center;
}

.title-table {
  //margin: 24px 0px 18px 32px;
  //width: 80px;
  //min-height: 28px;
  font-size: 20px;
  font-weight: 800;
  color: #353535;
  line-height: 23px;
  -webkit-background-clip: text;
}

.search-input {
  //margin: 24px 18px 18px 0px;
  //width: 265px;
  min-height: 32px;
  background: #f0eff5;
  border-radius: 3px 3px 3px 3px;
}

.search-input :deep(.el-input__inner) {
  //background: #f0eff5;
  border-radius: 3px 3px 3px 3px;
  border: 0px;
}

.el-carousel--horizontal {
  overflow-x: hidden;

  height: 100%;
  background: rgba(0, 0, 0, 0.1);
  border-radius: 20px 20px 20px 20px;
  opacity: 1;
  filter: blur(undefinedpx);
}

.el-carousel__indicator--horizontal {
  width: 10px;
  height: 10px;
  background: #ffffff;
  border-radius: 46px 46px 46px 46px;
  opacity: 0.5;
  margin-right: 7px;
}

.el-carousel :deep(.el-carousel__indicators--horizontal) {
  bottom: 0;
  left: 1030px;
  -webkit-transform: translateX(-50%);
  transform: translateX(-54%);
  margin-bottom: 10px;
}

.el-carousel :deep(.el-carousel__button) {
  display: block;
  /* opacity: .48; */
  width: 9.77px;
  height: 9.77px;
  background-color: #fff;
  border: none;
  outline: 0;
  padding: 0;
  margin: 0;
  cursor: pointer;
  -webkit-transition: 0.3s;
  transition: 0.3s;
  border-radius: 46px;
  margin-right: 7px;
}

.el-carousel :deep(.el-carousel__indicator--horizontal) {
  display: inline-block;
  padding: 0px 0px;
  opacity: 0.48;
}

.el-carousel :deep(.is-active) {
  display: inline-block;
  padding: 0px 0px;
  opacity: 1;
}

.el-carousel :deep(.el-carousel__button):hover {
  display: block;
  opacity: 1;
  width: 9.77px;
  height: 9.77px;
  background-color: #fff;
  border: none;
  outline: 0;
  padding: 0;
  margin: 0;
  cursor: pointer;
  -webkit-transition: 0.3s;
  transition: 0.3s;
  border-radius: 46px;
  margin-right: 7px;
}


.feedback-left {
  width: 50%;
  height: 100%;
  background: linear-gradient(134deg, #ffb342 0%, #ff806f 100%);
  background-image: url("@/assets/images/home/yijianfk.png");
  border-radius: 5px 5px 5px 5px;
  background-size: cover; /* 让背景图片自适应 */
  background-repeat: no-repeat; /* 不重复显示背景图片 */
  //margin: 18px 0px 18px 22px;
  padding: 3% 1% 3% 1%;
  margin-right: 1%;
  opacity: 1;
}

.div-project-name,
.feedback-right,
.feedback-left:hover {
  cursor:pointer;
}

.feedback-right {
  width: 49%;
  height: 100%;
  background: linear-gradient(134deg, #26c0e2 0%, #2468f2 100%);
  border-radius: 5px 5px 5px 5px;
  background-image: url("@/assets/images/home/szdp.png");
  //margin: 18px 22px 18px 35px;
  background-size: cover; /* 让背景图片自适应 */
  background-repeat: no-repeat; /* 不重复显示背景图片 */
  padding: 3% 1% 3% 1%;
  margin-right: 1%;
  opacity: 1;
}



.icon-notice {
  margin: 19px 0 0 20px;
  float: left;
  width: 24px;
  height: 24px;
  background-image: url("@/assets/images/home/xtgg.png");
  opacity: 1;
}

.text-notice {
  margin: 18px 0 0 4px;
  float: left;
  width: 64px;
  height: 22px;
  font-size: 16px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #353535;
  line-height: 19px;
  -webkit-background-clip: text;
}

.point {
  float: left;
  margin: 7px 10px 7px 10px;
  width: 6px;
  height: 6px;
  background: #fd6c40;
  border-radius: 46px 46px 46px 46px;
  opacity: 1;
}

.list-notice {
  //margin: 54px 28px 14px 20px;
  width: 100%;
  height: 250px;
  overflow-y: auto;
}

// 隐藏滚动条但保持滚动功能
.list-notice::-webkit-scrollbar {
  width: 0px;
}

.list-notice::-webkit-scrollbar-thumb {
  background: transparent;
}

.list-notice::-webkit-scrollbar-track {
  background: transparent;
}

/* 兼容Firefox */
.list-notice {
  scrollbar-width: none;
}

.ul-notice {
  list-style-type: none;
}
.ul-notice li {
  margin-bottom: 15px;
  height: 20px;
}

.table-project-name {
  text-align: left;
  //文本超出长度显示省略号
  white-space: nowrap; /* 文字不换行 */
  overflow: hidden; /* 隐藏超出部分的文字 */
  text-overflow: ellipsis; /* 使用省略号代替超出部分的文字 */
  font-size: 14px;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
}

.div-project-name {
  display: flex;
  align-content: center;
  justify-content: center;
}

/*定义滚动条高宽及背景 高宽分别对应横竖滚动条的尺寸*/
.project-table ::-webkit-scrollbar {
  width: 60px; /*滚动条宽度*/
  height: 8px; /*滚动条高度*/
  background-color: white;
}

/*定义滑块 内阴影+圆角*/
.project-table ::-webkit-scrollbar-thumb {
  width: 8px;
  height: 272px;
  -webkit-box-shadow: inset 0 0 0px white;
  background: linear-gradient(
      180deg,
      #fd6c40 0%,
      rgba(253, 108, 64, 0.57) 100%
  );
  border-radius: 21px 21px 21px 21px;
  opacity: 1;
}


.home-info-table {
  width: 100%;
  height: 75%;
  border-radius: 21px 21px 21px 21px;
}

.home-info-table :deep(.el-table__header-wrapper) table tr th div {
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 0.5;
  /* -webkit-text-fill-color: transparent; */
}

.home-info-table :deep(.el-table__header-wrapper) table tr {
  height: 36px;
}

.home-info-table :deep(.el-table__body-wrapper) table tr {
  height: 64px;
}

.home-info-table :deep(.el-table__body-wrapper) table tr td div {
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
  /* -webkit-text-fill-color: transparent; */
}

.home-info-table :deep(.el-table__body-wrapper) table .current-row td div {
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
.home-info-table :deep(.el-table__body-wrapper)  table .current-row .table-project-name {
  width: fit-content;
  font-size: 14px;
  font-weight: 800;
  color: #fd6c40;
  border-bottom: 2px solid #fd6c40;
  padding-bottom: 3px;
}

.project-table :deep(.el-table__row) > td {
  border: none ;

  border-right: 1px solid #F0EFF5;
}

.project-table :deep(.el-table__row) > td:last-of-type {
  border: none ;
}

.project-table :deep(.el-table__row--striped) > td {
  border-bottom: 1px solid #F0EFF5;
}
.project-table :deep(.el-table__header) tr > th {
  border: none ;
  border-top: 1px solid #F0EFF5;
  border-right: 1px solid #F0EFF5;
}

.project-table :deep(.el-table__header) tr > th:nth-child(5) {
  border: none ;
  border-top: 1px solid #F0EFF5;
  /* border-right: 2px solid yellow; */

}

.project-table :deep(.el-table)::before {
  height: 0;
}

/* 去除表内多于横线的bug */
.el-table::before {
  z-index: inherit;
}

//.project-table :deep(.el-table__row) > td {
//  border: none ;
//
//  border-right: 1px solid #F0EFF5;
//}
//
//.project-table :deep(.el-table__row) > td:last-of-type {
//  border: none ;
//}
//
//.project-table :deep(.el-table__row--striped) > td {
//  border-bottom: 1px solid #F0EFF5;
//}
//.project-table :deep(.el-table__header) tr > th {
//  border: none ;
//  border-top: 1px solid #F0EFF5;
//  border-right: 1px solid #F0EFF5;
//}
//
//.project-table :deep(.el-table__header) tr > th:nth-child(5) {
//  border: none ;
//  border-top: 1px solid #F0EFF5;
//  /* border-right: 2px solid yellow; */
//
//}
//
//.project-table :deep(.el-table)::before {
//  height: 0;
//}


.homeInfo :deep(.el-dialog__wrapper) .el-dialog{
  width: 474px;
  background: #FFFFFF;
  border-radius: 20px 20px 20px 20px;
  opacity: 1;
}

.homeInfo :deep(.el-dialog__wrapper .el-dialog .el-dialog__body .el-form-item) {
  margin: 0px;
}

.confirm-button {

  margin-right: 23px;

  width: 94px;
  height: 40px;
  background: linear-gradient(90deg, #FD6C40 0%, #FD8F40 100%);
  box-shadow: inset 0px 4px 4px 0px #FFA78C;
  border-radius: 10px 10px 10px 10px;
  border: none;
  opacity: 1;

  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #FFFFFF;
  /* line-height: 16px; */
  /* -webkit-background-clip: text;  */
}

.cancel-button {
  width: 94px;
  height: 40px;
  border-radius: 10px 10px 10px 10px;
  opacity: 1;
  border: 1px solid #FFE1D8;

  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #FD6C40;
  line-height: 16px;
}

button:hover {
  cursor:pointer;
}

.el-form-textarea {
  margin: 0px 49px 0px 50px;
  width: 325px;
  height: 114px;
  background: #FFFFFF;
  border-radius: 4px 4px 4px 4px;
  opacity: 1;
  border: 1px solid #D1E4FF;
  outline: none;
}

.report_text {
  // 超过父级宽度 省略号代替
  white-space: nowrap; /* 文字不换行 */
  overflow: hidden; /* 隐藏超出部分的文字 */
  text-overflow: ellipsis; /* 使用省略号代替超出部分的文字 */
}


:deep(.new-feedback-dialog){
  border-radius: 12px;
  width: 420px;
}
//弹框样式
:deep(.el-dialog__body){
  padding: 5px 3px;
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

.bounce-enter-active {
  animation: bounce-in 0.3s;
}
.bounce-leave-active {
  animation: bounce-in 0.3s reverse;
}
@keyframes bounce-in {
  0% {
    transform: scale(0);
  }
  50% {
    transform: scale(0.5);
  }
  100% {
    transform: scale(1);
  }
}

:deep(.new-notice-dialog){
  border-radius: 12px;
  width: 420px;
}


</style>
