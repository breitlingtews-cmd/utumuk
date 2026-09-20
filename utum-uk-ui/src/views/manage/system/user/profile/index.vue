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
                      <li class="list-group-item">
                      <svg-icon icon-class="wechat" />微信号
                        <el-tooltip  effect="dark" :content="state.user.cropUserId?'解除绑定':'点击绑定企业微信'" placement="top">
                          <div style="cursor: pointer" @click="bindCropWeChat" class="pull-right">{{ state.user.cropUserId?state.user.cropUserId:'未绑定' }}</div>
                        </el-tooltip>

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
     
<!--     绑定企业微信二维码-->
     <!-- 添加或修改岗位对话框 -->
     <el-dialog :title="'扫码绑定企业微信'"
                v-model="open"
                draggable
                center align-center
                class="new-bindwechat-dialog"
                :lock-scroll="false">
       <div  id="qr_login"  >
         <div class="wwLogin_qrcode_head" ><img src="https://wwcdn.weixin.qq.com/node/wework/images/WWLogo.04d21e9183.svg" class="wwLogin_qrcode_head_logo" > <h2 >企业微信扫码绑定</h2></div>

         <section class="wwLogin_qrcode_content">
           <div class="wwLogin_qrcode_box" >
             <!--              <img src="" class="wwLogin_qrcode_img" >-->
             <vue-qrcode  :value="auth2Url" width="192" :color="qrCodeColor"></vue-qrcode>
             <div v-show="auth2QrCodeState === 1" class="wwLogin_qrcode_tips"><div  class="wwLogin_qrcode_tips_cnt">
               <img data-v-5b686f02="" src="https://wwcdn.weixin.qq.com/node/wework/images/IconWarn.ebf07b08cd.svg" class="wwLogin_qrcode_tips_icon">
               <h4 >已扫码</h4>
             </div>
             </div>
             <div v-show="auth2QrCodeState === 2" class="wwLogin_qrcode_tips"><div  class="wwLogin_qrcode_tips_cnt">
               <img data-v-5b686f02="" src="https://wwcdn.weixin.qq.com/node/wework/images/IconWarn.ebf07b08cd.svg" class="wwLogin_qrcode_tips_icon">
               <h4 >二维码已过期</h4> <a @click="getAuth2URL()"  href="javascript:;">刷新</a>
             </div>
             </div>
             <div v-show="auth2QrCodeState === 3" class="wwLogin_qrcode_tips"><div  class="wwLogin_qrcode_tips_cnt">
               <img data-v-5b686f02="" src="https://wwcdn.weixin.qq.com/node/wework/images/IconWarn.ebf07b08cd.svg" class="wwLogin_qrcode_tips_icon">
               <h4 >已授权</h4>
             </div>
             </div>
           </div>
         </section>

         <div class="wwLogin_qrcode_desc" >
           请使用企业微信扫描二维码登录
         </div>

       </div>
       <template #footer>
         <el-button @click="bindCancel()">取消</el-button>
       </template>
     </el-dialog>
   </div>
</template>

<script setup name="Profile">
import userAvatar from "./userAvatar";
import userInfo from "./userInfo";
import resetPwd from "./resetPwd";
import VueQrcode from 'vue-qrcode'
import useUserStore from '@/store/modules/user'
import { getUserProfile } from "@/api/manage/system/user";
import {getAuth2BindingUrl,getAuth2LoginState,cropWechatBinding,unbindCropWechat} from "@/api/manage/login";
import {ref} from "vue";
const {proxy} = getCurrentInstance();
const userStore = useUserStore()
const activeTab = ref("userinfo");

const router = useRouter()
const route = useRoute();

const state = reactive({
  user: {},
  roleGroup: {},
  postGroup: {}
});

const open = ref(false)

const auth2Url = ref("")
const auth2QrCodeState = ref(0)
const auth2State = ref("");
const auth2UserId = ref("");
let auth2Timer = null
//dark: '#bbbbbb'  '#363636'
const qrCodeColor = ref({ dark: '#363636', light: '#ffffffff' })


function getUser() {
  getUserProfile().then(response => {
    state.user = response.data;
    state.roleGroup = response.roleGroup;
    state.postGroup = response.postGroup;
  });
};


//绑定微信
function bindCropWeChat(){
  //解除绑定
  if(state.user.cropUserId){
    unbindCropWechat().then(res=>{
      if (res.code === 200){
        proxy.$modal.msgSuccess("解除成功,请重新登录");
        setTimeout(()=>{
          userStore.logOut().then(() => {
            location.href = '/index';
          })
        },1000)

      }
    })
  }else {
    //绑定微信
    open.value = true
    //请求auth2Url
    auth2QrCodeState.value = 0
    getAuth2BindingUrl().then(res => {
      console.log("Auth2链接返回:",res)
      auth2Url.value = res.url
      auth2State.value = res.state
      //开启轮训
      auth2Timer = setInterval(()=>getAuth2UrlBinddingState(),2000)
      qrCodeColor.value.dark = '#363636'
    })
  }

  
}

// 获取当前登录二维码状态
function getAuth2UrlBinddingState(){
  let params = {
    state: auth2State.value
  }
  getAuth2LoginState(params).then(res => {
    console.log('状态返回',res)
    if(res.code === 200){
      auth2QrCodeState.value = res.data.qrcodeState
      auth2UserId.value = res.data.userId
      auth2State.value = res.data.state
    }
    if(auth2QrCodeState.value === 1){
      qrCodeColor.value.dark = '#bbbbbb'
    }
    else if(auth2QrCodeState.value === 2){
      //已过期
      auth2Timer && clearInterval(auth2Timer)
      //重新获取二维码
      qrCodeColor.value.dark = '#bbbbbb'
    }else if(auth2QrCodeState.value === 3){
      //用户已在企业微信授权
      auth2Timer && clearInterval(auth2Timer)
      qrCodeColor.value.dark = '#bbbbbb'
      // 执行绑定操作
      setCropWechatBinding()
    }
  })
}

function bindCancel(){
  open.value = false
  auth2Timer && clearInterval(auth2Timer)
}

function setCropWechatBinding() {
  let params = {
    state: auth2State.value,
    userId: auth2UserId.value
  }
  console.log('企业微信绑定参数：{}',params)
  cropWechatBinding(params).then(res =>{
    proxy.$modal.msgSuccess("绑定成功,请重新登录");
    open.value = false
    setTimeout(()=>{
      userStore.logOut().then(() => {
        location.href = '/index';
      })
    },1000)


  })

}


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
