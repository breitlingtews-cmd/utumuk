<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="useNavBar().back()" :title="navTitle" />

  <scroll-view scroll-y="true" class="scroll_y">
    <view class="list-card">
      <view class="list-view">
        <uni-forms ref="formRef" :model="formData" :rules="rules" validate-trigger="blur"
                   :label-width="120" style="width: 100%" border>
          <uni-forms-item required label="配制日期" name="preparationDate">
            <uni-datetime-picker class="full-click-date" v-model="formData.preparationDate" type="date" />
          </uni-forms-item>

          <uni-forms-item required label="溶液名称" name="solutionName">
            <uni-easyinput v-model="formData.solutionName" placeholder="请输入溶液名称" />
          </uni-forms-item>

          <uni-forms-item label="配制浓度" name="preparedConcentration">
            <view class="input-container">
              <uni-easyinput v-model="formData.preparedConcentration" type="digit" :maxlength="50"
                             :disabled="formData.concentrationUnit === UNIT_NONE"
                             :placeholder="formData.concentrationUnit === UNIT_NONE ? '固体指示剂无需填写浓度' : '请输入配制浓度'" />
              <picker class="unit-picker" mode="selector" :range="unitOptions" range-key="label"
                      :value="selectedUnitIndex"
                      @change="onUnitChange">
                <view class="unit-picker-value">
                  <text>{{ selectedUnitLabel }}</text>
                  <uni-icons type="down" size="14" color="#999" />
                </view>
              </picker>
            </view>
          </uni-forms-item>

          <uni-forms-item label="是否标定" name="standardized">
            <switch color="#F23F58" :checked="formData.standardized === '1'"
                    :disabled="formData.concentrationUnit === UNIT_NONE" @change="toggleStandardized" />
          </uni-forms-item>

          <uni-forms-item v-if="formData.standardized === '1'" required label="标定浓度"
                          name="standardizedConcentration">
            <view class="input-container">
              <uni-easyinput v-model="formData.standardizedConcentration" type="digit" :maxlength="50"
                             placeholder="请输入标定浓度" />
              <text class="unit">{{ selectedUnitLabel }}</text>
            </view>
          </uni-forms-item>

          <uni-forms-item label="备注" name="remark">
            <uni-easyinput v-model="formData.remark" type="textarea" placeholder="请输入备注" />
          </uni-forms-item>
        </uni-forms>
      </view>
    </view>

    <view class="action-area">
      <button v-debounce class="primary-button" :loading="saving" @click="submit">保存</button>
      <button v-if="formData.id" class="cancel-button" @click="removeRecord">
        <uni-icons type="trash" size="18" color="#F23F58" />
        <text>删除记录</text>
      </button>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useNavBar } from '@/public/hook/useNavBar'
import {
  addSolutionPreparation,
  deleteSolutionPreparation,
  getSolutionPreparation,
  updateSolutionPreparation
} from '@/api/soiltest/solutionPreparation'

const saving = ref(false)
const formRef = ref(null)
const formData = ref(defaultForm())
const UNIT_MOL_L = 'MOL_L'
const UNIT_NONE = 'NONE'
const unitOptions = [
  { label: 'mol/L', shortLabel: 'mol/L', value: UNIT_MOL_L },
  { label: 'g/L', shortLabel: 'g/L', value: 'G_L' },
  { label: '——', shortLabel: '——', value: UNIT_NONE }
]
const concentrationPattern = /^\d+(?:\.\d+)?$/
const navTitle = computed(() => formData.value.id ? '编辑溶液配制记录' : '添加溶液配制记录')
const selectedUnitIndex = computed(() => Math.max(0,
  unitOptions.findIndex(option => option.value === formData.value.concentrationUnit)))
const selectedUnitLabel = computed(() => unitOptions
  .find(option => option.value === formData.value.concentrationUnit)?.shortLabel || 'mol/L')
const rules = {
  preparationDate: { rules: [{ required: true, errorMessage: '请选择配制日期' }] },
  solutionName: { rules: [{ required: true, errorMessage: '请输入溶液名称' }] }
}

onLoad(async options => {
  if (!options.id) return
  const res = await getSolutionPreparation(options.id)
  formData.value = {
    ...defaultForm(),
    ...res.data,
    concentrationUnit: res.data.concentrationUnit || UNIT_MOL_L,
    standardized: String(res.data.standardized ?? '0')
  }
})

function today() {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
}

function defaultForm() {
  return {
    id: '', preparationDate: today(), solutionName: '', preparedConcentration: '',
    concentrationUnit: UNIT_MOL_L, standardized: '0', standardizedConcentration: '', remark: ''
  }
}

function onUnitChange(event) {
  const option = unitOptions[Number(event.detail.value)]
  formData.value.concentrationUnit = option?.value || UNIT_MOL_L
  if (formData.value.concentrationUnit !== UNIT_NONE) return
  formData.value.preparedConcentration = ''
  formData.value.standardized = '0'
  formData.value.standardizedConcentration = ''
}

function toggleStandardized(event) {
  formData.value.standardized = event.detail.value ? '1' : '0'
  if (!event.detail.value) formData.value.standardizedConcentration = ''
}

function positive(value) {
  const text = String(value ?? '').trim()
  return concentrationPattern.test(text) && /[1-9]/.test(text)
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch (error) {
    return
  }
  if (formData.value.concentrationUnit !== UNIT_NONE
      && formData.value.preparedConcentration && !positive(formData.value.preparedConcentration)) {
    uni.showToast({ title: '配制浓度必须大于0', icon: 'none' })
    return
  }
  if (formData.value.standardized === '1' && !positive(formData.value.standardizedConcentration)) {
    uni.showToast({ title: '标定浓度必须大于0', icon: 'none' })
    return
  }
  saving.value = true
  try {
    const payload = {
      ...formData.value,
      preparedConcentration: String(formData.value.preparedConcentration ?? '').trim() || null,
      standardizedConcentration: String(formData.value.standardizedConcentration ?? '').trim() || null
    }
    if (payload.concentrationUnit === UNIT_NONE) {
      payload.preparedConcentration = null
      payload.standardized = '0'
      payload.standardizedConcentration = null
    } else if (payload.standardized !== '1') {
      payload.standardizedConcentration = null
    }
    if (payload.id) await updateSolutionPreparation(payload)
    else await addSolutionPreparation(payload)
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 500)
  } finally {
    saving.value = false
  }
}

function removeRecord() {
  uni.showModal({
    title: '提示', content: '此操作将删除当前记录，是否继续？', confirmText: '确定', cancelText: '取消',
    success: async result => {
      if (!result.confirm) return
      await deleteSolutionPreparation(formData.value.id)
      uni.showToast({ title: '删除成功', icon: 'none' })
      setTimeout(() => uni.navigateBack(), 400)
    }
  })
}
</script>

<style scoped>
.full-click-date {
  width: 100%;
}

.full-click-date :deep(.uni-date-editor),
.full-click-date :deep(.uni-date-editor--x),
.full-click-date :deep(.uni-date-x) {
  width: 100%;
}

.full-click-date :deep(.uni-date__x-input) {
  pointer-events: none;
}

.input-container {
  width: 100%;
  display: flex;
  align-items: center;
}

.input-container .uni-easyinput {
  flex: 1;
  min-width: 0;
}

.unit-picker {
  flex: 0 0 104px;
  width: 104px;
  margin-left: 8px;
}

.unit-picker-value {
  width: 100%;
  height: 36px;
  padding: 0 9px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 4px;
  box-sizing: border-box;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  color: #303133;
  font-size: 13px;
}

.unit {
  flex: 0 0 104px;
  width: 104px;
  margin-left: 8px;
  color: #666;
  font-size: 13px;
}

.action-area {
  padding: 10rpx 0 calc(30rpx + env(safe-area-inset-bottom));
}

.action-area button {
  gap: 8rpx;
}
</style>
