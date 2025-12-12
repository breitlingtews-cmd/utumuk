<template>
  <div class="homePage">
    <el-container class="homePage">
      <div class="menuTargetBg" @click="colsemenu()"></div>
      <div :class="isCollapse ? 'menuTarget' : 'menuTargetTransform'" @click="colsemenu()">
<!--        <i class="el-icon-arrow-left"></i>-->
        <el-icon><ArrowLeft /></el-icon>
      </div>
      <!-- <transition name="el-zoom-in-center"> -->
      <el-aside width="150px" style="height: 100%;background-color: white " v-if="isCollapse">
        <div style="display: flex; flex-direction: column; height: 100%">
          <div class="ukMenu">
            <UkMenu @clickLogo="JumpHome" :projectName="appStore.projectName">
              <span v-for="(item, i) in permissionStore.homeRouters"  :key="i">
                <UkSubmenu :index="item.id + ''" v-if="item.children.length > 1" :icoName="item.meta.icon"
                           :groupName="item.meta.title">
                  <UkSubmenuItem v-for="(subitem, j) in item.children"  @click="selectMenu(item,subitem)" :index="i + ''+ j "
                                 :key="i">{{ item.meta.title }}</UkSubmenuItem>
                </UkSubmenu>

                <UkItem @click="selectMenu(item,item.children[0])" :index="i + ''" v-if="item.children.length === 1"
                        :icoName="item.children[0].meta.icon">{{ item.children[0].meta.title }}</UkItem>
              </span>
            </UkMenu>
          </div>

          <el-dropdown @command="handleCommand" style="width: 100%">
            <el-button type="text" style="width: 100%">
              <el-avatar :size="60" :src="userStore.avatar"  style="
                  float: left;
                  margin-left: 16px;
                  width: 40px;
                  height: 40px;
                  line-height: 40px;
                ">
                <img src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
              </el-avatar>
              <div class="username">
                {{ userStore.name }}
              </div>

              <i class="el-icon-caret-top" style="font-size: 24px; margin-top: 10px"></i>
            </el-button>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="a">我的主页<i style="margin-left: 10px"
                                                   class="el-icon-arrow-right"></i></el-dropdown-item>
              <el-dropdown-item command="c">个人信息<i style="margin-left: 10px"
                                                   class="el-icon-arrow-right"></i></el-dropdown-item>
              <el-dropdown-item command="d">修改密码<i style="margin-left: 10px"
                                                   class="el-icon-arrow-right"></i></el-dropdown-item>
              <el-dropdown-item command="b">退出系统</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-aside>
      <!-- </transition> -->
      <el-main v-loading="loading">
        <div class="homeMain">

          <router-view></router-view>
        </div>
<!--        <el-dialog title="修改密码" :visible.sync="changePasswordFormVisible" width="474px" top="20vh"-->
<!--                   custom-class="userInfoClass">-->
<!--          <el-form :model="changePasswordFrom" :rules="changePasswordRules" ref="changePasswordFrom">-->
<!--            <el-form-item label="密码" :label-width="formLabelWidth" prop="password">-->
<!--              <el-input v-model="changePasswordFrom.password" show-password></el-input>-->
<!--            </el-form-item>-->
<!--            <el-form-item label="确认密码" :label-width="formLabelWidth" prop="checkPassword">-->
<!--              <el-input v-model="changePasswordFrom.checkPassword" show-password></el-input>-->
<!--            </el-form-item>-->

<!--          </el-form>-->

<!--          <div slot="footer" class="dialog-footer">-->
<!--            <div class="ukCancel">-->
<!--              <el-button @click="changePasswordFormVisible = false" size="small ">取 消</el-button>-->
<!--            </div>-->
<!--            <el-button type="primary" @click="changePassword('changePasswordFrom')" size="small ">确 定</el-button>-->
<!--          </div>-->
<!--        </el-dialog>-->
<!--        <el-dialog title="个人信息" :visible.sync="dialogFormVisible" width="474px" top="20vh" custom-class="userInfoClass">-->
<!--          <div v-if="!additionalInfoVisable">-->
<!--            <el-form :model="userFrom" :rules="rules" ref="userFrom">-->
<!--              <el-form-item label="头像" :label-width="formLabelWidth" prop="faceImageUrl">-->
<!--                <el-upload class="avatar-uploader" action="void" :auto-upload="false" :on-change="imagHandleChange"-->
<!--                           :show-file-list="false" :before-upload="beforeAvatarUpload">-->
<!--                  <img v-if="faceImageUrl" :src="faceImageUrl" style="width: 58px; height: 58px" class="avatar" />-->
<!--                  <i v-else class="el-icon-plus avatar-uploader-icon"></i>-->
<!--                </el-upload>-->
<!--              </el-form-item>-->
<!--              <el-form-item label="用户名" :label-width="formLabelWidth" prop="userName">-->
<!--                <el-input :disabled="true" v-model="userFrom.userName" autocomplete="off"></el-input>-->
<!--              </el-form-item>-->
<!--              <el-form-item label="真实姓名" :label-width="formLabelWidth" prop="realName">-->
<!--                <el-input v-model="userFrom.realName" autocomplete="off"></el-input>-->
<!--              </el-form-item>-->
<!--              <el-form-item label="电话" :label-width="formLabelWidth" prop="phoneNumber">-->
<!--                <el-input :disabled="true" v-model="userFrom.phoneNumber" autocomplete="off"></el-input>-->
<!--              </el-form-item>-->
<!--              <el-form-item label="邮箱" :label-width="formLabelWidth" prop="email">-->
<!--                <el-input :disabled="true" v-model="userFrom.email" autocomplete="off"></el-input>-->
<!--              </el-form-item>-->

<!--              <el-form-item label="公司名称" :label-width="formLabelWidth" prop="companyName">-->
<!--                <el-input v-model="userFrom.companyName" autocomplete="off" :disabled="true"></el-input>-->
<!--              </el-form-item>-->
<!--            </el-form>-->
<!--            <div slot="footer" class="dialog-footer">-->
<!--              <div class="ukCancel">-->
<!--                <el-button @click="dialogFormVisible = false" size="small ">取 消</el-button>-->
<!--              </div>-->
<!--              <el-button type="primary" @click="userFromSubmit('userFrom')" size="small ">确 定</el-button>-->

<!--              <el-button @click="additionalInfoVisable = true" size="small ">更多</el-button>-->
<!--            </div>-->
<!--          </div>-->

<!--          <div v-else>-->
<!--            <el-form :model="additionalInfo" ref="additionalInfo">-->
<!--              <el-form-item label="毕业学校" :label-width="formLabelWidth">-->
<!--                <el-input v-model="additionalInfo.lastSchool" autocomplete="off"></el-input>-->
<!--              </el-form-item>-->
<!--              <el-form-item label="学术职称" :label-width="formLabelWidth">-->
<!--                <el-input v-model="additionalInfo.academicTitle" autocomplete="off"></el-input>-->
<!--              </el-form-item>-->
<!--              <el-form-item label="职务名称" :label-width="formLabelWidth">-->
<!--                <el-input v-model="additionalInfo.jobTitle" autocomplete="off"></el-input>-->
<!--              </el-form-item>-->
<!--              <el-form-item label="身份证号" :label-width="formLabelWidth">-->
<!--                <el-input v-model="additionalInfo.f1" autocomplete="off"></el-input>-->
<!--              </el-form-item>-->

<!--              <el-form-item label="附件" :label-width="formLabelWidth" prop="annex">-->
<!--                <div style="max-height: 240px; overflow-y: auto;">-->
<!--                  <el-upload class="upload-demo" :limit="5" accept=".jpg,.png" action="void" :auto-upload="false"-->
<!--                             :before-remove="annexFileChange" :on-change="annexFileChange" :file-list="annexFileList"-->
<!--                             list-type="picture">-->
<!--                    <el-button  type="primary">点击上传</el-button>-->
<!--                    <div slot="tip" class="el-upload__tip">请上传png/jpg等图片附件用于查看</div>-->
<!--                  </el-upload>-->
<!--                </div>-->

<!--              </el-form-item>-->

<!--            </el-form>-->
<!--            <div slot="footer" class="dialog-footer">-->
<!--              <div class="ukCancel">-->
<!--                <el-button @click="dialogFormVisible = false" size="small ">取 消</el-button>-->
<!--              </div>-->
<!--              <el-button type="primary" @click="submitAdditionalInfo" size="small ">确 定</el-button>-->

<!--              <el-button @click="additionalInfoVisable = false" size="small ">返回</el-button>-->
<!--            </div>-->

<!--          </div>-->


<!--        </el-dialog>-->
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import UkMenu from '@/components/UkMenu'
import UkSubmenu from '@/components/UkMenu/UkSubmenu'
import UkSubmenuItem from '@/components/UkMenu/UkSubmenu/UkSubmenuItem'
import UkItem from '@/components/UkMenu/UkItem'
import useMenuStore from "@/store/modules/menu";
import useAppStore from '@/store/modules/app'
import useUserStore from '@/store/modules/user'
import usePermissionStore from '@/store/modules/permission'
const router = useRouter();

const appStore= useAppStore();
const menuStore = useMenuStore()
const userStore = useUserStore()
const permissionStore = usePermissionStore()
import {onMounted} from "vue";

console.log('首页菜单',permissionStore.homeRouters)

const loading = ref(true)
const isCollapse = ref(true)


onMounted(() => {
  console.log('---------------首页----------------')
  loading.value = false
})

//菜单栏关闭打开
function colsemenu() {
  isCollapse.value = !isCollapse.value
}

function selectMenu(item,subitem = null) {
  loading.value = false;
  // if (item.frontendMenuUrl == "/project/geologyScene") {
  //   isCollapse.value = false;
  // }
  menuStore.menuListIndex = item.id;
  let path = getRouterPath(item,subitem)
  console.log('路由路径',path)
  router.push(path)
}

/**
 * 获取路由路径
 * @param item
 * @returns {*}
 */
function getRouterPath(item,subitem){
  // item含path和children 递归 返回最终path
  return `${item.path }${item.path === '/'?'':'/'}${subitem.path}`

}

function handleCommand(command) {

  if (command === "b") {
    // window.localStorage.removeItem("uk_token");
    // this.$router.push("/")
    // this.$message.success("退出成功")
  } else if (command === "a") {
    // this.$router.push("/home/homeInfo")
  } else if (command === "c") {
    // this.getForm();
    // this.dialogFormVisible = true;
  }else if(command === "d"){
    // this.changePasswordFormVisible = true;
  }
}

// 跳转主页
function JumpHome (){
  router.push('/index')
}

</script>

<style scoped lang="scss">
.menuTargetTransform {
  transform: rotate(180deg);
  cursor: pointer;
  display: flex;
  align-items: center;
  font-size: 24px;
  color: #f5f7fa;
  width: 18px;
  height: 124px;
  position: absolute;
  z-index: 99999999999;
  left: 0px;
  top: calc(50% - 62px);
}

.menuTarget {
  cursor: pointer;
  display: flex;
  align-items: center;
  font-size: 24px;
  color: #f5f7fa;
  width: 18px;
  height: 124px;
  position: absolute;
  z-index: 9999999999;
  left: 0px;
  top: calc(50% - 62px);
}

.menuTargetBg {
  cursor: pointer;
  width: 18px;
  height: 124px;
  /* background: hsla(14, 98%, 62%, 0.5); */
  position: absolute;
  left: 0px;
  top: calc(50% - 62px);
  border-left: 20px solid hsla(14, 98%, 62%, 0.5);
  border-top: 9px solid transparent;
  border-bottom: 9px solid transparent;
}

.el-dialog__footer {
  padding: 0px 20px 20px 20px !important;
}

.dialog-footer .el-button--primary {
  border-color: #fd6c40;
  /* background: linear-gradient(90deg, #FD6C40 0%, #FD8F40 100%); */
  background: #fd6c40;
}

.dialog-footer .el-button--small {
  width: 94px;
  height: 40px;
  font-size: 14px;
}

.dialog-footer .el-button--primary:hover {
  background: #fd8f40;
}

.dialog-footer .el-button {
  border-radius: 10px;
}

.dialog-footer .ukCancel .el-button--default {
  color: #fd6c40;
}

.userInfoClass {
  border-radius: 20px;
}

.userInfoClass .el-dialog__header {
  text-align: left;
  padding: 20px 20px 10px;
}

.userInfoClass .el-dialog__title {
  width: 80px;
  height: 28px;
  font-size: 20px;
  font-family: PingFang SC-Heavy, PingFang SC;
  font-weight: 800;
  color: #353535;
  line-height: 23px;
}

.userInfoClass .el-dialog__headerbtn {
  position: absolute;
  top: 15px;
  right: 20px;
  padding: 0;
  background: 0 0;
  border: none;
  outline: 0;
  cursor: pointer;
  font-size: 18px;
}

.userInfoClass .el-dialog__headerbtn:focus .el-dialog__close,
.el-dialog__headerbtn:hover .el-dialog__close {
  color: #fd6c40;
}
</style>
<style scoped>
 .dialog-footer button {
   margin-left: 23px;
 }

.dialog-footer {
  margin-bottom: 40px;
  display: flex;
  flex-direction: row;
  align-content: center;
  justify-content: center;
}

.el-button--text {
  color: #fd6c40;
}

.el-button--text:focus,
.el-button--text:hover {
  color: #fd6c40;
}

.username {
  word-break: normal;
  width: calc(100% - 86px);
  float: left;
  margin-top: 5px;
  margin-left: 5px;
  font-family: Nunito-SemiBold, Nunito;
  font-weight: 600;
  color: #000000;
}

.ukMenu {
  /* overflow-y: auto; */
  height: calc(100% - 80px);
}

.homeCard {
  /* background: #ffffff;
  border-radius: 15px; */
  /* margin: 10px; */
}

.homeMain {
  height: 100vh;
  width: 100%;
  background: #ffffff;
  /* background-color: #f5f7fa; */
  /* border-radius: 15px;
  margin: 10px; */
  overflow: hidden;
}

.homePage {
  background: #ffffff;
  margin: 0px;
  padding: 0px;
  width: 100%;
  height: 100%;
}

:deep(.el-main){
  padding: 0;
}
</style>
