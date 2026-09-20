<template>
  <el-dialog @closed="close" :append-to-body="true" width="650px" v-model="visible" title="批量更新钻孔" class="text-center dialog " style="border-radius: 10px;">

    <div class="w-100"  style="height: 76px;">
      <el-checkbox
          class=" w-100 ms-5 "

          v-model="checkAll"
          :indeterminate="isIndeterminate"
          @change="handleCheckAllChange"
      >全选</el-checkbox>

      <el-checkbox-group
          class=" w-100 ms-5 "
          v-model="checkedFields"
          @change="handleCheckedFieldsChange">

        <el-checkbox class="float-start"  v-for="field in fields" :key="field" :label="field">{{
            field
          }}</el-checkbox>
      </el-checkbox-group>

    </div>

    <!-- 输入表单区域 -->
    <div class="form-container" style="max-height: 300px; overflow-y: auto; padding: 20px;">
      <el-form :model="formData" ref="formRef" label-width="100px">
        
        <!-- 设计深度 -->
        <el-form-item 
          v-if="checkedFields.includes('设计深度')" 
          label="设计深度"
          :rules="[{ required: true, message: '请输入设计深度', trigger: 'blur' }]"
          prop="boreDepth">
          <el-input-number 
            v-model="formData.boreDepth" 
            :min="0" 
            :precision="2"
            placeholder="请输入设计深度(m)"
            style="width: 100%;" />
        </el-form-item>

        <!-- 钻孔性质 -->
        <el-form-item 
          v-if="checkedFields.includes('钻孔性质')" 
          label="钻孔性质"
          :rules="[{ required: true, message: '请选择钻孔性质', trigger: 'change' }]"
          prop="boreholeProperty">
          <el-select v-model="formData.boreholeProperty" placeholder="请选择钻孔性质" style="width: 100%;">
            <el-option v-for="item in bore_property" :key="item.value" :label="item.label"
                       :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>

        <!-- 孔口直径 -->
        <el-form-item 
          v-if="checkedFields.includes('孔口直径')" 
          label="孔口直径"
          :rules="[{ required: true, message: '请输入孔口直径', trigger: 'blur' }]"
          prop="holeDiameter">
          <el-input-number 
            v-model="formData.holeDiameter" 
            :min="0" 
            :precision="1"
            placeholder="请输入孔口直径(mm)"
            style="width: 100%;" />
        </el-form-item>

        <!-- 技术要求 -->
        <el-form-item 
          v-if="checkedFields.includes('技术要求')" 
          label="技术要求"
          :rules="[{ required: true, message: '请输入技术要求', trigger: 'blur' }]"
          prop="boreRequireText">
          <el-input 
            v-model="formData.boreRequireText" 
            type="textarea"
            :rows="3"
            placeholder="请输入技术要求"
            style="width: 100%;" />
        </el-form-item>

      </el-form>
    </div>

    <div class="download-template">
      <el-button @click="close()">取 消</el-button>
      <el-button :loading="submitLoading" type="primary" @click="submitUpload">确 定</el-button>
    </div>


  </el-dialog>


</template>

<script setup >
import { ref, watch, reactive } from 'vue'

const visible = ref(false)

const props = defineProps({
  show:{
    type:Boolean,
    default:false
  },
})

const emit = defineEmits(['update:show', 'confirm'])
const {proxy} = getCurrentInstance() // 获取组件实例
const {bore_property} = proxy.useDict ('bore_property');

watch(()=>props.show,(value)=>{
  console.log('展示',value);
  visible.value = value;
  if (value) {
    // 重置表单数据
    resetForm();
  }
}, { immediate: true })

const checkAll = ref(false)
const isIndeterminate = ref(true)
const checkedFields = ref(['设计深度'])
const fields = [ '设计深度','钻孔性质','孔口直径','技术要求'];

// 表单数据
const formData = reactive({
  boreDepth: null,      // 设计深度
  boreholeProperty: '',         // 钻孔性质
  holeDiameter: null,     // 孔口直径
  boreRequireText: '' // 技术要求
})

const formRef = ref()

const handleCheckAllChange = (val) => {
  checkedFields.value = val ? fields : []
  isIndeterminate.value = false
}

const handleCheckedFieldsChange = (value) => {
  const checkedCount = value.length
  checkAll.value = checkedCount === fields.length
  isIndeterminate.value = checkedCount > 0 && checkedCount < fields.length
}

const submitLoading = ref(false)

// 重置表单
const resetForm = () => {
  formData.boreDepth = null
  formData.boreholeProperty = ''
  formData.holeDiameter = null
  formData.boreRequireText = ''
  
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const submitUpload = async () => {
  if (checkedFields.value.length === 0) {
    proxy.$modal.msgWarning('请至少选择一个要修改的字段')
    return
  }

  // 验证表单
  try {
    await formRef.value.validate()
  } catch (error) {
    proxy.$modal.msgError("请完善表单信息")
    return
  }

  submitLoading.value = true
  
  try {
    // 构建更新数据
    const updateData = {}
    
    if (checkedFields.value.includes('设计深度')) {
      updateData.boreDepth = formData.boreDepth
    }
    if (checkedFields.value.includes('钻孔性质')) {
      updateData.boreholeProperty = formData.boreholeProperty
    }
    if (checkedFields.value.includes('孔口直径')) {
      updateData.holeDiameter = formData.holeDiameter
    }
    if (checkedFields.value.includes('技术要求')) {
      updateData.boreRequireText = formData.boreRequireText
    }

    // 发送确认事件给父组件
    emit('confirm', {
      updateData: updateData,
      checkedFields: checkedFields.value
    })

    close()
    
  } catch (error) {
    console.error('批量更新失败:', error)
    proxy.$modal.msgError('批量更新失败，请重试')
  } finally {
    submitLoading.value = false
  }
}

const close = () => {
  visible.value = false
  emit('update:show', false)
}

</script>

<style scoped>
.custom-tree-node-container>>>.is-penultimate .el-tree-node__children {
  display: flex;
  flex-direction: row;
  flex-wrap: wrap;
}

.custom-tree-node-container>>>.is-penultimate .el-tree-node__children div {
  width: 16%;
}

.download-template {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 20px;
}

.form-container {
  text-align: left;
  border-top: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
  margin: 0 0;
}

.dialog{
  border-radius: 10px;
}
</style>