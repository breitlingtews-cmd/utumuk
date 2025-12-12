import request from '@/utils/request'


// 获取钻孔开孔
export function getOpenHole(boreholeId) {
    return request({
        url: '/borehole/hole/getByBoreholeId',
        method: 'get',
        params: {
            boreholeId: boreholeId
        }
    })
}

// 新增钻孔开孔
export function addOpenHole(data) {
    return request({
        url: '/borehole/hole',
        method: 'post',
        data: data
    })
}

// 获取钻机树
export function getRigTree(belongProjectId) {
    return request({
        url: '/device/drillingRig/tree',
        method: 'get',
        params: {
            belongProjectId: belongProjectId,
            pageNum: 1,
            pageSize: 10000
        }
    })
}
