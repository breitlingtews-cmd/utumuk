import request from '@/utils/request'

// 新增钻孔测量
export function addZkMeasure(data) {
    return request({
        url: '/borehole/measure',
        method: 'post',
        data
    })
}


// 修改钻孔测量
export function editZkMeasure(data) {
    return request({
        url: '/borehole/measure/update',
        method: 'post',
        data
    })
}


// 查询钻孔测量列表
export function getZkMeasureList(projectId, boreholeCode, pageNum, pageSize) {
    return request({
        url: '/borehole/measure/searchByBoreholeCode',
        method: 'get',
        params: {
            projectId,
            boreholeCode,
            pageSize,
            pageNum,
            orderStr: 'borehole_code ASC'
        }
    })
}

// 删除钻孔测量
export function deleteZkMeasure(ids) {
    return request({
        url: '/borehole/measure/delete',
        method: 'post',
        data: ids
    })
}

// 获取钻孔测量详情
export function getZkMeasure(id) {
    return request({
        url: '/borehole/measure/getByBoreholeId',
        params: {
            boreholeId: id
        },
        method: 'get',
    })
}


// 查询项目的钻孔列表
export function getBoreHoleList(belongProjectId) {
    return request({
        url: '/borehole-design/list',
        method: 'get',
        params: {
            belongProjectId,
            pageNum: 1,
            pageSize: 100000
        }
    })
}

// 查询项目的钻孔列表 过滤掉已经有测量数据的钻孔
export function listFilterAlreadyMeasure(belongProjectId) {
    return request({
        url: '/borehole-design/listFilterAlreadyMeasure',
        method: 'get',
        params: {
            belongProjectId,
            pageNum: 1,
            pageSize: 100000
        }
    })
}

// 查询项目的钻孔列表
export function getBoreHoleListPage(belongProjectId, queryParams) {
    return request({
        url: '/borehole-design/list',
        method: 'get',
        params: {
            ...queryParams,
            belongProjectId,
        }
    })
}


// 上传钻孔测量excel
export function importZkMeasure(formData) {
    return request({
        url: '/borehole/measure/import',
        method: 'post',
        data: formData
    })
}

// 查询项目的钻孔列表 过滤掉已经有复测数据的钻孔
export function listFilterAlreadyMeasureRetest(query) {
    return request({
        url: '/borehole-design/listFilterAlreadyMeasureRetest',
        method: 'get',
        params: query
    })
}