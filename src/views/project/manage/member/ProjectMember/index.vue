<template>

    <div class="handle-title">
      <span>项目成员</span>
    </div>
    <div class="member-info-condition">
      <el-button
        type="danger"
        plain
        :disabled="ids.length === 0"
        icon="Delete"
        v-hasPermi="['project:user:remove']"
        @click="handleDelete()"
        >批量移除</el-button
      >
    </div>
    <div class="member-info-table">
        <el-table
          v-loading="loading"
          :data="userList"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="用户名" align="center" prop="userName" />
          <el-table-column label="真实姓名" align="center" width="150" prop="nickName" />
          <el-table-column
            label="用户邮箱"
            align="center"
            width="150"
            prop="email"
            show-overflow-tooltip
          />
          <el-table-column
            label="手机号码"
            align="center"
            width="200"
            show-overflow-tooltip
            prop="phonenumber"
          />
          <el-table-column label="状态" align="center" prop="status">
            <template #default="scope">
              <div class="operation-buttons">
                <el-tag type="success" v-if="scope.row.status == 0" disable-transitions
                  >可用</el-tag
                >
                <el-tag v-if="scope.row.state == 1" type="danger" disable-transitions
                  >不可用</el-tag
                >
              </div>
            </template>
          </el-table-column>
          <el-table-column
            label="操作"
            width="180"
            align="center"
            class-name="small-padding fixed-width"
          >
            <template #default="scope">
              <div class="operation-buttons">
                <el-tooltip class="item" effect="dark" content="移除成员" placement="top">
                  <i
                    class="el-icon-my-delete"
                    v-hasPermi="['project:user:remove']"
                    @click="handleDelete(scope.row)"
                  ></i>
                </el-tooltip>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>

    <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />

</template>

<script setup>
import { getProjectMemberList, deleteProjectMember } from "@/api/project/manage/member";
import useProjectStore from "@/store/modules/project";
import useUserStore from "@/store/modules/user";

const { proxy } = getCurrentInstance();

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  // userId: useUserStore().id,
  projectId: useProjectStore().id,
});

const userList = ref([]);

const showSearch = ref(true);

const total = ref(0);

const loading = ref(false);

const ids = ref([]);

onMounted(() => {
  getList();
});

function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item);
}

function getList() {
  loading.value = true;
  console.log(queryParams.value);
  getProjectMemberList({ ...queryParams.value }).then((res) => {
    if (res.code == 200) {
      userList.value = res.rows;
      total.value = res.total;
    }
    loading.value = false;
  });
}

// 移除成员
function handleDelete(row) {
  if (row) {
    console.log("选择的row:", row);
    console.log("项目信息:", useProjectStore().projectInfo);
    //项目所有者不能删除
    if (row.userId == useProjectStore().projectInfo.projectLeader) {
      proxy.$message({
        message: "项目所有者不能删除",
        type: "warning",
      });
      return;
    }
    proxy.$modal
      .confirm('是否确认删除项目成员"' + row.userName + '"的数据项？')
      .then(function () {
        deleteProjectMember(row.id).then((res) => {
          if (res.code == 200) {
            proxy.$message({
              message: "移除成功",
              type: "success",
            });
            getList();
          }
        });
      });
  } else {
    if (ids.value.length > 0) {
      console.log("选择的ids:", ids.value);
      if (
        ids.value.length == 1 &&
        ids.value[0].userId == useProjectStore().projectInfo.projectLeader
      ) {
        proxy.$message({
          message: "项目所有者不能删除",
          type: "warning",
        });
        return;
      }

      // 排除掉其中userId为 projectLeader的nickName
      const canDeleteIds = ids.value.filter(
        (item) => item.userId !== useProjectStore().projectInfo.projectLeader
      );
      const nickName = canDeleteIds.map((item) => item.nickName);

      let idsArr = canDeleteIds.map((item) => item.id);

      proxy.$modal
        .confirm('是否确认删除项目成员"' + nickName.join(",") + '"的数据项？')
        .then(function () {
          deleteProjectMember(idsArr).then((res) => {
            if (res.code == 200) {
              proxy.$message({
                message: "移除成功",
                type: "success",
              });
              getList();
            }
          });
        });
    }
  }
}
</script>

<style scoped lang="scss">
.member-info-condition{
  height: 50px;
  width: 100%;
  display: flex;
  flex-direction: row;
  margin-top: 20px;
  border-top: 1px solid rgba(53, 53, 53, 0.1);
  padding: 10px;
}
.handle-title{
  font-size: 16px;
  font-weight: 800;
  line-height: 20px;
}
.member-info-table{
  flex: 1;
  overflow-y: auto;
}

.member-info-table :deep(.el-table__header-wrapper) table tr th div {
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 0.5;
  /* -webkit-text-fill-color: transparent; */
}

.member-info-table :deep(.el-table__header-wrapper) table tr {
  height: 36px;
}

.member-info-table :deep(.el-table__body-wrapper) table tr {
  height: 64px;
}

.member-info-table :deep(.el-table__body-wrapper) table tr td div {
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 500;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
  /* -webkit-text-fill-color: transparent; */
}

.member-info-table :deep(.el-table__body-wrapper) table .current-row td div {
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 800;
  color: #030229;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
}

/* 项目名称下划线 */
.table-project-name:hover,
.member-info-table :deep(.el-table__body-wrapper) table .current-row .table-project-name {
  width: fit-content;
  font-size: 14px;
  font-family: PingFang SC-Heavy, PingFang SC;
  font-weight: 800;
  color: #fd6c40;
  border-bottom: 2px solid #fd6c40;
  padding-bottom: 3px;
}

.member-info-content :deep(.el-table__header-wrapper) table tr {
  background: #f5f7fa;
}

.member-info-content :deep(.el-table__header-wrapper) table tr th {
  height: 48px;
  padding: 0px;
  text-align: center;
  font-size: 14px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: rgba(3, 2, 41, 0.5);
  line-height: 16px;
  -webkit-background-clip: text;

  border: none;
}

.member-info-content :deep(.el-table__header-wrapper) table tr th div {
  height: 24px;
  margin: 12px 0px;
  border-right: 1px solid #d9d9d9;
}

.member-info-content :deep(.el-table__header-wrapper) table tr th:nth-child(6) div {
  height: 24px;
  margin: 12px 0px;
  border-right: 0px;
}
</style>
