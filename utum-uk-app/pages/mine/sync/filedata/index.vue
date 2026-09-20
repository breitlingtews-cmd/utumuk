<template>

  <view class="w-100">


    <text v-if="loading" >自动上传中，请不要离开此页面！</text>

    <view v-if="listData.length == 0" class="w-100 d-flex justify-content-center align-content-center align-items-center fs-45" style="height: 400rpx;">
      <text >暂无缓存照片视频。</text>
    </view>

    <uni-list>

      <view class="mb-1" v-for="(item,index) in listData">
        <uni-list-chat
            :title="item.createTime" :avatar="item.type=='IMAGE' ? item.localPath : '_www/static/img/video.png'"
             clickable
            :note=" '文件大小:' + strUtils.renderSize(item.fileSize)"
            :time="item.createTime"
            @click="itemClick(item)">

        </uni-list-chat>
        <view class="progress-box">
          <progress :activeColor="item.process == 100 ? '#2b9939':'#ff8f33' " :percent="item.process" stroke-width="4" />
        </view>
      </view>

    </uni-list>

  </view>

  <!-- 输入框示例 -->
  <uni-popup ref="popup" type="bottom">
    <view class="w-100 bg-white d-flex flex-column align-items-center">
      <button class="bottom-popup-button" @click="uploadAll"  >一键上传</button>
      <button  class="bottom-popup-button" @click="deleteAll"  >一键删除已上传</button>
      <button  class="bottom-popup-button" @click="uploadOne" :disabled="uploadDisable" >上传</button>
      <button  class="bottom-popup-button" @click="deleteOne">删除</button>
      <button  class="bottom-popup-button" @click="preview">预览</button>
      <button  class="cancel-button" @click="cancel">取消</button>
    </view>

  </uni-popup>


</template>

<script setup lang="ts">
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {
  onMounted,
  ref,
  onBeforeUnmount
} from "vue";


import type {FileOperation} from '@/utils/synchronization'

import synchronization from '@/utils/synchronization'

import strUtils from "@/utils/strUtils";
import offline from "@/utils/offline";
import file from "@/utils/file";


const listData = ref([] as Array<FileOperation>);


const list = () => {
  let fileOperations: Array<FileOperation> = synchronization.getFileOperationList();

  listData.value = fileOperations
  console.log('当前缓存文件列表',fileOperations);
}

let currentItem:FileOperation;

/**
 * 钻孔item点击事件 进入详情页面 根据id获取
 */
const itemClick = (item) => {
  console.log("itemClick", item);
  currentItem = item;
  if(currentItem.remote){
    uploadDisable.value = true
  }
  popup.value.open();
}

const loading = ref(false);
const uploadDisable = ref(false)
let uploadCount = 0

/**
 * 初始启动
 */
onMounted(() => {
  list();
})

const popup = ref();

const cancel = () => {
  popup.value.close();
}

const deleteOne = async () => {
  let tempList =  listData.value.filter(el => {
    return el.localPath != currentItem.localPath
  })
  let res = await file.delFile(currentItem.localPath);
  synchronization.setFileOperationList(tempList);
  if(res){
    uni.showToast({
      title:'删除成功！'
    })
  }
  listData.value = tempList;
  popup.value.close();
}


onBeforeUnmount(()=>{
  if(interval){
    clearInterval(interval)
  }
})

const uploadOne = () => {

  let fileOperation = currentItem;
  clearOneInterval();
  setOneInterval();
  console.log('当前上传currentItem',currentItem)
  synchronization.uploadOfflineFile(
     {
       name:'file',
       filePath:fileOperation.localPath,
       formData:{key:fileOperation.key},
       progressCallback:(res)=>{
       loading.value = true;
        fileOperation.process = res.progress;
       console.log('文件上传进度返回',res)
      }
     }).then((res)=>{
     console.log('单条文件上传最后返回结果',res)
     if(res.code == 200){
           loading.value = false;
           fileOperation.state ="HANDLED";
           fileOperation.process = 100;
           fileOperation.remote = true;
           listData.value.forEach(el => {
             console.log('keys',el.key)
             console.log('当前key',fileOperation.key)
             if(el.key == fileOperation.key){
               el.state = fileOperation.state;
               el.process = fileOperation.process;
               el.remote = true
             }
           })
           uni.showToast({
             title:"上传成功",
             icon:"success",
             duration:2000
           })
           loading.value = false;
           synchronization.setFileOperationList(listData.value);
     }else {
       console.log(err);
       uni.showToast({
         title:'上传失败！'
       })
     }
 })

  popup.value.close();
}

const preview = () => {
  console.log('预览内容',currentItem)
  if(currentItem.type == 'VIDEO'){
    uni.navigateTo({
      url:"/pages/common/videoPlay/videoPlay?src=" + currentItem.localPath
    })
  }else{
    let urls = []
    urls.push(currentItem.localPath)
    console.log("---------预览图片----------",urls)
    uni.previewImage({
      urls: urls,
      current: 0
    });
    //
    // let urls = [currentItem.localPath]
    // uni.previewImage({
    //   urls: urls,
    //   current: 0
    // });
  }
  popup.value.close();
}


const uploadAll = () => {

  clearOneInterval();
  setOneInterval();
  popup.value.close();


  for(let i=0;i< listData.value.length ;i++){

    let fileOperation = listData.value[i];

    if(fileOperation.remote){
      continue;
    }
    synchronization.uploadOfflineFile(
        {
          name:'file',
          filePath:fileOperation.localPath,
          formData:{key:fileOperation.key},
          progressCallback:(res)=>{
            loading.value = true;
            fileOperation.process = res.progress;
            console.log('文件上传进度返回',res)
          }
        }).then((res)=>{
            if(res.code == 200){
              loading.value = false;
              fileOperation.state ="HANDLED";
              fileOperation.process = 100;
              fileOperation.remote = true;
              loading.value = false;
              synchronization.setFileOperationList(listData.value);
            }else {
              console.log(err);
            }
   })
 }
}


/**
 * 定时器 使用前必须先执行 clearOneInterval 确保这个页面只有一个定时器在运行
 */
let interval;
const setOneInterval = () => {
  interval = setInterval(() => {
    let index =  listData.value.findIndex(el => !el.remote)
    if(index >= 0){
      loading.value = true
    }else{
      loading.value = false
    }
  }, 1000)
}

const clearOneInterval = () => {
  if(interval){
    clearInterval(interval)
  }
}


const deleteAll = async () => {

  let tempListData:Array<FileOperation>  = [];

  for(let i = 0; i < listData.value.length;i++){
    if(listData.value[i].remote){
      // 删除文件
      let res = await file.delFile(listData.value[i].localPath);
    }else{
      tempListData.push(listData.value[i]);
    }
  }
  synchronization.setFileOperationList(tempListData);
  listData.value = tempListData;
  popup.value.close();
  uni.showToast({
    title:"删除成功",
    icon:"success",
    duration:2000
  })
}

</script>

<style>

</style>
