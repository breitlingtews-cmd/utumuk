import request from '@/utils/request'


// 获取地层描述列表
export function getStratumDescriptionList(boreholeId) {
    return request({
        url: '/borehole/description/list',
        method: 'get',
        params: {
            boreholeId: boreholeId,
            pageNum: 1,
            pageSize: 10000,
            orderStr: 'stratum_top_depth asc'
        }
    })
}

// 获取最后一层地层描述的底层深度
export function getLatestBottomDepth(boreholeId) {
    return request({
        url: '/borehole/description/getLatestBottomDepth',
        method: 'get',
        params: {
            boreholeId: boreholeId,
        }
    })
}


// 新增地层描述
export function addStratumDescription(data) {
    return request({
        url: '/borehole/description',
        method: 'post',
        data: data
    })
}


// 插入地层描述
export function insertStratumDescription(data) {
    return request({
        url: '/borehole/description/insert',
        method: 'post',
        data: data
    })
}

// 获取项目的标准层
export function queryStandardStratumList(belongProjectId) {
    return request({
        url: '/stratum/standardstratum/list',
        method: 'get',
        params: {
            belongProjectId,
            pageSize: 10000,
            pageNum:1
        }
    })
}
