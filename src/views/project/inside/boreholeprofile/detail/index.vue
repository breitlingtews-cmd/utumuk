<template>
  <div class="info-container">
    <div class="profile-info">
      <div class="info-title">基本信息</div>
      <div class="profile-content">
        <div>
          <span>剖面图名称：</span>
          <span>{{ item.profileName }}</span>
        </div>
        <div>
          <span>创建人：</span>
          <span>{{ item.createBy }}</span>
        </div>
        <div>
          <span>创建时间：</span>
          <span>{{ item.createTime }}</span>
        </div>
      </div>
      <div class="info-title">
        钻孔列表
        <el-button @click="dialogVisible = true" type="primary" link>
          添加钻孔
        </el-button>

        <el-dialog v-model="dialogVisible" title="选择钻孔">
          <el-input v-model="searchQuery" placeholder="搜索钻孔..."></el-input>
          <div style="height: 300px; overflow-y: auto">
            <el-checkbox-group v-model="selectedBoreholeIds">
              <el-checkbox
                v-for="hole in filteredDrillHoles"
                :label="hole.id"
                :key="hole.id"
              >
                {{ hole.boreholeCode }}
              </el-checkbox>
            </el-checkbox-group>
          </div>
          <span slot="footer" class="dialog-footer">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" @click="saveSelection(currentBoreholeId)"
              >保存选择</el-button
            >
          </span>
        </el-dialog>
      </div>

      <div class="tag-list">
        <el-tag
          class="list-tag"
          v-for="id in currentBoreholeId"
          closable
          @close="removeId(id)"
          :type="getDrillHolePoint(id).geom.length > 0 ? 'success' : 'danger'"
        >
          {{ getDrillHolePoint(id).boreholeCode }}
        </el-tag>
      </div>

      <div class="bt-handle">
        <el-button type="primary" @click="save()">保存</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from "vue";
import { defineProps, defineEmits } from "vue";
import useProjectStore from "@/store/modules/project";

const props = defineProps({
  item: Object,
  currentBoreholeId: Array,
  drillHolePointList: Array,
});

const projectStore = useProjectStore();
const dialogVisible = ref(false);
const searchQuery = ref("");
const selectedBoreholeIds = ref([...props.currentBoreholeId]); // 本地副本

const filteredDrillHoles = computed(() => {
  return props.drillHolePointList.filter((hole) =>
    hole.boreholeCode.toLowerCase().includes(searchQuery.value.toLowerCase())
  );
});

const emit = defineEmits([
  "updateCurrentBoreholeId",
  "saveBoreholeId",
  "updateCurrentBoreholeId",
]);

// 根据id查询钻孔信息
const getDrillHolePoint = (id) => {
  return props.drillHolePointList.find((hole) => hole.id === id);
};

const save = () => {
  emit("saveBoreholeId");
};
const removeId = (id) => {
  emit("removeId", id);
};

// 同步选中状态，当 prop 更新时，本地状态也应该更新
watch(
  () => props.currentBoreholeId,
  (newIds) => {
    selectedBoreholeIds.value = [...newIds];
  }
);

const saveSelection = () => {
  console.log(selectedBoreholeIds.value);
  emit("updateCurrentBoreholeId", selectedBoreholeIds.value); // 发送更新的 ID 列表
  dialogVisible.value = false; // 关闭弹窗
};
</script>

<style scoped lang="scss">
.info-container {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  gap: 30px;
  flex: 1;
}
.profile-info {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;

  .tag-list {
    flex: 1;
    overflow-y: auto;
  }
  .profile-content {
    display: flex;
    flex-direction: column;
    width: 100%;
    background-color: rgb(232, 237, 255);
    padding: 20px;
    gap: 5px;
    border-radius: 10px;
  }

  .info-title {
    font-size: 16px;
    font-weight: 600;
    margin-top: 10px;
    display: flex;
    justify-content: space-between;
  }

  .list-tag {
    margin: 5px;
    width: 95%;
    justify-content: space-between;
  }

  .bt-handle {
    display: flex;
    justify-content: end;
    margin-bottom: 20px;
  }
}
</style>
