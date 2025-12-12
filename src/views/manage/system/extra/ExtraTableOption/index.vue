<!--巡检配置-->
<template>
  <div v-if="props.show">
    <el-dialog
               :lock-scroll="false"
               v-model="dialogShow"
               draggable
               class="extra-table-dialog"
               @closed="closeModal"
               :show-close="true"
               :title="props.data.description"
               center align-center
               destroy-on-close >
      <el-form :model="queryParams" ref="queryForm"  :inline="true" v-show="showSearch" label-width="68px">
        <el-form-item label="属性类型" prop="type">
          <el-select v-model="queryParams.type" placeholder="请选择属性类型" clearable>
            <el-option
                :key="1"
                :label="'数值'"
                :value="1"
            ></el-option>
            <el-option
                :key="2"
                :label="'字符串'"
                :value="2"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="属性名" prop="name">
          <el-input
              v-model="queryParams.name"
              placeholder="请输入属性名"
              clearable
              @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item label="属性描述" prop="description">
          <el-input
              v-model="queryParams.description"
              placeholder="请输入属性描述"
              clearable
              @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search"  @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh"  @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
              type="primary"
              plain
              icon="Plus"
              @click="handleAdd"
              v-hasPermi="['system:attribute:add']"
          >新增</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
              type="success"
              plain
              icon="Edit"
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['system:attribute:edit']"
          >修改</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
              type="danger"
              plain
              icon="Delete"
              
              :disabled="multiple"
              @click="handleDelete"
              v-hasPermi="['system:attribute:remove']"
          >删除</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
              type="warning"
              plain
              icon="Download"
              
              @click="handleExport"
              v-hasPermi="['system:attribute:export']"
          >导出</el-button>
        </el-col>
        <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table v-loading="loading" :data="attributeList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="属性类型" align="center" prop="type">
          <template #default="scope">
            <div class="operation-buttons">
              <el-tag type="success" v-if="scope.row.type == 1" disable-transitions>数值</el-tag>
              <el-tag v-if="scope.row.type == 2" type="danger" disable-transitions>字符串</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="属性名" align="center" prop="name">
        </el-table-column>
        <el-table-column label="属性描述" align="center" prop="description">
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-button
                type="text"
                icon="Edit"
                @click="handleUpdate(scope.row)"
                v-hasPermi="['system:attribute:edit']"
            >修改</el-button>
            <el-button
                
                type="text"
                icon="Delete"
                @click="handleDelete(scope.row)"
                v-hasPermi="['system:attribute:remove']"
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

      <!-- 添加或修改项目扩展属性对话框 -->
      <el-dialog :title="title"
                 v-model="open"
                 :lock-scroll="false"
                 width="500px"
                 class="extra-table-attr-dialog"
                 center align-center
                 apend-to-body
                 destroy-on-close>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
          <el-form-item label="属性类型" prop="type">
            <el-select v-model="form.type" placeholder="请选择属性类型">
              <el-option
                  :key="1"
                  :label="'数值'"
                  :value="1"
              ></el-option>
              <el-option
                  :key="2"
                  :label="'字符串'"
                  :value="2"
              ></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="属性名" prop="name">
            <el-input v-model="form.name" placeholder="请输入属性名" />
          </el-form-item>
          <el-form-item label="属性描述" prop="description">
            <el-input v-model="form.description" placeholder="请输入属性描述" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </template>
      </el-dialog>

    </el-dialog>
  </div>

</template>

<script setup>
import useAppStore from '@/store/modules/app'

import {
  computed,
  onUnmounted,
  onMounted,
  reactive,
  ref,
  onActivated,
  defineProps,
  onUpdated,
  nextTick,
  watch
} from 'vue'
import useUserStore from '@/store/modules/user'

const { proxy } = getCurrentInstance()


const props = defineProps({
  show: Boolean,
  data: Object,
})

const emit = defineEmits(['update:show','refresh'])
const appStore = useAppStore()
const userStore = useUserStore()

//默认规则设置
const dialogShow = ref(false)




onMounted(() => {
  console.log('组件挂载', props)
})

watch(()=>props.show,(newValue)=>{
  dialogShow.value = newValue;
  console.log('属性数据', props.data)
  if(newValue){
    queryParams.value.tableId = props.data.id
    form.value.tableId = props.data.id
    getList()
  }
})


function closeModal() {
  // 在子组件内部关闭弹窗
  dialogShow.value = false
  emit('update:show',false)
}

import { listAttribute, getAttribute, delAttribute, addAttribute, updateAttribute } from "@/api/manage/system/extra";

const loading = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const showSearch = ref(true);
const total = ref(0);
const attributeList = ref([]);
const title = ref("");
const open = ref(false);
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  type: null,
  name: null,
  description: null,
  tableId: props.data.id
});
const form = ref({
  tableId:props.data.id,
  id: null,
  type: null,
  name: null,
  description: null
});
const rules = ref({
  id: [
    { required: true, message: "属性id不能为空", trigger: "blur" }
  ],
  type: [
    { required: true, message: "属性类型 1 String 2 Number不能为空", trigger: "change" }
  ],
  name: [
    { required: true, message: "属性名不能为空", trigger: "blur" }
  ],
  description: [
    { required: true, message: "属性描述不能为空", trigger: "blur" }
  ]
});

const getList = () => {
  loading.value = true;
  listAttribute(queryParams.value).then(response => {
    attributeList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
};

onMounted(() => {
  getList()
})

const cancel = () => {
  open.value = false;
  reset();
};

function reset(){
  form.value = {
    tableId:props.data.id,
    id: null,
    type: null,
    name: null,
    description: null
  };
  proxy.resetForm("formRef");
}

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

const resetQuery = () => {
  proxy.resetForm("queryForm");
  handleQuery();
};

const handleSelectionChange = (selection) => {
  ids.value = selection.map(item => item.id)
  single.value = selection.length!==1
  multiple.value = !selection.length
};

const handleAdd = () => {
  open.value = true;
  reset();
  title.value = "添加"+props.data.description;
};

const handleUpdate = (row) => {
  reset();
  const id = row.id || ids.value;
  getAttribute({id: id,tableId: props.data.id}).then(response => {
    form.value = response.data;
    form.value.tableId = props.data.id
    open.value = true;
    title.value = "修改"+props.data.description;
  });
};

const submitForm = () => {
  proxy.$refs["formRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateAttribute(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addAttribute(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
};

const handleDelete = (row) => {
  const ids = row.id?[row.id] : ids.value;
  proxy.$modal.confirm('是否确认删除项目扩展属性编号为"' + ids + '"的数据项？').then(function() {
    return delAttribute({ids: ids,tableId: props.data.id});
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
};

const handleExport = () => {
  download('system/attribute/export', {
    ...queryParams.value
  }, `attribute_${new Date().getTime()}.xlsx`)
};

</script>

<style scoped lang="scss">


:deep(.extra-table-dialog){
  border-radius: 12px;
  width: 75%;
  height: 600px;
}

:deep(.extra-table-attr-dialog){
  border-radius: 12px;
  width: 50%;
  height: 360px;
}
//弹框样式
:deep(.el-dialog__body){
  padding: 15px calc(var(--el-dialog-padding-primary) + 1px);
  animation: scale 0.32s ease ; // 动画
  @keyframes scale {
    0% {
      opacity: 0;
      transform: scale3d(0, 0, 0);
    }
    30% {
      opacity: 0.3;
      transform: scale3d(0, 0.3, 0.3);
    }
    60% {
      opacity: 0.6;
      transform: scale3d(0, 0.6, 0.6);
    }
    100% {
      opacity: 1;
      transform: scale3d(1, 1, 1);
    }
  }
}

.bounce-enter-active {
  animation: bounce-in 0.3s;
}
.bounce-leave-active {
  animation: bounce-in 0.3s reverse;
}
@keyframes bounce-in {
  0% {
    transform: scale(0);
  }
  50% {
    transform: scale(0.5);
  }
  100% {
    transform: scale(1);
  }
}

.operation-buttons {
  width: 100%;
  display: flex;
  align-content: center;
  justify-content: space-around;
}
</style>