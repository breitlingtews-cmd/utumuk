<template>
  <div class="Login">
    <div class="fram">
      <div class="loginTop"></div>
      <div class="loginMain">
        <div class="mainLeft">
          <div class="welcomeInfo">
            <el-carousel
                indicator-position="outside"
                height="220px"
                style="border-radius: 5px"
                :interval="4000"
                type="card"
            >
              <el-carousel-item
                  v-for="(item, i) in rotatePic"
                  :key="i">
                <el-image
                    :src="item"
                    fit="cover"
                    style="height: 100%; width: 100%">
                </el-image>
              </el-carousel-item>
            </el-carousel>
          </div>
          <div class="systemBrief">
            &nbsp;&nbsp;&nbsp;&nbsp;&nbsp; {{ systemBrief }}
          </div>
        </div>
        <div class="mainRight">
          <router-view></router-view>
        </div>
      </div>
      <div class="loginBottom">
        <div class="beian">
          Copyright©2014-2023 {{ companyName }}旗下产品&nbsp;
          &nbsp;&nbsp; &nbsp;&nbsp; &nbsp;&nbsp; &nbsp;{{
            companyPhone
          }}
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import {listConfig } from "@/api/manage/system/config";

const { proxy } = getCurrentInstance()
const rotatePic = ref([])
const systemBrief = ref('优勘-勘察数字化平台，本产品旨在利用数字化技术，同时响应国家数字化转型政策，实现勘察行业全生命周期数字化协同管理，优化勘察行业生产方式，提高生产力，让工程勘察更高效、更规范，更真实。数据一次录入，永久保存，随时调用，提升数据价值。本产品分为外业采集APP和Web端平台。外业采集APP服务于勘察外业现场数据采集及现场管理。Web端平台服务于企业勘察项目全生命周期的数字化管理。')
const companyName = ref('武汉优土优木科技有限公司')
const companyPhone = ref('027-59764518')

//默认轮播
import C1 from '@/assets/images/carousel/c_1.png'
import C2 from '@/assets/images/carousel/c_2.png'
import C3 from '@/assets/images/carousel/c_3.png'
import C4 from '@/assets/images/carousel/c_4.png'


onMounted(() => {
  getCarousel()
  getSystemBrief()
  getCompanyName()
  getCompanyPhone()

})


//查询轮播
function getCarousel(){
  listConfig({configKey:'home.carousel'}).then(res => {
    if(res.code == 200 && res.rows && res.rows.length > 0&&res.rows[0].configResource){
      console.log('轮播返回',res.rows[0])
      rotatePic.value = res.rows[0].configResource?.split(',')
    } else {
      rotatePic.value = [C1,C2,C3,C4]
    }
  })
}
//产品介绍
function getSystemBrief(){
  listConfig({configKey:'system.systemBrief'}).then(res => {
    if(res.code == 200 && res.rows && res.rows.length > 0&&res.rows[0].configValue){
      console.log('产品介绍返回',res.rows[0])
      systemBrief.value = res.rows[0].configValue
    }
  })
}

//获取公司名称
function getCompanyName(){
  listConfig({configKey:'system.companyName'}).then(res => {
    if(res.code == 200 && res.rows && res.rows.length > 0&&res.rows[0].configValue){
      console.log('公司名称返回',res.rows[0])
      companyName.value = res.rows[0].configValue
    }
  })
}

//获取公司电话
function getCompanyPhone(){
  listConfig({configKey:'system.companyPhone'}).then(res => {
    if(res.code == 200 && res.rows && res.rows.length > 0&& res.rows[0].configValue){
      console.log('公司电话返回',res.rows[0])
      companyPhone.value = res.rows[0].configValue
    }
  })
}


</script>


<style scoped lang="scss">

:deep(.el-carousel__indicators--outside) {
  height: 50px;
  margin-top: -20px;
}
:deep(.el-carousel--horizontal)  {
  overflow: hidden;
}
:deep(.el-carousel__button)  {
  //width: 10px;
  //height: 10px;
  //border-radius: 5px;
}
:deep(.el-carousel__button:hover)  {
  background: #fd6c40;
}
:deep(.el-carousel__indicator--horizontal.is-active .el-carousel__button)  {
  background: #fd6c40;
}
:deep(.el-carousel__item--card)  {
  border-radius: 15px;
  width: 50%;

}
:deep(.el-carousel__container button) {
  display: none !important;
}

//:deep(.el-carousel__item img) {
//  display: inline-block;
//  width: 394px;
//  height: 220px;
//  object-fit: contain;
//}


.systemBrief {
  margin-left: 2%;
  text-align: left;
  font-size: 16px;
   font-weight: 600; 
  color: #ebebeb;
  line-height: 26px;
}

.systemBrief {
  flex: 3;
}
.welcomeInfo {
  padding: 20px;
  margin-left: 46px;
  margin-top: 89px;
  text-align: left;
  color: #ffffff;
  /* font-size: 58px; */
  line-height: 91px;
  font-weight: 800;
  flex: 2;
}


.loginTop {
  flex: 1;
}
.loginMain {
  min-height: 600px;
  min-width: 1384px;
  width: 75%;
  height: 75%;
  display: flex;

  flex-direction: row;

  background: rgba(35, 35, 35, 0.24);
  backdrop-filter: blur(20px);
  border-radius: 31px 31px 31px 31px;
}
.loginBottom {
  flex: 1;
  display: flex;
  flex-direction: column-reverse;
}
.mainLeft {
  display: flex;
  flex-direction: column;
  height: 100%;
  flex: 3;
}
.mainRight {
  height: 100%;
  flex: 2;
  display: flex;
  justify-content: center;
  align-items: center;
}
.fram {
  flex-direction: column;
  justify-content: center;
  align-items: center;
  display: flex;
  height: 100%;
  width: 100%;
  //min-height: 840px;
  //min-width: 1457px;
}
.Login {
  height: 100%;
  width: 100%;
  min-width: 1104.24px;
  min-height: 728.54px;
  overflow: auto;
  background-image: url(@/assets/images/login/login_bg.jpg);
  background-repeat: round;
  display: block;
  content: "";
}
.beian {
  height: 20px;
  margin-bottom: 23px;
  /* color: #ffffff; */
}


</style>
