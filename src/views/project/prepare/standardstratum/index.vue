<template>
  <!--  <div class="container">
      <div class="content-container">-->
  <div class="base-container-out">
    <div class="base-container-in">
      <el-dialog
          :title="formType==='add'?'添加标准层':'编辑标准层'"
          v-model="dialogFormVisible"
          draggable
          center align-center
          class="new-standardstratum-dialog"
          :lock-scroll="false"
          width="800px"
          @close="handleCloseDialog"
      >
        <div style="overflow: auto; height: 80%">
          <el-form
              style="overflow: auto"
              :model="newStratum"
              :rules="rules"
              ref="newStratumRef"
              label-width="100px"
              class="demo-ruleForm"
              :inline="true"

          >
            <el-form-item label="地层编号" prop="layerCode">
              <el-input
                  v-model="layerCode1"

                  style="width: 54px"
              ></el-input
              >&nbsp;&nbsp;&nbsp;-&nbsp;&nbsp;&nbsp;<el-input
                v-model="layerCode2"

                style="width: 54px"
            ></el-input
            >&nbsp;&nbsp;&nbsp;-&nbsp;&nbsp;&nbsp;<el-input
                v-model="layerCode3"

                style="width: 54px"
            ></el-input>
            </el-form-item>

            <el-form-item label="地层类型" prop="layerType">
              <el-select
                  clearable
                  v-model="newStratum.layerType"
                  placeholder="请选择"
                  style="width: 220px"
                  @change="handleTypeChange(newStratum.layerType)"
              >
                <el-option
                    v-for="item in layer_type"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="地层名称" prop="layerName">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newStratum.layerName"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layerNameList"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>

              <!-- <el-input v-model="newStratum.layerName" ></el-input> -->
            </el-form-item>

            <el-form-item label="地层年代" prop="layerAge">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newStratum.layerAge"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_age"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>

              <!-- <el-input v-model="newStratum.layerAge" ></el-input> -->
            </el-form-item>
            <el-form-item label="地层成因" prop="layerOrigin">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newStratum.layerOrigin"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_origin"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>

              <!-- <el-input v-model="newStratum.layerOrigin" ></el-input> -->
            </el-form-item>

            <el-form-item label="颜色" prop="layerColor">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newStratum.layerColor"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_color"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
              <!-- <el-input v-model="newStratum.layerColor" ></el-input> -->
            </el-form-item>
            <el-form-item label="状态" prop="layerState" v-show="false">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newStratum.layerState"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_state"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
              <!-- <el-input v-model="newStratum.layerState" ></el-input> -->
            </el-form-item>

            <el-form-item label="湿度" prop="layerHumidity">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newStratum.layerHumidity"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_humidity"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
              <!-- <el-input v-model="newStratum.layerHumidity" ></el-input> -->
            </el-form-item>

            <el-form-item label="风化程度" prop="weatheringDegree">
              <el-select
                  style="width: 220px"
                  clearable
                  v-model="newStratum.weatheringDegree"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in weathering_degree"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>

              <!-- <el-input
              v-model="newStratum.weatheringDegree"

            ></el-input> -->
            </el-form-item>
            <el-form-item label="完整程度" prop="layerCompleteness">
              <el-select
                  style="width: 220px"
                  clearable
                  v-model="newStratum.layerCompleteness"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_completeness"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
              <!-- <el-input
              v-model="newStratum.layerCompleteness"

            ></el-input> -->
            </el-form-item>

            <el-form-item label="坚硬硬度" prop="layerHardness">
              <el-select
                  style="width: 220px"
                  clearable
                  v-model="newStratum.layerHardness"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_hardness"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
              <!-- <el-input v-model="newStratum.layerHardness" ></el-input> -->
            </el-form-item>
            
            <el-form-item label="密实度" prop="layerDensity" v-show="newStratum.layerType === '土层'">
              <el-select
                  style="width: 220px"
                  clearable
                  v-model="newStratum.layerDensity"
                  placeholder="请选择"
              >
                <el-option
                    v-for="item in layer_density"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="可塑性" prop="layerPlasticity" v-show="newStratum.layerType === '土层'">
              <el-select
                  style="width: 220px"
                  clearable
                  v-model="newStratum.layerPlasticity"
                  placeholder="请选择"
              >
                <el-option
                    v-for="item in layer_plasticity"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="地层描述" prop="projectDescription">
              <el-input
                  style="width: 220px"
                  type="textarea"
                  v-model="newStratum.layerDescription"

              ></el-input>
            </el-form-item>
            <br/>
            <el-form-item label="柱状图颜色" prop="histogramColor" style="width: 320px">
              <el-color-picker
                  v-model="newStratum.histogramColor"
                  size="large"
              ></el-color-picker>
              <!-- <el-input v-model="newStratum.histogramColor" ></el-input> -->
            </el-form-item>
            <el-form-item label="图片" prop="imageUrl">
              <el-upload
                  class="avatar-uploader"
                  action="void"
                  :auto-upload="false"
                  :on-change="imagHandleChange"
                  :show-file-list="false"
                  :before-upload="beforeAvatarUpload"
                  :limit="5"

              >
                <div style="display: flex;flex-wrap: wrap">
                  <img
                      v-for="(url, index) in uploadImageUrls"
                      :key="index"
                      :src="url"
                      class="avatar"
                      style="width: 78px; height: 78px; margin-right: 10px;"
                      alt=""/>
                </div>

                <!--                <div v-for="(url, index) in uploadImageUrls" :key="index" class="avatar-container">
                                  <img
                                      :src="url"
                                      class="avatar"
                                      style="width: 78px; height: 78px;"
                                      alt=""
                                  />

                                </div>-->
                <el-icon class="avatar-uploader-icon">
                  <Plus/>
                </el-icon>
              </el-upload>
            </el-form-item>
            <br/>
          </el-form>
        </div>
        <template #footer>
          <el-button type="primary" @click="submitAddStratum">确定</el-button>
          <el-button @click="resetForm">重置</el-button>
        </template>
      </el-dialog>


      <el-dialog
          title="插入标准层"
          draggable
          center align-center
          class="insert-standardstratum-dialog"
          :lock-scroll="false"
          v-model="insertDialogFormVisible"
          width="800px"

      >
        <div style="overflow: auto; height: 80%">
          <el-form
              style="overflow: auto"
              :model="newInsertStratum"
              :rules="rules"
              ref="newInsertStratumRef"
              label-width="100px"
              class="demo-ruleForm"
              :inline="true"

          >

            <el-form-item label="插入层级" prop="level">
              <el-radio-group v-model="level" class="ml-4">
                <el-radio :label="1">主层</el-radio>
                <el-radio :label="2">次层</el-radio>
                <el-radio :label="3">亚层</el-radio>
              </el-radio-group>
            </el-form-item>


            <el-form-item label="地层编号" prop="insertCode" style="width: 320px">

              <div>
                <el-input
                    v-model="newInsertStratum.mainLayerCode"

                    style="width: 54px"
                ></el-input>
              </div>

              <div v-if="level === 2||level === 3"> &nbsp;&nbsp;&nbsp;-&nbsp;&nbsp;&nbsp;<el-input
                  v-model="newInsertStratum.subLayerCode"
                  style="width: 54px"
              ></el-input>
              </div>
              <div v-if="level === 3">
                &nbsp;&nbsp;&nbsp;-&nbsp;&nbsp;&nbsp;<el-input
                  v-model="newInsertStratum.tertiaryLayerCode"
                  style="width: 54px"
              ></el-input>
              </div>

            </el-form-item>

            <el-form-item label="地层类型" prop="layerType">
              <el-select
                  clearable
                  v-model="newInsertStratum.layerType"
                  placeholder="请选择"
                  style="width: 220px"
                  @change="handleTypeChange(newInsertStratum.layerType)"
              >
                <el-option
                    v-for="item in layer_type"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="地层名称" prop="layerName">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newInsertStratum.layerName"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layerNameList"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>

              <!-- <el-input v-model="newStratum.layerName" ></el-input> -->
            </el-form-item>

            <el-form-item label="地层年代" prop="layerAge">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newInsertStratum.layerAge"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_age"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>

              <!-- <el-input v-model="newStratum.layerAge" ></el-input> -->
            </el-form-item>
            <el-form-item label="地层成因" prop="layerOrigin">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newInsertStratum.layerOrigin"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_origin"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>

              <!-- <el-input v-model="newStratum.layerOrigin" ></el-input> -->
            </el-form-item>

            <el-form-item label="颜色" prop="layerColor">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newInsertStratum.layerColor"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_color"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
              <!-- <el-input v-model="newStratum.layerColor" ></el-input> -->
            </el-form-item>
            <el-form-item label="状态" prop="layerState" v-show="false">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newInsertStratum.layerState"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_state"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
              <!-- <el-input v-model="newStratum.layerState" ></el-input> -->
            </el-form-item>

            <el-form-item label="湿度" prop="layerHumidity">
              <el-select
                  style="width: 220px"
                  clearable
                  filterable
                  allow-create
                  v-model="newInsertStratum.layerHumidity"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_humidity"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
              <!-- <el-input v-model="newStratum.layerHumidity" ></el-input> -->
            </el-form-item>

            <el-form-item label="风化程度" prop="weatheringDegree">
              <el-select
                  style="width: 220px"
                  clearable
                  v-model="newInsertStratum.weatheringDegree"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in weathering_degree"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>

              <!-- <el-input
              v-model="newStratum.weatheringDegree"

            ></el-input> -->
            </el-form-item>
            <el-form-item label="完整程度" prop="layerCompleteness">
              <el-select
                  style="width: 220px"
                  clearable
                  v-model="newInsertStratum.layerCompleteness"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_completeness"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
              <!-- <el-input
              v-model="newStratum.layerCompleteness"

            ></el-input> -->
            </el-form-item>

            <el-form-item label="坚硬硬度" prop="layerHardness">
              <el-select
                  style="width: 220px"
                  clearable
                  v-model="newInsertStratum.layerHardness"
                  placeholder="请选择"

              >
                <el-option
                    v-for="item in layer_hardness"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
              <!-- <el-input v-model="newStratum.layerHardness" ></el-input> -->
            </el-form-item>
            
            <el-form-item label="密实度" prop="layerDensity" v-show="newInsertStratum.layerType === '土层'">
              <el-select
                  style="width: 220px"
                  clearable
                  v-model="newInsertStratum.layerDensity"
                  placeholder="请选择"
              >
                <el-option
                    v-for="item in layer_density"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="可塑性" prop="layerPlasticity" v-show="newInsertStratum.layerType === '土层'">
              <el-select
                  style="width: 220px"
                  clearable
                  v-model="newInsertStratum.layerPlasticity"
                  placeholder="请选择"
              >
                <el-option
                    v-for="item in layer_plasticity"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                >
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="地层描述" prop="projectDescription">
              <el-input
                  style="width: 220px"
                  type="textarea"
                  v-model="newInsertStratum.layerDescription"

              ></el-input>
            </el-form-item>
            <br/>
            <el-form-item label="柱状图颜色" prop="histogramColor" style="width: 320px">
              <el-color-picker
                  v-model="newInsertStratum.histogramColor"
                  size="large"
              ></el-color-picker>
              <!-- <el-input v-model="newStratum.histogramColor" ></el-input> -->
            </el-form-item>
            <el-form-item label="图片" prop="imageUrl">
              <el-upload
                  class="avatar-uploader"
                  action="void"
                  :auto-upload="false"
                  :on-change="insertImagHandleChange"
                  :show-file-list="false"
                  :before-upload="beforeAvatarUpload"
              >
                <div style="display: flex;flex-wrap: wrap">
                  <img
                      v-for="(url, index) in insertUploadImageUrls"
                      :key="index"
                      :src="url"
                      class="avatar"
                      style="width: 78px; height: 78px; margin-right: 10px;"
                      alt=""/>
                </div>
                <el-icon class="avatar-uploader-icon">
                  <Plus/>
                </el-icon>
              </el-upload>
            </el-form-item>
            <br/>
          </el-form>
        </div>
        <template #footer>
          <el-button type="primary" @click="submitInsertStratum">确定</el-button>
          <el-button @click="insertDialogFormVisible=false">取消</el-button>
        </template>
      </el-dialog>


      <el-dialog
          title="导入excel"
          v-model="uploadFileDilog"
          draggable
          center align-center
          class="excel-dialog"
          :lock-scroll="false"
          width="400px"
      >
        <el-upload
            ref="upload"
            class="upload-demo"
            drag
            multiple
            accept=".xls,.xlsx"
            :on-change="handleChange"
            :on-remove="handleRemove"
            :auto-upload="false"
            :file-list="uploadFileList"
            :limit="1"
            action="void"
        >
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">将文件拖到此处,或<em>点击上传</em></div>
          <div class="el-upload__tip" slot="tip">
            只能上传excel文件,建议单次数据量不超过500条
          </div>
        </el-upload>
        <template #footer>
          <el-button @click="uploadFileDilog = false">取 消</el-button>
          <el-button type="primary" @click="submitUpload">确 定</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="dialogimageUrlVisrble" width="40%" center>
        <el-image v-for="(url, index) in dialogimageUrls" :preview-src-list="dialogimageUrls" :src="url"
                  style="width: 30%"></el-image>
      </el-dialog>

      <el-dialog
          title="迁移标准层"
          draggable
          center align-center
          class="migration-dialog"
          :lock-scroll="false"
          v-model="dialogMigrationVisible"
          width="30%"
          @closed="resetMigrationProjectPicker"
      >
        <span style="font-size: 16px; color: #0084ff"
        >选择一个项目,将所选项目的标准层迁移到此项目中。</span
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
                popper-class="migration-project-select-popper"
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
          <el-button @click="dialogMigrationVisible = false">取 消</el-button>
          <el-button type="primary" @click="handleMigration">确 定</el-button>
        </template>
      </el-dialog>
      <!--      <div class="content-title">
              标准层配置
            </div>-->
      <div class="right-icon">
        <el-tooltip
            class="item"
            effect="dark"
            content="迁移标准层"
            placement="top"
        >
          <div class="icon-div">
            <i class="el-icon-my-migration" @click="openMigrationDialog">
            </i>
            <span>迁移标准层</span>
          </div>
        </el-tooltip>

        <el-tooltip
            class="item"
            effect="dark"
            content="添加标准层"
            placement="top"
        >
          <div class="icon-div">
            <i class="el-icon-my-add-rig" @click="handleAdd"> </i>
            <span>添加标准层</span>
          </div>
        </el-tooltip>

        <el-tooltip
            class="item"
            effect="dark"
            content="插入标准层"
            placement="top"
        >
          <div class="icon-div">
            <i class="el-icon-my-add" @click="handleInsert"> </i>
            <span>插入标准层</span>
          </div>
        </el-tooltip>

        <el-tooltip
            class="item"
            effect="dark"
            content="上传地层"
            placement="top"
        >
          <div class="icon-div">
            <i class="el-icon-my-upload" @click="uploadFileDilog = true"> </i>
            <span>上传地层</span>
          </div>
        </el-tooltip>

        <el-tooltip
            class="item"
            effect="dark"
            content="下载模板"
            placement="top"
        >
          <div class="icon-div">
            <i class="el-icon-my-download" @click="importTemplate">
            </i>
            <span>下载模板</span>
          </div>
        </el-tooltip>

        <el-tooltip
            class="item"
            effect="dark"
            content="导出标准层"
            placement="top"
        >
          <div class="icon-div">
            <i class="el-icon-my-excel" @click="exportStandardStratum">
            </i>
            <span>导出标准层</span>
          </div>
        </el-tooltip>

        <el-tooltip
            class="item"
            effect="dark"
            content="删除选中"
            placement="top"
        >
          <div class="icon-div">
            <i class="el-icon-my-delete" @click="batchDeleteStratum"> </i>
            <span>删除选中</span>
          </div>
        </el-tooltip>
      </div>
      <div class="uk_pagination_table">
        <el-table
            stripe
            :data="tableData"
            @selection-change="handleSelectionChange"
            class="stratum-table"
            highlight-current-row
        >
          <el-table-column align="center" type="selection" width="45"></el-table-column>
          <el-table-column align="center" prop="layerCode" label="地层编号" >
          </el-table-column>
          <el-table-column prop="layerType" align="center" label="地层类型" >
          </el-table-column>
          <el-table-column prop="layerName" align="center" label="地层名称" >
          </el-table-column>
          <el-table-column align="center" prop="layerAge" show-overflow-tooltip  label="地层年代" >
          </el-table-column>
          <el-table-column align="center" prop="layerOrigin" label="地层成因" >
          </el-table-column>
          <el-table-column align="center" prop="layerColor" label="颜色" >
          </el-table-column>

          <el-table-column align="center" prop="layerState" label="状态"  v-if="false">
          </el-table-column>
          <el-table-column align="center" prop="layerHumidity" label="湿度" >
          </el-table-column>
          <el-table-column
              prop="weatheringDegree"
              label="风化程度"
              align="center"
          >
          </el-table-column>
          <el-table-column
              prop="layerCompleteness"
              label="完整程度"
              align="center"
          >
          </el-table-column>
          <el-table-column align="center" prop="layerHardness" label="坚硬程度">
          </el-table-column>
          <el-table-column align="center" prop="layerDensity" label="密实度" >
          </el-table-column>
          <el-table-column align="center" prop="layerPlasticity" label="可塑性" >
          </el-table-column>
          <el-table-column align="center" prop="layerDescription" show-overflow-tooltip  label="地层描述">
          </el-table-column>
          <el-table-column align="center" prop="boreRequireText" label="操作" width="160px" >
            <template v-slot="scope">
              <div class="row-icon">
                <el-tooltip
                    class="item"
                    effect="dark"
                    content="编辑地层"
                    placement="top"
                >

                  <div class="icon-div-row">
                    <i class="edit-in-row" @click="editStratum(scope.row)"></i>
                    <span>编辑地层</span>
                  </div>

                </el-tooltip>

                <el-tooltip
                    class="item"
                    effect="dark"
                    content="查看图片"
                    placement="top"
                >

                  <div class="icon-div-row">
                    <i class="image-in-row" @click="viewImage(scope.row)"></i>
                    <span>查看图片</span>
                  </div>

                </el-tooltip>

                <el-tooltip
                    class="item"
                    effect="dark"
                    content="删除地层"
                    placement="top"
                >
                  <!-- <el-button

                    @click="deleteStratum(scope.row)"
                    icon="el-icon-delete"

                    style="
                      font-size: 16px;
                      padding: 5px;
                      float: left;
                      margin-left: 10px;
                    "
                  ></el-button> -->

                  <div class="icon-div-row">
                    <i class="delete-in-row" @click="deleteStratum(scope.row)"></i>
                    <span>删除地层</span>
                  </div>
                </el-tooltip>

              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div class="my-pagination">
        <!--        <el-pagination
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                    :current-page.sync="currentPage"
                    :page-sizes="[10, 15, 20, 30]"
                    :page-size.sync="pageSize"
                    layout="prev, pager, next,sizes"
                    :total="totalNum"
                    :pager-count="4"
                >
                </el-pagination>-->

        <pagination
            :pagerCount="5"
            v-show="totalNum > 0"
            :total="totalNum"
            v-model:page="currentPage"
            v-model:limit="pageSize"
            @pagination="fetchStandardStratumList"/>
      </div>
    </div>
  </div>
</template>

<script setup>
import useProjectStore from "@/store/modules/project.js";
import {
  addStandardStratum,
  copyStandardStratum, deleteStandardStratum, editStandardStratum,
  getStandardStratumList,
  importStandardStratum, insertStandardStratum, templateStandardStratum, uploadStandardStratumImage
} from "@/api/project/standardstratum.js";
import {ElMessage, ElMessageBox} from "element-plus";
import {Close, Plus} from "@element-plus/icons-vue";
import {
  getProjectList
} from "@/api/project/drillingrig.js";
import {isInterceptResponse} from '@/utils/request'

const {proxy} = getCurrentInstance()
const {
  layer_age,
  layer_name_tu,
  layer_name_yan,
  layer_name_kd,
  layer_type,
  layer_color,
  layer_state,
  layer_humidity,
  layer_origin,
  weathering_degree,
  layer_completeness,
  layer_hardness,
  layer_density,
  layer_plasticity
} = proxy.useDict("layer_age", "layer_name_tu", "layer_name_yan", "layer_name_kd", "layer_type", "layer_color", "layer_state"
    , "layer_humidity", "layer_origin", "weathering_degree", "layer_completeness", "layer_hardness", "layer_density", "layer_plasticity")
const tableData = ref([])
const layerCode1 = ref('');
const layerCode2 = ref('');
const layerCode3 = ref('');

const lastEditLayerCode1 = ref('');
const lastEditLayerCode2 = ref('');
const lastEditLayerCode3 = ref('');

const lastAddLayerCode1 = ref('');
const lastAddLayerCode2 = ref('');
const lastAddLayerCode3 = ref('');

const dialogFormVisible = ref(false);
const insertDialogFormVisible = ref(false);
const dialogMigrationVisible = ref(false);
const uploadFileDilog = ref(false);

const currentPage = ref(1)
const pageSize = ref(10)
const totalNum = ref(0)
const newStratum = ref({})
const newInsertStratum = ref({})
const newStratumRef = ref(null)
const newInsertStratumRef = ref(null)
const projectId = computed(() => useProjectStore().id)

// const projectId = ref(1)
const projectId4Migration = ref('')
const migrationProjectLoading = ref(false)
const migrationProjectHasMore = ref(false)
const migrationProjectPage = ref(1)
const migrationProjectPageSize = 20
const migrationProjectTotal = ref(0)
const migrationProjectLoadedCount = ref(0)
const migrationProjectKeyword = ref('')
const level = ref(1)
const dialogimageUrl = ref('')
const dialogimageUrls = ref([])
const dialogimageUrlVisrble = ref(false)
const layerNameList = ref(layer_name_tu)
const lastAddStratum = ref({})
const lastEditStratum = ref({})
const rules = {
  layerType: [
    {required: true, message: '请选择地层类型', trigger: 'change'}
  ],
  layerName: [
    {required: true, message: '请输入地层名称', trigger: 'blur'},
    {min: 1, max: 16, message: '长度在 16 个字符', trigger: 'blur'}
  ],
  layerCode: [
    {
      validator: (rule, value, callback) => {
        if (!layerCode1.value || !layerCode2.value || !layerCode3.value) {
          callback(new Error('所有地层编号字段均不能为空'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ],
  insertCode: [
    {
      validator: (rule, value, callback) => {
        if (level.value === 3) {
          if (!newInsertStratum.value.mainLayerCode || !newInsertStratum.value.subLayerCode || !newInsertStratum.value.tertiaryLayerCode) {
            callback(new Error('所有地层编号字段均不能为空'));
          } else {
            callback();
          }
        } else if (level.value === 2) {
          if (!newInsertStratum.value.mainLayerCode || !newInsertStratum.value.subLayerCode) {
            callback(new Error('所有地层编号字段均不能为空'));
          } else {
            callback();
          }
        } else if (level.value === 1) {
          if (!newInsertStratum.value.mainLayerCode) {
            callback(new Error('所有地层编号字段均不能为空'));
          } else {
            callback();
          }
        }

      },
      trigger: 'blur'
    }
  ]
}
const uploadImageUrl = ref('')
const uploadImageUrls = ref([])
const insertUploadImageUrl = ref('')
const insertUploadImageUrls = ref([])
const imgFile = ref()
const imgFiles = ref([])
const insertImgFile = ref()
const insertImgFiles = ref([])
const projectList = ref([])
const uploadFileList = ref([])
const insertUploadFileList = ref([])
const selectedIds = ref([])
const formType = ref('add')
onMounted(() => {
  fetchData()
})

const fetchData = () => {
  console.log('projectId', projectId.value)
  if (!projectId.value) {
    return;
  }
  fetchStandardStratumList()
}
const fetchStandardStratumList = () => {
  if (!projectId.value) {
    return;
  }
  getStandardStratumList(projectId.value, currentPage.value, pageSize.value).then((res) => {
    if (res.code === 200) {
      tableData.value = res.rows
      // 使用sort方法与自定义排序函数排序
      tableData.value.sort(sortLayerCode);
      totalNum.value = res.total
    }
  }).catch()
}

// 自定义排序函数
function sortLayerCode(a, b) {
  const regex = /^\d+-\d+-\d+$/; // 正则表达式，用于检查格式是否正确
  const partsA = a.layerCode.split('-').map(Number);
  const partsB = b.layerCode.split('-').map(Number);

  // 检查是否所有部分都是有效的数字
  if (!partsA.every(part => !isNaN(part)) && regex.test(a.layerCode)) {
    if (!partsB.every(part => !isNaN(part)) && regex.test(b.layerCode)) {
      return 0; // 如果两者都不是有效的地层编号，保持它们的原始顺序
    }
    return 1; // 如果A不是有效的地层编号而B是，A应该在B之后
  }
  if (!partsB.every(part => !isNaN(part)) && regex.test(b.layerCode)) {
    return -1; // 如果B不是有效的地层编号而A是，B应该在A之后
  }

  // 比较每个分割后的数字
  for (let i = 0; i < Math.min(partsA.length, partsB.length); i++) {
    if (partsA[i] !== partsB[i]) {
      return partsA[i] - partsB[i];
    }
  }

  // 如果所有已比较的部分都相同，则比较长度（可选）
  return partsA.length - partsB.length;
}


const handleSizeChange = (newSize) => {
  pageSize.value = newSize
  currentPage.value = 1
  fetchStandardStratumList()
}
const handleCurrentChange = (newPage) => {
  currentPage.value = newPage
  fetchStandardStratumList()
}

const editStratum = (row) => {
  formType.value = 'edit'
  const codeArr = row.layerCode.split('-')
  layerCode1.value = codeArr[0];
  layerCode2.value = codeArr[1];
  layerCode3.value = codeArr[2];
  newStratum.value = JSON.parse(JSON.stringify(row));
  // 保存编辑记录
  lastEditLayerCode1.value = codeArr[0];
  lastEditLayerCode2.value = codeArr[1];
  lastEditLayerCode3.value = codeArr[2];
  lastEditStratum.value = JSON.parse(JSON.stringify(row));
  uploadImageUrl.value = row.imageUrl
  imgFiles.value = []
  uploadImageUrls.value = row.imageUrl ? JSON.parse(row.imageUrl) : []
  dialogFormVisible.value = true

  if (row.imageUrl) {
    let urls = JSON.parse(row.imageUrl)
    urls.forEach(url => {
      console.log('url', import.meta.env.VITE_APP_BASE_API + url)
      fetch(import.meta.env.VITE_APP_BASE_API + url) // 把后端返回的链接转换成blob类型然后再转换成file类型
          .then(response => response.blob())
          .then(blob => {
            console.log('二进制文件返回')
            const lastPart = url.split('/').pop() || `${new Date().getTime().toString()}.png`;
            const file = new File([blob], lastPart, {type: "image/bmp,image/jpeg,image/png,image/webp"});
            console.log('file', file)
            imgFiles.value.push({raw: file})
          })
    })
  }

  // ElMessage.info('web端暂时不支持修改地层')
}

const handleTypeChange = (type) => {
  console.log('type', type)
  if (type === '土层') {
    layerNameList.value = layer_name_tu.value
  } else if (type === '岩层') {
    layerNameList.value = layer_name_yan.value
  } else if (type === '空洞') {
    layerNameList.value = layer_name_kd.value
  }
}
const handleAdd = () => {
  console.log('lastAddStratum.value', lastAddStratum.value)
  // resetForm("newStratumRef")
  formType.value = 'add'
  // newStratum.value = {}
  layerCode1.value = JSON.parse(JSON.stringify(lastAddLayerCode1.value))
  layerCode2.value = JSON.parse(JSON.stringify(lastAddLayerCode2.value))
  layerCode3.value = JSON.parse(JSON.stringify(lastAddLayerCode3.value))
  uploadImageUrls.value = []
  imgFiles.value = []
  dialogFormVisible.value = true
  newStratum.value = JSON.parse(JSON.stringify(lastAddStratum.value))

}

const handleInsert = () => {
  insertDialogFormVisible.value = true
  insertUploadImageUrls.value = []
  insertImgFiles.value = []
}

const resetForm = (refName) => {

  if (formType.value === 'add') {
    newStratum.value = {}
    layerCode1.value = ''
    layerCode2.value = ''
    layerCode3.value = ''
  } else {
    layerCode1.value = JSON.parse(JSON.stringify(lastEditLayerCode1.value))
    layerCode2.value = JSON.parse(JSON.stringify(lastEditLayerCode2.value))
    layerCode3.value = JSON.parse(JSON.stringify(lastEditLayerCode3.value))
    newStratum.value = JSON.parse(JSON.stringify(lastEditStratum.value))
  }

}
const submitAddStratum = async () => {
  if (!projectId.value) {
    return;
  }


  newStratumRef.value.validate(async (valid) => {
    if (valid) {
      // 关闭弹窗
      dialogFormVisible.value = false
      // 上传照片
      if (imgFiles.value.length > 0) {

        const fileUrl = await uploadImage()
        if (fileUrl) {
          newStratum.value.imageUrl = fileUrl
        }
      }
      if (formType.value === 'add') {
        // 表单验证通过 添加标准地层
        addStandardStratum({
          ...newStratum.value,
          layerCode: layerCode1.value + '-' + layerCode2.value + '-' + layerCode3.value,
          belongProjectId: projectId.value,
        }).then((res) => {
          if (res.code === 200) {
            ElMessage.success("新增标准地层成功")
            fetchStandardStratumList()
          }
        });
      } else {
        editStandardStratum({
          ...newStratum.value,
          layerCode: layerCode1.value + '-' + layerCode2.value + '-' + layerCode3.value,
          belongProjectId: projectId.value,
        }).then((res) => {
          if (res.code === 200) {
            ElMessage.success("修改标准地层成功")
            fetchStandardStratumList()
          }
        });
      }


    }
  });
}


const submitInsertStratum = async () => {
  if (!projectId.value) {
    return;
  }
  newStratum.value.layerCode = '插入'
  newInsertStratumRef.value.validate(async (valid) => {
    if (valid) {
      // 关闭弹窗
      insertDialogFormVisible.value = false
      // 上传照片

      if (insertImgFiles.value.length > 0) {
        const fileUrl = await uploadImage('insert')
        if (fileUrl) {
          newInsertStratum.value.imageUrl = fileUrl
        }
      }
      // 表单验证通过 插入标准地层
      insertStandardStratum({
        ...newInsertStratum.value,
        // layerCode: layerCode1.value + '-' + layerCode2.value + '-' + layerCode3.value,
        level: level.value,
        belongProjectId: projectId.value,
      }).then((res) => {
        if (res.code === 200) {
          ElMessage.success("插入标准地层成功")
          fetchStandardStratumList()
        }
      });


    }
  });
}


const uploadImage = async (type = 'add') => {
  let files
  if (type === 'insert') {
    files = insertImgFiles.value
  } else {
    files = imgFiles.value
  }

  let fileNames = []
  console.log('files', files)
  for (const file of files) {
    let paramFormData = new FormData();
    paramFormData.append("file", file['raw']);
    try {
      const res = await uploadStandardStratumImage(paramFormData);
      if (res.code === 200) {
        fileNames.push(res.fileName);
      } else {
        throw new Error(res.msg || '上传失败');
      }
    } catch (error) {
      ElMessage.error(error.message || '上传失败');
      throw error;
    }
  }

  return fileNames.length > 0 ? JSON.stringify(fileNames) : ''

}


const imagHandleChange = (file, fileList) => {
  uploadImageUrls.value.push(URL.createObjectURL(file.raw))
  imgFiles.value.push(file)
}

const insertImagHandleChange = (file, fileList) => {
  insertUploadImageUrls.value.push(URL.createObjectURL(file.raw))
  // insertImgFile.value = file;
  insertImgFiles.value.push(file)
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

const loadMoreMigrationProjects = () => {
  return loadMigrationProjects()
}

const handleMigrationProjectScroll = (event) => {
  const target = event.target
  if (target.scrollHeight - target.scrollTop - target.clientHeight <= 24) {
    loadMoreMigrationProjects()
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
        '.migration-project-select-popper .el-select-dropdown__wrap'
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
  dialogMigrationVisible.value = true
  loadMigrationProjects({reset: true, keyword: ''})
}

onBeforeUnmount(() => {
  resetMigrationProjectPicker()
})

const handleMigration = () => {
  if (!projectId.value) {
    dialogMigrationVisible.value = false
    ElMessage.warning('项目不存在')
    return;
  }
  console.log('projectId4Migration.value', projectId4Migration.value)
  if (!projectId4Migration.value) {
    ElMessage.warning('请先选择迁移项目')
    return;
  }
  dialogMigrationVisible.value = false
  copyStandardStratum(projectId4Migration.value, projectId.value).then((res) => {
    if (res.code === 200) {
      ElMessage.success(res.msg)
      fetchStandardStratumList()
    }
  })

}

const handleChange = (file, fileList) => {
  uploadFileList.value = fileList;
}

const handleRemove = (file, fileList) => {
  uploadFileList.value = fileList;
}

const submitUpload = () => {
  if (uploadFileList.value.length <= 0) {
    ElMessage.warning('请先选择文件')
    return;
  }
  const formData = new FormData();
  // 添加文件到FormData
  formData.append('file', uploadFileList.value[0].raw);
  formData.append('belongProjectId', projectId.value);
  formData.append('updateSupport', true);
  // 错误拦截关闭
  isInterceptResponse.yes = false
  importStandardStratum(formData).then((res) => {
    if (res.code === 200) {
      // ElMessage.success(res.msg)
      proxy.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + res.msg + "</div>", "导入结果", {dangerouslyUseHTMLString: true});
      uploadFileDilog.value = false
      fetchStandardStratumList()
    } else {
      // ElMessage.error(res.msg)
      proxy.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + res.msg + "</div>", "导入结果", {dangerouslyUseHTMLString: true});
    }
  })
}

const importTemplate = () => {
  proxy.download("stratum/standardstratum/importTemplate", {}, `标准层模板_${new Date().getTime()}.xlsx`);
}


const batchDeleteStratum = () => {
  if (selectedIds.value.length === 0) {
    return
  }
  ElMessageBox.confirm('此操作将删除选中标准地层, 是否继续?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteStandardStratum(selectedIds.value).then((res) => {
      if (res.code === 200) {
        ElMessage.success("删除成功")
        fetchStandardStratumList()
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

const handleSelectionChange = (data) => {
  // 使用 map() 方法从每个对象中提取 id，并更新 selectedIds 的值
  selectedIds.value = data.map(item => item.id);
}

const deleteStratum = (row) => {
  ElMessageBox.confirm('此操作将删除该标准地层, 是否继续?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 删除钻机
    deleteStandardStratum(row.id).then((res) => {
      if (res.code === 200) {
        ElMessage({
          type: 'success',
          message: '删除成功!'
        });
        // 重新查询标准层
        fetchStandardStratumList()
      }
    })
  }).catch(() => {
    ElMessage({
      type: 'info',
      message: '取消删除'
    });
  });
}

const viewImage = (row) => {
  if (row.imageUrl) {
    dialogimageUrlVisrble.value = true;
    dialogimageUrl.value = JSON.parse(row.imageUrl)[0];
    dialogimageUrls.value = JSON.parse(row.imageUrl);
    console.log('dialogimageUrls.value', dialogimageUrls.value)
  } else {
    ElMessage.info("未上传图片！")
  }

}


const beforeAvatarUpload = (file) => {
  // const isJPG = file.type === 'image/png';
  const isLt2M = file.size / 1024 / 1024 < 2;

  // if (!isJPG) {
  //   this.$message.error('上传头像图片只能是 JPG 格式!');
  // }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!');
  }
  return isLt2M;
}


// 导出钻孔测量表
function exportStandardStratum() {
  proxy.download("stratum/standardstratum/export", {
    belongProjectId: projectId.value
  }, `标准地层表_${new Date().getTime()}.xlsx`);
}

function handleCloseDialog() {
  if (formType.value === 'add') {
    lastAddStratum.value = JSON.parse(JSON.stringify(newStratum.value))
    lastAddLayerCode1.value = JSON.parse(JSON.stringify(layerCode1.value))
    lastAddLayerCode2.value = JSON.parse(JSON.stringify(layerCode2.value))
    lastAddLayerCode3.value = JSON.parse(JSON.stringify(layerCode3.value))
    console.log('after', lastAddStratum.value)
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
  position: relative;
  flex-direction: column;
  width: calc(100% - 30px);
  height: calc(100% - 30px);
  margin: 15px;
  border-radius: 20px;
  background: #fff;
  overflow: auto;
}

.content-title {
  padding: 0 25px;
  display: flex;
  width: 100%;
  height: 80px;
  min-height: 80px;
  border-bottom: 1px solid #f5f5f5;
  font-size: 20px;
  font-weight: 800;
  color: #353535;
  align-items: center;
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


.uk_pagination {
  display: flex;
  height: 60px;
  margin-right: 10px; /* 右边距，保持与容器的边界一致 */
  margin-bottom: 10px;
  align-self: flex-end; /* 确保分页条固定在底部 */
}

.uk_pagination ::v-deep .el-pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 32px;
  background: #f5f7fa;
  border-radius: 49px 49px 49px 49px;
}

.uk_pagination_table {
  //margin-top: 20px;
  width: 100%;
  height: calc(100% - 86px - 72px);
  flex-grow: 1; /* 填充除分页条之外的所有剩余空间 */
  overflow: auto;
}


.stratum-table{
  height: 100%;
}

/* 选中高亮样式 开始*/
.stratum-table ::v-deep .el-table__body-wrapper table .current-row td {
  font-size: 14px;
  font-family: PingFang SC-Medium, PingFang SC;
  font-weight: 800;

  color: #FD6C40;
  background-color: #F5F7FA;
  line-height: 16px;
  -webkit-background-clip: text;
  opacity: 1;
}

.stratum-table ::v-deep .el-table__body-wrapper table .current-row {
  background-color: #ecf5ff;
  /* background-color: #F5F7FA; */
  opacity: 1;
}

/* 选中高亮样式 收尾*/


/* 表样式开始 */
.uk_pagination_table ::v-deep .el-table__header-wrapper table tr {
  background: #f5f7fa;
}

.uk_pagination_table ::v-deep .el-table__header-wrapper table tr th {
  height: 48px;
  padding: 0px;
  /* text-align: center; */
  font-size: 14px;
  font-family: PingFang SC-Bold, PingFang SC;
  font-weight: bold;
  color: rgba(3, 2, 41, 0.5);
  line-height: 16px;
  -webkit-background-clip: text;

  border: none;
}

.uk_pagination_table ::v-deep .el-table__header-wrapper table tr th div {
  height: 24px;
  margin: 12px 0px;
  border-right: 1px solid #d9d9d9;
}

.uk_pagination_table ::v-deep .el-table__header-wrapper table tr th:nth-child(14) div {
  height: 24px;
  margin: 12px 0px;
  border-right: 0px;
}

/* 操作栏 动态效果 开始 */
.icon-div-row {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  text-align: center;

  width: 60px;
  height: 46px;
  font-size: 8px;
  font-weight: 500;
  color: #353535;
  line-height: 9px;
  -webkit-background-clip: text;
}

.edit-in-row {
  height: 30px;
  background: url(../../../../assets/images/icon/edit-gray.png) center no-repeat;
}

.delete-in-row {
  height: 30px;
  background: url(../../../../assets/images/icon/delete-gray.png) center no-repeat;
}

.image-in-row {
  height: 30px;
  background: url(../../../../assets/images/icon/image-gray.png) center no-repeat;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 78px;
  height: 78px;
  line-height: 78px;
  text-align: center;
}

.avatar-container {
  position: relative;
  display: inline-block;
  margin-right: 10px;
}

.delete-icon {
  position: absolute;
  top: 0;
  right: 0;
  cursor: pointer;
  color: red; /* 可以调整颜色 */
}

:deep(.new-standardstratum-dialog){
  border-radius: 12px;
}
:deep(.insert-standardstratum-dialog){
  border-radius: 12px;
}
:deep(.excel-dialog){
  border-radius: 12px;
}

:deep(.migration-dialog){
  border-radius: 12px;
}
</style>
