<template>
  <view>
    <view class=" info">
      <view class=" mt-2 ms-2">
        {{ props.title }}
      </view>
      <view class="mt-2 ms-3 d-flex " style="align-items: center">
        <!-- 	<view class="colorBlue">

          </view> -->
        <view class="">
          {{ props.PieText }}
        </view>
        <view class="ms-2">
          {{ props.data }}
        </view>
      </view>
      <view class="mt-2 ms-3 d-flex " style="align-items: center">
        <!-- 	<view class="colorGreen">

          </view> -->
        <view class="">
          {{ props.PieTextTwo }}
        </view>
        <view class="ms-2">
          {{ props.datatow }}
        </view>
      </view>
      <view class="mt-2 ms-3 d-flex " style="align-items: center" v-if="PieTextThree">
        <!-- 	<view class="colorGreen">

          </view> -->
        <view class="">
          {{ props.PieTextThree }}
        </view>
        <view class="ms-2">
          {{ props.datathree }}
        </view>
      </view>
      <view class="mt-2 ms-3 d-flex " style="align-items: center" v-if="PieTextThree">
        <!-- 	<view class="colorGreen">

          </view> -->
        <view class="">
          {{ props.PieTextFour }}
        </view>
        <view class="ms-2">
          {{ props.datafour }}
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { defineProps } from 'vue'
const props = defineProps({
  //参数
  title: {
    type: String,
    default: ''
  },
  PieText: {
    type: String,
    default: ''
  },
  PieTextTwo: {
    type: String,
    default: ''
  },
  PieTextThree: {
    type: String,
    default: ''
  },
  PieTextFour: {
    type: String,
    default: ''
  },
  //参数
  data: {
    type: Object,
    default: ''
  },
  //圆的百分比数值
  datatow: {
    type: Number,
    default: ''
  },
  datathree: {
    type: Number,
    default: ''
  },
  datafour: {
    type: Number,
    default: ''
  },
})
</script>

<style>
.info {
  display: flex;
  flex-direction: column;
}

.colorBlue {
  width: 10px;
  height: 10px;
  border-radius: 5px;
  background-color: #73a9c6;
  margin-right: 10px;
}

.colorGreen {
  width: 10px;
  height: 10px;
  border-radius: 5px;
  background-color: #87d190;
  margin-right: 10px;
}
</style>
