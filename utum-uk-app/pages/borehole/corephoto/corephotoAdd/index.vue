<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()" :title="navTitle">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">
    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" border :model="formData" :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%">
          <uni-forms-item label="序号" name="sort" required v-if="formData.imageType === '1'">
            <uni-easyinput type="digit" v-model="formData.sort" placeholder="请输入序号"/>
          </uni-forms-item>

          <!-- 					<uni-forms-item label="总箱数" name="count" required>
                      <uni-easyinput type="digit" v-model="formData.count" placeholder="请输入总箱数" />
                    </uni-forms-item> -->
          <uni-forms-item label="岩芯顶深" name="startDepth" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.startDepth" placeholder="请输入顶深"
              />
              <view>米</view>
            </view>
          </uni-forms-item>
          <uni-forms-item label="岩芯底深" name="endDepth" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.endDepth" placeholder="请输入底深"
              />
              <view>米</view>
            </view>
          </uni-forms-item>

          <uni-forms-item label="岩芯描述" name="description">
            <uni-easyinput type="textarea" v-model="formData.description" placeholder="请输入岩芯描述"/>
          </uni-forms-item>


          <uni-forms-item label="岩芯照片" name="images">
            <uk-image-video-input style="background: white" :limit="1" :fileds="{
					          workType:'岩芯拍照'
					}" :cameraType="['camera','coreOnly','file']" v-model="formData.images"></uk-image-video-input>
          </uni-forms-item>

        </uni-forms>
      </view>
      <view class="d-flex mt-3 pb-3">
        <button v-debounce class="primary-button" @click="submit">提交</button>
      </view>
    </view>

  </scroll-view>
</template>

<script setup lang="ts">
import {computed, ref} from 'vue';
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";
import {
  useNavBar
} from '@/public/hook/useNavBar';
import {decodeBoreholeCode, formatBoreholeTitle} from '@/utils/boreholeTitle';
import {v4 as uuidv4} from 'uuid';
import {addPhoto, updatePhoto} from '@/api/borehole/corephoto'
import store from '@/store'
import * as math from "mathjs";

const currentProject = ref({})
const form = ref(null)
const title = ref("新增岩芯")
const boreholeCode = ref("")
const navTitle = computed(() => formatBoreholeTitle(title.value, boreholeCode.value))

const currentId = ref("")

const handleType = ref("add")

let formData = ref({
  id: "",
  startDepth: null,
  endDepth: null,
  sort: 1,
  count: 1,
  createTime: "",
  description: "",
  images: undefined,
  boreholeId: ""

})

onLoad((option) => {
  currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))
  currentId.value = option.id
  boreholeCode.value = decodeBoreholeCode(option.boreholeCode)
  formData.value.imageType = option.imageType
  if (option.type == 'add') {
    title.value = "新增岩芯照片"
    handleType.value = "add"

   formData.value.sort = Number(option.lastSort)+1
   formData.value.startDepth = option.lastEndDepth
   formData.value.endDepth = math.format(math.add(math.bignumber(option.lastEndDepth),math.bignumber(5)))

  } else {
    handleType.value = "edit"
    title.value = "编辑岩芯照片"
    let item = JSON.parse(option.item)
    formData.value = item;
    console.log(item);
    console.log(formData.value);
  }

  formData.value.boreholeId = currentId.value
})

const rules = ref({
  sort: {
    rules: [
      {
        required: true,
        errorMessage: '请输入序号',
      }
    ]
  },
  // count: {
  // 	rules: [
  // 		{
  // 			required: true,
  // 			errorMessage: '请输入箱数',
  // 		}
  // 	]
  // },
  startDepth: {
    rules: [{
      required: true,
      errorMessage: '请输入顶深',
    }]
  },
  endDepth: {
    rules: [{
      required: true,
      errorMessage: '请输入底深',
    }]
  },
})

// 提交
const submit = () => {
  console.log("formData.value.startDepth:", formData.value.startDepth);
  console.log("formData.value.endDepth:", formData.value.endDepth);
  if (Number(formData.value.startDepth) >= Number(formData.value.endDepth)) {
    uni.showToast({
      title: "底深需要大于顶深",
      icon: "none"
    })
    return;
  }


  form.value.validate().then(async response => {

    //添加
    if (handleType.value === 'add') {
      formData.value.id = uuidv4().replace(/-/g, '')
      let res = await addPhoto(formData.value)
      if (res.code == 200) {
        uni.navigateBack()
        uni.showToast({
          title: '添加成功',
          duration: 2000
        });

      } else {
        uni.showToast({
          title: res.msg,
          icon: "none",
          duration: 2000
        });
      }
    } else {
      //编辑
      let res = await updatePhoto(formData.value)
      if (res.code == 200) {
        uni.navigateBack()
        uni.showToast({
          title: '更新成功',
          duration: 2000
        });

      } else {
        uni.showToast({
          title: res.msg,
          icon: "none",
          duration: 2000
        });
      }
    }
  })

}
</script>

<style>
</style>
