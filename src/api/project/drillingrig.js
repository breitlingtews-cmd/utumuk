import request from '@/utils/request'

// 新增钻机班组
export function addDrillingRigGroup(data) {
    return request({
        url: '/device/drillingRigGroup',
        method: 'post',
        data
    })
}

// 修改钻机班组
export function editDrillingRigGroup(data) {
    return request({
        url: '/device/drillingRigGroup/modify',
        method: 'post',
        data
    })
}

// 查询钻机班组列表
export function getDrillingRigGroupList(belongProjectId) {
    return request({
        url: '/device/drillingRigGroup/list',
        method: 'get',
        params: {
            belongProjectId
        }
    })
}

// 查询钻机班组详情
export function getDrillingRigGroup(id) {
    return request({
        url: '/device/drillingRigGroup/' + id,
        method: 'get',
    })
}

// 删除钻机班组及钻机
export function deleteDrillingRigGroupByIds(ids) {
    return request({
        url: '/device/drillingRigGroup/del/' + ids,
        method: 'post',
    })
}

// 查询钻机列表
export function getDrillingRigList(belongDrillingGroupId, currentPage, pageSize) {
    return request({
        url: '/device/drillingRig/list',
        method: 'get',
        params: {
            belongDrillingGroupId,
            pageNum: currentPage,
            pageSize
        }
    })
}


// 新增钻机
export function addDrillingRig(data) {
    return request({
        url: '/device/drillingRig',
        method: 'post',
        data
    })
}

// 编辑钻机
export function editDrillingRig(data) {
    return request({
        url: '/device/drillingRig/modify',
        method: 'post',
        data
    })
}

// 删除钻机
export function deleteDrillingRig(ids) {
    return request({
        url: '/device/drillingRig/del/' + ids,
        method: 'post',
    })
}

// 查询项目列表
export function getProjectList(query = {}) {
    return request({
        url: '/project/project/list',
        method: 'get',
        params: {
            pageSize: 10000,
            pageNum: 1,
            ...query
        }
    })
}

// 迁移钻机
export function copyDrillingRig(fromProjectId, toProjectId) {
    return request({
        url: '/device/drillingRig/copy',
        method: 'post',
        data: {
            fromProjectId,
            toProjectId
        }
    })
}
