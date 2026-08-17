<template>
  <!--  <div class="container">
      <div class="content-container">-->
  <div class="base-container-out">
    <div class="base-container-in">
      <el-dialog
          title="迁移钻机和班组"
          v-model="dialogMigrationVisrble"
          width="30%"
          draggable
          center align-center
          class="border-dialog"
          :lock-scroll="false"
          @closed="resetMigrationProjectPicker"
      >
        <span style="font-size: 16px; color: #0084ff"
        >选择一个项目,将所选项目的钻机和班组迁移到此项目中。</span
        >

        <el-form style="margin-top: 10px">
          <el-form-item label="项目名称" label-width="auto">
            <el-select
                clearable
                filterable
                remote
                reserve-keyword
                remote-show-suffix
                v-model="projectId4Migration"
                placeholder="请输入项目名称搜索"
                popper-class="drilling-rig-migration-project-select-popper"
                :remote-method="searchMigrationProjects"
                :loading="migrationProjectLoading"
                style="width: min(420px, 100%)"
                @visible-change="handleMigrationSelectVisibleChange"
            >
              <el-option
                  v-for="item in projectList"
                  :key="item.id"
                  :label="item.projectName"
                  :value="item.id"
              >
              </el-option>
              <el-option
                  v-if="migrationProjectLoading && projectList.length"
                  key="migration-project-loading"
                  label="正在加载..."
                  value="migration-project-loading"
                  disabled
              />
              <el-option
                  v-else-if="projectList.length && !migrationProjectHasMore"
                  key="migration-project-no-more"
                  label="没有更多项目"
                  value="migration-project-no-more"
                  disabled
              />
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogMigrationVisrble = false">取 消</el-button>
          <el-button type="primary" @click="handleMigration"
          >确 定</el-button>
        </template>
      </el-dialog>
      <el-dialog
          draggable
          center align-center
          class="border-dialog"
          :lock-scroll="false"
          :title="
          newDrillingRigGroupFromType === 'add' ? '添加钻机班组' : '编辑钻机班组'
        "
          @close="handleCloseGroupDialog"
          v-model="newDrillingRigGroupdialogFormVisible"
          width="400px"
      >
        <el-form
            label-width="100px"
            :inline="true"
            :model="newDrillingRigGroup"
            ref="drillingRigGroupRef"
            :rules="rules1"
        >
          <el-form-item label="班组名称" prop="teamName">
            <el-input
                v-model="newDrillingRigGroup.teamName"

                style="width: 160px"
            ></el-input>
          </el-form-item>
          <el-form-item label="班组队长" prop="captain">
            <el-input
                v-model="newDrillingRigGroup.captain"

                style="width: 160px"
            ></el-input>
          </el-form-item>
          <el-form-item label="班组人员数量">
            <el-input-number
                v-model="newDrillingRigGroup.headcount"
                style="width: 160px"
                controls-position="right"
                :min="0"
                :step="1"
                :precision="0"

            ></el-input-number>
          </el-form-item>
          <el-form-item label="班组描述">
            <el-input
                style="width: 160px"
                v-model="newDrillingRigGroup.description"
                type="textarea"
            ></el-input>
          </el-form-item>
        </el-form>

        <template #footer>
          <el-button @click="newDrillingRigGroupdialogFormVisible = false">取 消</el-button>
          <el-button type="primary" @click="createdRigGroup">确 定</el-button>
        </template>
      </el-dialog>

      <el-dialog
          draggable
          center align-center
          class="border-dialog"
          :lock-scroll="false"
          :title="newDrillingRigFromType === 'add' ? '添加钻机' : '编辑钻机'"
          v-model="drillingRigDialogFormVisible"
          width="400px"
          @close="handleCloseRig"
      >
        <div style="overflow: auto; height: 80%">
          <el-form

              :model="newDrillingRig"
              :rules="rules"
              ref="newDrillingRigRef"
              label-width="100px"
              class="demo-ruleForm"
              :inline="true"
          >
            <el-form-item label="钻机编号">
              <el-input
                  style="width: 160px"
                  v-model="newDrillingRig.drillingRigCode"

              ></el-input>
            </el-form-item>

            <el-form-item label="设备类型" prop="drillingRigType">
              <el-select
                  style="width: 160px"
                  filterable
                  allow-create
                  v-model="newDrillingRig.drillingRigType"
                  placeholder="请选择"

              >
                <el-option v-for="item in drilling_rig_type" :key="item.value" :label="item.label"
                           :value="item.value">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="设备型号" prop="drillingRigModel">
              <el-input
                  style="width: 160px"
                  v-model="newDrillingRig.drillingRigModel"

              ></el-input>
            </el-form-item>

            <el-form-item label="机台高" prop="drillingRigHeight">
              <el-input-number
                  style="width: 160px"

                  v-model="newDrillingRig.drillingRigHeight"
                  :controls="false"
              ></el-input-number>
            </el-form-item>
            <!--            <el-form-item label="钻机班组" prop="drillingRigTeam">-->
            <!--              <el-input-->
            <!--                  disabled="fasle"-->
            <!--                  v-model="newDrillingRig.drillingRigTeam"-->
            <!--                  -->
            <!--              ></el-input>-->
            <!--            </el-form-item>-->
            <el-form-item label="钻机机长" prop="drillingRigCaptain">
              <el-input
                  v-model="newDrillingRig.drillingRigCaptain"
                  style="width: 160px"
              ></el-input>
            </el-form-item>
          </el-form>
        </div>
        <template #footer>
          <el-button
              type="primary"
              @click="submitRigForm">确认
          </el-button>
          <el-button @click="resetForm">重置
          </el-button>
        </template>
      </el-dialog>


      <!--      <div class="content-title">
              钻机列表
            </div>-->
      <div class="content-rig">
        <div class="content-left">
          <div class="left-title">
            <span>钻机班组</span>

            <el-tooltip
                class="item"
                effect="dark"
                content="编辑钻机班组"
                placement="top"
            >
              <i
                  @click="editDrillGroup"
                  class="el-icon-my-edit-mini"
              ></i>
            </el-tooltip>

            <el-tooltip
                class="item"
                effect="dark"
                content="删除钻机班组"
                placement="top"
            >
              <i
                  @click="deleteDrillingRigGroup"
                  :disabled="activeIndex === ''"
                  class="el-icon-my-delete"
              ></i>
            </el-tooltip>
          </div>
          <div class="add-rig-div" @click="handleAddDrillingRigGroup"></div>
          <div class="rig-group-list">
            <el-menu
                class="my-el-menu"
                @select="handleSelect"
                :default-active="activeIndex"
            >
              <el-menu-item
                  class="el-menu-item-style"
                  :index="newDrillingRigGroup.id"
                  v-for="newDrillingRigGroup in newDrillingRigGroupList"
                  :key="newDrillingRigGroup.id"
              >
                <div>{{ newDrillingRigGroup.teamName }}</div>
              </el-menu-item>
            </el-menu>
          </div>
        </div>
        <div class="content-right">
          <div class="right-icon">
            <el-tooltip
                class="item"
                effect="dark"
                content="迁移钻机和班组"
                placement="top"
            >
              <div class="icon-div">
                <i
                    class="el-icon-my-migration"
                    @click="openMigrationDialog"
                >
                </i>
                <span>迁移钻机和班组</span>
              </div>
            </el-tooltip>

            <el-tooltip
                class="item"
                effect="dark"
                content="添加钻机"
                placement="top"
            >
              <div class="icon-div">
                <i class="el-icon-my-add-rig" @click="addDrillRig"> </i>
                <span>添加钻机</span>
              </div>
            </el-tooltip>

            <el-tooltip
                class="item"
                effect="dark"
                content="删除选中"
                placement="top"
            >
              <div class="icon-div">
                <i

                    class="el-icon-my-delete"
                    :disabled="activeIndex == ''"
                    @click="batchDelete"
                >
                </i>
                <span>删除选中</span>
              </div>
            </el-tooltip>
          </div>
          <div class="uk_pagination_table">
            <el-table
                class="rig-table"
                stripe
                :data="tableData"
                @selection-change="handleSelectionChange"
                highlight-current-row
            >
              <el-table-column align="center" type="selection" width="45">
              </el-table-column>
              <el-table-column
                  align="center"
                  prop="drillingRigCode"
                  label="钻机编号"
                  width="180"
              >
              </el-table-column>
              <el-table-column
                  align="center"
                  prop="drillingRigType"
                  label="设备类型"
                  width="180"
              >
              </el-table-column>
              <el-table-column
                  align="center"
                  prop="drillingRigModel"
                  label="设备型号"
                  width="180"
              >
              </el-table-column>
              <el-table-column
                  align="center"
                  prop="drillingRigHeight"
                  label="机台高"
                  width="180"
              >
              </el-table-column>

              <el-table-column
                  align="center"
                  label="钻机班组"
                  width="180"
              >
                <!-- 使用作用域插槽来自定义单元格内容 -->
                <template v-slot="scope">
                  <!-- 假设有一个方法 getTeamNameById 用来根据 id 获取班组名称 -->
                  {{ teamNames[scope.row.belongDrillingGroupId] || getTeamNameById(scope.row.belongDrillingGroupId) }}
                </template>
              </el-table-column>
              <el-table-column
                  align="center"
                  prop="drillingRigCaptain"
                  label="钻机机长"
              ></el-table-column>

              <el-table-column
                  align="center"
                  prop="boreRequireText"
                  label="操作"
                  width="200"
              >
                <template v-slot="scope">
                  <div class="operation-buttons">
                    <el-tooltip
                        class="item"
                        effect="dark"
                        content="编辑钻机"
                        placement="top"
                    >

                      <i
                          @click="editDrillRig(scope.row)"
                          class="el-icon-my-edit"
                      ></i>
                    </el-tooltip>
                    <el-tooltip
                        class="item"
                        effect="dark"
                        content="删除钻机"
                        placement="top"
                    >
                      <i
                          @click="deleteDrillRig(scope.row)"
                          class="el-icon-my-delete"
                      ></i>
                    </el-tooltip>
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div class="my-pagination">
            <!--            <el-pagination
                            @size-change="handleSizeChange"
                            @current-change="handleCurrentChange"
                            :current-page="currentPage"
                            :page-sizes="[10, 15, 20, 30]"
                            :page-size="pageSize"
                            layout="prev, pager, next,sizes"
                            :total="totalNum"
                        >
                        </el-pagination>-->
            <pagination

                :pagerCount="5"
                v-show="totalNum > 0"
                :total="totalNum"
                v-model:page="currentPage"
                v-model:limit="pageSize"
                @pagination="fetchDrillingRigList"/>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import useProjectStore from "@/store/modules/project.js";
import {
  addDrillingRig,
  addDrillingRigGroup,
  copyDrillingRig,
  deleteDrillingRig,
  deleteDrillingRigGroupByIds,
  editDrillingRig,
  editDrillingRigGroup,
  getDrillingRigGroup,
  getDrillingRigGroupList,
  getDrillingRigList,
  getProjectList
} from "@/api/project/drillingrig.js";
import {ElMessage, ElMessageBox} from "element-plus";

const {proxy} = getCurrentInstance()
const {drilling_rig_type} = proxy.useDict("drilling_rig_type")
const projectId = computed(() => useProjectStore().id)
// const projectId = ref(1)

const newDrillingRigGroupFromType = ref('add')
const newDrillingRigFromType = ref('add')

const drillingRigDialogFormVisible = ref(false)
const newDrillingRigGroupdialogFormVisible = ref(false)
const dialogMigrationVisrble = ref(false)
const drillingRigGroupRef = ref(null)
const newDrillingRigRef = ref(null)
const newDrillingRigGroup = ref({})
const newDrillingRig = ref({})
const newDrillingRigGroupList = ref([])
const tableData = ref([])
const projectList = ref([])
const projectId4Migration = ref('')
const migrationProjectLoading = ref(false)
const migrationProjectHasMore = ref(false)
const migrationProjectPage = ref(1)
const migrationProjectPageSize = 20
const migrationProjectTotal = ref(0)
const migrationProjectLoadedCount = ref(0)
const migrationProjectKeyword = ref('')
const rules = {
  drillingRigCode: [
    {required: true, message: '请输入钻机编号', trigger: 'blur'},
  ],
  // drillingRigTeam: [
  //   {required: true, message: '请输入钻机班组', trigger: 'blur'},
  // ],
}
const rules1 = {
  teamName: [
    {required: true, message: '请输入班组名称', trigger: 'blur'},
    {min: 3, max: 10, message: '长度在 3 到 5 个字符', trigger: 'blur'}
  ],
  captain: [
    {required: true, message: '请输入队长名称', trigger: 'blur'}
  ]
}

const activeIndex = ref('')
const selectedIds = ref([])
const teamNames = ref({})  // 存储 id 和班组名称的映射
const currentPage = ref(1)
const pageSize = ref(10)
const totalNum = ref(0)
const lastAddRigGroup = ref({})
const lastAddRig = ref({})
const lastEditRigGroup = ref({})
const lastEditRig = ref({})
onMounted(() => {
  fetchData()
})

const fetchData = () => {
  if (!projectId.value) {
    return;
  }
  fetchDrillingRigGroupList();
}

const handleSelect = (index, indexPath) => {
  // 重新查询钻机列表
  activeIndex.value = index
  fetchDrillingRigList()
}

const fetchDrillingRigGroupList = (selectGroupId) => {
  getDrillingRigGroupList(projectId.value).then((res) => {
    if (res.code === 200) {
      newDrillingRigGroupList.value = res.rows
      if (newDrillingRigGroupList.value.length > 0) {
        if (selectGroupId) {
          activeIndex.value = selectGroupId;
        } else {
          activeIndex.value = newDrillingRigGroupList.value[0].id
        }
        // 查询第一个钻机班组的钻机列表
        fetchDrillingRigList()
      } else {
        //钻机列表也清空
        tableData.value = []
        totalNum.value = 0
        activeIndex.value = ''
      }
    }
  });
}

const fetchDrillingRigList = () => {
  getDrillingRigList(activeIndex.value, currentPage.value, pageSize.value).then((res) => {
    if (res.code === 200) {
      tableData.value = res.rows
      totalNum.value = res.total
      console.log('tableData.value', tableData.value)
    }
  });
}

const editDrillGroup = () => {
  if (!activeIndex.value) {
    ElMessage.warning('请先选择钻机班组')
    return
  }
  newDrillingRigGroupFromType.value = 'edit'
  newDrillingRigGroupdialogFormVisible.value = true
  fetchDrillingRigGroup()
}

const deleteDrillingRigGroup = () => {
  if (!activeIndex.value) {
    ElMessage.warning('请先选择钻机班组')
    return
  }
  ElMessageBox.confirm('此操作将删除该钻机班组及组下所有钻机, 是否继续?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 删除钻机
    deleteDrillingRigGroupByIds(activeIndex.value).then((res) => {
      if (res.code === 200) {
        ElMessage({
          type: 'success',
          message: '删除成功!'
        });
        // 重新查询钻机班组列表
        fetchDrillingRigGroupList()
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


const fetchDrillingRigGroup = () => {
  getDrillingRigGroup(activeIndex.value).then((res) => {
    if (res.code === 200) {
      newDrillingRigGroup.value = res.data
      newDrillingRig.value.drillingRigTeam = newDrillingRigGroup.value?.teamName
    }
  });
}
const editDrillRig = (row) => {
  newDrillingRig.value = JSON.parse(JSON.stringify(row));
  lastEditRig.value = JSON.parse(JSON.stringify(newDrillingRig.value))

  newDrillingRigFromType.value = 'edit'
  drillingRigDialogFormVisible.value = true

  console.log('newDrillingRig.value', newDrillingRig.value)
}

const addDrillRig = () => {
  if (!activeIndex.value) {
    ElMessage.warning('请先选择钻机班组')
    return
  }
  newDrillingRigFromType.value = 'add'
  drillingRigDialogFormVisible.value = true
  newDrillingRig.value = JSON.parse(JSON.stringify(lastAddRig.value))
  // 查询钻机班组 设置钻机班组为当前班组
  fetchDrillingRigGroup()

}


const handleAddDrillingRigGroup = () => {
  newDrillingRigGroupFromType.value = 'add'
  newDrillingRigGroupdialogFormVisible.value = true
  newDrillingRigGroup.value = JSON.parse(JSON.stringify(lastAddRigGroup.value))
  // newDrillingRigGroup.value = {}
}

const createdRigGroup = () => {
  if (!projectId.value) {
    return;
  }
  drillingRigGroupRef.value.validate((valid) => {
    if (valid) {
      // 关闭弹窗
      newDrillingRigGroupdialogFormVisible.value = false
      if (newDrillingRigGroupFromType.value === 'add') {
        // 表单验证通过 添加钻机班组
        addDrillingRigGroup({
          ...newDrillingRigGroup.value,
          belongProjectId: projectId.value,
        }).then((res) => {
          if (res.code === 200) {
            ElMessage.success("新增钻机班组成功")
            fetchDrillingRigGroupList(activeIndex.value)
          }
        });
      } else if (newDrillingRigGroupFromType.value === 'edit') {
        // 编辑钻机班组
        editDrillingRigGroup(newDrillingRigGroup.value).then((res) => {
          if (res.code === 200) {
            ElMessage.success("修改钻机班组成功")
            fetchDrillingRigGroupList(activeIndex.value)
          }
        })
      }

    }
  });
}

// 提交钻机添加 或者 修改
const submitRigForm = () => {
  if (!projectId.value || !activeIndex.value) {
    return;
  }
  newDrillingRigRef.value.validate((valid) => {
    if (valid) {
      // 关闭弹窗
      drillingRigDialogFormVisible.value = false
      if (newDrillingRigFromType.value === 'add') {
        // 表单验证通过 添加钻机班组
        addDrillingRig({
          ...newDrillingRig.value,
          belongProjectId: projectId.value,
          belongDrillingGroupId: activeIndex.value,
        }).then((res) => {
          if (res.code === 200) {
            ElMessage.success("新增钻机成功")
            fetchDrillingRigList()
          }
        });
      } else if (newDrillingRigFromType.value === 'edit') {
        // 编辑钻机
        editDrillingRig(newDrillingRig.value).then((res) => {
          if (res.code === 200) {
            ElMessage.success("修改钻机成功")
            fetchDrillingRigList()
          }
        })
      }

    }
  });
}

const deleteDrillRig = (row) => {
  ElMessageBox.confirm('此操作将删除该钻机, 是否继续?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 删除钻机
    deleteDrillingRig(row.id).then((res) => {
      if (res.code === 200) {
        ElMessage({
          type: 'success',
          message: '删除成功!'
        });
        // 重新查询钻机列表
        fetchDrillingRigList()
      }
    })
  }).catch(() => {
    ElMessage({
      type: 'info',
      message: '取消删除'
    });
  });
}

const handleSelectionChange = (data) => {
  // 使用 map() 方法从每个对象中提取 id，并更新 selectedIds 的值
  selectedIds.value = data.map(item => item.id);
}

const batchDelete = () => {
  if (selectedIds.value.length === 0) {
    return
  }
  ElMessageBox.confirm('此操作将删除选中钻机, 是否继续?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteDrillingRig(selectedIds.value).then((res) => {
      if (res.code === 200) {
        ElMessage.success("删除成功")
        fetchDrillingRigList()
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

let migrationProjectRequestId = 0
let migrationProjectSearchTimer = null
let migrationProjectDropdown = null
let migrationProjectDropdownTimer = null

const mergeMigrationProjects = (rows, reset) => {
  const projectMap = new Map()
  const source = reset ? rows : [...projectList.value, ...rows]
  source.forEach(item => {
    if (item.id && item.id !== projectId.value) {
      projectMap.set(item.id, item)
    }
  })
  projectList.value = Array.from(projectMap.values())
}

const loadMigrationProjects = async ({reset = false, keyword = migrationProjectKeyword.value} = {}) => {
  const normalizedKeyword = (keyword || '').trim()
  if (!reset && (migrationProjectLoading.value || !migrationProjectHasMore.value)) {
    return
  }

  const pageNum = reset ? 1 : migrationProjectPage.value + 1
  if (reset) {
    migrationProjectKeyword.value = normalizedKeyword
    migrationProjectPage.value = 1
    migrationProjectTotal.value = 0
    migrationProjectLoadedCount.value = 0
    migrationProjectHasMore.value = false
    projectList.value = []
  }

  const requestId = ++migrationProjectRequestId
  migrationProjectLoading.value = true
  try {
    const res = await getProjectList({
      projectNameFuzzy: normalizedKeyword || undefined,
      pageNum,
      pageSize: migrationProjectPageSize,
      orderByColumn: 'projectName',
      isAsc: 'asc'
    })
    if (requestId !== migrationProjectRequestId || res.code !== 200) {
      return
    }

    const rows = Array.isArray(res.rows) ? res.rows : []
    migrationProjectPage.value = pageNum
    migrationProjectTotal.value = Number(res.total) || 0
    migrationProjectLoadedCount.value = reset
        ? rows.length
        : migrationProjectLoadedCount.value + rows.length
    mergeMigrationProjects(rows, reset)
    migrationProjectHasMore.value = migrationProjectLoadedCount.value < migrationProjectTotal.value
  } finally {
    if (requestId === migrationProjectRequestId) {
      migrationProjectLoading.value = false
    }
  }
}

const searchMigrationProjects = (query) => {
  clearTimeout(migrationProjectSearchTimer)
  migrationProjectSearchTimer = setTimeout(() => {
    loadMigrationProjects({reset: true, keyword: query})
  }, 300)
}

const handleMigrationProjectScroll = (event) => {
  const target = event.target
  if (target.scrollHeight - target.scrollTop - target.clientHeight <= 24) {
    loadMigrationProjects()
  }
}

const detachMigrationProjectScroll = () => {
  clearTimeout(migrationProjectDropdownTimer)
  if (migrationProjectDropdown) {
    migrationProjectDropdown.removeEventListener('scroll', handleMigrationProjectScroll)
    migrationProjectDropdown = null
  }
}

const attachMigrationProjectScroll = () => {
  detachMigrationProjectScroll()
  migrationProjectDropdownTimer = setTimeout(() => {
    const dropdowns = document.querySelectorAll(
        '.drilling-rig-migration-project-select-popper .el-select-dropdown__wrap'
    )
    migrationProjectDropdown = dropdowns[dropdowns.length - 1] || null
    migrationProjectDropdown?.addEventListener('scroll', handleMigrationProjectScroll)
  })
}

const handleMigrationSelectVisibleChange = (visible) => {
  if (visible) {
    nextTick(attachMigrationProjectScroll)
  } else {
    detachMigrationProjectScroll()
  }
}

const resetMigrationProjectPicker = () => {
  clearTimeout(migrationProjectSearchTimer)
  detachMigrationProjectScroll()
  migrationProjectRequestId++
  migrationProjectLoading.value = false
  migrationProjectKeyword.value = ''
  migrationProjectPage.value = 1
  migrationProjectTotal.value = 0
  migrationProjectLoadedCount.value = 0
  migrationProjectHasMore.value = false
  projectList.value = []
}

const openMigrationDialog = () => {
  clearTimeout(migrationProjectSearchTimer)
  projectId4Migration.value = ''
  dialogMigrationVisrble.value = true
  loadMigrationProjects({reset: true, keyword: ''})
}

onBeforeUnmount(() => {
  resetMigrationProjectPicker()
})

const handleMigration = () => {
  if (!projectId.value) {
    dialogMigrationVisrble.value = false
    ElMessage.warning('项目不存在')
    return;
  }
  if (!projectId4Migration.value) {
    ElMessage.warning('请先选择迁移项目')
    return;
  }
  dialogMigrationVisrble.value = false
  copyDrillingRig(projectId4Migration.value, projectId.value).then((res) => {
    if (res.code === 200) {
      ElMessage.success('迁移成功')
      fetchDrillingRigGroupList()
    }
  })
}

const getTeamNameById = (id) => {
  if (!id) {
    return ''
  }
  getDrillingRigGroup(id).then((res) => {
    if (res.code === 200 && res.data && res.data.teamName) {
      // console.log('res.data.teamName', res.data.teamName)
      console.log('res.data.teamName', res.data.teamName)
      teamNames.value[id] = res.data.teamName;  // 更新 teamNames
    }
  })
}

const handleSizeChange = (newSize) => {
  pageSize.value = newSize
  currentPage.value = 1
  fetchDrillingRigList()
}
const handleCurrentChange = (newPage) => {
  currentPage.value = newPage
  fetchDrillingRigList()
}

const resetForm = () => {
  if (newDrillingRigFromType.value === 'add') {
    newDrillingRig.value = {drillingRigTeam: newDrillingRigGroup.value?.teamName}
    console.log('newDrillingRig.value', newDrillingRig.value)
  } else {
    newDrillingRig.value = JSON.parse(JSON.stringify(lastEditRig.value))
  }
}

function handleCloseGroupDialog() {
  if (newDrillingRigGroupFromType.value === 'add') {
    lastAddRigGroup.value = JSON.parse(JSON.stringify(newDrillingRigGroup.value))
  }
}

function handleCloseRig() {
  if (newDrillingRigFromType.value === 'add') {
    lastAddRig.value = JSON.parse(JSON.stringify(newDrillingRig.value))
  }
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
    display: flex;
    align-items: center;
    gap: 5px;
    border-bottom: 1px solid #f5f5f5;
    font-size: 16px;
    font-weight: 700;
    color: #353535;
  }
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

.uk_pagination ::v-deep .el-pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 32px;
  background: #f5f7fa;
  border-radius: 49px 49px 49px 49px;
}

.rig-table ::v-deep .el-table__body-wrapper table .current-row td {
  font-size: 14px;
  font-weight: 800;

  color: #fd6c40;
  background-color: #f5f7fa;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
}

.rig-table ::v-deep .el-table__body-wrapper table .current-row {
  background-color: #ecf5ff;
  /* background-color: #F5F7FA; */
  opacity: 1;
}

.add-rig-div {
  margin-top: 10px;
  width: 134px;
  height: 70px;
  background: url(../../../../assets/images/projectPage/add-rig-group.png) center no-repeat;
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


:deep(.border-dialog){
  border-radius: 12px;
}
</style>
