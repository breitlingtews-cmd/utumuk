<template>
    <div class="open-hole-container">
        <div class="add-button">
            <!-- 添加静探记录按钮 -->
            <el-button type="warning" v-if="zkDesignStates == 1" round @click="dialogStaticFile = true">上传静探数据记录</el-button>
        </div>


        <el-empty description="暂无记录" v-if="depthD.length === 0" style="width: 100%"></el-empty>

        <div v-else style="width: 100%;flex: 1;overflow-y: auto;">
            <el-col :span="24">
                <!-- 切换开关 -->
                <el-switch v-model="currentChart" active-value="leftChart" inactive-value="rightChart" active-text="显示单桥图表"
                    inactive-text="显示双桥图表" style="margin-bottom: 20px" />
                <p v-if="currentChart === 'leftChart'">单桥数据图表</p>
                <p v-else>双桥数据图表</p>
            </el-col>
            <el-col :span="24">
                <div class="chart-container">

                    <!-- 单桥图表容器 -->
                    <div id="leftChart" v-show="currentChart === 'leftChart'" class="chart"></div>
                    <!-- 双桥图表容器 -->
                    <div id="rightChart" v-show="currentChart === 'rightChart'" class="chart"></div>
                </div>
            </el-col>
        </div>

    </div>



    <!-- 主对话框，用于上传静探文件数据 -->
    <el-dialog title="上传静探文件数据" v-model="dialogStaticFile" width="530px">
        <!-- 嵌套对话框，用于显示图片 -->
        <el-dialog v-model="dialogImageVisible" width="530px" append-to-body>
            <!-- 根据条件显示图片 -->
            <img v-if="dialogImageUrl === 1" src="../../../../../../assets/images/danlie.png" style="width: 100%" />
            <img v-if="dialogImageUrl === 2" src="../../../../../../assets/images/shuanlie.png" style="width: 100%" />
        </el-dialog>

        <!-- 表单部分 -->
        <el-form ref="newStaticFileInfoRef" label-width="100px" class="demo-ruleForm">
            <!-- 实验类型选择 -->
            <el-form-item label="实验类型" prop="testType">
                <el-radio-group v-model="testType">
                    <el-radio label="单桥"></el-radio>
                    <el-radio label="双桥"></el-radio>
                </el-radio-group>
            </el-form-item>

            <!-- 文件内容示例按钮 -->
            <el-form-item label="文件内容示例" prop="fileType">
                <el-button type="text" @click="openDanqiao">单桥</el-button>
                <el-button type="text" style="margin-left: 10%" @click="openShuanqiao">双桥</el-button>
            </el-form-item>

            <!-- 文件上传组件 -->
            <el-form-item label="文件上传">
                <el-upload class="upload-demo" ref="upload" drag multiple accept=".txt" :on-change="fileHandleChange"
                    :on-remove="fileHandleRemove" :auto-upload="false" :file-list="uploadFileList" :limit="1" action="void">
                    <!-- 上传图标和提示文字 -->
                    <i class="el-icon-upload"></i>
                    <div class="el-upload__text">
                        将文件拖到此处，或<em>点击上传</em>
                    </div>
                    <div class="el-upload__tip" slot="tip">
                        只能上传单个txt文件,且不超过2MB
                    </div>
                </el-upload>
            </el-form-item>

            <!-- 表单操作按钮 -->
            <el-form-item>
                <!-- 取消按钮，关闭对话框 -->
                <el-button @click="dialogStaticFile = false" style="margin-left: 40px; margin-right: 40px">
                    取消
                </el-button>
                <!-- 提交按钮，提交表单 -->
                <el-button type="primary" style="margin-left: 40px; margin-right: 40px" v-throttle @click="submitForm">
                    提交
                </el-button>
            </el-form-item>
        </el-form>
    </el-dialog>
</template>
  
<script setup>
import { defineProps } from "vue";
import { ElMessage, ElMessageBox } from 'element-plus';
import { getStaticData, addStaticData } from "@/api/project/drillingdata/staticexploration.js";
import { getZkDesign } from "@/api/project/drillingdata.js";
const zkDesignStates = ref()

const props = defineProps({
    boreholeId: String,
})
import * as echarts from 'echarts';
// 对话框是否可见的状态
const dialogStaticFile = ref(false);
const uploadFileList = ref([]); // 上传文件列表
// 图片对话框是否可见的状态
const dialogImageVisible = ref(false);

// 当前显示的图片URL
const dialogImageUrl = ref();

// 新静态文件信息的表单数据
const testType = ref('单桥');

// 打开单桥图片的对话框
const openDanqiao = () => {
    dialogImageUrl.value = 1;
    dialogImageVisible.value = true;
};

// 打开双桥图片的对话框
const openShuanqiao = () => {
    dialogImageUrl.value = 2;
    dialogImageVisible.value = true;
};

// 文件上传改变时的处理函数
const fileHandleChange = (file, fileList) => {
    uploadFileList.value = fileList.slice(-1);
};

// 文件被移除时的处理函数
const fileHandleRemove = (file, fileList) => {
    uploadFileList.value = fileList;
    console.log('已移除文件:', file);
};

// 表单提交的处理函数
const submitForm = () => {
    if (uploadFileList.value.length <= 0) {
        ElMessage.warning('请先选择文件')
        return;
    }
    let paramFormData = new FormData();
    let file = uploadFileList.value[0];
    paramFormData.append("file", file.raw);
    paramFormData.append("boreholeId", props.boreholeId);
    paramFormData.append("testType", testType.value);
    addStaticData(paramFormData).then(res => {
        if (res.code === 200) {
            ElMessage.success(res.msg);
            dialogStaticFile.value = false
            initStaticExplorationData();
        } else {
            ElMessage.error(res.msg)
        }
    })
};



// 响应式变量定义
let leftChart = ref(null);
let rightChart = ref(null);
const currentChart = ref(''); // 当前显示的图表，默认显示单桥图表

// 测试数据
const depthD = ref([]);
const depthS = ref([]);
const arrayPs = ref([]);
const arrayQc = ref([]);
const arrayFs = ref([]);

// 初始化单桥图表函数
const initleftChart = (depth, arrayPs) => {
    const height = Math.max(...depth);
    const chartHeight = height < 4 ? 400 : height * 100;
    leftChart.value = markRaw(echarts.init(document.getElementById('leftChart'), '', {
        width: 450,
        height: chartHeight,
    }));

    leftChart.value.setOption({
        color: "#FD6C40",
        legend: {
            data: ['比贯入阻力'],
        },
        tooltip: {
            trigger: 'axis',
            formatter: '深度：{b}m<br/>比贯入阻力:{c} ',
        },
        grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true,
        },
        xAxis: {
            type: 'value',
            axisLabel: {
                formatter: '{value}',
            },
            position: 'top',
        },
        yAxis: {
            type: 'category',
            axisLine: { onZero: false },
            axisLabel: {
                formatter: '{value} m',
            },
            boundaryGap: false,
            data: depth,
            inverse: true,
        },
        series: [
            {
                name: '比贯入阻力',
                type: 'line',
                symbolSize: 0,
                symbol: 'circle',
                smooth: true,
                lineStyle: {
                    normal: {
                        color: "#FD6C40",
                    },
                    width: 3,
                    shadowColor: 'rgba(0,0,0,0.3)',
                    shadowBlur: 10,
                    shadowOffsetY: 8,
                },
                data: arrayPs,
            },
        ],
    });
};

// 初始化双桥图表函数
const initrightChart = (depth, arrayQc, arrayFs) => {
    const height = Math.max(...depth);
    const chartHeight = height < 4 ? 400 : height * 100;
    rightChart.value = markRaw(echarts.init(document.getElementById('rightChart'), '', {
        width: 450,
        height: chartHeight,
    }));

    rightChart.value.setOption({
        color: ["#FD6C40", "#35BD1F"],
        legend: {
            data: ['锥尖阻力', '侧壁阻力'],
        },
        tooltip: {
            trigger: 'axis',
            formatter: '深度：{b}m <br/>锥尖阻力:{c0} <br/> 侧壁阻力:{c1}',
        },
        grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true,
        },
        xAxis: {
            type: 'value',
            axisLabel: {
                formatter: '{value}',
            },
            position: 'top',
        },
        yAxis: {
            type: 'category',
            axisLine: { onZero: false },
            axisLabel: {
                formatter: '{value}m',
            },
            boundaryGap: false,
            data: depth,
            inverse: true,
        },
        series: [
            {
                name: '锥尖阻力',
                type: 'line',
                symbolSize: 0,
                symbol: 'circle',
                smooth: true,
                lineStyle: {
                    normal: {
                        shadowColor: 'rgba(0,0,0,0.3)',
                        color: "#FD6C40",
                    },
                    width: 3,
                    shadowBlur: 10,
                    shadowOffsetY: 8,
                },
                data: arrayQc,
            },
            {
                name: '侧壁阻力',
                type: 'line',
                symbolSize: 0,
                symbol: 'circle',
                smooth: true,
                lineStyle: {
                    normal: {
                        shadowColor: 'rgba(0,0,0,0.3)',
                        color: "#35BD1F",
                    },
                    width: 3,
                    shadowBlur: 10,
                    shadowOffsetY: 8,
                },
                data: arrayFs,
            },
        ],
    });
};

// 监听 currentChart 变化，切换图表
watch(currentChart, (newChart) => {
    if (newChart === 'leftChart') {
        document.getElementById('leftChart').style.display = 'block';
        document.getElementById('rightChart').style.display = 'none';
        initleftChart(depthD.value, arrayPs.value);
    } else {
        document.getElementById('leftChart').style.display = 'none';
        document.getElementById('rightChart').style.display = 'block';
        initrightChart(depthS.value, arrayQc.value, arrayFs.value);
    }
});

function initStaticExplorationData() {
    getStaticData({
        boreholeId: props.boreholeId
    }).then(res => {

        if (res.code === 200 && Array.isArray(res.data)) {
            res.data.forEach(item => {
                if (item.testType === '单桥' && item.penetrationResistance) {
                    const penetrationResistance = JSON.parse(item.penetrationResistance);
                    arrayPs.value = penetrationResistance.Ps;
                    depthD.value = penetrationResistance.Depth;
                } else if (item.testType === '双桥') {
                    if (item.pusherResistance) {
                        const pusherResistance = JSON.parse(item.pusherResistance);
                        arrayQc.value = pusherResistance.Qc;
                        depthS.value = pusherResistance.Depth;
                    }
                    if (item.sidewallFriction) {
                        const sidewallFriction = JSON.parse(item.sidewallFriction);
                        arrayFs.value = sidewallFriction.Fs;
                    }
                }

            });
        }
    })
}
onMounted(() => {
    initStaticExplorationData();
    getZkDesign(props.boreholeId).then((res) => {
        if (res.code === 200) {
            zkDesignStates.value = res.data.boreStatus;
        }
    })
})
</script>
  
<style scoped>
.open-hole-container {
    display: flex;
    flex-direction: column;
    width: 100%;
    height: 100%;
    gap: 30px;
    overflow-y:hidden;
}

.add-button {
    margin-top: 10px;
    width: 60px;
}

.main {
    display: flex;
    flex-wrap: wrap;
}

.button_right {
    width: 100%;
    text-align: right;
}

.chart-container {
    max-height: 450px;
    margin: 0 auto;
    overflow-y: auto;
}

.chart {
    width: 100%;
}
</style>
  