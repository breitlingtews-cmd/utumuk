<template>
    <div class="open-hole-container">
      <!-- 新增水位记录的对话框 -->
      <el-dialog :model-value="dialogNewWaterLevel"
                 draggable
                 center align-center
                 class="new-endingInfo-dialog"
                 :lock-scroll="false"
                 @close="closeDialog" :modal="false" title="地下水记录" width="450px">
        <div style="overflow: auto; height: 80%">
          <el-form ref="newWaterLevelRef" :rules="newWaterLevelRules" style="overflow: auto" :model="newWaterLevel"
                   label-width="110px" class="demo-ruleForm">
            <!-- 地下水类型选择 -->
            <el-form-item label="地下水类型" prop="groundwaterType">
              <el-select v-model="newWaterLevel.groundwaterType" placeholder="请选择" style="width: 60%">
                <el-option v-for="item in groundwaterTypeList" :key="item.id" :label="item.label"
                           :value="item.label"></el-option>
              </el-select>
            </el-form-item>

            <!-- 初见水位输入 -->
            <el-form-item label="初见水位" prop="firstWaterLevel">
              <el-input-number v-model="newWaterLevel.firstWaterLevel" style="width: 80%" :controls="false"
                               :precision="2" :step="0.01"></el-input-number>米
            </el-form-item>

            <!-- 初见水位时间选择 -->
            <el-form-item label="初见水位时间" prop="firstWaterTime">
              <el-date-picker v-model="newWaterLevel.firstWaterTime" type="datetime" style="width: 80%"
                              placeholder="选择日期时间" format="YYYY/MM/DD HH:mm:ss"></el-date-picker>
            </el-form-item>

            <!-- 稳定水位输入 -->
            <el-form-item label="稳定水位" prop="stableWaterLevel">
              <el-input-number v-model="newWaterLevel.stableWaterLevel" style="width: 80%" :controls="false"
                               :precision="2" :step="0.01"></el-input-number>米
            </el-form-item>

            <!-- 稳定水位时间选择 -->
            <el-form-item label="稳定水位时间" prop="stableWaterTime">
              <el-date-picker v-model="newWaterLevel.stableWaterTime" type="datetime" style="width: 80%"
                              placeholder="选择日期时间" format="YYYY/MM/DD HH:mm:ss"></el-date-picker>
            </el-form-item>
          </el-form>
        </div>
        <template #footer>
          <el-button type="primary" @click="addNewWaterLevel">确认</el-button>
          <el-button @click="resetForm">重置</el-button>
        </template>
      </el-dialog>
        <!-- 添加地下水记录按钮 -->
        <div class="add-button" v-if="zkDesignStates == 1">
            <el-button type="warning" round @click="dialogNewWaterLevel = true">添加地下水记录</el-button>
        </div>

        <!-- 当waterLevelList为空时显示空记录提示 -->
        <el-empty description="暂无记录" v-if="waterLevelList.length === 0" style="width: 100%"></el-empty>
        <!-- 当waterLevelList不为空时显示水位记录 -->
        <el-collapse class="my-collapse" v-else>
            <el-collapse-item v-for="item in waterLevelList" :key="item.id">
                <!-- 折叠项的标题部分 -->
                <template #title>
                    <div class="title-width">
                        <el-descriptions :column="2">
                            <el-descriptions-item label="地下水类型:">{{ item.groundwaterType
                            }}</el-descriptions-item>
                            <el-descriptions-item label="初见水位:">{{ item.firstWaterLevel }}</el-descriptions-item>
                        </el-descriptions>
                    </div>

                </template>
                <!-- 折叠项的详细内容部分 -->
                <el-descriptions>
                    <el-descriptions-item :span="3" label="初见水位时间:">{{ formatDate(item.firstWaterTime)
                    }}</el-descriptions-item>
                    <el-descriptions-item label="稳定水位:">{{ item.stableWaterLevel }}</el-descriptions-item>
                    <el-descriptions-item :span="3" label="稳定水位时间:">{{ formatDate(item.stableWaterTime)
                    }}</el-descriptions-item>
                    <el-descriptions-item :span="3" label="样品描述:">{{ item.description }}</el-descriptions-item>
                </el-descriptions>
            </el-collapse-item>
        </el-collapse>

    </div>


</template>
  
<script setup>
import { defineProps } from "vue";
import { getWaterLevelInfo, addWaterLevel } from "@/api/project/drillingdata/waterlevel.js";
import { getZkDesign } from "@/api/project/drillingdata.js";
const zkDesignStates = ref()
const props = defineProps({
    boreholeId: String,
})
// 定义响应式变量
const dialogNewWaterLevel = ref(false);
const openHoleInfo = ref({});
const waterLevelList = ref([]);
const newWaterLevelRef = ref(null)
const newWaterLevel = ref({
    groundwaterType: '',
    firstWaterLevel: '',
    firstWaterTime: '',
    stableWaterLevel: '',
    stableWaterTime: '',
    description: '',
    boreholeId: props.boreholeId
});

// 地下水类型列表
const groundwaterTypeList = ref([
    {
        id: 1,
        label: "潜水"
    },
    {
        id: 2,
        label: "上层滞水"
    },
    {
        id: 3,
        label: "承压水"
    },
    {
        id: 4,
        label: "地表水"
    }
]);

// 表单验证规则
const newWaterLevelRules = ref({
    groundwaterType: [{ required: true, message: '请选择地下水类型', trigger: 'blur' }],
    firstWaterLevel: [{ required: true, message: '请输入初见水位', trigger: 'blur' }],
    firstWaterTime: [{ required: true, message: '请选择初见水位时间', trigger: 'blur' }],
    stableWaterLevel: [{ required: true, message: '请输入稳定水位', trigger: 'blur' }],
    stableWaterTime: [{ required: true, message: '请选择稳定水位时间', trigger: 'blur' }]
});

// 日期格式化函数
const formatDate = (date) => {
    const d = new Date(date);
    const pad = (n) => (n < 10 ? '0' + n : n);
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
};


// 添加新水位记录的逻辑
const addNewWaterLevel = () => {
    newWaterLevelRef.value.validate((valid) => {
        if (valid) {
            newWaterLevel.value.firstWaterTime = formatDate(newWaterLevel.value.firstWaterTime);
            newWaterLevel.value.stableWaterTime = formatDate(newWaterLevel.value.stableWaterTime);

            addWaterLevel(newWaterLevel.value).then(res => {
                dialogNewWaterLevel.value = false;
                resetForm();
                getWaterLevelList();
            })



        } else {
            // 验证失败，提示错误信息
            console.log('验证失败');
            return;
        }
    });
};

// 重置表单的逻辑
const resetForm = () => {
    const form = newWaterLevel.value;
    const boreholeId = form.boreholeId; // 保存 boreholeId 的值
    for (let key in form) {
        if (key !== 'boreholeId') {
            form[key] = '';
        }
    }
    form.boreholeId = boreholeId; // 重新赋值 boreholeId
};

function closeDialog() {
    dialogNewWaterLevel.value = false;
}

function getWaterLevelList() {
    getWaterLevelInfo({
        boreholeId: props.boreholeId
    }).then(res => {
        waterLevelList.value = [];
        res.data.forEach(item => {
            waterLevelList.value.push(item);
        });
        console.log(waterLevelList.value)
    })
}

onMounted(() => {
    getWaterLevelList();
    getZkDesign(props.boreholeId).then((res) => {
        if (res.code === 200) {
            zkDesignStates.value = res.data.boreStatus;
        }
    })
})


</script>
  
<style scoped lang="scss">
.open-hole-container {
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

.main {
    display: flex;
    flex-wrap: wrap;
}

.button_right {
    width: 100%;
    text-align: right;
}

/* .descriptions ::deep(.el-descriptions__body) {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
}

.descriptions ::deep(.el-descriptions__cell) {
    display: flex;
    align-items: center;
    flex: 1 1 50%;
    margin: 10px;
} */

/* el-descriptions__header 会有默认的底部边缘值，此处去除 */


/* ::deep(.el-collapse-item__header) {
    width: 90% !important;
} */



.my-label {
    width: 200px;
    color: #999;
    font-weight: normal;
    background: #fff;
}

.my-class {
    max-width: 295px;
    word-break: break-all;
    word-wrap: break-word;
}

.my-collapse {
    flex: 1;
    overflow-y: auto;
}

.title-width{
    width: 95%;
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

:deep(.new-endingInfo-dialog){
  border-radius: 12px;
}
</style>
