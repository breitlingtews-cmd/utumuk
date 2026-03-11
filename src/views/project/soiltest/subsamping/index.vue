<template>
  <div>
    <el-dialog :title="title" :lock-scroll="false"  draggable
               center align-center class="new-batch-dialog" v-model="fromvisable"  width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">

        <el-form-item label="委托单类型 " prop="orderType">
          <el-select v-model="form.orderType" placeholder="请选择委托单类型 " :disabled = "title === '编辑委托批次'"   @change="orderTypeChange">
            <el-option
                v-for="dict in test_entrust_type"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
            ></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="试验批号" prop="testBatchNumber">
          <el-input  v-model="form.testBatchNumber" placeholder="试验批号" :maxlength="3">
            <template #prepend>{{preTestBatchNumber}}</template>
          </el-input>
        </el-form-item>
        <el-form-item label="试验编号" prop="testNumber">
          <el-input  v-model="form.testNumber" placeholder="试验编号" :maxlength="3">
            <template #prepend>{{preTestNumber}}</template>
          </el-input>

        </el-form-item>
        <el-form-item label="样品起始编号" prop="sampleNumber">
          <el-input  v-model="form.sampleNumber" placeholder="样品起始编号" :maxlength="5">
            <template #prepend>{{preSampleNumber}}</template>
          </el-input>
        </el-form-item>

        <el-form-item label="关联委托">
          <!--                <el-input v-model="newProject.ownerCompany" ></el-input> -->
          <el-select
              :disabled = "title === '编辑委托批次'"
              v-model="form.entrustId"
              filterable
              clearable
              @change="entrustChange"
              remote-show-suffix
              :loading="entrustListLoading"
          >
            <el-option
                v-for="item in entrustList"
                :key="item.value"
                :label="item.disabled ? item.label + '（已关联批次）' : item.label"
                :value="item.value"
                :disabled="item.disabled"
            />
          </el-select>
        </el-form-item>


          <el-form-item label="收样日期" prop="sampleCollectionDate">
          <el-date-picker
              clearable
              v-model="form.sampleCollectionDate"
              value-format="YYYY-MM-DD"
              placeholder="请选择收样日期">
          </el-date-picker>
        </el-form-item>

        <el-form-item label="送样日期" prop="sampleDeliveryDate">
          <el-date-picker
              clearable
              v-model="form.sampleDeliveryDate"
              value-format="YYYY-MM-DD"
              placeholder="请选择送样日期">
          </el-date-picker>
        </el-form-item>

      </el-form>

      <template #footer>
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="resetFrom">重置</el-button>
      </template>
    </el-dialog>

    <el-dialog
        title="添加样品"
        width="400px"
        :lock-scroll="false"  draggable
        center align-center class="new-batch-dialog"
        v-model="addSamplingVisable"
        top="10vh"
    >
      <el-form ref="currentEntrust" label-width="120px">
        <el-form-item label="添加方式" prop="addManner">
          <el-radio-group v-model="addManner">
            <el-radio :label="0">重置全表更改</el-radio>
            <el-radio :label="1">仅添加</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="添加样品" prop="addSamplingType">
          <el-cascader
              v-if="addManner == 0"
              v-model="addSamplingOptions"
              :options="options"
              :props="{ multiple: true }"
              clearable
          ></el-cascader>
          <!-- <el-select v-if="addManner == 0" v-model="oldSamplingList" filterable multiple placeholder="请选择">
                  <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item">
                  </el-option>
                </el-select> -->
          <el-cascader
              v-if="addManner == 1"
              v-model="addSamplingOptions"
              :options="optionsExcludeOld"
              :props="{ multiple: true }"
              clearable
          ></el-cascader>
          <!-- <el-select v-if="addManner == 1" v-model="addSamplingList" filterable multiple placeholder="请选择">
                  <el-option v-for="item in optionsExcludeOld" :key="item.value" :label="item.label" :value="item">
                  </el-option>
                </el-select> -->
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addSamplingVisable = false">取 消</el-button>
        <el-button type="primary" @click="addSampling()">确 定</el-button>
      </template>
    </el-dialog>
  </div>

  <!-- 委托批次 -->
  <div class="base-container-out">
    <div class="base-container-in">
      <div class="entrust-list">
        <div class="title">
          批次列表
          <el-tooltip
              class="box-item"
              effect="dark"
              content="添加委托批次"
              placement="top"
          >
            <div @click="addOneBatch()" style="margin-left: 10px; margin-top: 2px">
              <el-icon>
                <Plus/>
              </el-icon>
            </div>
          </el-tooltip>
        </div>
        <el-divider></el-divider>
        <el-collapse accordion>
          <div
              v-for="(item, index) in batchList"
              :key="index"
              @click="choseItem(item.id)"
          >
            <el-collapse-item :title="item.orderType + ' - ' + item.testBatchNumber">
              <div class="el-collapse-item-left">

                <div class="el-collapse-item-div">
                  委托时间：<span class="info-inner">{{ item.entrustDate }}</span>
                </div>
                <div class="el-collapse-item-div">
                  试验批号：<span class="info-inner">{{ item.testBatchNumber }}</span>
                </div>
                <div class="el-collapse-item-div">
                  试验编号：<span class="info-inner">{{ item.testNumber }}</span>
                </div>
                <div class="el-collapse-item-div">
                  送样日期：<span class="info-inner">{{
                    item.sampleDeliveryDate
                  }}</span>
                </div>
                <div class="el-collapse-item-div">
                  收样日期：<span class="info-inner">{{
                    item.sampleCollectionDate
                  }}</span>
                </div>
              </div>

              <div class="el-collapse-item-right">
                <i class="el-icon-my-edit-tiny-orange" @click="editOneBatch(item)"></i>
                <i
                    class="el-icon-my-delete-tiny-orange"
                    @click="deleteOneBatch(item['id'])"
                ></i>
              </div>
            </el-collapse-item>
          </div>
        </el-collapse>
      </div>

      <div class="entrust-content">
        <div v-if="currentItem !== null" class="entrust-content-handle">
          <div style="flex: 1">
            <el-button type="primary" @click="addSamplingDilog()">添加样品</el-button>

            <el-button @click="saveSamplingData" type="info">保存委托</el-button>
          </div>

          <el-tooltip class="item" effect="dark" content="下载委托单" placement="top">
            <div class="icon-div" @click="downEntrustExcel()">
              <i class="el-icon-my-download" style="height: 100%"></i>
              <span>下载委托单</span>
            </div>
          </el-tooltip>
        </div>

        <div v-if="currentItem !== null" class="content">
          <hot-table :key="tableKey" :settings="currentSettings"></hot-table>
        </div>

        <el-empty v-if="currentItem === null" description="请选择或添加委托表"></el-empty>
      </div>
    </div>
  </div>
</template>

<script setup>
import {onMounted, ref, watch} from "vue";
import useProjectStore from "@/store/modules/project";
import {
  addEntrust,
  delEntrust,
  getEntrust,
  getSampingByEntrustId,
  listEntrust,
  updateEntrust,
  getSampingEntrustDateInfo
} from "@/api/project/soiltest/entrust.js";
import {
  getNextTestBatchInfo,
  addBatch,
  updateBatch,
  listBatch,
  getBatch,
  delBatch
} from "@/api/project/soiltest/batch.js";

import {getEntrustSamplingByOptions, listSamping, saveBatch,} from "@/api/project/soiltest/entrustsamping.js";
import {download} from '@/utils/request.js'
import {ElMessage, ElMessageBox} from "element-plus";

import {HotTable} from "@handsontable/vue3";
import Handsontable from "handsontable";
import "handsontable/dist/handsontable.full.css";
import {registerAllModules} from "handsontable/registry";

registerAllModules();

const {proxy} = getCurrentInstance(); // 获取组件实例
const projectStore = useProjectStore();

const  preTestBatchNumber = ref('')
const  preTestNumber = ref('')
const  preSampleNumber = ref('')

const entrustListLoading = ref(false)
const entrustList = ref([])
const batchList = ref([])
const form = ref({
  // 测试类型
  orderType: null,
  // 试验批号
  testBatchNumber: null,
  // 试验编号
  testNumber: null,
  // 样品起始编号
  sampleNumber: null,
  // 收样日期
  sampleCollectionDate: null,
  // 送样日期
  sampleDeliveryDate: null,
  // 关联委托
  entrustId: null

});
const rules = {
  // 委托日期：必填
  sampleCollectionDate: [{required: true, message: "请选择收样日期", trigger: "change"}],
  // 需要完成的日期：必填
  sampleDeliveryDate: [
    {required: true, message: "请选择送样日期", trigger: "change"},
  ],
  // 测试类型：必填
  testBatchNumber: [{required: true, message: "请输入试验批号", trigger: "change"}],
  testNumber: [{required: true, message: "请输入试验编号", trigger: "change"}],
  sampleNumber: [{required: true, message: "请输入起始样品编号", trigger: "change"}],
  entrustId: [{required: true, message: "请选择关联委托", trigger: "change"}],

};
// 委托单类型改变
function orderTypeChange(val){
  console.log('委托单类型改变:',val)
  getNextTestBatchInfo({orderType:val}).then((res)=>{
    console.log('自动生成批次号',res)
    if(res.code == 200){
     let testNumber = res.data.testNumber.split('-')
     let testBatchNumber = res.data.testBatchNumber.split('-')
     let sampleNumber =  res.data.sampleNumber.split('-')
     preTestBatchNumber.value = `${testBatchNumber[0]}-${testBatchNumber[1]}-`
     preTestNumber.value = `${testNumber[0]}-${testNumber[1]}-`
     preSampleNumber.value = `${sampleNumber[0]}-${sampleNumber[1]}-`
     form.value.testNumber = testNumber[2]
     form.value.testBatchNumber = testBatchNumber[2]
     form.value.sampleNumber = sampleNumber[2]
    }

  })
  form.value.entrustId = null
  form.value.sampleCollectionDate = null
  form.value.sampleDeliveryDate = null
  remoteMethodEntrustList(val)
}

// 关联委托改变
function entrustChange(val){
  form.value.sampleCollectionDate = null
  form.value.sampleDeliveryDate = null
  if(val){
    getSampingEntrustDateInfo({entrustId:val}).then((res)=>{
      if(res.code == 200){
        form.value.sampleCollectionDate = res.data.sampleCollectionDate
        form.value.sampleDeliveryDate = res.data.sampleDeliveryDate
      }
    })
  }



}

async function remoteMethodEntrustList (type) {
  entrustListLoading.value = true
  try {
    // 先获取批次列表，获取已关联批次的委托ID
    const batchRes = await listBatch({
      belongProjectId: projectStore.id,
      orderType: type,
      pageNum: 1,
      pageSize: 99999,
    })
    const linkedEntrustIds = new Set()
    if (batchRes.rows) {
      batchRes.rows.forEach(batch => {
        if (batch.entrustId) {
          linkedEntrustIds.add(batch.entrustId)
        }
      })
    }
    
    // 获取委托列表
    const response = await listEntrust({
      projectId: projectStore.id,
      testType: type,
      pageNum: 1,
      pageSize: 99999,
    })
    if (response.rows) {
      entrustList.value = response.rows.map(item => {
        return {
          label: `${item.testType} ${item.entrustDate}`,
          value: item.id,
          disabled: linkedEntrustIds.has(item.id)  // 已关联批次的委托标记为disabled
        }
      })
    }
  } finally {
    entrustListLoading.value = false
  }
}


//下载
const downEntrustExcel = () => {

  getEntrust(currentItem.value.entrustId).then((res)=>{
    let entrust = res.data
    download("/soil-test/entrust/downEntrustExcel", entrust, entrust.testType + ' - ' + entrust.entrustDate + ".xlsx")
  })



}


const currentItem = ref(null);

//当前中表格表头数据数据
const currentSettings = ref(null);

//当前表格中数据
const cuurentHotData = ref([]);
const tableKey = ref(0);
//同步对象数据与表格数据
watch(cuurentHotData, () => {
  // 使用 find 方法查找匹配的项
  const foundItem = test_entrust_type.value.find(
      (item) => item.label === currentItem.value.orderType
  );
  if (foundItem) {
    // 使用 nestedHeaders 后,直接清空整个数据数组(不包含表头)
    currentSettings.value.data.splice(0, currentSettings.value.data.length);
    
    cuurentHotData.value.forEach((item) => {
      let row = [];
      if (currentItem.value.orderType === '土样') {
        row.push(item.stratumCode)
        row.push(item.sampingCode);
        row.push(item.batchSampleNumber)
        row.push(item.sampingDepth);
        row.push(item.sampingName);
        row.push(item.color);
        row.push(item.status);
      } else if (currentItem.value.orderType === '岩样') {
        row.push(item.stratumCode)
        row.push(item.sampingCode);
        row.push(item.batchSampleNumber)
        row.push(item.sampingDepth);
        row.push(item.sampingName);
        row.push(item.color);
      } else if (currentItem.value.orderType === '水样') {
        row.push(item.sampingCode);
        row.push(item.sampingDepth);
        row.push(formatLocalDateTime(item.samplingTime));
      }

      row = [...row, ...JSON.parse(item.data)];
      console.log('保存后的表格行数据',row)
      currentSettings.value.data.push(row);
    });
    tableKey.value++;
  }
});

function formatLocalDateTime(dateString) {
  // 解析日期字符串为Date对象
  const date = new Date(dateString);

  // 获取年、月、日
  const year = date.getFullYear();
  const month = date.getMonth() + 1; // getMonth返回0-11，需要+1转换为1-12
  const day = date.getDate();

  // 返回格式化的日期字符串
  return `${year}年${month}月${day}日`;
}

//添加样品弹窗
const addSamplingVisable = ref(false);

const addSamplingDilog = () => {
  saveSamplingData();
  addSamplingVisable.value = true;

  initSampingByEntrustId();
};

const initSampingByEntrustId = () => {
  options.value = [];
  optionsExcludeOld.value = [];
  getSampingByEntrustId({
    entrustId: currentItem.value.entrustId,
    type: currentItem.value.orderType,
    projectId: projectStore.id,
  }).then((res) => {
    console.log(res);
    options.value = [...res.data.treeOptions, ...res.data.treeOptionsExcludeOld];
    optionsExcludeOld.value = res.data.treeOptions;
  });
};
//添加类型
const addManner = ref(0);

//样品委托表重置
const options = ref([]);
//样品添加

//添加的选择列表
const addSamplingOptions = ref([]);

//排除已经有的optionsExcludeOld
const optionsExcludeOld = ref([]);

//表格中样品添加
const addSampling = () => {
  //重置表格添加
  if (addManner.value === 0) {
    cuurentHotData.value = [];
  }
  console.log({options: addSamplingOptions.value});
  getEntrustSamplingByOptions({
    options: addSamplingOptions.value,
    orderByColumn: 'sampingDepth',
    isAsc: 'asc',
    pageNum: 1,
    pageSize: 10000,
  }).then((res) => {
    if (res.code === 200) {
      cuurentHotData.value = [...cuurentHotData.value, ...res.data];

      console.log(cuurentHotData.value);
      addSamplingVisable.value = false;
    }
    console.log('cuurentHotData.value', cuurentHotData.value)
  });
};

// 保存修改的表格
const saveSamplingData = () => {
  // 使用 find 方法查找匹配的项
  const foundItem = test_entrust_type.value.find(
      (item) => item.label === currentItem.value.orderType
  );

  if (foundItem) {
    const settingJson = JSON.parse(foundItem.remark);
    
    for (let index = 0; index < cuurentHotData.value.length; index++) {
      const element = cuurentHotData.value[index];
      
      // 使用 nestedHeaders 后,data 不包含表头,直接使用 index
      let row = currentSettings.value.data[index];
      
      // 添加安全检查
      if (!row) {
        console.error(`数据行 ${index} 不存在`);
        continue;
      }
      
      // 从指定列开始截取数据(试验项目数据)
      element.data = JSON.stringify(row.slice(settingJson.col));
      console.log('datadd', element.data)
      element.entrustId = currentItem.value.entrustId;
    }

    saveBatch({
      zkEntrustSampings: cuurentHotData.value,
      entrustId: currentItem.value.entrustId,
    }).then(async (res) => {
      if (res.code === 200) {
        let res = await getBatch(currentItem.value.id);

        if (res.code === 200) {
          currentItem.value = res.data;
          currentSettings.value = null
          initHostTableSetting();
          listSamping({
            entrustId: currentItem.value.entrustId,
            orderByColumn: 'sampingCode',
            isAsc: 'asc',
            pageNum: 1,
            pageSize: 10000,
          }).then((res) => {
            if (res.code === 200) {
              cuurentHotData.value = res.rows;
            }
          });
        }
        ElMessage.success("保存成功");
      }
    });

    console.log(cuurentHotData.value);
  }
};

//实验类型字典
const {test_entrust_type} = proxy.useDict("test_entrust_type");
//初始化表格数据
const initHostTableSetting = () => {
  // 使用 find 方法查找匹配的项
  const foundItem = test_entrust_type.value.find(
      (item) => item.label === currentItem.value.orderType
  );

  if (foundItem) {
    console.log(foundItem.remark);
    const settingJson = JSON.parse(foundItem.remark);
    console.log('settingJson', settingJson)
    // 如果 currentSettings 还没有值，直接赋值

    if (currentSettings.value === null) {
      console.log('初次加载表格设置')
      currentSettings.value = settingJson.setting;
      console.log('类型',currentItem.value.orderType)
    } else {
      console.log('二次加载表格设置')
      console.log('类型',currentItem.value.orderType)
      // 更新表头配置（重要：不同类型的委托有不同的表头）
      currentSettings.value.nestedHeaders = settingJson.setting.nestedHeaders;
      currentSettings.value.columns = settingJson.setting.columns;
      currentSettings.value.colHeaders = settingJson.setting.colHeaders;
      
      // 更新其他配置
      currentSettings.value.mergeCells = settingJson.setting.mergeCells;
      currentSettings.value.hiddenColumns = settingJson.setting.hiddenColumns;
      currentSettings.value.fixedColumnsLeft = settingJson.setting.fixedColumnsLeft;
      currentSettings.value.fixedRowsTop = settingJson.setting.fixedRowsTop;
      
      // 清空数组并添加新数据
      currentSettings.value.data.splice(
          0,
          currentSettings.value.data.length,
          ...settingJson.setting.data
      );
    }
    if (currentItem.value.orderType === '土样') {
      currentSettings.value.cells = (row, col, prop) => {
        const cellProperties = {};
        // 使用 nestedHeaders 后,数据从第0行开始(不再是第2行)
        if (row >= 0 && col >= 7) {
          if (col >= 22) {
            cellProperties.readOnly = true;
          } else if(col === 21) {
            //备注
            cellProperties.type = "text";
          } else {
            cellProperties.type = "checkbox";
          }
        } else if (col < 7) {
          cellProperties.readOnly = true;
        }
        return cellProperties;
      };
    } else if (currentItem.value.orderType === '水样') {
      currentSettings.value.cells = (row, col, prop) => {
        const cellProperties = {};
        // 使用 nestedHeaders 后,数据从第0行开始
        if (row >= 0 && col >= 3) {
          if (col === 3) {
            cellProperties.type = "text";
          } else if (col === 4) {
            cellProperties.type = "checkbox";
          } else {
            cellProperties.type = "text";
          }
        } else if (col < 3) {
          cellProperties.readOnly = true;
        }
        return cellProperties;
      };
    } else if (currentItem.value.orderType === '岩样') {
      currentSettings.value.cells = (row, col, prop) => {
        const cellProperties = {};
        // 使用 nestedHeaders 后,数据从第0行开始
        if (row >= 0 && col >= 6) {
          if (col === 14) {
            // 特殊要求
            cellProperties.type = "text";
          } else {
            cellProperties.type = "checkbox";
          }
        } else if (col < 6) {
          cellProperties.readOnly = true;
        }
        return cellProperties;
      };
    }
    console.log('表格设置:',currentSettings.value);
  }
};

//表单标题
const title = ref("添加委托");
const formRef = ref(null);

const fromvisable = ref(false);

//批次列表
const list = async () => {
  let res = await listBatch({
    belongProjectId: projectStore.id,
  });

  if (res.code === 200) {
    batchList.value = res.rows;
    await choseItem(res.rows[0].id);
  }
};

//
const addOneBatch = () => {
  if (title.value != "添加委托批次") {
    Object.keys(form.value).forEach((key) => {
      form.value[key] = null;
    });
  }
  console.log("addOneBatch");
  fromvisable.value = true;
  title.value = "添加委托批次";
};

const editOneBatch = (item) => {
  currentItem.value = item;
  form.value = JSON.parse(JSON.stringify(item));

  let testNumber = item.testNumber.split('-')
  let testBatchNumber =item.testBatchNumber.split('-')
  let sampleNumber =  item.sampleNumber.split('-')
  preTestBatchNumber.value = `${testBatchNumber[0]}-${testBatchNumber[1]}-`
  preTestNumber.value = `${testNumber[0]}-${testNumber[1]}-`
  preSampleNumber.value = `${sampleNumber[0]}-${sampleNumber[1]}-`
  form.value.testNumber = testNumber[2]
  form.value.testBatchNumber = testBatchNumber[2]
  form.value.sampleNumber = sampleNumber[2]


    entrustListLoading.value = true
    listEntrust({
      projectId: projectStore.id,
      testType: item.orderType,
      pageNum: 1,
      pageSize: 99999,
    }).then(response => {
      entrustListLoading.value = false
      if(response.rows){
        entrustList.value = response.rows.map(item => {
          return {
            label: `${item.testType} ${item.entrustDate}`,
            value: item.id
          }
        })
        form.value.entrustId = item.entrustId
      }
    });

  fromvisable.value = true;
  title.value = "编辑委托批次";
};

const choseItem = async (id) => {
  console.log("加载choseItem");
  if (currentItem.value === null) {
    let res = await getBatch(id);

    if (res.code === 200) {
      currentItem.value = res.data;
      initHostTableSetting();
      listSamping({
        entrustId: currentItem.value.entrustId,
        orderByColumn: 'sampingCode',
        isAsc: 'asc',
        pageNum: 1,
        pageSize: 10000,
      }).then((res) => {
        if (res.code === 200) {
          cuurentHotData.value = res.rows;
        }
      });
    }
  } else {
    if (id !== currentItem.value.id) {
      let res = await getBatch(id);

      if (res.code === 200) {
        currentItem.value = res.data;
        initHostTableSetting();
        listSamping({
          entrustId: currentItem.value.entrustId,
          orderByColumn: 'sampingCode',
          isAsc: 'asc',
          pageNum: 1,
          pageSize: 10000,
        }).then((res) => {
          if (res.code === 200) {
            cuurentHotData.value = res.rows;
          }
        });
      }
    }
  }
};

// 提交表单
const submitForm = () => {
  form.value.projectName = projectStore.projectInfo.projectName;
  form.value.belongProjectId = projectStore.id;
  formRef.value.validate(async (valid) => {
    if (valid) {
      if (title.value === "添加委托批次") {
        let res = await addBatch({
          ...form.value,
          sampleNumber: `${preSampleNumber.value}${form.value.sampleNumber}`,
          testNumber: `${preTestNumber.value}${form.value.testNumber}`,
          testBatchNumber: `${preTestBatchNumber.value}${form.value.testBatchNumber}`,
          });

        if (res.code === 200) {
          ElMessage.success(res.msg);
          fromvisable.value = false;
          Object.keys(form.value).forEach((key) => {
            form.value[key] = null;
          });
          list();
        }
      } else if (title.value === "编辑委托批次") {
        let res = await updateBatch({
          ...form.value,
          sampleNumber: `${preSampleNumber.value}${form.value.sampleNumber}`,
          testNumber: `${preTestNumber.value}${form.value.testNumber}`,
          testBatchNumber: `${preTestBatchNumber.value}${form.value.testBatchNumber}`,
        });
        if (res.code === 200) {
          ElMessage.success(res.msg);
          fromvisable.value = false;
          list();
        }
      }
    }
  });
};

const deleteOneBatch = async (id) => {
  ElMessageBox.confirm("此操作会删除当前委托批次（委托批号信息会重置）, 继续?", "危险！", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
      .then(async () => {
        let res = await delBatch(id);
        if (res.code === 200) {
          ElMessage.success(res.msg);
          list();
        }
      })
      .catch(() => {
        ElMessage({
          type: "info",
          message: "取消操作！",
        });
      });
};

// 表单取消
const resetFrom = () => {
  console.log(currentItem.value);
  if (title.value === "添加委托批次") {
    Object.keys(form.value).forEach((key) => {
      form.value[key] = null;
    });
  } else if (title.value === "编辑委托批次") {
    form.value = JSON.parse(JSON.stringify(currentItem.value));
  }
};

onMounted(() => {
  list();
});
</script>

<style scoped lang="scss">

:deep(.new-batch-dialog){
  border-radius: 25px;
  max-width: 560px;
}

.entrust-content-handle {
  display: flex;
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
}

.el-collapse-item-left {
  float: left;
  width: 180px;
  //height: 80px;
}

.el-collapse-item-div {
  margin-top: 7px;
  font-size: 10px;
  font-weight: 500;
  color: #353535;
  line-height: 12px;
  -webkit-background-clip: text;
}

.entrust-list ::v-deep .el-collapse-item__arrow.is-active {
  transform: rotate(0deg);
  background: url(@/assets/images/icon/down-orange-12.png) center no-repeat;
}

.entrust-list ::v-deep .el-collapse-item__arrow.is-active:before {
  content: "\8d3a";
  font-size: 12px;
  visibility: hidden;
}

.entrust-list ::v-deep .el-collapse-item__arrow:not(.is-active) {
  transform: rotate(270deg);
}

.entrust-list ::v-deep .el-collapse-item__header {
  border: none;
}

.el-collapse {
  border: none;
}

.el-collapse-item ::v-deep .el-collapse-item__wrap {
  border: none;
}

.el-collapse-item {
  margin-top: 10px;
  background: white;
  padding-left: 11px;
}

.el-collapse-item ::v-deep .el-collapse-item__header {
  font-size: 10px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  line-height: 12px;
  -webkit-background-clip: text;
}

.base-container-in {
  display: flex;
  flex-direction: row;
}

.entrust-list {
  border-right: 0.5px solid #ccc;
  padding: 20px;
  width: 260px;
  height: 100%;
  overflow-y: auto;
  display: flex;
  flex-direction: column;

  .title {
    display: flex;
    flex-direction: row;
    font-size: large;
    font-weight: 600;
  }

  .el-divider--horizontal {
    margin: 5px 0;
  }
}

.entrust-content {
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  min-width: 560px;
  padding: 20px;

  .content {
    width: 100%;
    flex: 1;
    margin-top: 10px;
  }
}

.el-collapse-item-div {
  margin-top: 7px;
  font-size: 10px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #353535;
  line-height: 12px;
  -webkit-background-clip: text;
}

.el-collapse-item-left {
  float: left;
  width: 180px;
  //height: 80px;
}

.el-collapse-item-right {
  margin-right: 5px;
  float: right;
  width: 20px;
  height: 62px;

  display: flex;
  flex-direction: column;
  align-content: space-around;
  justify-content: space-around;
}
</style>
