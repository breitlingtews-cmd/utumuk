<template>

  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="添加钻机">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">

    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" :model="formData" :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%" border>

          <uni-forms-item label="钻机编号" name="drillingRigCode" required>
            <uni-easyinput type="text" v-model="formData.drillingRigCode" placeholder="请输入钻机编号"/>
          </uni-forms-item>

          <uni-forms-item label="设备类型" name="drillingRigType" required>
            <!--            <uni-combox :candidates="drilling_rig_type.map(item => item.value)" placeholder="请选择或输入设备类型"
                                    v-model="formData.drillingRigType"></uni-combox>-->
            <uk-select-input v-model="formData.drillingRigType" :fileds="{}"
                             :selectList="drilling_rig_type"></uk-select-input>
          </uni-forms-item>
          <uni-forms-item label="设备型号" name="drillingRigModel" required>
            <uni-easyinput type="text" v-model="formData.drillingRigModel" placeholder="请输入设备型号"/>
          </uni-forms-item>
          <uni-forms-item label="机台高" name="drillingRigHeight" required>
            <view class="flex-gap5">
              <uni-easyinput type="digit" v-model="formData.drillingRigHeight" placeholder="请输入机台高"
                             @blur="event => onInput(event, 'drillingRigHeight')"/>
              <view>米</view>
            </view>
          </uni-forms-item>

          <uni-forms-item label="钻机班组" name="belongDrillingGroupId" required>
            <!--            <uni-easyinput type="text" v-model="formData.belongDrillingGroupId" placeholder="请输入钻机班组"/>-->
            <uni-easyinput type="text" v-model="teamName" placeholder="请输入钻机班组" disabled/>
          </uni-forms-item>

          <uni-forms-item label="钻机机长" name="drillingRigCaptain" required>
            <uni-easyinput type="text" v-model="formData.drillingRigCaptain" placeholder="请输入钻机机长"/>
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
  addRig,
  getDrillingRigGroup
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
  DrillingRig
} from "@/public/common/objectType";

import {v4 as uuidv4} from 'uuid';

/*const {
  drilling_rig_type
} = useDict("drilling_rig_type") as any*/

const drilling_rig_type = ref([]);

const formData = ref({} as DrillingRig);


const boreholeId = ref('')

const rules = ref({
  drillingRigCode: {
    rules: [
      {
        required: true,
        errorMessage: '请输入钻机编号',
      }
    ]
  },
  drillingRigType: {
    rules: [
      {
        required: true,
        errorMessage: '请选择设备类型',
      }
    ]
  },
  drillingRigModel: {
    rules: [
      {
        required: true,
        errorMessage: '请输入设备型号',
      }
    ]
  },
  drillingRigHeight: {
    rules: [
      {
        required: true,
        errorMessage: '请输入机台高',
      }
    ]
  },
  belongDrillingGroupId: {
    rules: [
      {
        required: true,
        errorMessage: '请输入钻机班组',
      }
    ]
  },
  drillingRigCaptain: {
    rules: [
      {
        required: true,
        errorMessage: '请输入钻机机长',
      }
    ]
  },
})

const projectId = ref('')
const groupId = ref('')

onLoad(async (option) => {
  await initDict()
  projectId.value = option.belongProjectId;
  groupId.value = option.groupId;

  formData.value.belongProjectId = projectId.value
  formData.value.belongDrillingGroupId = groupId.value
  await getDrillingRigGroupName()
})


const form = ref(null)

const teamName = ref("")

const getDrillingRigGroupName = async () => {
  if (groupId.value) {
    let res = await getDrillingRigGroup(groupId.value)
    teamName.value = res.data.teamName;
  }

}

const submit = async () => {

  form.value.validate().then(async response => {
    formData.value.id = uuidv4().replace(/-/g, '') // 生成 UUID 并去除所有的破折号
    console.log('uuid', formData.value.id)
    let res: any = await addRig(formData.value);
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

const onInput = (event, fieldName, decimalPlaces = 2) => {
  let value = event.detail.value;
  if (value.includes('.')) {
    const [integerPart, decimalPart] = value.split('.');
    value = `${integerPart}.${decimalPart.slice(0, decimalPlaces)}`;
  }
  formData.value[fieldName] = value;
}
</script>

<style scoped>

</style>
