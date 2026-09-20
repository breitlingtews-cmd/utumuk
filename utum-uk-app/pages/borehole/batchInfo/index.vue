<template>

  <uni-nav-bar left-icon="left" status-bar @clickLeft="useNavBar().back()" title="批次关联委托">
  </uni-nav-bar>

  <scroll-view scroll-y="true" class="scroll_y">

    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="form" :model="formData" border :rules="rules" validate-trigger="blur" :label-width="120"
                   style="width: 100%">

          <uni-forms-item label="取样类型" name="samplingType" required>
            <uni-data-select
                v-model="formData.orderType"
                :localdata="orderTypeList"
                disabled
                :clear = 'false'
            ></uni-data-select>
<!--            <uk-select-input v-model="formData.orderType" :fileds="{onlyChose:true}"-->
<!--                             :selectList="orderTypeList"></uk-select-input>-->
          </uni-forms-item>
          <uni-forms-item label="试验批号" name="testBatchNumber" required>
            <view class="code-input-wrap">
              <text class="code-prefix">{{ preTestBatchNumber }}</text>
              <uni-easyinput
                  class="code-input"
                  type="text"
                  v-model="formData.testBatchNumber"
                  :maxlength="3"
                  @input="onCodeInput('testBatchNumber', 3)"
                  placeholder="请输入3位数字"/>
            </view>
          </uni-forms-item>
          <uni-forms-item label="试验编号" name="testNumber" required>
            <view class="code-input-wrap">
              <text class="code-prefix">{{ preTestNumber }}</text>
              <uni-easyinput
                  class="code-input"
                  type="text"
                  v-model="formData.testNumber"
                  :maxlength="3"
                  @input="onCodeInput('testNumber', 3)"
                  placeholder="请输入3位数字"/>
            </view>
          </uni-forms-item>

          <uni-forms-item label="样品起始编号" name="sampleNumber" required>
            <view class="code-input-wrap">
              <text class="code-prefix">{{ preSampleNumber }}</text>
              <uni-easyinput
                  class="code-input"
                  type="text"
                  v-model="formData.sampleNumber"
                  :maxlength="5"
                  @input="onCodeInput('sampleNumber', 5)"
                  placeholder="请输入5位数字"/>
            </view>
          </uni-forms-item>

          <uni-forms-item label="关联委托" name="entrustId" required>
<!--            <uk-select-input v-model="formData.entrustId" :fileds="{onlyChose:true}"-->
<!--                             :selectList="entrustIdList"></uk-select-input>-->
            <uni-data-select
                v-model="formData.entrustId"
                :localdata="entrustIdList"
                disabled
                :clear = 'false'
            ></uni-data-select>
          </uni-forms-item>

          <uni-forms-item label="收样日期" name="sampleCollectionDate">
            <uni-datetime-picker v-model="formData.sampleCollectionDate" type="date"
                                 placeholder="请选择收样日期"></uni-datetime-picker>
          </uni-forms-item>

          <!-- 计划结束时间 -->
          <uni-forms-item label="送样日期:" name="sampleDeliveryDate">
            <uni-datetime-picker v-model="formData.sampleDeliveryDate" type="date"
                                 placeholder="请选择送样日期"></uni-datetime-picker>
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
  onLoad
} from "@dcloudio/uni-app";

import {
  ref
} from "vue"

import {
  useDictSync
} from "@/utils/dict";
import store from '@/store'
import {
  useNavBar
} from '@/public/hook/useNavBar';
import {
  DrillSampling
} from "@/public/common/objectType";

import {
  listSamping
} from "@/api/soiltest/entrustsamping";

import {
  listEntrust,getSampingEntrustDateInfo
} from "@/api/soiltest/entrust";

import {
  addBatch,
  getNextTestBatchInfo,
} from "@/api/soiltest/batch";

const rules = ref({
  orderType: {
    rules: [
      {
        required: true,
        errorMessage: '请选择取样类型',
      }
    ]
  },
  testBatchNumber: {
    rules: [
      {
        required: true,
        errorMessage: '请输入试样批号',
      },
      {
        pattern: /^\d{3}$/,
        errorMessage: '试验批号后缀需为3位数字',
      }
    ]
  },
  testNumber: {
    rules: [
      {
        required: true,
        errorMessage: '请输入试样编号',
      },
      {
        pattern: /^\d{3}$/,
        errorMessage: '试验编号后缀需为3位数字',
      }
    ]
  },
  sampleNumber: {
    rules: [
      {
        required: true,
        errorMessage: '请输入样品起始编号',
      },
      {
        pattern: /^\d{5}$/,
        errorMessage: '样品起始编号后缀需为5位数字',
      }
    ]
  },
  entrustId: {
    rules: [{
      required: true,
      errorMessage: '请选择委托',
    }]
  },
  sampleCollectionDate: {
    rules: [{
      required: true,
      errorMessage: '请选择收样日期',
    }]
  },
  sampleDeliveryDate: {
    rules: [{
      required: true,
      errorMessage: '请选择送样日期',
    }]
  },
})



const formData = ref({} as DrillSampling);

const orderTypeList = ref([])
//委托列表
const entrustIdList = ref([])
const currentProject = ref()
const sampingId = ref("");
const preTestBatchNumber = ref("")
const preTestNumber = ref("")
const preSampleNumber = ref("")

type CodeField = "testBatchNumber" | "testNumber" | "sampleNumber"

const normalizeSuffix = (value: string, maxLen: number) => {
  return value.replace(/\D/g, "").slice(-maxLen)
}

const splitNumberWithPrefix = (value?: string | null) => {
  if (!value) {
    return { prefix: "", suffix: "" }
  }
  const text = String(value).trim()
  const match = text.match(/^(.*-)(\d+)$/)
  if (!match) {
    return { prefix: "", suffix: text }
  }
  return {
    prefix: match[1],
    suffix: match[2],
  }
}

const applyBatchNumberParts = (data: any = {}) => {
  const target = formData.value as any
  const testBatch = splitNumberWithPrefix(data.testBatchNumber)
  preTestBatchNumber.value = testBatch.prefix
  target.testBatchNumber = normalizeSuffix(testBatch.suffix, 3)

  const testNo = splitNumberWithPrefix(data.testNumber)
  preTestNumber.value = testNo.prefix
  target.testNumber = normalizeSuffix(testNo.suffix, 3)

  const sampleNo = splitNumberWithPrefix(data.sampleNumber)
  preSampleNumber.value = sampleNo.prefix
  target.sampleNumber = normalizeSuffix(sampleNo.suffix, 5)
}

const onCodeInput = (field: CodeField, maxLen: number) => {
  const target = formData.value as any
  const val = String(target[field] ?? "")
  target[field] = val.replace(/\D/g, "").slice(0, maxLen)
}

onLoad(async (option) => {
  await initDict()
  currentProject.value = JSON.parse(JSON.stringify(store.getters.projectInfo))
  if(option.sampingId){
    console.log('样品id', option.sampingId)
    sampingId.value = option.sampingId
    let enRes = await listSamping({pageNum: 1, pageSize: 1, sampingId: sampingId.value})
    // 查询批次是否包含该委托
    if (enRes.code == 200 && enRes.rows && enRes.rows.length > 0 && enRes.rows[0].entrustId !=null ) {
      console.log('样品委托信息',enRes.rows[0])
      let sampling = enRes.rows[0]
      formData.value.orderType = sampling.smapingType;
       let res = await listEntrust({
        projectId: currentProject.value.id,
        testType: sampling.smapingType,
        pageNum: 1,
        pageSize: 99999,
      })
      entrustIdList.value = res.rows.map(item => {
        return {
          text: `${item.testType} ${item.entrustDate}`,
          value: item.id
        }
      })
      formData.value.entrustId = sampling.entrustId
      //查询送样日期
     let res2 = await getSampingEntrustDateInfo({entrustId:sampling.entrustId})
     formData.value.sampleCollectionDate = res2.data.sampleCollectionDate
     formData.value.sampleDeliveryDate = res2.data.sampleDeliveryDate
      //编号信息
      let res3 = await getNextTestBatchInfo({orderType:sampling.smapingType})
      if(res3.code == 200 && res3.data){
        applyBatchNumberParts(res3.data)
      }

    }
  }
  //委托列表查询

})

async function initDict() {
// 获取字典数据
  const dicts = await useDictSync("test_entrust_type");

  // 赋值给响应式数据
  orderTypeList.value = dicts.test_entrust_type

  console.log('类型',orderTypeList.value)

}


const form = ref(null)

const submit = async () => {
  formData.value.projectName = currentProject.value.projectName;
  formData.value.belongProjectId = currentProject.value.id;
  form.value.validate().then(async () => {
    const submitData = {
      ...formData.value,
      testBatchNumber: `${preTestBatchNumber.value}${formData.value.testBatchNumber || ""}`,
      testNumber: `${preTestNumber.value}${formData.value.testNumber || ""}`,
      sampleNumber: `${preSampleNumber.value}${formData.value.sampleNumber || ""}`,
    }
    let res: any = await addBatch(submitData);
    if (res.code == 200) {
      uni.showToast({
        title: '增加批次成功,请重新扫描',
        icon: "none",
        duration: 1800,
      });
      setTimeout(()=>{
        uni.navigateBack()
      },1800)

    } else {
      uni.showToast({
        title: res.msg,
        icon: "none",
        duration: 2000
      });
    }
  }).catch(err => {
    console.log(err)
  })

}


</script>

<style scoped>
.content {
  text-align: center;
  height: 400upx;
  margin-top: 200upx;
}

.match-orange {
  width: 70px;
  height: 40px;
  background: url(@/static/images/ico/match-orange.png) center no-repeat;

}

.example {
  padding: 15px;
}

.scan {
  margin-left: 14px;
  width: 14px;
  height: 14px;
  background: url(@/static/images/ico/scan-orange.png) center no-repeat;
}

.code-input-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}

.code-prefix {
  min-width: 72px;
  color: #606266;
  white-space: nowrap;
}

.code-input {
  flex: 1;
}
</style>

