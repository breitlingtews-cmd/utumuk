<template>

  <div class="image-info-div" >
<!--    <div class="image-div" v-for="(image, index) in attachList">-->
<!--      <el-image  v-if="handleType(image) === 1"  :src="image" style="width: 60px;height: 60px" :previewSrcList="attachImageList"></el-image>-->
<!--      <img v-if="handleType(image) === 2" style="width: 60px;height: 60px" @click="clickVideo(image)"  src="@/assets/images/videobg.jpeg"/>-->
<!--    </div>-->
<!--    <div v-show="!readonly" class="add-btn">-->
    <!--  </div>-->
      <el-upload
          class="attach-uploader"
          multiple
          :action="uploadImgUrl"
          list-type="picture-card"
          :on-success="handleUploadSuccess"
          :before-upload="handleBeforeUpload"
          :limit="limit"
          :on-error="handleUploadError"
          :on-exceed="handleExceed"
          ref="imageUpload"
          :show-file-list="true"
          :headers="headers"
          :accept="uploadAccept"
          :file-list="fileList"
          :on-preview="handlePictureCardPreview"
          :class="{ hide: (fileList.length >= limit)||readonly }">
        <el-icon v-show="!readonly"><Plus /></el-icon>
        <template #file="{ file }">
          <div>
            <img class="el-upload-list__item-thumbnail" :src="file.type===1?file.url:file.videoFirst" alt="" />
            <img v-show="file.type === 2" class="video-thumb-bg"  src="@/assets/images/videobg.jpeg"/>
          <div class="el-upload-list__item-actions">
          <div  @click="handlePictureCardPreview(file)">
            <el-tooltip  effect="dark" content="预览" placement="top">
              <el-icon :size="14"><zoom-in/></el-icon>
            </el-tooltip>
          </div>
          <div  @click="handleDownload(file)">
            <el-tooltip  effect="dark" content="下载" placement="top">
              <el-icon :size="14"><Download/></el-icon>
            </el-tooltip>

          </div>
          <div v-show="!readonly"
              @click="handleDelete(file)">
            <el-tooltip  effect="dark" content="删除" placement="top">
              <el-icon :size="14" ><Delete/></el-icon>
            </el-tooltip>

          </div>
        </div>
          </div>
        </template>
      </el-upload>
      <!-- 上传提示 -->
      <div class="el-upload__tip" v-if="showTip">
        请上传
        <template v-if="fileSize">
          不超过 <b style="color: #f56c6c">{{ fileSize }}MB</b>
        </template>
        <template v-if="fileType">
          格式为 <b style="color: #f56c6c">{{ fileType.join("/") }}</b>
        </template>
        的文件
      </div>
    <el-dialog
        title="视频预览"
        draggable
        center align-center
        class="video-dialog"
        :lock-scroll="false"
        v-model="videoPlay">
      <div class="video-container">
        <video class="video-div" :src="videoPlayUrl" controls autoplay></video>
      </div>
      <template #footer>
        <el-button @click="videoPlay = false">取 消</el-button>
        <el-button type="primary" @click="videoPlay = false">确 定</el-button>
      </template>
    </el-dialog>
    <el-dialog
        draggable
        title="图片预览"
        center align-center
        class="cicle-dialog"
        :lock-scroll="false"
        v-model="dialogimageUrlVisrble" width="40%" >
      <div class="image-container">
        <div class="image-div">
          <el-image v-for="(url, index) in dialogimageUrls" :preview-src-list="dialogimageUrls" :src="url"
          ></el-image>
        </div>
      </div>
    </el-dialog>

    </div>




</template>

<script setup>
import { getToken } from "@/utils/auth";
import {getVideoBase64, isJSONString} from "@/utils/pub-use.js";
const router = useRouter()
const props = defineProps({
  attachList: null,
  limit: {
    type: Number, //10个附件
    default: 10
  },
  readonly: {
    type: Boolean,
    default: false
  },
  fileSize:{
    type: Number,  //MB
    default: 100
  },
  fileType:{
    type: Array,
    default: () => ["png", "jpg", "jpeg", "heic", "heif", "mp4"]
  },
  isShowTip:{
    type: Boolean,
    default: true
  }
})
const showTip = computed(
    () => props.isShowTip&&(!props.readonly) && (props.fileType || props.fileSize)
);
const uploadAccept = computed(() => props.fileType.length
    ? props.fileType.map(type => {
      const normalizedType = String(type).trim();
      return normalizedType.startsWith('.') || normalizedType.includes('/')
          ? normalizedType
          : `.${normalizedType}`;
    }).join(',')
    : 'image/*,video/*'
);

const { proxy } = getCurrentInstance();
const emit = defineEmits(['update:attachList']);
const number = ref(0);
const uploadList = ref([]);
const fileList = ref([]);
const baseUrl = import.meta.env.VITE_APP_BASE_API;
const uploadImgUrl = ref(import.meta.env.VITE_APP_BASE_API + "/common/upload"); // 上传的图片服务器地址
const headers = ref({ Authorization: "Bearer " + getToken() });
const videoPlay = ref(false)  //视频播放
const dialogimageUrlVisrble = ref(false)  //视频播放
const dialogimageUrls = ref([])  //视频播放
const videoPlayUrl = ref(null)

// const attachImageList = computed(() => {
//   //返回为照片的列表
//   return props.attachList.filter((image)=>{
//     return handleType(image) === 1
//   })
// })

onMounted(() => {
  console.log('附件组件加载')
})


function clickVideo(video){
  videoPlay.value = true
  videoPlayUrl.value = video
}

function clickImage(iamge){
  dialogimageUrlVisrble.value = true
  dialogimageUrls.value = [iamge]
}


function handleType(filepath){
  //获取文件名后缀
  let fileType = filepath.substring(filepath.lastIndexOf(".") + 1).toLowerCase();
  switch (fileType){
    case 'jpg':
    case 'jpeg':
    case 'png':
    case 'heic':
    case 'heif':
      return 1
    case 'mp4':
      return 2
  }
  return 1
}

watch(() => props.attachList, async val => {
  console.log('附件组件监听到数据变化', val)
  if (val) {
    // 首先将值转为数组 支持(数组，JSON数组字符串，逗号分隔的字符串)
    const list = Array.isArray(val) ? val : isJSONString(props.attachList) ? JSON.parse(props.attachList): props.attachList.split(",");
    console.log('附件组件数据转换为数组', list)
    let processList = []
    for (let i = 0; i < list.length; i++) {
      let item = list[i];
      if (typeof item === "string") {
        if (item.indexOf(baseUrl) === -1) {
          item = {name: baseUrl + item, url: baseUrl + item};
        } else {
          item = {name: item, url: item};
        }
        //获取文件类型
        if (handleType(item.url) === 2) {
          //为视频类型获取视频第一帧为地址
          item.type = 2
          item.videoFirst = await getVideoBase64(item.url)
          console.log('视频第一帧', item)
        } else {
          item.type = 1
        }
      }
      processList.push(item)
    }
    fileList.value = processList;
  } else {
    fileList.value = [];
    return [];
  }
  // console.log('最终打印的文件列表', fileList.value)
},{ deep: true, immediate: true });

// 上传前loading加载
function handleBeforeUpload(file) {
  let isImg = false;
  if (props.fileType.length) {
    let fileExtension = "";
    if (file.name.lastIndexOf(".") > -1) {
      fileExtension = file.name.slice(file.name.lastIndexOf(".") + 1).toLowerCase();
    }
    isImg = props.fileType.some(type => {
      const normalizedType = String(type).replace(/^\./, '').toLowerCase();
      if (file.type && file.type.toLowerCase().includes(normalizedType)) return true;
      if (fileExtension && fileExtension === normalizedType) return true;
      return false;
    });
  } else {
    isImg = file.type.indexOf("image") > -1;
  }
  if (!isImg) {
    proxy.$modal.msgError(
        `文件格式不正确, 请上传${props.fileType.join("/")}图片格式文件!`
    );
    return false;
  }
  if (props.fileSize) {
    const isLt = file.size / 1024 / 1024 < props.fileSize;
    if (!isLt) {
      proxy.$modal.msgError(`上传头像图片大小不能超过 ${props.fileSize} MB!`);
      return false;
    }
  }
  proxy.$modal.loading("正在上传图片，请稍候...");
  number.value++;
}

// 文件个数超出
function handleExceed() {
  proxy.$modal.msgError(`上传文件数量不能超过 ${props.limit} 个!`);
}

// 上传成功回调
function handleUploadSuccess(res, file) {
  if (res.code === 200) {
    uploadList.value.push({ name: res.fileName, url: res.fileName });
    uploadedSuccessfully();
  } else {
    number.value--;
    proxy.$modal.closeLoading();
    proxy.$modal.msgError(res.msg);
    proxy.$refs.imageUpload.handleRemove(file);
    uploadedSuccessfully();
  }
}

// 删除图片
function handleDelete(file) {
  const findex = fileList.value.map(f => f.name).indexOf(file.name);
  if (findex > -1 && uploadList.value.length === number.value) {
    fileList.value.splice(findex, 1);
    emit("update:attachList", listToStringArr(fileList.value));
    return false;
  }
}

function handleDownload(file){
  //下载文件
  let routeUrl =router.resolve({ path:file.url});
  window.open(routeUrl.href, '_blank');
}

// 上传结束处理
function uploadedSuccessfully() {
  if (number.value > 0 && uploadList.value.length === number.value) {
    fileList.value = fileList.value.filter(f => f.url !== undefined).concat(uploadList.value);
    uploadList.value = [];
    number.value = 0;
    emit("update:attachList", listToStringArr(fileList.value));
    proxy.$modal.closeLoading();
  }
}

// 上传失败
function handleUploadError() {
  proxy.$modal.msgError("上传图片失败");
  proxy.$modal.closeLoading();
}

// 预览
function handlePictureCardPreview(file) {
  console.log('点击预览',file)
  if(file&&file.url){
    if(file.type === 2){
      clickVideo(file.url)
    } else if(file.type === 1){
      clickImage(file.url)
    }
  }

  // dialogImageUrl.value = file.url;
  // dialogVisible.value = true;
}

// 对象转成指定字符串分隔
function listToString(list, separator) {
  let strs = "";
  separator = separator || ",";
  for (let i in list) {
    if (undefined !== list[i].url && list[i].url.indexOf("blob:") !== 0) {
      strs += list[i].url.replace(baseUrl, "") + separator;
    }
  }
  return strs != "" ? strs.substr(0, strs.length - 1) : "";
}

// 对象扁平化数组
function listToStringArr(list) {
  let arr = []
  for (let i in list) {
    if (undefined !== list[i].url && list[i].url.indexOf("blob:") !== 0) {
      arr.push(list[i].url.replace(baseUrl, ""))
    }
  }
  return JSON.stringify(arr);
}

</script>

<style scoped lang="scss">

:deep(.el-upload-list__item ) {
  width: 60px;
  height: 60px;
}

:deep(.el-upload-list__item div ) {
  width: 100%;
  height: 100%;
}

:deep(.el-upload-list__item-thumbnail) {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.video-thumb-bg{
  position: absolute;
  left: 0;
  top: 0;
  opacity: 0.5;
  width: 100%;
  height: 100%
}

:deep(.el-upload-list__item-actions){
  display: flex;
  width: 100%;
  height: 100%;
  flex-direction: row;
  justify-content: center;
  align-items: center;
  align-content: center;

  div{
    display: flex;
    flex-direction: row;
    justify-content: center;
    align-items: center;
    align-content: center;
  }
}



:deep(.el-upload--picture-card){
  width: 60px;
  height: 60px;
}

:deep(.hide .el-upload--picture-card) {
  display: none;
}

//:deep(.attach-uploader){
//  width: 50px;
//  height: 50px;
//}

.image-info-div {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
:deep(.image-div){
  el-image,
  img{
    border-radius: 6px;;
  }

}

:deep(.video-dialog){
  border-radius: 12px;
  width: 65%;
  max-width: 560px;

}

:deep(.cicle-dialog){
  border-radius: 12px;
}

.image-container{
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  align-content: center;
}

.image-div{
  height: 60%;
  width: 60%;
}

.video-container{
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  align-content: center;
}
.video-div{
  height: 60%;
  width: 60%;
}
</style>
