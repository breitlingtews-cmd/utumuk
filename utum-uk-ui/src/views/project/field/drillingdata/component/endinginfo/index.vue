<template>
    <div class="open-hole-container">
      <el-dialog v-model="dialogEndingInfo"
                 draggable
                 center align-center
                 class="new-endingInfo-dialog"
                 :lock-scroll="false" title="终孔记录" width="450px">
        <el-form :model="newEndingInfo" :rules="rules" ref="newEndingInfoForm" label-width="100px" class="demo-ruleForm">
          <el-form-item label="终孔材料" prop="holeSealingMaterial">
            <el-select v-model="newEndingInfo.holeSealingMaterial" placeholder="请选择" size="mini" style="width: 70%">
              <el-option v-for="item in holeSealingMaterialList" :key="item.id" :label="item.label"
                         :value="item.label">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="终孔描述" prop="processDescription">
            <el-input v-model="newEndingInfo.processDescription" type="textarea" :rows="2" placeholder="请输入终孔记录过程"
                      style="width: 70%"></el-input>
          </el-form-item>
          <!-- 勘探结束日期时间选择 -->
          <el-form-item label="结束日期" prop="endingTime">
            <el-date-picker v-model="newEndingInfo.endingTime" type="datetime" style="width: 70%" placeholder="选择日期时间"
                            format="YYYY/MM/DD HH:mm:ss"></el-date-picker>
          </el-form-item>
          <el-form-item label="附件" prop="imageUrl" >
            <Attach  v-model:attachList="newEndingInfo.imagesUrls"/>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button type="primary" @click="addNewEndingInfo">确认</el-button>
          <el-button @click="resetForm">重置</el-button>
        </template>
      </el-dialog>
        <div class="add-button">
            <el-button v-if="endingInfo == null && zkDesignStates == 1" class="button_right" type="warning" round
                @click="showDialogEndingInfo">添加终孔记录</el-button>
        </div>
        <el-empty v-if="endingInfo == null" description="暂无记录" style="width: 100%"></el-empty>
        <el-descriptions border :label-align="center" :column="1" v-if="endingInfo != null">
            <el-descriptions-item label="封孔时间">{{ endingInfo.endingTime }}</el-descriptions-item>
            <el-descriptions-item label="封孔材料">{{ endingInfo.holeSealingMaterial }}</el-descriptions-item>
            <el-descriptions-item label="过程记录">{{ endingInfo.processDescription }}</el-descriptions-item>
            <el-descriptions-item label="终孔图片">
<!--                <div class="image-div" v-for="(el, index) in endingInfo.imagesUrls" :key="index">-->
<!--                    <el-image :src="el" :preview-src-list="endingInfo.imagesUrls" :initial-index=index-->
<!--                        fit="cover"></el-image>-->
<!--                </div>-->
              <Attach :readonly="true" v-model:attachList="endingInfo.imagesUrls"/>
            </el-descriptions-item>
        </el-descriptions>
    </div>

</template>
  
<script setup>
import { defineProps } from "vue";
import { getEndingInfo, addEndingInfo } from "@/api/project/drillingdata/endinginfo.js";
import { getZkDesign } from "@/api/project/drillingdata.js";
import Attach from '@/components/Attach'
const zkDesignStates = ref()
const props = defineProps({
    boreholeId: String,
})
const { proxy } = getCurrentInstance() // 获取组件实例
const { hole_sealing_material } = proxy.useDict('hole_sealing_material'); // 从字典中获取钻孔类型数据
const holeSealingMaterialList = ref(hole_sealing_material); // 响应式地引用钻孔类型数据
const endingInfo = ref(null);
const dialogEndingInfo = ref(false);
const newEndingInfo = ref({
    boreholeId: props.boreholeId,
    holeSealingMaterial: '',
    processDescription: '',
    endingTime: ''
});
const rules = ref({
    holeSealingMaterial: [
        { required: true, message: '请选择终孔材料', trigger: 'change' }
    ],
    processDescription: [
        { required: true, message: '请输入终孔记录过程', trigger: 'blur' }
    ],
    endingTime: [{ required: true, message: '请选择勘探结束时间', trigger: 'blur' }]
});
const newEndingInfoForm = ref(null);

function showDialogEndingInfo() {
    dialogEndingInfo.value = true;
}
// 日期格式化函数
const formatDate = (date) => {
    const d = new Date(date);
    const pad = (n) => (n < 10 ? '0' + n : n);
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
};

function addNewEndingInfo() {
    // 添加新的终孔记录逻辑
    newEndingInfoForm.value.validate((valid) => {
        if (valid) {
            newEndingInfo.value.endingTime = formatDate(newEndingInfo.value.endingTime);
            addEndingInfo(newEndingInfo.value).then(res => {
                dialogEndingInfo.value = false;
                resetForm();
                getEndInfo();
            })
        } else {
            console.log('error submit!!');
            return false;
        }
    });
}

function resetForm() {
    const form = newEndingInfo.value;
    const boreholeId = form.boreholeId; // 保存 boreholeId 的值
    for (let key in form) {
        if (key !== 'boreholeId') {
            form[key] = '';
        }
    }
    form.boreholeId = boreholeId;

}
function getEndInfo() {
    getEndingInfo({
        boreholeId: props.boreholeId
    }).then(res => {
        if (res.data != null) {
            endingInfo.value = null;
            endingInfo.value = res.data;
            endingInfo.value.imagesUrls=JSON.parse(res.data.imagesUrls)
            console.log(endingInfo.value.imagesUrls)
        }

    }).catch(error => {
        console.log(error);
    })
}
onMounted(() => {
    getEndInfo();
    getZkDesign(props.boreholeId).then((res) => {
        if (res.code === 200) {
            zkDesignStates.value = res.data.boreStatus;
        }
    })
})
</script>
  
<style lang="scss" scoped >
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

.button_right {
    margin-left: auto;
}

.image-div {
    width: 15%;
    /* 设置为父容器宽度的20% */
    float: left;
    /* 如果需要多个图片并排显示 */
    margin: 5px;
}
:deep(.new-endingInfo-dialog){
  border-radius: 12px;
}
</style>
  