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
export const getOriginalApprovalPendingCount = projectId => request({ url: `${base}/pending-count`, params: projectId ? { projectId } : {} })
