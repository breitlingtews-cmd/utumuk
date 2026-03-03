import request from '@/utils/request'

// 查询水腐蚀性试验过程数据列表
export function listWaterCorrosionProcess(query) {
    return request({
        url: '/soil-test/water-corrosion-process/list',
        method: 'get',
        params: query
    })
}

// 查询水腐蚀性试验过程数据详细
export function getWaterCorrosionProcess(id) {
    return request({
        url: '/soil-test/water-corrosion-process/' + id,
        method: 'get'
    })
}

// 根据样品ID查询水腐蚀性试验过程数据
export function getWaterCorrosionProcessBySampleId(sampleId) {
    return request({
        url: '/soil-test/water-corrosion-process/sample/' + sampleId,
        method: 'get'
    })
}

// 统一按 zk_sampling.id 查过程数据（兼容有委托/无委托）
export function getWaterCorrosionProcessBySamplingId(samplingId) {
    return request({
        url: '/soil-test/water-corrosion-process/sampling/' + samplingId,
        method: 'get'
    })
}

// 新增水腐蚀性试验过程数据
export function addWaterCorrosionProcess(data) {
    return request({
        url: '/soil-test/water-corrosion-process',
        method: 'post',
        data: data
    })
}

// 修改水腐蚀性试验过程数据
export function updateWaterCorrosionProcess(data) {
    return request({
        url: '/soil-test/water-corrosion-process',
        method: 'put',
        data: data
    })
}

// 删除水腐蚀性试验过程数据
export function delWaterCorrosionProcess(id) {
    return request({
        url: '/soil-test/water-corrosion-process/' + id,
        method: 'delete'
    })
}
