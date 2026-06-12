<!--巡检配置-->
<template>
  <div v-if="props.show">
    <el-dialog
               :lock-scroll="false"
               v-model="dialogShow"
               draggable
               class="new-project-dialog"
               @closed="closeModal"
               :show-close="true"
               title="新建项目"
               center align-center
               destroy-on-close >
      <el-form  :model="newProject" :rules="rules" ref="projectRef" :size="'small'" label-width="150px">
        <el-divider content-position="left"><span style="font-size: 16px;font-weight: bold">项目基本信息</span></el-divider>
          <el-row>
            <el-col :span="12">
              <el-form-item label="项目名称" prop="projectName">
                <el-input v-model="newProject.projectName" ></el-input> </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="项目简写" prop="projectAbbreviation">
                <el-input v-model="newProject.projectAbbreviation"  style="width: 60%"></el-input>
              </el-form-item>
            </el-col>
          </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="合同名称" prop="contractName">
              <el-input v-model="newProject.extraParams.contractName" ></el-input> </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分项名称" prop="contractItem">
              <el-input v-model="newProject.extraParams.contractItem"  style="width: 60%"></el-input>
            </el-form-item>
          </el-col>
        </el-row>


        <el-row>
          <el-col :span="12">
            <el-form-item label="项目编号/合同号" prop="projectCode">
              <el-input v-model="newProject.projectCode" ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目缩略图" style="width: 45%; float: left">
              <el-upload
                  class="avatar-uploader"
                  :action="uploadUrl"
                  :headers="headers"
                  :show-file-list="false"
                  :on-success="handleAvatarSuccess"
                  :before-upload="beforeAvatarUpload"
                  :on-error="handleUploadError"
              >
                <img v-if="imageUrl" :src="imageUrl" style="width:60px;height:60px"  />
                <SvgIcon v-else iconClass="plus" style=" margin: 6px; font-size: 20px" />
              </el-upload>
            </el-form-item></el-col>

        </el-row>

          <el-row>
            <el-col :span="12">
              <el-form-item label="项目位置" prop="projectLocation" style="text-align: left">
                <el-input v-model="newProject.projectLocation" style="width: 60%"></el-input>

                <el-button 
                  type="primary" 
                  size="small" 
                  style="margin-left: 10px"
                  @click="locationselectShow = true">
                  选择位置
                </el-button>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="经纬度" prop="projectCoordinates" style="text-align: left">
                <el-form-item prop="coordinatesX" style="width: 36%">
                  <el-input v-model="newProject.coordinatesX"></el-input>
                </el-form-item>,
                <el-form-item prop="coordinatesY" style="width: 36%">
                  <el-input v-model="newProject.coordinatesY"></el-input>
                </el-form-item>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12">

              <el-form-item prop="professionalLeader">
                <template #label>
                  <span class="label-with-tip">
                    项目负责人
                    <el-tooltip effect="dark" content="持有注册证" placement="top">
                      <span class="label-tip-icon">?</span>
                    </el-tooltip>
                  </span>
                </template>
                <!--                <el-input v-model="newProject.surveyCompany" ></el-input> -->
                <el-select
                    v-model="newProject.professionalLeader"
                    filterable
                    remote
                    reserve-keyword
                    clearable
                    placeholder="请选择项目负责人"
                    remote-show-suffix
                    :remote-method="remoteMethodProfessionalLeader"
                    :loading="professionalLeaderLoading"
                >
                  <el-option
                      v-for="item in professionalLeaderOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item>

            </el-col>
            <el-col :span="12">
              <el-form-item label="项目类型" prop="projectType" style="text-align: left">
                <el-select v-model="newProject.projectType"  placeholder="请选择一种项目类型">
                  <el-option v-for="item in uk_project_type" :key="item.value" :label="item.label"
                             :value="item.value">
                  </el-option>
                </el-select> </el-form-item></el-col>
          </el-row>
          <el-row>
            <el-col :span="12">
              <el-form-item label="检查人" prop="checker">
                <el-select
                    v-model="newProject.checker"
                    filterable
                    remote
                    reserve-keyword
                    clearable
                    placeholder="请选择检查人"
                    remote-show-suffix
                    :remote-method="remoteMethodChecker"
                    :loading="checkerLoading"
                >
                  <el-option
                      v-for="item in checkerOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12">
              <el-form-item prop="specialtyLeader">
                <template #label>
                  <span class="label-with-tip">
                    专业负责人
                    <el-tooltip effect="dark" content="技术负责人、项目创建人" placement="top">
                      <span class="label-tip-icon">?</span>
                    </el-tooltip>
                  </span>
                </template>
                <el-select
                    v-model="newProject.specialtyLeader"
                    filterable
                    remote
                    reserve-keyword
                    clearable
                    placeholder="请选择专业负责人"
                    remote-show-suffix
                    :remote-method="remoteMethodSpecialtyLeader"
                    :loading="specialtyLeaderLoading"
                    @clear="newProject.specialtyLeader = null"
                >
                  <el-option
                      v-for="item in specialtyLeaderOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="现场负责人" prop="siteLeader">
                <el-select
                    v-model="newProject.siteLeader"
                    filterable
                    remote
                    reserve-keyword
                    clearable
                    placeholder="请选择现场负责人"
                    remote-show-suffix
                    :remote-method="remoteMethodSiteLeader"
                    :loading="siteLeaderLoading"
                    @clear="newProject.siteLeader = null"
                >
                  <el-option
                      v-for="item in siteLeaderOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12">
              <el-form-item label="内业负责人" prop="firstLeader">
                <el-select
                    v-model="newProject.firstLeader"
                    filterable
                    remote
                    reserve-keyword
                    clearable
                    placeholder="请选择内业负责人"
                    remote-show-suffix
                    :remote-method="remoteMethodFirstLeader"
                    :loading="firstLeaderLoading"
                    @clear="newProject.firstLeader = null"
                >
                  <el-option
                      v-for="item in firstLeaderOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="外业负责人" prop="secondLeader">
                <el-select
                    v-model="newProject.secondLeader"
                    filterable
                    remote
                    reserve-keyword
                    clearable
                    placeholder="请选择外业负责人"
                    remote-show-suffix
                    :remote-method="remoteMethodSecondLeader"
                    :loading="secondLeaderLoading"
                    @clear="newProject.secondLeader = null"
                >
                  <el-option
                      v-for="item in secondLeaderOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12">
              <el-form-item label="计划时间" required >
                <el-col :span="11">
                  <el-form-item prop="projectPlanStartTime">
                    <el-date-picker  type="date" value-format="YYYY-MM-DD" format="YYYY/MM/DD"
                                     placeholder="选择日期" v-model="newProject.projectPlanStartTime" style="width: 100%"></el-date-picker>
                  </el-form-item>
                </el-col>
                <el-col class="line" :span="2">-</el-col>
                <el-col :span="11">
                  <el-form-item prop="projectPlanEndTime">
                    <el-date-picker  type="date" value-format="YYYY-MM-DD" format="YYYY/MM/DD"
                                     placeholder="选择日期" v-model="newProject.projectPlanEndTime" style="width: 100%"></el-date-picker>
                  </el-form-item>
                </el-col>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="勘察单位">
<!--                <el-input v-model="newProject.surveyCompany" ></el-input> -->
                <el-select
                    v-model="newProject.surveyCompany"
                    filterable
                    allow-create
                    remote
                    reserve-keyword
                    clearable
                    placeholder="请输入勘察单位"
                    remote-show-suffix
                    :remote-method="remoteMethodSurveyCompany"
                    :loading="surveyCompanyLoading"
                >
                  <el-option
                      v-for="item in surveyCompanyOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12">
              <el-form-item label="土工试验单位">
<!--                <el-input v-model="newProject.soilTestCompany" ></el-input>-->
                <el-select
                    v-model="newProject.soilTestCompany"
                    filterable
                    allow-create
                    remote
                    reserve-keyword
                    clearable
                    placeholder="请输入土工试验单位"
                    remote-show-suffix
                    :remote-method="remoteMethodSoilTestCompany"
                    :loading="soilTestCompanyLoading"
                >
                  <el-option
                      v-for="item in soilTestCompanyOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="业主单位" prop="ownerCompany">
<!--                <el-input v-model="newProject.ownerCompany" ></el-input> -->
                <el-select
                    v-model="newProject.ownerCompany"
                    filterable
                    allow-create
                    remote
                    reserve-keyword
                    clearable
                    placeholder="请输入业主单位"
                    remote-show-suffix
                    :remote-method="remoteMethodOwnerCompany"
                    :loading="ownerCompanyLoading"
                >
                  <el-option
                      v-for="item in ownerCompanyOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item></el-col>
          </el-row>
          <el-row>
            <el-col :span="12">
              <el-form-item label="项目描述" prop="projectDescription">
                <el-input type="textarea" v-model="newProject.projectDescription" ></el-input>
              </el-form-item></el-col>
            <el-col :span="12">
              <el-form-item label="分包单位">
<!--                <el-input v-model="newProject.subpackageCompany" ></el-input> -->
                <el-select
                    v-model="newProject.subpackageCompany"
                    filterable
                    allow-create
                    remote
                    reserve-keyword
                    clearable
                    placeholder="请输入分包单位"
                    remote-show-suffix
                    :remote-method="remoteMethodSubpackageCompany"
                    :loading="subpackageCompanyLoading"
                >
                  <el-option
                      v-for="item in subpackageCompanyOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item></el-col>

          </el-row>

        <el-divider content-position="left"><span style="font-size: 16px;font-weight: bold">项目配置</span></el-divider>
          <el-row>
            <el-col :span="12">
              <el-form-item label="标准层" prop="isStandardLayerStronglyAssociated" style="text-align: left">
                <el-select v-model="newProject.isStandardLayerStronglyAssociated"  placeholder="请选择项目工点类型">
                  <el-option v-for="item in standardLayerStronglyAssociatedType" :key="item.value" :label="item.label"
                             :value="item.value">
                  </el-option>
                </el-select> </el-form-item></el-col>
            <el-col :span="12">
              <el-form-item label="回次记录" prop="isIterationRecordingRequired" style="text-align: left">
                <el-select v-model="newProject.isIterationRecordingRequired"  placeholder="请选择项目工点类型">
                  <el-option v-for="item in iterationRecordingRequiredType" :key="item.value" :label="item.label"
                             :value="item.value">
                  </el-option>
                </el-select> </el-form-item></el-col>

          </el-row>
          <el-row><el-col :span="12">
            <el-form-item label="工点类型" prop="singlePointMultiPoint" style="text-align: left">
              <el-select v-model="newProject.singlePointMultiPoint"  placeholder="请选择项目工点类型">
                <el-option v-for="item in workpointType" :key="item.value" :label="item.label"
                           :value="item.value">
                </el-option>
              </el-select> </el-form-item></el-col></el-row>
      </el-form>

      <template #footer>
        <el-button  v-preReClick type="primary" @click="submitForm">立即创建</el-button>
        <el-button @click="reset()">重置</el-button>
      </template>



      <LocationSelect v-model:show="locationselectShow" @confirm="confirm"/>

    </el-dialog>
  </div>

</template>

<script setup>
import useAppStore from '@/store/modules/app'
import LocationSelect from '@/components/LocationSelect'
import { getToken } from "@/utils/auth";
import SvgIcon from "@/components/SvgIcon";
import {addProject,updateProject} from "@/api/home/projectmanage/myproject"
import {getAllUserList} from "@/api/project/manage/member"
import {listCompanies} from '@/api/home/businessmanage/outsourcingcompanies'
import {RegularExpression} from '@/utils/regularExpression'
import {
  computed,
  onUnmounted,
  onMounted,
  reactive,
  ref,
  onActivated,
  defineProps,
  onUpdated,
  nextTick,
  watch
} from 'vue'
import useUserStore from '@/store/modules/user'
import wellknown from "wellknown";

const { proxy } = getCurrentInstance()

const { uk_project_type } = proxy.useDict("uk_project_type")
const { uk_project_status } = proxy.useDict("uk_project_status")

const workpointType = ref([{ value: true, label: '单工点'}, { value: false, label: '多工点'}])
const standardLayerStronglyAssociatedType = ref([{ value: true, label: '标准层强关联'}, { value: false, label: '标准层弱关联'}])
const iterationRecordingRequiredType = ref([{ value: true, label: '是'}, { value: false, label: '否'}])

const props = defineProps({
  show: Boolean,
})

const emit = defineEmits(['update:show','refresh'])
const appStore = useAppStore()
const userStore = useUserStore()

//默认规则设置
const dialogShow = ref(false)

const locationselectShow = ref(false)

//项目默认配置
const config = {
  singlePointMultiPoint: true,
  isStandardLayerStronglyAssociated: false,
  isIterationRecordingRequired: true,
}

// 新项目
const  newProject = ref({
  projectName: '',
  projectCode: '',
  projectConfig: JSON.stringify(config),
  projectLeader: -1,
  projectPlanStartTime: '',
  projectPlanEndTime: '',
  projectType: '',
  projectStage: "未开始",
  projectLocation: '',
  projectArea: '',
  projectCoordinates: '',
  surveyCompany: '',
  soilTestCompany: '',
  ownerCompany: '',
  subpackageCompany: '',
  projectDescription: '',
  projectImageUrl: '',
  coordinatesX: '',
  coordinatesY: '',
  singlePointMultiPoint: true,
  isStandardLayerStronglyAssociated: false,
  isIterationRecordingRequired: true,
  projectAbbreviation:'',
  professionalLeader:null,
  checker:null,
  firstLeader:null,
  secondLeader:null,
  specialtyLeader:null,
  siteLeader:null,
  extraParams:{
    contractName:'',
    contractItem:'',
  }
})

const form = ref({});


const imageUrl = ref()

const rules = ref({
  projectName: [
    { required: true, message: '请输入项目名称', trigger: 'blur' },
    { min: 3, max: 150, message: '长度在 3 到 150个字符', trigger: 'blur' }
  ],
  projectCode: [
    { required: false, message: '请输入项目编号/合同号名称', trigger: 'blur' },
    { pattern: RegularExpression.projectCode, message: '只能输入数字、字母，不能包含中文且长度在1~20个字符', trigger: 'blur' }
  ],
  professionalLeader: [
    { required: true, message: '请选择项目负责人', trigger: 'blur' },
  ],
  checker: [
    { required: true, message: '请选择检查人', trigger: 'change' },
  ],
  ownerCompany: [
    { required: true, message: '请输入业主单位', trigger: 'change' },
  ],
  projectPlanStartTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  projectPlanEndTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  projectType: [
    { required: true, message: '请选择项目类别', trigger: 'change' }
  ],
  projectLocation: [
    { required: true, message: '请点击图标选择位置', trigger: 'change' }
  ],
  coordinatesX: [
    { required: true, message: '请输入经度', trigger: 'blur' },
    { pattern: RegularExpression.longitude, message: '请输入正确的经度', trigger: 'blur' }
  ],
  coordinatesY: [
    { required: true, message: '请输入纬度', trigger: 'blur' },
    { pattern: RegularExpression.latitude, message: '请输入正确的纬度', trigger: 'blur' }
  ],
  projectCoordinates: [
    { required: true, message: '请输入坐标', trigger: 'blur' }
  ],
  singlePointMultiPoint: [
    { required: true, message: '请选择是否单多工点', trigger: 'blur' }
  ],
  isStandardLayerStronglyAssociated: [
    { required: true, message: '请选择是否关强联标准地层', trigger: 'blur' }
  ],
  isIterationRecordingRequired: [
    { required: true, message: '请选择是否需要回次记录', trigger: 'blur' }
  ],

})

//项目缩略图上传
const uploadUrl = ref(import.meta.env.VITE_APP_BASE_API + "/common/upload")
const headers = ref({ Authorization: "Bearer " + getToken() });



onMounted(() => {
  console.log('组件挂载', props)
  remoteMethodSurveyCompany(null)
  remoteMethodSoilTestCompany(null)
  remoteMethodOwnerCompany(null)
  remoteMethodSubpackageCompany(null)
  remoteMethodProfessionalLeader(null)
  remoteMethodChecker(null)
  remoteMethodFirstLeader(null)
  remoteMethodSecondLeader(null)
  remoteMethodSpecialtyLeader(null)
  remoteMethodSiteLeader(null)

})

watch(()=>props.show,(newValue)=>{
  dialogShow.value = newValue;
})


function closeModal() {
  // 在子组件内部关闭弹窗
  dialogShow.value = false
  emit('update:show',false)
}

function submitForm() {
  if (!newProject.value.projectArea) {
    proxy.$message.warning('请点击"选择位置"按钮选择项目位置')
    return
  }
  if (!newProject.value.specialtyLeader && !newProject.value.siteLeader) {
    proxy.$message.warning('专业负责人和现场负责人不能同时为空')
    return
  }
  
  proxy.$refs.projectRef.validate(valid => {
    if (valid) {
      console.log('参数', newProject.value);
      //项目配置jsonp
      newProject.value.projectConfig = JSON.stringify({
        singlePointMultiPoint: newProject.value.singlePointMultiPoint,
        isStandardLayerStronglyAssociated: newProject.value.isStandardLayerStronglyAssociated,
        isIterationRecordingRequired: newProject.value.isIterationRecordingRequired,
      })
      addProject(newProject.value).then(res => {
        if(res.code ==200){
          proxy.$message.success('项目创建成功')
          closeModal()
          emit('refresh')
        }
      })
    }
  });
}

const handleAvatarSuccess = (response, uploadFile) => {
  imageUrl.value = URL.createObjectURL(uploadFile.raw)
  newProject.value.projectImageUrl = response.fileName
  proxy.$modal.closeLoading();
}


const beforeAvatarUpload = (rawFile) => {
  proxy.$modal.loading("正在上传图片，请稍候...");
  if (rawFile.type !== 'image/jpeg' && rawFile.type !== 'image/png') {
    proxy.$message.warning('图片格式为: jpg png!')
    proxy.$modal.closeLoading();
    return false

  } else if (rawFile.size / 1024 / 1024 > 5) {
    proxy.$message.warning('图片大小不能超过 5MB!')
    proxy.$modal.closeLoading();
    return false
  }
  return true
}

// 上传失败
function handleUploadError() {
  proxy.$modal.msgError("上传图片失败");
  proxy.$modal.closeLoading();
}

//项目地址确定
function confirm(data){
 console.log('位置选择结果：',data)
 let coordinates = data.projectCoordinates.split(',')
  newProject.value.coordinatesX = coordinates[0]
  newProject.value.coordinatesY = coordinates[1]
  newProject.value.projectLocation = data.projectLocation
  newProject.value.projectCoordinates = `POINT(${coordinates[0]} ${coordinates[1]} 0)`
  newProject.value.projectArea = data.projectArea

}

function reset() {
  newProject.value = {
    projectName: '',
    projectCode: '',
    projectConfig: JSON.stringify(config),
    projectLeader: -1,
    projectPlanStartTime: '',
    projectPlanEndTime: '',
    projectType: '',
    projectStage: "未开始",
    projectLocation: '',
    projectArea: '',
    projectCoordinates: '',
    surveyCompany: '',
    soilTestCompany: '',
    ownerCompany: '',
    subpackageCompany: '',
    projectDescription: '',
    projectImageUrl: '',
    coordinatesX: '',
    coordinatesY: '',
    singlePointMultiPoint: true,
    isStandardLayerStronglyAssociated: false,
    isIterationRecordingRequired: true,
    projectAbbreviation:'',
    professionalLeader:null,
    checker:null,
    firstLeader:null,
    secondLeader:null,
    specialtyLeader:null,
    siteLeader:null,
  }
  imageUrl.value = null
}

//勘察单位
const professionalLeaderLoading = ref(false)
const professionalLeaderOptions = ref([])
function remoteMethodProfessionalLeader (query) {
  professionalLeaderLoading.value = true
  getAllUserList({
    searchText:query,
    pageNum: 1,
    pageSize: 99999,
  }).then(response => {
    professionalLeaderLoading.value = false
    if(response.rows){
      let  list = response.rows.map(item => {
        return {
          label: item.nickName,
          value: item.userId
        }
      })
      professionalLeaderOptions.value = list
      // professionalLeaderOptions.value = list.filter((item) => {
      //   return item.label.toLowerCase().includes(query.toLowerCase())
      // })
    }
  });
}

//检查人
const checkerLoading = ref(false)
const checkerOptions = ref([])
function remoteMethodChecker (query) {
  checkerLoading.value = true
  getAllUserList({
    searchText:query,
    pageNum: 1,
    pageSize: 99999,
  }).then(response => {
    checkerLoading.value = false
    if(response.rows){
      let  list = response.rows.map(item => {
        return {
          label: item.nickName,
          value: item.userId
        }
      })
      checkerOptions.value = list
    }
  });
}

//第一负责人
const firstLeaderLoading = ref(false)
const firstLeaderOptions = ref([])
function remoteMethodFirstLeader (query) {
  firstLeaderLoading.value = true
  getAllUserList({
    searchText:query,
    pageNum: 1,
    pageSize: 99999,
  }).then(response => {
    firstLeaderLoading.value = false
    if(response.rows){
      let  list = response.rows.map(item => {
        return {
          label: item.nickName,
          value: item.userId
        }
      })
      firstLeaderOptions.value = list
    }
  });
}

//第二负责人
const secondLeaderLoading = ref(false)
const secondLeaderOptions = ref([])
function remoteMethodSecondLeader (query) {
  secondLeaderLoading.value = true
  getAllUserList({
    searchText:query,
    pageNum: 1,
    pageSize: 99999,
  }).then(response => {
    secondLeaderLoading.value = false
    if(response.rows){
      let  list = response.rows.map(item => {
        return {
          label: item.nickName,
          value: item.userId
        }
      })
      secondLeaderOptions.value = list
    }
  });
}

//专业负责人
const specialtyLeaderLoading = ref(false)
const specialtyLeaderOptions = ref([])
function remoteMethodSpecialtyLeader (query) {
  specialtyLeaderLoading.value = true
  getAllUserList({
    searchText:query,
    pageNum: 1,
    pageSize: 99999,
  }).then(response => {
    specialtyLeaderLoading.value = false
    if(response.rows){
      let  list = response.rows.map(item => {
        return {
          label: item.nickName,
          value: item.userId
        }
      })
      specialtyLeaderOptions.value = list
    }
  });
}

//现场负责人
const siteLeaderLoading = ref(false)
const siteLeaderOptions = ref([])
function remoteMethodSiteLeader (query) {
  siteLeaderLoading.value = true
  getAllUserList({
    searchText:query,
    pageNum: 1,
    pageSize: 99999,
  }).then(response => {
    siteLeaderLoading.value = false
    if(response.rows){
      let  list = response.rows.map(item => {
        return {
          label: item.nickName,
          value: item.userId
        }
      })
      siteLeaderOptions.value = list
    }
  });
}


//勘察单位
const surveyCompanyLoading = ref(false)
const surveyCompanyOptions = ref([])
function remoteMethodSurveyCompany (query) {
  // if (query) {
    surveyCompanyLoading.value = true
    listCompanies({
      companyName:query,
      pageNum: 1,
      pageSize: 99999,
    }).then(response => {
      surveyCompanyLoading.value = false
      if(response.rows){
       let  list = response.rows.map(item => {
          return {
            label: item.companyName,
            value: item.companyName
          }
        })
        surveyCompanyOptions.value = list
        // surveyCompanyOptions.value = list.filter((item) => {
        //   return item.label.toLowerCase().includes(query.toLowerCase())
        // })
      }
    });

  // } else {
  //   surveyCompanyOptions.value = []
  // }
}
//土工试验单位
const soilTestCompanyLoading = ref(false)
const soilTestCompanyOptions = ref([])
function remoteMethodSoilTestCompany (query) {
  // if (query) {
    soilTestCompanyLoading.value = true
    listCompanies({
      companyName:query,
      pageNum: 1,
      pageSize: 99999,
    }).then(response => {
      soilTestCompanyLoading.value = false
      if(response.rows){
        let  list = response.rows.map(item => {
          return {
            label: item.companyName,
            value: item.companyName
          }
        })
        soilTestCompanyOptions.value = list
        // soilTestCompanyOptions.value = list.filter((item) => {
        //   return item.label.toLowerCase().includes(query.toLowerCase())
        // })
      }
    });
  // } else {
  //   soilTestCompanyOptions.value = []
  // }
}
// 业主单位
const ownerCompanyLoading = ref(false)
const ownerCompanyOptions = ref([])
function remoteMethodOwnerCompany (query) {
  // if (query) {
    ownerCompanyLoading.value = true
    listCompanies({
      companyName:query,
      pageNum: 1,
      pageSize: 99999,
    }).then(response => {
      ownerCompanyLoading.value = false
      if(response.rows){
        let  list = response.rows.map(item => {
          return {
            label: item.companyName,
            value: item.companyName
          }
        })
        ownerCompanyOptions.value = list
        // ownerCompanyOptions.value = list.filter((item) => {
        //   return item.label.toLowerCase().includes(query.toLowerCase())
        // })
      }
    });
  // } else {
  //   ownerCompanyOptions.value = []
  // }
}
// 分包单位remoteMethodSubpackageCompany
const subpackageCompanyLoading = ref(false)
const subpackageCompanyOptions = ref([])
function remoteMethodSubpackageCompany (query) {
  // if (query) {
    subpackageCompanyLoading.value = true
    listCompanies({
      companyName:query,
      pageNum: 1,
      pageSize: 99999,
    }).then(response => {
      subpackageCompanyLoading.value = false
      if(response.rows){
        let  list = response.rows.map(item => {
          return {
            label: item.companyName,
            value: item.companyName
          }
        })
        subpackageCompanyOptions.value = list
        // subpackageCompanyOptions.value = list.filter((item) => {
        //   return item.label.toLowerCase().includes(query.toLowerCase())
        // })
      }
    });
  // } else {
  //   subpackageCompanyOptions.value = []
  // }
}

// 在newProject定义后添加watch监听经纬度变化
watch(() => [newProject.value.coordinatesX, newProject.value.coordinatesY], ([newX, newY], [oldX, oldY]) => {
  // 当经度和纬度都有值且其中一个发生变化时，更新projectCoordinates
  if (newX && newY && (newX !== oldX || newY !== oldY)) {
    // 使用与confirm函数中相同的格式设置projectCoordinates
    newProject.value.projectCoordinates = `POINT(${newX} ${newY} 0)`
  }
}, { deep: true })




</script>

<style scoped lang="scss">


:deep(.new-project-dialog){
  border-radius: 12px;
  width: 65%;
}

.label-with-tip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.label-tip-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 14px;
  height: 14px;
  border: 1px solid #c0c4cc;
  border-radius: 50%;
  color: #909399;
  font-size: 10px;
  line-height: 1;
  cursor: help;
}

.label-tip-icon:hover {
  color: var(--el-color-primary);
  border-color: var(--el-color-primary);
}
//弹框样式
:deep(.el-dialog__body){
  padding: 15px calc(var(--el-dialog-padding-primary) + 1px);
  animation: scale 0.32s ease ; // 动画
  @keyframes scale {
    0% {
      opacity: 0;
      transform: scale3d(0, 0, 0);
    }
    30% {
      opacity: 0.3;
      transform: scale3d(0, 0.3, 0.3);
    }
    60% {
      opacity: 0.6;
      transform: scale3d(0, 0.6, 0.6);
    }
    100% {
      opacity: 1;
      transform: scale3d(1, 1, 1);
    }
  }
}

//.bounce-enter-active {
//  animation: bounce-in 0.3s;
//}
//.bounce-leave-active {
//  animation: bounce-in 0.3s reverse;
//}
//@keyframes bounce-in {
//  0% {
//    transform: scale(0);
//  }
//  50% {
//    transform: scale(0.5);
//  }
//  100% {
//    transform: scale(1);
//  }
//}
</style>
