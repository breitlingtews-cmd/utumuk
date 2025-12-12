<template>
  <div class="authorityfile-info">
    <div class="authorityfile-info-container">
<!--      <div class="authorityfile-info-header">-->
<!--        <div class="authorityfile-info-header-title">-->
<!--          规范文件-->
<!--        </div>-->
<!--      </div>-->
      <div class="authorityfile-info-content">
        <div class="authorityfile-info-condition">
          <div class="authorityfile-info-condition-item">
            <el-button  type="primary" plain icon="Upload" v-hasPermi="['system:authorityfile:add']" @click="handleAdd">上传文件</el-button>
          </div>
          <div class="authorityfile-info-condition-item">
            <div>
              <el-input
                  @change="getList"
                  v-model="queryParams.fileName"
                  placeholder="请输入规范名称或编号"
                  clearable>
              </el-input>
            </div>
            <div>
              <el-button type="primary" v-hasPermi="['system:authorityfile:list']" icon="Search" @click="getList" >搜索</el-button>
            </div>
          </div>

        </div>

        <el-table class="authorityfile-info-table" v-loading="loading" :data="authorityfileList" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="规范名称" width="300" show-overflow-tooltip align="center" prop="fileName" >
            <template #default="scope">
              <p @click="previewFile(scope.row)" class="fileName-name">
                {{ scope.row.fileName }}
              </p>
            </template>
            
          </el-table-column>
          <el-table-column label="规范时间"  show-overflow-tooltip align="center" prop="fileTime" />
          <el-table-column label="上传人"   align="center" prop="uploadUser" />

          <el-table-column label="规范类别" align="center"    prop="fileType" />
          <el-table-column label="规范编号" align="center"  tooltip prop="fileCode" />
          <el-table-column label="操作" width="210" align="center" class-name="small-padding fixed-width">
            <template #default="scope">
              <!--            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">修改</el-button>-->
              <!--            <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" >删除</el-button>-->
              <div class="operation-buttons">
                <el-tooltip class="item" effect="dark" content="预览文件" placement="top">
                  <i @click="previewFile(scope.row)" class="el-icon-my-enter"></i>
                </el-tooltip>
                <el-tooltip class="item" effect="dark" content="编辑" placement="top">
                  <i class="el-icon-my-edit" v-hasPermi="['system:authorityfile:edit']"   @click="handleUpdate(scope.row)"></i>
                </el-tooltip>
                <el-tooltip class="item" effect="dark" content="删除" placement="top">
                  <i class="el-icon-my-delete" v-hasPermi="['system:authorityfile:remove']"  @click="handleDelete(scope.row)"></i>
                </el-tooltip>
              </div>


            </template>
          </el-table-column>
        </el-table>

        <pagination
            style="height: 10%"
            v-show="total > 0"
            :total="total"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            @pagination="getList"/>

      </div>
    </div>
    <!-- 添加或修改岗位对话框 -->
    <el-dialog :title="title"
               v-model="open"
               draggable
               center align-center
               class="new-authorityFile-dialog"
               :lock-scroll="false">
      <el-form :model="form" :rules="rules" ref="authorityfileRef" >
        <el-form-item label="规范时间" prop="fileTime">
          <el-input
              v-model="form.fileTime"
          ></el-input>
        </el-form-item>

        <el-form-item label="规范编号" prop="fileCode">
          <el-input
              v-model="form.fileCode"

          ></el-input>
        </el-form-item>

        <el-form-item label="规范类别" prop="fileType">
<!--          <el-input-->
<!--              v-model="form.fileType"-->
<!--          ></el-input>-->
          <el-select
              v-model="form.fileType"

              allow-create
              placeholder="请选择或输入规范类别">
            <el-option
                v-for="item in authorityfile_type"
                :key="item.value"
                :label="item.label"
                :value="item.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item v-if="modify" label="文件名称" prop="fileName">
          <el-input
              v-model="form.fileName"
          ></el-input>
        </el-form-item>

        <el-form-item  label="规范文件" prop="file">
          <el-upload
              :limit="1"
              style="width: 100%"
              ref="upload"
              accept=".pdf, .doc, .docx"
              drag
              :on-change="handleChange"
              :on-remove="handleRemove"
              :auto-upload="false"
              :file-list="uploadFileList"
              action="void"
              :multiple="!modify">
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
            <template #tip>
              <div class="el-upload__tip text-center">
                <span>仅允许导入pdf、doc、docx格式文件。最大允许上传文件大小10MB</span>
              </div>
            </template>
          </el-upload>
        </el-form-item>
        </el-form>
      <template #footer>
        <el-button @click="cancel">取消</el-button>
        <el-button type="primary"  @click="submitForm">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import usePermissionStore from '@/store/modules/permission'
import useUserStore from '@/store/modules/user'
import useProjectStore from '@/store/modules/project'
import {listAuthorityFile,getAuthorityFile,addAuthorityFile,updateAuthorityFile,delAuthorityFile} from '@/api/home/authorityfile/authorityfile'
const { proxy } = getCurrentInstance()
const permissionStore = usePermissionStore()
const userStore = useUserStore()
const router = useRouter()
const authorityfileList = ref([]);
const uploadFileList = ref([])
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const modify = ref(false)
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");



const { authorityfile_type } = proxy.useDict("authorityfile_type")

const data = reactive({
  form: {
    id: null,
    fileName: null,
    fileTime: null,
    fileType: '',
    fileCode: '',
  },
  queryParams: {
    fileName:'',
    pageNum: 1,
    pageSize: 10,
  },
  rules: {
    fileCode: [
      { required: true, message: '请输入规范编号', trigger: 'blur' },
      { min: 3, max: 20, message: '长度在 3 到 20个字符', trigger: 'blur' }
    ],
    fileTime: [
      { required: true, message: '请输入规范时间', trigger: 'blur' },
      { min: 3, max: 20, message: '长度在 3 到 20个字符', trigger: 'blur' }
    ],
    fileType: [
      { required: true, message: '请输入规范类型', trigger: 'blur' },
      // { min: 3, max: 20, message: '长度在 3 到 20个字符', trigger: 'blur' }
    ],
    fileName: [
      { required: true, message: '请输入文件名称', trigger: 'blur' },
      { min: 3, max: 255, message: '长度在 3 到 255个字符', trigger: 'blur' }
    ]

  }
});

const { queryParams, form, rules } = toRefs(data);

// const deptId = ref(userStore.deptId)





const  company = ref({
  id: -1,
  name: "",
  uscCode: "",
  belongUser: -1
})


onMounted(()=>{
  getList()
})


/** 查询岗位列表 */
function getList() {
  loading.value = true;
  listAuthorityFile(queryParams.value).then(response => {
    authorityfileList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}
/** 取消按钮 */
function cancel() {
  open.value = false;
  uploadFileList.value = []
  reset();
}
/** 表单重置 */
function reset() {
  form.value = {
    id: null,
    fileName: null,
    fileTime: null,
    fileType: '',
    fileCode: '',
    file: null
  };
  uploadFileList.value = []
  proxy.resetForm("authorityfileRef");
}
/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}
/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}
/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}
/** 新增按钮操作 */
function handleAdd() {
  // reset();
  open.value = true;
  modify.value = false;
  title.value = "添加规范文件";
}
/** 修改按钮操作 */
function handleUpdate(row) {
  modify.value = true
  reset();
  const deviceId = row.id || ids.value;
  getAuthorityFile(deviceId).then(response => {
    console.log('更新文件',response.data)
    form.value = response.data;
    fetch(import.meta.env.VITE_APP_BASE_API+response.data.filePath) // 把后端返回的链接转换成blob类型然后再转换成file类型
        .then(response => response.blob())
        .then(blob => {
          console.log('二进制文件返回')
          const file = new File([blob], response.data.fileName, {type: "image/bmp,image/jpeg,image/png,image/webp"});
          uploadFileList.value = [file]
        })

    open.value = true;
    title.value = "更新规范文件";
  });
}

function handleFormData(formData,i) {
  //遍历 对象 form
  for (const key in form.value) {
    if(form.value[key]){
      formData.append(key, form.value[key]);
    }
  }
  formData.append('file', uploadFileList.value[i]?.raw)
}

function handleFormUpdateData(formData) {
  //遍历 对象 form
  for (const key in form.value) {
    if(form.value[key]){
      formData.append(key, form.value[key]);
    }
  }
  formData.append('file', uploadFileList.value[0])
}

/** 提交按钮 */
 function  submitForm() {
  proxy.$refs["authorityfileRef"].validate(async valid => {
    if (valid) {
      if (form.value.id != null) {
        if(!(uploadFileList.value&&uploadFileList.value.length>0)){
          proxy.$modal.msgWarning("请上传规范文件")
          return
        }
        proxy.$modal.loading("正在更新文件中，请稍候...");

        const formData = new FormData();
        handleFormUpdateData(formData)
        console.log('更新formData',formData)

        updateAuthorityFile(formData).then(response => {
          proxy.$modal.closeLoading();
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          uploadFileList.value = []
          getList();
        });
      } else {
        if(!(uploadFileList.value&&uploadFileList.value.length>0)){
          proxy.$modal.msgWarning("请上传规范文件")
          return
        }
        proxy.$modal.loading("正在上传文件中，请稍候...");
        let flag = uploadFileList.value.length
       for(let i=0;i<uploadFileList.value.length;i++){
         const formData = new FormData();
         handleFormData(formData,i)
         console.log('formData',formData)

         let res = await  addAuthorityFile(formData)
         flag = res.code != 200 ? flag-1:flag
         await sleep(1200)
       }
       if(uploadFileList.value.length == flag){
         proxy.$modal.msgSuccess("上传成功");
       } else if(flag!=0&&flag<uploadFileList.value.length) {
         proxy.$modal.msgWarning("部分上传成功");
       } else {
         proxy.$modal.msgError("上传失败");
       }
        proxy.$modal.closeLoading();
        open.value = false;
        uploadFileList.value = []
        getList();
      }
    }
  });
}

function sleep(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}
/** 删除按钮操作 */
function handleDelete(row) {
  const deviceIds = row.id || ids.value;
  if(row.id){
    proxy.$modal.confirm('是否确认删除规范"' + row.fileName + '"的数据项？').then(function() {
      return delAuthorityFile(deviceIds);
    }).then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
    }).catch(() => {});
  } else {
    proxy.$modal.confirm('是否确认删除规范id为"' + deviceIds + '"的数据项？').then(function() {
      return delAuthorityFile(deviceIds);
    }).then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
    }).catch(() => {});
  }

}

let  maxLength = 0;
function handleChange(file, fileList){
  // console.log('上传文件',file,fileList)
  let length = fileList.length
  maxLength = Math.max(length, maxLength)

  setTimeout(() => {
    if(length !== maxLength) {
      console.log('当前length为', length, '不是最大值');
      return
    } else {
      console.log('当前length为最大值', length);
      let fileListC = []
      //遍历 fileList 判断文件大小是否大于10Mb
      for(let i=0;i<fileList.length;i++){
        if(fileList[i].size / 1024 / 1024 <= 10){
          fileListC.push(fileList[i])
        }
      }
      if(fileListC.length!=fileList.length){
        proxy.$modal.msgWarning("选择文件中有大小超过10Mb")
      }

      uploadFileList.value = fileListC;
      if(modify){
        form.value.fileName = uploadFileList.value.length>0 ? uploadFileList.value[0].name : null
      }
    }
  })


}

function handleRemove(file, fileList){
  uploadFileList.value = fileList;
  // if(fileList&&fileList.length>0){
  //   form.value.file = fileList[0].raw;
  // } else {
  //   form.value.file = null;
  // }
}


function previewFile(file){
  // console.log('文件信息',file.filePath)
  let routeUrl =router.resolve({ path:file.filePath});
  window.open(routeUrl.href, '_blank');
}


</script>

<style scoped lang="scss">
.authorityfile-info{
  width:100%;
  height: 100%;
  //min-width: 1280px;
  //min-height: 720px;
  display: flex;
  flex-direction: column;
  padding: 14px;
  overflow: auto;
  //border-radius: 20px 20px 20px 20px;
  background: #f5f7fa ;
  cursor: default;
}
.authorityfile-info-container{
  width: 100%;
  height: 100%;
  background: white;
  border-radius: 20px 20px 20px 20px;
  display: flex;
  flex-direction: column;
}

.authorityfile-info-header{
  height: 10%;
  width: 100%;
  display: flex;
  flex-direction: row;
  justify-content: start;
  align-items: center;
}

.authorityfile-info-header-title{
  //margin-top: 4%;
  margin-left: 2%;
  text-align: left;
  font-size: 20px;
  font-family: PingFang SC-Heavy, PingFang SC;
  font-weight: 800;
  color: #353535;
  -webkit-background-clip: text;
}

.authorityfile-info-content{
  padding-top: 20px;
  height: calc(100% - 20px);
  width: 100%;
  display: flex;
  flex-direction: column;
  //border-top: 1px solid rgba(53, 53, 53, .1);
}

.authorityfile-info-condition{
  padding-left: 1%;
  padding-right: 1%;
  padding-top: 1%;
  padding-bottom: 1%;
  width: 100%;
  height: 10%;
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-content: center;

}

.authorityfile-info-condition-item{
  margin-left: 1%;
  margin-right: 1%;
  vertical-align: middle ;
  font-size: 14px;
  height: 100%;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  display: flex;
  flex-direction: row;
  align-content: center;
  justify-content: center;
}
.authorityfile-info-condition-item div{
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-left: 2px;
}

.primary-button {
  float: right;
  border: none;
  margin-right: 20px;
  width: 72px;
  height: 28px;
  background: linear-gradient(90deg, #fd6c40 0%, #fd8f40 100%);
  box-shadow: inset 0px 4px 4px 0px #ffa78c;
  border-radius: 4px 4px 4px 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #ffffff;
  line-height: 16px;
  opacity: 1;
}


.authorityfile-info-table {
  width: 100%;
  height: 75%;

}

.authorityfile-info-table :deep(.el-table__header-wrapper) table tr th div {
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 0.5;
  /* -webkit-text-fill-color: transparent; */
}

.authorityfile-info-table :deep(.el-table__header-wrapper) table tr {
  height: 36px;
}

.authorityfile-info-table :deep(.el-table__body-wrapper) table tr {
  height: 64px;
}

.authorityfile-info-table :deep(.el-table__body-wrapper) table tr td div {
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
  /* -webkit-text-fill-color: transparent; */
}

.authorityfile-info-table :deep(.el-table__body-wrapper) table .current-row td div {
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 800;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
  
}

/* 项目名称下划线 */
.fileName-name:hover,
.authorityfile-info-table :deep(.el-table__body-wrapper)  table .current-row .fileName-name {
  width: fit-content;
  font-size: 14px;
  font-family: PingFang SC-Heavy, PingFang SC;
  font-weight: 800;
  color: #fd6c40;
  border-bottom: 2px solid #fd6c40;
  padding-bottom: 3px;
  display: -webkit-inline-box;
}

.authorityfile-info-content :deep(.el-table__header-wrapper) table tr {
  background: #f5f7fa;
}

.authorityfile-info-content :deep(.el-table__header-wrapper) table tr th {
  height: 48px;
  padding: 0px;
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: rgba(3, 2, 41, 0.5);
  line-height: 16px;
  -webkit-background-clip: text;

  border: none;
}

.authorityfile-info-content :deep( .el-table__header-wrapper)  table tr th div {
  height: 24px;
  margin: 12px 0px;
  border-right: 1px solid #d9d9d9;
}

.authorityfile-info-content :deep(.el-table__header-wrapper )  table tr th:nth-child(6) div{
  height: 24px;
  margin: 12px 0px;
  border-right: 0px;
}



/* 选中高亮样式 开始*/
.authorityfile-info-table  :deep(.el-table__body-wrapper table .current-row td)  {
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 800;

  color: #FD6C40;
  background-color: #F5F7FA;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
}

.authorityfile-info-table :deep(.el-table__body-wrapper table .current-row) {
  background-color: #ecf5ff;
  /* background-color: #F5F7FA; */
  opacity: 1;
}

.fileName-name:hover {
  font-size: 14px;
  color: #FD6C40;
  cursor: pointer;
}


:deep(.new-authorityFile-dialog){
  border-radius: 12px;
  width: 65%;
  max-width: 560px;
}

.operation-buttons {
  width: 100%;
  display: flex;
  align-content: center;
  justify-content: space-around;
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

</style>