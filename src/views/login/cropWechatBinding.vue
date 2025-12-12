<template>
<!--  <div>code:{{code}}</div>-->
<!--  <div>state:{{state}}</div>-->
<!--  <div>userInfo:{{userInfo}}</div>-->
  <div class="auth2Login-div">
    <div class="auth2Login-title">
      <span>用户授权绑定</span>
    </div>
    <div class="member-profile" v-loading="profilLoading">
      <img :src="memberProfile" class="member-profile-img"/>
      <span class="member-profile-name">
        {{memberName}}
      </span>
    </div>

    <div class="member-login-btn">
      <el-button :loading="loading" v-preReClick class="loginButton"  @click="authBindingForCropWechat" type="primary"
                 round>
        <span v-if="!loading">立即绑定</span>
        <span v-else>绑 定 中...</span>
      </el-button>

    </div>


  </div>

</template>

<script setup>
import {getCropWechatPrivateUserInfo,authLogin,getAuth2LoginState,getCropWechatPrivateUserInfoForBinding} from "@/api/manage/login";
const route = useRoute();
const router = useRouter();

const code = ref(null)
const state = ref(null)
const userInfo = ref(null)
const loading = ref(false)
const memberName = ref(null)
const memberProfile = ref(null)
const profilLoading = ref(true)
let timer  = null
onMounted(()=>{
  setTimeout(()=>{
    CropWechatPrivateUserInfo()
  },1000)

})

watch(route, (newRoute) => {
  code.value = newRoute.query && newRoute.query.code;
  state.value = newRoute.query && newRoute.query.state;
}, { immediate: true });


function CropWechatPrivateUserInfo(){
  getCropWechatPrivateUserInfoForBinding({code:code.value,state:state.value}).then(res=>{
    console.log('获取企业微信隐私信息结果',res)
    userInfo.value = res
    memberName.value = res.member.name
    memberProfile.value = res.data.avatar
    profilLoading.value = false
  })
}

function authBindingForCropWechat(){
  authLogin({state:state.value}).then(res=>{
    // 轮训查询是否登录成功
    timer = setInterval(()=>{
      getAuth2UrlLoginState()
    },1500)
  })
}

function getAuth2UrlLoginState(){
  loading.value = true
  let params = {
    state: state.value
  }
  getAuth2LoginState(params).then(res => {
    console.log('状态返回',res)
    if(res.code === 200){
      if(res.data.qrcodeState === 2){
        timer && clearInterval(timer)
      }else if(res.data.qrcodeState === 4){
        timer && clearInterval(timer)
        loading.value = false
        router.push('/cropWeChatBindingSuccess')
      }
    }
  })
}



</script>

<style scoped lang="scss">
.auth2Login-div{
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  //justify-content: center;
  align-items: center;
  padding-left: 5%;
  padding-right: 5%;
  padding-top: 2%;
}

.auth2Login-title{
  display: flex;
  flex-direction: row;
  justify-content: center;
  //align-items: center;
  width: 100%;
  height: 10%;
}
.auth2Login-title span{
  font-size: large;
  font-weight: bold;
}
.member-profile{
  display: flex;
  flex-direction: column;
  margin-top: 5%;
  justify-content: center;
  height: 70%;
}

.member-profile-img{
  width: 60px;
  height: 60px;
  border-radius: 5px;
}
.member-profile-name{
  line-height: 60px;
  font-size: 13px;
}

.member-login-btn{
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  align-items: center;
  align-content: center;
  height: 15%;
  width: 100%;
}
.loginButton {
  height: 50px;
  width: 80%;
  border-radius: 20px;
  background-color: #3875C6;
}

.loginButton:hover {
  height: 50px;
  width: 80%;
  border-radius: 20px !important;
}

</style>