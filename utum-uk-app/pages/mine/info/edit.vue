<template>
  <view class="container">
    <view class="example">
      <uni-forms ref="form" :model="user" labelWidth="80px">
        <uni-forms-item label="用户昵称" name="nickName">
          <uni-easyinput v-model="user.nickName" placeholder="请输入昵称" />
        </uni-forms-item>
<!--        <uni-forms-item label="手机号码" name="phonenumber">-->
<!--          <uni-easyinput v-model="user.phonenumber" placeholder="请输入手机号码" />-->
<!--        </uni-forms-item>-->
        <uni-forms-item label="邮箱" name="email">
          <uni-easyinput v-model="user.email" placeholder="请输入邮箱" />
        </uni-forms-item>
        <uni-forms-item label="性别" name="sex" required>
          <uni-data-checkbox v-model="user.sex" :localdata="sexs" />
        </uni-forms-item>
        <uni-forms-item label="我的签名" name="userSign" required>
          <image :src="fileUrl+user.userSign" style="transform: rotate(270deg);" @click="modifySign"/>
        </uni-forms-item>
      </uni-forms>
      <button v-debounce class="primary-button" @click="submit">提交</button>
    </view>
  </view>
</template>

<script>
  import { getUserProfile } from "@/api/system/user"
  import { updateUserProfile,uploadUserSignImage } from "@/api/system/user"
  import config from "@/config"
  import store from "@/store";
  export default {
    data() {
      return {
        fileUrl : config.fileUrl,
        user: {
          nickName: "",
          // phonenumber: "",
          email: "",
          userSign: "",
          sex: ""
        },
        sexs: [{
          text: '男',
          value: "0"
        }, {
          text: '女',
          value: "1"
        }],
        rules: {
          nickName: {
            rules: [{
              required: true,
              errorMessage: '用户昵称不能为空'
            }]
          },
          // phonenumber: {
          //   rules: [{
          //     required: true,
          //     errorMessage: '手机号码不能为空'
          //   }, {
          //     pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
          //     errorMessage: '请输入正确的手机号码'
          //   }]
          // },
          email: {
            rules: [{
              required: true,
              errorMessage: '邮箱地址不能为空'
            }, {
              format: 'email',
              errorMessage: '请输入正确的邮箱地址'
            }]
          }
        }
      }
    },
    computed:{
      isAdmin(){
        const roles = store.getters.roles || [];
        return roles.includes('admin');
      }
    },
    onLoad() {
      this.getUser()
    },
    onReady() {
      this.$refs.form.setRules(this.rules)
    },
    methods: {
      getUser() {
        getUserProfile().then(response => {
          console.log('返回用户信息', response.data)
          this.user = response.data
        })
      },
      submit(ref) {
        this.$refs.form.validate().then(res => {
          updateUserProfile(this.user).then(response => {
			uni.showToast({
			  title: '修改成功',
			  mask: false,
			  duration: 1000
			});
			uni.navigateBack();
          })
        })
      },
      modifySign(){
        if(this.isAdmin){
          let _this = this
          uni.navigateTo({
            url: `/pages/mine/info/sign?userSign=${_this.user.userSign}`,
            events: {
              // 为指定事件添加一个监听器，获取被打开页面传送到当前页面的数据
              signEventData: function(data) {
                console.log('签名变化数据',data)
                _this.user.userSign = data
              }
            }
          });
        } else{
          uni.showToast({
            title: '无权限修改电子签名',
            icon:'none',
            duration: 1000
          });
        }


      }
    }
  }
</script>

<style lang="scss">
  page {
    background-color: #ffffff;
  }

  .example {
    padding: 15px;
    background-color: #fff;
  }

  .segmented-control {
    margin-bottom: 15px;
  }

  .button-group {
    margin-top: 15px;
    display: flex;
    justify-content: space-around;
  }

  .form-item {
    display: flex;
    align-items: center;
    flex: 1;
  }

  .button {
    display: flex;
    align-items: center;
    height: 35px;
    line-height: 35px;
    margin-left: 10px;
  }
</style>
