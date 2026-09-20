<template>

  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="编辑钻机">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">

    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" :model="formData" border :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%">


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
              <uni-easyinput type="digit" v-model="formData.drillingRigHeight" placeholder="请输入机台高"/>
              <view>米</view>
            </view>
          </uni-forms-item>

          <uni-forms-item label="钻机班组" name="belongDrillingGroupId" required>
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
  getInfo,
  editDrillingRig,
  getDrillingRigGroup
} from "@/api/home/drillingrig.js";


import {
  onMounted,
  ref,
  watch,
  getCurrentInstance
} from "vue"
import {
  useNavBar
} from '@/public/hook/useNavBar';

import {
  DrillingRig
} from "@/public/common/objectType";

import {
  useDict, useDictSync
} from "@/utils/dict";
import UkSelectInput from "@/components/UkSelectInput/UkSelectInput.vue";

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

const currentId = ref('')

onLoad(async (option) => {
  await initDict()
  currentId.value = option.id;
  await getDrillingRigInfo()
  await getDrillingRigGroupName()

})

const teamName = ref("")

const getDrillingRigGroupName = async () => {
  if (formData.value.belongDrillingGroupId) {
    let res = await getDrillingRigGroup(formData.value.belongDrillingGroupId)
    teamName.value = res.data.teamName;
  }

}

const getDrillingRigInfo = async () => {
  let res = await getInfo(currentId.value) as any
  formData.value = res.data;
}

const form = ref(null)


const submit = async () => {

  form.value.validate().then(async response => {
    let res: any = await editDrillingRig(formData.value);
    if (res.code == 200) {
      uni.showToast({
        title: '编辑成功',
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
.magnifying-glass {

  width: 70px;
  height: 40px;
  background: url(@/static/images/ico/magnifying-glass-orange.png) center no-repeat;
}

.example {
  padding: 15px;
}
</style>
