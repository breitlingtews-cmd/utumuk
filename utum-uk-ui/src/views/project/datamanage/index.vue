<template>
  <!-- 主操作区，包含菜单和内容显示区域 -->
  <div class="authorityfile-info">
    <div class="authorityfile-info-container">
      <!-- <div class="content-title">
          管理方式
      </div> -->
      <div class="content-rig">
        <div class="content-left">
          <!-- 菜单项，通过选择不同的菜单执行不同的操作 -->
          <el-menu @select="handleSelect" :default-active="activeIndex" class="el-menu-vertical-demo">
            <el-menu-item index="1">
              <div>理正勘察导入</div>
            </el-menu-item>
            <!-- <el-menu-item index="2">
                <div>UkBim导入</div>
            </el-menu-item> -->
            <el-menu-item index="3">
              <div>数据导出</div>
            </el-menu-item>
          </el-menu>
        </div>


        <!-- 内容显示区 -->
        <div class="content-right">
          <!-- 文件上传和操作指示区 -->
          <div style="width: 400px;" v-show="currentChosed === '1' || currentChosed === '2' || currentChosed === '3'">
            <!-- 文件上传组件 -->
            <el-upload ref="upload" class="upload-demo" drag multiple :accept="currentAcceptText"
                       :auto-upload="false" :file-list="uploadFileList" :on-change="handleChange"
                       :on-remove="handleRemove" :limit="1" action="void">
              <el-icon>
                <Upload/>
              </el-icon>
              <div>将文件拖到此处, 或<em>点击上传</em></div>
              <!-- 提示信息 -->
              <template v-slot:tip>
                {{ currentText }}, 建议单次数据量不超过10000条, 并选择坐标系
                <br>
                <span
                    v-show="currentChosed === '1'">数据中必须包含必填数据，例如钻孔坐标、地层编号、底层深度等，否则会导致导入失败。</span>
                <br>
                <span v-show="currentChosed === '1' && version === '8.5'"
                      style="color: red;">8.5版本及更旧版本如遇中文乱码问题，请先将mdb保存为UTF8编码</span>
                <div v-if="message" v-html="formattedMessage"></div>
              </template>
            </el-upload>
            <!-- 坐标系选择组件 -->
            <ChoseCoordinateSystem/>
            <!-- 版本选择下拉菜单 -->
            <el-select class="button-el-button" v-show="currentChosed === '1'" size="small" v-model="version"
                       placeholder="请选择">
              <el-option v-for="item in versions" :key="item.value" :label="item.label"
                         :value="item.value"></el-option>
            </el-select>
            <!-- 操作按钮 -->
            <el-button class="button-el-button" @click="cancel">取消</el-button>
            <el-button class="button-el-button" type="primary" @click="submitUploadPbim"
                       v-show="currentChosed === '1'" :loading="bimUploadLoading">确定
            </el-button>
            <el-button class="button-el-button" type="primary" @click="submitUploadUkBim"
                       :loading="bimUploadLoading" v-show="currentChosed === '2'">确定
            </el-button>
            <el-button class="button-el-button" type="primary" :loading="bimUploadLoading"
                       v-show="currentChosed === '3'">确定
            </el-button>
          </div>

          <!-- 数据导出区域 -->
          <div class="data-manage-download" v-show="currentChosed === '4'">
            <div v-loading="lizhengLoading" class="data-manage-download-item" @click="openlizhengDialog">
              <div class="pbim-image"></div>
              <h2>导出理正标准接口</h2>
            </div>
<!--            <div v-loading="ukbimLoading" class="data-manage-download-item" @click="ukBimDownload">
              <div class="ukbim-image"></div>
              <h2>导出UkBim</h2>
            </div>
            <div class="data-manage-download-item" @click="openPdfDialog">
              <div class="pgf-image"></div>
              <h2>导出PGF</h2>
            </div>-->
          </div>
        </div>
      </div>
    </div>

    <!-- 导出方式选择对话框 -->
    <el-dialog :title="'选择导出方式'" :model-value="dialogPgfVisible" width="30%" class="border-dialog" @closed="dialogPgfVisible = false" center>
      <el-form style="margin-top: 10px">
        <el-form-item label="导出方式" label-width="auto">
          <el-radio @change="labelChange()" v-model="exportPgfWay" label="name">按岩性分类</el-radio>
          <el-radio @change="labelChange()" v-model="exportPgfWay" label="nameCode">按编号+岩性分类</el-radio>
        </el-form-item>
      </el-form>
      <template #footer>
            <span class="dialog-footer">
                <el-button @click="dialogPgfVisible = false">取消</el-button>
                <el-button :disabled="pdfLoading" @click="pgfDownload" v-throttle>确定</el-button>
            </span>
      </template>
    </el-dialog>

    <!-- 理正导出版本选择对话框 -->
    <el-dialog :title="'选择理正导出版本'" :model-value="lizhengDialog" width="30%" @closed="lizhengDialog = false" class="border-dialog" center>
      <el-form style="margin-top: 10px">
        <el-form-item label="导出方式" label-width="auto">
          <el-radio v-model="versionId" label="理正9.0">理正9.0版本</el-radio>
          <el-radio v-model="versionId" label="理正8.5">理正8.5版本</el-radio>
        </el-form-item>
        <el-form-item label="导出内容" label-width="auto">
          <el-radio v-model="lizhengContent" label="已完成">已完成钻孔</el-radio>
          <el-radio v-model="lizhengContent" label="全部">全部钻孔</el-radio>
          <el-radio v-model="lizhengContent" label="自定义">自定义钻孔</el-radio>
        </el-form-item>
      </el-form>
      <template #footer>
            <span class="dialog-footer">
                <el-button @click="lizhengDialog = false">取消</el-button>
                <el-button :disabled="pdfLoading" type="primary" @click="lizhengTxtDownload" v-throttle>确定</el-button>
            </span>
      </template>
    </el-dialog>

    <!-- 钻孔选择弹窗 - 使用穿梭框 -->
    <el-dialog
        title="选择钻孔"
        width="1000px"
        top="10vh"
        v-model="boreSelectDialogVisible"
        class="border-dialog"
    >
      <div class="bore-filter-section">
        <el-form :inline="true" size="small">
          <el-form-item label="终孔时间">
            <el-date-picker
                v-model="endingTimeRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                @change="handleEndingTimeFilter"
                style="width: 280px"
            />
          </el-form-item>
          <el-form-item label="排序方式">
            <el-select v-model="boreSortType" placeholder="请选择" style="width: 150px" @change="handleSortChange">
              <el-option label="默认排序" value="default"></el-option>
              <el-option label="终孔时间升序" value="endingTime_asc"></el-option>
              <el-option label="终孔时间降序" value="endingTime_desc"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleEndingTimeFilter">筛选</el-button>
            <el-button @click="resetEndingTimeFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <div class="bore-transfer-content" v-loading="boreLoading">
        <el-transfer
            v-model="selectedBoreIds"
            :data="boreTransferData"
            :titles="['可选钻孔', '已选钻孔']"
            :button-texts="['移除', '选择']"
            :format="{
              noChecked: '${total}',
              hasChecked: '${checked}/${total}'
            }"
            filterable
            filter-placeholder="请输入钻孔编号"
            style="text-align: left; display: inline-block"
        >
          <template #default="{ option }">
            <span>{{ option.label }}</span>
          </template>
        </el-transfer>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="boreSelectDialogVisible = false">取 消</el-button>
          <el-button 
              type="primary" 
              @click="confirmBoreSelection"
              :disabled="selectedBoreIds.length === 0"
          >
            确定导出 (已选择 {{ selectedBoreIds.length }} 个钻孔)
          </el-button>
        </div>
      </template>
    </el-dialog>

  </div>


</template>

<script setup>
// 导入坐标系统选择组件
import ChoseCoordinateSystem from '@/components/ChoseCoordinate.vue';
import useEpsgStore from '@/store/modules/epsg'
import {ElMessage} from 'element-plus'
import {exportFile, getExportFileUrl} from "@/utils/request.js";
import {importData, exportData} from "../../../api/manage/datamanage.js";
import {getBroeDesignWithEndingTime} from "@/api/project/prepare/drillingdesign.js";
import useProjectStore from '@/store/modules/project';  // 引入Vuex store模块
const projectStore = useProjectStore();
const belongProjectId = projectStore.id;
// 使用响应式引用进行UI状态管理
const activeIndex = ref('1'); // 当前活跃的菜单索引
const currentChosed = ref('1'); // 当前选择的操作
const currentText = ref('上传Pbim文件'); // 当前操作的提示文本
const currentAcceptText = ref('application/vnd.ms-access'); // 默认文件接收类型，可根据需要修改
const uploadFileList = ref([]); // 上传文件列表
const bimUploadLoading = ref(false); // 是否正在上传BIM文件的加载状态
const lizhengLoading = ref(false); // 理正操作的加载状态
const ukbimLoading = ref(false); // UkBim操作的加载状态
const dialogPgfVisible = ref(false); // PGF导出对话框的可见状态
const lizhengDialog = ref(false); // 理正导出版本选择对话框的可见状态
const pdfLoading = ref(false); // PDF处理的加载状态
const versions = ref([{value: 'lzv85', label: '8.5'}, {value: 'lzv90', label: '9.0'}]); // 版本选项数据
const version = ref(''); // 选中的版本
const exportPgfWay = ref("name"); // 导出PGF方式
const versionId = ref('理正9.0'); // 选中的理正版本
const lizhengContent = ref('已完成'); // 选中的导出钻孔内容
const message = ref('');
const formattedMessage = computed(() => {
  return message.value.replace(/\n/g, '<br>');
});

// 钻孔选择相关变量
const boreSelectDialogVisible = ref(false); // 钻孔选择弹窗可见状态
const boreLoading = ref(false); // 加载钻孔数据的loading状态
const selectedBoreIds = ref([]); // 已选择的钻孔ID列表
const boreTransferData = ref([]); // 穿梭框数据源
const allBoreData = ref([]); // 保存所有钻孔数据（用于筛选）
const endingTimeRange = ref(null); // 终孔时间区间
const boreSortType = ref('default'); // 排序方式

// 处理菜单选择的函数
function handleSelect(index) {
  activeIndex.value = index; // 更新活跃索引
  if (index === '1') {
    message.value = '';
    pbimUpload(); // 调用PBIM上传函数
  } else if (index === '2') {
    message.value = '';
    ukBimUpload(); // 调用UKBim上传函数
  } else if (index === '3') {
    message.value = '';
    dataDownload(); // 调用数据下载函数
  }
}

// 处理PBIM文件上传的函数
function pbimUpload() {
  currentChosed.value = '1';
  currentText.value = "上传Pbim文件";
  currentAcceptText.value = ".mdb";
}

// 处理UKBim文件上传的函数
function ukBimUpload() {
  currentChosed.value = '2';
  currentText.value = "上传UkBim文件";
  currentAcceptText.value = ".mdb";
}

// 处理Excel文件上传的函数
function excelUpload() {
  currentChosed.value = '3';
  currentText.value = "上传Excel文件";
  currentAcceptText.value = ".xlsx";
}

// 设置下载数据状态的函数
function dataDownload() {
  currentChosed.value = '4';
  currentText.value = "下载数据";
  currentAcceptText.value = "";
}

// 文件变更处理函数
function handleChange(file, fileList) {
  console.log('文件更改', file);
  uploadFileList.value = fileList;
}

// 文件移除处理函数
function handleRemove(file, fileList) {
  console.log('文件已移除', file);
  uploadFileList.value = fileList
}

// 取消操作函数，用于重置状态
function cancel() {
  uploadFileList.value = [];
  bimUploadLoading.value = false;
}

// 提交PBIM上传的函数
function submitUploadPbim() {
  if (uploadFileList.value.length === 0) {
    ElMessage.info("文件为空");
    return;
  }

  bimUploadLoading.value = true;

  console.log("file", uploadFileList.value);
  let paramFormData = new FormData();
  let file = uploadFileList.value[0];
  console.log("file", file);
  paramFormData.append("file", file.raw);
  paramFormData.append("projectId", belongProjectId);
  paramFormData.append("epsg", useEpsgStore().getEpsg());
  paramFormData.append("type", version.value);

  importData(paramFormData).then(res => {
    console.log(res);
    ElMessage.success("上传成功");
    message.value = res.msg;
    bimUploadLoading.value = false;
    uploadFileList.value = [];
  }).catch((err) => {
    bimUploadLoading.value = false;
    uploadFileList.value = [];
  });
}

// 提交UkBim上传的函数
function submitUploadUkBim() {
  if (uploadFileList.value.length === 0) {
    return;
  }

  bimUploadLoading.value = true;

  console.log("file", uploadFileList.value);
  let paramFormData = new FormData();
  let file = uploadFileList.value[0];
  console.log("file", file);
  paramFormData.append("file", file.raw);
  paramFormData.append("projectId", belongProjectId);
  paramFormData.append("epsg", useEpsgStore().getEpsg());
  paramFormData.append("type", "ukb");

  importData(paramFormData).then(res => {
    console.log(res);
    ElMessage.success("上传成功");
    message.value = res.msg;
    bimUploadLoading.value = false;
    uploadFileList.value = [];
  }).catch((err) => {
    bimUploadLoading.value = false;
    uploadFileList.value = [];
  });
}

// 打开理正导出对话框
function openlizhengDialog() {
  lizhengDialog.value = true;
}

// 执行UkBim下载的函数
function ukBimDownload() {
  // console.log('正在下载UkBim');
  ElMessage.info('功能开发中')
}

// 打开PGF导出对话框
function openPdfDialog() {
  // dialogPgfVisible.value = true;
  ElMessage.info('功能开发中')
}

// 执行PGF下载的函数
function pgfDownload() {
  console.log('PGF下载开始');
}

function padTimeUnit(value) {
  return String(value).padStart(2, '0');
}

function formatExportTime(date = new Date()) {
  return `${date.getFullYear()}年${padTimeUnit(date.getMonth() + 1)}月${padTimeUnit(date.getDate())}日${padTimeUnit(date.getHours())}时${padTimeUnit(date.getMinutes())}分${padTimeUnit(date.getSeconds())}秒`;
}

function sanitizeFileName(value, fallback) {
  const fileName = String(value || '').replace(/[\\/:*?"<>|]/g, '').replace(/\s+/g, ' ').trim();
  return fileName || fallback;
}

function buildLizhengExportFileName(exportLabel, exportTime) {
  const projectInfo = projectStore.projectInfo || {};
  const projectCode = sanitizeFileName(projectInfo.projectCode, belongProjectId || '项目编号');
  const projectName = sanitizeFileName(projectInfo.projectName, '项目名称');
  return `${projectCode}_${projectName}_${exportTime}_${exportLabel}.txt`;
}

// 执行理正文本下载的函数
async function lizhengTxtDownload() {
  // 如果选择了自定义钻孔，打开钻孔选择弹窗
  if (lizhengContent.value === '自定义') {
    lizhengDialog.value = false;
    loadBoreList();
    return;
  }
  
  // 其他情况直接导出
  lizhengDialog.value = false;
  lizhengLoading.value = true;

  try {
    await exportLizhengTxtFiles();
    ElMessage.success('导出成功');
  } catch (err) {
    ElMessage.error('导出失败');
  } finally {
    lizhengLoading.value = false;
  }
}

async function exportLizhengTxtFiles(boreholeIds) {
  const exportTime = formatExportTime();
  const baseRequestData = {
    projectId: belongProjectId,
    lizhengContent: lizhengContent.value
  };
  if (boreholeIds && boreholeIds.length > 0) {
    baseRequestData.boreholeIds = boreholeIds;
  }

  await exportFile(buildLizhengExportFileName('标准接口', exportTime), {
    ...baseRequestData,
    type: versionId.value,
    lizhengExportType: 'standard'
  });
  await exportFile(buildLizhengExportFileName('化学试验数据', exportTime), {
    ...baseRequestData,
    type: '理正9.0',
    lizhengExportType: 'chemical'
  });
}

// 加载钻孔列表
function loadBoreList() {
  boreLoading.value = true;
  selectedBoreIds.value = [];
  boreTransferData.value = [];
  allBoreData.value = [];
  endingTimeRange.value = null;
  boreSortType.value = 'default';
  
  let params = {
    belongProjectId,
    pageNum: 1,
    pageSize: 100000
  }
  
  getBroeDesignWithEndingTime(params).then(res => {
    if (res.code === 200 && res.rows) {
      // 保存所有钻孔数据
      allBoreData.value = res.rows;
      
      // 将钻孔数据转换为穿梭框格式并应用排序
      updateTransferData(res.rows);
      
      boreSelectDialogVisible.value = true;
    } else {
      ElMessage.error('获取钻孔列表失败');
    }
  }).catch(err => {
    ElMessage.error('获取钻孔列表失败');
  }).finally(() => {
    boreLoading.value = false;
  });
}

// 更新穿梭框数据（包含排序）
function updateTransferData(data) {
  // 先排序
  const sortedData = sortBoreData(data);
  
  // 转换为穿梭框格式
  boreTransferData.value = sortedData.map(bore => ({
    key: bore.id,
    label: bore.boreholeCode + (bore.endingTime ? ` (${bore.endingTime})` : ' (未终孔)'),
    value: bore.id,
    endingTime: bore.endingTime,
    boreholeCode: bore.boreholeCode
  }));
}

// 钻孔数据排序
function sortBoreData(data) {
  const sortedData = [...data];
  
  if (boreSortType.value === 'endingTime_asc') {
    // 终孔时间升序（有终孔时间的在前，没有的在后）
    sortedData.sort((a, b) => {
      if (!a.endingTime && !b.endingTime) return 0;
      if (!a.endingTime) return 1;
      if (!b.endingTime) return -1;
      return a.endingTime.localeCompare(b.endingTime);
    });
  } else if (boreSortType.value === 'endingTime_desc') {
    // 终孔时间降序（有终孔时间的在前，没有的在后）
    sortedData.sort((a, b) => {
      if (!a.endingTime && !b.endingTime) return 0;
      if (!a.endingTime) return 1;
      if (!b.endingTime) return -1;
      return b.endingTime.localeCompare(a.endingTime);
    });
  }
  // default 不排序，保持原顺序
  
  return sortedData;
}

// 处理排序方式变化
function handleSortChange() {
  // 获取当前显示的数据（可能是筛选后的）
  let currentData = allBoreData.value;
  
  // 如果有时间筛选，先筛选
  if (endingTimeRange.value && endingTimeRange.value.length === 2) {
    const [startDate, endDate] = endingTimeRange.value;
    currentData = allBoreData.value.filter(bore => {
      if (!bore.endingTime) return false;
      const endingDate = bore.endingTime.split(' ')[0];
      return endingDate >= startDate && endingDate <= endDate;
    });
  }
  
  // 应用排序
  updateTransferData(currentData);
}

// 处理终孔时间筛选
function handleEndingTimeFilter() {
  if (!endingTimeRange.value || endingTimeRange.value.length !== 2) {
    // 如果没有选择时间范围，显示所有数据
    updateTransferData(allBoreData.value);
    return;
  }
  
  const [startDate, endDate] = endingTimeRange.value;
  
  // 筛选在时间区间内的钻孔
  const filteredData = allBoreData.value.filter(bore => {
    if (!bore.endingTime) {
      return false; // 没有终孔时间的不显示
    }
    
    // 提取日期部分进行比较 (格式: 2025-07-28 17:55:53)
    const endingDate = bore.endingTime.split(' ')[0];
    return endingDate >= startDate && endingDate <= endDate;
  });
  
  // 应用排序并更新穿梭框数据
  updateTransferData(filteredData);
  
  // 清空已选择的项（如果被筛选掉的话）
  const filteredIds = new Set(filteredData.map(b => b.id));
  selectedBoreIds.value = selectedBoreIds.value.filter(id => filteredIds.has(id));
  
  ElMessage.success(`筛选出 ${filteredData.length} 个钻孔`);
}

// 重置终孔时间筛选
function resetEndingTimeFilter() {
  endingTimeRange.value = null;
  boreSortType.value = 'default';
  
  // 恢复所有数据
  updateTransferData(allBoreData.value);
  
  ElMessage.info('已重置筛选条件');
}

// 确认钻孔选择并导出
async function confirmBoreSelection() {
  if (selectedBoreIds.value.length === 0) {
    ElMessage.warning('请至少选择一个钻孔');
    return;
  }
  
  boreSelectDialogVisible.value = false;
  lizhengLoading.value = true;
  
  try {
    await exportLizhengTxtFiles(selectedBoreIds.value);
    ElMessage.success('导出成功');
  } catch (err) {
    lizhengLoading.value = false;
    ElMessage.error('导出失败');
  } finally {
    lizhengLoading.value = false;
  }
}

// 单选按钮变更处理函数
function labelChange() {
  console.log(exportPgfWay.value)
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

.container {
  display: flex;
  width: calc(100% - 20px);
  margin: 10px;
  height: calc(100vh - 84px - 20px);
  border-radius: 20px;
  background: #f5f7fa;
}

.content-container {
  display: flex;
  flex-direction: column;
  width: calc(100% - 30px);
  height: calc(100% - 30px);
  margin: 15px;
  border-radius: 20px;
  background: #fff;
  overflow: auto;
}

.content-title {
  padding: 0 25px;
  display: flex;
  width: 100%;
  height: 80px;
  border-bottom: 1px solid #f5f5f5;
  font-size: 20px;
  font-weight: 800;
  color: #353535;
  align-items: center;
}

.content-rig {
  display: flex;
  width: 100%;
  height: calc(100% - 80px);
}

.content-left {
  display: flex;
  flex-direction: column;
  width: 155px;
  height: 100%;
  padding: 0 10px;
  min-height: 400px;
  border-right: 1px solid #f5f5f5;

  .left-title {
    width: 134px;
    height: 65px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-bottom: 1px solid #f5f5f5;
    font-size: 16px;
    font-weight: 700;
    color: #353535;
    line-height: 19px;
  }
}

.content-right {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  /* max-width: 400px; */
  width: 100%;
  height: 100%;
  min-height: 500px;
  position: relative;
}

.uk_main_no_handle_meue_title {
  text-align: center;

}

.uk_main_no_handle_content {
  display: flex;
  width: 100vw;
  height: 100vh;
  justify-content: center;
  align-items: center;
}

.button-el-button {
  width: 60%;
  margin-left: 20%;
  margin-top: 20px;
}

.data-manage-download-item {
  display: flex;
  justify-content: center;
  align-items: center;
  flex-direction: column;
  font-size: 18px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: #353535;
}

.data-manage-download-item:hover {
  color: #fd8f40;
  cursor: pointer;
}

.data-manage-download {
  width: calc(100% - 250px);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-direction: row;
}

.uk_main_no_handle_meue {
  display: flex;
  flex-wrap: wrap;
  width: calc(8vw);
  min-width: 125px;
  border-right: 1px solid rgba(128, 128, 128, 0.3);
}

.uk_main_no_handle {
  display: flex;
  flex-wrap: nowrap;
}

/* 菜单子元素样式开始 */
.uk_main_no_handle_meue ::deep(.el-menu-item) {
  margin-left: 18px;
  padding: 0px !important;
  width: 84px;
  height: 26px;
  border-right: none !important;
}

.el-menu {
  border-right: 0 !important;
}

.uk_main_no_handle_meue ::deep(.is-active div) {
  background: linear-gradient(90deg, #fd6c40 0%, #fd8f40 100%);
  box-shadow: inset 0px 4px 4px 0px #ffa78c;
  border-radius: 2px 2px 2px 2px;
  opacity: 1;

  color: #fff !important;

}

.uk_main_no_handle_meue ::deep(.el-menu-item div) {
  width: 92px;
  height: 26px;
  margin-top: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: rgba(53, 53, 53, 0.7) 35;
  line-height: 16px;
}


.pbim-image {
  width: 275px;
  height: 305px;
  background: url(../../../assets/images/data/orange-file.png) center no-repeat;
}

.ukbim-image {
  width: 275px;
  height: 305px;
  background: url(../../../assets/images/data/blue-file.png) center no-repeat;
}

.pgf-image {
  width: 275px;
  height: 305px;
  background: url(../../../assets/images/data/pgf.png) center no-repeat;
}

:deep(.border-dialog){
  border-radius: 25px;
  //max-width: 860px;
}

.bore-filter-section {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
  
  :deep(.el-form) {
    display: flex;
    align-items: center;
    margin: 0;
  }
  
  :deep(.el-form-item) {
    margin-bottom: 0;
  }
}

.bore-transfer-content {
  display: flex;
  justify-content: center;
  min-height: 450px;
  padding: 10px 0;
}

:deep(.el-transfer) {
  .el-transfer-panel {
    width: 380px !important;
    height: 450px;

    .el-transfer-panel__body {
      height: 400px !important;
      overflow: hidden !important;
    }
    
    .el-transfer-panel__filter {
      margin-bottom: 8px;
    }

    .el-transfer-panel__list {
      height: calc(100% - 100px) !important;
      overflow-y: auto !important;
      padding-bottom: 30px !important;
      box-sizing: content-box !important;
    }
    
    .el-transfer-panel__item {
      margin-bottom: 4px;
      
      &:last-child {
        margin-bottom: 20px;
      }
    }
  }
  
  .el-transfer__buttons {
    padding: 0 10px;
  }
}
</style>
