<template>
  <uni-nav-bar left-icon="left" status-bar :fixed="true" @clickLeft="handleBack"
               :title="pageTitle" right-text="标定浓度" @clickRight="openCalibration" />

  <view class="switcher-shell">
    <SampleQuickSwitcher ref="sampleSwitcher" :samples="sampleQueue" :current-index="currentSampleIndex"
                         :busy="switching" :save-state="autoSaveState"
                         @change="requestSampleSwitch" @picker-change="samplePickerOpen = $event" />
  </view>

  <scroll-view scroll-y class="process-scroll" :scroll-top="scrollTopCommand"
               :scroll-into-view="scrollIntoView" @scroll="handleScroll"
               @touchstart="handleTouchStart" @touchend="handleTouchEnd">

    <view class="page-tools" :class="{ 'has-temporary': sample.temporary }">
      <button v-if="sample.temporary" class="page-tool temporary-convert" @click="openTemporaryConvert">
        <uni-icons type="refreshempty" size="20" color="#a76000" />
        <text>补全并转正式</text>
      </button>
      <button class="page-tool" @click="openResultPreview">
        <uni-icons type="eye" size="20" color="#F23F58" />
        <text>成果预览</text>
      </button>
      <button class="page-tool" @click="openHeaderConfig">
        <uni-icons type="gear" size="20" color="#59636e" />
        <text>表头配置</text>
      </button>
    </view>

    <view id="section-ph" class="list-card section-card">
      <view class="section-title">pH 测定</view>
      <view class="input-grid">
        <label>pH 初读数</label>
        <input v-model="formData.phValue" class="number-input" type="digit" placeholder="请输入"
          :focus="focusedInput === 'phValue'" :confirm-type="processConfirmType('phValue')"
          :confirm-hold="processConfirmType('phValue') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput('phValue')" @confirm="focusNextProcessInput('phValue')" />
        <label>温度（℃）</label>
        <input v-model="formData.phTemperature" class="number-input" type="digit" placeholder="请输入"
          :focus="focusedInput === 'phTemperature'" :confirm-type="processConfirmType('phTemperature')"
          :confirm-hold="processConfirmType('phTemperature') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput('phTemperature')" @confirm="focusNextProcessInput('phTemperature')" />
      </view>
    </view>

    <view v-if="type === 'salt'" id="section-moisture" class="list-card section-card">
      <view class="section-title">风干试样含水率</view>
      <view class="input-grid">
        <label>湿土重（含盒）g</label>
        <input v-model="formData.wetSoilBoxWeight" class="number-input" type="digit" placeholder="请输入"
          :focus="focusedInput === 'wetSoilBoxWeight'" :confirm-type="processConfirmType('wetSoilBoxWeight')"
          :confirm-hold="processConfirmType('wetSoilBoxWeight') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput('wetSoilBoxWeight')" @confirm="focusNextProcessInput('wetSoilBoxWeight')"
          @input="syncBasic" @blur="formatMoistureField('wetSoilBoxWeight', 2, true)" />
        <label>干土重（含盒）g</label>
        <input v-model="formData.drySoilBoxWeight" class="number-input" type="digit" placeholder="请输入"
          :focus="focusedInput === 'drySoilBoxWeight'" :confirm-type="processConfirmType('drySoilBoxWeight')"
          :confirm-hold="processConfirmType('drySoilBoxWeight') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput('drySoilBoxWeight')" @confirm="focusNextProcessInput('drySoilBoxWeight')"
          @input="syncBasic" @blur="formatMoistureField('drySoilBoxWeight', 2, true)" />
        <label>盒重 g</label>
        <input v-model="formData.boxWeight" class="number-input" type="digit" placeholder="请输入"
          :focus="focusedInput === 'boxWeight'" :confirm-type="processConfirmType('boxWeight')"
          :confirm-hold="processConfirmType('boxWeight') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput('boxWeight')" @confirm="focusNextProcessInput('boxWeight')"
          @input="syncBasic" @blur="formatMoistureField('boxWeight', 2, true)" />
        <label>含水率 ω（%）</label>
        <input v-model="formData.waterContent" class="number-input" type="digit" placeholder="请输入或自动计算"
          :focus="focusedInput === 'waterContent'" :confirm-type="processConfirmType('waterContent')"
          :confirm-hold="processConfirmType('waterContent') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput('waterContent')" @confirm="focusNextProcessInput('waterContent')"
          @blur="formatMoistureField('waterContent', 1)" />
      </view>
      <text v-if="waterContentError" class="moisture-error">{{ waterContentError }}</text>
    </view>

    <view v-for="item in inputItems" :id="'section-' + item.key" :key="item.key"
          class="list-card section-card titration-card">
      <view class="section-head">
        <view class="section-title">{{ item.label }}</view>
        <text class="equivalent">当量 {{ equivalentText(item.key) }}</text>
      </view>
      <view class="reading-grid">
        <view class="reading-item"><text>初读数 A</text><input v-model="formData[item.key + 'InitA']" type="digit" placeholder="ml"
          :focus="focusedInput === item.key + 'InitA'" :confirm-type="processConfirmType(item.key + 'InitA')"
          :confirm-hold="processConfirmType(item.key + 'InitA') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput(item.key + 'InitA')" @confirm="focusNextProcessInput(item.key + 'InitA')" /></view>
        <view class="reading-item"><text>终读数 A</text><input v-model="formData[item.key + 'FinalA']" type="digit" placeholder="ml"
          :focus="focusedInput === item.key + 'FinalA'" :confirm-type="processConfirmType(item.key + 'FinalA')"
          :confirm-hold="processConfirmType(item.key + 'FinalA') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput(item.key + 'FinalA')" @confirm="focusNextProcessInput(item.key + 'FinalA')" /></view>
        <view class="reading-item"><text>初读数 B</text><input v-model="formData[item.key + 'InitB']" type="digit" placeholder="ml"
          :focus="focusedInput === item.key + 'InitB'" :confirm-type="processConfirmType(item.key + 'InitB')"
          :confirm-hold="processConfirmType(item.key + 'InitB') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput(item.key + 'InitB')" @confirm="focusNextProcessInput(item.key + 'InitB')" /></view>
        <view class="reading-item"><text>终读数 B</text><input v-model="formData[item.key + 'FinalB']" type="digit" placeholder="ml"
          :focus="focusedInput === item.key + 'FinalB'" :confirm-type="processConfirmType(item.key + 'FinalB')"
          :confirm-hold="processConfirmType(item.key + 'FinalB') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput(item.key + 'FinalB')" @confirm="focusNextProcessInput(item.key + 'FinalB')" /></view>
      </view>
      <view v-if="item.blank" class="blank-row">
        <view class="reading-item"><text>空白初读数</text><input v-model="formData[item.key + 'BlankInit']" type="digit" placeholder="ml"
          :focus="focusedInput === item.key + 'BlankInit'" :confirm-type="processConfirmType(item.key + 'BlankInit')"
          :confirm-hold="processConfirmType(item.key + 'BlankInit') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput(item.key + 'BlankInit')" @confirm="focusNextProcessInput(item.key + 'BlankInit')" /></view>
        <view class="reading-item"><text>空白终读数</text><input v-model="formData[item.key + 'BlankFinal']" type="digit" placeholder="ml"
          :focus="focusedInput === item.key + 'BlankFinal'" :confirm-type="processConfirmType(item.key + 'BlankFinal')"
          :confirm-hold="processConfirmType(item.key + 'BlankFinal') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput(item.key + 'BlankFinal')" @confirm="focusNextProcessInput(item.key + 'BlankFinal')" /></view>
      </view>
      <view class="concentration-row">
        <text>使用浓度</text>
        <view class="concentration-input">
          <input v-model="formData[item.key + 'Molar']" type="digit" placeholder="可手动输入"
            :focus="focusedInput === item.key + 'Molar'" :confirm-type="processConfirmType(item.key + 'Molar')"
            :confirm-hold="processConfirmType(item.key + 'Molar') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput(item.key + 'Molar')" @confirm="focusNextProcessInput(item.key + 'Molar')" />
          <text>mol/L</text>
        </view>
      </view>
      <view class="concentration-row dilution-row">
        <text>样品稀释</text>
        <view class="concentration-input dilution-input">
          <input v-model="formData[item.key + 'DilutionFactor']" type="digit" placeholder="1"
            :focus="focusedInput === item.key + 'DilutionFactor'" :confirm-type="processConfirmType(item.key + 'DilutionFactor')"
            :confirm-hold="processConfirmType(item.key + 'DilutionFactor') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput(item.key + 'DilutionFactor')"
            @confirm="focusNextProcessInput(item.key + 'DilutionFactor')"
            @blur="normalizeDilutionField(item.key)" />
          <text>倍</text>
        </view>
      </view>
      <view class="result-strip">
        <view><text>差量 A</text><strong>{{ display(metrics(item.key).diffA) }}</strong></view>
        <view><text>差量 B</text><strong>{{ display(metrics(item.key).diffB) }}</strong></view>
        <view><text>V 平均</text><strong>{{ display(metrics(item.key).vAverage) }}</strong></view>
        <view><text>摩尔含量</text><strong>{{ display(metrics(item.key).molar) }}</strong></view>
      </view>
      <view class="result-line">
        <text>{{ type === 'water' ? '含量（mg/L）' : '质量摩尔浓度（mmol/kg）' }}</text>
        <strong>{{ display(type === 'water' ? metrics(item.key).content : metrics(item.key).massMolar) }}</strong>
      </view>
    </view>

    <view v-if="type === 'water'" id="section-nh4" class="list-card section-card titration-card">
      <view class="section-head">
        <view class="section-title">NH₄⁺</view>
        <text class="equivalent">空白值沿用上次记录</text>
      </view>
      <view class="reading-grid">
        <view class="reading-item"><text>吸光度 A</text><input v-model="formData.nh4Absorbance" type="digit" placeholder="请输入"
          :focus="focusedInput === 'nh4Absorbance'" :confirm-type="processConfirmType('nh4Absorbance')"
          :confirm-hold="processConfirmType('nh4Absorbance') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput('nh4Absorbance')" @confirm="focusNextProcessInput('nh4Absorbance')"
          @input="syncNh4FromAbsorbance" /></view>
        <view class="reading-item"><text>含量 mg/L</text><input v-model="formData.nh4Content" type="digit" placeholder="请输入"
          :focus="focusedInput === 'nh4Content'" :confirm-type="processConfirmType('nh4Content')"
          :confirm-hold="processConfirmType('nh4Content') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput('nh4Content')" @confirm="focusNextProcessInput('nh4Content')"
          @input="syncNh4FromContent" /></view>
        <view class="reading-item"><text>空白值</text><input v-model="formData.nh4BlankFinal" type="digit" placeholder="请输入"
          :focus="focusedInput === 'nh4BlankFinal'" :confirm-type="processConfirmType('nh4BlankFinal')"
          :confirm-hold="processConfirmType('nh4BlankFinal') === 'next'" cursor-spacing="120"
          @focus="setFocusedInput('nh4BlankFinal')" @confirm="focusNextProcessInput('nh4BlankFinal')"
          @input="syncNh4Blank" /></view>
      </view>
      <view class="concentration-row dilution-row">
        <text>样品稀释</text>
        <view class="concentration-input dilution-input">
          <input v-model="formData.nh4DilutionFactor" type="digit" placeholder="1"
            :focus="focusedInput === 'nh4DilutionFactor'" :confirm-type="processConfirmType('nh4DilutionFactor')"
            :confirm-hold="processConfirmType('nh4DilutionFactor') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput('nh4DilutionFactor')" @confirm="focusNextProcessInput('nh4DilutionFactor')"
            @blur="normalizeDilutionField('nh4')" />
          <text>倍</text>
        </view>
      </view>
      <view class="result-line"><text>稀释后含量（mg/L）</text><strong>{{ display(metrics('nh4').content) }}</strong></view>
      <view class="result-line"><text>摩尔含量（mmol/L）</text><strong>{{ display(metrics('nh4').molar) }}</strong></view>
    </view>

    <view id="section-derived" class="list-card section-card">
      <view class="section-title">自动计算项目</view>
      <view v-for="item in derivedItems" :key="item.key" class="derived-row">
        <view class="derived-title">
          <text>{{ item.label }}</text>
          <text>当量 {{ equivalentText(item.key) }}</text>
        </view>
        <view v-if="item.concentration" class="concentration-row compact">
          <text>使用浓度</text>
          <view class="concentration-input"><input v-model="formData[item.key + 'Molar']" type="digit" placeholder="可手动输入"
            :focus="focusedInput === item.key + 'Molar'" :confirm-type="processConfirmType(item.key + 'Molar')"
            :confirm-hold="processConfirmType(item.key + 'Molar') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput(item.key + 'Molar')" @confirm="focusNextProcessInput(item.key + 'Molar')" /><text>mol/L</text></view>
        </view>
        <view class="concentration-row compact dilution-row">
          <text>样品稀释</text>
          <view class="concentration-input dilution-input"><input v-model="formData[item.key + 'DilutionFactor']" type="digit" placeholder="1"
            :focus="focusedInput === item.key + 'DilutionFactor'" :confirm-type="processConfirmType(item.key + 'DilutionFactor')"
            :confirm-hold="processConfirmType(item.key + 'DilutionFactor') === 'next'" cursor-spacing="120"
            @focus="setFocusedInput(item.key + 'DilutionFactor')"
            @confirm="focusNextProcessInput(item.key + 'DilutionFactor')"
            @blur="normalizeDilutionField(item.key)" /><text>倍</text></view>
        </view>
        <view class="derived-values">
          <text>V 平均 {{ display(metrics(item.key).vAverage) }}</text>
          <text>摩尔含量 {{ display(metrics(item.key).molar) }}</text>
          <text>{{ type === 'water' ? '含量' : 'mmol/kg' }} {{ display(type === 'water' ? metrics(item.key).content : metrics(item.key).massMolar) }}</text>
        </view>
      </view>
    </view>

    <view class="action-area">
      <button v-debounce class="primary-button" :loading="saving" :disabled="saving || switching" @click="save">保存</button>
      <button v-if="formData.id" class="cancel-button" @click="remove">
        <uni-icons type="trash" size="18" color="#F23F58" />
        <text>删除记录</text>
      </button>
    </view>
  </scroll-view>

  <uni-popup ref="calibrationPopup" type="bottom" background-color="#fff"
             @change="calibrationPopupOpen = $event.show">
    <view class="calibration-popup">
      <view class="popup-title">选择标定浓度</view>
      <scroll-view scroll-y class="calibration-list">
        <template v-if="!choosingCalibration">
          <view v-for="solution in requiredCalibrationSolutions" :key="solution.code"
                class="calibration-item" @click="chooseCalibrationHistory(solution)">
            <view class="calibration-name-row">
              <text>{{ solution.name }}</text>
              <text>{{ selectedCalibration(solution.code)?.calibrationDate || '暂无结果' }}</text>
            </view>
            <view class="calibration-values single-value">
              <text>标定浓度 {{ resultText(selectedCalibration(solution.code)?.averageResult) }} mol/L</text>
              <text>选择历史</text>
            </view>
          </view>
        </template>
        <template v-else>
          <view class="history-title">{{ choosingCalibration.name }}历史标定结果</view>
          <view v-if="!calibrationLoading && calibrationHistory.length === 0" class="popup-empty">暂无标定结果</view>
          <view v-for="result in calibrationHistory" :key="result.itemId" class="calibration-item"
                :class="{ selected: selectedCalibration(choosingCalibration.code)?.itemId === result.itemId }"
                @click="selectCalibrationResult(result)">
            <view class="calibration-name-row"><text>{{ result.calibrationDate }}</text><text>{{ result.operatorName || '-' }}</text></view>
            <view class="calibration-values single-value">
              <text>{{ resultText(result.averageResult) }} mol/L</text>
              <uni-icons v-if="selectedCalibration(choosingCalibration.code)?.itemId === result.itemId"
                         type="checkmarkempty" size="18" color="#F23F58" />
            </view>
          </view>
        </template>
        <uni-load-more v-if="calibrationLoading" status="loading" />
      </scroll-view>
      <view class="popup-actions calibration-actions">
        <button class="popup-button popup-button-secondary" @click="calibrationPopup.close()">取消</button>
        <button v-if="!choosingCalibration" v-debounce class="popup-button popup-button-primary"
                @click="applySelectedCalibrations">填入所选浓度</button>
        <button v-else class="popup-button popup-button-primary"
                @click="choosingCalibrationCode = ''">返回</button>
      </view>
    </view>
  </uni-popup>

  <uni-popup ref="headerConfigPopup" type="bottom" background-color="#fff"
             @change="headerConfigPopupOpen = $event.show">
    <view class="header-config-popup">
      <view class="popup-head">
        <text class="popup-title">成果表表头配置</text>
        <view class="popup-close" @click="headerConfigPopup.close()">
          <uni-icons type="closeempty" size="24" color="#6f7780" />
        </view>
      </view>
      <view v-if="headerConfigLoading" class="config-loading">
        <uni-load-more status="loading" />
      </view>
      <scroll-view v-else scroll-y class="header-config-form">
        <view v-for="field in headerConfigFields" :key="field.key" class="config-field">
          <text class="config-label">{{ field.label }}</text>
          <input v-model="headerConfigForm[field.key]" class="config-input" type="text"
                 :maxlength="field.maxlength" :placeholder="field.placeholder || ('请输入' + field.label)" />
        </view>
        <view class="config-field">
          <text class="config-label">执行标准</text>
          <picker mode="selector" :range="executionStandardOptions" range-key="label"
                  :value="executionStandardIndex" @change="onExecutionStandardChange">
            <view class="config-input config-select">
              <text>{{ executionStandardLabel }}</text>
              <uni-icons type="right" size="16" color="#9aa1a9" />
            </view>
          </picker>
        </view>
      </scroll-view>
      <view class="popup-actions">
        <button class="popup-button popup-button-secondary" @click="headerConfigPopup.close()">取消</button>
        <button v-debounce class="popup-button popup-button-primary" :loading="headerConfigSaving"
                :disabled="headerConfigLoading || headerConfigSaving"
                @click="saveHeaderConfig">保存</button>
      </view>
    </view>
  </uni-popup>
</template>

<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { onBackPress, onHide, onLoad, onUnload } from '@dcloudio/uni-app'
import store from '@/store'
import SampleQuickSwitcher from './components/SampleQuickSwitcher.vue'
import {
  getLatestSolutionCalibrationResults,
  listSolutionCalibrationResults
} from '@/api/soiltest/solutionCalibration'
import {
  getSoilSolubleSaltReportHeaderConfig, getWaterCorrosionReportHeaderConfig,
  saveSoilSolubleSaltReportHeaderConfig, saveWaterCorrosionReportHeaderConfig
} from '@/api/soiltest/reportHeaderConfig'
import {
  addWaterCorrosionProcess, deleteWaterCorrosionProcess, getWaterCorrosionProcessBySamplingId,
  listWaterCorrosionProcess, updateWaterCorrosionProcess
} from '@/api/soiltest/waterCorrosionProcess'
import {
  addSoilSolubleSaltProcess, deleteSoilSolubleSaltProcess, getSoilSolubleSaltProcessBySamplingId,
  listSoilSolubleSaltProcess, updateSoilSolubleSaltProcess
} from '@/api/soiltest/soilSolubleSaltProcess'
import {
  WATER_INPUT_ITEMS, WATER_DERIVED_ITEMS, SOIL_INPUT_ITEMS, SOIL_DERIVED_ITEMS,
  applyCalculatedFields, copyPreviousValues, defaultProcessValues, formatNumber,
  edtaEquivalentConcentration, nh4Absorbance, nh4Content, normalizeDilutionFactors, processMetrics,
  waterContent, waterContentValidationMessage
} from '@/utils/waterSoilProcess'
import { getProcessDataEditContext } from '@/utils/processDataContext'

const AUTO_SAVE_DELAY = 1200
const SWIPE_MIN_DISTANCE = 60
const SWIPE_DIRECTION_RATIO = 1.35

const type = ref('water')
const sample = ref({})
const sampleQueue = ref([])
const currentSampleIndex = ref(-1)
const formData = ref({})
const focusedInput = ref('')
const saving = ref(false)
const switching = ref(false)
const loadingProcess = ref(false)
const formReady = ref(false)
const autoSaveState = ref('idle')
const savedSnapshot = ref('')
const sampleSwitcher = ref(null)
const samplePickerOpen = ref(false)
const calibrationPopupOpen = ref(false)
const headerConfigPopupOpen = ref(false)
const scrollTopCommand = ref(0)
const currentScrollTop = ref(0)
const scrollIntoView = ref('')
const activeSection = ref('section-ph')
const touchStart = ref(null)
const calibrationPopup = ref(null)
const calibrationLoading = ref(false)
const calibrationSelections = ref({})
const calibrationHistory = ref([])
const choosingCalibrationCode = ref('')
const headerConfigPopup = ref(null)
const headerConfigLoading = ref(false)
const headerConfigSaving = ref(false)
const headerConfigForm = ref(emptyHeaderConfig())
const nh4EditSource = ref('absorbance')
let autoSaveTimer = null
let activeSavePromise = null
let allowBack = false
let leaving = false
const pageTitle = computed(() => type.value === 'water' ? '水腐蚀数据录入' : '土易溶盐数据录入')
const calibrationSolutions = [
  { code: 'HCL', name: 'HCl' },
  { code: 'NAOH', name: 'NaOH' },
  { code: 'EDTA_2NA', name: 'EDTA二钠' },
  { code: 'AGNO3', name: 'AgNO3' }
]
const requiredCalibrationSolutions = computed(() => type.value === 'water'
  ? calibrationSolutions
  : calibrationSolutions.filter(item => item.code !== 'NAOH'))
const choosingCalibration = computed(() => calibrationSolutions
  .find(item => item.code === choosingCalibrationCode.value) || null)
const inputItems = computed(() => type.value === 'water' ? WATER_INPUT_ITEMS : SOIL_INPUT_ITEMS)
const derivedItems = computed(() => type.value === 'water' ? WATER_DERIVED_ITEMS : SOIL_DERIVED_ITEMS)
const processInputKeys = computed(() => {
  const keys = ['phValue', 'phTemperature']
  if (type.value === 'salt') {
    keys.push('wetSoilBoxWeight', 'drySoilBoxWeight', 'boxWeight', 'waterContent')
  }
  inputItems.value.forEach(item => {
    keys.push(
      item.key + 'InitA', item.key + 'FinalA',
      item.key + 'InitB', item.key + 'FinalB'
    )
    if (item.blank) keys.push(item.key + 'BlankInit', item.key + 'BlankFinal')
    keys.push(item.key + 'Molar', item.key + 'DilutionFactor')
  })
  if (type.value === 'water') {
    keys.push('nh4Absorbance', 'nh4Content', 'nh4BlankFinal', 'nh4DilutionFactor')
  }
  derivedItems.value.forEach(item => {
    if (item.concentration) keys.push(item.key + 'Molar')
    keys.push(item.key + 'DilutionFactor')
  })
  return keys
})
const headerConfigFields = computed(() => {
  const fields = [
    { key: 'entrustingOrganization', label: '委托单位', maxlength: 255 },
    { key: 'projectName', label: '工程名称', maxlength: 500 },
    { key: 'submitDate', label: '送样日期', maxlength: 20, placeholder: '例如：2026.07.30' },
    { key: 'testDate', label: '试验日期', maxlength: 20, placeholder: '例如：2026.07.30' },
    { key: 'testNumber', label: '试验编号', maxlength: 255 }
  ]
  if (type.value === 'water') fields.push({ key: 'sampleSource', label: '水样来源', maxlength: 255 })
  fields.push(
    { key: 'sampleNumber', label: '试样编号', maxlength: 255 },
    { key: 'boreholeCode', label: '钻孔编号', maxlength: 255 },
    {
      key: 'sampleDepth',
      label: type.value === 'water' ? '水样深度' : '土样深度',
      maxlength: 100,
      placeholder: '例如：21.60-21.80m'
    }
  )
  return fields
})
const executionStandardOptions = computed(() => type.value === 'water'
  ? [
      { value: 'NB_T_35052_2015', label: 'NB/T 35052-2015' },
      { value: 'TB_10104_2003', label: 'TB 10104-2003' }
    ]
  : [
      { value: 'GB_T_50123_2019', label: 'GB/T 50123-2019' },
      { value: 'JTG_3430_2020', label: 'JTG 3430-2020' },
      { value: 'TB_10102_2010', label: 'TB 10102-2010' }
    ])
const executionStandardIndex = computed(() => {
  const index = executionStandardOptions.value.findIndex(
    item => item.value === headerConfigForm.value.executionStandard
  )
  return index < 0 ? 0 : index
})
const executionStandardLabel = computed(() =>
  executionStandardOptions.value[executionStandardIndex.value]?.label || '')
const calculatedWaterContentValue = computed(() => waterContent(formData.value))
const waterContentError = computed(() => {
  return type.value === 'salt' ? waterContentValidationMessage(formData.value) : ''
})

function setFocusedInput(key) {
  focusedInput.value = key
  activeSection.value = sectionForInput(key)
}

function processConfirmType(key) {
  const keys = processInputKeys.value
  return keys[keys.length - 1] === key ? 'done' : 'next'
}

function focusNextProcessInput(key) {
  const keys = processInputKeys.value
  const index = keys.indexOf(key)
  const nextKey = index >= 0 ? keys[index + 1] : null
  focusedInput.value = ''
  if (!nextKey) {
    uni.hideKeyboard()
    return
  }
  setTimeout(() => { focusedInput.value = nextKey }, 30)
}

watch(formData, () => {
  if (!formReady.value || loadingProcess.value) return
  if (!isFormDirty()) {
    clearAutoSaveTimer()
    autoSaveState.value = formData.value.id ? 'saved' : 'idle'
    return
  }
  autoSaveState.value = 'pending'
  scheduleAutoSave()
}, { deep: true })

onLoad(async options => {
  type.value = options.type === 'salt' ? 'salt' : 'water'
  let routeSample = {}
  try { routeSample = JSON.parse(decodeURIComponent(options.sample || '{}')) } catch (error) { routeSample = {} }
  routeSample = normalizeSample(routeSample)

  const context = getProcessDataEditContext()
  if (context && String(context.projectId || '') === String(store.getters.projectId || '') && context.type === type.value) {
    sampleQueue.value = (context.samples || []).map(normalizeSample).filter(item => item.id)
  }
  currentSampleIndex.value = sampleQueue.value.findIndex(item => item.id === routeSample.id)
  if (currentSampleIndex.value < 0) {
    sampleQueue.value = routeSample.id ? [routeSample] : []
    currentSampleIndex.value = routeSample.id ? 0 : -1
  }
  sample.value = sampleQueue.value[currentSampleIndex.value] || routeSample
  await loadProcess()
})

onHide(() => {
  if (!leaving && isFormDirty()) {
    persistProcess({ silent: true, flushLatest: true, validationToast: false })
  }
})

onUnload(() => {
  clearAutoSaveTimer()
})

onBackPress(() => {
  if (samplePickerOpen.value) {
    sampleSwitcher.value?.closePicker()
    return true
  }
  if (calibrationPopupOpen.value) {
    calibrationPopup.value?.close()
    return true
  }
  if (headerConfigPopupOpen.value) {
    headerConfigPopup.value?.close()
    return true
  }
  if (allowBack) return false
  handleBack()
  return true
})

async function loadProcess() {
  if (!sample.value.id) return
  clearAutoSaveTimer()
  loadingProcess.value = true
  formReady.value = false
  try {
    const getter = type.value === 'water'
      ? getWaterCorrosionProcessBySamplingId
      : getSoilSolubleSaltProcessBySamplingId
    const res = await getter(sample.value.id)
    if (res.data) {
      formData.value = normalizeDilutionFactors(type.value, { ...defaultProcessValues(type.value), ...res.data })
    } else {
      const projectId = store.getters.projectId
      const list = type.value === 'water' ? listWaterCorrosionProcess : listSoilSolubleSaltProcess
      let previous = null
      try {
        const previousRes = await list({ projectId, pageNum: 1, pageSize: 1 })
        previous = previousRes.rows?.[0] || null
      } catch (error) {
        previous = null
      }
      formData.value = normalizeDilutionFactors(type.value, {
        ...defaultProcessValues(type.value),
        ...copyPreviousValues(type.value, previous),
        projectId,
        sampleId: sample.value.id,
        sampleNo: sample.value.sampingCode,
        entrustId: sample.value.entrustId || null
      })
    }
    if (type.value === 'salt') normalizeMoistureDisplay(formData.value)
    await nextTick()
    savedSnapshot.value = serializeForm(formData.value)
    autoSaveState.value = formData.value.id ? 'saved' : 'idle'
    formReady.value = true
  } finally {
    loadingProcess.value = false
  }
}

function metrics(key) {
  return processMetrics(type.value, formData.value, key)
}

function syncBasic() {
  if (type.value !== 'salt') return
  const value = calculatedWaterContentValue.value
  formData.value.waterContent = value === null ? null : Number(value).toFixed(1)
}

function normalizeDilutionField(key) {
  const value = Number(formData.value[key + 'DilutionFactor'])
  formData.value[key + 'DilutionFactor'] = Number.isFinite(value) && value > 0 ? value : 1
}

function formatMoistureField(key, digits, recalculate = false) {
  const value = formData.value[key]
  if (value !== null && value !== undefined && value !== '') {
    const number = Number(value)
    if (Number.isFinite(number)) formData.value[key] = number.toFixed(digits)
  }
  if (recalculate) syncBasic()
}

function normalizeMoistureDisplay(target) {
  if (!target) return
  ;[
    ['wetSoilBoxWeight', 2],
    ['drySoilBoxWeight', 2],
    ['boxWeight', 2],
    ['waterContent', 1]
  ].forEach(([key, digits]) => {
    const value = target[key]
    if (value === null || value === undefined || value === '') return
    const number = Number(value)
    if (Number.isFinite(number)) target[key] = number.toFixed(digits)
  })
}

function syncNh4FromAbsorbance() {
  nh4EditSource.value = 'absorbance'
  formData.value.nh4Content = nh4Content(formData.value)
}

function syncNh4FromContent() {
  nh4EditSource.value = 'content'
  formData.value.nh4Absorbance = nh4Absorbance(formData.value)
}

function syncNh4Blank() {
  if (nh4EditSource.value === 'content') syncNh4FromContent()
  else syncNh4FromAbsorbance()
}

async function openCalibration() {
  calibrationPopup.value.open()
  choosingCalibrationCode.value = ''
  calibrationHistory.value = []
  calibrationLoading.value = true
  try {
    const res = await getLatestSolutionCalibrationResults()
    const selections = {}
    ;(res.data || []).forEach(item => { selections[item.solutionCode] = item })
    calibrationSelections.value = selections
  } finally {
    calibrationLoading.value = false
  }
}

async function openHeaderConfig() {
  if (!sample.value.id) {
    uni.showToast({ title: '未获取到取样信息', icon: 'none' })
    return
  }
  if (!formData.value.id) {
    uni.showToast({ title: '请录入数据保存后设置', icon: 'none' })
    return
  }
  headerConfigPopup.value.open()
  headerConfigLoading.value = true
  try {
    const getter = type.value === 'water'
      ? getWaterCorrosionReportHeaderConfig
      : getSoilSolubleSaltReportHeaderConfig
    const res = await getter(sample.value.id)
    headerConfigForm.value = {
      ...emptyHeaderConfig(),
      ...(res.data || {}),
      projectId: res.data?.projectId || store.getters.projectId || '',
      sampleId: res.data?.sampleId || sample.value.id,
      executionStandard: res.data?.executionStandard || defaultExecutionStandard()
    }
  } catch (error) {
    headerConfigPopup.value.close()
  } finally {
    headerConfigLoading.value = false
  }
}

async function openResultPreview() {
  if (!sample.value.id) {
    uni.showToast({ title: '未获取到取样信息', icon: 'none' })
    return
  }
  if (!formData.value.id && !isFormDirty()) {
    uni.showToast({ title: '请先录入过程数据', icon: 'none' })
    return
  }
  const saved = await persistProcess({ silent: false, flushLatest: true, validationToast: true })
  if (!saved) return
  uni.navigateTo({
    url: `/pages/soiltest/processData/resultPreview?type=${type.value}&sampleId=${encodeURIComponent(sample.value.id)}`
  })
}

async function openTemporaryConvert() {
  if (!sample.value.temporary || !sample.value.id) return
  const saved = await persistProcess({ silent: true, flushLatest: true, validationToast: true })
  if (!saved) return
  uni.navigateTo({
    url: `/pages/borehole/sampling/samplingAdd/index?temporaryId=${encodeURIComponent(sample.value.id)}`
  })
}

async function saveHeaderConfig() {
  if (!sample.value.id) {
    uni.showToast({ title: '未获取到取样信息', icon: 'none' })
    return
  }
  headerConfigSaving.value = true
  try {
    const saver = type.value === 'water'
      ? saveWaterCorrosionReportHeaderConfig
      : saveSoilSolubleSaltReportHeaderConfig
    await saver({
      ...headerConfigForm.value,
      projectId: headerConfigForm.value.projectId || store.getters.projectId,
      sampleId: sample.value.id
    })
    uni.showToast({ title: '保存成功', icon: 'success' })
    headerConfigPopup.value.close()
  } finally {
    headerConfigSaving.value = false
  }
}

function onExecutionStandardChange(event) {
  const option = executionStandardOptions.value[Number(event.detail.value)]
  headerConfigForm.value.executionStandard = option?.value || defaultExecutionStandard()
}

function selectedCalibration(code) {
  return calibrationSelections.value[code] || null
}

async function chooseCalibrationHistory(solution) {
  choosingCalibrationCode.value = solution.code
  calibrationLoading.value = true
  try {
    const res = await listSolutionCalibrationResults({ solutionCode: solution.code })
    calibrationHistory.value = res.data || []
  } finally {
    calibrationLoading.value = false
  }
}

function selectCalibrationResult(result) {
  calibrationSelections.value = {
    ...calibrationSelections.value,
    [choosingCalibrationCode.value]: { ...result }
  }
}

function applySelectedCalibrations() {
  const hcl = validResult(selectedCalibration('HCL')?.averageResult)
  const edta = edtaEquivalentConcentration(selectedCalibration('EDTA_2NA')?.averageResult)
  const agno3 = validResult(selectedCalibration('AGNO3')?.averageResult)
  const naoh = validResult(selectedCalibration('NAOH')?.averageResult)
  if (!hcl || !edta || !agno3 || (type.value === 'water' && !naoh)) {
    uni.showToast({ title: '该标定记录结果不完整', icon: 'none' })
    return
  }
  Object.assign(formData.value, {
    hco3PhenolMolar: hcl,
    hco3MethylMolar: hcl,
    clMolar: agno3,
    totalAlkaliMolar: edta,
    caMolar: edta,
    so4Molar: edta,
    co3Molar: hcl
  })
  if (type.value === 'water') {
    Object.assign(formData.value, {
      co2FreeMolar: naoh,
      co2CorrMolar: hcl,
      ohMolar: hcl
    })
  }
  calibrationPopup.value.close()
  uni.showToast({ title: '已填入标定浓度', icon: 'success' })
}

async function save() {
  const saved = await persistProcess({ force: true, flushLatest: true, validationToast: true })
  if (saved) {
    uni.showToast({ title: '保存成功', icon: 'success' })
  }
}

function scheduleAutoSave() {
  clearAutoSaveTimer()
  autoSaveTimer = setTimeout(() => {
    autoSaveTimer = null
    persistProcess({ silent: true, validationToast: false })
  }, AUTO_SAVE_DELAY)
}

function clearAutoSaveTimer() {
  if (autoSaveTimer) clearTimeout(autoSaveTimer)
  autoSaveTimer = null
}

async function persistProcess(options = {}) {
  clearAutoSaveTimer()
  if (!formReady.value || !sample.value.id) return true

  while (activeSavePromise) await activeSavePromise
  if (!options.force && !isFormDirty()) {
    autoSaveState.value = formData.value.id ? 'saved' : 'idle'
    return true
  }
  if (!validateMoisture(options.validationToast !== false)) {
    autoSaveState.value = 'pending'
    return false
  }

  const saveTask = performProcessSave(options)
  activeSavePromise = saveTask
  let saved = false
  try {
    saved = await saveTask
  } finally {
    if (activeSavePromise === saveTask) activeSavePromise = null
  }

  if (saved && isFormDirty()) {
    if (options.flushLatest) return persistProcess({ ...options, force: false })
    autoSaveState.value = 'pending'
    scheduleAutoSave()
  }
  return saved
}

async function performProcessSave(options) {
  normalizeDilutionFactors(type.value, formData.value)
  const sourceSnapshot = serializeForm(formData.value)
  const currentSampleId = sample.value.id
  const payload = applyCalculatedFields(type.value, { ...formData.value })
  payload.projectId = store.getters.projectId
  payload.sampleId = currentSampleId
  payload.sampleNo = sample.value.sampingCode
  payload.entrustId = sample.value.entrustId || payload.entrustId || null
  saving.value = true
  autoSaveState.value = 'saving'
  try {
    const api = processApi()
    let savedRecord = null
    if (payload.id) {
      await api.update(payload)
    } else {
      const existing = await api.get(currentSampleId)
      if (existing.data?.id) {
        payload.id = existing.data.id
        await api.update(payload)
        savedRecord = existing.data
      } else {
        await api.add(payload)
        const created = await api.get(currentSampleId)
        savedRecord = created.data || null
      }
    }

    const recordId = payload.id || savedRecord?.id || ''
    const savedForm = JSON.parse(sourceSnapshot)
    if (recordId) savedForm.id = recordId
    if (sample.value.id === currentSampleId) {
      if (recordId) formData.value.id = recordId
      savedSnapshot.value = serializeForm(savedForm)
      const queueItem = sampleQueue.value[currentSampleIndex.value]
      if (queueItem) {
        queueItem.process = {
          ...(queueItem.process || {}),
          ...(savedRecord || {}),
          id: recordId,
          sampleId: currentSampleId
        }
      }
      autoSaveState.value = isFormDirty() ? 'pending' : 'saved'
    }
    return true
  } catch (error) {
    autoSaveState.value = 'error'
    if (!options.silent) uni.showToast({ title: '保存失败', icon: 'none' })
    return false
  } finally {
    saving.value = false
  }
}

function processApi() {
  return type.value === 'water'
    ? {
      get: getWaterCorrosionProcessBySamplingId,
      add: addWaterCorrosionProcess,
      update: updateWaterCorrosionProcess
    }
    : {
      get: getSoilSolubleSaltProcessBySamplingId,
      add: addSoilSolubleSaltProcess,
      update: updateSoilSolubleSaltProcess
    }
}

function validateMoisture(showToast = true) {
  if (type.value !== 'salt') return true
  const values = [formData.value.wetSoilBoxWeight, formData.value.drySoilBoxWeight, formData.value.boxWeight]
  const filled = values.filter(value => value !== null && value !== undefined && value !== '').length
  if (filled > 0 && filled < 3) {
    if (showToast) uni.showToast({ title: '请完整填写3项含水率称量数据', icon: 'none' })
    return false
  }
  if (filled === 3 && calculatedWaterContentValue.value === null) {
    if (showToast) uni.showToast({ title: waterContentError.value || '请检查含水率称量数据', icon: 'none' })
    return false
  }
  return true
}

async function requestSampleSwitch(targetIndex) {
  if (switching.value) return
  if (targetIndex < 0 || targetIndex >= sampleQueue.value.length) {
    uni.showToast({
      title: targetIndex < 0 ? '已经是第一个取样' : '已经是最后一个取样',
      icon: 'none'
    })
    return
  }
  if (targetIndex === currentSampleIndex.value) {
    sampleSwitcher.value?.closePicker()
    return
  }

  const savedScrollTop = currentScrollTop.value
  const savedFocus = focusedInput.value
  const savedSection = activeSection.value
  const previousIndex = currentSampleIndex.value
  const previousSample = sample.value
  switching.value = true
  const saved = await persistProcess({ silent: true, flushLatest: true, validationToast: true })
  if (!saved) {
    switching.value = false
    if (autoSaveState.value === 'error') {
      uni.showToast({ title: '当前数据未保存，无法切换', icon: 'none' })
    }
    return
  }

  const previousForm = JSON.parse(serializeForm(formData.value))
  const previousSnapshot = savedSnapshot.value
  const previousSaveState = autoSaveState.value
  sampleSwitcher.value?.closePicker()
  samplePickerOpen.value = false
  focusedInput.value = ''
  currentSampleIndex.value = targetIndex
  sample.value = sampleQueue.value[targetIndex]
  try {
    await loadProcess()
    await restoreEditingPosition(savedFocus, savedSection, savedScrollTop)
  } catch (error) {
    currentSampleIndex.value = previousIndex
    sample.value = previousSample
    formData.value = previousForm
    savedSnapshot.value = previousSnapshot
    autoSaveState.value = previousSaveState
    formReady.value = true
    await restoreEditingPosition(savedFocus, savedSection, savedScrollTop)
    uni.showToast({ title: '取样数据加载失败', icon: 'none' })
  } finally {
    switching.value = false
  }
}

async function restoreEditingPosition(focusKey, sectionId, top) {
  scrollIntoView.value = ''
  scrollTopCommand.value = top
  await nextTick()
  if (focusKey && sectionId) {
    scrollIntoView.value = sectionId
    await nextTick()
    focusedInput.value = focusKey
  }
}

function handleScroll(event) {
  currentScrollTop.value = Number(event.detail?.scrollTop || 0)
}

function handleTouchStart(event) {
  if (switching.value || samplePickerOpen.value) return
  const point = event.touches?.[0]
  if (!point) return
  touchStart.value = { x: point.clientX, y: point.clientY }
}

function handleTouchEnd(event) {
  const start = touchStart.value
  touchStart.value = null
  if (!start || switching.value || samplePickerOpen.value) return
  const point = event.changedTouches?.[0]
  if (!point) return
  const offsetX = point.clientX - start.x
  const offsetY = point.clientY - start.y
  if (Math.abs(offsetX) < SWIPE_MIN_DISTANCE) return
  if (Math.abs(offsetX) < Math.abs(offsetY) * SWIPE_DIRECTION_RATIO) return
  requestSampleSwitch(currentSampleIndex.value + (offsetX < 0 ? 1 : -1))
}

async function handleBack() {
  if (leaving) return
  leaving = true
  const saved = await persistProcess({ silent: true, flushLatest: true, validationToast: true })
  if (!saved) {
    leaving = false
    if (autoSaveState.value === 'error') {
      uni.showToast({ title: '当前数据未保存，无法退出', icon: 'none' })
    }
    return
  }
  clearAutoSaveTimer()
  allowBack = true
  uni.navigateBack({ delta: 1 })
}

function sectionForInput(key) {
  if (key === 'phValue' || key === 'phTemperature') return 'section-ph'
  if (['wetSoilBoxWeight', 'drySoilBoxWeight', 'boxWeight', 'waterContent'].includes(key)) return 'section-moisture'
  if (key.startsWith('nh4')) return 'section-nh4'
  const inputItem = inputItems.value.find(item => key.startsWith(item.key))
  return inputItem ? `section-${inputItem.key}` : 'section-derived'
}

function serializeForm(value) {
  return JSON.stringify(value || {})
}

function isFormDirty() {
  return formReady.value && serializeForm(formData.value) !== savedSnapshot.value
}

function normalizeSample(item) {
  const value = item?.sampingId || item?.id
  const id = value === null || value === undefined ? '' : String(value)
  return { ...(item || {}), id }
}

function remove() {
  uni.showModal({
    title: '删除记录', content: '确认删除当前过程数据？',
    success: async result => {
      if (!result.confirm) return
      if (type.value === 'water') await deleteWaterCorrosionProcess(formData.value.id)
      else await deleteSoilSolubleSaltProcess(formData.value.id)
      clearAutoSaveTimer()
      formReady.value = false
      leaving = true
      allowBack = true
      uni.showToast({ title: '删除成功', icon: 'none' })
      setTimeout(() => uni.navigateBack(), 400)
    }
  })
}

function equivalentText(key) {
  return formData.value[key + 'Equiv'] || '-'
}

function validResult(value) {
  const result = Number(value)
  return Number.isFinite(result) && result > 0 ? result : null
}

function resultText(value) {
  return validResult(value) || '-'
}

function display(value) {
  return formatNumber(value)
}

function hasValue(value) {
  return value !== null && value !== undefined && value !== ''
}

function emptyHeaderConfig() {
  return {
    id: '', projectId: '', sampleId: '', entrustingOrganization: '', projectName: '',
    submitDate: '', testDate: '', testNumber: '', sampleSource: '', sampleNumber: '',
    boreholeCode: '', sampleDepth: '', executionStandard: defaultExecutionStandard()
  }
}

function defaultExecutionStandard() {
  return type.value === 'water' ? 'NB_T_35052_2015' : 'GB_T_50123_2019'
}
</script>

<style scoped>
.process-scroll { height: calc(100vh - 44px - 132rpx); background: #f7f7f7; }
.switcher-shell { box-sizing: border-box; height: 132rpx; padding-top: 20rpx; background: #f7f7f7; }
.page-tools { margin: 14rpx 15rpx 0; background: #fff; border-radius: 8px; display: grid; grid-template-columns: 1fr 1fr; overflow: hidden; }
.page-tools.has-temporary { grid-template-columns: 1fr 1fr 1fr; }
.page-tool { width: 100%; height: 76rpx; margin: 0; padding: 0 20rpx; border-radius: 0; background: #fff; color: #3c4650; font-size: 25rpx; line-height: 76rpx; display: flex; align-items: center; justify-content: center; gap: 10rpx; }
.page-tool + .page-tool { border-left: 1px solid #edf0f2; }
.page-tool::after { border: 0; }
.section-card { box-sizing: border-box; padding: 24rpx; }
.section-title { color: #29323d; font-size: 29rpx; font-weight: 600; }
.section-head { display: flex; align-items: center; justify-content: space-between; gap: 16rpx; }
.equivalent { color: #8a929b; font-size: 21rpx; white-space: nowrap; }
.input-grid { margin-top: 20rpx; display: grid; grid-template-columns: 210rpx minmax(0, 1fr); align-items: center; gap: 16rpx 20rpx; }
.input-grid label { color: #69727c; font-size: 24rpx; }
.number-input, .reading-item input, .concentration-input input { box-sizing: border-box; width: 100%; height: 68rpx; padding: 0 18rpx; border: 1px solid #e3e6e9; border-radius: 4px; background: #fff; color: #303942; font-size: 25rpx; }
.readonly-value { box-sizing: border-box; min-height: 68rpx; padding: 16rpx 18rpx; border: 1px solid #edf0f2; border-radius: 4px; color: #53606c; background: #f5f7f8; font-size: 25rpx; }
.moisture-error { display: block; margin-top: 14rpx; color: #F23F58; font-size: 22rpx; }
.reading-grid { margin-top: 20rpx; display: grid; grid-template-columns: 1fr 1fr; gap: 18rpx; }
.reading-item { min-width: 0; }
.reading-item text { display: block; margin-bottom: 8rpx; color: #737c86; font-size: 22rpx; }
.blank-row { margin-top: 18rpx; padding-top: 18rpx; border-top: 1px dashed #e1e4e7; display: grid; grid-template-columns: 1fr 1fr; gap: 18rpx; }
.concentration-row { margin-top: 20rpx; display: flex; align-items: center; justify-content: space-between; gap: 18rpx; color: #5e6872; font-size: 23rpx; }
.concentration-input { width: 410rpx; display: flex; align-items: center; gap: 10rpx; }
.concentration-input input { flex: 1; min-width: 0; }
.concentration-input text { color: #939aa2; font-size: 21rpx; white-space: nowrap; }
.dilution-row { margin-top: 14rpx; }
.dilution-input { width: 250rpx; }
.result-strip { margin-top: 20rpx; padding: 18rpx; background: #f6f8f9; border-radius: 5px; display: grid; grid-template-columns: 1fr 1fr; gap: 16rpx; }
.result-strip view { display: flex; align-items: center; justify-content: space-between; gap: 10rpx; }
.result-strip text, .result-line text { color: #7c858f; font-size: 21rpx; }
.result-strip strong, .result-line strong { color: #37424d; font-size: 23rpx; font-weight: 600; }
.result-line { margin-top: 16rpx; display: flex; align-items: center; justify-content: space-between; }
.derived-row { padding: 20rpx 0; border-bottom: 1px solid #edf0f2; }
.derived-row:last-child { border-bottom: 0; padding-bottom: 0; }
.derived-title { display: flex; align-items: center; justify-content: space-between; color: #3f4953; font-size: 25rpx; }
.derived-title text:last-child { color: #939aa2; font-size: 21rpx; }
.compact { margin-top: 14rpx; }
.derived-values { margin-top: 14rpx; display: flex; flex-wrap: wrap; gap: 12rpx 20rpx; color: #707a84; font-size: 22rpx; }
.action-area { padding: 18rpx 0 calc(34rpx + env(safe-area-inset-bottom)); }
.calibration-popup { padding: 28rpx 24rpx calc(24rpx + env(safe-area-inset-bottom)); }
.popup-title { color: #27313b; font-size: 30rpx; font-weight: 600; }
.popup-head { min-height: 58rpx; display: flex; align-items: center; justify-content: space-between; }
.popup-close { width: 58rpx; height: 58rpx; display: flex; align-items: center; justify-content: center; }
.calibration-list { height: 620rpx; margin-top: 20rpx; }
.calibration-item { padding: 22rpx 0; border-bottom: 1px solid #edf0f2; }
.calibration-item.selected { background: #fff5f6; }
.calibration-name-row { display: flex; justify-content: space-between; gap: 16rpx; color: #303a44; font-size: 26rpx; }
.calibration-name-row text:last-child { color: #8b939c; font-size: 22rpx; }
.calibration-values { margin-top: 12rpx; display: grid; grid-template-columns: 1fr 1fr; gap: 8rpx; color: #727b85; font-size: 22rpx; }
.calibration-values.single-value { align-items: center; }
.calibration-values.single-value > :last-child { text-align: right; color: #F23F58; }
.history-title { padding: 10rpx 0 18rpx; color: #4e5965; font-size: 25rpx; font-weight: 600; }
.popup-empty { padding: 100rpx 0; text-align: center; color: #999; font-size: 25rpx; }
.header-config-popup { box-sizing: border-box; padding: 28rpx 24rpx calc(24rpx + env(safe-area-inset-bottom)); }
.header-config-form { height: 65vh; max-height: 880rpx; margin-top: 12rpx; }
.config-loading { height: 360rpx; display: flex; align-items: center; justify-content: center; }
.config-field { margin-top: 20rpx; }
.config-label { display: block; margin-bottom: 9rpx; color: #626c76; font-size: 23rpx; }
.config-input { box-sizing: border-box; width: 100%; height: 72rpx; padding: 0 20rpx; border: 1px solid #e0e4e8; border-radius: 4px; background: #fff; color: #303942; font-size: 25rpx; }
.config-select { display: flex; align-items: center; justify-content: space-between; }
.popup-actions { margin-top: 24rpx; display: grid; grid-template-columns: 1fr 1fr; gap: 20rpx; }
.calibration-actions { padding-top: 20rpx; border-top: 1px solid #edf0f2; }
.popup-button { height: 76rpx; line-height: 76rpx; margin: 0; border-radius: 4px; font-size: 26rpx; }
.popup-button::after { border: 0; }
.popup-button-secondary { color: #59636d; background: #f1f3f5; }
.popup-button-primary { color: #fff; background: #F23F58; }
</style>
