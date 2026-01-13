import request from '@/utils/request'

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
        data: data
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
