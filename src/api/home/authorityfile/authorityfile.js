import request from '@/utils/request'

// 查询规范文件列表
export function listAuthorityFile(query) {
    return request({
        url: '/system/authorityfile/list',
        method: 'get',
        params: query
    })
}

// 查询规范文件详细
export function getAuthorityFile(id) {
    return request({
        url: '/system/authorityfile/' + id,
        method: 'get'
    })
}

// 新增规范文件
export function addAuthorityFile(data) {
    return request({
        url: '/system/authorityfile',
        method: 'post',
        data: data,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// 修改规范文件
export function updateAuthorityFile(data) {
    return request({
        url: '/system/authorityfile/modify',
        method: 'post',
        data: data,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// 删除规范文件
export function delAuthorityFile(id) {
    return request({
        url: '/system/authorityfile/del/' + id,
        method: 'post'
    })
}
