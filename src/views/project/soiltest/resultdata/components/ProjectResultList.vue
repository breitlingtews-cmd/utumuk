<template>
  <div class="project-result-list">
    <!-- 顶部操作栏 -->
    <div class="action-bar">
      <div class="left-actions">
        <el-tooltip 
          content="需要「试验/校对/审核」角色才能创建审批" 
          :disabled="canCreateApproval"
          placement="top"
        >
          <span>
            <el-button type="primary" :icon="Plus" @click="handleCreate" :disabled="!canCreateApproval">
              新建成果审批
            </el-button>
          </span>
        </el-tooltip>
      </div>
      <div class="right-actions">
        <el-select
          v-model="selectedBusinessTypes"
          placeholder="试验类型"
          multiple
          clearable
          collapse-tags
          collapse-tags-tooltip
          style="width: 220px"
          @change="handleQuery"
        >
          <el-option
            v-for="item in businessTypeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-date-picker
          v-model="submitTimeRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="至"
          start-placeholder="提交开始"
          end-placeholder="提交结束"
          :shortcuts="submitTimeShortcuts"
          style="width: 260px"
          @change="handleQuery"
        />
        <el-select v-model="queryParams.auditStatus" placeholder="审批状态" clearable style="width: 140px" @change="handleQuery">
          <el-option label="待提交人确认" :value="0" />
          <el-option label="同级审批中" :value="1" />
          <el-option label="负责人/审定中" :value="2" />
          <el-option label="待批准" :value="3" />
          <el-option label="已通过" :value="4" />
          <el-option label="已驳回" :value="5" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
      </div>
    </div>

    <!-- 成果列表表格 -->
    <div class="table-container" v-loading="loading">
      <el-table :data="tableData" stripe border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="id" label="ID" width="80" show-overflow-tooltip v-if="false" />
        <el-table-column prop="auditStatus" label="审批状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.auditStatus)" size="small">
              {{ getStatusText(scope.row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitterName" label="提交人" min-width="100" show-overflow-tooltip />
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column prop="businessType" label="试验类型" width="170">
          <template #default="scope">
            <div class="business-type-cell" v-if="parseBusinessTypeList(scope.row.businessType).length">
              <el-tooltip
                v-for="bt in parseBusinessTypeList(scope.row.businessType)"
                :key="bt"
                :content="getBusinessNameByValue(bt)"
                placement="top"
              >
                <el-icon class="business-type-icon" :class="getBusinessColorClass(bt)">
                  <component :is="getBusinessIcon(bt)" />
                </el-icon>
              </el-tooltip>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="试验" min-width="130">
          <template #default="scope">
            <template v-if="getRowTesterRoles(scope.row).length">
              <el-popover placement="top" trigger="click" :width="220">
                <template #reference>
                  <el-tag
                    :type="getTesterSummary(scope.row).type"
                    size="small"
                    style="cursor: pointer;"
                  >
                    {{ getTesterSummary(scope.row).text }}
                  </el-tag>
                </template>
                <div class="tester-popover">
                  <div v-for="role in getRowTesterRoles(scope.row)" :key="role.key" class="tester-popover-row">
                    <span class="tester-popover-label">{{ role.label }}：</span>
                    <span v-if="scope.row[role.idField]" class="tester-popover-done">
                      {{ scope.row[role.nameField] || '已确认' }} ✓
                    </span>
                    <el-tooltip
                      v-else
                      :content="'需要「' + role.label + '」角色才能操作'"
                      :disabled="canConfirmTesterRole(role.key)"
                      placement="top"
                    >
                      <span>
                        <el-button
                          type="success"
                          link
                          size="small"
                          :disabled="!canConfirmTesterRole(role.key)"
                          @click="handleTesterConfirm(scope.row, role.key)"
                        >点击确认</el-button>
                      </span>
                    </el-tooltip>
                  </div>
                </div>
              </el-popover>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="checkerName" label="校对" min-width="100" show-overflow-tooltip>
          <template #default="scope">
            <template v-if="showRoleConfirmBtn(scope.row, 'checker')">
              <el-tooltip 
                content="需要「校对」角色才能操作" 
                :disabled="canConfirmRole(scope.row, 'checker')"
                placement="top"
              >
                <span>
                  <el-button 
                    type="success" 
                    link 
                    size="small"
                    :disabled="!canConfirmRole(scope.row, 'checker')"
                    @click="handleRoleConfirm(scope.row, 'checker')"
                  >点击确认</el-button>
                </span>
              </el-tooltip>
            </template>
            <el-tag v-else :type="scope.row.checkerId ? 'success' : 'info'" size="small">
              {{ scope.row.checkerName || '待确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditorName" label="审核" min-width="100" show-overflow-tooltip>
          <template #default="scope">
            <template v-if="showRoleConfirmBtn(scope.row, 'auditor')">
              <el-tooltip 
                content="需要「审核」角色才能操作" 
                :disabled="canConfirmRole(scope.row, 'auditor')"
                placement="top"
              >
                <span>
                  <el-button 
                    type="primary" 
                    link 
                    size="small"
                    :disabled="!canConfirmRole(scope.row, 'auditor')"
                    @click="handleRoleConfirm(scope.row, 'auditor')"
                  >点击审核</el-button>
                </span>
              </el-tooltip>
            </template>
            <el-tag v-else :type="scope.row.auditorId ? 'success' : 'info'" size="small">
              {{ scope.row.auditorName || '待审核' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 项目负责人列 -->
        <el-table-column prop="reviewerName" label="项目负责人" min-width="120" show-overflow-tooltip>
          <template #default="scope">
            <el-popover placement="top" trigger="click" :width="320">
              <template #reference>
                <el-tag :type="getProjectLeaderSummary(scope.row).type" size="small" style="cursor: pointer;">
                  {{ getProjectLeaderSummary(scope.row).text }}
                </el-tag>
              </template>
              <div class="tester-popover">
                <div class="tester-popover-row">
                  <span class="tester-popover-label">项目负责人：</span>
                  <span v-if="scope.row.reviewerId" class="tester-popover-done">
                    {{ getAutoProjectLeaderText(scope.row) }} ✓
                  </span>
                  <span v-else class="tester-popover-pending">待自动通过</span>
                </div>
                <div class="tester-popover-row">
                  <span class="tester-popover-label">{{ getResponsibleLeaderLabel(scope.row) }}：</span>
                  <span v-if="scope.row.responsibleLeaderTime" class="tester-popover-done">
                    {{ scope.row.responsibleLeaderName || '已审批' }} ✓
                  </span>
                  <el-tooltip
                    v-else-if="showResponsibleLeaderConfirmBtn(scope.row)"
                    :content="getResponsibleLeaderConfirmTip(scope.row)"
                    :disabled="canConfirmResponsibleLeader(scope.row)"
                    placement="top"
                  >
                    <span>
                      <el-button
                        type="success"
                        link
                        size="small"
                        :disabled="!canConfirmResponsibleLeader(scope.row)"
                        @click="handleResponsibleLeaderConfirm(scope.row)"
                      >点击审批</el-button>
                    </span>
                  </el-tooltip>
                  <span v-else class="tester-popover-pending">待审批</span>
                </div>
              </div>
            </el-popover>
          </template>
        </el-table-column>
        <!-- 审定角色列 -->
        <el-table-column prop="authorizeName" label="审定" min-width="120" show-overflow-tooltip>
          <template #default="scope">
            <template v-if="showAuthorizeConfirmBtn(scope.row)">
              <el-tooltip 
                content="需要「审定」角色才能操作" 
                :disabled="canConfirmAuthorize(scope.row)"
                placement="top"
              >
                <span>
                  <el-button 
                    type="primary" 
                    link 
                    size="small"
                    :disabled="!canConfirmAuthorize(scope.row)"
                    @click="handleAuthorizeConfirm(scope.row)"
                  >点击审定</el-button>
                </span>
              </el-tooltip>
            </template>
            <el-tag v-else :type="scope.row.authorizeId ? 'success' : 'info'" size="small">
              {{ scope.row.authorizeName || '待审定' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 批准角色列 -->
        <el-table-column prop="approverName" label="批准" min-width="120" show-overflow-tooltip>
          <template #default="scope">
            <el-tag :type="scope.row.approverId ? 'success' : 'info'" size="small">
              {{ getAutoApproverText(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="scope">
            <div class="operation-btns">
              <el-button type="primary" link size="small" @click="handleView(scope.row)">流程查看</el-button>
              <el-tooltip 
                v-if="showApproveBtn(scope.row)"
                :content="getApproveDisabledTip(scope.row)" 
                :disabled="canApprove(scope.row)"
                placement="top"
              >
                <span>
                  <el-button 
                    type="success" 
                    link 
                    size="small" 
                    :disabled="!canApprove(scope.row)"
                    @click="handleApprove(scope.row)"
                  >审批</el-button>
                </span>
              </el-tooltip>
              <el-tooltip
                v-if="showSubmitterConfirmBtn(scope.row)"
                content="只有提交人可以确认提交"
                :disabled="canSubmitterConfirm(scope.row)"
                placement="top"
              >
                <span>
                  <el-button
                    type="success"
                    link
                    size="small"
                    :disabled="!canSubmitterConfirm(scope.row)"
                    @click="handleSubmitterConfirm(scope.row)"
                  >确认提交</el-button>
                </span>
              </el-tooltip>
              <el-button type="info" link size="small" @click="handleDetail(scope.row)">详情</el-button>
              <el-button
                v-if="canCancel(scope.row)"
                type="danger"
                link
                size="small"
                @click="handleCancel(scope.row)"
              >取消</el-button>
              <el-button
                v-if="canDelete(scope.row)"
                type="danger"
                link
                size="small"
                @click="handleDelete(scope.row)"
              >删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </div>

    <!-- 新建审批弹窗 -->
    <el-dialog v-model="createDialogVisible" title="新建成果审批" width="650px" :close-on-click-modal="false">
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="业务类型" required>
          <div class="business-type-tags">
            <el-tag
              v-for="val in createForm.businessTypes"
              :key="val"
              closable
              :type="getBusinessTagType(val)"
              @close="removeBusinessType(val)"
              style="margin-right: 6px;"
            >
              {{ getBusinessNameByValue(val) }}
            </el-tag>
            <el-select
              v-if="createForm.businessTypes.length < businessTypeOptions.length"
              v-model="addBusinessTypeVal"
              placeholder="+ 添加"
              size="small"
              style="width: 100px;"
              @change="addBusinessType"
            >
              <el-option
                v-for="item in availableBusinessTypes"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
        </el-form-item>
        <!-- 按选中的业务类型显示上传区域 -->
        <el-form-item label="成果附件" v-if="createForm.businessTypes.length > 0">
          <div class="upload-list">
            <div v-for="bt in createForm.businessTypes" :key="bt" class="upload-row">
              <span class="upload-label">{{ getBusinessNameByValue(bt) }}</span>
              <div class="upload-content">
                <template v-if="createForm.filePaths[bt]">
                  <div class="uploaded-file">
                    <el-icon class="file-icon"><Document /></el-icon>
                    <span class="file-name" :title="createForm.fileNames[bt]">{{ createForm.fileNames[bt] }}</span>
                    <el-button type="danger" link size="small" @click="handleUploadRemove(bt)">
                      <el-icon><Close /></el-icon>
                    </el-button>
                  </div>
                  <el-tag type="warning" size="small">手动上传</el-tag>
                </template>
                <template v-else>
                  <el-upload
                    :action="uploadUrl"
                    :headers="uploadHeaders"
                    :on-success="(res, file) => handleUploadSuccess(res, bt, file)"
                    :before-upload="beforeUpload"
                    :show-file-list="false"
                    accept=".pdf"
                  >
                    <el-button size="small" type="primary">选择文件</el-button>
                  </el-upload>
                  <el-tag :type="isCurveBusinessType(bt) ? 'warning' : 'info'" size="small" style="margin-left: 8px;">
                    {{ isCurveBusinessType(bt) ? '必须上传PDF' : '自动生成' }}
                  </el-tag>
                </template>
              </div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false" :disabled="submitLoading">取消</el-button>
        <el-button type="primary" @click="submitCreate" :loading="submitLoading">确认提交</el-button>
      </template>
    </el-dialog>

    <!-- 成果详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" width="560px" :close-on-click-modal="false">
      <template #header>
        <div class="detail-dialog-header">
          <span class="detail-dialog-title">成果数据详情</span>
          <div class="detail-batch-actions">
            <el-button
              size="small"
              :icon="Download"
              :loading="batchExcelDownloading"
              :disabled="!hasDetailExcelFiles()"
              @click="downloadAllExcelFiles"
            >
              下载全部Excel
            </el-button>
            <el-button
              type="success"
              size="small"
              :icon="Download"
              :loading="batchPdfDownloading"
              :disabled="!canExportPdf() || !hasDetailFiles()"
              @click="downloadAllSignedPdfFiles"
            >
              下载全部签章PDF
            </el-button>
          </div>
        </div>
      </template>
      <div v-if="detailRow" class="detail-file-list">
        <div
          v-for="bt in parseBusinessTypeList(detailRow.businessType)"
          :key="bt"
          class="detail-type-block"
        >
          <!-- 业务类型标题行 -->
          <div class="detail-type-header">
            <el-tag :type="getBusinessTagType(bt)" size="small" effect="light">
              <el-icon class="detail-type-icon-inline"><component :is="getBusinessIcon(bt)" /></el-icon>
              {{ getBusinessNameByValue(bt) }}
            </el-tag>
            <el-tag :type="getDetailGenerateType(bt) === 'manual' ? 'warning' : 'info'" size="small" effect="plain">
              {{ getDetailGenerateType(bt) === 'manual' ? '手动上传' : '自动生成' }}
            </el-tag>
          </div>

          <div class="detail-single-file">
            <template v-if="getDetailFilePath(bt)">
              <el-icon class="leaf-icon"><Document /></el-icon>
              <span class="leaf-label">{{ getBusinessNameByValue(bt) }}.{{ getDetailGenerateType(bt) === 'manual' ? 'pdf' : 'xls' }}</span>
              <div class="leaf-actions">
                <el-button type="primary" link size="small" :icon="View" @click="handlePreviewFile(bt)">预览</el-button>
                <el-button type="success" link size="small" :icon="Download" @click="downloadDetailFile(bt)">下载</el-button>
                <el-button v-if="canExportPdf()" type="success" link size="small" :icon="Download" :loading="isExportingPdf(bt)" @click="exportPdfFile(bt)">导出PDF</el-button>
                <el-button type="warning" link size="small" :icon="Edit" @click="openRevisionUpload(bt)">修订</el-button>
                <el-button type="info" link size="small" :icon="Clock" @click="openRevisionHistory(bt)">修订历史</el-button>
              </div>
            </template>
            <el-tag v-else type="info" size="small">暂无文件</el-tag>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 修订上传弹窗 -->
    <el-dialog v-model="revisionUploadVisible" title="上传修订文件" width="480px" :close-on-click-modal="false" append-to-body destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="业务类型">
          <el-tag :type="getBusinessTagType(revisionForm.businessType)" size="small">{{ getBusinessNameByValue(revisionForm.businessType) }}</el-tag>
        </el-form-item>
        <el-form-item label="修订文件" required>
          <el-upload
            :auto-upload="false"
            :show-file-list="true"
            :limit="1"
            :on-change="handleRevisionFileChange"
            :on-remove="handleRevisionFileRemove"
            :accept="isCurveBusinessType(revisionForm.businessType) ? '.pdf' : '.xls,.xlsx'"
          >
            <el-button size="small" type="primary" :icon="UploadIcon">
              选择{{ isCurveBusinessType(revisionForm.businessType) ? 'PDF' : 'Excel' }}文件
            </el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="修订说明">
          <el-input v-model="revisionForm.remark" type="textarea" :rows="2" placeholder="请输入修订说明（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="revisionUploadVisible = false" :disabled="revisionUploading">取消</el-button>
        <el-button type="primary" @click="submitRevision" :loading="revisionUploading" :disabled="!revisionForm.file">确认上传</el-button>
      </template>
    </el-dialog>

    <!-- 修订历史弹窗 -->
    <el-dialog v-model="revisionHistoryVisible" :title="'修订历史 - ' + getBusinessNameByValue(revisionHistoryBt)" width="900px" :close-on-click-modal="false" append-to-body>
      <el-table :data="revisionHistoryList" stripe border v-loading="revisionHistoryLoading" style="width: 100%;" max-height="400">
        <el-table-column prop="version" label="版本" width="65" align="center">
          <template #default="scope">
            <el-tag :type="scope.$index === 0 ? 'success' : 'info'" size="small">V{{ scope.row.version }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fileName" label="文件名" min-width="140" show-overflow-tooltip />
        <el-table-column prop="uploaderName" label="上传人" width="100" />
        <el-table-column prop="createTime" label="上传时间" width="180" />
        <el-table-column prop="remark" label="说明" min-width="100" show-overflow-tooltip />
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" :icon="View" @click="handlePreviewFilePath(scope.row.filePath)">预览</el-button>
            <el-button type="success" link size="small" :icon="Download" @click="downloadFilePath(scope.row.filePath)">下载</el-button>
            <el-button
              v-if="scope.$index > 0"
              type="warning"
              link
              size="small"
              :icon="Refresh"
              @click="handleRestoreRevision(scope.row)"
            >恢复</el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="revisionHistoryVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 全屏预览组件（单一实例挂载在根级，等配置加载后再挂载，避免 iframe 用默认地址初始化） -->
    <r-preview v-if="documentServerUrl" ref="previewRef" :baseUrl="documentServerUrl"></r-preview>

    <!-- 审批弹窗 -->
    <ApprovalDialog 
      v-model:visible="approvalDialogVisible" 
      :approval-data="currentApproval"
      @success="getList"
    />

    <!-- Excel预览弹窗（保留给其他场景使用） -->
    <ExcelPreview 
      v-model="previewDialogVisible" 
      :url="previewFileUrl"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import IconSoilTest from '@/components/icons/processdata/IconSoilTest.vue'
import IconRockUniaxial from '@/components/icons/processdata/IconRockUniaxial.vue'
import IconRockPointLoad from '@/components/icons/processdata/IconRockPointLoad.vue'
import IconWaterCorrosion from '@/components/icons/processdata/IconWaterCorrosion.vue'
import IconWaterSalt from '@/components/icons/processdata/IconWaterSalt.vue'
import IconShearCurve from '@/components/icons/processdata/IconShearCurve.vue'
import IconCompressionCurve from '@/components/icons/processdata/IconCompressionCurve.vue'
import { Plus, Search, Refresh, Document, Close, View, Download, CircleClose, Edit, Clock, Upload as UploadIcon } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listResultApproval,
  addResultApproval,
  updateResultApproval,
  delResultApproval,
  exportResultPdf,
  downloadAllResultExcel,
  downloadAllResultPdf
} from '@/api/project/soiltest/resultApproval'
import { uploadRevision, listRevisions, restoreRevision } from '@/api/project/soiltest/resultRevision'
import { getProjectExtInfo } from '@/api/project/projectinfo'
import { getToken } from '@/utils/auth'
import useProjectStore from '@/store/modules/project'
import useUserStore from '@/store/modules/user'
import { getRequiredTesterRoles, getTesterRoleByKey } from '@/utils/testerRole'
import { saveAs } from 'file-saver'
import ApprovalDialog from './ApprovalDialog.vue'
import ExcelPreview from '@/components/ExcelPreview/index.vue'
import { getConfigKey } from '@/api/manage/system/config'
import '@ranui/preview'

const projectStore = useProjectStore()
const userStore = useUserStore()

// 业务类型选项
const businessTypeOptions = [
  { value: '1', label: '岩土试验', type: '' },
  { value: '2', label: '岩石单轴', type: 'success' },
  { value: '3', label: '岩石点荷载', type: 'info' },
  { value: '4', label: '水腐蚀性', type: 'warning' },
  { value: '5', label: '土可溶盐', type: 'danger' },
  { value: '6', label: '抗剪曲线', type: 'primary' },
  { value: '7', label: 'e-P/e-logP曲线', type: 'success' }
]

const businessNameMap = { '1': '岩土试验', '2': '岩石单轴', '3': '岩石点荷载', '4': '水腐蚀性', '5': '土可溶盐', '6': '抗剪曲线', '7': 'e-P/e-logP曲线' }

const businessIconMap = {
  '1': IconSoilTest,
  '2': IconRockUniaxial,
  '3': IconRockPointLoad,
  '4': IconWaterCorrosion,
  '5': IconWaterSalt,
  '6': IconShearCurve,
  '7': IconCompressionCurve
}

const businessColorMap = {
  '1': 'color-primary',
  '2': 'color-success',
  '3': 'color-info',
  '4': 'color-warning',
  '5': 'color-danger',
  '6': 'color-shear-curve',
  '7': 'color-compression-curve'
}

function getBusinessIcon(val) {
  return businessIconMap[val]
}

function getBusinessColorClass(val) {
  return businessColorMap[val] || ''
}

function getBusinessNameByValue(val) {
  return businessNameMap[val] || '未知'
}

function isCurveBusinessType(val) {
  return val === '6' || val === '7'
}

// 获取业务类型对应的 tag 颜色
function getBusinessTagType(val) {
  const opt = businessTypeOptions.find(o => o.value === val)
  return opt ? opt.type : ''
}

// 解析业务类型名称列表
function parseBusinessTypeNames(businessType) {
  if (!businessType) return []
  return businessType.split(',').map(t => businessNameMap[t.trim()] || '未知')
}

// 解析业务类型为简洁文本（逗号分隔）
function parseBusinessTypeText(businessType) {
  if (!businessType) return ''
  return businessType.split(',').map(t => businessNameMap[t.trim()] || '未知').join('、')
}

// 解析生成类型信息
function parseGenerateTypeInfo(row) {
  if (!row.businessType) return []
  const types = row.businessType.split(',')
  let generateMap = {}
  try {
    if (row.generateType) generateMap = JSON.parse(row.generateType)
  } catch (e) { /* ignore */ }
  return types.map(t => ({
    name: businessNameMap[t.trim()] || '未知',
    shortName: (businessNameMap[t.trim()] || '未知').substring(0, 2),
    type: generateMap[t.trim()] || 'auto'
  }))
}

// 是否有创建审批的权限
const canCreateApproval = computed(() => {
  const userRoles = userStore.roles || []
  // 试验子角色(土工/岩石/水工) + 校对(verification) + 审核(checker) 均可创建审批
  const allowedRoles = ['soil_tester', 'rock_tester', 'water_tester', 'tester', 'checker', 'verification']
  return userRoles.some(r => allowedRoles.includes(r))
})

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  projectId: projectStore.id,
  auditStatus: undefined
})
const selectedBusinessTypes = ref([])
const submitTimeRange = ref([])

const submitTimeShortcuts = [
  {
    text: '今天',
    value: () => {
      const today = new Date()
      return [formatDateValue(today), formatDateValue(today)]
    }
  },
  {
    text: '昨天',
    value: () => {
      const yesterday = addDays(new Date(), -1)
      return [formatDateValue(yesterday), formatDateValue(yesterday)]
    }
  },
  {
    text: '最近7天',
    value: () => [formatDateValue(addDays(new Date(), -6)), formatDateValue(new Date())]
  },
  {
    text: '最近30天',
    value: () => [formatDateValue(addDays(new Date(), -29)), formatDateValue(new Date())]
  },
  {
    text: '本月',
    value: () => {
      const now = new Date()
      return [formatDateValue(new Date(now.getFullYear(), now.getMonth(), 1)), formatDateValue(now)]
    }
  },
  {
    text: '上月',
    value: () => {
      const now = new Date()
      return [
        formatDateValue(new Date(now.getFullYear(), now.getMonth() - 1, 1)),
        formatDateValue(new Date(now.getFullYear(), now.getMonth(), 0))
      ]
    }
  }
]

// 新建弹窗
const createDialogVisible = ref(false)
const createForm = ref({
  businessTypes: ['1', '2', '3', '4', '5'],
  filePaths: {},
  fileNames: {},
  uploadFiles: {},
  remark: ''
})

// 审批弹窗
const approvalDialogVisible = ref(false)
const currentApproval = ref(null)
const submitLoading = ref(false)

// 预览弹窗
const previewDialogVisible = ref(false)
const previewFileUrl = ref('')

// 详情弹窗
const detailDialogVisible = ref(false)
const detailRow = ref(null)
const previewRef = ref(null)
const documentServerUrl = ref('')
const batchExcelDownloading = ref(false)
const batchPdfDownloading = ref(false)

// 上传配置
const uploadUrl = computed(() => import.meta.env.VITE_APP_BASE_API + '/common/upload')
const uploadHeaders = computed(() => ({ Authorization: 'Bearer ' + getToken() }))

// 在组件挂载后：获取文档服务地址 + 修补 iframe sandbox
onMounted(async () => {
  // 从系统参数获取文档服务地址，获取后直接写入 Web Component 属性
  // （组件 setter 会忽略空字符串，Vue 响应式绑定对 Web Component 不可靠）
  try {
    const res = await getConfigKey('sys.document.server')
    if (res.msg) {
      documentServerUrl.value = res.msg
      const el = previewRef.value
      if (el) el.setAttribute('baseUrl', res.msg)
    }
  } catch (e) {
    console.warn('获取文档服务地址失败:', e)
  }
  // 修补 r-preview 的 iframe sandbox 属性（添加 allow-downloads）
  setTimeout(() => {
    const el = previewRef.value
    if (el && el.previewIframe) {
      el.previewIframe.setAttribute('sandbox', 'allow-scripts allow-same-origin allow-forms allow-popups allow-modals allow-downloads')
    }
  }, 500)
})

// 获取列表
function getList() {
  loading.value = true
  listResultApproval(buildListQueryParams()).then(res => {
    tableData.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

function buildListQueryParams() {
  const params = { ...queryParams.value }
  if (selectedBusinessTypes.value.length) {
    params.businessType = selectedBusinessTypes.value.join(',')
  } else {
    delete params.businessType
  }
  if (submitTimeRange.value?.length === 2) {
    params.params = {
      ...(params.params || {}),
      beginSubmitTime: `${submitTimeRange.value[0]} 00:00:00`,
      endSubmitTime: `${submitTimeRange.value[1]} 23:59:59`
    }
  } else {
    delete params.params
  }
  return params
}

function addDays(date, days) {
  const result = new Date(date)
  result.setDate(result.getDate() + days)
  return result
}

function formatDateValue(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.value.auditStatus = undefined
  selectedBusinessTypes.value = []
  submitTimeRange.value = []
  queryParams.value.pageNum = 1
  getList()
}

// 状态相关
function getStatusType(status) {
  const types = { 0: 'info', 1: 'warning', 2: 'warning', 3: 'warning', 4: 'success', 5: 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '待提交人确认', 1: '同级审批中', 2: '负责人/审定中', 3: '待批准', 4: '已通过', 5: '已驳回' }
  return texts[status] || '未知'
}

function getVisibleBusinessTypes(businessType) {
  return parseBusinessTypeList(businessType).slice(0, 2)
}

function getHiddenBusinessTypes(businessType) {
  return parseBusinessTypeList(businessType).slice(2)
}

function getBusinessTypeTooltip(businessType) {
  return parseBusinessTypeList(businessType).map(getBusinessNameByValue).join('、')
}

function getApprovalStatus(row, role) {
  const nameField = role + 'Name'
  if (row[nameField]) {
    return 'success'
  }
  return 'info'
}

// 判断是否显示操作栏审批按钮
function showApproveBtn(row) {
  const status = Number(row.auditStatus)
  return status >= 1 && status <= 3
}

// 判断当前用户是否可以进行操作栏审批
function canApprove(row) {
  const userId = userStore.id
  const userRoles = userStore.roles || []
  const status = Number(row.auditStatus)

  if (status === 1) {
    for (const role of getRequiredTesterRoles(row.businessType)) {
      if (userRoles.includes(role.key) && !row[role.idField]) return true
    }
    if (userRoles.includes('verification') && !row.checkerId) return true
    if (userRoles.includes('checker') && !row.auditorId) return true
    return false
  }

  if (status === 2) {
    if (userId == row.responsibleLeaderId && !row.responsibleLeaderTime) return true
    if (userRoles.includes('authorize') && !row.authorizeId) return true
    return false
  }
  
  if (status === 3) {
    return userRoles.includes('approve') && !row.approverId
  }
  
  return false
}

// 获取不能审批的原因提示
function getApproveDisabledTip(row) {
  const status = Number(row.auditStatus)
  
  if (status === 1) {
    const missingRoles = []
    for (const role of getRequiredTesterRoles(row.businessType)) {
      if (!row[role.idField]) missingRoles.push(role.label)
    }
    if (!row.checkerId) missingRoles.push('校对')
    if (!row.auditorId) missingRoles.push('审核')
    return `该节点需要「${missingRoles.join('、')}」角色确认`
  }
  
  if (status === 2) {
    const missingRoles = []
    if (!row.responsibleLeaderTime) missingRoles.push(getResponsibleLeaderLabel(row))
    if (!row.authorizeId) missingRoles.push('审定')
    return `该节点需要「${missingRoles.join('、')}」角色确认`
  }
  
  if (status === 3) {
    return '该节点需要「批准」角色确认'
  }
  
  return ''
}

// 统一审批处理
function handleApprove(row) {
  currentApproval.value = row
  approvalDialogVisible.value = true
}

function showSubmitterConfirmBtn(row) {
  return Number(row.auditStatus) === 0
}

function canSubmitterConfirm(row) {
  return row.submitterId == userStore.id
}

function handleSubmitterConfirm(row) {
  ElMessageBox.confirm('确认提交后将推送给试验、校对、审核人员处理，确定继续吗？', '提交人确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    updateResultApproval({ id: row.id, auditStatus: 1 }).then(res => {
      if (res.code === 200) {
        ElMessage.success('提交确认成功')
        getList()
      }
    })
  }).catch(() => {})
}

// 成果详情
function handleDetail(row) {
  detailRow.value = row
  detailDialogVisible.value = true
}

// 全屏预览文件（手动获取文件，修复文件名为 undefined 的问题）
async function handlePreviewFile(bt) {
  const filePath = getDetailFilePath(bt)
  if (!filePath) return

  const el = previewRef.value
  if (!el) return

  const url = resolveFileUrl(filePath)
  // 从路径中提取文件名
  const fileName = decodeURIComponent(filePath.split('/').pop()) || (getBusinessNameByValue(bt) + '.xlsx')

  // r-preview 是 Web Component，内部结构（el.preview / el.previewContext 等）为懒初始化，
  // 首次调用时这些属性尚不存在，需先触发一次空赋值让组件完成内部初始化，再执行后续逻辑。
  if (!el.preview) {
    el.setAttribute('src', '')
    // 等待组件内部 DOM 创建完成（一般 1~2 帧即可）
    await new Promise(resolve => setTimeout(resolve, 80))
  }

  // 手动显示预览遮罩层
  if (el.preview) {
    el.preview.style.display = 'block'
    if (el._loadingElement) {
      el.preview.appendChild(el._loadingElement)
      el._loadingElement.style.setProperty('display', 'block')
    }
    // 清理之前的 PDF 预览区域
    if (el.previewContextPdf && el.previewContext && el.previewContext.contains(el.previewContextPdf)) {
      el.previewContext.removeChild(el.previewContextPdf)
    }
    el.previewContextPdf = document.createElement('div')
    el.previewContextPdf.setAttribute('class', 'r-preview-context-pdf')
    el.previewContext?.appendChild(el.previewContextPdf)
    // 修复 sandbox 缺少 allow-downloads 导致无法下载/保存
    if (el.previewIframe) {
      el.previewIframe.setAttribute('sandbox', 'allow-scripts allow-same-origin allow-forms allow-popups allow-modals allow-downloads')
    }
  }

  // 获取文件并用正确的文件名创建 File 对象
  try {
    const response = await fetch(url)
    const blob = await response.blob()
    const file = new File([blob], fileName, { type: blob.type })
    el.handleFile(file)
  } catch (e) {
    console.error('预览文件加载失败:', e)
    // 降级：使用默认方式（文件名会显示 undefined）
    el.setAttribute('src', url)
  }
}

// 解析业务类型列表
function parseBusinessTypeList(businessType) {
  if (!businessType) return []
  return businessType.split(',').map(t => t.trim())
}

// 获取详情中某个业务类型的生成类型（manual/auto）
function getDetailGenerateType(bt) {
  if (!detailRow.value || !detailRow.value.generateType) return 'auto'
  try {
    const map = JSON.parse(detailRow.value.generateType)
    return map[bt] || 'auto'
  } catch (e) {
    return 'auto'
  }
}

// 获取详情中某个业务类型的文件路径
function getDetailFilePath(bt) {
  if (!detailRow.value || !detailRow.value.resultFilePath) return ''
  try {
    const paths = JSON.parse(detailRow.value.resultFilePath)
    return paths[bt] || ''
  } catch (e) {
    return ''
  }
}

function getDetailFilePaths() {
  if (!detailRow.value) return []
  return parseBusinessTypeList(detailRow.value.businessType)
    .map(bt => getDetailFilePath(bt))
    .filter(path => !!path)
}

function hasDetailFiles() {
  return getDetailFilePaths().length > 0
}

function hasDetailExcelFiles() {
  return getDetailFilePaths().some(isExcelFilePath)
}

function isExcelFilePath(path) {
  const ext = getPathExtension(path)
  return ['xls', 'xlsx', 'xlsm'].includes(ext)
}

function getPathExtension(path) {
  if (!path) return ''
  const cleanPath = String(path).split('?')[0]
  const dotIndex = cleanPath.lastIndexOf('.')
  return dotIndex > -1 ? cleanPath.slice(dotIndex + 1).toLowerCase() : ''
}

// 按路径直接预览（用于多文件场景）
async function handlePreviewFilePath(path) {
  if (!path) return
  const el = previewRef.value
  if (!el) return
  const url = resolveFileUrl(path)
  const fileName = decodeURIComponent(path.split('/').pop()) || '文件.xlsx'
  if (!el.preview) {
    el.setAttribute('src', '')
    await new Promise(resolve => setTimeout(resolve, 80))
  }
  if (el.preview) {
    el.preview.style.display = 'block'
    if (el._loadingElement) {
      el.preview.appendChild(el._loadingElement)
      el._loadingElement.style.setProperty('display', 'block')
    }
    if (el.previewContextPdf && el.previewContext && el.previewContext.contains(el.previewContextPdf)) {
      el.previewContext.removeChild(el.previewContextPdf)
    }
    el.previewContextPdf = document.createElement('div')
    el.previewContextPdf.setAttribute('class', 'r-preview-context-pdf')
    el.previewContext?.appendChild(el.previewContextPdf)
    if (el.previewIframe) {
      el.previewIframe.setAttribute('sandbox', 'allow-scripts allow-same-origin allow-forms allow-popups allow-modals allow-downloads')
    }
  }
  try {
    const response = await fetch(url)
    const blob = await response.blob()
    const file = new File([blob], fileName, { type: blob.type })
    el.handleFile(file)
  } catch (e) {
    console.error('预览文件加载失败:', e)
    el.setAttribute('src', url)
  }
}

// 按路径直接下载（用于多文件场景）
function downloadFilePath(path) {
  if (path) {
    window.open(resolveFileUrl(path))
  } else {
    ElMessage.warning('暂无文件可下载')
  }
}

// 解析文件URL
function resolveFileUrl(path) {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  if (path.startsWith('/profile')) return path
  return import.meta.env.VITE_APP_BASE_API + path
}

// 获取Excel预览选项
function getExcelOptions(path) {
  if (!path) return {}
  const ext = path.split('.').pop()?.toLowerCase()
  return ext === 'xls' ? { xls: true } : {}
}

// 下载详情文件
function downloadDetailFile(bt) {
  const path = getDetailFilePath(bt)
  if (path) {
    window.open(resolveFileUrl(path))
  } else {
    ElMessage.warning('暂无文件可下载')
  }
}

const exportingPdfMap = ref({})

function getExportPdfKey(bt) {
  return `${detailRow.value?.id || ''}_${bt}`
}

function isExportingPdf(bt) {
  return !!exportingPdfMap.value[getExportPdfKey(bt)]
}

function canExportPdf() {
  return Number(detailRow.value?.auditStatus) === 4
}

async function exportPdfFile(bt) {
  if (!detailRow.value?.id) {
    ElMessage.warning('未找到审批记录')
    return
  }

  const key = getExportPdfKey(bt)
  if (exportingPdfMap.value[key]) return

  exportingPdfMap.value[key] = true
  ElMessage.info('正在导出PDF，请稍后...')
  try {
    const res = await exportResultPdf({
      approvalId: detailRow.value.id,
      businessType: bt,
      _t: Date.now()
    })
    if (res.code === 200 && res.data) {
      triggerBrowserDownload(appendNoCacheParam(resolveFileUrl(res.data)), getPdfDownloadName(bt, res.data))
      ElMessage.success('PDF导出成功')
      if (res.warning) ElMessage.warning(res.warning)
    } else {
      ElMessage.error(res.msg || 'PDF导出失败')
    }
  } catch (e) {
    console.error('导出PDF失败:', e)
    ElMessage.error(e?.msg || e?.message || 'PDF导出失败')
  } finally {
    exportingPdfMap.value[key] = false
  }
}

async function downloadAllExcelFiles() {
  if (!detailRow.value?.id) {
    ElMessage.warning('未找到审批记录')
    return
  }
  if (!hasDetailExcelFiles()) {
    ElMessage.warning('暂无可下载的Excel成果文件')
    return
  }
  if (batchExcelDownloading.value) return

  batchExcelDownloading.value = true
  try {
    const data = await downloadAllResultExcel({
      approvalId: detailRow.value.id,
      _t: Date.now()
    })
    await saveZipBlob(data, buildBatchZipName('全部原始Excel'))
    ElMessage.success('全部Excel下载已开始')
  } catch (e) {
    console.error('批量下载Excel失败:', e)
    ElMessage.error(e?.message || '批量下载Excel失败')
  } finally {
    batchExcelDownloading.value = false
  }
}

async function downloadAllSignedPdfFiles() {
  if (!detailRow.value?.id) {
    ElMessage.warning('未找到审批记录')
    return
  }
  if (!canExportPdf()) {
    ElMessage.warning('成果审批通过后才能下载签章PDF')
    return
  }
  if (!hasDetailFiles()) {
    ElMessage.warning('暂无可下载的成果文件')
    return
  }
  if (batchPdfDownloading.value) return

  batchPdfDownloading.value = true
  ElMessage.info('正在生成签章PDF压缩包，请稍后...')
  try {
    const data = await downloadAllResultPdf({
      approvalId: detailRow.value.id,
      _t: Date.now()
    })
    await saveZipBlob(data, buildBatchZipName('全部签章PDF'))
    ElMessage.success('全部签章PDF下载已开始')
  } catch (e) {
    console.error('批量下载签章PDF失败:', e)
    ElMessage.error(e?.message || '批量下载签章PDF失败')
  } finally {
    batchPdfDownloading.value = false
  }
}

async function saveZipBlob(data, filename) {
  if (!data) {
    throw new Error('下载文件为空')
  }
  if (data.type && data.type.includes('application/json')) {
    const text = await data.text()
    let message = text || '下载失败'
    try {
      const json = JSON.parse(text)
      message = json.msg || message
    } catch (e) {
      // ignore json parse error
    }
    throw new Error(message)
  }
  const blob = data instanceof Blob ? data : new Blob([data], { type: 'application/zip' })
  saveAs(blob, filename)
}

function buildBatchZipName(suffix) {
  const projectName = detailRow.value?.projectName || '成果数据'
  return `${sanitizeDownloadName(projectName)}-${suffix}.zip`
}

function sanitizeDownloadName(name) {
  return String(name || '成果数据').replace(/[\\/:*?"<>|]/g, '_').trim() || '成果数据'
}

function triggerBrowserDownload(url, filename) {
  const link = document.createElement('a')
  link.href = url
  link.download = filename || decodeURIComponent(url.split('/').pop()) || '成果文件.pdf'
  link.style.display = 'none'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

function appendNoCacheParam(url) {
  if (!url) return ''
  const separator = url.includes('?') ? '&' : '?'
  return `${url}${separator}_download=${Date.now()}`
}

function getPdfDownloadName(bt, path = '') {
  const pathName = decodeURIComponent(path.split('/').pop() || '')
  if (pathName && pathName.toLowerCase().endsWith('.pdf')) {
    return pathName
  }
  return `${getBusinessNameByValue(bt)}.pdf`
}

// 下拉菜单命令处理
function handleDropdownCommand(command, row) {
  switch (command) {
    case 'preview':
      handlePreview(row)
      break
    case 'download':
      handleDownload(row)
      break
    case 'cancel':
      handleCancel(row)
      break
  }
}

// 同级审批角色确认
function showRoleConfirmBtn(row, role) {
  const status = Number(row.auditStatus)
  if (status !== 1) return false
  if (role === 'tester' && row.testerId) return false
  if (role === 'checker' && row.checkerId) return false
  if (role === 'auditor' && row.auditorId) return false
  return true
}

function canConfirmRole(row, role) {
  const userRoles = userStore.roles || []
  if (role === 'tester') return userRoles.includes('tester')
  if (role === 'checker') return userRoles.includes('verification')
  if (role === 'auditor') return userRoles.includes('checker')
  return false
}

// ===== 试验子角色（土工/岩石/水工）单列汇总确认 =====
// 该行业务类型需要的试验子角色列表
function getRowTesterRoles(row) {
  return getRequiredTesterRoles(row.businessType)
}

// 试验列汇总标签：已确认数/总数 + 颜色
function getTesterSummary(row) {
  const roles = getRequiredTesterRoles(row.businessType)
  const total = roles.length
  const confirmed = roles.filter(r => row[r.idField]).length
  let type = 'info'
  if (total > 0 && confirmed === total) type = 'success'
  else if (confirmed > 0) type = 'warning'
  return { confirmed, total, type, text: `已确认 ${confirmed}/${total}` }
}

// 当前用户是否拥有该试验子角色
function canConfirmTesterRole(roleKey) {
  return (userStore.roles || []).includes(roleKey)
}

function handleTesterConfirm(row, roleKey) {
  const role = getTesterRoleByKey(roleKey)
  if (!role) return

  ElMessageBox.confirm(`确定要进行${role.label}确认吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    const data = { id: row.id, auditStatus: 1 }
    const nowStr = formatDateTime(new Date())
    data[role.idField] = userStore.id
    data[role.timeField] = nowStr

    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success(`${role.label}确认成功`)
        getList()
      }
    })
  }).catch(() => {})
}

// 校对/审核列确认（试验列已由 handleTesterConfirm 处理）
function handleRoleConfirm(row, role) {
  const roleMap = { checker: '校对', auditor: '审核' }
  ElMessageBox.confirm(`确定要进行${roleMap[role]}确认吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    const data = { id: row.id, auditStatus: 1 }
    const nowStr = formatDateTime(new Date())
    if (role === 'checker') {
      data.checkerId = userStore.id
      data.checkerTime = nowStr
    } else if (role === 'auditor') {
      data.auditorId = userStore.id
      data.auditorTime = nowStr
    }
    updateResultApproval(data).then(res => {
      if (res.code === 200) {
        ElMessage.success(`${roleMap[role]}确认成功`)
        getList()
      }
    })
  }).catch(() => {})
}

// 现场/专业负责人确认
function getResponsibleLeaderLabel(row) {
  return row?.responsibleLeaderType === 'site' ? '现场负责人' : '专业负责人'
}

function getResponsibleLeaderConfirmTip(row) {
  return `需要「${getResponsibleLeaderLabel(row)}」才能操作`
}

function getAutoProjectLeaderText(row) {
  if (!row?.reviewerId) return '待自动通过'
  return row.reviewerName ? `${row.reviewerName}（系统自动审批通过）` : '系统自动审批通过'
}

function getProjectLeaderSummary(row) {
  const confirmed = (row.reviewerId ? 1 : 0) + (row.responsibleLeaderTime ? 1 : 0)
  let type = 'info'
  if (confirmed === 2) type = 'success'
  else if (confirmed > 0) type = 'warning'
  return { confirmed, total: 2, type, text: `已确认 ${confirmed}/2` }
}

function showResponsibleLeaderConfirmBtn(row) {
  return Number(row.auditStatus) === 2 && row.responsibleLeaderId && !row.responsibleLeaderTime
}

function canConfirmResponsibleLeader(row) {
  return userStore.id == row.responsibleLeaderId
}

function handleResponsibleLeaderConfirm(row) {
  ElMessageBox.confirm(`确定要进行${getResponsibleLeaderLabel(row)}审批确认吗？`, '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'info'
  }).then(() => {
    updateResultApproval({
      id: row.id, auditStatus: 2,
      responsibleLeaderTime: formatDateTime(new Date())
    }).then(res => {
      if (res.code === 200) { ElMessage.success(`${getResponsibleLeaderLabel(row)}审批确认成功`); getList() }
    })
  }).catch(() => {})
}

// 审定角色确认
function showAuthorizeConfirmBtn(row) {
  return Number(row.auditStatus) === 2 && !row.authorizeId
}

function canConfirmAuthorize(row) {
  return (userStore.roles || []).includes('authorize')
}

function handleAuthorizeConfirm(row) {
  ElMessageBox.confirm('确定要进行审定确认吗？', '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'info'
  }).then(() => {
    updateResultApproval({
      id: row.id, auditStatus: 2,
      authorizeId: userStore.id, authorizeTime: formatDateTime(new Date())
    }).then(res => {
      if (res.code === 200) { ElMessage.success('审定确认成功'); getList() }
    })
  }).catch(() => {})
}

function getAutoApproverText(row) {
  if (!row?.approverId) {
    return Number(row?.auditStatus) === 3 ? '待系统自动批准' : '待批准'
  }
  return row.approverName ? `${row.approverName}（系统自动批准通过）` : '系统自动批准通过'
}

// 辅助函数
function formatDateTime(date) {
  const pad = (n) => n.toString().padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

// 取消审批
function canCancel(row) {
  return row.submitterId == userStore.id && row.auditStatus !== 4
}

// 删除审批（仅已完成，且当前用户是该审批涉及的角色之一）
function canDelete(row) {
  if (row.auditStatus !== 4) return false
  const uid = userStore.id
  return [row.submitterId, row.testerId, row.soilTesterId, row.rockTesterId, row.waterTesterId,
          row.checkerId, row.auditorId,
          row.reviewerId, row.responsibleLeaderId, row.authorizeId, row.approverId].some(id => id == uid)
}

function handleDelete(row) {
  ElMessageBox.confirm('确定要删除该审批记录吗？此操作不可恢复。', '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    delResultApproval(row.id).then(res => {
      if (res.code === 200) { ElMessage.success('删除成功'); getList() }
    })
  }).catch(() => {})
}

function handleCancel(row) {
  ElMessageBox.confirm('确定要取消该审批流程吗？此操作不可恢复。', '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    delResultApproval(row.id).then(res => {
      if (res.code === 200) { ElMessage.success('取消成功'); getList() }
    })
  }).catch(() => {})
}

// 新建审批
function handleCreate() {
  createForm.value = {
    businessTypes: ['1', '2', '3', '4', '5'],
    filePaths: {},
    fileNames: {},
    uploadFiles: {},
    remark: ''
  }
  createDialogVisible.value = true
}

// 添加业务类型的临时值
const addBusinessTypeVal = ref('')

// 可添加的业务类型（已选的排除掉）
const availableBusinessTypes = computed(() => {
  return businessTypeOptions.filter(opt => !createForm.value.businessTypes.includes(opt.value))
})

// 移除业务类型
function removeBusinessType(value) {
  const idx = createForm.value.businessTypes.indexOf(value)
  if (idx > -1) {
    createForm.value.businessTypes.splice(idx, 1)
    delete createForm.value.filePaths[value]
    delete createForm.value.fileNames[value]
  }
}

// 添加业务类型
function addBusinessType(value) {
  if (value && !createForm.value.businessTypes.includes(value)) {
    createForm.value.businessTypes.push(value)
  }
  addBusinessTypeVal.value = ''
}

function handleView(row) {
  currentApproval.value = row
  approvalDialogVisible.value = true
}

function handleDownload(row) {
  if (row.resultFilePath) {
    // 尝试解析JSON格式
    try {
      const paths = JSON.parse(row.resultFilePath)
      const validPaths = Object.values(paths).filter(p => p)
      if (validPaths.length > 0) {
        validPaths.forEach(p => window.open(p))
      } else {
        ElMessage.warning('暂无成果文件')
      }
    } catch (e) {
      // 兼容旧的单路径格式
      window.open(row.resultFilePath)
    }
  } else {
    ElMessage.warning('暂无成果文件')
  }
}

function handlePreview(row) {
  if (row.resultFilePath) {
    try {
      const paths = JSON.parse(row.resultFilePath)
      const validPaths = Object.values(paths).filter(p => p)
      if (validPaths.length > 0) {
        previewFileUrl.value = validPaths[0]
        previewDialogVisible.value = true
      } else {
        ElMessage.warning('暂无成果文件可预览')
      }
    } catch (e) {
      previewFileUrl.value = row.resultFilePath
      previewDialogVisible.value = true
    }
  } else {
    ElMessage.warning('暂无成果文件可预览')
  }
}

function handleUploadSuccess(response, businessType, file) {
  if (response.code === 200) {
    createForm.value.filePaths[businessType] = response.fileName
    createForm.value.fileNames[businessType] = file.name || response.originalFilename || '已上传文件'
    ElMessage.success(`${getBusinessNameByValue(businessType)} 上传成功`)
  }
}

function handleUploadRemove(businessType) {
  delete createForm.value.filePaths[businessType]
  delete createForm.value.fileNames[businessType]
}

function beforeUpload(file) {
  const isPDF = file.type === 'application/pdf'
  if (!isPDF) {
    ElMessage.error('只能上传PDF文件')
  }
  return isPDF
}

async function submitCreate() {
  if (createForm.value.businessTypes.length === 0) {
    ElMessage.warning('请至少选择一个业务类型')
    return
  }

  const missingCurveTypes = createForm.value.businessTypes.filter(
    bt => isCurveBusinessType(bt) && !createForm.value.filePaths[bt]
  )
  if (missingCurveTypes.length > 0) {
    ElMessage.warning(`请上传${missingCurveTypes.map(getBusinessNameByValue).join('、')}PDF成果文件`)
    return
  }

  submitLoading.value = true

  try {
    // 实时查询项目配置以验证负责人
    const res = await getProjectExtInfo(projectStore.id)
    if (res.code !== 200 || !res.data) {
      ElMessage.error('获取项目配置信息失败')
      submitLoading.value = false
      return
    }
    const projectInfo = res.data
    if (!projectInfo.specialtyLeader && !projectInfo.siteLeader) {
      ElMessage.warning('项目专业负责人和现场负责人不能同时为空')
      submitLoading.value = false
      return
    }
  } catch (error) {
    console.error('获取项目配置信息失败:', error)
    ElMessage.error('获取项目配置信息失败')
    submitLoading.value = false
    return
  }

  // 构造 generateType JSON
  const generateTypeObj = {}
  const resultFilePathObj = {}
  createForm.value.businessTypes.forEach(bt => {
    if (createForm.value.filePaths[bt]) {
      generateTypeObj[bt] = 'manual'
      resultFilePathObj[bt] = createForm.value.filePaths[bt]
    } else {
      generateTypeObj[bt] = 'auto'
      resultFilePathObj[bt] = ''
    }
  })
  
  const data = {
    projectId: projectStore.id,
    businessType: createForm.value.businessTypes.join(','),
    generateType: JSON.stringify(generateTypeObj),
    resultFilePath: JSON.stringify(resultFilePathObj),
    remark: createForm.value.remark,
    submitterId: userStore.id,
    auditStatus: 0
  }

  // 新建后先进入提交人确认节点，确认后才推送到试验/校对/审核。

  addResultApproval(data).then(res => {
    if (res.code === 200) {
      ElMessage.success('提交成功')
      ElMessage.info('成果生成中，请稍后刷新查看...')
      createDialogVisible.value = false
      getList()
    }
  }).finally(() => {
    submitLoading.value = false
  })
}

// ========== 修订功能 ==========
// 修订上传弹窗
const revisionUploadVisible = ref(false)
const revisionUploading = ref(false)
const revisionForm = ref({
  businessType: '',
  file: null,
  remark: ''
})

// 修订历史弹窗
const revisionHistoryVisible = ref(false)
const revisionHistoryLoading = ref(false)
const revisionHistoryList = ref([])
const revisionHistoryBt = ref('')

// 打开修订上传弹窗
function openRevisionUpload(bt) {
  revisionForm.value = {
    businessType: bt,
    file: null,
    remark: ''
  }
  revisionUploadVisible.value = true
}

// 文件选择变化
function handleRevisionFileChange(file) {
  const name = file.name || ''
  const ext = name.substring(name.lastIndexOf('.') + 1).toLowerCase()
  const allowed = isCurveBusinessType(revisionForm.value.businessType)
    ? ['pdf'] : ['xls', 'xlsx']
  if (!allowed.includes(ext)) {
    ElMessage.error(isCurveBusinessType(revisionForm.value.businessType)
      ? '曲线成果只支持上传PDF文件' : '只支持上传Excel文件（.xls/.xlsx）')
    revisionForm.value.file = null
    return false
  }
  revisionForm.value.file = file.raw
}

// 文件移除
function handleRevisionFileRemove() {
  revisionForm.value.file = null
}

// 提交修订上传
function submitRevision() {
  if (!revisionForm.value.file) {
    ElMessage.warning('请选择修订文件')
    return
  }
  if (!detailRow.value) {
    ElMessage.error('审批记录不存在')
    return
  }

  revisionUploading.value = true
  const formData = new FormData()
  formData.append('approvalId', detailRow.value.id)
  formData.append('businessType', revisionForm.value.businessType)
  formData.append('file', revisionForm.value.file)
  if (revisionForm.value.remark) formData.append('remark', revisionForm.value.remark)

  uploadRevision(formData).then(res => {
    if (res.code === 200) {
      ElMessage.success(`修订上传成功，当前版本: V${res.version}`)
      revisionUploadVisible.value = false
      // 刷新详情数据
      refreshDetailRow()
    } else {
      ElMessage.error(res.msg || '修订上传失败')
    }
  }).catch(err => {
    ElMessage.error('修订上传失败: ' + (err.message || '未知错误'))
  }).finally(() => {
    revisionUploading.value = false
  })
}

// 刷新当前详情行的数据
function refreshDetailRow() {
  if (!detailRow.value) return
  const id = detailRow.value.id
  // 从列表中重新查询获取最新数据
  listResultApproval({ ...buildListQueryParams(), pageNum: 1, pageSize: 999 }).then(res => {
    const rows = res.rows || []
    const updated = rows.find(r => r.id === id)
    if (updated) {
      detailRow.value = updated
    }
  })
}

// 打开修订历史弹窗
function openRevisionHistory(bt) {
  if (!detailRow.value) return
  revisionHistoryBt.value = bt
  revisionHistoryVisible.value = true
  loadRevisionHistory()
}

function loadRevisionHistory() {
  if (!detailRow.value || !revisionHistoryBt.value) return
  revisionHistoryLoading.value = true

  const query = {
    approvalId: detailRow.value.id,
    businessType: revisionHistoryBt.value
  }

  listRevisions(query).then(res => {
    if (res.code === 200) {
      revisionHistoryList.value = res.data || []
      if (revisionHistoryList.value.length === 0) {
        ElMessage.info('暂无修订历史记录')
      }
    }
  }).catch(() => {
    revisionHistoryList.value = []
  }).finally(() => {
    revisionHistoryLoading.value = false
  })
}

function handleRestoreRevision(row) {
  if (!detailRow.value || !row?.id) return
  ElMessageBox.confirm(
    `确定要恢复到 V${row.version} 吗？恢复后会新增一条最新修订记录，历史记录不会被覆盖。`,
    '恢复版本',
    {
      confirmButtonText: '确认恢复',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    const formData = new FormData()
    formData.append('approvalId', detailRow.value.id)
    formData.append('businessType', revisionHistoryBt.value)
    formData.append('revisionId', row.id)

    revisionHistoryLoading.value = true
    return restoreRevision(formData)
  }).then(res => {
    if (res?.code === 200) {
      ElMessage.success(`恢复成功，当前版本: V${res.version}`)
      refreshDetailRow()
      loadRevisionHistory()
    } else if (res) {
      ElMessage.error(res.msg || '恢复失败')
      revisionHistoryLoading.value = false
    }
  }).catch(err => {
    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error('恢复失败: ' + (err?.message || '未知错误'))
    }
    revisionHistoryLoading.value = false
  })
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.project-result-list {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-right: 15px;
  
  .right-actions {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
  }

  .left-actions {
    display: flex;
    gap: 10px;
    margin-left: 15px;
  }
}

.table-container {
  flex: 1;
  overflow: auto;
  
  :deep(.el-table) {
    width: 100% !important;
  }
  
  :deep(.el-table__header-wrapper),
  :deep(.el-table__body-wrapper) {
    width: 100% !important;
  }
}

.pagination-container {
  padding: 15px 0;
  display: flex;
  justify-content: flex-end;
}

.operation-btns {
  display: flex;
  align-items: center;
  gap: 12px;
}

.business-text {
  font-size: 13px;
  color: #606266;
}

.generate-text {
  display: flex;
  flex-wrap: nowrap;
  overflow: hidden;
}

.business-type-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.business-type-cell {
  display: flex;
  align-items: center;
  flex-wrap: nowrap;
  gap: 6px;
  overflow: hidden;
}

.business-type-icon {
  font-size: 24px;
  cursor: pointer;
  transition: all 0.2s;
  padding: 4px;
  border-radius: 4px;
  display: inline-flex;
  align-items: center;
  justify-content: center;

  &:hover {
    background-color: #f5f7fa;
    transform: scale(1.2);
  }

  &.color-primary {
    color: var(--el-color-primary, #409eff);
  }
  &.color-success {
    color: var(--el-color-success, #67c23a);
  }
  &.color-info {
    color: var(--el-color-info, #909399);
  }
  &.color-warning {
    color: var(--el-color-warning, #e6a23c);
  }
  &.color-danger {
    color: var(--el-color-danger, #f56c6c);
  }
  &.color-shear-curve {
    color: #0f766e;
  }
  &.color-compression-curve {
    color: #b45309;
  }
}

.selectable-tag {
  cursor: pointer;
  user-select: none;
  transition: all 0.2s;
  
  &:hover {
    opacity: 0.8;
  }
}

.detail-tab-content {
  padding: 10px 0;
}

.detail-dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-right: 24px;
}

.detail-dialog-title {
  flex-shrink: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.detail-batch-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 8px;
  min-width: 0;
}

.detail-batch-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}

.detail-actions {
  margin-bottom: 12px;
  display: flex;
  justify-content: flex-end;
}

.detail-preview {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
  min-height: 300px;
}

.upload-list {
  width: 100%;
}

.upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
  
  .upload-label {
    min-width: 80px;
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
  }

  .upload-content {
    display: flex;
    align-items: center;
    gap: 8px;
    flex: 1;
    min-width: 0;
  }
}

.uploaded-file {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 8px;
  background: #f0f9eb;
  border: 1px solid #e1f3d8;
  border-radius: 4px;
  max-width: 280px;
  min-width: 0;

  .file-icon {
    color: #67c23a;
    font-size: 16px;
    flex-shrink: 0;
  }

  .file-name {
    font-size: 13px;
    color: #606266;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.no-data-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 5px;
}

.detail-file-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 500px;
  overflow-y: auto;
  padding-right: 4px;
}

// 每个业务类型的块
.detail-type-block {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  overflow: hidden;
}

.detail-type-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;

  :deep(.el-tag) {
    display: inline-flex;
    align-items: center;
  }

  :deep(.el-tag__content) {
    display: inline-flex;
    align-items: center;
    gap: 4px;
  }
}

.detail-type-icon-inline {
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

// 单文件行（非多文件类型）
.detail-single-file {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
}

.no-file-tip {
  padding: 10px 14px;
}

.leaf-icon {
  color: #67c23a;
  font-size: 14px;
  flex-shrink: 0;
}

.leaf-label {
  font-size: 12px;
  color: #606266;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.leaf-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.tester-popover {
  .tester-popover-row {
    display: flex;
    align-items: center;
    padding: 4px 0;
    font-size: 13px;
    line-height: 1.6;

    & + .tester-popover-row {
      border-top: 1px solid #f0f0f0;
    }
  }

  .tester-popover-label {
    color: #909399;
    flex-shrink: 0;
  }

  .tester-popover-done {
    color: #67c23a;
    min-width: 0;
    overflow-wrap: anywhere;
  }

  .tester-popover-pending {
    color: #909399;
  }
}

</style>

<!-- 全局样式：r-preview 的遮罩层挂载在 document.body 上 -->
<style>
#r-preview-mask {
  z-index: 99999 !important;
}

#r-preview-mask,
#r-preview-mask .r-preview-contain,
#r-preview-mask .r-preview-context {
  overflow: hidden !important;
  scrollbar-width: none !important;
}

#r-preview-mask ::-webkit-scrollbar {
  display: none !important;
}
</style>
