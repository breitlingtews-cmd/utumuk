import request from '@/utils/request'

// 新增标准层
export function addStandardStratum(data) {
    return request({
        url: '/stratum/standardstratum',
        method: 'post',
        data
    })
}


// 插入标准层
export function insertStandardStratum(data) {
    return request({
        url: '/stratum/standardstratum/insert',
        method: 'post',
        data
    })
}

// 修改地层
export function editStandardStratum(data) {
    return request({
        url: '/stratum/standardstratum/update',
        method: 'post',
        data
    })
}


// 查询标准地层列表
export function getStandardStratumList(belongProjectId, pageNum, pageSize) {
    return request({
        url: '/stratum/standardstratum/list',
        method: 'get',
        params: {
            belongProjectId,
            pageSize,
            pageNum,
            orderByColumn: 'layerCode'
        }
    })
}

// 删除地层
export function deleteStandardStratum(ids) {
    return request({
        url: '/stratum/standardstratum/del/' + ids,
        method: 'post',
    })
}

// 获取地层详情
export function getStandardStratum(id) {
    return request({
        url: '/stratum/standardstratum/' + id,
        method: 'get',
    })
}

// 迁移标准层
export function copyStandardStratum(fromProjectId, toProjectId) {
    return request({
        url: '/stratum/standardstratum/copy',
        method: 'post',
        data: {
            fromProjectId,
            toProjectId
        }
    })
}

// 上传标准地层excel
export function importStandardStratum(formData) {
    return request({
        url: '/stratum/standardstratum/importData',
        method: 'post',
        data: formData
    })
}

// 上传标准地层的照片
export function uploadStandardStratumImage(formData) {
    return request({
        url: '/common/upload/images',
        method: 'post',
        data: formData,
        headers: {
            repeatSubmit: false
        }
    })
}

// 下载模板
export function templateStandardStratum() {
    return request({
        url: '/stratum/standardstratum/importTemplate',
        method: 'post',
    })
}
