<template>
  <!--  <div class="container">
      <div class="content-container">-->
  <div class="base-container-out">
    <div class="base-container-in">
      <!--      <div class="content-title">
              钻孔数据
            </div>-->
      <div class="content-top">
        <div class="left-search">
          <div class="search-item">
            <span>钻孔编号</span>
            <el-input
                v-model="queryParams.boreholeCode"
                placeholder="搜索钻孔编号"
                style="width: 200px"
                clearable
            ></el-input>
          </div>
          <div class="search-item">
            <span>钻孔状态</span>
            <el-select
                v-model="queryParams.boreStatus"
                placeholder="请选择"

                clearable

            >
              <el-option
                  v-for="item in borehole_status"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
              >
              </el-option>
            </el-select>
          </div>
          <div class="search-item">
            <span>钻孔类型</span>
            <el-select
                v-model="queryParams.boreType"
                placeholder="请选择"

                clearable
            >
              <el-option
                  v-for="item in borehole_type"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
              >
              </el-option>
            </el-select>
          </div>
        </div>
        <div class="order-search">
          <span class="order-item" @click="orderByDefault">综合排序</span>
          <span class="order-item" @click="orderByBoreholeCode">按钻孔编号排序</span>
        </div>
      </div>
      <div class="content-bottom">
        <div class="bore-info" v-show="!showDetail">
          <div>共计{{ totalNum }}个钻孔</div>
          <div class="bore-list">
            <div class="bore-item" v-for="item in boreholeList">
              <el-card shadow="hover">
                <div class="top">
                  <span>{{ item.boreholeCode }}</span>
                  <el-tag :type="getTagType(item.boreStatus)">
                    <span>{{ getStatusText(item.boreStatus) }}</span>
                  </el-tag>
                </div>
                <div class="bottom">
                  <div class="bottom-pos">
                    <el-icon>
                      <Location/>
                    </el-icon>
                    <span>{{ item.coordinateE }}</span>
                    <span> {{ item.coordinateN }}</span>
                  </div>
                  <div class="operate-text">
                    <span style="color: #ff8f33" @click="locate(item)">定位</span>
                    <span style="color: #67c23a" @click="switchDetail(item)">详情</span>
                  </div>

                </div>

              </el-card>
            </div>
          </div>

          <div class="my-pagination" style="padding-bottom: 15px">
            <!--            <el-pagination
                            @size-change="handleSizeChange"
                            @current-change="handleCurrentChange"
                            :current-page.sync="queryParams.pageNum"
                            :page-sizes="[10, 15, 20, 30]"
                            :page-size.sync="queryParams.pageSize"
                            layout="prev, pager, next,sizes"
                            :total="totalNum"
                            :pager-count="5"
                        >
                        </el-pagination>-->
            <pagination
                :pagerCount="3"
                v-show="totalNum > 0"
                :total="totalNum"
                v-model:page="queryParams.pageNum"
                v-model:limit="queryParams.pageSize"
                layout="sizes, prev, pager, next"
                @pagination="fetchBoreholeList"/>
          </div>
        </div>
        <div class="detail-info" v-show="showDetail">
          <div class="back-button" @click="showDetail=false">
            <el-icon size="20">
              <Back/>
            </el-icon>
            <span>
              返回列表
            </span>

          </div>
          <div class="info-component">
            <component :is="currentComponent" :boreholeId="boreholeId"></component>
          </div>
          <div class="bore-info-switch">
            <el-radio-group id="switch-bore-info"  class="bore-info-switch-radio-group" v-model="selectRadio" v-if="!isStaticBore" size="small">
              <el-radio-button label="钻孔信息" value="钻孔信息"/>
              <el-radio-button label="开孔记录" value="开孔记录"/>
              <el-radio-button label="回次记录" value="回次记录"/>
              <el-radio-button label="回次照片" value="回次照片"/>
              <el-radio-button label="地层描述" value="地层描述"/>
              <el-radio-button label="原位试验" value="原位试验"/>
              <el-radio-button label="取样记录" value="取样记录"/>
              <el-radio-button label="地下水记录" value="地下水记录"/>
              <el-radio-button label="终孔记录" value="终孔记录"/>
            </el-radio-group>
            <el-radio-group v-model="selectRadio" v-else size="small">
              <el-radio-button label="钻孔信息" value="钻孔信息"/>
              <el-radio-button label="开孔记录" value="开孔记录"/>
              <el-radio-button label="静探数据" value="静探数据"/>
              <el-radio-button label="终孔记录" value="终孔记录"/>
            </el-radio-group>
          </div>
        </div>
        <div class="map-container">
          <drilling-map :boreholeId="locateId" :extraAttr="extraAttr" @click_borehole="handleClickBore"></drilling-map>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import useProjectStore from "@/store/modules/project.js";
import {Back, Location} from "@element-plus/icons-vue";
import BoreInfo from '@/views/project/field/drillingdata/component/boreinfo';
import GroundwaterRecord from '@/views/project/field/drillingdata/component/waterlevel';
import FinalHoleRecord from '@/views/project/field/drillingdata/component/endinginfo';
import OpenHole from '@/views/project/field/drillingdata/component/openhole';
import RoundTrip from '@/views/project/field/drillingdata/component/roundtrip';
import RoundTripImage from '@/views/project/field/drillingdata/component/roundtripimage';
import StratumDescription from '@/views/project/field/drillingdata/component/stratumdescription';
import InsituTest from '@/views/project/field/drillingdata/component/insitutest';
import Sampling from '@/views/project/field/drillingdata/component/sampling';
import DrillingMap from '@/views/project/field/drillingdata/component/drillingmap';
import {getBoreHoleListQuery, getZkDesign} from "@/api/project/drillingdata.js";
import StaticExploration from '@/views/project/field/drillingdata/component/staticexploration';
import {getConfigKey} from "@/api/manage/system/config";

const selectRadio = ref('钻孔信息')
const {proxy} = getCurrentInstance()
const projectId = computed(() => useProjectStore().id)
// const projectId = ref(1)
const boreholeId = ref('')
const locateId = ref('')
const currentComponent = ref(BoreInfo)
const extraAttr = ref()
const componentsMap = {
  '钻孔信息': BoreInfo,
  '开孔记录': OpenHole,
  '回次记录': RoundTrip,
  '回次照片': RoundTripImage,
  '静探数据': StaticExploration,
  '地层描述': StratumDescription,
  '原位试验': InsituTest,
  '取样记录': Sampling,
  '地下水记录': GroundwaterRecord,
  '终孔记录': FinalHoleRecord
}


const {
  borehole_type,
  borehole_status,
} = proxy.useDict("borehole_type", "borehole_status")
const boreholeList = ref([])
const totalNum = ref(0)
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  boreholeCode: "",
  boreStatus: "",
  boreType: "",
  orderBy: ""
})
const showDetail = ref(false)
onMounted(() => {
  fetchData()

  const scrollContainer = document.querySelector(".bore-info-switch-radio-group");
  scrollContainer.addEventListener("wheel", (evt) => {
    evt.preventDefault();
    scrollContainer.scrollLeft += evt.deltaY;
  });
})

watch(selectRadio, (newVal) => {
  currentComponent.value = componentsMap[newVal] || BoreInfo // 如果查找失败，默认回到BoreInfo
})
const fetchData = () => {
  if (!projectId.value) {
    return;
  }
  fetchBoreholeList()
}

const fetchBoreholeList = () => {
  if (!projectId.value) {
    return;
  }
  console.log(queryParams.value)
  getBoreHoleListQuery(projectId.value, queryParams.value).then((res) => {
    if (res.code === 200) {
      boreholeList.value = res.rows
      totalNum.value = res.total
    }
  })
}

// 使用 watchEffect 来自动侦听 queryParams 的变化
watchEffect(() => {
  fetchBoreholeList();
});


const handleSizeChange = (newSize) => {
  queryParams.value.pageSize = newSize
  queryParams.value.currentPage = 1
  fetchBoreholeList()
}
const handleCurrentChange = (newPage) => {
  queryParams.value.pageNum = newPage
  fetchBoreholeList()
}

const getTagType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'primary',
    2: 'warning',
    3: 'success'
  }
  return typeMap[status] || 'info'; // 默认为 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    0: '未开始',
    1: '进行中',
    2: '审核中',
    3: '已完成'
  }
  return statusMap[status] || '未开始'
}

const isStaticBore = ref(false)
const switchDetail = (item) => {
  selectRadio.value = '钻孔信息'
  boreholeId.value = item.id
  showDetail.value = true
  getConfigKey("drillingdata.staticexploration").then(res => {
    isStaticBore.value = item.boreType === res.msg;
  })
}

const locate = (item) => {
  locateId.value = item.id
  extraAttr.value = Date.now()
}

const orderByDefault = () => {
  queryParams.value.orderBy = 'create_time Asc'
  fetchBoreholeList()
}

const orderByBoreholeCode = () => {
  queryParams.value.orderBy = 'borehole_code Asc'
  fetchBoreholeList()
}

const handleClickBore = (id) => {
  getZkDesign(id).then(res => {
    if (res.code === 200) {
      const zkDesign = res.data
      switchDetail(zkDesign)
    }
  })
}

</script>

<style lang="scss" scoped>
 ::v-deep .el-radio-button--small .el-radio-button__inner{
  padding: 5px 5px;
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
  position: relative;
  flex-direction: column;
  width: calc(100% - 30px);
  height: calc(100% - 30px);
  margin: 15px;
  border-radius: 20px;
  background: #fff;
  //overflow: auto;
}

.content-title {
  padding: 0 25px;
  display: flex;
  width: 100%;
  height: 80px;
  min-height: 80px;
  border-bottom: 1px solid #f5f5f5;
  font-size: 20px;
  font-weight: 800;
  color: #353535;
  align-items: center;
}


.content-top {
  //padding-left: 18px;
  //margin-top: 20px;
  padding: 20px;
  width: 100%;
  //height: 100px;
  display: flex;
  flex-direction: column;
}

.content-bottom {
  padding: 18px;
  //margin-top: 10px;
  //margin-bottom: 10px;
  display: flex;
  width: 100%;
  gap: 20px;
  //height: calc(100% - 200px);
  flex-grow: 1;
  overflow-y: auto;
}

.bore-info {
  display: flex;
  flex-direction: column;
  width: 520px;
  height: 100%;
  background-color: #ffffff;
  border-radius: 20px;
  padding: 20px 10px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, .12), 0 0 6px rgba(0, 0, 0, .04)
}

.detail-info {
  display: flex;
  flex-direction: column;
  width: 520px;
  height: 100%;
  background-color: #ffffff;
  border-radius: 20px;
  padding: 20px 10px;
  
  box-shadow: 0 2px 4px rgba(0, 0, 0, .12), 0 0 6px rgba(0, 0, 0, .04)
}

.info-component {
  height: 100%;
  overflow: auto;
  scroll-behavior: smooth;
  -ms-overflow-style: none; /* IE and Edge */
  scrollbar-width: none; /* Firefox */
}
 .info-component::-webkit-scrollbar{
   display: none; /* Chrome, Safari, and Opera */
 }

.bore-info-switch {
  display: flex;
  flex-direction: column;
  margin-top: auto; /* 添加这个属性 */
  width: 100%;
}



:deep(.bore-info-switch-radio-group){
  display: flex;
  flex-direction: row;
  width: 100%;
  white-space: nowrap;
  flex-wrap: nowrap;
  overflow-x: scroll;
  scroll-behavior: smooth;
  -ms-overflow-style: none; /* IE and Edge */
  scrollbar-width: none; /* Firefox */
  height: 50px;
}

 :deep(.radio-group-container::-webkit-scrollbar) {
   display: none; /* Chrome, Safari, and Opera */
 }

.map-container {
  display: flex;
  width: calc(100% - 540px);
  height: 100%;
  //background-color: red;
}

.left-search {
  display: flex;
  gap: 20px;
  width: 100%;
  align-items: center;
}

.order-search {
  margin-top: 20px;
  display: flex;
  color: #FF8F33;
  gap: 20px;
}

.order-item {
  cursor: pointer;
}

.search-item {
  height: 40px;
  display: flex;
  align-items: center;

  span {
    width: 75px;
  }
}

.bore-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  width: 100%;
  height: calc(100% - 100px);
  //background-color: green;
  gap: 20px;
  overflow: auto;
}

.bore-item {
  display: flex;
  flex-direction: column;
  width: 360px;

  .top {
    display: flex;
    justify-content: space-between;
  }

  .bottom {
    margin-top: 10px;
    display: flex;
    justify-content: space-between;
    font-size: 13px;
  }

  .bottom-pos {
    display: flex;
    gap: 5px;
    align-items: center
  }

  .operate-text {
    display: flex;
    gap: 20px;

    span {
      cursor: pointer;
    }
  }
}

.uk_pagination {
  display: flex;
  height: 60px;
  margin-right: 10px; /* 右边距，保持与容器的边界一致 */
  margin-bottom: 10px;
  align-self: flex-end; /* 确保分页条固定在底部 */
}

.back-button {
  width: 100px;
  display: flex;
  gap: 5px;
  cursor: pointer;
  font-size: 16px;
}

</style>
