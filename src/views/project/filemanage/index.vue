<template>
  <div class="authorityfile-info">
    <div class="authorityfile-info-container">
      <div class="demo-split">
        <SplitPane
          :min="20"
          :max="80"
          :triggerLength="20"
          :paneLengthPercent.sync="paneLengthPercent"
          @update:paneLengthPercent="updatePaneLength"
        >
          <template #one>
            <div class="demo-split-pane">
              <!-- 文件树结构 -->
              <el-tree
                class="styled-tree"
                @node-click="reflush"
                ref="ProjectTree"
                :props="props"
                :load="initializeTree"
                accordion
                node-key="Id"
                lazy
              >
                <template #default="{ node, data }">
                  <span class="custom-tree-node">
                    <span v-if="!node.expanded" class="icon-folder"></span>
                    <span v-if="node.expanded" class="icon-expanded"></span>
                    <!-- <span>{{ node.label }}</span> -->
                    <span>{{ data.name }}</span>
                  </span>
                </template>
              </el-tree>
            </div>
          </template>
          <template #two>
            <div class="demo-split-pane">
              <div>
                <!-- 操作按钮栏 -->
                <div class="handleCard">
                  <!-- 使用 v-for 创建多个按钮，按钮的属性和行为通过 buttons 数组定义 -->
                  <el-button
                    v-for="button in buttons"
                    :key="button.label"
                    :type="button.type"
                    :size="button.size"
                    :disabled="button.disabled"
                    @click="button.action"
                    v-html="button.content"
                  >
                  </el-button>
                </div>

                <!-- 信息栏显示当前路径和项目总数 -->
                <div class="InfoDiv">
                  <!-- 显示当前路径 -->
                  &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;当前路径:&nbsp;{{ pagePath }}
                  <!-- 显示当前目录和文件的总数 -->
                  <div class="item-count">共{{ totalItems }}项</div>
                </div>

                <!-- 表格栏显示文件和目录的列表 -->
                <el-table
                  height="calc(100vh - 230px)"
                  @selection-change="handleSelectionChange"
                  ref="multipleTable"
                  @row-click="choseCell"
                  @row-contextmenu="rightClick"
                  :data="fileTable"
                  class="styled-table"
                  :default-sort="{ prop: 'length', order: 'descending' }"
                >
                  <!-- 选择列，用于文件和目录的多选 -->
                  <el-table-column type="selection" width="55"></el-table-column>
                  <!-- 文件名列，显示文件或目录图标和名称 -->
                  <el-table-column prop="name" label="文件名称" sortable>
                    <template #default="{ row }">
                      <i
                        class="icon-expanded"
                        style="color: #ff9700; width: 15px"
                        v-if="row.isDirectory == 1"
                      ></i>
                      <i v-if="row.isDirectory == 0"><el-icon> </el-icon></i>
                      <span class="fileInfoItem">{{ row.name }}</span>
                    </template>
                  </el-table-column>
                  <!-- 操作列，包含下载图标 -->
                  <el-table-column label="操作" width="160">
                    <template #default="{ row }">
                      <el-icon @click="downloadFile(row)" v-if="row.isDirectory == 0">
                        <Download />
                      </el-icon>
                      <el-icon
                        @click="viewCtws(row)"
                        v-if="row.isDirectory == 0 && row.name.endsWith('.ctws')"
                      >
                        <View />
                      </el-icon>
                    </template>
                  </el-table-column>
                  <!-- 文件大小列 -->
                  <el-table-column prop="length" label="文件大小" width="180" sortable>
                    <template #default="{ row }">
                      <span v-if="row.isDirectory != 1">{{ row.length }}&nbsp;MB</span>
                    </template>
                  </el-table-column>
                  <!-- 最后修改时间列 -->
                  <el-table-column
                    prop="lastTime"
                    label="最后修改时间"
                    sortable
                    width="180"
                  >
                    <template #default="{ row }">
                      <span>{{ row.lastTime }}</span>
                    </template>
                  </el-table-column>
                </el-table>

                <!-- 右键菜单，根据用户点击位置显示 -->
                <div
                  v-show="handlerFileDivIsShow"
                  class="handlerFile"
                  :style="{ left: positionX + 'px', top: positionY + 'px' }"
                >
                  <el-card>
                    <ul>
                      <li class="handlerLi" @click="openMoveFileDialog()">移动到</li>
                      <li class="handlerLi" @click="openCopyFileDialog()">复制到</li>
                      <li class="handlerLi" @click="openFileRenameDialog()">重命名</li>
                      <li class="handlerLi" @click="deleteFileByTableSelection()">
                        删除
                      </li>
                    </ul>
                  </el-card>
                </div>
              </div>
            </div>
          </template>
        </SplitPane>

        <!-- 文件上传列表最小化按钮 -->
        <div class="openUploadListDiv" v-show="openUploadListDivIsshow">
          <el-icon class="icon-arrow-left" @click="openUploadListDiv">
            <DArrowLeft />
          </el-icon>
        </div>

        <!-- 上传文件对话框 -->
        <el-dialog
          :title="'上传文件'"
          :model-value="uploadFileDialogVisible"
          @update:model-value="(value) => (uploadFileDialogVisible = value)"
          width="400px"
          center
        >
          <el-upload
            ref="uploadRef"
            class="upload-demo"
            drag
            :on-change="handleChange"
            :on-remove="handleRemove"
            :auto-upload="false"
            :file-list="uploadFileList"
            action="void"
            multiple
          >
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          </el-upload>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="uploadFileDialogVisible = false">取 消</el-button>
              <el-button type="primary" @click="submitUpload">确 定</el-button>
            </span>
          </template>
        </el-dialog>
        <!-- 新建文件夹对话框 -->
        <el-dialog
          title="新建文件夹"
          :model-value="addFolderDialogVisible"
          width="25%"
          center
          @update:model-value="(val) => (addFolderDialogVisible = val)"
        >
          <span>请输入文件夹名称</span>
          <br /><br />
          <el-input v-model="folderName" placeholder="最长不超过20字符"></el-input>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="addFolderDialogVisible = false">取 消</el-button>
              <el-button type="primary" @click="addFolder">确 定</el-button>
            </span>
          </template>
        </el-dialog>
        <!-- 复制或移动文件对话框 -->
        <el-dialog
          title="目标文件夹"
          :model-value="targetPathDialogVisible"
          @update:model-value="(val) => (targetPathDialogVisible = val)"
          width="25%"
          center
        >
          <span class="target-path"> 目标路径: {{ pagePath }} </span>
          <el-tree
            class="styled-tree"
            ref="ProjectTree"
            @node-click="reflush"
            :props="props"
            :load="initializeTree"
            accordion
            lazy
          >
            <template #default="{ node, data }">
              <span class="custom-tree-node">
                <span v-if="!node.expanded" class="icon-folder"></span>
                <span v-if="node.expanded" class="icon-expanded"></span>
                <!-- <span>{{ node.label }}</span> -->
                <span>{{ data.name }}</span>
              </span>
            </template>
          </el-tree>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="targetPathDialogVisible = false">取 消</el-button>
              <el-button type="primary" @click="copyFile">确 定</el-button>
            </span>
          </template>
        </el-dialog>

        <!--  文件重命名 -->
        <el-dialog
          title="文件重命名"
          :model-value="fileRenameDialogVisible"
          @update:model-value="(value) => (fileRenameDialogVisible = value)"
          width="25%"
          center
        >
          <span>请输入更改名称</span>
          <br />
          <br />
          <el-input v-model="rename" placeholder="最长不超过20字符"></el-input>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="fileRenameDialogVisible = false">取 消</el-button>
              <el-button type="primary" @click="fileRename">确 定</el-button>
            </span>
          </template>
        </el-dialog>

        <el-dialog style="height: 90vh; width: 90%" :model-value="ctwsViewVisable">
          <iframe
            v-if="ctwsViewVisable"
            :src="ctwsPath"
            style="width: 100%; height: 80vh"
          ></iframe>
        </el-dialog>

        <!-- 文件上传列表 -->
        <transition name="el-zoom-in-top">
          <el-card
            class="UploadListDiv"
            v-show="uploadListDivIsShow"
            :body-style="{ padding: '0px' }"
          >
            <div class="UploadListTitleDiv">
              &nbsp;&nbsp;&nbsp;&nbsp;文件上传列表
              <el-icon class="icon" @click="closeUploadListDiv">
                <CircleClose />
              </el-icon>
              <el-icon class="icon" @click="uploadTableFloat">
                <DArrowRight />
              </el-icon>
              <el-icon class="icon" @click="clearUploadTable">
                <Refresh />
              </el-icon>
            </div>
            <!-- border -->
            <el-table :data="uploadFileTable" height="250" style="width: 100%">
              <el-table-column prop="name" label="文件名称" width="180" />
              <el-table-column prop="size" label="文件大小" width="120" v-slot="{ row }">
                <span>{{ (row.size / (1024 * 1024)).toFixed(4) }} MB</span>
              </el-table-column>
              <el-table-column
                prop="status"
                label="状态"
                width="100"
                style="text-align: center"
                v-slot="{ row }"
              >
                <el-tag type="success" v-if="row.status == '完成'">{{
                  row.status
                }}</el-tag>
                <el-tag v-if="row.status == 'ready'">准备</el-tag>
                <el-tag
                  type="danger"
                  v-if="row.status != '完成' && row.status != 'ready'"
                  >{{ row.status }}</el-tag
                >
              </el-table-column>
              <el-table-column prop="uid" label="进度" v-slot="{ row }">
                <el-progress color="#fd6c40" :percentage="row.uid < 101 ? row.uid : 0" />
              </el-table-column>
            </el-table>
          </el-card>
        </transition>
      </div>
    </div>
  </div>
</template>

<script setup>
import useProjectStore from "@/store/modules/project";
import { Split } from "view-ui-plus";
import { ElMessageBox, ElMessage } from "element-plus";
import SplitPane from "@/components/SplitPane/splitPane.vue";
import {
  loadFolderTree,
  uploadFileByPath,
  addFolderPath,
  deleteFileByTableselection,
  copyFileByPath,
  moveFileByPath,
  fileRenameByPath,
  downLoadFileByPath,
} from "../../../api/manage/filemanage";
const paneLengthPercent = ref(20); ///滑块宽度

const projectId = useProjectStore().id; // 获取项目ID
const split = ref(0.15); // 分割面板的初始比例
const props = {
  // 树节点的属性配置
  label: "name",
  isLeaf: "leaf",
};

const resolveMap = ref({}); // 存储节点的解析函数
const currentPath = ref("/"); // 当前路径
const fileTable = ref([]); // 文件表
const currentDirectoryList = ref([]); // 当前目录列表
const currentFileList = ref([]); // 当前文件列表
const currentNode = ref(""); // 当前选中的节点
const tableSelection = ref([]); // 选中的表格行数据
const pagePath = ref("/"); // 当前显示的路径
const totalItems = computed(
  () => currentDirectoryList.value.length + currentFileList.value.length
); // 计算当前文件和目录的总数
const addFolderDialogVisible = ref(false); // 新建文件夹对话框的显示状态
const handlerFileDivIsShow = ref(false); // 右键菜单的显示状态
const positionX = ref(0); // 右键菜单的横坐标
const positionY = ref(0); // 右键菜单的纵坐标
const multipleTable = ref(null); // 表格组件的引用
const uploadFileDialogVisible = ref(false); // 控制上传文件对话框的显示
const openUploadListDivIsshow = ref(false); // 控制上传列表展开按钮的显示
const uploadListDivIsShow = ref(false); // 控制上传列表的显示
const uploadFileTable = ref([]); // 存储正在上传的文件列表
const uploadFileList = ref([]); // 存储选中的文件列表
const folderName = ref(""); // 存储要创建的新文件夹名称
const targetPathDialogVisible = ref(false); // 控制选择移动/复制文件的目标路径对话框的显示
const copyfileSroucePath = ref(""); // 存储要复制或移动的文件的源路径
const copyfileTableselection = ref([]); // 存储要复制或移动的文件选择
const handlerType = ref(""); // 存储当前操作类型：复制或移动
const fileRenameDialogVisible = ref(false); // 控制文件重命名对话框的显示
const rename = ref(""); // 存储被重命名的文件新名称
const uploadObject = ref({
  // 对象保存要上传的文件和目标路径
  file: "",
  path: "",
});
const buttons = ref([
  {
    label: "上传文件",
    type: "success",
    size: "small",
    action: openUploadDialog,
    content: '上传文件<i class="el-icon-upload el-icon--right"></i>',
  },
  {
    label: "添加文件夹",
    size: "small",
    action: () => (addFolderDialogVisible.value = true),
    content: "添加文件夹",
  },
  {
    label: "删除文件",
    size: "small",
    type: "danger",
    disabled: computed(() => tableSelection.value.length === 0),
    action: deleteFileByTableSelection,
    content: "删除文件",
  },
  {
    label: "复制文件",
    size: "small",
    type: "info",
    disabled: computed(() => tableSelection.value.length === 0),
    action: openCopyFileDialog,
    content: "复制文件",
  },
  {
    label: "移动文件",
    size: "small",
    type: "info",
    disabled: computed(() => tableSelection.value.length === 0),
    action: openMoveFileDialog,
    content: "移动文件",
  },
]);

// 更新滑块
function updatePaneLength(newLength) {
  paneLengthPercent.value = newLength;
}

// 处理点击外部的函数，用于隐藏右键菜单
const handleClickOutside = (event) => {
  handlerFileDivIsShow.value = false;
  // 移除事件监听器
  window.removeEventListener("click", handleClickOutside);
};

// 点击行时的处理函数，可以直接调用已定义的 choseCell
const choseCell = (row, column, event) => {
  multipleTable.value.toggleRowSelection(row);
};

// 右键点击行的处理函数
const rightClick = (row, column, event) => {
  handlerFileDivIsShow.value = false; // 关闭并重新打开以重置状态
  handlerFileDivIsShow.value = true;

  multipleTable.value.clearSelection(); // 清除选中状态
  choseCell(row, column, event); // 选择当前行

  event.preventDefault(); // 阻止默认的右键菜单

  positionX.value = event.clientX + window.scrollX;
  positionY.value = event.clientY + window.scrollY;

  console.log(event.clientX, event.clientY);

  // 注册点击外部事件监听器，用于关闭菜单
  window.addEventListener("click", handleClickOutside);
};
// 节点刷新函数
function reflush(data, node) {
  console.log(data, node); // 打印传入的数据和节点信息，用于调试
  currentNode.value = node; // 将当前节点设置为传入的节点，响应式地更新当前节点
  node.expanded = true; // 将节点的展开状态设置为 true，使其在 UI 上展开
  loadFolder(node, resolveMap.value[node.id]); // 调用 loadFolder 函数，传入当前节点和其对应的解析函数
}
//初始化树列表函数
function initializeTree(node, resolve) {
  console.log("测试");
  resolveMap.value[node.id] = resolve;
  if (node.level === 0) {
    // 如果是根节点
    resolve([{ name: "项目文件夹" }]); // 直接解析一个节点数组，节点名称为 "项目文件夹"
  }
}
// 树节点加载函数
function loadFolder(node, resolve) {
  resolveMap.value[node.id] = resolve; // 在 resolveMap 中存储当前节点的解析函数，以便后续使用
  if (node.level >= 1) {
    // 检查节点的层级，若大于或等于1，则进行路径构建
    let path = node.data.name; // 检查节点的层级，若大于或等于1，则进行路径构建
    let currentNode = node;
    while (currentNode.parent != undefined) {
      // 递归遍历父节点，直到无更高层级的父节点
      console.log(currentNode.parent);
      path = `${currentNode.parent.data.name}/${path}`; // 将父节点名称加到路径前，构建完整路径
      currentNode = currentNode.parent; // 向上移至父节点，继续构建路径
    }
    console.log(path); // 打印构建的路径，用于调试
    pagePath.value = path.includes("/") ? `/${path.split("/").slice(1).join("/")}` : "";
    currentPath.value = projectId + pagePath.value; // 构建最终路径，并存储
    console.log(currentPath.value); // 打印最终路径，用于调试
    loadFolderTree({ path: currentPath.value })
      .then((res) => {
        currentDirectoryList.value = res.directoryList; // 更新响应式变量，存储目录列表
        currentFileList.value = res.fileList; // 更新响应式变量，存储文件列表
        fileTable.value = [...currentDirectoryList.value, ...currentFileList.value]; // 合并目录和文件列表，更新文件表
        const directoryArry = currentDirectoryList.value.map((directory) => ({
          name: directory.name,
        })); // 将目录列表转换为树控件能接受的格式
        console.log(fileTable.value);
        setTimeout(() => resolve(directoryArry), 500); // 延迟 500ms 后，调用 resolve 函数，更新树节点
      })
      .catch((err) => console.error(err));
  }
}

// 打开上传文件对话框的显示逻辑
function openUploadDialog() {
  if (pagePath.value == "/") {
    ElMessage.info("请选择文件夹路径");
  } else {
    uploadFileDialogVisible.value = true;
  }
}

// 打开复制文件的对话框逻辑
function openCopyFileDialog() {
  handlerType.value = "copy";
  targetPathDialogVisible.value = true;
  copyfileSroucePath.value = currentPath.value;
  copyfileTableselection.value = tableSelection.value;
}

// 打开移动文件的对话框逻辑
function openMoveFileDialog() {
  handlerType.value = "move";
  targetPathDialogVisible.value = true;
  copyfileSroucePath.value = currentPath.value;
  copyfileTableselection.value = tableSelection.value;
}
// 打开重命名文件的对话框逻辑
function openFileRenameDialog() {
  console.log(tableSelection.value[0]);
  if (tableSelection.value[0]["isDirectory"] !== 1) {
    // 如果不是目录，删除文件名中的扩展名部分
    let fileName = tableSelection.value[0]["name"];
    rename.value = fileName.substring(0, fileName.lastIndexOf("."));
  } else {
    // 如果是目录，直接使用目录名
    rename.value = tableSelection.value[0]["name"];
  }
  fileRenameDialogVisible.value = true;
}

// 当表格选择改变时的处理函数
function handleSelectionChange(val) {
  tableSelection.value = val;
  console.log(tableSelection.value);
}
// 关闭上传列表部分的函数
function closeUploadListDiv() {
  uploadListDivIsShow.value = false;
}
// 让上传表格浮动，仅显示扩展按钮的函数
function uploadTableFloat() {
  uploadListDivIsShow.value = false;
  openUploadListDivIsshow.value = true;
}
// 清空上传表格的函数
function clearUploadTable() {
  uploadFileTable.value = [];
}
// 文件选择变更时的事件处理器
function handleChange(file, fileList) {
  uploadFileList.value = fileList;
}
// 移除文件时的事件处理器
function handleRemove(file, fileList) {
  uploadFileList.value = fileList;
}

// 打开上传列表窗口的函数
function openUploadListDiv() {
  uploadListDivIsShow.value = true;
  openUploadListDivIsshow.value = false;
}

// 提交上传的函数
function submitUpload() {
  // 提交上传任务
  if (uploadFileList.value.length === 0) {
    ElMessage({
      type: "info",
      message: "未选择文件",
    });
    return;
  }
  if (!uploadListDivIsShow.value) {
    uploadListDivIsShow.value = true;
  }
  uploadFileTable.value.push(...uploadFileList.value);
  uploadFile(0, uploadFileList.value)
    .then(() => {
      reflush(null, currentNode.value); // 所有文件处理完毕后调用
    })
    .catch((error) => {
      reflush(null, currentNode.value);
      console.log("发生错误，未能完成所有上传");
    })
    .finally(() => {
      uploadFileDialogVisible.value = false;
      uploadFileList.value = [];
    });
}

// 删除选中的文件或目录
function deleteFileByTableSelection() {
  ElMessageBox.confirm("此操作将永久删除文件及文件夹下所有内容, 是否继续?", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      deleteFileByTableselection({
        selection: tableSelection.value,
        path: currentPath.value,
      })
        .then((res) => {
          reflush(null, currentNode.value);
        })
        .catch((err) => {
          console.error("请求失败:", err);
        });
    })
    .catch(() => {
      ElMessage.info("已取消删除");
    });
}

// 上传文件的具体实现函数
function uploadFile(i, fileList) {
  // 如果所有文件都已处理，返回一个立即解决的Promise
  if (i >= fileList.length) {
    return Promise.resolve();
  }
  return new Promise((resolve, reject) => {
    const file = fileList[i];
    uploadObject.value.file = file["raw"];
    uploadObject.value.path = currentPath.value;
    let currentProfileIndex = uploadFileTable.value.findIndex(
      (profile) => profile === file
    );

    uploadFileByPath(uploadObject.value, (progressEvent) => {
      const progress = Math.floor((progressEvent.loaded / progressEvent.total) * 100);
      uploadFileTable.value[currentProfileIndex].uid = progress;
    })
      .then((response) => {
        console.log("上传成功", response);
        if (response.code != 200) {
          uploadFileTable.value[currentProfileIndex].status = response;
        } else {
          uploadFileTable.value[currentProfileIndex].status = "完成";
        }
        // 递归调用处理下一个文件，并将当前的Promise解决
        uploadFile(i + 1, fileList)
          .then(resolve)
          .catch(reject);
      })
      .catch((error) => {
        uploadFileTable.value[currentProfileIndex].status = "失败";
        console.error("上传失败", error);
        reject(error); // 发生错误时拒绝当前的Promise
      });
  });
}

// 添加文件夹的函数
function addFolder() {
  if (currentPath.value == "/") {
    ElMessage({
      type: "info",
      message: "请选择文件夹路径",
    });
  } else {
    if (folderName.value == "") {
      ElMessage({
        type: "info",
        message: "文件夹名不能为空",
      });
    } else {
      addFolderPath({
        path: currentPath.value,
        folderName: folderName.value,
      })
        .then((res) => {
          addFolderDialogVisible.value = false;
          reflush(null, currentNode.value);
        })
        .catch((error) => {
          ElMessage.error("请求失败: " + error.message);
        });
    }
  }
}

// 执行文件的拷贝或移动操作的函数
function copyFile() {
  let str = JSON.stringify(currentPath.value); // 将当前路径转换为字符串
  let target = false; // 初始化标志，用于检测是否存在无效的目标路径选择
  copyfileTableselection.value.forEach((element) => {
    if (str.includes(copyfileSroucePath.value + "/" + element.name)) {
      target = true; // 如果目标路径是源路径的子路径，则设置标志为真
    }
  });
  if (target) {
    ElMessage.warning("选择中有文件夹是源文件夹的子文件夹"); // 警告用户选择了无效的目标文件夹
  } else {
    switch (handlerType.value) {
      case "copy": // 如果操作类型是复制
        copyFileByPath({
          files: copyfileTableselection.value,
          sroucePath: copyfileSroucePath.value,
          targetPath: currentPath.value,
        }).then((res) => {
          targetPathDialogVisible.value = false;
          // 假设您有一些方法来处理响应
          reflush(null, currentNode.value);
        });
        break;
      case "move": // 如果操作类型是移动
        moveFileByPath({
          files: copyfileTableselection.value,
          sroucePath: copyfileSroucePath.value,
          targetPath: currentPath.value,
        }).then((res) => {
          targetPathDialogVisible.value = false;
          // 假设您有一些方法来处理响应
          reflush(null, currentNode.value);
        });
        break;
      default:
        break;
    }
  }
}

// 文件重命名的函数
function fileRename() {
  fileRenameByPath({
    fileName: tableSelection.value[0].name, // 访问响应式变量的值
    path: currentPath.value,
    rename: rename.value,
  })
    .then((res) => {
      fileRenameDialogVisible.value = false;
      rename.value = "";
      reflush(null, currentNode.value);
    })
    .catch((error) => {
      console.error("请求失败:", error);
    });
}
// 下载文件
function downloadFile(row) {
  const fileName = row["name"];
  const filePath = currentPath.value;
  downLoadFileByPath({
    fileName: fileName,
    filePath: filePath,
  })
    .then((response) => {
      // 创建Blob链接下载文件
      const url = window.URL.createObjectURL(new Blob([response]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", fileName); // 设置下载文件名
      document.body.appendChild(link);
      link.click(); // 触发下载

      // 清理DOM和释放Blob URL
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
    })
    .catch((error) => {
      console.error("Download error:", error);
    });
}
import { nextTick } from "vue";
const ctwsPath = ref("");
const ctwsViewVisable = ref(false);
//预览Ctws文件
const viewCtws = (row) => {
  ctwsViewVisable.value = false; // 先设置为 false
  console.log(ctwsViewVisable.value);
  const fileName = row["name"];
  const filePath = currentPath.value;
  downLoadFileByPath({
    fileName: fileName,
    filePath: filePath,
  })
    .then((response) => {
      // 创建Blob链接下载文件
      const url = window.URL.createObjectURL(new Blob([response]));
      console.log(url);
      ctwsPath.value = `${
        import.meta.env.VITE_APP_EVS_SCENE_PATH
      }evsOnline/index.html?path=${url}`;
      console.log(ctwsPath.value);
      nextTick(() => {
        ctwsViewVisable.value = true; // 然后再设置为 true
      });
    })
    .catch((error) => {});
};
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
:deep(.el-card__body) {
  padding: 0px !important;
}

// .demo-split {

// }

.demo-split-pane {
  padding: 10px;
  font-size: 20px;
  min-height: 100px;
  /* 或足够的高度 */
  width: 100%;
  /* 确保宽度被正确设置 */
}

.icon-folder {
  display: inline-block;
  /* 确保可以设置宽度和高度 */
  width: 20px;
  /* 根据背景图像的实际纵横比调整 */
  height: 20px;
  /* 设置一个固定的高度 */
  background-image: url(../../../assets/images/ico/24gl-folderMinus.png);
  background-repeat: no-repeat;
  background-position: center;
  background-size: contain;
  /* 保持图像原始比例 */
  vertical-align: middle;
  /* 与文本垂直对齐 */
}

/* 注意 Element Plus 中可能不再使用 `expanded` 这个类，需要确认实际使用的类名 */
.icon-expanded {
  display: inline-block;
  /* 确保可以设置宽度和高度 */
  width: 20px;
  /* 根据背景图像的实际纵横比调整 */
  height: 20px;
  /* 设置一个固定的高度 */
  background-image: url(../../../assets/images/ico/24gl-folderOpen.png);
  background-repeat: no-repeat;
  background-position: center;
  background-size: contain;
  /* 保持图像原始比例 */
  vertical-align: middle;
  /* 与文本垂直对齐 */
}

/* .demo-split-pane .el-tree-node__label {
    margin-left: 8px;
    font-size: 14px;
    line-height: 14px;
} */

/* 确保这些属性应用到正确的元素 */
/* .demo-split-pane .el-tree-node__content>.el-tree-node__expand-icon {
    width: 21px;
    height: 21px;
    color: rgb(255, 166, 0);
} */

.handleCard {
  width: 96%;
  margin-left: 2%;
  height: 42px;
}

.InfoDiv {
  color: hsla(242, 91%, 8%, 0.5);
  font-size: 14px;
  line-height: 40px;
  margin-top: 10px;
  background: rgba(0, 0, 0, 0.03);
  width: 96%;
  height: 40px;
  margin-left: 2%;
}

.handlerFile {
  position: fixed;
  z-index: 1000;
  height: auto;
  width: 110px;
}

.handlerLi {
  cursor: pointer;
  padding-left: 10px;
  padding-top: 5px;
  font-size: 14px;
  list-style-type: none;
}

.handlerLi:hover {
  background-color: #fd6c40;
}

.fileInfoItem:hover {
  color: #fd6c40;
}

.UploadListDiv {
  position: absolute;
  border-radius: 20px;
  right: 20px;
  bottom: 30px;
  width: 600px;
  height: 300px;
  z-index: 9999;
}

.UploadListTitleDiv {
  font-size: 16px;
  line-height: 35px;
  color: white;
  height: 35px;
  background: linear-gradient(90deg, #fd6c40 0%, #fd8f40 100%);
  width: 100%;
}

.icon {
  float: right;
  padding-top: 15px;
  margin-right: 10px;
  cursor: pointer;
}

.icon:hover {
  color: coral;
}

.openUploadListDiv {
  padding-left: 5px;
  font-size: 16px;
  width: 32px;
  border-radius: 13px;
  height: 25px;
  color: white;
  position: absolute;
  background: #fd6c40;
  right: 2px;
  bottom: 300px;
  z-index: 99;
}

.icon-arrow-left {
  float: right;
  padding-top: 10px;
  margin-right: 10px;
  cursor: pointer;
}

.icon-arrow-left:hover {
  color: coral;
}

.item-count {
  float: right;
  margin-right: 30px;
}

.styled-table {
  width: 96%;
  margin-left: 2%;
  font-size: 16px;
  cursor: pointer;
  z-index: 900;
}

.target-path {
  margin-bottom: 40px;
  font-size: 14px;
  color: hsla(242, 91%, 8%, 0.5);
}

.styled-tree {
  font-size: 16px;
}

.styled-tree :deep(.el-tree-node__expand-icon) {
  display: none !important;
}
</style>
