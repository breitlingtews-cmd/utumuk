<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm"  :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="表名" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入表名"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="表描述" prop="description">
        <el-input
          v-model="queryParams.description"
          placeholder="请输入表描述"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search"  @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:extra:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"

          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:extra:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['system:extra:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="extraList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="表名" align="center" prop="name"/>
      <el-table-column label="表描述" align="center" prop="description"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button

            type="text"
            icon="Edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:extra:edit']"
          >修改</el-button>
          <el-button
            type="text"
            icon="Delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:extra:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <ExtraTableOption v-model:show="extraTableShow" :data="tableEntity" />
  </div>
</template>


<script setup>
import { ref } from 'vue';
import { listExtra, getExtra, delExtra, addExtra, updateExtra } from "@/api/manage/system/extra";
import ExtraTableOption from './ExtraTableOption';
const { proxy } = getCurrentInstance()

const extraTableShow = ref(false);
const loading = ref(true);
const ids = ref([]);
const selectTableList = ref([]);
const single = ref(true);
const multiple = ref(true);
const showSearch = ref(true);
const total = ref(0);
const extraList = ref([]);
const title = ref("");
const open = ref(false);
const tableEntity = ref({});
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  name: null,
  description: null
});
const form = ref({
  id: null,
  name: null,
  description: null
});
const rules = ref({
  id: [
    { required: true, message: "id不能为空", trigger: "blur" }
  ],
  name: [
    { required: true, message: "表名不能为空", trigger: "blur" }
  ],
  description: [
    { required: true, message: "表描述不能为空", trigger: "blur" }
  ]
});

onMounted(() => {
  getList();
})

const getList = () => {
  loading.value = true;
  listExtra(queryParams.value).then(response => {
    extraList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
};

const cancel = () => {
  open.value = false;
  reset();
};

const reset = () => {
  form.value = {
    id: null,
    name: null,
    description: null
  };
  resetForm("form");
};

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

const resetQuery = () => {
  resetForm("queryForm");
  handleQuery();
};

const handleSelectionChange = (selection) => {
  ids.value = selection.map(item => item.id)
  selectTableList.value = selection
  single.value = selection.length!==1
  multiple.value = !selection.length
};

const handleAdd = () => {
  reset();
  open.value = true;
  title.value = "添加项目扩展管理";
};

const handleUpdate = (row) => {
  const id = row.id || ids.value
  selectTableList.value
  if(row){
    tableEntity.value = JSON.parse(JSON.stringify(row));
    extraTableShow.value = true
  } else {
    if(selectTableList.value&&selectTableList.value.length>1){
      tableEntity.value =  JSON.parse(JSON.stringify(selectTableList.value[0]));
      extraTableShow.value = true
    }

  }

};


const handleDelete = (row) => {
  const ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除项目扩展管理编号为"' + ids + '"的数据项？').then(function() {
    return delExtra(ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
};

const handleExport = () => {
  download('system/extra/export', {
    ...queryParams.value
  }, `extra_${new Date().getTime()}.xlsx`)
};
</script>
