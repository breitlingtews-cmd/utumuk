import request from '@/utils/request'


// 根据钻孔ID获取终孔记录
export function getEndingInfo(data) {
    return request({
        url: '/ending-info/find',
        method: 'get',
        params:data
    })
}

// 根据钻孔ID添加终孔记录
export function addEndingInfo(data) {
    return request({
        url: '/ending-info/add',
        method: 'post',
        data:data
    })
}

