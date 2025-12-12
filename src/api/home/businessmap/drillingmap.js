import request from '@/utils/request'

// 根据圆形区域查询钻孔
export function QueryBoreByCircle(data) {
    return request({
        url: '/map/queryBoreByCircle',
        method: 'post',
        data: data
    })
}

// 根据多边形区域查询钻孔
export function QueryBoreByPolygon(data) {
    return request({
        url: '/map/queryBoreByPolygon',
        method: 'post',
        data: data
    })
}

// 返回缓冲区
export function DrawLineBuffer(data) {
    return request({
        url: '/map/drawLineBuffer',
        method: 'post',
        data: data
    })
}

// 生成桩线
export function GenerateMileage(data) {
    return request({
        url: '/map/generateMileage',
        method: 'post',
        data: data
    })
}

// 生成桩线
export function ReadKml(data) {
    return request({
        url: '/map/readKml',
        method: 'post',
        data: data,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}



