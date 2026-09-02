<template>
  <el-dialog v-model="visible" :title="dialogTitle" width="760px" append-to-body destroy-on-close>
    <template v-if="mode === 'manage'">
      <div class="manager-toolbar">
        <el-radio-group v-model="statusFilter" size="small" @change="loadRows">
          <el-radio-button label="PENDING">待转正式</el-radio-button>
          <el-radio-button label="VOIDED">已作废</el-radio-button>
        </el-radio-group>
        <el-button v-if="props.allowCreate" type="primary" :icon="Plus" @click="openCreate">新增临时取样</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border max-height="480">
        <el-table-column prop="temporaryCode" label="临时编号" min-width="145" />
        <el-table-column prop="samplingType" label="类型" width="80" />
        <el-table-column label="钻孔" min-width="120">
          <template #default="{ row }">{{ row.boreholeCode || row.boreholeHint || '未明确' }}</template>
        </el-table-column>
        <el-table-column label="过程数据" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="row.hasProcessData ? 'success' : 'info'">{{ row.hasProcessData ? '已录入' : '未录入' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="265" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="success" @click="openConvert(row)">转正式</el-button>
              <el-button link type="danger" :disabled="row.hasProcessData" @click="handleVoid(row)">作废</el-button>
            </template>
            <el-button v-else link type="success" @click="handleRestore(row)">恢复</el-button>
            <el-button link type="danger" :disabled="row.hasProcessData" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && rows.length === 0" description="暂无待转正式临时取样" />
    </template>

    <el-form v-else ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-alert v-if="mode === 'convert'" title="转正式后沿用当前样品关联，已录入的过程数据不会丢失，也不会自动加入委托。" type="info" :closable="false" show-icon class="form-alert" />
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="临时编号" prop="temporaryCode">
            <el-input v-model="form.temporaryCode" :disabled="mode === 'convert'" placeholder="留空由系统生成" maxlength="60" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="取样类型" prop="samplingType">
            <el-radio-group v-model="form.samplingType" :disabled="mode === 'convert' && loading" @change="handleFormalKeyChange">
              <el-radio-button label="水样" />
              <el-radio-button label="土样" />
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="18">
        <el-col :span="12">
          <el-form-item label="所属钻孔" :prop="mode === 'convert' ? 'boreholeId' : ''">
            <el-select v-model="form.boreholeId" clearable filterable placeholder="可稍后补充" style="width:100%" @change="handleFormalKeyChange">
              <el-option v-for="item in boreholes" :key="item.id" :label="item.boreholeCode" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="孔号备注">
            <el-input v-model="form.boreholeHint" placeholder="孔号未明确时可手动填写" maxlength="100" />
          </el-form-item>
        </el-col>
      </el-row>

      <template v-if="mode === 'convert'">
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item label="正式取样编号" prop="samplingCode">
              <el-input v-model="form.samplingCode" maxlength="60">
                <template #append><el-button :icon="RefreshRight" @click="generateFormalCode" /></template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="取样日期" prop="samplingTime">
              <el-date-picker
                v-model="form.samplingTime"
                type="datetime"
                value-format="YYYY-MM-DD HH:mm:ss"
                placeholder="请选择实际取样日期"
                style="width:100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item :label="form.samplingType === '水样' ? '取水类型' : '取土类型'">
              <el-select v-if="form.samplingType === '水样'" v-model="form.waterSampleType" filterable allow-create clearable style="width:100%">
                <el-option v-for="item in water_sample_type" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
              <el-select v-else v-model="form.soilSampleType" filterable allow-create clearable style="width:100%">
                <el-option v-for="item in soil_sample_type" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="取样顶深" prop="topDepth"><el-input-number v-model="form.topDepth" :controls="false" :precision="2" :min="0" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="取样底深" prop="bottomDepth"><el-input-number v-model="form.bottomDepth" :controls="false" :precision="2" :min="0" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="地层名称">
          <el-input v-model="form.stratumName">
            <template #append><el-button :icon="Refresh" @click="handleMatchStratum">匹配地层</el-button></template>
          </el-input>
        </el-form-item>
        <el-form-item label="样品描述"><el-input v-model="form.description" type="textarea" :rows="2" maxlength="500" /></el-form-item>
        <el-form-item label="样品二维码"><el-input v-model="form.sampleRqCode" maxlength="60" /></el-form-item>
      </template>
    </el-form>

    <template #footer>
      <el-button v-if="mode !== 'manage'" @click="openManage">返回列表</el-button>
      <el-button @click="visible=false">关闭</el-button>
      <el-button v-if="mode !== 'manage'" type="primary" :loading="saving" @click="submit">{{ mode === 'convert' ? '确认转正式' : '保存' }}</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, getCurrentInstance, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, RefreshRight } from '@element-plus/icons-vue'
import { getBoreHoleListQuery } from '@/api/project/drillingdata'
import { getNextSamplingCode, matchStratum } from '@/api/project/drillingdata/sampling'
import {
  addTemporarySampling, convertTemporarySampling, deleteTemporarySampling, getTemporarySampling,
  listTemporarySampling, restoreTemporarySampling, updateTemporarySampling, voidTemporarySampling
} from '@/api/project/soiltest/temporarySampling'

const props = defineProps({
  projectId: { type: String, required: true },
  businessType: { type: String, default: '' },
  defaultSamplingType: { type: String, default: '水样' },
  allowCreate: { type: Boolean, default: true }
})
const emit = defineEmits(['changed', 'created'])
const { proxy } = getCurrentInstance()
const { soil_sample_type, water_sample_type } = proxy.useDict('soil_sample_type', 'water_sample_type')

const visible = ref(false)
const mode = ref('manage')
const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const statusFilter = ref('PENDING')
const boreholes = ref([])
const formRef = ref(null)
const form = reactive(emptyForm())
const dialogTitle = computed(() => ({ manage: '待转正式临时取样', create: '新增临时取样', edit: '编辑临时取样', convert: '补全并转正式' }[mode.value]))
const rules = {
  temporaryCode: [{ required: false, trigger: 'blur' }],
  samplingType: [{ required: true, message: '请选择取样类型', trigger: 'change' }],
  boreholeId: [{ required: true, message: '请选择所属钻孔', trigger: 'change' }],
  samplingCode: [{ required: true, message: '请输入正式取样编号', trigger: 'blur' }],
  samplingTime: [{ required: true, message: '请选择取样日期', trigger: 'change' }],
  topDepth: [{ required: true, message: '请输入取样顶深', trigger: 'blur' }],
  bottomDepth: [{ required: true, message: '请输入取样底深', trigger: 'blur' }]
}

function emptyForm() {
  return { id: '', projectId: props.projectId, sourceBusinessType: props.businessType, temporaryCode: '', samplingType: props.defaultSamplingType, boreholeId: '', boreholeHint: '', samplingCode: '', topDepth: null, bottomDepth: null, samplingTime: '', soilSampleType: '', waterSampleType: '', stratumName: '', description: '', sampleRqCode: '', version: 0 }
}

function resetForm(data = {}) { Object.assign(form, emptyForm(), data) }

async function loadBoreholes() {
  const res = await getBoreHoleListQuery(props.projectId, { pageNum: 1, pageSize: 99999 })
  boreholes.value = res.rows || []
}

async function openManage() {
  visible.value = true
  mode.value = 'manage'
  await loadRows()
}

async function loadRows() {
  loading.value = true
  try {
    const res = await listTemporarySampling({ projectId: props.projectId, status: statusFilter.value, pageNum: 1, pageSize: 99999 })
    rows.value = res.rows || []
  } finally { loading.value = false }
}

async function openCreate() {
  if (!props.allowCreate) return
  visible.value = true
  mode.value = 'create'
  resetForm()
  if (!boreholes.value.length) await loadBoreholes()
}

async function loadForForm(row, nextMode) {
  visible.value = true
  loading.value = true
  try {
    const res = await getTemporarySampling(row.id || row)
    resetForm(res.data || {})
    mode.value = nextMode
    if (!boreholes.value.length) await loadBoreholes()
    if (nextMode === 'convert' && form.boreholeId && !form.samplingCode) await generateFormalCode()
  } finally { loading.value = false }
}

function openEdit(row) { return loadForForm(row, 'edit') }
function openConvert(row) { return loadForForm(row, 'convert') }

async function handleFormalKeyChange() {
  if (mode.value === 'convert' && form.boreholeId && !form.samplingCode) await generateFormalCode()
}

async function generateFormalCode() {
  if (!form.boreholeId || !form.samplingType) return ElMessage.warning('请先选择钻孔和取样类型')
  const res = await getNextSamplingCode({ boreholeId: form.boreholeId, samplingType: form.samplingType })
  form.samplingCode = res.samplingCode || ''
}

async function handleMatchStratum() {
  if (!form.boreholeId || form.topDepth == null || form.bottomDepth == null) return ElMessage.warning('请先填写钻孔和深度')
  const res = await matchStratum(form)
  if (res.code === 200 && res.data) {
    form.stratumName = res.data.stratumName
    form.description = res.data.description || form.description
  }
}

async function submit() {
  await formRef.value?.validate()
  if (mode.value === 'convert' && Number(form.bottomDepth) <= Number(form.topDepth)) return ElMessage.warning('取样底深必须大于顶深')
  saving.value = true
  try {
    let res
    if (mode.value === 'create') {
      if (!props.businessType) return ElMessage.warning('缺少临时取样来源类型')
      res = await addTemporarySampling({ ...form, projectId: props.projectId, sourceBusinessType: props.businessType })
    }
    else if (mode.value === 'edit') res = await updateTemporarySampling({ ...form })
    else res = await convertTemporarySampling(form.id, { ...form })
    ElMessage.success(res.msg || '操作成功')
    if (mode.value === 'create') emit('created', res.data)
    else emit('changed')
    statusFilter.value = 'PENDING'
    await openManage()
  } finally { saving.value = false }
}

async function handleVoid(row) {
  await ElMessageBox.confirm(`确认作废临时取样“${row.temporaryCode}”吗？`, '作废确认', { type: 'warning' })
  await voidTemporarySampling(row.id, row.version)
  ElMessage.success('作废成功')
  emit('changed')
  await openManage()
}

async function handleRestore(row) {
  await restoreTemporarySampling(row.id, row.version)
  ElMessage.success('恢复成功')
  emit('changed')
  statusFilter.value = 'PENDING'
  await loadRows()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确认删除临时取样“${row.temporaryCode}”吗？删除后不可恢复。`,
    '删除确认',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  )
  await deleteTemporarySampling(row.id, row.version)
  ElMessage.success('删除成功')
  emit('changed')
  await loadRows()
}

defineExpose({ openManage, openCreate, openConvert })
</script>

<style scoped>
.manager-toolbar { display:flex; align-items:center; justify-content:space-between; margin-bottom:14px; }
.form-alert { margin-bottom:18px; }
</style>
