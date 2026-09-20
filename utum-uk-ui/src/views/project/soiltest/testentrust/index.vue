<template>
  <!-- 实验委托 弹窗 -->
  <div>
    <el-dialog :title="title"  :lock-scroll="false"  draggable
               center align-center class="new-entrust-dialog" v-model="fromvisable" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="委托时间" prop="entrustDate">
          <el-date-picker
              clearable
              v-model="form.entrustDate"
              value-format="YYYY-MM-DD"
              placeholder="请选择委托时间"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="要求交付时间" prop="requiresCompletionDate">
          <el-date-picker
              clearable
              v-model="form.requiresCompletionDate"
              value-format="YYYY-MM-DD"
              placeholder="请选择要求交付时间"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="试验类型 " prop="testType">
          <el-select v-model="form.testType" placeholder="请选择试验类型 ">
            <el-option
                v-for="dict in test_entrust_type"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="委托单位" prop="entrustingOrganization">
          <el-input v-model="form.entrustingOrganization" placeholder="请输入委托单位"/>
        </el-form-item>
        <el-form-item label="委托人" prop="entrustingPerson">
          <el-input v-model="form.entrustingPerson" placeholder="请输入委托人"/>
        </el-form-item>
        <el-form-item label="委托人手机号" prop="entrustingPersonPhone">
          <el-input v-model="form.entrustingPersonPhone" placeholder="请输入委托人手机号"/>
        </el-form-item>
        <el-form-item label="接收单位" prop="receiverOrganization">
          <el-input v-model="form.receiverOrganization" placeholder="请输入接收单位"/>
        </el-form-item>
        <el-form-item label="接收人" prop="receiverPerson">
          <el-input v-model="form.receiverPerson" placeholder="请输入接收人"/>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="resetFrom">重置</el-button>
      </template>
    </el-dialog>

    <el-dialog
        width="1200px"
        title="添加样品"
        :lock-scroll="false"  draggable
        center align-center class="new-entrust-dialog"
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
        <el-form-item>
          <div v-loading="loadingSamples" element-loading-text="加载样品中...">
            <el-transfer
              v-model="selectedSamplingValues"
              :data="transferData"
              :titles="['可选样品', '已选样品']"
              :props="{
                key: 'value',
                label: 'pathLabel'
              }"
              filterable
              filter-placeholder="请输入样品关键词"
            ></el-transfer>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addSamplingVisable = false">取 消</el-button>
        <el-button type="primary" :loading="confirmLoading" @click="addSampling">确 定</el-button>
      </template>
    </el-dialog>
  </div>

  <!-- 实验委托 -->
  <div class="base-container-out">
    <div class="base-container-in">
      <div class="entrust-list">
        <div class="title">
          委托列表
          <el-tooltip
              class="box-item"
              effect="dark"
              content="添加实验委托"
              placement="top"
          >
            <div @click="addOneEntrust()" style="margin-left: 10px; margin-top: 2px">
              <el-icon>
                <Plus/>
              </el-icon>
            </div>
          </el-tooltip>
        </div>
        <el-divider></el-divider>
        <el-collapse accordion>
          <div
              v-for="(item, index) in entrustList"
              :key="index"
              @click="choseItem(item.id)"
          >
            <el-collapse-item :title="item.testType + ' - ' + item.entrustDate">
              <div class="el-collapse-item-left">
                <div class="el-collapse-item-div">
                  委托人：<span class="info-inner">{{ item.entrustingPerson }}</span>
                </div>
                <div class="el-collapse-item-div">
                  委托日期：<span class="info-inner">{{ item.entrustDate }}</span>
                </div>
                <div class="el-collapse-item-div">
                  要求交付日期：<span class="info-inner">{{
                    item.requiresCompletionDate
                  }}</span>
                </div>
              </div>

              <div class="el-collapse-item-right">
                <i class="el-icon-my-edit-tiny-orange" @click="editOneEntrust(item)"></i>
                <i
                    class="el-icon-my-delete-tiny-orange"
                    @click="deleteOneEntrust(item['id'])"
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

          <el-tooltip v-if="currentItem.testType === '岩样'" class="item" effect="dark" content="导出岩样原始记录表" placement="top">
            <div class="icon-div" @click="downRockRecordExcel()">
              <i class="el-icon-my-download" style="height: 100%"></i>
              <span>导出岩样原始记录表</span>
            </div>
          </el-tooltip>

          <el-tooltip class="item" effect="dark" content="导出土工试验项目表" placement="top">
            <div class="icon-div" @click="downEntrustTestExcel()">
              <i class="el-icon-my-download" style="height: 100%"></i>
              <span>导出土工试验项目表</span>
            </div>
          </el-tooltip>
        </div>

        <div v-if="currentItem !== null" class="content">
          <hot-table  :settings="currentSettings"></hot-table>
        </div>

        <el-empty v-if="currentItem === null" description="请选择或添加委托表"></el-empty>
      </div>
    </div>
  </div>
</template>

<script setup>
import {onMounted, reactive, ref, watch} from "vue";
import useProjectStore from "@/store/modules/project";
import {
  addEntrust,
  updateEntrust,
  delEntrust,
  listEntrust,
  getEntrust,
  getSampingByEntrustId,
} from "@/api/project/soiltest/entrust.js";
import {
  listSamping,
  getSamping,
  addSamping,
  updateSamping,
  delSamping,
  getEntrustSamplingByOptions,
  saveBatch,
} from "@/api/project/soiltest/entrustsamping.js";
import {download} from '@/utils/request.js'
import {ElMessage, ElMessageBox} from "element-plus";
import {HotTable} from "@handsontable/vue3";
import Handsontable from "handsontable";
import "handsontable/dist/handsontable.full.css";
import {registerAllModules} from "handsontable/registry";
import { registerLanguageDictionary, zhCN  } from 'handsontable/i18n';


registerAllModules();
registerLanguageDictionary(zhCN)
const {proxy} = getCurrentInstance(); // 获取组件实例
const projectStore = useProjectStore();


//下载
const downEntrustExcel = () => {

  download("/soil-test/entrust/downEntrustExcel", currentItem.value, currentItem.value.testType + ' - ' + currentItem.value.entrustDate + ".xlsx", { timeout: 300000 })
  // download("/soil-test/entrust/downEntrustExcel", currentItem.value, currentItem.value.testType + ' - ' + currentItem.value.entrustDate + ".pdf")

}
// 下载土工试验项目表
const downEntrustTestExcel = () => {

  download("/soil-test/entrust/downEntrustTestExcel", currentItem.value, '项目: '+ projectStore.projectInfo.projectName+' - '+currentItem.value.testType + ' - ' + currentItem.value.entrustDate + ".xlsx", { timeout: 300000 })

}

// 导出岩样原始记录表
const downRockRecordExcel = () => {
  download("/soil-test/entrust/downRockRecordExcel", currentItem.value, currentItem.value.testType + ' - 原始记录 - ' + currentItem.value.entrustDate + ".xlsx", { timeout: 300000 })
}


const currentItem = ref(null);

//当前中表格表头数据数据
const currentSettings = ref(null);

//当前表格中数据
const cuurentHotData = ref([]);
//同步对象数据与表格数据
watch(cuurentHotData, () => {
  // 使用 find 方法查找匹配的项
  const foundItem = test_entrust_type.value.find(
      (item) => item.label === currentItem.value.testType
  );
  if (foundItem) {
    // 使用 nestedHeaders 后,直接清空整个数据数组(不包含表头)
    cuurentHotData.value.forEach((item) => {
      let row = [];
      if (currentItem.value.testType === '土样') {
        row.push(item.stratumCode)
        row.push(item.sampingCode);
        row.push(item.batchSampleNumber)
        row.push(item.sampingDepth);
        row.push(item.sampingName);
        row.push(item.color);
        row.push(item.status);
      } else if (currentItem.value.testType === '岩样') {
        row.push(item.stratumCode)
        row.push(item.sampingCode);-
        row.push(item.batchSampleNumber)
        row.push(item.sampingDepth);
        row.push(item.sampingName);
        row.push(item.color);
      } else if (currentItem.value.testType === '水样') {
        row.push(item.sampingCode);
        row.push(item.sampingDepth);
        row.push(formatLocalDateTime(item.samplingTime));
      }

      row = [...row, ...JSON.parse(item.data)];
      console.log('保存后的表格行数据',row)
      currentSettings.value.data.push(row);
    });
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
// 添加loading状态变量
const loadingSamples = ref(false);
const confirmLoading = ref(false);

// 穿梭框数据源
const transferData = ref([]);
// 穿梭框选中值
const selectedSamplingValues = ref([]);

const addSamplingDilog = () => {
  saveSamplingData();
  addSamplingVisable.value = true;
  selectedSamplingValues.value = [];
  loadingSamples.value = true; // 开始加载
  initSampingByEntrustId();
};

//添加类型
const addManner = ref(0);

//样品委托表重置
const options = ref([]);

//排除已经有的optionsExcludeOld
const optionsExcludeOld = ref([]);

// 将多级数据扁平化处理为穿梭框格式
const flattenOptions = (options, parentPath = '') => {
  let result = [];
  options.forEach(option => {
    const currentPath = parentPath ? `${parentPath} / ${option.label}` : option.label;
    // 添加当前节点
    if (option.children && option.children.length) {
      // 递归处理子节点
      result = result.concat(flattenOptions(option.children, currentPath));
    } else {
      // 叶子节点才添加到穿梭框数据中
      result.push({
        value: option.value,
        label: option.label,
        pathLabel: currentPath, // 显示完整路径作为标签
        disabled: false,
        raw: option  // 保存原始数据
      });
    }
  });
  return result;
};

const initSampingByEntrustId = () => {
  options.value = [];
  optionsExcludeOld.value = [];
  getSampingByEntrustId({
    entrustId: currentItem.value.id,
    type: currentItem.value.testType,
    projectId: projectStore.id,
  }).then((res) => {
    console.log(res);
    options.value = [...res.data.treeOptions, ...res.data.treeOptionsExcludeOld];
    optionsExcludeOld.value = res.data.treeOptions;
    
    // 处理穿梭框数据
    if (addManner.value === 0) {
      transferData.value = flattenOptions(options.value);
    } else {
      transferData.value = flattenOptions(optionsExcludeOld.value);
    }
  }).finally(() => {
    loadingSamples.value = false; // 结束加载
  });
};

// 监听添加方式变化，更新穿梭框数据
watch(addManner, (newVal) => {
  selectedSamplingValues.value = []; // 清空已选
  if (newVal === 0) {
    transferData.value = flattenOptions(options.value);
  } else {
    transferData.value = flattenOptions(optionsExcludeOld.value);
  }
});

//表格中样品添加
const addSampling = () => {
  confirmLoading.value = true; // 开始加载
  //重置表格添加
  if (addManner.value === 0) {
    cuurentHotData.value = [];
  }
  
  // 生成二维数组结构，每个ID包装在一个数组中
  // 例如: [["id1"], ["id2"], ["id3"]]
  const nestedArray = [];
  selectedSamplingValues.value.forEach(id => {
    // 尝试查找完整路径信息
    const item = transferData.value.find(item => item.value === id);
    if (item && item.pathLabel) {
      // 从pathLabel中提取层级信息，格式为 "父级 / 子级"
      const pathParts = item.pathLabel.split(' / ');
      if (pathParts.length > 1) {
        // 假设第一部分是钻孔编号
        const drillCode = pathParts[0];
        // 使用 ["钻孔A", "样品ID1"] 格式
        nestedArray.push([drillCode, id]);
      } else {
        nestedArray.push([id]);
      }
    } else {
      nestedArray.push([id]);
    }
  });
  
  console.log('发送数据格式:', {
    options: nestedArray,
    orderByColumn: 'sampingDepth',
    isAsc: 'asc'
  });
  
  getEntrustSamplingByOptions({
    options: nestedArray,
    orderByColumn: 'sampingDepth',
    isAsc: 'asc',
  }).then((res) => {
    if (res.code === 200) {
      cuurentHotData.value = [...cuurentHotData.value, ...res.data];
      addSamplingVisable.value = false;
      ElMessage.success("添加成功");
    }
  }).catch(() => {
    ElMessage.error("添加失败");
  }).finally(() => {
    confirmLoading.value = false; // 结束加载
  });
};

// 保存修改的表格
const saveSamplingData = () => {
  // 使用 find 方法查找匹配的项
  const foundItem = test_entrust_type.value.find(
      (item) => item.label === currentItem.value.testType
  );

  if (foundItem) {
    const settingJson = JSON.parse(foundItem.remark);
    // 使用 nestedHeaders 配置
    // const settingJson = tableConfigWithNestedHeaders;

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
      element.entrustId = currentItem.value.id;
    }

    saveBatch({
      zkEntrustSampings: cuurentHotData.value,
      entrustId: currentItem.value.id,
    }).then(async (res) => {
      if (res.code === 200) {

        let res = await getEntrust(currentItem.value.id);

        if (res.code === 200) {
          currentItem.value = res.data;
          initHostTableSetting();
          listSamping({
            entrustId: currentItem.value.id,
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
      (item) => item.label === currentItem.value.testType
  );

  if (foundItem) {
    console.log(foundItem.remark);
    const settingJson = JSON.parse(foundItem.remark);
    // const settingJson = tableConfigWithNestedHeaders
    // console.log('settingJson', settingJson)
    // 如果 currentSettings 还没有值，直接赋值

    if (currentSettings.value === null) {
      console.log('初次加载表格设置')
      currentSettings.value = settingJson.setting;
      console.log('类型',currentItem.value.testType)
    } else {
      console.log('二次加载表格设置')
      console.log('类型',currentItem.value.testType)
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
    if (currentItem.value.testType === '土样') {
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
    } else if (currentItem.value.testType === '水样') {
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
    } else if (currentItem.value.testType === '岩样') {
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

    console.log(currentSettings.value);
  }
};

//表单标题
const title = ref("添加委托");
const formRef = ref(null);
const form = ref({
  projectName: null,
  // 委托日期
  entrustDate: null,
  // 需要完成的日期
  requiresCompletionDate: null,
  // 测试类型
  testType: null,
  // 委托单位
  entrustingOrganization: projectStore.projectInfo?.ownerCompany || null,
  // 委托人
  entrustingPerson: null,
  // 委托人电话
  entrustingPersonPhone: null,
  // 接收单位
  receiverOrganization: null,
  // 接收人
  receiverPerson: null,
  // 头部信息
  headInfo: null,
  // 备注
  remark: null,
});

const getDefaultEntrustingOrganization = () => {
  return projectStore.projectInfo?.ownerCompany || null;
};

const resetAddEntrustForm = () => {
  Object.keys(form.value).forEach((key) => {
    form.value[key] = null;
  });
  form.value.entrustingOrganization = getDefaultEntrustingOrganization();
};
const rules = {
  // 委托日期：必填
  entrustDate: [{required: true, message: "请选择委托日期", trigger: "change"}],
  // 需要完成的日期：必填
  requiresCompletionDate: [
    {required: true, message: "请选择需要完成的日期", trigger: "change"},
  ],
  // 测试类型：必填
  testType: [{required: true, message: "请选择测试类型", trigger: "change"}],
  // 委托单位：必填
  // entrustingOrganization: [
  //     { required: true, message: '请输入委托单位', trigger: 'blur' },
  // ],
  // // 委托人：必填
  // entrustingPerson: [
  //     { required: true, message: '请输入委托人姓名', trigger: 'blur' },
  // ],
  // // 委托人电话：必填，示例为简单手机号格式验证
  // entrustingPersonPhone: [
  //     { required: true, message: '请输入委托人电话', trigger: 'blur' },
  //     { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' },
  // ],
  // // 接收单位：必填
  // receiverOrganization: [
  //     { required: true, message: '请输入接收单位', trigger: 'blur' },
  // ],
  // // 接收人：必填
  // receiverPerson: [
  //     { required: true, message: '请输入接收人姓名', trigger: 'blur' },
  // ],
};

const fromvisable = ref(false);

//委托列表
const entrustList = ref([]);

const list = async () => {
  let res = await listEntrust({
    projectId: projectStore.id,
  });

  if (res.code === 200) {
    entrustList.value = res.rows;
    await choseItem(res.rows[0].id);
  }
};

//
const addOneEntrust = () => {
  if (title.value != "添加实验委托") {
    resetAddEntrustForm();
  } else if (!form.value.entrustingOrganization) {
    form.value.entrustingOrganization = getDefaultEntrustingOrganization();
  }
  console.log("addOneEntrust");
  fromvisable.value = true;
  title.value = "添加实验委托";
};

const editOneEntrust = (item) => {
  currentItem.value = item;
  form.value = JSON.parse(JSON.stringify(item));
  fromvisable.value = true;
  title.value = "编辑实验委托";
};

const choseItem = async (id) => {
  console.log("加载choseItem");
  if (currentItem.value === null) {
    let res = await getEntrust(id);
    if (res.code === 200) {
      currentItem.value = res.data;
      initHostTableSetting();
      listSamping({
        entrustId: currentItem.value.id,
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
      let res = await getEntrust(id);
      if (res.code === 200) {
        currentItem.value = res.data;
        initHostTableSetting();
        listSamping({
          entrustId: currentItem.value.id,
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
  form.value.projectId = projectStore.id;
  formRef.value.validate(async (valid) => {
    if (valid) {
      if (title.value === "添加实验委托") {
        let res = await addEntrust(form.value);
        if (res.code === 200) {
          ElMessage.success(res.msg);
          fromvisable.value = false;
          resetAddEntrustForm();
          list();
        }
      } else if (title.value === "编辑实验委托") {
        let res = await updateEntrust(form.value);
        if (res.code === 200) {
          ElMessage.success(res.msg);
          fromvisable.value = false;
          list();
        }
      }
    }
  });
};

const deleteOneEntrust = async (id) => {
  ElMessageBox.confirm("此操作会删除当前委托及委托样, 继续?", "危险！", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
      .then(async () => {
        let res = await delEntrust({ids: [id]});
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
  if (title.value === "添加实验委托") {
    resetAddEntrustForm();
  } else if (title.value === "编辑实验委托") {
    form.value = JSON.parse(JSON.stringify(currentItem.value));
  }
};

onMounted(() => {
  list();
});
</script>

<style scoped lang="scss">
:deep(.new-entrust-dialog){
  border-radius: 25px;
  max-width: 860px;
}

:deep(.el-transfer) {
  .el-transfer-panel {
    width:260px !important;
    
    .el-transfer-panel__body {
      height: 360px;
      overflow: hidden;
    }
    
    .el-transfer-panel__filter {
      margin-bottom: 8px;
    }
    
    .el-transfer-panel__list {
      height: calc(100% - 46px);
      overflow-y: auto;
      padding-bottom: 30px;
      box-sizing: content-box;
    }
  }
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
  height: 70px;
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
  background: url(../../../../assets/images/icon/down-orange-12.png) center no-repeat;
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
  height: 70px;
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
