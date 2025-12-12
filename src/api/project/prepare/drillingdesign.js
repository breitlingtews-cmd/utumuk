import request from '@/utils/request'

// 获取钻孔设计列表
export function getBroeDesign(data) {
    return request({
        url: '/borehole-design/list',
        method: 'get',
        params: data
    })
}

// 获取钻孔设计列表(包含终孔时间)
export function getBroeDesignWithEndingTime(data) {
    return request({
        url: '/borehole-design/listWithEndingTime',
        method: 'get',
        params: data
    })
}

// 获取钻孔设计列表
export function getBroeDesignLikeBoreholeCode(data) {
    return request({
        url: '/borehole-design/listAllLikeBoreholeCode',
        method: 'get',
        params: data
    })
}
// 删除钻孔设计信息
export function deleteDesign(data) {
    return request({
        url: '/borehole-design/delete',
        method: 'post',
        data: data
    })
}

// 更新钻孔设计
export function updateDesign(data) {
    return request({
        url: '/borehole-design/update',
        method: 'post',
        data: data
    })
}

// 上传钻孔设计excel
export function uploadDesignExcel(data) {
    return request({
        url: '/borehole-design/import/excel',
        method: 'post',
        data: data
    })
}

// 添加钻孔设计数据
export function addDesign(data) {
    return request({
        url: '/borehole-design/add',
        method: 'post',
        data: data
    })
}

// 添加钻孔设计数据
export function getWorkPoints(data) {
    return request({
        url: '/borehole-design/workpoints',
        method: 'get',
        params: data
    })
}


export function batchUpdateDesign(data) {
    return request({
        url: '/borehole-design/batchUpdate',
        method: 'post',
        data: data
    })
}
