import request from '@/utils/request'


// 获取取样列表
export function getSamplingList(boreholeId) {
    return request({
        url: '/borehole/sampling/list',
        method: 'get',
        params: {
            boreholeId: boreholeId,
            pageNum: 1,
            pageSize: 10000,
            orderStr: 'top_depth asc'
        }
    })
}


// 新增取样
export function addSampling(data) {
    return request({
        url: '/borehole/sampling',
        method: 'post',
        data: data
    })
}

// 匹配地层
export function matchStratum(data) {
    return request({
        url: '/borehole/sampling/matchStratum',
        method: 'post',
        data: data
    })
}

export function getNextSamplingCode(params) {
    return request({
        url: '/borehole/sampling/nextSamplingCode',
        method: 'get',
        params
    })
}
