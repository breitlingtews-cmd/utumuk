import request from '@/utils/request'


// 拉取地层描述到外业调整表中
export function pullStratumDescription(id) {
    return request({
        url: '/inside/description/pullStratum',
        method: 'get',
        params: {
            id: id
        }
    })
}


// 获取地层详情
export function getNyStratum(id) {
    return request({
        url: '/inside/description/' + id,
        method: 'get',
    })
}


// 获取地层描述列表
export function getNyStratumDescriptionList(params) {
    return request({
        url: '/inside/description/list',
        method: 'get',
        params: {
            ...params,
            orderStr: 'stratum_bottom_depth asc'
        }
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
            pageNum: 1
        }
    })
}

// 修改地层
export function editNyStratum(data) {
    return request({
        url: '/inside/description/update',
        method: 'post',
        data
    })
}

// 合并地层
export function mergeNyStratum(data) {
    return request({
        url: '/inside/description/merge',
        method: 'post',
        data
    })
}

// 拆分地层
export function splitNyStratum(data) {
    return request({
        url: '/inside/description/split',
        method: 'post',
        data
    })
}

// 取消合并地层
export function cancelMergeNyStratum(data) {
    return request({
        url: '/inside/description/cancelMerge',
        method: 'post',
        data
    })
}

// 取消全部操作 恢复原始数据
export function cancelAllOperation(boreholeId) {
    return request({
        url: '/inside/description/cancelAll',
        method: 'get',
        params: {
            boreholeId
        }
    })
}
