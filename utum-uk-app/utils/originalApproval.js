import { computed, ref, unref } from 'vue'
import store from '@/store'
import config from '@/config'
import { getToken } from '@/utils/auth'
import { originalApprovalCandidates } from '@/api/soiltest/originalApproval'

export const originalTypes = [{ value: '3', text: '岩石点荷载' }, { value: '4', text: '水腐蚀性' }, { value: '5', text: '土易溶盐' }]
export const originalStatuses = { UNSUBMITTED: '未提交', GENERATING: '文件生成中', PENDING: '待校核', APPROVED: '已通过', REJECTED: '已退回', WITHDRAWN: '已撤回', CHANGED: '已修改待提交', INVALID: '信息异常' }
export const rockStandards = [{ value: 'GB_T_50266_2013', text: 'GB/T50266-2013' }, { value: 'JTG_E41_2005', text: 'JTG E41-2005' }, { value: 'TB_10115_2014', text: 'TB10115-2014' }, { value: 'SL_T_264_2020', text: 'SL/T264-2020' }, { value: 'OTHER', text: '其它' }]
let selectionContext = null
let openingCreate = false
export function openOriginalApprovalCreate(context) {
  if (openingCreate) return Promise.resolve(false)
  if (!context?.projectId || !originalTypes.some(item => item.value === String(context.businessType))) {
    uni.showToast({ title: '请先选择项目和试验类型', icon: 'none' })
    return Promise.resolve(false)
  }
  selectionContext = context
  openingCreate = true
  return new Promise(resolve => uni.navigateTo({
    url: '/pages/soiltest/originalApproval/create',
    success: () => { openingCreate = false; resolve(true) },
    fail: () => {
      openingCreate = false
      if (selectionContext === context) selectionContext = null
      uni.showToast({ title: '打开校核发起页面失败', icon: 'none' })
      resolve(false)
    }
  }))
}
export function takeOriginalApprovalContext() { const value = selectionContext; selectionContext = null; return value }
export function openOriginalApprovalList(type, projectId = '') {
  const params = []
  if (type) params.push('businessType=' + encodeURIComponent(type))
  if (projectId) params.push('projectId=' + encodeURIComponent(projectId))
  uni.navigateTo({ url: '/pages/soiltest/originalApproval/index' + (params.length ? '?' + params.join('&') : '') })
}
export function confirmOriginalAction(content, title = '原始记录校核') {
  return new Promise(resolve => uni.showModal({ title, content, success: res => resolve(res.confirm), fail: () => resolve(false) }))
}

export function useOriginalApprovalSelection(type) {
  const active = ref(false), loading = ref(false), keys = ref([]), candidates = ref([])
  const states = computed(() => new Map(candidates.value.map(item => [String(item.sampleKey), item])))
  async function refresh() {
    loading.value = true
    try {
      const response = await originalApprovalCandidates({ projectId: store.getters.projectId, businessType: unref(type) })
      candidates.value = response.data || []
    } finally { loading.value = false }
  }
  async function start() { keys.value = []; await refresh(); active.value = true }
  function toggle(key) {
    key = String(key)
    const row = states.value.get(key)
    if (!row?.selectable) { uni.showToast({ title: row?.reason || '请先录入并保存试验数据', icon: 'none' }); return }
    keys.value = keys.value.includes(key) ? keys.value.filter(item => item !== key) : [...keys.value, key]
  }
  function selectAll(filteredKeys) { keys.value = filteredKeys.map(String).filter(key => states.value.get(key)?.selectable) }
  function clear() { keys.value = [] }
  function cancel() { active.value = false; clear() }
  async function next() {
    if (!keys.value.length) return
    const opened = await openOriginalApprovalCreate({ projectId: store.getters.projectId, businessType: unref(type), sampleKeys: [...keys.value] })
    if (opened) cancel()
  }
  return { active, loading, keys, states, start, refresh, toggle, selectAll, clear, cancel, next }
}

export async function openOriginalApprovalPdf(record, kind, external = false) {
  uni.showLoading({ title: 'PDF加载中', mask: true })
  try {
    const url = config.baseUrl + `/soil-test/original-approval/${record.id}/file?kind=${kind}`
    const response = await new Promise((resolve, reject) => uni.downloadFile({
      url, header: { Authorization: 'Bearer ' + getToken(), Projectid: record.projectId }, success: resolve, fail: reject
    }))
    const contentType = String(response.header?.['Content-Type'] || response.header?.['content-type'] || '')
    if (response.statusCode !== 200 || !response.tempFilePath || contentType.includes('json')) throw new Error('PDF下载失败，请刷新后重试')
    let localPath = response.tempFilePath
    // #ifdef APP-PLUS
    localPath = plus.io.convertLocalFileSystemURL(localPath)
    // #endif
    if (external) await new Promise((resolve, reject) => uni.openDocument({ filePath: response.tempFilePath, fileType: 'pdf', showMenu: true, success: resolve, fail: reject }))
    else uni.navigateTo({ url: `/pages/common/pdfViewer/index?url=${encodeURIComponent(localPath)}&title=${encodeURIComponent(record.title)}` })
  } catch (error) { uni.showToast({ title: error.message || error.errMsg || 'PDF加载失败', icon: 'none' }) }
  finally { uni.hideLoading() }
}
