<template>
	<view>
    <view class="statusBar" :style="{ height: statusBarHeight + 'px'}" style="width: 100%; background-color: #FFF;">
    </view>
    <view class="customBar" :style="{ height: navBarHeight + 'px'}">
      <uni-nav-bar :height="navBarHeight+'px'" @clickLeft="navback" left-icon="back"  title="项目成员">
      </uni-nav-bar>
    </view>

		<scroll-view scroll-y="true" class="scroll-Y" :style ="{height: 'calc(100vh - ' + (statusBarHeight + navBarHeight ) + 'px)'}" @scrolltolower="scrolltolower">
			<view class="w-100 d-flex align-content-start" v-for="(item,index) in memberList" :key="index">
				<uni-card :title="item.nickName" extra="复制到剪贴板" @click="callByPhone(item.phonenumber)">
					<text class="uni-body">电话：{{item.phonenumber}}</text>
				</uni-card>
			</view>
	<!-- 		<view class="mb-1 " style="align-self: flex-end;" >
				<uni-load-more :status="more"></uni-load-more>
			</view> -->
		<!-- 	<view @click="callByPhone(item.phone)" class=" m-3 d-flex flex-column align-content-start" style="border-radius: 10rpx; box-shadow: 0 4px 8px 0 rgba(0,0,0,0.1), 0 6px 12px 0 rgba(0,0,0,0.09);" v-for="(item,index) in memberList" :key="index">		
				<view class="d-flex flex-row" style="border-bottom: 0.5px solid #c8c8c8;">
					<view class="m-2 text-secondary" style="flex: 6;text-align: center;" >
						姓名
					</view>
					<view class="m-2 text-secondary" style="flex: 8; text-align: center;">
						电话号码
					</view>
					
				</view>
				<view class="d-flex flex-row">
					<view class="mt-3 mb-3" style="flex: 6;text-align: center;">
						{{item.fullName}}
					</view>
					<view  class="mt-3 mb-3" style="flex: 8;text-align: center;">
						{{item.phone}}
					</view>
					
				</view>
			</view> -->
			<view class="mb-1 " style="align-self: flex-end;" >
				<uni-load-more :status="more"></uni-load-more>
			</view>

		</scroll-view>

	</view>
</template>

<script setup lang="ts">
	import {
		onLoad,
		onShow,
		onHide
	} from "@dcloudio/uni-app";
	import {
		onMounted,
		reactive,
    computed,
		ref
	} from "vue";
  import store from '@/store'
  import {
    getProjectMemberList
	} from "@/api/home/member";

  const statusBarHeight = computed(() => {
    console.log('statusBar',store.getters.statusbar)
    return store.getters.statusbar
  });
  const customBarHeight = computed(() => {
    console.log('customBar',store.getters.custombar)
    return store.getters.custombar
  });
  const navBarHeight =computed(() => {
    console.log('navBarHeight',store.getters.custombar - store.getters.statusbar)
    return store.getters.custombar - store.getters.statusbar
  });

	const memberQuery = ref({
		projectId: "",
		pageNum: 1,
		pageSize: 20
	})
	let more = ref("more");
  const hasMore = ref(true)

	const memberList = ref([]);

	const total = ref(20)



  async function getMemberList(isFirst:boolean = false) {
    //第一次加载
    if(isFirst){
      memberQuery.value.pageNum = 1
      more.value = "more"
      hasMore.value = true
    }

    // 还有更多，下来加载
    if(hasMore.value&&!isFirst){
      memberQuery.value.pageNum = memberQuery.value.pageNum + 1
    }

    // 没有更多
    if(!hasMore.value){
      return
    }
    more.value = "loading"
    getProjectMemberList(memberQuery.value).then((res)=>{
      if(res&&res.code == 200){
        if (isFirst) {
          memberList.value = res.rows;
          total.value = res.total;
          console.log('项目总数', total.value)
        } else {

          console.log('当前页', memberQuery.value.pageNum)
          console.log('页大小', memberQuery.value.pageSize)
          res.rows?.forEach(item => {
            memberList.value.push(item)
          })
        }

        if (total.value==0||(Math.ceil(total.value / memberQuery.value.pageSize) == memberQuery.value.pageNum)) {
          console.log('没有更多')
          hasMore.value  = false
          more.value = "no-more"
        } else {
          more.value = "more"
          hasMore.value = true
        }

      } else {
        memberList.value = [];
        total.value = 0;
        more.value = "no-more"
        hasMore.value = false
      }
    })
  }



  //返回
  function navback ()  {
    uni.navigateBack({ delta: 1 });
  }
	
	const scrolltolower = () => {
		getMemberList(false);
	}


	const callByPhone = (phone)=>{
			console.log(phone);
			uni.makePhoneCall({
				phoneNumber: phone 
			});
			uni.setClipboardData({
				data: phone,
				success: function () {
					uni.showToast({
						icon:"none",
						title:"号码已复制剪贴板"
					})
				},
				showToast:false
			});
	}
	// 页面加载
	onLoad(() => {
		memberQuery.value.pageNum = 1
		memberQuery.value.pageSize = 20
		memberQuery.value.projectId = store.state.project.projectId
		getMemberList(true)
	})


	onShow(() => {

	})


	onHide(() => {

	})


	onMounted(() => {

	})

  //成员新增
  function toAddProjectMember(){

  }
</script>

<style scoped>
	.scroll-Y {
		
		height: 100%;
	}
</style>
