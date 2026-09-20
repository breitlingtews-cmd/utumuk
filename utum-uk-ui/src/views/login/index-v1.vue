<template>
  <div>
    <div class="loginMainDiv">
      <div class="logo">
        <img :src="companyLogo" />
      </div>

      <!-- 登录模式 -->
      <div class="loginMode">
        <el-menu :default-active="currentIndex" :ellipsis="false" class="login-type" mode="horizontal"
          @select="handleSelect">
          <el-menu-item class="login-type-item" index="1">手机号登录</el-menu-item>
          <el-menu-item class="login-type-item" index="2">用户名登录</el-menu-item>
        </el-menu>
      </div>

      <div class="formPanel">
        <!-- 用户名登录 -->
        <el-form v-if="logoinType === 2" :key="'userNameLoginForm'" ref="userNameLoginRef" :model="userNameLoginForm"
          :rules="userNameLoginRules" class="login-form">
          <el-form-item prop="username">
            <el-input v-model="userNameLoginForm.username" type="text" size="large" auto-complete="off"
              placeholder="账号">
              <template #prefix><svg-icon icon-class="user" class="el-input__icon input-icon" /></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="userNameLoginForm.password" type="password" size="large" auto-complete="off"
              placeholder="密码" @keyup.enter="login">
              <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="code" v-if="captchaEnabled">
            <el-input v-model="userNameLoginForm.code" size="large" auto-complete="off" placeholder="验证码"
              style="width: 63%" @keyup.enter="login">
              <template #prefix><svg-icon icon-class="validCode" class="el-input__icon input-icon" /></template>
            </el-input>
            <div class="login-code">
              <img :src="codeUrl" @click="getCode" class="login-code-img" />
            </div>
          </el-form-item>
          <div class="login-option">
            <div class="login-option-left">
              <el-checkbox v-model="userNameLoginForm.rememberMe" style="margin:0px 0px 25px 0px;">记住密码</el-checkbox>
            </div>

            <div class="login-option-right">
              <div class="app-download">
                <el-popover placement="top" :width="300" trigger="hover">
                  <div class="app-rqcode">
                    <div class="android">
                      <vue-qrcode :value="androidqr" width="100"></vue-qrcode>
                      <!-- <div class="code" id="androidqr"></div> -->
                      <div>安卓</div>
                    </div>
                    <div class="ios">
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
        <!-- 手机登录-->
        <el-form v-if="logoinType === 1" :key="'phoneLoginForm'" ref="phoneLoginRef" :model="phoneLoginForm"
          :rules="phoneLoginRules" class="login-form">
          <el-form-item prop="phonenumber">
            <el-input v-model="phoneLoginForm.phonenumber" type="text" size="large" auto-complete="off"
              placeholder="手机号">
              <template #prefix><svg-icon icon-class="phone" class="el-input__icon input-icon" /></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="phoneLoginForm.password" type="password" size="large" auto-complete="off"
              placeholder="密码" @keyup.enter="login">
              <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="code" v-if="captchaEnabled">
            <el-input v-model="phoneLoginForm.code" size="large" auto-complete="off" placeholder="验证码"
              style="width: 63%" @keyup.enter="login">
              <template #prefix><svg-icon icon-class="validCode" class="el-input__icon input-icon" /></template>
            </el-input>
            <div class="login-code">
              <img :src="codeUrl" @click="getCode" class="login-code-img" />
            </div>
          </el-form-item>
          <div class="login-option">
            <div class="login-option-left">
              <el-checkbox v-model="phoneLoginForm.rememberMe" style="margin:0px 0px 25px 0px;">记住密码</el-checkbox>
            </div>

            <div class="login-option-right">
              <div class="app-download">
                <el-link type="primary">App下载</el-link>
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
      <div class="option-button">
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
import { listConfig } from "@/api/manage/system/config";
import { getCodeImg } from "@/api/manage/login";
import Cookies from "js-cookie";
import { encrypt, decrypt } from "@/utils/jsencrypt";
import useUserStore from '@/store/modules/user'
import Logo from '@/assets/logo/logo.png'
import VueQrcode from 'vue-qrcode'
import { ref } from "vue";

const userStore = useUserStore()
const route = useRoute();
const router = useRouter();
const { proxy } = getCurrentInstance();
const companyLogo = ref(null)
const currentIndex = ref('2');

const logoinType = ref(2)

const userNameLoginRef = ref(null)
const phoneLoginRef = ref(null)
const androidqr = ref("")
const iosqr = ref("")
listConfig({configKey:'system.app.android'}).then(res => {
    if (res.code === 200) {
      androidqr.value = window.location.origin+res.rows[0].configResource
    }
})

listConfig({configKey:'system.app.ios'}).then(res => {
    if (res.code === 200) {
      iosqr.value = res.rows[0].configValue
    }
})


//手机登录表单
const phoneLoginForm = ref({
  phonenumber: "15771013096",
  password: "admin123",
  rememberMe: false,
  code: "",
  uuid: ""
});

//用户名登录表单
const userNameLoginForm = ref({
  username: "admin",
  password: "admin123",
  rememberMe: false,
  code: "",
  uuid: ""
});


const userNameLoginRules = {
  username: [{ required: true, trigger: "blur", message: "请输入您的账号" }],
  password: [{ required: true, trigger: "blur", message: "请输入您的密码" }],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
};

const phoneLoginRules = {
  phonenumber: [{ required: true, trigger: "blur", message: "请输入您的手机号" }],
  password: [{ required: true, trigger: "blur", message: "请输入您的密码" }],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
};


const codeUrl = ref("");
const loading = ref(false);
// 验证码开关
const captchaEnabled = ref(true);
// 注册开关
const register = ref(false);
const redirect = ref(undefined);



onMounted(() => {
  getCompanyLogo()
  getRegisterEnable()
})

watch(route, (newRoute) => {
  redirect.value = newRoute.query && newRoute.query.redirect;
}, { immediate: true });


function handleSelect(e) {
  console.log('选择登录方式', e)
  logoinType.value = Number(e)
}

function handlePhoneLogin() {

  proxy.$refs.phoneLoginRef.validate(valid => {
    if (valid) {
      console.log('手机登录校验完成')
      loading.value = true;
      // 勾选了需要记住密码设置在 cookie 中设置记住用户名和密码
      if (phoneLoginForm.value.rememberMe) {
        Cookies.set("phonenumber", phoneLoginForm.value.phonenumber, { expires: 30 });
        Cookies.set("password", encrypt(phoneLoginForm.value.password), { expires: 30 });
        Cookies.set("rememberMe", phoneLoginForm.value.rememberMe, { expires: 30 });
      } else {
        // 否则移除
        Cookies.remove("phonenumber");
        Cookies.remove("password");
        Cookies.remove("rememberMe");
      }
      // 调用action的登录方法
      userStore.login({ type: logoinType.value, ...phoneLoginForm.value }).then(() => {
        const query = route.query;
        const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
          if (cur !== "redirect") {
            acc[cur] = query[cur];
          }
          return acc;
        }, {});
        router.push({ path: redirect.value || "/", query: otherQueryParams });
      }).catch(() => {
        loading.value = false;
        // 重新获取验证码
        if (captchaEnabled.value) {
          getCode();
        }
      });
    }
  });
}


function handleUserNameLogin() {

  proxy.$refs.userNameLoginRef.validate(valid => {
    if (valid) {
      console.log('用户名登录校验完成')
      loading.value = true;
      // 勾选了需要记住密码设置在 cookie 中设置记住用户名和密码
      if (userNameLoginForm.value.rememberMe) {
        Cookies.set("username", userNameLoginForm.value.username, { expires: 30 });
        Cookies.set("password", encrypt(userNameLoginForm.value.password), { expires: 30 });
        Cookies.set("rememberMe", userNameLoginForm.value.rememberMe, { expires: 30 });
      } else {
        // 否则移除
        Cookies.remove("username");
        Cookies.remove("password");
        Cookies.remove("rememberMe");
      }
      // 调用action的登录方法
      userStore.login({ type: logoinType.value, ...userNameLoginForm.value }).then(() => {
        const query = route.query;
        const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
          if (cur !== "redirect") {
            acc[cur] = query[cur];
          }
          return acc;
        }, {});
        router.push({ path: redirect.value || "/", query: otherQueryParams });
      }).catch(() => {
        loading.value = false;
        // 重新获取验证码
        if (captchaEnabled.value) {
          getCode();
        }
      });
    }
  });
}

function login() {
  console.log('进入登录方法')
  if (logoinType.value === 1) {
    console.log('手机号登录')
    handlePhoneLogin()

  } else {
    console.log('用户名登录')
    handleUserNameLogin()
  }
}

function getCode() {
  getCodeImg().then(res => {
    captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled;
    if (captchaEnabled.value) {
      codeUrl.value = "data:image/gif;base64," + res.img;
      userNameLoginForm.value.uuid = res.uuid;
      phoneLoginForm.value.uuid = res.uuid;
    }
  });
}

function getCookie() {
  const username = Cookies.get("username");
  const password = Cookies.get("password");
  const rememberMe = Cookies.get("rememberMe");
  userNameLoginForm.value = {
    username: username === undefined ? userNameLoginForm.value.username : username,
    password: password === undefined ? userNameLoginForm.value.password : decrypt(password),
    rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
  };
  phoneLoginForm.value = {
    username: username === undefined ? phoneLoginForm.value.username : username,
    password: password === undefined ? phoneLoginForm.value.password : decrypt(password),
    rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
  };
}

function getCompanyLogo() {
  listConfig({ configKey: 'system.companyLogo' }).then(res => {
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
  listConfig({ configKey: 'sys.account.registerUser' }).then(res => {
    if (res.code == 200 && res.rows && res.rows.length > 0) {
      console.log('是否开启注册', res.rows[0])
      register.value = res.rows[0].configValue
    } else {
      register.value = 'false'
    }
    console.log('是否开启注册', register.value)
  })
}

getCode();
getCookie();
</script>

<style scoped>
.android {
  flex: 1;
  height: 100%;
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
  width: 75%;
  height: 100%;
}

.app-download {
  height: 100%;
  margin-right: 5px;

}

.user-register {
  height: 100%;

}
</style>