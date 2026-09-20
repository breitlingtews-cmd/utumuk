<template>
  <view class="pwd-retrieve-container">
    <uni-forms ref="form" :value="user" labelWidth="80px">
      <uni-forms-item name="oldPassword" label="旧密码">
        <uni-easyinput type="password" v-model="user.oldPassword" placeholder="请输入旧密码" />
      </uni-forms-item>
      <uni-forms-item name="newPassword" label="新密码">
        <uni-easyinput type="password" v-model="user.newPassword" placeholder="请输入新密码" />
      </uni-forms-item>
      <uni-forms-item name="confirmPassword" label="确认密码">
        <uni-easyinput type="password" v-model="user.confirmPassword" placeholder="请确认新密码" />
      </uni-forms-item>
      <button v-debounce class="primary-button" @click="submit">提交</button>
    </uni-forms>
  </view>
</template>

<script>
  import { updateUserPwd } from "@/api/system/user"
  import {encrypt} from "@/utils/jsencrypt.js";

  export default {
    data() {
      return {
        user: {
          oldPassword: undefined,
          newPassword: undefined,
          confirmPassword: undefined
        },
        rules: {
          oldPassword: {
            rules: [{
              required: true,
              errorMessage: '旧密码不能为空'
            }]
          },
          newPassword: {
            rules: [{
                required: true,
                errorMessage: '新密码不能为空',
              },
              {
                validateFunction: this.validatePassword,
                errorMessage: '密码长度至少为10位，必须包含数字、大小写字母、特殊字符'
              }
            ]
          },
          confirmPassword: {
            rules: [{
                required: true,
                errorMessage: '确认密码不能为空'
              }, {
                validateFunction: (rule, value, data) => data.newPassword === value,
                errorMessage: '两次输入的密码不一致'
              }
            ]
          }
        }
      }
    },
    onReady() {
      this.$refs.form.setRules(this.rules)
    },
    methods: {
      validatePassword(rule, value) {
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
        return true;
      },
      submit() {
        this.$refs.form.validate().then(res => {
          let newPasswordEncrypt = encrypt(this.user.newPassword);
          let oldPasswordEncrypt = encrypt(this.user.oldPassword);
          updateUserPwd(oldPasswordEncrypt, newPasswordEncrypt).then(response => {
			uni.showToast({
			  title: '修改成功',
			  mask: false,
			  duration: 1000
			});
			uni.navigateBack();
          })
		  
        })
      }
    }
  }
</script>

<style lang="scss">
  page {
    background-color: #ffffff;
  }

  .pwd-retrieve-container {
    padding-top: 36rpx;
    padding: 15px;
  }
</style>
