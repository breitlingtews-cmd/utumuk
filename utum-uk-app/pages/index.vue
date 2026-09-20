<template>
  <view class="home">
    <view class="statusBar" :style="{ height: statusBarHeight + 'px'}">
    </view>
    <view class="customBar" :style="{ height: navBarHeight + 'px'}">
      <image src="@/static/images/home/scan.png" style="margin-left: 10px;width: 28px;height: 28px;"
             @click="scan()"></image>
      <view class="searchInput" @click="toProjectList()">
        <uni-icons type="search" size="22" style="margin-left: 5px;"></uni-icons>
        <text style="font-size: 12px;margin-left: 10px;">输入项目名称/按住导航下拉刷新</text>
      </view>
      <view class="business-reminder-entry" @click="openBusinessReminders">
        <uni-icons type="notification" size="24" color="#333C4F" />
        <view v-if="businessReminderCount > 0" class="business-reminder-badge">
          {{ businessReminderText }}
        </view>
      </view>
    </view>

    <scroll-view scroll-y="true" class="main" :style="{ height: 'calc(100vh - '+(navBarHeight+statusBarHeight)+'px)'}">
      <!-- 轮播图 -->
      <view class="rotationV">
        <uni-swiper-dot :info="carouselList" :current="current" field="content" mode="dot"
                        style="height: 500rpx;">
          <swiper class="swiper-box" @change="carouselChange">
            <swiper-item v-for="(item ,index) in carouselList" :key="index">
              <view>
                <image class="carouse-image" :src="baseImageUrl+item" style="width: 750rpx;"/>
              </view>
            </swiper-item>
          </swiper>
        </uni-swiper-dot>
      </view>
      <!-- 功能卡片 -->
      <view class="funCardV">
        <image src="@/static/images/projectMapCard.png" @click="toProjectMap()" class="funCard"
               mode="aspectFit"></image>
        <image src="@/static/images/DRExmaineCard1.png" @click="toProjectInfo()" mode="aspectFit" class="funCard"
               style="margin-left: 20rpx;"></image>
      </view>

      <!-- 当前项目 -->
      <view class="ProjectItemV">
        <view v-show="hasProject">
          <text class="currentProjectTitle">
            当前项目
          </text>
          <view class="projeImage">
            <image :src="baseImageUrl+currentProject.projectImageUrl"
                   style="border-radius: 5px 5px 5px 5px;width: 110rpx;height: 110rpx;"></image>
            <view class="projectName">
              <text class="projectNameText">
                {{ currentProject.projectName }}
              </text>
              <text>
                <text
                    style="background: #398BFF;border-radius: 2px 2px 2px 2px;font-size: 8px;font-family: PingFang SC-Medium, PingFang SC;font-weight: 500;color: #FFFFFF;line-height: 9px;		padding: 6rpx;">
                  {{ currentProject.projectType }}
                </text>
                <text class="projectStage" v-if="currentProject.projectStage == '进行中' ">进行中</text>
                <text class="projectStage" v-if="currentProject.projectStage == '暂停中'"
                      style="background: #ca0000;">暂停中
                </text>
                <text class="projectStage" v-if="currentProject.projectStage == '已完成'"
                      style="background: #cfc310;">已完成
                </text>
                <text class="projectStage" v-if="currentProject.projectStage == '未开始'"
                      style="background: #969696;">未开始
                </text>
              </text>
            </view>
          </view>
          <view class="pjInfo">
            <!-- <view>

            </view> -->
            <image src="@/static/images/home/ProjectLocationU.png" style="width:20rpx;height: 20rpx;min-width: 20rpx;">
            </image>
            <!-- <text style="flex: 1;color: #0B95FF;">项目地址</text> -->
            <text
                style="font-size: 20rpx; margin-left: 4rpx;font-weight: 500;color: #A7A9AD;line-height: 20rpx;">
              {{ currentProject.projectLocation }}
            </text>
          </view>
          <view class="pjInfo" style="margin-top: 16rpx;">
            <!-- <view>

            </view> -->
            <image src="@/static/images/home/projectTimeU.png" style="width:20rpx;height: 20rpx;">
            </image>
            <!-- <text style="flex: 1;color: #0B95FF;">项目地址</text> -->
            <text
                style="font-size: 20rpx; margin-left: 4rpx; ;font-weight: 500;color: #A7A9AD;line-height: 20rpx;">
              {{
                parseTime(currentProject.projectPlanStartTime, '{y}-{m}-{d}')
              }}至{{ parseTime(currentProject.projectPlanEndTime, '{y}-{m}-{d}') }}
            </text>
          </view>
        </view>

        <view v-show="!hasProject">
          <uni-card :is-shadow="true" @click="addProject">
            <text class="uni-h6">暂无项目，点击添加项目</text>
          </uni-card>
        </view>

        <view class="splitLine">

        </view>
        <view class="menuList">
          <view v-for=" item in menuList" @click="navtionItem(item)">
            <view class="menu">
              <image :src="'../static/images/ico/'+item.icon+'.png'" style="width: 80rpx;height:80rpx;">
              </image>
              <text style="font-family: PingFang SC-Medium, PingFang SC;margin-top:7px">
                {{ item.label === '批次管理' ? '样品开土' : item.label }}
              </text>
            </view>

          </view>

        </view>
      </view>


    </scroll-view>

    <view>
      <!-- 提示信息弹窗 -->
      <uni-popup ref="alertDialog" type="dialog">
        <uni-popup-dialog :type="msgType" cancelText="关闭" confirmText="确定" title="通知" :content="contentText">
        </uni-popup-dialog>
      </uni-popup>
    </view>


  </view>
</template>

<script setup lang="ts">
import store from '@/store'
import {
  ref,
  computed
} from "vue";
import config from '@/config'
import {
  onLoad,
  onShow,
  onPullDownRefresh
} from "@dcloudio/uni-app";

import {useRvo, CurrentProject} from "@/public/hook/useRvo";

import {
  sleep
} from "@/utils/common";
import {
  listConfig
} from "@/api/home/sysconfig";

import {
  parseTime
} from '@/utils/common'
import offline from "@/utils/offline";
import {
  getInfoByRqCode
} from "@/api/borehole/sampling";

import {
  listSamping
} from "@/api/soiltest/entrustsamping";
import synchronization from "@/utils/synchronization";

import { scan as hwScan } from '@/uni_modules/hw-scankit'
import { getReceiveContextBySampleCode, receiveBySamplingId } from '@/utils/sampleReceiveFlow'
import { loadBusinessReminders } from '@/utils/businessReminder'

const statusBarHeight = computed(() => {
  console.log('statusBar', store.getters.statusbar)
  return store.getters.statusbar
});
const customBarHeight = computed(() => {
  console.log('customBar', store.getters.custombar)
  return store.getters.custombar
});
const navBarHeight = computed(() => {
  console.log('navBarHeight', store.getters.custombar - store.getters.statusbar)
  return store.getters.custombar - store.getters.statusbar
});
const baseImageUrl = ref(config.fileUrl);
const carouselList = ref([]);
const current = ref(0);
const currentProject = ref(useRvo().currentProject as CurrentProject);
const businessReminders = ref([]);
const businessReminderCount = computed(() => businessReminders.value.reduce((total, item) => total + item.count, 0));
const businessReminderText = computed(() => businessReminderCount.value > 99 ? '99+' : String(businessReminderCount.value));
const menuList = ref([{
  name: 'ProjectMember',
  label: '项目成员',
  icon: 'ProjectMember',
  url: '/pages/home/projectMember/index'
},
  {
    name: 'StandardStrata',
    label: '标准地层',
    icon: 'StandardStrata',
    url: '/pages/home/standardstratum/index'
  },
  {
    name: 'RigManagement',
    label: '钻机管理',
    icon: 'RigManagement',
    url: '/pages/home/drillingriggroup/index'
  },
  {
    name: 'DrillingDesign',
    label: '钻孔设计',
    icon: 'DrillingDesign',
    url: '/pages/home/drillingdesign/drillingdesign'
  },
  // {
  // 	name: 'DrillingMeasure',
  // 	label: '钻孔测量',
  // 	icon: 'DrillingMeasure',
  // 	url: '/pages/home/drillingmeasure/drillingmeasure'
  // },
  // {
  // 	name: 'DrillingData',
  // 	label: '钻孔数据',
  // 	icon: 'DrillingData',
  // 	url: '/pages/home/DrillingData'
  // },
  {
    name: 'ImageManagement',
    label: '影像管理',
    icon: 'ImageManagement',
    url: '/pages/home/imagemanage/imagemanage'
  },
  {
    name: 'ManualSamplingReceive',
    label: '手动收样',
    icon: 'subSamping',
    url: '/pages/borehole/manualReceive/index?source=home'
  },
  {
    name: 'ResultApproval',
    label: '成果审批',
    icon: 'ResultApproval',
    url: '/pages/approval/index'
  },
  {
    name: 'OriginalApproval',
    label: '原始记录校核',
    icon: 'OriginalApproval',
    url: '/pages/soiltest/originalApproval/index'
  },
  {
    name: 'SolutionCalibration',
    label: '标准溶液标定',
    icon: 'SolutionCalibration',
    url: '/pages/soiltest/solutionCalibration/index'
  },
  {
    name: 'SolutionPreparation',
    label: '溶液配制记录',
    icon: 'SolutionPreparation',
    url: '/pages/soiltest/solutionPreparation/index'
  },
  {
    name: 'WaterCorrosionProcess',
    label: '水腐蚀数据',
    icon: 'WaterCorrosionProcess',
    url: '/pages/soiltest/processData/index?type=water'
  },
  {
    name: 'SoilSolubleSaltProcess',
    label: '土易溶盐数据',
    icon: 'SoilSolubleSaltProcess',
    url: '/pages/soiltest/processData/index?type=salt'
  },
  {
    name: 'RockPointLoad',
    label: '岩石点荷载',
    icon: 'RockPointLoad',
    url: '/pages/soiltest/rockPointLoad/index'
  },
  // {
  // 	name: 'CoreSamplePhoto',
  // 	label: '岩芯照片',
  // 	icon: 'DrillingData',
  // 	url: '/pages/home/DrillingData'
  // },


]);
const msgType = ref('');
const contentText = ref('');

const hasProject = ref(true)

// const scanType = ref('QR_CODE')
// const scanType = ref('CODE128_CODE')
const scanType = ref('FORMAT_UNKNOWN')


onShow(() => {
  initCarousel();
  initCurrentProject();
  checkStrongPassword();
})

// 检查强密码
function checkStrongPassword() {
  const isStrongPwd = store.state.user.isStrongPwd;
  if (!isStrongPwd) {
    uni.showModal({
      title: '密码强度提醒',
      content: '检测到当前密码强度较弱，是否前往设置修改?',
      showCancel: true,
      confirmText: '前往修改',
      cancelText: '暂不修改',
      success: (res) => {
        if (res.confirm) {
          store.commit('SET_STRONG_PWD', true)
          uni.navigateTo({
            url: '/pages/mine/pwd/index'
          });
        }else {
          store.commit('SET_STRONG_PWD', true)
        }
      }
    });
  }
}

async function initCurrentProject() {
  // await 30s
  try {
    await store.dispatch('getProject')
  } catch (error) {
    console.warn('加载当前项目失败', error)
  }
  console.log('store.state.projectInfo', store.getters.projectInfo)
  if (store.getters.projectInfo) {
    currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))
    hasProject.value = true
  } else {
    hasProject.value = false
  }
  await loadBusinessReminderCounts()
  // #ifdef APP-PLUS
  if (!store.state.project.projectId) return
  // 检测当前数据库文件是否存在
  let dbIsExist = await offline.projectDbIsExist(store.state.project.projectId);
  if (!dbIsExist) {
    await offline.initProjectDb(store.state.project.projectId);
    setTimeout(() => {
      // 非离线模式下，初始化数据
      if (!store.state.settings.offline) {
        offline.initProjectData();
      }
    }, 1000);
  } else {
    if (!store.state.settings.offline) {
      await synchronization.autoSync()
    }
  }
  // #endif

}

async function loadBusinessReminderCounts() {
  const projectId = store.getters.projectId || store.state.project.projectId
  if (store.state.settings.offline) {
    businessReminders.value = []
    return
  }
  const reminders = await loadBusinessReminders(projectId)
  businessReminders.value = store.state.settings.offline ? [] : reminders
}

function openBusinessReminders() {
  uni.navigateTo({
    url: '/pages/reminder/index'
  })
}

// 向下刷新
onPullDownRefresh(async () => {
  if (!store.state.settings.offline) {
    await initCurrentProject()
    await initCarousel();
    uni.stopPullDownRefresh()
    uni.showToast({
      duration: 2000,
      icon: 'none',
      title: "数据更新成功"
    })
  } else {
    uni.stopPullDownRefresh()
    uni.showToast({
      duration: 2000,
      icon: 'none',
      title: "离线下不支持刷新"
    })
  }
})

//加载项目列表
function toProjectList() {
  uni.navigateTo({
    url: "/pages/home/projectList/index",
    success(res) {
      console.log(res);
    },
    fail(err) {
      console.log(err);
    }
  })
}

function addProject() {
  uni.navigateTo({
    url: "/pages/home/addProject/index",
    success(res) {
      console.log(res);
    },
    fail(err) {
      console.log(err);
    }
  })
}

//获取系统配置
function initCarousel() {
  listConfig({
    configKey: 'home.carousel'
  }).then(res => {
    if (res.code == 200 && res.rows && res.rows.length > 0) {
      console.log('轮播返回', res.rows[0])
      carouselList.value = res.rows[0].configResource?.split(',')
    } else {
      carouselList.value = []
    }
  })
}

//轮播图变化
function carouselChange(e) {
  current.value = e.detail.current;
}


//跳转子模块
function navtionItem(item) {
  console.log(item);

  uni.navigateTo({
    url: item.url
  })


}

//暂时不用
// function scan() {
//   uni.scanCode({
//     scanType: ['qrCode'],
//     success: function (res) {
//       let qrObj;
//       try {
//         qrObj = JSON.parse(res.result)
//       } catch (e) {
//         uni.showToast({
//           duration: 2000,
//           icon: 'none',
//           title: "请扫描正确的二维码"
//         })
//         return
//       }
//       console.log("qrObj", qrObj);
//       let projectName = currentProject.value?.projectName
//       let codeType = qrObj.codeType;
//       if (codeType == "rockOrSoil" || codeType == "water") {
//         if (qrObj.belongProjectName == projectName) {
//           let code = qrObj.sampleQRCode;
//           //跳转页面进行收样
//           // sampleCode2Info(code);
//           automaticSampling(code);
//         } else {
//           uni.showToast({
//             duration: 2000,
//             icon: 'none',
//             title: "样品码不属于该项目"
//           })
//         }
//       } else {
//         uni.showToast({
//           duration: 2000,
//           icon: 'none',
//           title: "请扫描正确的二维码"
//         })
//       }
//     }
//   });
// }

function scan() {
  hwScan({titleType: 0, ScanType: scanType.value}, (res) => {
    console.log('收样扫码返回', JSON.stringify(res))
    if (res.code === 0 && res.data.scanType === "QR_CODE") {
      let qrObj;
      try {
        qrObj = JSON.parse(res.data.originalValue)
      } catch (e) {
        uni.showToast({
          duration: 2000,
          icon: 'none',
          title: "请扫描正确的二维码"
        })
        return
      }
      console.log("qrObj", qrObj);
      let projectName = currentProject.value?.projectName
      let codeType = qrObj.codeType;
      if (codeType == "rockOrSoil" || codeType == "water") {
        // 二维码里面不再存储项目信以简化二维码复杂程度
        // if (qrObj.belongProjectName == projectName) {
          let code = qrObj.sampleQRCode;
          //跳转页面进行收样
          // sampleCode2Info(code);
          automaticSampling(code);
        // } else {
        //   uni.showToast({
        //     duration: 2000,
        //     icon: 'none',
        //     title: "样品码不属于该项目"
        //   })
        // }
      } else {
        uni.showToast({
          duration: 2000,
          icon: 'none',
          title: "请扫描正确的二维码"
        })
      }
    } else if(res.code === 0 && res.data.scanType === "CODE128_CODE"){
      //条形码 无法存储复制数据，只能存一段字符串 格式为 codeType#code
      let strText = res.data.originalValue
      let arr = null
      let codeType = null
      let code = null
      if(strText){
        try {
          arr = strText.split('#')
          codeType   = arr[0]
          code = arr[1]
        } catch (e) {
          uni.showToast({
            duration: 2000,
            icon: 'none',
            title: "请扫描正确的条形码"
          })
          return
        }
        if (codeType == "0" || codeType == "1" || codeType == "2") {
          // 二维码里面不再存储项目信以简化二维码复杂程度
          //跳转页面进行收样
          // sampleCode2Info(code);
          automaticSampling(code);

        } else {
          uni.showToast({
            duration: 2000,
            icon: 'none',
            title: "请扫描正确的条形码"
          })
        }
      } else {
        uni.showToast({
          duration: 2000,
          icon: 'none',
          title: "条形码中数据为空"
        })
      }
    }
  });
}




async function sampleCode2Info(sampleRqCode) {
  let res = await getInfoByRqCode(store.state.project.projectId,sampleRqCode)
  // 根据二维码查询取样记录
  if (res.code == 200 && res.data) {
    let sampling = res.data
    let navigateUrl = `/pages/borehole/sampling/samplingInfo/index?id=${sampling.id}`;
    let enRes = await listSamping({pageNum: 1, pageSize: 1, sampingId: sampling.id})
    if (enRes.code == 200 && enRes.rows && enRes.rows.length > 0 && enRes.rows[0].smapingStatus === 0) {
      navigateUrl += "&isReceiving=true";
    }
    uni.navigateTo({
      url: navigateUrl
    });
  } else {
    uni.showToast({
      duration: 2000,
      icon: 'none',
      title: "该二维码未绑定样品"
    })
  }
}


async function automaticSampling(sampleRqCode) {
  const context = await getReceiveContextBySampleCode(store.state.project.projectId, sampleRqCode)
  if (context.status === 'invalid-code') {
    uni.showToast({
      duration: 3600,
      icon: 'none',
      title: "二维码未绑定样品或样品码不属于该项目"
    })
    setTimeout(() => {
      scan()
    }, 1500)
    return
  }
  if (context.status === 'no-entrust') {
    uni.showToast({
      duration: 2500,
      icon: 'none',
      title: "样品不属于任何委托"
    })
    return
  }
  if (context.status === 'need-batch') {
    const sampling = context.sampling
    if (sampling && sampling.id) {
      uni.navigateTo({
        url: `/pages/borehole/batchInfo/index?sampingId=${sampling.id}`
      })
    }
    return
  }

  const sampling = context.sampling
  const entrust = context.entrust
  if (!sampling || !entrust) {
    uni.showToast({
      duration: 2500,
      icon: 'none',
      title: "样品不属于任何委托"
    })
    return
  }

  if (entrust.smapingStatus === 0) {
    uni.showModal({
      title: `样品${entrust.sampingCode}试验信息`,
      content: `生成试样编号:${context.nextBatchSampleNumber}\n${context.testInfo || ''}`,
      confirmText: '收样',
      success: async (res) => {
        if (res.confirm) {
          let receiveRes = await receiveBySamplingId(sampling.id, 0, 0)
          if (receiveRes.code == 200) {
            uni.showToast({
              title: `${entrust.sampingCode} 收样成功(编号:${receiveRes.data})`,
              icon: 'none',
              duration: 3500,
            })
            setTimeout(() => {
              scan()
            }, 1000)
          }
        }
      }
    });
    return
  }

  if (entrust.smapingStatus === 1) {
    let content = `${entrust.sampingCode} 已收样 \n ${context.testInfo || ''}`
    if (entrust.batchSampleNumber) {
      content = `${entrust.sampingCode} 已收样(试样编号:${entrust.batchSampleNumber})\n实验信息:\n${context.testInfo || ''}`
    }
    uni.showModal({
      title: '提示',
      content,
      confirmText: '继续扫码',
      success: async (res) => {
        if (res.confirm) {
          setTimeout(() => {
            scan()
          }, 600)
        }
      }
    });
    return
  }

  uni.showToast({
    duration: 2500,
    icon: 'none',
    title: "样品不属于任何委托"
  })
}



//项目地图
function toProjectMap() {
  uni.navigateTo({
    url: '/pages/home/projectMap/index'
  })
}

//项目信息
function toProjectInfo() {
  uni.navigateTo({
    url: '/pages/home/projectInfo/index'
  })
}

</script>

<style lang="scss" scoped>
.home >>> .uni-nav-bar-right-text {
  padding: 10rpx;
}

.splitLine {
  margin-left: 22rpx;
  margin-top: 13px;
  margin-bottom: 14px;
  width: 664rpx;
  height: 1px;
  background: #EEEEEE;
}

.projectStage {

  margin-left: 12rpx;
  background: #17B51D;
  border-radius: 2px 2px 2px 2px;
  font-size: 8px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #FFFFFF;
  line-height: 9px;
  padding: 6rpx;
}

.projectNameText {

  font-size: 28rpx;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #333C4F;
  line-height: 32rpx;
}

.projectName {
  display: flex;
  flex-direction: column;
  margin-left: 12rpx;
}

.projeImage {
  margin-top: 13px;
  margin-left: 24rpx;

  display: flex;
  flex-direction: row;
}

.currentProjectTitle {
  font-size: 32rpx;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #333C4F;
  line-height: 19px;
  margin-left: 24rpx;
  margin-top: 10px;
}

.menu {

  font-size: 20rpx;
  margin-top: 28rpx;
  width: 140rpx;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.menuList {
  /* padding-bottom: 20rpx; */
  /* box-shadow: 0px 0px 3px 1px rgba(0, 0, 0, 0.08); */
  /* border: 1px solid #DCDCDC; */
  /* background-color: #fff; */
  /* margin-left: 10px; */
  /* margin-top: 20rpx; */
  width: 100%;
  display: flex;
  flex-wrap: wrap;
  padding-bottom: 19px;

}

.pjInfo {
  margin-left: 30rpx;
  margin-top: 13px;
  display: flex;
}

.ProjectItemV {

  background: #FFFFFF;
  border-radius: 10px 10px 10px 10px;
  flex-direction: column;
  margin-left: 10px;
  margin-top: 20rpx;
  padding-top: 20rpx;
  width: 710rpx;
  display: flex;
}

.noProjectItem {
  background: #FFFFFF;
  border-radius: 10px 10px 10px 10px;
  flex-direction: column;
  margin-left: 10px;
  margin-top: 20rpx;
  width: 710rpx;
  display: flex;
}

.funCard {
  width: 332rpx;
  height: 160rpx;
}

.funCardV {
  /* padding: 16rpx; */
  margin-left: 20rpx;
  width: 710rpx;
  height: 194rpx;
  background: #FFFFFF;
  border-radius: 10px 10px 10px 10px;
  margin-top: 20px;
  align-items: center;
  display: flex;
  justify-content: center;
}

.main {
  //margin-top: 10px;
  display: flex;
  width: 100vw;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  /* height: calc(100vh - ); */
  /* overflow-y: scroll; */
}

.swiper-box {
  height: 450rpx;
}

.rotationV {
  border-radius: 10px 10px 10px 10px;
  width: 710rpx;
  height: 450rpx;
  /* height: 150vh; */
  margin-left: 20rpx;
  background-color: #ffffff3d;
  /* box-shadow: 0 2px 4px rgba(0, 0, 0, .24), 0 0 6px rgba(0, 0, 0, .08) */
}

/*  #ifdef MP-WEIXIN  */
//.searchInput {
//	color: #97969D;
//	margin-left: 10px;
//	width: calc(100vw - 150px);
//	height: 33px;
//	border-radius: 10px;
//	background-color: #F0EFF4;
//	display: flex;
//	align-items: center;
//}

/*  #endif  */


/*  #ifndef  MP-WEIXIN  */
.searchInput {
  color: #97969D;
  margin-left: 15rpx;
  margin-right: 15rpx;
  flex: 1;
  min-width: 0;
  height: 33px;
  border-radius: 10px;
  background-color: #F0EFF4;
  display: flex;
  align-items: center;
}

/*  #endif   */
.swiper {
  width: 100%;
  height: calc(100vw * 500 / 900);

  image {
    width: 100%;
  }
}

.customBar {
  //margin-top: 30rpx;
  display: flex;
  flex-direction: row;
  /* justify-content: center; */
  align-items: center;
  align-content: center;
  justify-content: center;

}

.business-reminder-entry {
  position: relative;
  width: 58rpx;
  height: 58rpx;
  margin-right: 14rpx;
  border-radius: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.business-reminder-badge {
  position: absolute;
  right: -6rpx;
  top: -8rpx;
  min-width: 28rpx;
  height: 28rpx;
  padding: 0 6rpx;
  border: 2rpx solid #fff;
  border-radius: 18rpx;
  background: #F23F58;
  color: #fff;
  font-size: 18rpx;
  line-height: 28rpx;
  text-align: center;
}

.home {

  background: #F8F8F8;
  /* overflow: hidden; */
  min-height: 100vh;
  /* background: url(../../static/images/home_bg.png); */
  /* background-repeat: repeat-x; */
  background-size: 100% 100%;
  /* padding: 5rpx; */
  display: flex;
  flex-direction: column;
}

.carouse-image {
  border-radius: 5px;
}
</style>
