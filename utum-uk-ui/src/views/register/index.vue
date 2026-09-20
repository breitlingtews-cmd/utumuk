<template>
  <div>
    <div class="loginMainDiv">
      <div class="logo">
        <img
            :src="companyLogo"/>
      </div>

      <!-- 登录模式 -->
      <div class="loginMode">
<!--        <div class="register-title">-->
<!--          <span>用户注册</span>-->
<!--        </div>-->
        <el-divider content-position="left"><span style="font-size: 16px;font-weight: bold;">用户注册</span></el-divider>
      </div>

      <div class="formPanel">
        <!-- 用户名注册 -->
        <el-form ref="registerRef" :model="registerForm" :rules="registerRules" class="register-form">
          <el-form-item prop="username">
            <el-input
                v-model="registerForm.username"
                type="text"
                size="large"
                auto-complete="off"
                placeholder="账号"
            >
              <template #prefix><svg-icon icon-class="user" class="el-input__icon input-icon" /></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="username">
            <el-input
                v-model="registerForm.phonenumber"
                type="text"
                size="large"
                auto-complete="off"
                placeholder="手机号"
            >
              <template #prefix><svg-icon icon-class="phone" class="el-input__icon input-icon" /></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input
                v-model="registerForm.password"
                type="password"
                size="large"
                auto-complete="off"
                placeholder="密码"
                @keyup.enter="handleRegister"
            >
              <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                size="large"
                auto-complete="off"
                placeholder="确认密码"
                @keyup.enter="handleRegister"
            >
              <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="code" >
            <el-input class="input_code" v-model="registerForm.code" @keyup.enter="handleRegister"  placeholder="请输入短信验证码" clearable>
              <template #prefix><svg-icon icon-class="validCode" class="el-input__icon input-icon" /></template>
            </el-input>

            <el-button type="primary" :key="'1' +new Date()"  class="send_code_btn" :disabled="vcodebtn" v-preReClick   @click="sendCode">{{ vcodeText }}</el-button>


          </el-form-item>
        </el-form>
        <!-- 手机登录-->
     
      </div>

      <div class="option-button">
        <el-button
            :loading="loading"
            v-preReClick
            class="loginButton"
            @keyup="handleRegister"
            @click="handleRegister"
            type="primary" round>
          <span v-if="!loading">立即注册|SIGN UP</span>
          <span v-else>注册中...</span>
        </el-button>
        <div style="float: right;">
          <router-link class="link-type" :to="'/login'">使用已有账户登录</router-link>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import {listConfig } from "@/api/manage/system/config";
import { getCodeImg, register,getSmsVcode } from "@/api/manage/login";
import Cookies from "js-cookie";
import { encrypt, decrypt } from "@/utils/jsencrypt";
import useUserStore from '@/store/modules/user'

import Logo  from '@/assets/logo/logo.png'
import {ElMessageBox} from "element-plus";
import {RegularExpression} from "@/utils/regularExpression"

const userStore = useUserStore()
const route = useRoute();
const router = useRouter();
const { proxy } = getCurrentInstance();
const companyLogo = ref()

//验证码按钮状态
const vcodebtn = ref(true)
// 验证码按钮定时器
let timer = null; // 定时器
// 验证码按钮文本
const vcodeText = ref('发送验证码')
// 发送倒计时
const cooldown = ref(30); // 初始倒计时秒数


const registerForm = ref({
  phonenumber: "",
  username: "",
  password: "",
  confirmPassword: "",
  code: "",
  uuid: ""
});
const equalToPassword = (rule, value, callback) => {
  if (registerForm.value.password !== value) {
    callback(new Error("两次输入的密码不一致"));
  } else {
    callback();
  }
};


const registerRules = {
  phonenumber: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: RegularExpression.phone, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  username: [
    { required: true, trigger: "blur", message: "请输入您的账号" },
    { min: 2, max: 20, message: "用户账号长度必须介于 2 和 20 之间", trigger: "blur" }
  ],
  password: [
    { required: true, trigger: "blur", message: "请输入您的密码" },
    { min: 5, max: 20, message: "用户密码长度必须介于 5 和 20 之间", trigger: "blur" }
  ],
  confirmPassword: [
    { required: true, trigger: "blur", message: "请再次输入您的密码" },
    { required: true, validator: equalToPassword, trigger: "blur" }
  ],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
};


onMounted(() => {
  getCompanyLogo()
})

watch(() => registerForm.value.phonenumber, (newValue, oldValue) => {
  vcodebtn.value = !RegularExpression.phone.test(newValue);
})

// 倒计时函数
function startCooldown() {
  cooldown.value = 30;
  clearInterval(timer);
  timer = setInterval(() => {
    cooldown.value--;
    vcodeText.value = `${cooldown.value}秒后重试`;
    if (cooldown.value <= 0) {
      vcodeText.value="发送验证码"
      vcodebtn.value = false
      clearInterval(timer);
    }
  }, 1000);
}

// 验证码按钮可用倒计时
function enableSendAfter() {
  startCooldown();
  vcodebtn.value = true; // 禁用按钮
  vcodeText.value = `${cooldown.value}秒后重试`;
}

// 重置倒计时函数
function resetCooldown() {
  vcodebtn.value = false; // 启用按钮
  vcodeText.value = "发送验证码";
  clearInterval(timer);
}

/**
 * 发送验证码
 */
function sendCode() {
  if(registerForm.value.phonenumber !== null){
    let par = {phonenumber: registerForm.value.phonenumber,type: 1}
    console.log('手机号:',par)
    getSmsVcode(par).then(response => {
      console.log('验证码发送结果',response)
      if(response.code == 200){
        enableSendAfter()
        proxy.$modal.msgSuccess("发送成功");
      } else {
        proxy.$modal.msgWarning("发送失败");
      }
    });
  }
}






const codeUrl = ref("");
const loading = ref(false);
// 验证码开关
const captchaEnabled = ref(true);
// 注册开关

const redirect = ref(undefined);

watch(route, (newRoute) => {
  redirect.value = newRoute.query && newRoute.query.redirect;
}, { immediate: true });





function handleRegister() {
  proxy.$refs.registerRef.validate(valid => {
    if (valid) {
      loading.value = true;
      register(registerForm.value).then(res => {
        const username = registerForm.value.username;
        Cookies.set("username", registerForm.value.username, { expires: 30 });
        Cookies.set("password", encrypt(registerForm.value.password), { expires: 30 });

        ElMessageBox.alert("<font color='red'>恭喜你，您的账号 " + username + " 注册成功！</font>", "系统提示", {
          dangerouslyUseHTMLString: true,
          type: "success",
        }).then(() => {
          router.push("/login");
        }).catch(() => {});
      }).catch(() => {
        loading.value = false;
        // if (captchaEnabled) {
        //   getCode();
        // }
      });
    }
  });
}

function getCode() {
  getCodeImg().then(res => {
    captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled;
    if (captchaEnabled.value) {
      codeUrl.value = "data:image/gif;base64," + res.img;
      registerForm.value.uuid = res.uuid;
    }
  });
}




function getCompanyLogo(){
  listConfig({configKey:'system.companyLogo'}).then(res => {
    if(res.code == 200 && res.rows && res.rows.length > 0){
      console.log('公司logo返回',res.rows[0])
      if(res.rows[0].configResource == ''){
        companyLogo.value = Logo
      } else {
        companyLogo.value = res.rows[0].configResource?.split(',')? res.rows[0].configResource?.split(',')?.[0] : Logo
      }
    } else {

      companyLogo.value = Logo
    }
  })
}
// getCode();

</script>

<style scoped>
.login-type {
  margin-top: 20px;
  width: 80%;
  font-weight: 800;
  color: #2f334f;
  line-height: 18px;
  text-align: center;
}
.login-type-item{
  width: 50%;
  font-size: 16px;
  background: transparent;
}

:deep(.login-type li:nth-child(2)) {
  margin-left: 20px;
}
:deep(.el-menu--horizontal > .el-menu-item.is-active) {
  border-bottom: 2px solid #fd6c40;
  color: #fd6c40;
  background: white;
}

.registerTarget {
  font-size: 20px;
  width: 80%;
  margin-left: 10%;
  margin-top: 27px;
  text-align: left;
}

.loginMode {
  display: flex;
  justify-content: center;
  align-items: center;
  /* margin-top: -4%; */
  /* margin-left: 40px; */
  /* width: 280px; */
}

.register-title{
  width: 100%;
  margin-top: 25px;
  display: flex;
  font-size: 16px;
  font-weight: bold;
  padding-left: 42px;
  flex-direction: row;
  cursor: default;
  align-items: center;
  justify-content: start;
}


.wraningInfo {
  margin-top: 10px;
  margin-left: 10%;
  text-align: left;
  width: 80%;
  color: red;
  font-size: 13px;
}
.loginButton {
  height: 38px;
  width: 80%;

  border-radius: 40px;
}

.loginButton:hover {
  height: 38px;
  width: 80%;

  border-radius: 40px !important;
}



.loginMainDiv {
  width: 432px;
  height: 556px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: #ffffff;
  border-radius: 22px 22px 22px 22px;
  box-shadow: 0 2px 4px rgb(0 0 0 / 12%), 0 0 6px rgb(0 0 0 / 4%);
}
.logo{
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  align-content: center;

}

.logo img {
  vertical-align: middle;
  height: 72px;

  object-fit: contain;
}
.option-button{
  width: 100%;
  display: flex;
  padding: 5px;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  align-content: center;
}

.formPanel{
  width: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}


.register-form {
  border-radius: 6px;
  background: #ffffff;
  width: 400px;
  padding: 5px 25px 5px 25px;
.el-input {
  height: 40px;
input {
  height: 40px;
}
}
.input-icon {
  height: 39px;
  width: 14px;
  margin-left: 0px;
}
}
.login-tip {
  font-size: 13px;
  text-align: center;
  color: #bfbfbf;
}
.login-code {
  width: 33%;
  height: 40px;
  float: right;
img {
  cursor: pointer;
  vertical-align: middle;
}
}
.login-code-img {
  height: 40px;
  padding-left: 12px;
}

.login-option{
  width: 100%;
  display: flex;
  height: 40px;
  flex-direction: row;
  align-items: center;
}
.login-option-left{
  display: flex;
  align-items: center;
  align-content: center;
  flex-direction: row;
  width: 25%;
}
.login-option-right{
  display: flex;
  flex-direction: row;
  justify-content: flex-end;
  width: 75%;
  height: 100%;
}
.app-download{
  height: 100%;
  margin-right: 5px;

}
.user-register{
  height: 100%;

}
.register-code {
  width: 33%;
  height: 40px;
  float: right;
img {
  cursor: pointer;
  vertical-align: middle;
}
}

.register-code-img {
  height: 40px;
  padding-left: 12px;
}

.input_code{
  height: 32px;
  width: 70%;
}
.send_code_btn{
  height: 32px;
  width: 25%;
  margin-left: 5% ;;
}
</style>