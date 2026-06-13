import request from '@/utils/request'

const RESULT_APPROVAL_TIMEOUT = 5 * 60 * 1000

// 查询成果审批列表
export function listResultApproval(query) {
    return request({
        url: '/soil-test/result-approval/list',
        method: 'get',
        params: query
    })
}

// 查询成果审批详细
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

// 根据业务ID查询成果审批
export function getResultApprovalByBusiness(businessId) {
    return request({
        url: '/soil-test/result-approval/business/' + businessId,
        method: 'get'
    })
}

// 新增成果审批
export function addResultApproval(data) {
    return request({
        url: '/soil-test/result-approval',
        method: 'post',
        data: data
    })
}

// 修改成果审批(审批操作)
export function updateResultApproval(data) {
    return request({
        url: '/soil-test/result-approval',
        method: 'put',
        data: data,
        // 批准通过时后台会重新生成成果数据，单独延长等待时间。
        timeout: RESULT_APPROVAL_TIMEOUT
    })
}

// 删除成果审批
export function delResultApproval(id) {
    return request({
        url: '/soil-test/result-approval/' + id,
        method: 'delete'
    })
}

// 导出成果审批
export function exportResultApproval(query) {
    return request({
        url: '/soil-test/result-approval/export',
        method: 'post',
        params: query,
        responseType: 'blob'
    })
}

// 成果Excel导出PDF
export function exportResultPdf(query) {
    return request({
        url: '/soil-test/result-approval/export-pdf',
        method: 'get',
        params: query,
        timeout: RESULT_APPROVAL_TIMEOUT
    })
}

// 批量下载全部原始Excel成果文件
export function downloadAllResultExcel(query) {
    return request({
        url: '/soil-test/result-approval/download-all-excel',
        method: 'get',
        params: query,
        responseType: 'blob',
        timeout: RESULT_APPROVAL_TIMEOUT
    })
}

// 批量下载全部签章PDF成果文件
export function downloadAllResultPdf(query) {
    return request({
        url: '/soil-test/result-approval/download-all-pdf',
        method: 'get',
        params: query,
        responseType: 'blob',
        timeout: RESULT_APPROVAL_TIMEOUT
    })
}
