<template>
  <div class="base-container-out">
    <div class="base-container-in">

      <div class="content-header">
        <div class="content-title">样品管理</div>

<!--        <div class="content-statistics">-->
<!--          <div class="pie-chart">-->
<!--            <PieChart-->
<!--                :data="samplingChartData"-->
<!--                name="收样条数"-->
<!--                title="收样占比统计"-->
<!--            ></PieChart>-->
<!--          </div>-->
<!--          <div style="margin-top: 20px"></div>-->
<!--          <div class="pie-chart">-->
<!--            <PieChart-->
<!--                :data="samplingTypeChartData"-->
<!--                name="样品类型"-->
<!--                title="类型占比统计"-->
<!--            ></PieChart>-->
<!--          </div>-->
<!--        </div>-->


      </div>
      <div class="content-sampling-div">
        <div class="content-sampling">
          <div class="sampling-info-condition" >
            <el-form class="sampling-query-form" :model="querySampling" ref="queryRef" :inline="true" >
              <el-form-item label="试样类型" >
                <el-select  popper-class="select-popper"
                            clearable
                            v-model="querySampling.smapingType" placeholder="请选择">
                  <el-option v-for="item in sampling_type" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="委托" >
                <el-select  popper-class="select-popper"
                            clearable
                            v-model="querySampling.entrustId" placeholder="请选择">
                  <el-option v-for="item in entrustList" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="收样状态" >
                <el-select  popper-class="select-popper"
                            clearable
                            v-model="querySampling.smapingStatus" placeholder="请选择">
                  <el-option v-for="item in smapingStatusType" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </el-form-item>
            </el-form>
            <el-tooltip v-if="querySampling.smapingType === '岩样' && querySampling.entrustId" class="item" effect="dark" content="导出岩样原始记录表" placement="top">
              <div class="icon-div" @click="downRockRecordExcel()">
                <i class="el-icon-my-download" style="height: 100%"></i>
                <span>导出岩样原始记录表</span>
              </div>
            </el-tooltip>
            <!--          <div class="new-project-btn">-->
            <!--            <el-button type="primary" icon="Plus" style="float: right;margin-right: 25px" @click="newProjectShow = true">新建</el-button>-->
            <!--          </div>-->
          </div>
          <div class="uk_pagination_table">
            <el-table
                stripe
                :data="tableData"
                @selection-change="handleSelectionChange"
                class="stratum-table"
                highlight-current-row
            >
              <!--            <el-table-column align="center" type="selection" width="45">
                          </el-table-column>-->
              <!--            <el-table-column align="center" prop="id" label="样品编号" width="80">
                          </el-table-column>-->
              <el-table-column align="center" prop="stratumCode" label="层号" width="100">
              </el-table-column>
              <el-table-column align="center" prop="zkCode" label="钻孔编号" width="120">
              </el-table-column>
              <el-table-column align="center" prop="sampingCode" label="野外编号" width="140"></el-table-column>

              <el-table-column align="center" prop="batchSampleNumber" label="试样编号" width="140"></el-table-column>

              <el-table-column align="center" prop="smapingType" label="样品类型" width="140">
              </el-table-column>
              <el-table-column align="center" prop="sampingDepth" label="样品深度" width="140">
              </el-table-column>
              <!--            <el-table-column align="center" prop="stratumCode" label="地层深度" width="140">
                          </el-table-column>-->

              <el-table-column align="center" prop="sampingName" label="野外定名" width="140">
              </el-table-column>


               <el-table-column align="center" prop="color" label="试样颜色" width="120">
                          </el-table-column>


               <el-table-column align="center" prop="status" label="样品状态" width="120">
                          </el-table-column>

              <el-table-column align="center" prop="receivingUser" label="收样人" width="140">
              </el-table-column>


              <el-table-column align="center" prop="smapingStatus" label="收样状态">
                <template v-slot="scope">
                  <el-dropdown @command="handleCommand($event, scope.row)">
                    <el-tag
                        style="cursor:pointer;"
                        :type="scope.row.smapingStatus == 0 ? 'info' : scope.row.smapingStatus == 1 ? 'default' : 'success'">
                      {{
                        scope.row.smapingStatus
                        == 0 ? '委托' : scope.row.smapingStatus == 1 ? '收样' : '分样'
                      }}
                    </el-tag>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item v-if="scope.row.smapingStatus === 0" :command="1">收样</el-dropdown-item>
                        <el-dropdown-item v-if="scope.row.smapingStatus === 1" :command="1" disabled>已收样</el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </template>

              </el-table-column>


              <el-table-column align="center" prop="receivingTime" label="收样时间" width="160">
              </el-table-column>

            </el-table>
          </div>
          <div class="my-pagination">
            <pagination
                :pagerCount="5"
                v-show="totalNum > 0"
                :total="totalNum"
                v-model:page="querySampling.pageNum"
                v-model:limit="querySampling.pageSize"
                @pagination="handlePagination"/>
          </div>
        </div>
        <div class="content-sampling-chart">
          <div class="pie-chart">
            <PieChart
                :data="samplingChartData"
                name="收样条数"
                title="收样占比统计"
            ></PieChart>
          </div>
          <div style="margin-top: 20px"></div>
          <div class="pie-chart">
            <PieChart
                :data="samplingTypeChartData"
                name="样品类型"
                title="类型占比统计"
            ></PieChart>
          </div>


        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import useProjectStore from "@/store/modules/project.js";

import {ElMessage, ElMessageBox} from "element-plus";
import {getBoreList} from "@/api/project/drillinghistogram.js";
import {exportFile, getExportFileUrl} from "@/utils/request.js";
import {getStandardStratumList} from "@/api/project/standardstratum.js";
import {listSampingByProjectId, updateSamping, getEntrustSampingChart, receiveSamping} from "@/api/project/soiltest/entrustsamping.js";
import {listEntrust, getEntrust} from "@/api/project/soiltest/entrust";
import {download} from '@/utils/request.js'

import PieChart from './piechart'

const {proxy} = getCurrentInstance()
const projectId = computed(() => useProjectStore().id)
const currentPage = ref(1)
const pageSize = ref(10)
const totalNum = ref(0)
const tableData = ref([])
const querySampling = ref({
  smapingType: null,
  entrustId:null,
  smapingStatus:null,
  projectId: projectId.value,
  pageNum: 1,
  pageSize: 10
})

const {sampling_type} = proxy.useDict("sampling_type")

const samplingChartData = ref()
const samplingTypeChartData = ref()

const smapingStatusType = ref([
    {
      label: '委托',
      value: 0
    },
    {
      label: '收样',
      value: 1
    }
])

const entrustList = ref([])

onMounted(() => {
  fetchData()
  listEntrust({
    projectId: projectId.value,
    testType: null,
    pageNum: 1,
    pageSize: 99999}).then(res=>{
    entrustList.value = res.rows.map(item => {
      return {
        label: `${item.testType} ${item.entrustDate}`,
        value: item.id
      }
    })
  })
})

watch(() => querySampling.value.smapingType, (newVal)=>{
  // if(newVal){
  //
  // }
  listEntrust({
    projectId: projectId.value,
    testType: newVal,
    pageNum: 1,
    pageSize: 99999}).then(res=>{
    entrustList.value = res.rows.map(item => {
      return {
        label: `${item.testType} ${item.entrustDate}`,
        value: item.id
      }
    })
    if(entrustList.value.length >0 ){
      if(newVal){
        querySampling.value.entrustId = entrustList.value[0].value
      } else {
        querySampling.value.entrustId = null
      }

    } else {
      querySampling.value.entrustId = null
    }
    fetchData()
  })
})

watch(() => querySampling.value.entrustId, (newVal)=>{
  // if(newVal){
  //
  // }
  fetchData()
})

watch(() => querySampling.value.smapingStatus, (newVal)=>{
  // if(newVal){
  //
  // }
  fetchData()
})

const fetchData = () => {
  console.log('projectId', projectId.value)
  if (!projectId.value) {
    return;
  }
  fetchSamplingList()
  fetchSamplingChart()
}
const fetchSamplingList = () => {
  if (!projectId.value) {
    return;
  }
  listSampingByProjectId(querySampling.value).then((res) => {
    if (res.code === 200) {
      tableData.value = res.rows
      totalNum.value = res.total
      console.log(res.rows)
    }
  }).catch()
}

function fetchSamplingChart(){
  getEntrustSampingChart(querySampling.value).then((res) => {
    if (res.code === 200) {
     console.log('样品图表',res)
     samplingChartData.value = Object.entries(res.sampingStatus).map(([key, value]) => ({
        name: key,
        value: value,
      }));
     samplingTypeChartData.value = Object.entries(res.sampingType).map(([key, value]) => ({
      name: key,
      value: value,
    }));
    }
  }).catch()
}

function handleCommand(command, row) {
  console.log(command, row);

  // 如果状态相同，不做任何操作
  if (command === row.smapingStatus) {
    return
  }

  // 只允许从委托(0)改为收样(1)，不允许从收样(1)改回委托(0)
  if (row.smapingStatus === 1 && command === 0) {
    ElMessage.warning('收样状态不能改回委托')
    return
  }

  // 从委托改为收样时，调用收样接口
  if (command === 1) {
    receiveSamping(row).then((res) => {
      if (res.code === 200) {
        ElMessage({
          type: 'success',
          message: '收样成功'
        })
      }
      fetchSamplingList()
      fetchSamplingChart()
    })
  }
}

// 添加分页事件处理函数
const handlePagination = (val) => {
  querySampling.value.pageNum = val.page
  querySampling.value.pageSize = val.limit
  fetchSamplingList()
}

// 导出岩样原始记录表
const downRockRecordExcel = async () => {
  if (!querySampling.value.entrustId) {
    ElMessage.warning('请选择委托')
    return
  }
  
  try {
    // 获取委托信息
    const res = await getEntrust(querySampling.value.entrustId)
    if (res.code === 200) {
      const entrustData = res.data
      download("/soil-test/entrust/downRockRecordExcel", entrustData, entrustData.testType + ' - 原始记录 - ' + entrustData.entrustDate + ".xlsx")
    }
  } catch (error) {
    ElMessage.error('导出失败')
  }
}
</script>

<style lang="scss" scoped>

.content-sampling-div{
  width: 100%;
  height: calc(100% - 100px);
  display: flex;
  flex-direction: row;
}
.content-sampling {
  display: flex;
  flex-direction: column;
  width: 80%;
  //width: 100%;
  height: 100%;
}

.content-sampling-chart {
  display: flex;
  flex-direction: column;
  width: 20%;
  padding: 15px;
}
.content-header{
  padding: 0 25px;
  display: flex;
  flex-direction: row;
  width: 100%;
  height: 100px;
  border-bottom: 1px solid #f5f5f5;
  font-size: large;
  font-weight: 600;
  align-items: center;
}
.content-title {
  display: flex;
  height: 100%;
  width: 20%;
  font-size: large;
  font-weight: 600;
  align-items: center;
}

.content-statistics{
  width: 60%;
  height: 100%;
  display: flex;
  flex-direction: row;
  justify-content: start;
}

.uk_pagination_table {
  //margin-top: 20px;
  width: 100%;
  height: calc(100% - 10% - 72px);
  flex-grow: 1; /* 填充除分页条之外的所有剩余空间 */
  overflow: auto;
}

.sampling-info-condition{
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
  align-items: center;

}

.sampling-query-form{
  display: flex;
  flex: 1;
}

.pie-chart {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 250px;
  border-radius: 15px;
  -webkit-box-shadow: 0 0 17px 0 rgba(0, 0, 0, 0.07);
  box-shadow: 0 0 17px 0 rgba(0, 0, 0, 0.07);
  padding: 15px;
}

.stratum-table{
  height: 100%;
}

.icon-div {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  text-align: center;
  width: 84px;
  height: 46px;
  font-size: 8px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  line-height: 9px;
  -webkit-background-clip: text;
  cursor: pointer;
}

</style>
