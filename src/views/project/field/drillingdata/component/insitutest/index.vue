<template>
  <div class="stratum-description-container">

    <!-- 原位实验 -->
    <el-dialog v-model="dialogInsituTest"
               draggable
               center align-center
               class="new-insituTest-dialog"
               :lock-scroll="false"
               :modal="false" title="原位实验" width="450px"
               @close="handleDialogClose">
      <div style="overflow: auto; height: 80%">
        <el-form title="原位试验" :rules="newInsituTestrlues" ref="newInsituTestRef" style="overflow: auto"
                 :model="newInsituTest" label-width="100px" class="demo-ruleForm">
          <el-form-item label="试验类型" prop="testType">
            <el-select v-model="newInsituTest.testType" placeholder="请选择" clearable style="width: 70%">
              <el-option v-for="item in insitu_test_type" :key="item.id" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="实验点顶深" prop="topDepth">
            <el-input-number v-model="newInsituTest.topDepth" style="width: 70%" :controls="false" :min="0"
                             :precision="2" :step="0.01" @change="calculateDepthAndLength"></el-input-number>
            米
          </el-form-item>

          <el-form-item label="实验点底深" prop="bottomDepth">
            <el-input-number v-model="newInsituTest.bottomDepth" style="width: 70%" :controls="false"
                             :min="0" :precision="2" :step="0.01" disabled></el-input-number>
            米
          </el-form-item>

          <el-form-item label="敲击数" prop="blowCount">
            <!-- 动探仍使用原来的可变输入 -->
            <variableInput v-show="newInsituTest.testType === '动探'" :inputCount="3" :isVariable="true"
                           v-model="newInsituTest.blowCount" ref="variableInputRef"></variableInput>
            
            <!-- 标贯改为显示计算后的3次敲击数（只读） -->
            <div v-show="newInsituTest.testType === '标贯'" style="display: flex; align-items: center;">
              <el-input-number 
                v-for="(count, index) in calculatedBlowCounts" 
                :key="index"
                :model-value="count"
                style="width: 60px; margin-left: 5px"
                :controls="false"
                :min="0"
                :precision="0"
                disabled
              ></el-input-number>
            </div>
          </el-form-item>
          
          <el-form-item label="总击数" v-if="newInsituTest.testType === '标贯'" prop="totalBlowCount">
            <el-input-number v-model="newInsituTest.totalBlowCount" style="width: 70%"
                             :controls="false" :min="0" @change="calculateBlowCounts"></el-input-number>
          </el-form-item>

          <el-form-item label="总杆长" prop="rodLength">
            <el-input-number v-model.number="newInsituTest.rodLength" style="width: 70%" :controls="false"
                             :min="0" :precision="2" :step="0.01" disabled></el-input-number>
            米
          </el-form-item>

          <el-form-item label="附件" prop="imageUrl" >
            <Attach  v-model:attachList="newInsituTest.imageUrl"/>
          </el-form-item>

        </el-form>
      </div>
      <template #footer>
        <el-button type="primary" @click="addnewInsituTest">确认</el-button>
        <!--            <el-button @click="resetForm('newInsituTestRef')">重置</el-button>-->
        <el-button @click="handleCancel">取消</el-button>
      </template>
    </el-dialog>

    <div class="add-button">
      <el-button type="warning" round @click="handleAdd" v-if="zkDesign && zkDesign.boreStatus === 1">添加原位试验
      </el-button>
    </div>
    <el-empty description="暂无记录" style="width: 100%" v-if="insituTestList.length === 0"></el-empty>
    <div class="infoDiv">

      <el-collapse v-if="insituTestList.length != 0">
        <el-collapse-item v-for="item in insituTestList" :key="item.id">
          <template #title>
            <div style="width: 95%;">
              <el-descriptions>
                <el-descriptions-item label="试验类型">{{
                    item.testType
                  }}
                </el-descriptions-item>
                <el-descriptions-item label="试验顶深">{{
                    item.topDepth
                  }}
                </el-descriptions-item>
                <el-descriptions-item label="试验底深">{{
                    item.bottomDepth
                  }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
          <el-descriptions style="width: 95%">
            <el-descriptions-item label="试验击数">{{
                item.blowCount
              }}
            </el-descriptions-item>
            <el-descriptions-item label="总击数">{{ item.totalBlowCount }}</el-descriptions-item>
            <el-descriptions-item :span="3" label="总杆长">{{ item.rodLength }}</el-descriptions-item>

            <el-descriptions-item :span="3" label="试验图片" class="image-label">
<!--              <div class="image-info-div" v-if="item.imageUrl">-->
<!--                <div class="image-div" v-for="(el, index) in parseImages(item.imageUrl)" :key="index">-->
<!--                  <el-image :src="el" style="width: 60px;height: 60px"-->
<!--                            :previewSrcList="parseImages(item.imageUrl)"></el-image>-->
<!--                </div>-->
<!--              </div>-->
              <Attach :readonly="true" v-model:attachList="item.imageUrl"/>
            </el-descriptions-item>
          </el-descriptions>
        </el-collapse-item>
      </el-collapse>


    </div>

  </div>
</template>

<script setup>
import {defineProps} from "vue";
import Attach from '@/components/Attach'
import UkUnionInput from '@/views/project/field/drillingdata/component/UkUnionInput';
import {addOpenHole, getOpenHole, getRigTree} from "@/api/project/drillingdata/openhole.js";
import {getZkDesign} from "@/api/project/drillingdata.js";
import useProjectStore from "@/store/modules/project.js";
import useUserStore from "@/store/modules/user.js";
import {
  addStratumDescription,
  getLatestBottomDepth,

} from "@/api/project/drillingdata/stratumdescription.js";
import {addInsituTest, getInsituTestList} from "@/api/project/drillingdata/insitutest.js";
import VariableInput from '@/views/project/field/drillingdata/component/VariableInput';

const projectId = computed(() => useProjectStore().id)
const {proxy} = getCurrentInstance()
const {
  insitu_test_type
} = proxy.useDict("insitu_test_type")
const props = defineProps({
  boreholeId: String,
})
const variableInputRef = ref(null)
const stratumBottomDepthInfo = ref('')
const queryStratumList = ref([])
const dialogInsituTest = ref(false)
const innerVisible = ref(false)
const layerCode1 = ref('');
const layerCode2 = ref('');
const layerCode3 = ref('');
const newInsituTestrlues = {
  topDepth: [
    {required: true, message: '请输入顶层深度', trigger: 'blur'}
  ],
  totalBlowCount: [
    {required: true, message: '总击数不能为空', trigger: 'blur'},
    {type: 'number', min: 1, message: '总击数必须大于0', trigger: 'blur'}
  ],
  blowCount: [
    {required: true, message: '敲击数不能为空', trigger: 'blur'}
  ],

}
const openHole = ref({})
const insituTestList = ref([])
const zkDesign = ref({})
const newInsituTest = ref({})
const newInsituTestRef = ref(null)

// 计算后的3次敲击数（用于标贯显示）
const calculatedBlowCounts = ref([0, 0, 0])

// 计算分开的敲击数的方法
const calculateBlowCounts = () => {
  const total = newInsituTest.value.totalBlowCount || 0
  if (total <= 0) {
    calculatedBlowCounts.value = [0, 0, 0]
    newInsituTest.value.blowCount = "0,0,0"
    return
  }
  
  // 计算平均值和余数
  // 例如：总击数 = 10，则每次 = 3，余数 = 1
  // 结果应该是 [4, 3, 3]（第一位加上余数）
  const average = Math.floor(total / 3)
  const remainder = total % 3
  
  // 初始化为平均值
  const counts = [average, average, average]
  
  // 将余数从第一位开始分配
  // 余数为1时：[average+1, average, average]
  // 余数为2时：[average+1, average+1, average]
  for (let i = 0; i < remainder; i++) {
    counts[i] += 1
  }
  
  calculatedBlowCounts.value = counts
  newInsituTest.value.blowCount = counts.join(",")
}

// 根据实验点顶深自动计算底深和总杆长
const calculateDepthAndLength = () => {
  const topDepth = newInsituTest.value.topDepth
  if (topDepth != null && topDepth >= 0) {
    // 实验点底深 = 实验点顶深 + 0.3
    newInsituTest.value.bottomDepth = Number((topDepth + 0.3).toFixed(2))
    // 总杆长 = 实验点底深 + 2
    newInsituTest.value.rodLength = Number((newInsituTest.value.bottomDepth + 2).toFixed(2))
  } else {
    // 如果顶深无效，重置底深和总杆长
    newInsituTest.value.bottomDepth = null
    newInsituTest.value.rodLength = null
  }
}

// 监听 blowCount 属性，并更新 totalBlowCount（仅对动探有效）
watch(() => newInsituTest.value.blowCount, (newValue) => {
  // 只有动探才需要从blowCount计算totalBlowCount
  if (newInsituTest.value.testType === '动探' && newValue) {
    // 使用 split 方法分割字符串，转换成数组，并计算总和
    const parts = newValue.split(',').map(Number); // 将字符串数组转换为数字数组
    const total = parts.reduce((sum, current) => sum + current, 0); // 计算总和
    newInsituTest.value.totalBlowCount = total; // 更新 totalBlowCount 的值
  }
}, {immediate: true}); // immediate: true 保证组件挂载时立即执行一次

// 监听试验类型变化，重置相关数据
watch(() => newInsituTest.value.testType, (newValue) => {
  if (newValue === '标贯') {
    // 切换到标贯时，重置数据并计算
    newInsituTest.value.totalBlowCount = 0
    calculateBlowCounts()
  } else if (newValue === '动探') {
    // 切换到动探时，重置数据
    newInsituTest.value.blowCount = "0,0,0"
    newInsituTest.value.totalBlowCount = 0
  }
  // 无论切换到哪种类型，都重新计算深度和长度
  calculateDepthAndLength()
})

const fetchInsituTestList = () => {
  getInsituTestList(props.boreholeId).then((res) => {
    if (res.code === 200) {
      insituTestList.value = res.rows
    }
  })

  getZkDesign(props.boreholeId).then((res) => {
    if (res.code === 200) {
      zkDesign.value = res.data
    }
  })
}

watchEffect(() => {
  if (!props.boreholeId) {
    return;
  }
  fetchInsituTestList();
});


const handleAdd = () => {
  dialogInsituTest.value = true
  // 重置表单数据
  newInsituTest.value = {
    testType: "标贯",
    topDepth: null,
    bottomDepth: null,
    totalBlowCount: 0,
    blowCount: "0,0,0",
    rodLength: null,
    imageUrl: ""
  }
  // 初始化计算后的敲击数
  calculateBlowCounts()
  // 初始化深度和长度计算
  calculateDepthAndLength()
}

const handleDialogClose = () => {
  // 对话框关闭时重置表单数据
  newInsituTest.value = {
    testType: "标贯",
    topDepth: null,
    bottomDepth: null,
    totalBlowCount: 0,
    blowCount: "0,0,0",
    rodLength: null,
      imageUrl: ""
  }
  // 重置计算后的敲击数
  calculateBlowCounts()
  // 重置深度和长度计算
  calculateDepthAndLength()
}

const handleCancel = () => {
  dialogInsituTest.value = false
  handleDialogClose()
}

const resetForm = (refName) => {
  // 重置表单数据
  newInsituTest.value = {
    testType: "标贯",
    topDepth: null,
    bottomDepth: null,
    totalBlowCount: 0,
    blowCount: "0,0,0",
    rodLength: null,
    imageUrl: ""
  }
  // 重置计算后的敲击数
  calculateBlowCounts()
  // 重置深度和长度计算
  calculateDepthAndLength()
}

const addnewInsituTest = () => {
  // console.log(newInsituTest.value)
  newInsituTestRef.value.validate((valid) => {
    if (valid) {
      newInsituTest.value.boreholeId = props.boreholeId
      addInsituTest({
        ...newInsituTest.value,
      }).then((res) => {
        if (res.code === 200) {
          proxy.$message({
            message: res.msg,
            type: 'success'
          })
          dialogInsituTest.value = false
          handleDialogClose() // 重置表单数据
          fetchInsituTestList()
        }
      })
    }
  })
}
const handleChange = (value) => {
  newInsituTest.value.rigId = value[1]
}

function parseImages(images) {
  return JSON.parse(images)
}
</script>

<style lang="scss" scoped>
.stratum-description-container {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  gap: 30px;
}

.add-button {
  margin-top: 10px;
  width: 60px;
}

.infoDiv .infoHeader {
  flex-direction: row;
  background-color: #fff;
}

.infoDiv {
  float: left;
  text-align: center;
  height: calc(100% - 210px);
  width: 100%;
  /* overflow: auto; */
}

:deep .title-width .el-descriptions .el-descriptions__body .el-descriptions__table .el-descriptions__cell {
  width: 30%;
}

:deep .el-descriptions__cell {
  padding-bottom: 0px !important;
  font-size: 16px !important;
  color: #353535 !important;
  font-family: PingFang SC-Medium, PingFang SC;
}

:deep .el-descriptions__table {
  flex-wrap: nowrap;

}

:deep .el-descriptions__body .el-descriptions__table .el-descriptions__table {
  text-align: center;
}

:deep .el-collapse-item.is-active .el-descriptions__label:not(.is-bordered-label) {
  color: rgba(53, 53, 53, 0.5) !important;
}

:deep .el-collapse-item .el-descriptions__label:not(.is-bordered-label) {
  color: #353535 !important;
}

:deep .el-collapse-item__header.is-active {
  background: #F2F2F2;
}

:deep .el-collapse-item__header.is-active .el-descriptions .el-descriptions__body .el-descriptions__table .el-descriptions__cell {
  background: #F2F2F2;
  color: rgba(53, 53, 53, 0.5) !important;
}

:deep(.new-insituTest-dialog){
  border-radius: 12px;
}
</style>
