<template>
		
		<video v-if="src" :custom-cache="false" style="width: 100%; height: 100%;" :src="src"
           autoplay
           enable-danmu
           danmu-btn
           controls
           :direction="0"
           @fullscreenchange= "videoFullscreenChange"
           :codec="'software'" ></video>
	
</template>

<script setup lang="ts">
	import {
		onLoad,
		onShow,
		onBackPress
	} from "@dcloudio/uni-app";
	import {
		onMounted,
		ref
	} from "vue"
	import API from '@/public/network/api/index'
	import Utils from '@/public/common/index'
  import config from '@/config'
	const src = ref();
	
	onLoad((option) => {
    console.log(option)
    src.value =option.src;
    console.log(src.value)
	})
	// onBackPress( (options)=> {
	// 	console.log("pages");
	// 	const pages = getCurrentPages()
	// 	console.log(pages);
	// console.log(pages.length);
	
	// 	    history.back()
		  
		  
		
		
	// })
	

function videoFullscreenChange(e){
	  console.log(e);
}

	
</script>

<style>
	
</style>
