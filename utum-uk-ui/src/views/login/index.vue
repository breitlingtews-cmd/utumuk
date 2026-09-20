<template>
  <div>
    <div class="loginMainDiv">
      <div class="logo">
        <img :src="companyLogo"/>
      </div>

      <!-- 登录模式 -->
      <div class="loginMode">
        <el-divider content-position="left"><span style="font-size: 16px;font-weight: bold;">用户登录</span>
        </el-divider>
      </div>

      <div  class="formPanel">
        <!-- 用户名登录 -->
        <el-form v-show="logoinType === 3" ref="userNameOrPhoneLoginRef" :model="userNameOrPhoneLoginForm"
                 :rules="userNameOrPhoneLoginRules" class="login-form">
          <el-form-item prop="username">
            <el-input v-model="userNameOrPhoneLoginForm.username" type="text" size="large" auto-complete="off"
                      placeholder="手机号或用户名">
              <template #prefix>
                <svg-icon icon-class="user" class="el-input__icon input-icon"/>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="userNameOrPhoneLoginForm.password" :type="passwordVisible ? 'text' : 'password'"
                      size="large" auto-complete="off" placeholder="密码" @keyup.enter="login">
              <template #prefix>
                <svg-icon icon-class="password" class="el-input__icon input-icon"/>
              </template>
              <template #suffix>
                <svg-icon :icon-class="passwordVisible ? 'eye-open' : 'eye'"
                         class="el-input__icon input-icon password-toggle"
                         @click="togglePasswordVisibility"/>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="code" v-if="captchaEnabled">
            <el-input v-model="userNameOrPhoneLoginForm.code" size="large" auto-complete="off" placeholder="验证码"
                      style="width: 63%" @keyup.enter="login">
              <template #prefix>
                <svg-icon icon-class="validCode" class="el-input__icon input-icon"/>
              </template>
            </el-input>
            <div class="login-code">
              <img :src="codeUrl" @click="getCode" class="login-code-img"/>
            </div>
          </el-form-item>
          <div v-if="loginErrorMsg" class="login-error-tip">
            <el-icon><WarningFilled /></el-icon>
            <span>{{ loginErrorMsg }}</span>
          </div>
          <div class="login-option">
            <div class="login-option-left">
              <el-checkbox v-model="userNameOrPhoneLoginForm.rememberMe" style="margin:0px 0px 25px 0px;">记住密码
              </el-checkbox>
            </div>

            <div class="login-option-right">
              <div class="survey-assistant-download" v-if="surveyAssistantDownloadUrl">
                <el-link
                  type="primary"
                  :href="surveyAssistantDownloadUrl"
                  target="_blank"
                  download
                >勘察报告辅助软件下载</el-link>
              </div>
              <div class="app-download">
                <el-popover placement="top" :width="100" trigger="hover">
                  <div class="app-rqcode">
                    <div class="android">
                      <vue-qrcode :value="androidqr" width="100"></vue-qrcode>
                      <!-- <div class="code" id="androidqr"></div> -->
                      <div>安卓</div>
                    </div>
                    <div class="ios" v-if="false">
                      <vue-qrcode :value="iosqr" width="100"></vue-qrcode>
                      <div>苹果</div>

                    </div>
                  </div>
                  <template #reference>
                    <el-link type="primary">App下载</el-link>
                  </template>
                </el-popover>

              </div>
              <div class="user-register" v-if="register == 'true'">
                <router-link class="link-type" :to="'/register'">立即注册</router-link>
              </div>
            </div>

          </div>
        </el-form>

      </div>

      <!--登录选项-->
      <!--      <div class="registerTarget">-->
      <!--        <el-popover placement="top" width="280" trigger="hover">-->
      <!--          <div style="display: flex; flex-direction: row;">-->
      <!--            <div id="android_qr"> android</div>-->
      <!--            <div style="width: 20px"></div>-->
      <!--            <div id="ios_qr"> ios</div></div>-->
      <!--          <el-button type="text" slot="reference">app下载</el-button></el-popover>-->
      <!--      </div>-->
      <div v-show="logoinType === 3" class="option-button">
        <el-button :loading="loading" v-preReClick class="loginButton" @keyup="login" @click="login" type="primary"
                   round>
          <span v-if="!loading">立即登录|SIGN IN</span>
          <span v-else>登 录 中...</span>
        </el-button>
      </div>

    </div>
  </div>
</template>

<script setup>
import {listConfig} from "@/api/manage/system/config";
import {getCodeImg} from "@/api/manage/login";
import Cookies from "js-cookie";
import {encrypt, decrypt} from "@/utils/jsencrypt";
import useUserStore from '@/store/modules/user'
import Logo from '@/assets/logo/logo.png'
import VueQrcode from 'vue-qrcode'
import {ref} from "vue";
import {WarningFilled} from '@element-plus/icons-vue'
const userStore = useUserStore()
const route = useRoute();
const router = useRouter();
const {proxy} = getCurrentInstance();
const companyLogo = ref(null)

// 手机号或用户名均可方式
const logoinType = ref(3)

const currentIndex = ref('3');


const userNameOrPhoneLoginRef = ref(null)
const androidqr = ref("")
const iosqr = ref("")
const surveyAssistantDownloadUrl = ref("")
const auth2Url = ref("")


const auth2QrCodeState = ref(0)
const auth2State = ref("");
const auth2UserId = ref("");

//dark: '#bbbbbb'  '#363636'
const qrCodeColor = ref({ dark: '#363636', light: '#ffffffff' })

let auth2Timer = null

listConfig({configKey: 'system.app.android'}).then(res => {
  const config = getFirstConfigRow(res)
  if (config) {
    androidqr.value = resolveConfigUrl(config)
  }
})

listConfig({configKey: 'system.app.ios'}).then(res => {
  const config = getFirstConfigRow(res)
  if (config) {
    iosqr.value = resolveConfigUrl(config)
  }
})

listConfig({configKey: 'system.survey.report.assistant'}).then(res => {
  const config = getFirstConfigRow(res)
  if (config) {
    surveyAssistantDownloadUrl.value = resolveConfigUrl(config)
  }
})

function getFirstConfigRow(res) {
  return res?.code === 200 && res.rows && res.rows.length > 0 ? res.rows[0] : null
}

function resolveConfigUrl(config) {
  const url = config?.configResource || config?.configValue || ""
  if (!url) {
    return ""
  }
  if (/^(https?:)?\/\//.test(url)) {
    return url
  }
  return `${window.location.origin}${url.startsWith("/") ? "" : "/"}${url}`
}


//用户名登录表单
const userNameOrPhoneLoginForm = ref({
  /*  username: "admin",
    password: "admin123",*/
  username: "",
  password: "",
  rememberMe: false,
  code: "",
  uuid: ""
});


const userNameOrPhoneLoginRules = {
  username: [{required: true, trigger: "blur", message: "请输入您的账号或手机号码"}],
  password: [{required: true, trigger: "blur", message: "请输入您的密码"}],
  code: [{required: true, trigger: "change", message: "请输入验证码"}]
};


const codeUrl = ref("");
const loading = ref(false);
// 验证码开关
const captchaEnabled = ref(true);
// 注册开关
const register = ref(false);
const redirect = ref(undefined);
// 密码可见性控制
const passwordVisible = ref(false);
// 登录错误提示信息
const loginErrorMsg = ref('');

// let wwLogin = null
onMounted(() => {
  getCompanyLogo()
  getRegisterEnable()
})

watch(route, (newRoute) => {
  redirect.value = newRoute.query && newRoute.query.redirect;
}, {immediate: true});


function isStrongPassword  (value)  {
  if (!value) {
    return false;
  }

  // 检查长度
  if (value.length < 10) {
    return false;
  }

  // 检查是否包含数字
  if (!/\d/.test(value)) {

    return false;
  }

  // 检查是否包含小写字母
  if (!/[a-z]/.test(value)) {

    return false;
  }

  // 检查是否包含大写字母
  if (!/[A-Z]/.test(value)) {
    return false;
  }

  // 检查是否包含特殊字符
  if (!/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(value)) {

    return false;
  }
  return true
}


function handleUserNameOrPhoneLogin() {

  proxy.$refs.userNameOrPhoneLoginRef.validate(valid => {
    if (valid) {
      console.log('用户名登录校验完成')
      loading.value = true;
      // 清空之前的错误提示
      loginErrorMsg.value = '';
      // 勾选了需要记住密码设置在 cookie 中设置记住用户名和密码
      if (userNameOrPhoneLoginForm.value.rememberMe) {
        Cookies.set("username", userNameOrPhoneLoginForm.value.username, {expires: 30});
        Cookies.set("password", encrypt(userNameOrPhoneLoginForm.value.password), {expires: 30});
        Cookies.set("rememberMe", userNameOrPhoneLoginForm.value.rememberMe, {expires: 30});
      } else {
        // 否则移除
        Cookies.remove("username");
        Cookies.remove("password");
        Cookies.remove("rememberMe");
      }

      let strongPassword = isStrongPassword(userNameOrPhoneLoginForm.value.password)
      // 对密码进行加密处理 (type=2用户名密码登录 或 type=3用户名手机号均可登录)
      let loginParams = { ...userNameOrPhoneLoginForm.value };
      console.log('登录前参数:', { type: logoinType.value, password: loginParams.password, passwordLength: loginParams.password.length });
      if (logoinType.value === 2 || logoinType.value === 3) {
        try {
          loginParams.password = encrypt(loginParams.password);
          console.log('加密后密码:', loginParams.password.substring(0, 50) + '...', '长度:', loginParams.password.length);
        } catch (error) {
          console.error('密码加密失败:', error);
          proxy.$message.error('密码加密失败，请重试');
          loading.value = false;
          return;
        }
      }

      // 调用action的登录方法
      userStore.login({type: logoinType.value, ...loginParams}).then(() => {
        const query = route.query;
        const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
          if (cur !== "redirect") {
            acc[cur] = query[cur];
          }
          return acc;
        }, {});
        //是否弱密码
        otherQueryParams.strongPassword = strongPassword
        router.push({path: redirect.value || "/", query: otherQueryParams});
      }).catch((error) => {
        loading.value = false;
        // 提取后端返回的错误消息并展示在表单内
        const errMsg = error?.message || error?.msg || (typeof error === 'string' ? error : '');
        if (errMsg) {
          loginErrorMsg.value = errMsg;
        }
        // 重新获取验证码
        if (captchaEnabled.value) {
          getCode();
        }
      });
    }
  });
}

function login() {
  handleUserNameOrPhoneLogin()
}

function getCode() {
  getCodeImg().then(res => {
    captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled;
    if (captchaEnabled.value) {
      codeUrl.value = "data:image/gif;base64," + res.img;
      userNameOrPhoneLoginForm.value.uuid = res.uuid;
    }
  });
}

function getCookie() {
  const username = Cookies.get("username");
  const password = Cookies.get("password");
  const rememberMe = Cookies.get("rememberMe");
  userNameOrPhoneLoginForm.value = {
    username: username === undefined ? userNameOrPhoneLoginForm.value.username : username,
    password: password === undefined ? userNameOrPhoneLoginForm.value.password : (password ? decrypt(password) : ""),
    rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
  };
}

function getCompanyLogo() {
  listConfig({configKey: 'system.companyLogo'}).then(res => {
    if (res.code == 200 && res.rows && res.rows.length > 0) {
      console.log('公司logo返回', res.rows[0])
      if (res.rows[0].configResource == '' || res.rows[0].configResource == null) {
        companyLogo.value = Logo
      } else {
        companyLogo.value = res.rows[0].configResource?.split(',') ? res.rows[0].configResource?.split(',')?.[0] : Logo
      }
    } else {

      companyLogo.value = Logo
    }
  })
}


function getRegisterEnable() {
  listConfig({configKey: 'sys.account.registerUser'}).then(res => {
    if (res.code == 200 && res.rows && res.rows.length > 0) {
      console.log('是否开启注册', res.rows[0])
      register.value = res.rows[0].configValue
    } else {
      register.value = 'false'
    }
    console.log('是否开启注册', register.value)
  })
}

// 切换密码可见性
function togglePasswordVisibility() {
  passwordVisible.value = !passwordVisible.value
}


getCode();
getCookie();
</script>

<style scoped>
.android {
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-content: center;
  align-items: center;
  justify-items: center;
  justify-content: center;
}

.ios {
  flex: 1;
  height: 100%;
  flex-direction: column;
  align-content: center;
  align-items: center;
  justify-items: center;
  justify-content: center;

}

.app-rqcode {
  height: 120px;
  display: flex;
  flex-direction: row;
}

.login-type {
  margin-top: 20px;
  width: 80%;
  font-weight: 800;
  color: #2f334f;
  line-height: 18px;
  text-align: center;
}

.login-type-item {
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

.logo {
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

.option-button {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  align-content: center;
}

.formPanel {
  width: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}


.login-form {
  border-radius: 6px;
  background: #ffffff;
  width: 400px;
  padding: 25px 25px 5px 25px;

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

.password-toggle {
  cursor: pointer;
  margin-right: 5px;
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

.login-option {
  width: 100%;
  display: flex;
  height: 40px;
  flex-direction: row;
  align-items: center;
}

.login-option-left {
  display: flex;
  align-items: center;
  align-content: center;
  flex-direction: row;
  width: 25%;
}

.login-option-right {
  display: flex;
  flex-direction: row;
  justify-content: flex-end;
  align-items: center;
  gap: 8px;
  width: 75%;
  height: 100%;
}

.survey-assistant-download {
  height: 100%;
  white-space: nowrap;
}

.app-download {
  height: 100%;

}

.user-register {
  height: 100%;

}
/*#qr_login{*/
/*  width: 100%;*/
/*  height: 100%;*/
/*}*/
/*#qr_login iframe {*/
/*    width: 100%;*/
/*}*/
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

.login-error-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  margin-bottom: 12px;
  background-color: #fef0f0;
  border: 1px solid #fde2e2;
  border-radius: 4px;
  color: #f56c6c;
  font-size: 13px;
  line-height: 1.4;
  animation: fadeIn 0.3s ease-in-out;
}

.login-error-tip .el-icon {
  font-size: 16px;
  flex-shrink: 0;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-5px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
