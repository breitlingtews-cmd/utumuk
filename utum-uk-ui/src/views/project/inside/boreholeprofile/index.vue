<template>
  <div class="base-container-out">
    <div class="base-container-in" style="flex-direction: row; padding: 20px">
      <div class="profile">
        <div class="list" v-show="listTarget == 'list'">
          <h4>剖面图列表</h4>
          <div class="bthandle">
            <el-button @click="dialogFormVisible = true" type="primary" link>
              添加剖面图
            </el-button>
          </div>

          <div class="content">
            <el-empty description="没有剖面图" v-show="totalNum == 0" />

            <div class="bore-item" v-for="item in profileList">
              <el-card shadow="hover">
                <div class="top">
                  <span>{{ item.profileName }}</span>

                  <el-popconfirm
                    confirm-button-text="确认"
                    cancel-button-text="取消"
                    icon-color="#626AEF"
                    title="确认删除当前剖面图嘛？"
                    @confirm="deleBoreHoleProfile(item.id)"
                  >
                    <template #reference>
                      <el-button type="danger" link>删除</el-button>
                    </template>
                  </el-popconfirm>
                </div>
                <div class="bottom">
                  <div class="bottom-pos">
                    <el-icon><UserFilled /></el-icon>
                    <span>{{ item.createBy }}</span>
                  </div>
                  <div class="operate-text">
                    <span style="color: #67c23a" @click="switchDetail(item)">详情</span>
                  </div>
                </div>
              </el-card>
            </div>
          </div>

          <pagination
            :pagerCount="3"
            v-show="totalNum > 0"
            :total="totalNum"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            layout="sizes, prev, pager, next"
            @pagination="getBoreHoleProfile"
          />
        </div>
        <div class="info" v-show="listTarget == 'detail'">
          <div class="back-button" @click="back()">
            <el-icon size="20">
              <Back />
            </el-icon>
            <span> 返回列表 </span>
          </div>
          <detail
            :drillHolePointList="drillHolePointList"
            :item="currentProfile"
            :currentBoreholeId="currentBoreholeId"
            @removeId="removeId"
            @saveBoreholeId="saveBoreholeId"
            @updateCurrentBoreholeId="updateCurrentBoreholeId"
          ></detail>
        </div>
      </div>
      <div class="handle">
        <el-switch
          style="margin-right: 20px"
          v-model="mapOrCvans"
          active-text="地图平面"
          inactive-text="作图平面"
        />
        <profileMap
          v-show="mapOrCvans"
          :drillHolePointList="drillHolePointList"
          :currentBoreholeId="currentBoreholeId"
          @click_borehole="addboreIds"
        ></profileMap>

        <draw
          v-if="!mapOrCvans"
          :currentBoreholeId="currentBoreholeId"
          v-model="currentProfile.profileData"
        ></draw>
      </div>

      <!-- 添加 -->
      <el-dialog v-model="dialogFormVisible" title="添加剖面图" width="400">
        <el-form ref="dialogForm" :rules="rules" :model="form">
          <el-form-item prop="profileName" label="剖面图名称">
            <el-input v-model="form.profileName" autocomplete="off" />
          </el-form-item>
        </el-form>
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="dialogFormVisible = false">取消</el-button>
            <el-button type="primary" @click="submitProfile"> 确认 </el-button>
          </div>
        </template>
      </el-dialog>
    </div>
  </div>
</template>
<script setup>
import useProjectStore from "@/store/modules/project.js";
import {
  listProfile,
  addProfile,
  updateProfile,
  delProfile,
} from "@/api/project/inside/profile.js";
import detail from "./detail/index.vue";
import profileMap from "./map/index.vue";
import draw from "./draw/index.vue";
import { onMounted } from "vue";
import { getBoreHoleListWithGeom } from "@/api/project/drillingdata.js";
import { ElMessage } from "element-plus";

const { proxy } = getCurrentInstance();
const projectId = computed(() => useProjectStore().id);
const drillHolePointList = ref([]);

onMounted(() => {
  getBoreHoleProfile();
});

const mapOrCvans = ref(true);

const profileList = ref([]);
const totalNum = ref(0);
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
});
const getBoreHoleProfile = async () => {
  queryParams.value.projectId = projectId.value;
  let res = await listProfile(queryParams.value);
  profileList.value = res.rows;
  totalNum.value = res.total;

  // 查询所有钻孔,画出钻孔
  getBoreHoleListWithGeom(projectId.value).then((res) => {
    console.log("初始钻孔列表", res);
    if (res.code === 200) {
      drillHolePointList.value = res.data;
    }
  });
};

const dialogFormVisible = ref(false);
const form = ref({
  profileName: "",
  profileData: "{}",
  boreholeId: "[]",
  projectId: "",
});

const rules = ref({
  profileName: [
    { required: true, message: "请填写剖面图名称", trigger: "blur" },
    { min: 3, max: 40, message: "长度为3-40的字符串", trigger: "blur" },
  ],
});

const dialogForm = ref(null);

const submitProfile = () => {
  form.value.projectId = projectId.value;
  dialogForm.value.validate((valid, fields) => {
    if (valid) {
      addProfile(form.value).then((res) => {
        if (res.code == 200) {
          dialogFormVisible.value = false;
          getBoreHoleProfile();
        }
      });
    } else {
      console.log("error submit!", fields);
    }
  });
};

const deleBoreHoleProfile = (id) => {
  delProfile({ ids: [id] }).then((res) => {
    if (res.code == 200) {
      ElMessage({ message: "删除成功", type: "success" });
      getBoreHoleProfile();
    } else {
      ElMessage({ message: res.msg, type: "error" });
    }
  });
};

const currentProfile = ref({
  id: "",
  profileName: "",
  profileData: "",
  boreholeId: "",
  projectId: "",
});
const currentBoreholeId = ref([]);

const listTarget = ref("list");

const switchDetail = (item) => {
  currentProfile.value = item;
  listTarget.value = "detail";
  currentBoreholeId.value = JSON.parse(currentProfile.value.boreholeId);
};

const back = () => {
  listTarget.value = "list";
  currentProfile.value = {
    id: "",
    profileName: "",
    profileData: "",
    boreholeId: "",
    projectId: "",
  };
  currentBoreholeId.value = [];
};

const addboreIds = (newIds) => {
  console.log("事件触发：", newIds);
  if (listTarget.value == "detail") {
    // currentBoreholeId.value 与ids数组合并去重
    // 获取当前已有的钻孔ID数组
    const currentIds = currentBoreholeId.value;
    const mergedIds = [...currentIds, ...newIds];
    const uniqueIds = Array.from(new Set(mergedIds));
    currentBoreholeId.value = uniqueIds;
  }
};

const updateCurrentBoreholeId = (newIds) => {
  if (listTarget.value == "detail") {
    currentBoreholeId.value = newIds;
  }
};

const removeId = (id) => {
  if (listTarget.value == "detail") {
    // 获取当前已有的钻孔ID数组
    const currentIds = currentBoreholeId.value;
    currentBoreholeId.value = currentIds.filter((item) => item != id);
  }
};

const saveBoreholeId = () => {
  currentProfile.value.boreholeId = JSON.stringify(currentBoreholeId.value);
  updateProfile(currentProfile.value).then((res) => {
    if (res.code == 200) {
      getBoreHoleProfile();
      ElMessage.success("保存成功");
    }
  });
};
</script>

<style scoped lang="scss">
.profile {
  flex-direction: column;
  width: 500px;
  height: 100%;
  background-color: #ffffff;
  border-radius: 20px;
  padding: 20px 10px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.12), 0 0 6px rgba(0, 0, 0, 0.04);
  .bthandle {
    text-align: end;
  }
  .list {
    height: 100%;
    display: flex;
    flex-direction: column;
    .content {
      display: flex;
      flex-direction: column;
      width: 100%;
      flex: 1;
      overflow-y: auto;
      align-items: center;
      padding-top: 10px;
    }

    .bore-item {
      margin-top: 10px;
      display: flex;
      flex-direction: column;
      width: 360px;
      cursor: pointer;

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
        align-items: center;
      }

      .operate-text {
        display: flex;
        gap: 20px;

        span {
          cursor: pointer;
        }
      }
    }
  }
  .info {
    .back-button {
      width: 100px;
      display: flex;
      gap: 5px;
      cursor: pointer;
      font-size: 16px;
    }
    height: 100%;
  }
}
.handle {
  align-items: end;
  margin-left: 20px;
  flex: 1;
  height: 100%;
  border-radius: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.12), 0 0 6px rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
}
</style>
