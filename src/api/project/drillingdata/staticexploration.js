import request from '@/utils/request'


// 根据钻孔ID获取静探数据
export function getStaticData(data) {
    return request({
        url: '/borehole-data/static/find',
        method: 'get',
        params:data
    })
}

// 上传静探数据
export function addStaticData(data) {
    return request({
        url: '/borehole-data/static/upload',
        method: 'post',
        data:data
    })
}

