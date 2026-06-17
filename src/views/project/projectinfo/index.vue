<template>
  <div class="container">

    <div class="content-container">
      <el-dialog
          :lock-scroll="false"
          v-model="dialogShow"
          draggable
          class="modify-project-dialog"
          @closed="dialogShow = false"
          :show-close="true"
          title="项目详情"
          center
          align-center
          destroy-on-close
      >
        <el-descriptions :column="1" border>
          <el-descriptions-item label="项目名称">{{
              projectInfo.projectName
            }}</el-descriptions-item>
          <el-descriptions-item label="合同名称">{{
              projectInfo.contractName
            }}</el-descriptions-item>
          <el-descriptions-item label="合同分项">{{
              projectInfo.contractItem
            }}</el-descriptions-item>
          <el-descriptions-item label="项目缩略图">
            <img
                v-if="projectInfo.projectImageUrl"
                :src="projectInfo.projectImageUrl"
                style="width: 60px; height: 60px"
                alt=""
            />
          </el-descriptions-item>
          <el-descriptions-item label="工程编号">{{
              projectInfo.projectCode
            }}</el-descriptions-item>
          <el-descriptions-item label="项目位置">{{
              projectInfo.projectLocation
            }}</el-descriptions-item>
          <el-descriptions-item label="经纬度"
          >{{ coordinatesX }} , {{ coordinatesY }}</el-descriptions-item
          >
          <el-descriptions-item label="计划时间">
            {{ projectInfo.projectPlanStartTime }} - {{ projectInfo.projectPlanEndTime }}
          </el-descriptions-item>

          <el-descriptions-item label="项目类型">{{
              projectInfo.projectType
            }}</el-descriptions-item>
          <el-descriptions-item label="勘察单位">{{
              projectInfo.surveyCompany
            }}</el-descriptions-item>
          <el-descriptions-item label="土工试验单位">{{
              projectInfo.soilTestCompany
            }}</el-descriptions-item>
          <el-descriptions-item label="业主单位">{{
              projectInfo.ownerCompany
            }}</el-descriptions-item>
          <el-descriptions-item label="分包单位">{{
              projectInfo.subpackageCompany
            }}</el-descriptions-item>
          <el-descriptions-item label="项目描述">{{
              projectInfo.projectDescription
            }}</el-descriptions-item>
          <el-descriptions-item label="项目人员">
          <span v-for="(item, index) in userList">
            {{ item.nickName }}<span v-if="index < userList.length - 1">, </span>
          </span></el-descriptions-item
          >
        </el-descriptions>

        <!--      <el-form :model="projectInfo" ref="projectRef" label-width="100px">
                <el-row>
                  <el-col :span="12">
                    <el-form-item label="项目名称" prop="projectName">
                      <el-input disabled v-model="projectInfo.projectName"></el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="项目缩略图" style="width: 45%; float: left">

                      <img v-if="projectInfo.projectImageUrl" :src="projectInfo.projectImageUrl"
                           style="width:60px;height:60px" alt=""/>

                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row>
                  <el-col :span="12">
                    <el-form-item label="工程编号" prop="projectCode">
                      <el-input disabled v-model="projectInfo.projectCode"></el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="项目位置" prop="projectLocation" style="text-align: left">
                      <el-input disabled v-model="projectInfo.projectLocation"></el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row>
                  <el-form-item label="经纬度" prop="projectLocation" style="text-align: left">
                    <el-input disabled v-model="coordinatesX" style="width: 25%"></el-input>
                    ,
                    <el-input disabled
                              v-model="coordinatesY" style="width: 25%"></el-input>

                  </el-form-item>
                </el-row>
                <el-row>
                  <el-col :span="12">
                    <el-form-item label="计划时间">
                      <el-col :span="11">
                        <el-form-item prop="projectPlanStartTime">
                          <el-date-picker disabled type="date" value-format="YYYY-MM-DD" format="YYYY/MM/DD"
                                          placeholder="选择日期" v-model="projectInfo.projectPlanStartTime"
                                          style="width: 100%"></el-date-picker>
                        </el-form-item>
                      </el-col>
                      <el-col class="line" :span="2">-</el-col>
                      <el-col :span="11">
                        <el-form-item prop="projectPlanEndTime">
                          <el-date-picker disabled type="date" value-format="YYYY-MM-DD" format="YYYY/MM/DD"
                                          placeholder="选择日期" v-model="projectInfo.projectPlanEndTime"
                                          style="width: 100%"></el-date-picker>
                        </el-form-item>
                      </el-col>
                    </el-form-item>
                  </el-col>

                  <el-col :span="12">
                    <el-form-item label="项目类型" prop="projectType" style="text-align: left">
                      <el-input disabled v-model="projectInfo.projectType"></el-input>
                      &lt;!&ndash;              <el-select v-model="projectInfo.projectType" placeholder="请选择一种项目类型">&ndash;&gt;
                      &lt;!&ndash;                <el-option v-for="item in uk_project_type" :key="item.value" :label="item.label"&ndash;&gt;
                      &lt;!&ndash;                           :value="item.value">&ndash;&gt;
                      &lt;!&ndash;                </el-option>&ndash;&gt;
                      &lt;!&ndash;              </el-select>&ndash;&gt;
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-row>
                  <el-col :span="12">
                    <el-form-item label="勘察单位">
                      <el-input disabled v-model="projectInfo.surveyCompany"></el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="土工试验单位">
                      <el-input disabled v-model="projectInfo.soilTestCompany"></el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row>
                  <el-col :span="12">
                    <el-form-item label="业主单位">
                      <el-input disabled v-model="projectInfo.ownerCompany"></el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="分包单位">
                      <el-input disabled v-model="projectInfo.subpackageCompany"></el-input>
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-row>
                  <el-col :span="12">
                    <el-form-item label="项目描述" prop="projectDescription">
                      <el-input disabled type="textarea" v-model="projectInfo.projectDescription"></el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12"></el-col>
                </el-row>
              </el-form>-->

        <!--      <template #footer>-->
        <!--        <el-button type="primary" @click="dialogShow = false">关闭</el-button>-->
        <!--      </template>-->
      </el-dialog>
      <div class="content-top">
        <div class="project-info">
          <div class="project-info-title">
            <span>项目信息</span>
            <div class="more-info-button" @click="dialogShow = true">
              <!--              <el-button type="primary" @click="dialogShow = true">查看详情</el-button>-->
              <span>查看详情</span>
            </div>
          </div>
          <div class="project-info-content">
            <div>
              <span>项目名称：</span>
              <span class="info-value">{{ projectInfo.projectName }}</span>
            </div>
            
            <div>
              <span>合同名称：</span>
              <span class="info-value">{{ projectInfo.contractName }}</span>
            </div>
            
            <!-- <div>
              <span>开始时间：</span>
              <span class="info-value">{{ projectInfo.projectPlanStartTime }}</span>
            </div> -->

            <div>
              <span>项目类别：</span>
              <span class="info-value">{{ projectInfo.projectType }}</span>
            </div>

            <div>
              <span>项目地点：</span>
              <span class="info-value">{{ projectInfo.projectLocation }}</span>
            </div>

            <div class="project-members">
              <span class="label">项目人员：</span>
              <span class="info-value-user">
                <span v-for="(item, index) in userList" class="user-item">
                  {{ item.nickName }}<span v-if="index < userList.length - 1">, </span>
                </span>
              </span>
            </div>
          </div>
        </div>
        <div class="stat-panel">
          <div class="stat-content">
            <div class="stat-chart-list">
              <div class="stat-chart-card">
                <pie-chart
                  v-if="isPieChart"
                  :data="samplingChartData"
                  name="取样条数"
                  :title="samplingChartTitle"
                ></pie-chart>
                <bar-chart
                  v-else
                  :data="samplingChartData"
                  name="取样条数"
                  :title="samplingChartTitle"
                ></bar-chart>
              </div>
              <div class="stat-chart-card">
                <pie-chart
                  v-if="isPieChart"
                  :data="testChartData"
                  name="试验次数"
                  :title="testChartTitle"
                ></pie-chart>
                <bar-chart
                  v-else
                  :data="testChartData"
                  name="试验次数"
                  :title="testChartTitle"
                ></bar-chart>
              </div>
              <div class="stat-chart-card">
                <pie-chart
                  v-if="isPieChart"
                  :data="designChartData"
                  name="钻孔个数"
                  :title="designChartTitle"
                ></pie-chart>
                <bar-chart
                  v-else
                  :data="designChartData"
                  name="钻孔个数"
                  :title="designChartTitle"
                ></bar-chart>
              </div>
            </div>
            <div class="stat-toolbar">
              <div class="stat-tab-group">
                <button
                  type="button"
                  class="stat-tab"
                  :class="{ 'is-active': statDimension === STAT_DIMENSION_TYPE }"
                  @click="setStatDimension(STAT_DIMENSION_TYPE)"
                >
                  类型状态
                </button>
                <button
                  type="button"
                  class="stat-tab"
                  :class="{ 'is-active': statDimension === STAT_DIMENSION_STRATUM }"
                  @click="setStatDimension(STAT_DIMENSION_STRATUM)"
                >
                  所属地层
                </button>
              </div>
              <div class="stat-tab-group">
                <button
                  type="button"
                  class="stat-tab"
                  :class="{ 'is-active': statChartType === STAT_CHART_PIE }"
                  @click="setStatChartType(STAT_CHART_PIE)"
                >
                  饼状图
                </button>
                <button
                  type="button"
                  class="stat-tab"
                  :class="{ 'is-active': statChartType === STAT_CHART_BAR }"
                  @click="setStatChartType(STAT_CHART_BAR)"
                >
                  柱状图
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="content-bottom">
        <div class="date-select">
          <el-date-picker
            v-model="month"
            type="month"
            placeholder="选择月份"
            value-format="YYYY-MM"
          />
        </div>
        <div class="line-chart">
          <line-chart :data="boreInfoChartData" :title="lineTitle"></line-chart>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import useProjectStore from "@/store/modules/project.js";
import {
  getBoreInfoByMonth,
  getDesignWithStatus,
  getProjectInfo,
  getProjectExtInfo,
  getSamplingWithType,
  getTestWithType,
} from "@/api/project/projectinfo.js";
import { getProjectMemberList, deleteProjectMember } from "@/api/project/manage/member";
import PieChart from "@/views/project/projectinfo/piechart";
import BarChart from "@/views/project/projectinfo/barchart";
import LineChart from "@/views/project/projectinfo/linechart";
import SvgIcon from "@/components/SvgIcon/index.vue";
import LocationSelect from "@/components/LocationSelect/index.vue";
import wellknown from "wellknown";

const projectId = computed(() => useProjectStore().id);
const STAT_DIMENSION_TYPE = "type";
const STAT_DIMENSION_STRATUM = "stratum";
const STAT_CHART_PIE = "pie";
const STAT_CHART_BAR = "bar";
// const projectId = ref(1)
const samplingData = ref([]);
const testData = ref([]);
const designData = ref([]);
const statDimension = ref(STAT_DIMENSION_TYPE);
const statChartType = ref(STAT_CHART_PIE);
const projectInfo = ref({});
const boreInfo = ref({});
const dialogShow = ref(false);
const coordinatesX = ref("");
const coordinatesY = ref("");
const getCurrentMonth = () => {
  const now = new Date();
  const year = now.getFullYear(); // 获取当前的年份
  const month = (now.getMonth() + 1).toString().padStart(2, "0"); // 获取当前月份，并确保它是两位数
  return `${year}-${month}`; // 返回格式化的字符串 "YYYY-MM"
};

const month = ref(getCurrentMonth());

const lineTitle = computed(() => {
  // 分解 month 的值为年和月
  const [year, mon] = month.value.split("-");
  // 转换月份去掉前导0并拼接标题
  const monthNumber = parseInt(mon, 10); // 解析月份字符串为整数，去除任何前导0
  return `${year}年${monthNumber}月钻孔信息`; // 拼接字符串生成最终标题
});

// 使用computed创建响应式的samplingChartData
const samplingChartData = computed(() => {
  return Object.entries(samplingData.value).map(([key, value]) => ({
    name: key,
    value: value,
  }));
});

const testChartData = computed(() => {
  return Object.entries(testData.value).map(([key, value]) => ({
    name: key,
    value: value,
  }));
});

const designChartData = computed(() => {
  return Object.entries(designData.value).map(([key, value]) => ({
    name: key,
    value: value,
  }));
});

const isStratumStatistic = computed(() => statDimension.value === STAT_DIMENSION_STRATUM);
const isPieChart = computed(() => statChartType.value === STAT_CHART_PIE);

const setStatDimension = (dimension) => {
  statDimension.value = dimension;
};

const setStatChartType = (chartType) => {
  statChartType.value = chartType;
};

const statisticGroupBy = computed(() => (isStratumStatistic.value ? STAT_DIMENSION_STRATUM : undefined));

const samplingChartTitle = computed(() => (isStratumStatistic.value ? "取样所属地层统计" : "取样信息统计"));

const testChartTitle = computed(() => (isStratumStatistic.value ? "原位试验所属地层统计" : "原位试验统计"));

const designChartTitle = computed(() => (isStratumStatistic.value ? "钻孔涉及地层统计" : "钻孔状态统计"));

const boreInfoChartData = computed(() => {
  return Object.keys(boreInfo.value).map((key) => ({
    name: key,
    type: "line",
    data: boreInfo.value[key],
  }));
});

onMounted(() => {
  fetchData();
  // 监听月份变化 重新查询数据
  watch(
    () => month.value,
    () => {
      fetchBoreInfo();
    }
  );
  watch(
    () => statDimension.value,
    () => {
      fetchSamplingData();
      fetchTestData();
      fetchDesignData();
    }
  );
});

const fetchData = () => {
  if (!projectId.value) {
    return;
  }
  fetchProjectInfo();
  fetchSamplingData();
  fetchTestData();
  fetchDesignData();
  fetchBoreInfo();
  fetchProjectMember();
};

// 查询项目成员

const queryParams = ref({
  pageNum: 1,
  pageSize: 100,
  // userId: useUserStore().id,
  projectId: useProjectStore().id,
});

const userList = ref([]);
const fetchProjectMember = () => {
  getProjectMemberList({ ...queryParams.value }).then((res) => {
    console.log(res);
    if (res.code == 200) {
      userList.value = res.rows;
    }
  });
};

const fetchProjectInfo = () => {
  getProjectExtInfo(projectId.value).then((res) => {
    console.log("项目信息：", res.data);
    projectInfo.value = res.data;
    let point = wellknown(projectInfo.value.projectCoordinates)?.coordinates;
    if (point) {
      coordinatesX.value = point[0];
      coordinatesY.value = point[1];
    }
  });
};

const fetchSamplingData = () => {
  getSamplingWithType(projectId.value, statisticGroupBy.value).then((res) => {
    console.log("取样记录：", res.data);
    samplingData.value = res.data;
  });
};

const fetchTestData = () => {
  getTestWithType(projectId.value, statisticGroupBy.value).then((res) => {
    console.log("原位试验：", res.data);
    testData.value = res.data;
  });
};

const fetchDesignData = () => {
  getDesignWithStatus(projectId.value, statisticGroupBy.value).then((res) => {
    console.log("钻孔状态：", res.data);
    designData.value = res.data;
  });
};

const fetchBoreInfo = () => {
  getBoreInfoByMonth(projectId.value, month.value).then((res) => {
    console.log("钻孔相关信息：", res.data);
    boreInfo.value = res.data;
  });
};
</script>

<style lang="scss" scoped>
.container {
  width:100%;
  height: 100%;
  //min-width: 1280px;
  //min-height: 720px;
  display: flex;
  flex-direction: column;
  overflow: auto;
  padding: 14px;
  //border-radius: 20px 20px 20px 20px;
  background: #f5f7fa ;
  cursor: default;
}

.content-container {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  border-radius: 20px;
  padding: 20px;
  background: #fff;
  overflow: auto;
}

.content-top {
  display: flex;
  width: 100%;
  height: 240px;
  gap: 20px;
}

.project-info {
  display: flex;
  flex-direction: column;
  padding: 15px;
  width: calc(100% - 900px);
  min-width: 520px;
  height: 100%;
  background: linear-gradient(180deg, #fff, hsla(0, 0%, 100%, 0));
  border-radius: 20px 20px 20px 20px;
  opacity: 1;
  -webkit-box-shadow: 0 0 17px 0 rgba(0, 0, 0, 0.07);
  box-shadow: 0 0 17px 0 rgba(0, 0, 0, 0.07);

  .project-info-title {
    font-size: 20px;
    //font-family: PingFang SC-Heavy, PingFang SC;
    font-weight: 800;
    color: #353535;
    display: flex;
    justify-content: space-between;
    .more-info-button {
      color: #fd6c40;
      font-size: 18px;
      cursor: pointer;
    }
  }

  .project-info-content {
    margin-top: 10px;
    gap: 10px;
    display: flex;
    flex-direction: column;
    color: #353535;
    font-size: 16px;
    position: relative;

    .info-value {
      color: #fd6c40;
    }

    .project-members {
      display: flex; /* 使用flex布局确保内容在同一行显示 */
      align-items: flex-start; /* 顶部对齐，修复多行时标签居中不协调问题 */
      width: 100%; /* 根据需要调整宽度 */
    }
    .project-members .label {
      white-space: nowrap; /* 防止标签换行 */
      line-height: 1.4em;
    }
    .info-value-user {
      color: #fd6c40;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2; /* 控制显示两行 */
      overflow: hidden;
      text-overflow: ellipsis;
      width: calc(100% - 85px); /* 减去标签的宽度，需要根据实际情况调整 */
      line-height: 1.4em; /* 设置行高 */
      margin-left: 8px; /* 距离标签的间距 */
    }
    .user-item {
      display: inline-block;
      white-space: nowrap;
    }
  }
}

.stat-chart-card {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
  //min-width: 280px;
  height: 100%;
  border-radius: 20px 20px 20px 20px;
  -webkit-box-shadow: 0 0 17px 0 rgba(0, 0, 0, 0.07);
  box-shadow: 0 0 17px 0 rgba(0, 0, 0, 0.07);
  padding: 15px;
}

.stat-panel {
  width: 920px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.stat-content {
  display: flex;
  width: 100%;
  height: 100%;
  gap: 8px;
}

.stat-toolbar {
  width: 34px;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.stat-tab-group {
  width: 28px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 4px;
}

.stat-tab {
  min-height: 58px;
  padding: 5px 2px;
  border: 1px solid #f3d5bf;
  border-radius: 4px;
  background: #fff;
  color: #606266;
  font-size: 11px;
  line-height: 1.2;
  cursor: pointer;
  transition: all 0.2s;
  writing-mode: vertical-rl;
  text-orientation: upright;
  letter-spacing: 1px;
}

.stat-tab:hover {
  color: #ff7800;
  border-color: #ffb474;
}

.stat-tab.is-active {
  color: #fff;
  border-color: #ff7800;
  background: #ff7800;
}

.stat-chart-list {
  display: flex;
  gap: 20px;
  flex: 1;
  min-height: 0;
  min-width: 0;
}

.content-bottom {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: calc(100% - 240px);
  //min-height: 360px;
  gap: 20px;
}

.date-select {
  margin-top: 15px;
}

.line-chart {
  height: 100%;
}
</style>
