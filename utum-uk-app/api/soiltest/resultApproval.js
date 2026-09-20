import request from '@/utils/request'

const RESULT_APPROVAL_TIMEOUT = 5 * 60 * 1000

// 查询成果审批列表（分页）
export function listResultApproval(query) {
  return request({
    url: '/soil-test/result-approval/list',
    method: 'get',
    params: query
  })
}

// 查询成果审批详情
export function getResultApproval(id) {
  return request({
    url: '/soil-test/result-approval/' + id,
    method: 'get'
  })
}

// 根据项目ID查询成果审批
export function getResultApprovalByProject(projectId) {
  return request({
    url: '/soil-test/result-approval/project/' + projectId,
    method: 'get'
  })
}

// 审批操作（通过/驳回）
export function updateResultApproval(data) {
  return request({
    url: '/soil-test/result-approval',
    method: 'put',
    data: data,
    timeout: RESULT_APPROVAL_TIMEOUT
  })
}

// 查询项目信息
export function getProjectInfo(projectId) {
  return request({
    url: '/project/projectinfo/' + projectId,
    method: 'get'
  })
}

// 导出成果PDF
export function exportResultPdf(query) {
  return request({
    url: '/soil-test/result-approval/export-pdf',
    method: 'get',
    params: query,
    timeout: RESULT_APPROVAL_TIMEOUT
  })
}
