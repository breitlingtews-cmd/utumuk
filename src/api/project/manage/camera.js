import request from '@/utils/request'

// 新增摄像头
export function addUkCamera(data) {
    return request({
        url: '/device/camera',
        method: 'post',
        data
    })
}

// 修改摄像头
export function editUkCamera(data) {
    return request({
        url: '/device/camera/modify',
        method: 'post',
        data
    })
}

// 查询摄像头列表
export function getUkCameraList(data) {
    return request({
        url: '/device/camera/list',
        method: 'get',
        params: data
    })
}

// 查询摄像头详情
export function getUkCamera(id) {
    return request({
        url: '/device/camera/' + id,
        method: 'get',
    })
}

// 删除摄像头
export function removeUkCamera(ids) {
    return request({
        url: '/device/camera/del/'+ids,
        method: 'post',
    })
}
