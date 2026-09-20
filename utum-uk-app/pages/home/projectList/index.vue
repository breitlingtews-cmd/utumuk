<template>
  <view class="projectList">
    <view class="statusBar" :style="{ height: statusBarHeight + 'px'}" style="width: 100%; background-color: #FFF;">
    </view>
    <view class="customBar" :style="{ height: navBarHeight + 'px'}">
      <uni-nav-bar :height="navBarHeight+'px'" @clickLeft="navback" left-icon="back" right-icon="plusempty"
                   @clickRight="toAddProject" title="项目列表">
      </uni-nav-bar>
    </view>
    <view class="searchBar">
      <uni-search-bar placeholder="输入项目名称" v-model="currentParmas.projectName" bgColor="#eeeeee"
                      @confirm="queryProject(true)" clearButton="always" cancelButton="always" radius="50"/>
    </view>
    <view class="splitLine"></view>
    <view class="screeningV">
      <RenDropdownFilter :filterData="filterData" :defaultIndex="defaultIndex"
                         @onSelected="onSelected"></RenDropdownFilter>
    </view>
    <view class="splitLine"></view>
    <scroll-view scroll-y="true" @scrolltolower="scrolltolower" class="scroolV"
                 :style="{height: 'calc(100vh - ' + (statusBarHeight + navBarHeight + 54 + 44 + 2 ) + 'px)'}">
      <view class="projectInfo" v-for="item in projectList" :key="item.projectId" @click="openPopup(item)">
        <view class="projeImage">
          <image :src="ukGlobalImageUrl + item.projectImageUrl"
                 style="border-radius: 5px; width: 140rpx; height: 140rpx;"></image>
          <view class="projectName">
            <text class="projectNameText">{{ item.projectName }}</text>
            <text>
              <text
                  style="background: #398BFF; border-radius: 2px; font-size: 8px; font-weight: 500; color: #FFFFFF; line-height: 9px; padding: 6rpx;">
                {{ item.projectType }}
              </text>
              <text class="projectStage" :style="stageStyle(item.projectStage)">
                {{ item.projectStage }}
              </text>
            </text>
            <view class="pjInfo">
              <image src="@/static/images/home/ProjectLocationU.png" style="width: 20rpx; height: 20rpx;"></image>
              <text class="project-location">{{ item.projectLocation }}</text>
            </view>
            <view class="pjInfo" style="margin-top: 16rpx;">
              <image src="@/static/images/home/projectTimeU.png" style="width: 20rpx; height: 20rpx;"></image>
              <text style="font-size: 20rpx; margin-left: 4rpx; font-weight: 500; color: #A7A9AD; line-height: 20rpx;">
                {{
                  parseTime(item.projectPlanStartTime, '{y}-{m}-{d}')
                }}至{{ parseTime(item.projectPlanEndTime, '{y}-{m}-{d}') }}
              </text>
            </view>
          </view>
        </view>
      </view>
      <view class="mb-1 " style="align-self: flex-end;">
        <uni-load-more :status="more"></uni-load-more>
      </view>
    </scroll-view>
    <uni-popup ref="popup" type="bottom" background-color="#fff">
      <view class="w-100 bg-white d-flex flex-column align-items-center projectSwitch" >
        <button v-debounce class="bottom-popup-button" @click="changeProject">切换项目</button>
        <button v-debounce  class="cancel-button" @click="closePopup">取消</button>
      </view>
<!--      <view class="popupItem">-->
<!--        <button type="default" class="project-choose-btn" @click="changeProject">切换项目</button>-->
<!--        <button type="default" class="project-choose-btn" @click="closePopup">取消</button>-->
<!--      </view>-->
    </uni-popup>
  </view>
</template>

<script setup lang="ts">
import {ref, onMounted, reactive, computed, watch} from 'vue';
import RenDropdownFilter from '@/components/RenDropdownFilter';
import {parseTime} from '@/utils/common'
import {listProject,listMyAndCoProject} from "@/api/home/project";
import store from '@/store'
import {useRvo, ProjectListQuery} from "@/public/hook/useRvo";
import {
  onLoad,
  onShow, onPullDownRefresh
} from "@dcloudio/uni-app";

import config from '@/config'

import offline from '@/utils/offline'

import synchronization from '@/utils/synchronization'

const statusBarHeight = computed(() => {
  console.log('statusBar', store.getters.statusbar)
  return store.getters.statusbar
});
const customBarHeight = computed(() => {
  console.log('customBar', store.getters.custombar)
  return store.getters.custombar
});
const navBarHeight = computed(() => {
  console.log('customBar', store.getters.custombar - store.getters.statusbar)
  return store.getters.custombar - store.getters.statusbar
});


const ukGlobalImageUrl = ref(config.fileUrl);


const filterData = ref([
  [{label: '全部项目', value: 2}, {label: '个人项目', value: 0}, {label: '企业项目', value: 1}],
  [{label: '全部', value: ''}, {label: '未开始', value: '未开始'}, {label: '进行中', value: '进行中'}, {
    label: '暂停中',
    value: '暂停中'
  }, {label: '已完成', value: '已完成'}],
  [{label: '升序', value: 'asc'}, {label: '降序', value: 'desc'}]

]);

// 判断是否为管理员
const isAdmin = computed(() => {
  const roles = store.getters.roles || [];
  return roles.includes('admin');
});

// 根据管理员权限设置默认筛选项
const defaultIndex = ref(isAdmin.value ? [0, 0, 0] : [1, 0, 0]);
const popup = ref(null)
const projectList = ref([]);
const currentParmas = ref(useRvo().projectListQuery as ProjectListQuery);
const clickProject = ref({});
const more = ref("more");
const total = ref(0)

const hasMore = ref(true)


watch(() => currentParmas.value.projectName, (newVal, oldVal) => {
  queryProject(true)
})

function queryProject(isFirst: boolean = false) {
  //第一次加载
  if (isFirst) {
    currentParmas.value.pageNum = 1
    more.value = "more"
    hasMore.value = true
  }

  // 还有更多，下来加载
  if (hasMore.value && !isFirst) {
    currentParmas.value.pageNum = currentParmas.value.pageNum + 1
  }

  // 没有更多
  if (!hasMore.value) {
    return
  }
  more.value = "loading"
  if(currentParmas.value.coProjectQuery == 2){
    currentParmas.value.coProjectQuery = true
    console.log('全部项目查询',currentParmas.value)
    listMyAndCoProject(currentParmas.value).then((res) => {
      if (res && res.code == 200) {
        if (isFirst) {
          projectList.value = res.rows;
          total.value = res.total;
          console.log('项目总数', total.value)
        } else {

          console.log('当前页', currentParmas.value.pageNum)
          console.log('页大小', currentParmas.value.pageSize)
          res.rows?.forEach(item => {
            projectList.value.push(item)
          })
        }

        if (total.value == 0 || (Math.ceil(total.value / currentParmas.value.pageSize) == currentParmas.value.pageNum)) {
          console.log('没有更多')
          hasMore.value = false
          more.value = "no-more"
        } else {
          more.value = "more"
          hasMore.value = true
        }

      } else {
        projectList.value = [];
        total.value = 0;
        more.value = "no-more"
        hasMore.value = false
      }
    })
  } else {
    console.log('个人或企业目查询',currentParmas.value)
    listProject(currentParmas.value).then((res) => {
      if (res && res.code == 200) {
        if (isFirst) {
          projectList.value = res.rows;
          total.value = res.total;
          console.log('项目总数', total.value)
        } else {

          console.log('当前页', currentParmas.value.pageNum)
          console.log('页大小', currentParmas.value.pageSize)
          res.rows?.forEach(item => {
            projectList.value.push(item)
          })
        }

        if (total.value == 0 || (Math.ceil(total.value / currentParmas.value.pageSize) == currentParmas.value.pageNum)) {
          console.log('没有更多')
          hasMore.value = false
          more.value = "no-more"
        } else {
          more.value = "more"
          hasMore.value = true
        }

      } else {
        projectList.value = [];
        total.value = 0;
        more.value = "no-more"
        hasMore.value = false
      }
    })
  }

}

function scrolltolower() {
  queryProject(false);
}


//新增项目
const toAddProject = () => {
  if(!store.state.settings.offline){
    uni.navigateTo({ url: '/pages/home/addProject/index' });
  } else {
    uni.showToast({
      title: '暂不支持离线新增项目',
      icon: 'none',
      duration: 1500,
    })
  }
};


// 切换项目
async function changeProject() {
  // clickProject.value
  console.log('选择项目:', clickProject.value)

  let dbIsExist = await offline.projectDbIsExist(clickProject.value.id);

  //离线模式下切换项目
  if (!dbIsExist && store.state.settings.offline) {
    popup.value.close();
    uni.showToast({
      title: '项目无离线数据',
      icon: 'error',
      duration: 2000,
    })
    return
  }

  uni.showLoading({
    title: '切换项目中...',
  })
  // 有网情况下同步当前项目数据后切换
  // if(!store.state.settings.offline){
  //   await synchronization.autoSync()
  // }

  store.dispatch('SwitchProject', clickProject.value).then(async (res) => {
    if (res && res.success) {

      let dbIsExist = await offline.projectDbIsExist(store.state.project.projectId);
      if (!dbIsExist) {
        await offline.initProjectDb(store.state.project.projectId);
        setTimeout(() => {
          // 非离线模式加载离线数据
          if (!store.state.settings.offline) {
            offline.initProjectData();
          }
        }, 200);
      }
      // else {
      //   if(!store.state.settings.offline){
      //     await synchronization.autoSync()
      //   }
      // }

      popup.value.close();

      // 清空最近使用的钻孔
      await store.dispatch('setLatestDesignList', [])

      uni.hideLoading();
      uni.navigateBack({
        delta: 1
      });
    } else {
      uni.hideLoading();
    }
  }).catch((err)=>{
    uni.hideLoading();
  })
}

function openPopup(item) {
  clickProject.value = item;
  popup.value.open();
}

function closePopup() {
  console.log('取消选择项目')
  popup.value.close();
}

const onSelected = (res) => {
  console.log('筛选条件', res)
  console.log('projectStage', res[1][0])
  console.log('coProjectQuery', res[0][0])
  console.log('isAsc', res[2][0])
  currentParmas.value.projectStage = res[1][0].value;
  if(res[0][0].value == 2){
    currentParmas.value.coProjectQuery = 2;
  } else {
    currentParmas.value.coProjectQuery = (res[0][0].value == 1);
  }
  currentParmas.value.isAsc = res[2][0].value;

  queryProject(true)

}


const stageStyle = (stage) => {
  switch (stage) {
    case '进行中':
      return {background: '#17B51D'};
    case '暂停中':
      return {background: '#ca0000'};
    case '已完成':
      return {background: '#cfc310'};
    case '未开始':
      return {background: '#969696'};
    default:
      return {};
  }
}


//返回
function navback() {
  uni.navigateBack({delta: 1});
};

onMounted(() => {

});

onShow(() => {
  // 如果是管理员，默认查询全部项目；否则查询个人项目
  if (isAdmin.value) {
    currentParmas.value.coProjectQuery = 2
  } else {
    currentParmas.value.coProjectQuery = false
  }
  queryProject(true)
})
</script>

<style scoped lang="scss">
.customBar {
  width: 100vw;
}

.pjInfo {
  margin-left: 5rpx;
  margin-top: 5px;
  display: flex;
  font-family: PingFang SC-Medium, PingFang SC;
}

.project-location {
  font-size: 20rpx;
  margin-left: 4rpx;
  font-weight: 500;
  color: #A7A9AD;
  line-height: 20rpx;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.projectStage {
  margin-left: 12rpx;
  background: #17B51D;
  border-radius: 2px;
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
  width: calc(100% - 140rpx);
}

.projeImage {
  margin-top: 13px;
  margin-left: 24rpx;
  display: flex;
  width: 100%;
  flex-direction: row;
}

.currentProjectTitle {
  font-size: 32rpx;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #333C4F;
  line-height: 19px;
}

.projectInfo {
  //height: 170rpx;
  margin: 0px 24rpx;
  border-bottom: 2rpx solid #F2F3F5;
  display: flex;
}

.scroolV {
  padding-top: 32rpx;
  background-color: #FFF;
}

.screeningV {
  height: 44px;
  background: #FFF;
  width: 100%;
}

.splitLine {
  width: 100%;
  height: 1px;
  background: #F2F3F5;
}

.searchBar {
  width: 92%;
  margin-left: 4%;
  margin-right: 4%;
  height: 54px;
  background: #f6f3f3;
}

.popupItem {
  height: 144rpx;
  display: flex;
  padding-top: 2rpx;
  padding-bottom: 2rpx;
  flex-direction: column;
  justify-content: space-around;
  align-items: center;
}

.project-choose-btn {
  width: 100%;
  height: 50%;
  font-size: 16px;
  background: white;
  border-radius: 0;
}

.projectSwitch{
  margin-top: 36rpx;
}
</style>
