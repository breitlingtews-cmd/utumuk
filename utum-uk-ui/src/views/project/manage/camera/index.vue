<template>
  <div class="base-container-out">
    <div class="base-container-in">

      <el-dialog
          :title="
          newCameraFromType === 'add' ? '添加摄像头' : '编辑摄像头'"
          @close="handleCloseGroupDialog"
          class="new-camara-dialog"
          v-model="newCameraDialogFormVisible"
          :lock-scroll="false"
          draggable
          center align-center
          destroy-on-close
          width="420px">
        <el-form
            label-width="110px"
            :inline="true"
            :model="newCamera"
            ref="drillingRigGroupRef"
            :rules="cameraRules"
        >
          <el-form-item label="摄像机名称" prop="cameraName">
            <el-input
                v-model="newCamera.cameraName"

                style="width: 200px"
            ></el-input>
          </el-form-item>
          <el-form-item label="厂商名称" prop="manufacturer">
            <el-input
                v-model="newCamera.manufacturer"

                style="width: 200px"
            ></el-input>
          </el-form-item>

          <el-form-item label="相机型号" prop="cameraType">
            <el-input
                style="width: 200px"
                v-model="newCamera.cameraType"
            ></el-input>
          </el-form-item>

          <el-form-item label="flv流地址" prop="rtspAddr">
            <el-input
                type="textarea"
                style="width: 200px"
                v-model="newCamera.rtspAddr"
            ></el-input>
          </el-form-item>
        </el-form>

        <template #footer>
          <el-button
              @click="newCameraDialogFormVisible = false">取 消
          </el-button>
          <el-button
              type="primary"
              @click="createdCamera">确 定
          </el-button>
        </template>

      </el-dialog>

      <div class="content-rig">
        <div class="content-left">
          <div class="left-title">
            <span>摄像头列表</span>
            <div class="camara-options">
              <el-tooltip
                  class="item"
                  effect="dark"
                  content="删除摄像头"
                  placement="top">
                <i @click="deleteCamera"
                   class="el-icon-my-delete"
                ></i>
              </el-tooltip>
              <el-tooltip
                  class="item"
                  effect="dark"
                  content="编辑摄像头"
                  placement="top">
                <i
                    @click="editCamera"
                    class="el-icon-my-edit"
                ></i>
              </el-tooltip>
            </div>

          </div>
          <div class="add-rig-div" @click="handleAddCamera"></div>
          <div class="rig-group-list">
            <el-menu
                class="my-el-menu"
                @select="handleSelect"
                :default-active="activeIndex">
              <el-menu-item
                  class="el-menu-item-style"
                  :index="newCamera.id"
                  v-for="newCamera in newCameraList"
                  :key="newCamera.id"
              >
                <div>{{ newCamera.cameraName }}</div>
              </el-menu-item>
            </el-menu>
          </div>
        </div>
        <div class="content-right">
          <div class="multipleCamera">
            <Waterfall :list="newCameraList" backgroundColor="C2553423" :gutter="25"   :breakpoints="breakpoints" >
              <template #item="{ item, url, index }">
                <div class="video-flv-container" v-if="camarashow">
                  <div style="height: 10%;width:100%">
                    <span>摄像头:{{ item.cameraName }}</span>
                  </div>
                  <div v-if="item.cameraName === ''" style="height: 90%;width: 100%">
                    <img
                        src="@/assets/images/videobg.jpeg"

                        style="width: 100%;height: 90% "/>
                  </div>
                  <div v-if="item.cameraName !== ''" style="height: 90%;width: 100%">
                  <VideoCompent
                      style="height: 100%;width: 100%"
                      :id="item.id"
                      :flvUrl="item.rtspAddr"
                  ></VideoCompent>
                  </div>
                </div>

              </template>
            </Waterfall>
<!--            <VideoCompent-->
<!--                :flvUrl="'https://rtmp02open.ys7.com:9188/v3/openlive/FC8253008_1_1.flv?expire=1767585765&id=797797578618970112&t=d3fc131085d35ef0099f4245a154b1bd1e57d4d5ea7cb8df0781396e73233b4c&ev=100'"-->
<!--            ></VideoCompent>-->

<!--                 <div-->
<!--                class="cameraTarget"-->
<!--                :style="{-->
<!--                  width: camerWidth,-->
<!--                  height: camerHeight,-->
<!--                  borderColor: cuurenCilck === index ? '#24ff80' : '#b6b6b6',-->
<!--                }"-->
<!--                v-for="(item, index) in camerNum"-->
<!--                :key="index"-->
<!--                @click="cuurenCilck = index">-->
<!--              <img-->
<!--                  src="@/assets/images/videobg.jpeg"-->
<!--                  v-if="item.cameraName === ''"-->
<!--                  style="width: 100%"/>-->
<!--              <VideoCompent-->
<!--                  :id="item.id"-->
<!--                  v-if="item.cameraName !== ''"-->
<!--                  :flvUrl="item.rtspAddr"-->
<!--              ></VideoCompent>-->
<!--            </div>-->
          </div>
          <div class="top-content">
            <div>
<!--              <el-button-->
<!--                  class="open-current"-->
<!--                  type="primary" @click="opencuurent()">播放当前-->
<!--              </el-button>-->
            </div>
            <div>
              <!--              <el-radio-group-->
              <!--                  v-model="cameraModel"-->
              <!--                  @change="handleCheckAllChange">-->
              <!--                <el-radio-button class="el-radio-button-item" label="A">1 x 1</el-radio-button>-->
              <!--                <el-radio-button class="el-radio-button-item" label="B">2 x 2</el-radio-button>-->
              <!--                <el-radio-button class="el-radio-button-item" label="C">3 x 3</el-radio-button>-->
              <!--              </el-radio-group>-->
              <pagination
                  v-show="totalNum > 0"
                  :total="totalNum"
                  v-model:page="currentPage"
                  v-model:limit="pageSize"
                  @pagination="fetchData"/>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import useProjectStore from "@/store/modules/project.js";
import VideoCompent from "@/components/VideoCompent";
import {ElMessage, ElMessageBox} from "element-plus";
import {addUkCamera, getUkCameraList, removeUkCamera,editUkCamera} from "@/api/project/manage/camera.js";
import { LazyImg, Waterfall } from 'vue-waterfall-plugin-next'
import 'vue-waterfall-plugin-next/dist/style.css'
const {proxy} = getCurrentInstance()
const projectId = computed(() => useProjectStore().id)
const breakpoints =ref({
  1800:{rowPerView:3},
  1500:{rowPerView:4},
  1200:{rowPerView:3},
  800:{rowPerView:2},
  500:{rowPerView:1}
})

const newCameraFromType = ref('add')
const newDrillingRigFromType = ref('add')

const newCameraDialogFormVisible = ref(false)
const drillingRigGroupRef = ref(null)
const newDrillingRigRef = ref(null)
const newCamera = ref({})
const newDrillingRig = ref({})
const newCameraList = ref([])
const tableData = ref([])


const camerWidth = ref('49%')
const camerHeight = ref('49%')
const camerNum = ref([])
const cuurenCilck = ref(0)
const cameraModel = ref('A')

const cameraRules = {
  cameraName: [
    {required: true, message: '请输入摄像机名称', trigger: 'blur'}
  ],
  rtspAddr: [
    {required: true, message: '请输入摄像机流地址', trigger: 'blur'}
  ],

}

const activeIndex = ref('')
const selectedIds = ref([])
const currentPage = ref(1)
const pageSize = ref(6)
const totalNum = ref(0)
const lastAddRigGroup = ref({})
const lastEditRig = ref({})
const camarashow = ref(false)
onMounted(async () => {
 await fetchData()
})

const fetchData =async () => {
  if (!projectId.value) {
    return;
  }
 await fetchUkCameraList();
}

const handleSelect = (index, indexPath) => {
  // 重新查询钻机列表
  activeIndex.value = index
}

const fetchUkCameraList = async (selectGroupId) => {
  camarashow.value = false
 let res = await getUkCameraList({belongProjectId: projectId.value,pageNum: currentPage.value,pageSize: pageSize.value})

 if (res.code === 200) {
     newCameraList.value = res.rows
     totalNum.value = res.total
     if (newCameraList.value.length > 0) {
        if (selectGroupId) {
             activeIndex.value = selectGroupId;
           } else {
             activeIndex.value = newCameraList.value[0].id
           }
       } else {
           //钻机列表也清空
           tableData.value = []
           totalNum.value = 0
           activeIndex.value = ''
         }
     }
  camarashow.value = true
  initCamaraNum()

}


const deleteCamera = () => {
  if (!activeIndex.value) {
    ElMessage.warning('请先选择摄像头')
    return
  }
  ElMessageBox.confirm('此操作将删除该摄像头, 是否继续?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 删除钻机
    removeUkCamera(activeIndex.value).then((res) => {
      if (res.code === 200) {
        ElMessage({
          type: 'success',
          message: '删除成功!'
        });
        // 重新查询钻机班组列表
        fetchUkCameraList()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {
    ElMessage({
      type: 'info',
      message: '取消删除'
    });
  });
}

function editCamera(){
  if (!activeIndex.value) {
    ElMessage.warning('请先选择摄像头')
  }  else {
    console.log('摄像头id:',activeIndex.value)
    newCameraFromType.value = 'edit'
    newCameraDialogFormVisible.value = true
    //筛选出newCameraList中id为activeIndex.value的元素
    newCamera.value = newCameraList.value.filter((item) => {
      return item.id === activeIndex.value
    })[0]

    // newCamera.value = newCameraList.value.filter((item) => {item.id === activeIndex.value})[0]
  }
}


const handleAddCamera = () => {
  newCameraFromType.value = 'add'
  newCameraDialogFormVisible.value = true
  newCamera.value = JSON.parse(JSON.stringify(lastAddRigGroup.value))
  // newDrillingRigGroup.value = {}
}

const handleEditCamera = () => {
  newCameraFromType.value = 'edit'
  newCameraDialogFormVisible.value = true
  // newCamera.value = JSON.parse(JSON.stringify(lastAddRigGroup.value))
  // newDrillingRigGroup.value = {}
}

const createdCamera = () => {
  if (!projectId.value) {
    return;
  }
  drillingRigGroupRef.value.validate((valid) => {
    if (valid) {
      // 关闭弹窗
      newCameraDialogFormVisible.value = false
      if (newCameraFromType.value === 'add') {
  
        addUkCamera({
          ...newCamera.value,
          belongProjectId: projectId.value,
        }).then((res) => {
          if (res.code === 200) {
            ElMessage.success("新增摄像头成功")
            fetchUkCameraList(activeIndex.value)
          }
        });
      } else if (newCameraFromType.value === 'edit') {
        // 编辑摄像头
        editUkCamera(newCamera.value).then((res) => {
          if (res.code === 200) {
            ElMessage.success("修改摄像头成功")
            fetchUkCameraList(activeIndex.value)
          }
        });
      }

    }
  });
}


const handleSelectionChange = (data) => {
  // 使用 map() 方法从每个对象中提取 id，并更新 selectedIds 的值
  selectedIds.value = data.map(item => item.id);
}


const handleSizeChange = (newSize) => {
  pageSize.value = newSize
  currentPage.value = 1

}


const resetForm = () => {
  if (newDrillingRigFromType.value === 'add') {
    newDrillingRig.value = {drillingRigTeam: newCamera.value?.teamName}
    console.log('newDrillingRig.value', newDrillingRig.value)
  } else {
    newDrillingRig.value = JSON.parse(JSON.stringify(lastEditRig.value))
  }
}

function handleCloseGroupDialog() {
  if (newCameraFromType.value === 'add') {
    lastAddRigGroup.value = JSON.parse(JSON.stringify(newCamera.value))
  }
}


function handleCheckAllChange(val) {
  switch (val) {

    case "A":
      camerWidth.value = "80%"
      camerHeight.value = "80%"
      creatCamerNum(1)
      break;
    case "B":
      camerWidth.value = "40%"
      camerHeight.value = "40%"
      creatCamerNum(4)
      break;
    case "C":
      camerWidth.value = "26%"
      camerHeight.value = "26%"
      creatCamerNum(9)
      break;

    default:
      break;
  }
}

function creatCamerNum(num) {
  camerNum.value = []
  // let camera = {
  //   id: -1,
  //   cameraName: "",
  //   manufacturer: "",
  //   cameraType: "",
  //   rtspAddr: ""
  // }
    for (let index = 0; index < newCameraList.value.length; index++) {
      // newCameraList.value[i]
      let a = newCameraList.value[index]
      console.log('creatCamerNum',a)
      camerNum.value.push(JSON.parse(JSON.stringify(a)))
    }
  // camerNum.value = JSON.parse(JSON.stringify(camerNum))
  console.log('camerNum.value', camerNum.value)
}

function initCamaraNum(){
  camerNum.value = []
  // let camera = {
  //   id: -1,
  //   cameraName: "",
  //   manufacturer: "",
  //   cameraType: "",
  //   rtspAddr: ""
  // }
  for (let index = 0; index < newCameraList.value.length; index++) {
    // newCameraList.value[i]
    let a = newCameraList.value[index]
    console.log('creatCamerNum',a)
    camerNum.value.push(JSON.parse(JSON.stringify(a)))
  }
  // camerNum.value = JSON.parse(JSON.stringify(camerNum))
  console.log('camerNum.value', camerNum.value)
}

function opencuurent(){

}
</script>

<style lang="scss" scoped>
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

.content-rig {
  display: flex;
  width: 100%;
  height: calc(100%);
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
    height: 86px;
    margin-top: 15px;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 5px;
    border-bottom: 1px solid #f5f5f5;
    font-size: 16px;
    font-weight: 700;
    color: #353535;
  }
}

.camara-options{
  width: 100%;
  display: flex;
  flex-direction: row;
  justify-content: space-around;
  align-items: center;
}

.content-right {
  display: flex;
  flex-direction: column;
  width: calc(100% - 155px);
  height: 100%;
  min-height: 400px;
  position: relative;
  //background-color: black;
}

.top-content {
  display: flex;
  justify-content: space-between;
  padding: 5px;
}


.right-icon {
  display: flex;
  align-self: flex-end; /* 将图标推向容器的右侧 */
  justify-content: space-between;
  //height: 46px;
  //margin-right: 18px;
  //margin-top: 20px;
  padding: 20px;
}

.icon-div {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  text-align: center;

  width: 84px;
  height: 46px;
  font-size: 8px;
  font-weight: 500;
  color: #353535;
  line-height: 9px;
  -webkit-background-clip: text;
}

.icon-div i {
  height: 30px;
}

.uk_pagination_table {
  //margin-top: 20px;
  width: 100%;
  height: 100%;
  overflow: auto;
}

.uk_pagination {
  position: absolute;
  bottom: 0;
  right: 10px;
  width: 280px;
  height: 60px;
}



.add-rig-div {
  margin-top: 10px;
  width: 134px;
  height: 70px;
  background: url(../../../../assets/images/projectPage/add-camera.png) center no-repeat;
  border-radius: 4px 4px 4px 4px;
  opacity: 1;
  border: 1px solid #e6e6e6;
  cursor: pointer;
}

.my-el-menu {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: center;
  margin-top: 20px;
  border-right: none;
}

.my-el-menu .is-active {
  background: linear-gradient(90deg, #fd6c40 0%, #fd8f40 100%);
  box-shadow: inset 0px 4px 4px 0px #ffa78c;
  border-radius: 2px 2px 2px 2px;
  opacity: 1;
  color: #fff !important;
}

.el-menu-item-style {
  display: flex;
  justify-content: center;
  width: 92px;
  height: 26px;
  font-size: 14px;
  font-weight: 500;
  color: rgba(53, 53, 53, .7);
}

.multipleCamera {
  background: #f5f5f5;
  height: calc(100% - 30px - 30px);
  //margin-top: 15px;
  flex-wrap: wrap;
  display: flex;
  justify-content: space-around;
  align-content: space-around;
  flex-direction: row;
}

.cameraTarget {
  margin-top: 3px;
  border-style: solid;
  border-width: 3px;
  height: 100%;
  border-color: rgb(185, 182, 182);
}

.video-flv-container{
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}


:deep(.new-camara-dialog){
  border-radius: 12px;
}
</style>
