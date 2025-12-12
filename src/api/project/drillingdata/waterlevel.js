import request from '@/utils/request'


// 根据钻孔ID获取水位记录
export function getWaterLevelInfo(data) {
    return request({
        url: '/ground-water/find',
        method: 'get',
        params:data
    })
}

// 添加水位记录
export function addWaterLevel(data) {
    return request({
        url: '/ground-water/add',
        method: 'post',
        data:data
    })
}

