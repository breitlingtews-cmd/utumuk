import request from '@/utils/request'

/**
 * 上传修订文件
 * @param {FormData} data - 包含 approvalId, businessType, zkCode, sampCode, file, remark
 */
export function uploadRevision(data) {
    return request({
        url: '/soil-test/result-revision/upload',
        method: 'post',
        data: data,
        headers: { 'Content-Type': 'multipart/form-data' }
    })
}

/**
 * 恢复到某个历史版本
 */
export function restoreRevision(data) {
    return request({
        url: '/soil-test/result-revision/restore',
        method: 'post',
        data: data,
        headers: { 'Content-Type': 'multipart/form-data' }
    })
}

/**
 * 查询修订历史列表
 */
export function listRevisions(query) {
    return request({
        url: '/soil-test/result-revision/list',
        method: 'get',
        params: query
    })
}

/**
 * 查询是否有修订记录
 */
export function hasRevisions(query) {
    return request({
        url: '/soil-test/result-revision/hasRevisions',
        method: 'get',
        params: query
    })
}
