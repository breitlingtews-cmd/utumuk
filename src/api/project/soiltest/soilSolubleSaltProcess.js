import request from '@/utils/request'

// 查询土的易溶盐试验过程数据列表
export function listSoilSolubleSaltProcess(query) {
    return request({
        url: '/soil-test/soil-soluble-salt-process/list',
        method: 'get',
        params: query
    })
}

// 查询土的易溶盐试验过程数据详细
export function getSoilSolubleSaltProcess(id) {
    return request({
        url: '/soil-test/soil-soluble-salt-process/' + id,
        method: 'get'
    })
}

// 根据样品ID查询土的易溶盐试验过程数据
export function getSoilSolubleSaltProcessBySampleId(sampleId) {
    return request({
        url: '/soil-test/soil-soluble-salt-process/sample/' + sampleId,
        method: 'get'
    })
}

// 统一按 zk_sampling.id 查过程数据（兼容有委托/无委托）
export function getSoilSolubleSaltProcessBySamplingId(samplingId) {
    return request({
        url: '/soil-test/soil-soluble-salt-process/sampling/' + samplingId,
        method: 'get'
    })
}

// 新增土的易溶盐试验过程数据
export function addSoilSolubleSaltProcess(data) {
    return request({
        url: '/soil-test/soil-soluble-salt-process',
        method: 'post',
        data: data
    })
}

// 修改土的易溶盐试验过程数据
export function updateSoilSolubleSaltProcess(data) {
    return request({
        url: '/soil-test/soil-soluble-salt-process',
        method: 'put',
        data: data
    })
}

// 删除土的易溶盐试验过程数据
export function delSoilSolubleSaltProcess(id) {
    return request({
        url: '/soil-test/soil-soluble-salt-process/' + id,
        method: 'delete'
    })
}

// 按当前项目导出 Z 土的易溶盐原始记录表
export function exportSoilSolubleSaltOriginal() {
    return request({
        url: '/soil-test/soil-soluble-salt-process/project-original-export',
        method: 'post',
        timeout: 60000
    })
}

// 导出当前取样的 Z 土易溶盐原始记录表
export function exportSoilSolubleSaltSampleOriginal(samplingId) {
    return request({
        url: '/soil-test/soil-soluble-salt-process/sampling/' + samplingId + '/original-export',
        method: 'post',
        timeout: 60000
    })
}
