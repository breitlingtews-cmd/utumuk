<template>
   <div class="app-container">
      <el-row :gutter="20">
         <el-col :span="6" :xs="24">
            <el-card class="box-card">
               <template v-slot:header>
                 <div class="clearfix">
                   <span>个人信息</span>
                 </div>
               </template>
               <div>
                  <div class="text-center">
                     <userAvatar />
                  </div>
                  <ul class="list-group list-group-striped">
                     <li class="list-group-item">
                        <svg-icon icon-class="user" />用户名称
                        <div class="pull-right">{{ state.user.userName }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="phone" />手机号码
                        <div class="pull-right">{{ state.user.phonenumber }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="email" />用户邮箱
                        <div class="pull-right">{{ state.user.email }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="tree" />所属部门
                        <div class="pull-right" v-if="state.user.dept">{{ state.user.dept.deptName }} / {{ state.postGroup }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="peoples" />所属角色
                        <div class="pull-right">{{ state.roleGroup }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="date" />创建日期
                        <div class="pull-right">{{ state.user.createTime }}</div>
                     </li>

                  </ul>
               </div>
            </el-card>
         </el-col>
         <el-col :span="18" :xs="24">
            <el-card>
               <template v-slot:header>
                 <div class="clearfix">
                   <span>基本资料</span>
                 </div>
               </template>
               <el-tabs v-model="activeTab">
                  <el-tab-pane label="基本资料" name="userinfo">
                     <userInfo :user="state.user" />
                  </el-tab-pane>
                  <el-tab-pane label="修改密码" name="resetPwd">
                     <resetPwd />
                  </el-tab-pane>
               </el-tabs>
            </el-card>
         </el-col>
      </el-row>
   </div>
</template>

<script setup name="Profile">
import userAvatar from "./userAvatar";
import userInfo from "./userInfo";
import resetPwd from "./resetPwd";
import { getUserProfile } from "@/api/manage/system/user";
const {proxy} = getCurrentInstance();
const activeTab = ref("userinfo");

const router = useRouter()
const route = useRoute();

const state = reactive({
  user: {},
  roleGroup: {},
  postGroup: {}
});

function getUser() {
  getUserProfile().then(response => {
    state.user = response.data;
    state.roleGroup = response.roleGroup;
    state.postGroup = response.postGroup;
  });
};

watch(route, (newRoute) => {
  //监听路由参数
  console.log('个人页路由参数',newRoute.query)
  if(newRoute.query.modifyPassword && newRoute.query.modifyPassword === 'true'){
    activeTab.value = 'resetPwd'
  }
}, {immediate: true});

getUser();
</script>

<style lang="scss" scoped>
:deep(.new-bindwechat-dialog){
  border-radius: 12px;
  width: 65%;
  max-width: 560px;
}

#qr_login{
  position: relative;
  width: 100%;
}
.wwLogin_qrcode_head{
  align-items: center;
  display: flex;
  height: 24px;
  justify-content: center;
  padding: 40px 0;
}

.wwLogin_qrcode_head_logo {
  height: 16px;
  margin-right: 8px;
  width: 16px;
}

.wwLogin_qrcode_head h2 {
  font-size: 18px;
  font-style: normal;
  font-weight: 400;
  line-height: 24px;
  text-align: center;
}
.wwLogin_qrcode_content {
  align-items: center;
  display: flex
;
  justify-content: center;
}
.wwLogin_qrcode_box {
  background: #fff;
  border: 1px solid rgba(6, 15, 26, .07);
  border-radius: 8px;
  box-sizing: border-box;
  display: inline-flex;
  padding: 8px;
  position: relative;
}

.wwLogin_qrcode_img {
  display: block;
  height: 192px;
  width: 192px;
}

.wwLogin_qrcode_tips {
  align-items: center;
  bottom: 0;
  display: flex;
  justify-content: center;
  left: 0;
  position: absolute;
  right: 0;
  top: 0;
}

.wwLogin_qrcode_tips_cnt {
  align-items: center;
  display: flex;
  flex-direction: column;
  font-size: 13px;
  font-weight: 400;
  justify-content: center;
  line-height: 18px;
  z-index: 1;
}
.wwLogin_qrcode_tips_icon {
  display: block;
  margin: 0 auto;
  z-index: 1;
}

.wwLogin_qrcode_tips_cnt h4 {
  color: #10141a;
  font-size: 14px;
  line-height: 20px;
  margin: 12px auto;
}

.wwLogin_qrcode_tips_cnt a {
  color: #267ef0;
  display: block;
  text-align: center;
}

.wwLogin_qrcode_desc {
  color: rgba(11, 18, 26, .6);
  font-size: 14px;
  font-weight: 400;
  line-height: 140%;
  margin-top: 24px;
  text-align: center;
}
</style>
