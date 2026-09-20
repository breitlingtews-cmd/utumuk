<template>

  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="添加钻机班组">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">

    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" :model="formData" :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%" border>

          <uni-forms-item label="班组名称" name="teamName" required>
            <uni-easyinput type="text" v-model="formData.teamName" placeholder="请输入班组名称"/>
          </uni-forms-item>

          <uni-forms-item label="班组队长" name="captain" required>
            <uni-easyinput type="text" v-model="formData.captain" placeholder="请输入班组队长"/>
          </uni-forms-item>

          <uni-forms-item label="班组人数" name="headcount" required>
            <uni-number-box v-model="formData.headcount"/>
          </uni-forms-item>

          <uni-forms-item label="班组描述" name="description">
            <uni-easyinput type="textarea" v-model="formData.description" placeholder="请输入班组描述"/>
          </uni-forms-item>
        </uni-forms>
      </view>
    </view>
    <view class="d-flex mt-3 pb-3">
      <button v-debounce class="primary-button" @click="submit">提交</button>
    </view>

  </scroll-view>
</template>

<script setup lang="ts">
import {
  onLoad,
  onShow
} from "@dcloudio/uni-app";


import {
  addDrillingRigGroup
} from "@/api/home/drillingrig.js";


import {
  onMounted,
  ref,
  watch,
  getCurrentInstance
} from "vue"
import UkSelectInput from '@/components/UkSelectInput/UkSelectInput.vue';

import {
  useDict, useDictSync
} from "@/utils/dict";
import {
  useNavBar
} from '@/public/hook/useNavBar';

import {
  DrillingRigGroup
} from "@/public/common/objectType";
import {v4 as uuidv4} from 'uuid';

/*const {
  drilling_rig_type
} = useDict("drilling_rig_type") as any*/

const drilling_rig_type = ref([]);

const formData = ref({} as DrillingRigGroup);


const boreholeId = ref('')

const rules = ref({
  teamName: {
    rules: [
      {
        required: true,
        errorMessage: '请输入班组名称',
      }
    ]
  },
  captain: {
    rules: [
      {
        required: true,
        errorMessage: '请输入班组队长',
      }
    ]
  },
  headcount: {
    rules: [
      {
        required: true,
        errorMessage: '请输入班组人数',
      }
    ]
  }
})

const projectId = ref('')


onLoad(async (option) => {
  await initDict()
  projectId.value = option.belongProjectId;

  formData.value.belongProjectId = projectId.value
  formData.value.headcount = 1

})


const form = ref(null)


const submit = async () => {

  form.value.validate().then(async response => {
    formData.value.id = uuidv4().replace(/-/g, '') // 生成 UUID 并去除所有的破折号
    let res: any = await addDrillingRigGroup(formData.value);
    if (res.code == 200) {
      uni.showToast({
        title: '添加成功',
        duration: 2000
      });
      uni.navigateBack()
    }
  }).catch(err => {
    console.log(err)
  })


}

async function initDict() {
// 获取字典数据
  const dicts = await useDictSync("drilling_rig_type");

  // 赋值给响应式数据
  drilling_rig_type.value = dicts.drilling_rig_type

}
</script>

<style scoped>

</style>
