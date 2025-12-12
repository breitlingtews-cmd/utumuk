import request from '@/utils/request'


// 获取回次记录列表
export function getRoundTripList(boreholeId) {
    return request({
        url: '/borehole/trip/list',
        method: 'get',
        params: {
            boreholeId: boreholeId,
            pageNum: 1,
            pageSize: 10000,
            orderStr: 'start_depth asc'
        }
    })
}

// 获取最后一条回次记录列表
export function getLastRoundTrip(boreholeId) {
    return request({
        url: '/borehole/trip/getLatestRoundTrip',
        method: 'get',
        params: {
            boreholeId: boreholeId,
        }
    })
}


// 新增回次记录
export function addRoundTrip(data) {
    return request({
        url: '/borehole/trip',
        method: 'post',
        data: data
    })
}


export function getRoundTripImageList(params) {
   return request({
            url: '/borehole/trip/image/list',
            method: 'get',
            params
  })
}

export function addRoundTripImage(data) {
   return request({
            url: '/borehole/trip/image',
            method: 'post',
            data: data
   })
}
