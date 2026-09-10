import request from '@/utils/request'

const base = '/soil-test/original-approval'
export const originalApprovalMetadata = projectId => request({ url: `${base}/metadata`, params: { projectId } })
export const originalApprovalCandidates = params => request({ url: `${base}/candidates`, params, timeout: 120000 })
export const listOriginalApprovals = params => request({ url: `${base}/list`, params })
export const getOriginalApproval = id => request({ url: `${base}/${id}`, timeout: 120000 })
export const preflightOriginalApproval = data => request({ url: `${base}/preflight`, method: 'post', data, timeout: 120000 })
export const submitOriginalApproval = data => request({ url: base, method: 'post', data, timeout: 300000 })
export const operateOriginalApproval = (id, action, data) => request({ url: `${base}/${id}/${action}`, method: 'post', data, timeout: 120000 })
export const notifyOriginalApproval = id => request({ url: `${base}/${id}/notify`, method: 'post' })
export const deleteOriginalApproval = id => request({ url: `${base}/${id}`, method: 'delete' })
export const originalApprovalPdf = (id, kind) => request({ url: `${base}/${id}/file`, params: { kind }, responseType: 'blob', timeout: 120000 })
export const originalApprovalExcel = (id, itemId) => request({ url: `${base}/${id}/items/${itemId}/file`, responseType: 'blob', timeout: 120000 })

export const originalTypes = [{ value: '3', label: '岩石点荷载' }, { value: '4', label: '水腐蚀性' }, { value: '5', label: '土易溶盐' }]
export const originalStatuses = { UNSUBMITTED: '未提交', GENERATING: '文件生成中', PENDING: '待校核', APPROVED: '已通过', REJECTED: '已退回', WITHDRAWN: '已撤回', CHANGED: '已修改待提交', INVALID: '信息异常' }
export const originalStatusType = status => ({ APPROVED: 'success', REJECTED: 'danger', PENDING: 'warning', CHANGED: 'warning' }[status] || 'info')
export const rockStandards = [
  { value: 'GB_T_50266_2013', label: 'GB/T50266-2013' }, { value: 'JTG_E41_2005', label: 'JTG E41-2005' },
  { value: 'TB_10115_2014', label: 'TB10115-2014' }, { value: 'SL_T_264_2020', label: 'SL/T264-2020' }, { value: 'OTHER', label: '其它' }
]
export async function originalPdfBlob(id, kind) {
  const data = await originalApprovalPdf(id, kind)
  if (data.type?.includes('json')) {
    const error = JSON.parse(await data.text())
    throw new Error(error.msg || 'PDF加载失败')
  }
  return new Blob([data], { type: 'application/pdf' })
}

export async function originalExcelBlob(id, itemId) {
  const data = await originalApprovalExcel(id, itemId)
  if (data.type?.includes('json')) {
    const error = JSON.parse(await data.text())
    throw new Error(error.msg || '原始Excel加载失败')
  }
  return new Blob([data], { type: 'application/vnd.ms-excel' })
}
