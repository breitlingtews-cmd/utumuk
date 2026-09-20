<template>
  <div class="authorityfile-info">
    <div class="authorityfile-info-container">
      <el-dialog
          title="岩芯照片导出"
          draggable
          center align-center
          class="core-export-dialog"
          :lock-scroll="false"
          :show-close="!coreExporting"
          :close-on-click-modal="!coreExporting"
          :close-on-press-escape="!coreExporting"
          width="500px"
          v-model="dialogFormVisible"
      >
        <el-form>
          <el-form-item label="钻孔编号" >
            <el-select v-model="boreIds" filterable multiple placeholder="请选择钻孔编号" @change="handleSelectChange"
                       collapse-tags
                       collapse-tags-tooltip
                       clearable
            >
              <el-option
                  v-if="boreOptions.length > 0"
                  key="all"
                  label="全部钻孔"
                  value="all-Design"
              >
              </el-option>
              <el-option
                  v-for="item in boreOptions"
                  :key="item.id"
                  :label="item.boreholeCode"
                  :value="item.id"
              >
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="导出类型">
            <el-select v-model="exportType"  placeholder="请选择导出类型"
                       collapse-tags
                       collapse-tags-tooltip
                       clearable>
              <el-option
                  v-for="item in imageTypeList"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="页面尺寸">
            <el-select v-model="pageFormat"  placeholder="请选择页面尺寸"
                       collapse-tags
                       collapse-tags-tooltip
                       clearable>
              <el-option
                  v-for="item in pageFormatList"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <div v-if="coreExportStatus.visible" class="core-export-status" :class="`is-${coreExportStatus.type}`">
            <div class="core-export-status-title">{{ coreExportStatus.title }}</div>
            <div class="core-export-status-desc">{{ coreExportStatus.desc }}</div>
          </div>
        </el-form>

        <template #footer>
          <el-button @click="dialogFormVisible = false" :disabled="coreExporting">取 消</el-button>
          <el-button type="primary" @click="downloadCorePhoto" :loading="coreExporting">确 定</el-button>
        </template>
      </el-dialog>
      <div style="padding: 20px;">
        <div class="single-top-handle">
          <div class="single-top-handle-left">
            <!-- 直接使用 v-model 绑定到 ref 变量上，并调整复选框的事件处理 -->
            <el-checkbox-group v-model="checkboxGroup" style="width: auto">
              <el-checkbox-button v-for="(item, index) in checkList" :label="item" :key="index"
                                  @change="() => clickCheckBox(index)">
                {{ item }}
              </el-checkbox-button>
            </el-checkbox-group>
          </div>

          <div class="single-top-handle-right">
            <el-tooltip class="item" effect="dark" content="岩芯照片" placement="top">
              <div class="icon-div">
                <el-button type="primary" @click="toDownLoad" :icon="Download" circle/>
                <span>岩芯照片</span>
              </div>
            </el-tooltip>
            <el-tooltip class="item" effect="dark" content="下载图片" placement="top">
              <div class="icon-div">
                <el-button type="primary" @click="downloadPic" :icon="Download" circle/>
                <span>下载图片</span>
              </div>
            </el-tooltip>

            <!-- 确保 v-model 直接链接到一个 ref -->
            <el-select v-model="currentBoreState" 
                      class="type-select" 
                      placeholder="请选择" 
                      @change="boreIdChange"
                      filterable
                      clearable>
              <el-option 
                  v-if="boreCodeOptions.length > 0"
                  key="all"
                  label="全部"
                  :value="null">
              </el-option>
              <el-option 
                  v-for="item in boreCodeOptions" 
                  :key="item.id" 
                  :label="item.code" 
                  :value="item.id">
              </el-option>
            </el-select>
          </div>
        </div>

        <div class="uk_no_split__pagination_table">
          <div class="main-pic" ref="imageListRef">
            <!-- 通过传递 index 来正确处理点击事件 -->
            <el-card class="card-image" v-for="(item, index) in fileList" :key="item.lazyKey" @click="() => clickImage(index,item)">
              <div class="image-div" :data-lazy-index="index">
                <el-image v-if="item.type === 1 && item.visible" :src="item.url"></el-image>
                <div v-else-if="item.type === 1" class="lazy-media-placeholder"></div>
                <div  v-if="item.type === 2" class="video-thumb">
                  <template v-if="item.visible">
                    <img v-if="item.videoFirst" class="video-thumb-true-img"  :src="item.videoFirst"/>
                    <div v-else class="lazy-media-placeholder video-placeholder"></div>
                    <img class="video-thumb-bg"  src="@/assets/images/videobg.jpeg"/>
                  </template>
                  <div v-else class="lazy-media-placeholder video-placeholder"></div>
                </div>
              </div>
              <div class="image-bottom-text">
                <div class="first-row">
                  <span class="image-type">{{ imageTypes[index] }}</span>
                  <span class="bore-code">{{ boreCodes[index] }}</span>
                </div>
                <div class="second-row">
                  <span class="second-row-content">{{ innerList[index] }}</span>
                </div>
              </div>
            </el-card>
            <el-empty v-if="!fileList || fileList.length === 0" description="暂无记录" style="width: 100%"></el-empty>
          </div>
        </div>

        <!-- 使用具有响应式属性的图片查看器 -->
        <el-image-viewer v-if="showViewer" :url-list="fileImageList" :initial-index="initialIndex" @close="closeViewer"/>
        <el-dialog
            title="视频"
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
      </div>
    </div>
  </div>
</template>


<script setup>
import axios from 'axios';
import JSZip from 'jszip';  // 引入JSZip库用于文件压缩
import {saveAs} from 'file-saver';  // 引入file-saver库用于文件保存
import useProjectStore from '@/store/modules/project';  // 引入Vuex store模块
import {selectImageByOptionsData} from "@/api/manage/imagemanage.js";
import {Download} from "@element-plus/icons-vue";
import {ElMessage} from 'element-plus'
import {exportLargeFile} from "@/utils/request.js";
import { listBoreFilterCorePhoto} from "@/api/project/drillinghistogram.js";
import {getVideoBase64} from "@/utils/pub-use.js";

const {proxy} = getCurrentInstance()
// 使用 Vue 3 的 Composition API 特性
const belongProjectId = useProjectStore().id;  // 从 Vuex store获取当前项目的ID
const projectInfo = useProjectStore().projectInfo;  // 从 Vuex store获取当前项目的ID

const imageTypeList = ref([
    {
        value: '1',
        label: '分箱'
    },
    {
        value: '2',
        label: '整孔'
    }
])
const exportType = ref('1')

const pageFormatList = ref([
    {
        value: 'A4',
        label: 'A4'
    },
    {
        value: 'A3',
        label: 'A3'
    }
])
const pageFormat = ref('A4')

// 钻孔代码选项列表
const boreCodeOptions = ref([]);
const boreOptions = ref([]);

// 当前钻孔状态和图像选择选项的状态变量
const currentBoreState = ref(null);
const openhole = ref(1);  // 开孔选项
const endingInfo = ref(1);  // 终孔信息
const insituTest = ref(1);  // 原位试验
const sampling = ref(1);  // 取样信息
const stratum = ref(1);  // 地层信息
const corePhoto = ref(1);  // 地层信息
const roundTripImage = ref(1);  // 回次照片

// 用于显示图像的反应式数据
const fileList = ref([]);  // 文件列表
const titleList = ref([]);  // 标题列表
const imageTypes = ref([]);  // 图像类型
const boreCodes = ref([]);  // 钻孔编号
const innerList = ref([]);  // 内部列表
const currentTitle = ref('');  // 当前标题
const initialIndex = ref(0);  // 初始索引
const showViewer = ref(false);  // 显示图像查看器的状态
const videoPlay = ref(false)  //视频播放
const videoPlayUrl = ref(null)
const dialogFormVisible = ref(false)
const imageListRef = ref(null)
const coreExporting = ref(false)
const coreExportStatus = ref({
  visible: false,
  type: 'info',
  title: '',
  desc: ''
})
let mediaObserver = null
let coreExportTimer = null
let coreExportStartTime = 0

const boreId = ref('')
//用于展示
const boreIds = ref([])
//用于提交
const selectBoreIds = ref([])

const fileImageList = computed(() => {
  //取fileList中的url转为新的字符串数组，且type为1的
   let arr = []
   fileList.value.forEach((item, index) => {
    if (item.type === 1) {
      arr.push(item.url)
    } else {
      arr.push(item.videoFirst)
    }
  })
  return arr;
});

// 函数用于清洗图片路径数组
function cleanImagePaths(images) {
  const cleanedPaths = [];

  images.forEach(path => {
    // 移除不必要的字符
    let cleanedPath = path.replace(/[\[\]"]/g, '');

    // 不再单独处理 specialPaths，而是将所有路径统一处理
    cleanedPaths.push(cleanedPath);
  });
  console.log('路径:',cleanedPaths)
  return cleanedPaths; // 只返回一个数组，包含所有清洗后的路径
}

function buildMediaList(paths) {
  return paths.map((url, index) => {
    const type = handleType(url)
    return {
      url,
      type,
      visible: false,
      videoFirst: '',
      thumbLoading: false,
      lazyKey: `${index}-${url}`
    }
  })
}

function cleanupLazyObserver() {
  if (mediaObserver) {
    mediaObserver.disconnect()
    mediaObserver = null
  }
}

function activateMediaItem(item) {
  if (!item || item.visible) {
    return
  }
  item.visible = true

  if (item.type === 2) {
    loadVideoThumb(item)
  }
}

function loadVideoThumb(item) {
  if (!item || item.videoFirst || item.thumbLoading) {
    return
  }
  item.thumbLoading = true
  getVideoBase64(item.url)
      .then((videoFirst) => {
        item.videoFirst = videoFirst
      })
      .catch((error) => {
        console.error('生成视频封面出错: ', error)
      })
      .finally(() => {
        item.thumbLoading = false
      })
}

function initLazyObserver() {
  cleanupLazyObserver()
  const root = imageListRef.value
  if (!root) {
    return
  }

  if (!window.IntersectionObserver) {
    fileList.value.forEach(activateMediaItem)
    return
  }

  mediaObserver = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (!entry.isIntersecting && entry.intersectionRatio <= 0) {
        return
      }
      const index = Number(entry.target.dataset.lazyIndex)
      const item = fileList.value[index]
      activateMediaItem(item)
      mediaObserver?.unobserve(entry.target)
    })
  }, {
    root,
    rootMargin: '300px 0px',
    threshold: 0.01
  })

  root.querySelectorAll('[data-lazy-index]').forEach((el) => {
    const index = Number(el.dataset.lazyIndex)
    const item = fileList.value[index]
    if (item && !item.visible) {
      mediaObserver.observe(el)
    }
  })
}

// 根据选定选项获取图像的函数
function selectImage() {
  selectImageByOptionsData({
    projectId: belongProjectId,
    zkDesignId: currentBoreState.value,
    openhole: openhole.value,
    endingInfo: endingInfo.value,
    insituTest: insituTest.value,
    sampling: sampling.value,
    stratum: stratum.value,
    corePhoto: corePhoto.value,
    roundTripImage: roundTripImage.value,
  }).then((res) => {
    let cleanedData = cleanImagePaths(res.data.images);
    fileList.value = buildMediaList(cleanedData);
    titleList.value = res.data.titles;
    imageTypes.value = res.data.imageTypes;
    boreCodes.value = res.data.boreCodes;
    innerList.value = res.data.innerList;
  });
}

function selectImageByOptions() {
  selectImageByOptionsData({
    projectId: belongProjectId,
    zkDesignId: null,
    openhole: openhole.value,
    endingInfo: endingInfo.value,
    insituTest: insituTest.value,
    sampling: sampling.value,
    stratum: stratum.value,
    corePhoto: corePhoto.value,
    roundTripImage: roundTripImage.value,
  }).then((res) => {
    let cleanedData = cleanImagePaths(res.data.images);
    fileList.value = buildMediaList(cleanedData);

    titleList.value = res.data.titles;
    imageTypes.value = res.data.imageTypes;
    boreCodes.value = res.data.boreCodes;
    innerList.value = res.data.innerList;
    boreCodeOptions.value = res.data.boreCodeOptions;
    // 添加一个选项用于显示全部
    boreCodeOptions.value.push({
      id: null,
      code: "全部"
    });
  });
}

// 图像过滤的复选框选项
const checkList = ['开孔图片', '回次照片', '地层图片', '取样图片', '原位试验图片', '岩芯照片', '终孔图片'];
const checkboxGroup = ref(['开孔图片', '回次照片', '地层图片', '取样图片', '原位试验图片', '岩芯照片', '终孔图片']);

// 处理用户点击图片的函数
function clickImage(index,item) {
  if(item.type === 1){
    initialIndex.value = index;
    currentTitle.value = titleList.value[index];
    showViewer.value = true;
  } else if(item.type===2){
    videoPlay.value = true
    videoPlayUrl.value = item.url
  }
}

// 关闭图像查看器
function closeViewer() {
  showViewer.value = false;
}

// 复选框状态更改时的函数
function clickCheckBox(index) {
  let isSelected = checkboxGroup.value.includes(checkList[index]);
  let value = isSelected ? 1 : 0;
  // 根据复选框状态调整对应的选项值
  if (index === 0) openhole.value = value;
  else if (index === 1) roundTripImage.value = value;
  else if (index === 2) stratum.value = value;
  else if (index === 3) sampling.value = value;
  else if (index === 4) insituTest.value = value;
  else if (index === 5) corePhoto.value = value;
  else if (index === 6) endingInfo.value = value;

  selectImage();
}

// 处理图像下载的函数
function downloadPic() {
  // 检查 fileList 是否有数据
  if (!fileList.value || fileList.value.length === 0) {

    ElMessage.error('没有图片数据可下载。')
    return;  // 如果没有数据，弹出警告并退出函数
  }
  const zip = new JSZip();

  const imagePromises = fileList.value.map((file, index) => {
    const imageUrl = file.url;
    const filename = file.url.split('/').pop();  // 从 URL 获取文件名
    
    // 获取对应的钻孔编号和图片类型
    const boreCode = boreCodes.value[index] || '未分类钻孔';
    const imageType = imageTypes.value[index] || '未分类图片';
    
    return axios.get(imageUrl, {responseType: 'blob'})
        .then(response => {
          // 在zip中按照 钻孔编号/图片类型/文件名 的结构存放
          zip.folder(boreCode).folder(imageType).file(filename, response.data, {binary: true});
        })
        .catch(error => console.error('下载图像出错: ', error));
  });

  Promise.all(imagePromises).then(() => {
    zip.generateAsync({type: "blob"}).then(content => {
      // 文件名可以使用项目名称或者当前选中的钻孔名称
      const selectedCode = currentBoreState.value ? 
          boreCodeOptions.value.find(boreCode => boreCode.id === currentBoreState.value)?.code : '批量导出图片';
      saveAs(content, `${selectedCode}.zip`);  // 生成ZIP文件并保存
    });
  });
}

function downloadCorePhoto() {
  if (coreExporting.value) {
    return
  }
  if(boreIds.value.length===0){
    proxy.$modal.msgWarning("请选择钻孔")
    return
  }
  if(!exportType.value){
    proxy.$modal.msgWarning("请选择岩芯照片类型")
    return
  }
  if(!pageFormat.value){
    proxy.$modal.msgWarning("请选择页面尺寸")
    return
  }

  coreExporting.value = true
  startCoreExportTimer()

  exportLargeFile(`岩芯照片_${new Date().getTime()}.pdf`, {
    projectId: belongProjectId,
    type: '岩芯照片',
    exportType: exportType.value,
    pageFormat: pageFormat.value,
    boreholeIds: selectBoreIds.value
  }, {
    showLoading: false,
    onStatus: ({status}) => {
      if (status === 'downloading') {
        stopCoreExportTimer()
        setCoreExportStatus('success', '文件已生成', '正在打开浏览器下载，请在弹出的保存窗口中确认')
      } else if (status === 'error') {
        stopCoreExportTimer()
        setCoreExportStatus('error', '导出失败', '请稍后重试，或联系管理员检查后台导出任务')
      }
    }
  }).then(() => {
    stopCoreExportTimer()
    setCoreExportStatus('success', '文件已生成', '正在打开浏览器下载，请在弹出的保存窗口中确认')
  }).catch(() => {
    stopCoreExportTimer()
    setCoreExportStatus('error', '导出失败', '请稍后重试，或联系管理员检查后台导出任务')
  }).finally(() => {
    coreExporting.value = false
  })
}

function toDownLoad() {
  // if (projectInfo.projectType === '地铁') {
  //   dialogFormVisible.value = true
  // } else {
  //   downloadCorePhoto()
  // }

  dialogFormVisible.value = true

}

function boreIdChange() {
  selectImage()
}

function formatElapsedTime(seconds) {
  if (seconds < 60) {
    return `${seconds}秒`
  }
  const minutes = Math.floor(seconds / 60)
  const restSeconds = seconds % 60
  return `${minutes}分${restSeconds}秒`
}

function setCoreExportStatus(type, title, desc) {
  coreExportStatus.value = {
    visible: true,
    type,
    title,
    desc
  }
}

function startCoreExportTimer() {
  stopCoreExportTimer()
  coreExportStartTime = Date.now()
  setCoreExportStatus('info', '后台正在生成文件', '已提交导出任务，请保持当前页面打开')
  coreExportTimer = window.setInterval(() => {
    const elapsedSeconds = Math.floor((Date.now() - coreExportStartTime) / 1000)
    setCoreExportStatus('info', '后台正在生成文件', `已等待 ${formatElapsedTime(elapsedSeconds)}，大文件导出可能需要较长时间`)
  }, 1000)
}

function stopCoreExportTimer() {
  if (coreExportTimer) {
    window.clearInterval(coreExportTimer)
    coreExportTimer = null
  }
}

// 组件挂载时执行的函数
onMounted(() => {
  selectImageByOptions();
  fetchBoreList()
});

watch(fileList, () => {
  nextTick(() => {
    initLazyObserver()
  })
}, {flush: 'post'})

onBeforeUnmount(() => {
  cleanupLazyObserver()
  stopCoreExportTimer()
})

const fetchBoreList = () => {
  listBoreFilterCorePhoto(belongProjectId).then(res => {
    if (res.code === 200) {
      boreOptions.value = res.rows
    }
  })
}

function handleSelectChange(value) {
  if (value.includes('all-Design')) {
    // 如果选择了"全部"选项，设置boreIds为所有选项的ID
    boreIds.value = ['all-Design'];
    selectBoreIds.value = []
  } else {
    selectBoreIds.value = value
  }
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

</script>


<style scoped lang="scss">

.authorityfile-info {
  width: 100%;
  height: 100%;
  //min-width: 1280px;
  //min-height: 720px;
  display: flex;
  flex-direction: column;
  padding: 14px;
  overflow: auto;
  //border-radius: 20px 20px 20px 20px;
  background: #f5f7fa;
  cursor: default;
}

.authorityfile-info-container {
  width: 100%;
  height: 100%;
  background: white;
  border-radius: 20px 20px 20px 20px;
  display: flex;
  flex-direction: column;
}

.single-top-handle {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

:deep(.el-card__body) {
  padding: 0px !important;
}

.icon-div {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  text-align: center;
  align-items: center;
  width: 84px;
  height: 46px;
  font-size: 10px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  line-height: 9px;

}

.core-export-status {
  margin: 8px 0 0 68px;
  padding: 10px 12px;
  border-radius: 6px;
  background: #f0f7ff;
  border: 1px solid #b8dafb;
  color: #2f6fab;
}

.core-export-status.is-success {
  background: #f0f9eb;
  border-color: #c2e7b0;
  color: #529b2e;
}

.core-export-status.is-error {
  background: #fef0f0;
  border-color: #fbc4c4;
  color: #c45656;
}

.core-export-status-title {
  font-size: 13px;
  font-weight: 600;
  line-height: 18px;
}

.core-export-status-desc {
  margin-top: 4px;
  font-size: 12px;
  line-height: 18px;
}

.imageManage {
  padding: 25px;
  width: 100%;
  height: 100%;
}

.main-pic {
  max-height: 100%;
  display: flex;
  width: 100%;
  flex-wrap: wrap;
  justify-content: flex-start;
  overflow-y: auto;
}

.image-div:hover {
  cursor: pointer;
}

.video-thumb{
  position: relative;
  width: 100%;height: 100%;
  .video-thumb-bg{
    position: absolute;
    left: 0;
    top: 0;
    opacity: 0.6;
    width: 100%;
    height: 100%
  }
  .video-thumb-true-img{
    position: absolute;
    left: 0;
    top: 0;
    width: 100%;
    height: 100%
  }
}

::v-deep .el-checkbox-group {
  margin-left: 21px;
  width: 465px;
  height: 40px;
  background: yellow;
  border-radius: 4px 4px 4px 4px;
  font-size: 14px;
  font-family: Nunito-Regular, Nunito;
  font-weight: 400;
  color: #ffffff;
  line-height: 16px;
  -webkit-background-clip: text;
}

::v-deep .el-checkbox-button.is-checked .el-checkbox-button__inner {
  /* 按钮蓝边 去除 */
  box-shadow: none;
  width: fit-content;
  height: 29px;
  background: #fd6c40;
  border-radius: 4px 4px 4px 4px;
  color: white;
  margin-right: 17px;
  padding: 6px 7px;
  border: none;
  opacity: 1;
}

::v-deep .el-checkbox-button .el-checkbox-button__inner {
  width: fit-content;
  height: 29px;
  color: white;
  background-color: #d6d6d6;
  border-radius: 4px 4px 4px 4px;
  padding: 6px 7px;
  margin-right: 17px;
  border: none;
  opacity: 1;
}

.single-top-handle-left {
  //margin-right: 17px;
  display: flex;
}

.single-top-handle-right {
  width: 300px;
  margin-right: 22px;
  display: flex;
  flex-direction: row;
}

.uk_no_split__pagination_table {
  margin-top: 40px;
  height: calc(100vh - 66px - 16px - 160px);
}

.card-image {
  width: 16vw;
  height: calc(16vw + 62px);
  margin: 0.7vw;
  background: #ffffff;
  box-shadow: 0px 0px 10px 0px rgba(0, 0, 0, 0.15);
  border-radius: 20px 20px 20px 20px;
  opacity: 1;
}

.image-div {
  text-align: center;
  width: calc(16vw - 10px);
  height: calc(16vw - 20px);
  margin: 5px;
  background: #ffffff;
  border-radius: 13px 13px 13px 13px;
  opacity: 1;
}

.image-div .el-image {
  width: calc(16vw - 20px);
  height: calc(16vw - 20px);
  background: #ffffff;
  border-radius: 13px 13px 13px 13px;
  opacity: 1;
}

.lazy-media-placeholder {
  width: calc(16vw - 20px);
  height: calc(16vw - 20px);
  margin: 0 auto;
  background: #f2f4f7;
  border-radius: 13px 13px 13px 13px;
}

.video-placeholder {
  width: 100%;
  height: 100%;
  margin: 0;
}

.image-bottom-text {
  height: 62px;
  display: flex;
  flex-direction: column;
  align-content: center;
  justify-content: center;
  align-items: center;
}

.first-row {
  height: fit-content;
  width: calc(16vw - 54px);
  display: flex;
  justify-content: space-around;
}

.second-row {
  height: fit-content;
  text-align: center;
  width: calc(16vw - 54px);
}

.image-type {
  height: 17px;
  font-size: 12px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #353535;
  line-height: 14px;
  -webkit-background-clip: text;
}

.bore-code {
  font-size: 12px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  line-height: 14px;
  -webkit-background-clip: text;
}

.el-image__error {
  width: 100%;
  height: 100%;
  background: url(../../../../assets/image/error-image.png) center no-repeat;
  color: transparent;
}

:deep(.video-dialog){
  border-radius: 12px;
  width: 65%;
  max-width: 560px;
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
:deep(.core-export-dialog){
  border-radius: 12px;
}


</style>
