<template>
    <view class="filter-wrapper" :style="{ height: height + 'px', 'border-top':border?'1rpx solid #f2f2f2':'none' }" @touchmove.stop.prevent="discard">
        <view class="inner-wrapper">
            <view class="mask" :class="showMask ? 'show' : 'hide'" @tap="tapMask"></view>
            <view class="navs">
                <view class="c-flex-align" :class="{ 'c-flex-center': index > 0, actNav: index === actNav }" v-for="(item, index) in navData" :key="index" @click="navClick(index)">
                    <view v-for="(child, childx) in item" :key="childx" v-show="child?.select">{{ child.label }}</view>
                    <image src="@/static/images/down-orange.png" mode="" class="icon-triangle" v-if="index === actNav"></image>
                    <image src="@/static/images/up-orange.png" mode="" class="icon-triangle" v-else></image>
                </view>
            </view>
		
            <scroll-view scroll-y="true" class="popup" :class="popupShow ? 'popupShow' : ''">
               <uni-transition ref="ani" custom-class="transition" mode-class="fade"
               					:show="popupShow">
				<view  class="item-opt c-flex-align" :class="item.select ? 'actOpt' : ''" v-for="(item, index) in navData[actNav]" :key="index" @click="handleOpt(index)">
                    {{ item.label }}
					<view class="label-right-icon">
					</view>
					
                </view>
				</uni-transition>
            </scroll-view>
	
        </view>
    </view>
</template>

<script>
// import { getCurDateTime } from '@/libs/utils.js';
export default {
    props: {
        height: {
            type: Number,
            default: 32
        },
        top: {
            type: String,
            default: 'calc(var(--window-statsu-bar) + 44px)'
        },
        border: {
            type: Boolean,
            default: false
        },
        filterData: {
            //必填
            type: Array,
            default: () => {
                return [];
            }
        },
        defaultIndex: {
            //默认选中条件索引,超出一类时必填
            type: Array,
            default: () => {
                return [];
            }
        }
    },
    data() {
        return {
            navData: [],
            popupShow: false,
            showMask: false,
            actNav: null,
            selDate: '选择日期',
            // defaultIndex: [] //选中条件索引
        };
    },
    created() {
        this.navData = JSON.parse(JSON.stringify(this.filterData ));
        // this.defaultIndex = JSON.parse(JSON.stringify( this.defaultIndex));
        this.keepStatus();
    },
	 watch: {
	    filterData: function (val) {
			this.navData = JSON.parse(JSON.stringify(val));
			this.keepStatus();
	    },
		defaultIndex: function (val) {
		 // this.defaultIndex = JSON.parse(JSON.stringify(defaultIndex));
		 this.keepStatus();
		},
	   
	  },
    onLoad() {

    },
    methods: {
		/*
		 日期格式化
		 
		 */
		dateFormat(time) {
			let date = new Date(time);
			let year = date.getFullYear();
			// 在日期格式中，月份是从0开始的，因此要加0，使用三元表达式在小于10的前面加0，以达到格式统一  如 09:11:05
			let month = date.getMonth() + 1 < 10 ? "0" + (date.getMonth() + 1) : date.getMonth() + 1;
			let day = date.getDate() < 10 ? "0" + date.getDate() : date.getDate();
			let hours = date.getHours() < 10 ? "0" + date.getHours() : date.getHours();
			let minutes = date.getMinutes() < 10 ? "0" + date.getMinutes() : date.getMinutes();
			let seconds = date.getSeconds() < 10 ? "0" + date.getSeconds() : date.getSeconds();
			// 拼接
			// return year + "-" + month + "-" + day + " " + hours + ":" + minutes + ":" + seconds;
			return year + "-" + month + "-" + day;
		},
        keepStatus() {
          console.log('keepStatus',this.navData)
            this.navData.forEach(itemnavData => {
                itemnavData.map(child => {
                    child.select = false;
                });
                return itemnavData;
            });
            for (let i = 0; i < this.defaultIndex.length; i++) {
                let defaultIndex = this.defaultIndex[i];
                this.navData[i][defaultIndex].select = true;
            }
            console.log('处理后的navData',this.navData)
        },
        navClick(index) {
            if (index === this.actNav) {
                this.tapMask();
                return;
            }
            this.popupShow = true;
            this.showMask = true;
            this.actNav = index;
        },
        handleOpt(index) {
		      console.log('handleOpt',index)
            this.defaultIndex[this.actNav] = index;
            this.keepStatus();
            setTimeout(() => {
                this.tapMask();
            }, 100);
            let data = [];
            let res = this.navData.forEach(item => {
                let sel = item.filter(child => child.select);
                data.push(sel);
            });
          console.log('选择触发',data);
            this.$emit('onSelected', data);
        },
        dateClick() {
            this.tapMask();
        },
        tapMask() {
            this.showMask = false;
            this.popupShow = false;
            this.actNav = null;
        },
        handleDate(e) {
            let d = e.detail.value;
            this.selDate = d;
            this.$emit('dateChange', d);
        },
        discard() {}
    }
};
</script>

<style lang="scss" scoped>
page {
    font-size: 24px;
}
.c-flex-align {
    display: flex;
    align-items: center;
	justify-content: center;
}
.c-flex-center {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
}
.filter-wrapper {
    // position: fixed;
    left: 0;
    width: 750rpx;
    // z-index: 999;
    .inner-wrapper {
        // position: relative;
        .navs {
			font-family: PingFang SC-Medium, PingFang SC;
            position: relative;
           height: 90rpx;
            padding: 0 40rpx;
			font-size: 14px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            background-color: #fff;
            border-bottom: 2rpx solid #f5f6f9;
            color: #333C4F;
			font-weight: 500;
            z-index: 9;
            box-sizing: border-box;
            & > view {
                flex: 1;
                height: 100%;
                flex-direction: row;
                z-index: 9;
            }
            .date {
                justify-content: flex-end;
            }
            .actNav {
                color: #FD6C40;
				
                font-weight: bold;
            }
        }
        .mask {
            z-index: 6;
            position: fixed;
            top: calc(var(--status-bar-height) + 44px + 104px);
            left: 0;
            right: 0;
            bottom: 0;
            background-color: rgba(0, 0, 0, 0);
            transition: background-color 0.15s linear;
            &.show {
                background-color: rgba(0, 0, 0, 0.1);
            }
            &.hide {
                display: none;
            }
        }
        .popup {
            position: relative;
            max-height: 500rpx;
            background-color: #fff;
            border-bottom-left-radius: 20rpx;
            border-bottom-right-radius: 20rpx;
            overflow: scroll;
			font-size: 14px;
            z-index: 9;
            transition: all 1s linear;
            opacity: 0;
            display: none;
            .item-opt {
                height: 80rpx;
                padding: 0 40rpx;
                color: #8b9aae;
                border-bottom: 2rpx solid #f5f6f9;
				
				display: flex;
				justify-content: space-between;
				font-size: 13px;
				font-family: PingFang SC-Medium, PingFang SC;
				font-weight: 500;
				color: #333C4F;
            }
            .actOpt {
                color: #FD6C40;
                font-weight: bold;
                position: relative;
                &::after {
                    // content: '✓';
                    font-weight: bold;
                    font-size: 24rpx;
                    position: absolute;
                    right: 40rpx;
                }
            }
        }
        .popupShow {
            display: block;
            opacity: 1;
        }
    }
	
	// .filter-wrapper .actOpt::after {
	// 	content: '✓';
	// 	font-weight: bold;
	// 	font-size: 24rpx;
	// 	position: absolute;
	// 	right: 40rpx;
	// }

    .icon-triangle {
        width: 16rpx;
        height: 16rpx;
        margin-left: 20rpx;
    }
	
	.item-opt:not(.actOpt) .label-right-icon {
		width: 13px;
		height: 13px;
		border-radius: 0px 0px 0px 0px;
		background-image: url(@/static/images/ico/label-right-icon-gray.png);
		background-size: 13px;
	}
	
	.item-opt.actOpt .label-right-icon {
		width: 13px;
		height: 13px;
		border-radius: 0px 0px 0px 0px;
		background-image: url(@/static/images/ico/label-right-icon-orange.png);
		background-size: 13px;
	}
}
</style>
