import request from '@/utils/request'


// 获取项目部门及以下用户列表
export function getProjectUserList(params) {
    return request({
        url: "/project/member/user",
        method: 'get',
        params: params
    })
}

// 项目添加成员
export function addProjectMember(data) {
    return request({
        url: "/project/member",
        method: 'post',
        data: data
    })
}

// 项目批量增加成员
export function addProjectMemberBatch(data) {
    return request({
        url: "/project/member/batchAdd",
        method: 'post',
        data: data
    })
}

// 项目成员查询
export function getProjectMemberList(params) {
    return request({
        url: "/project/member/list",
        method: 'get',
        params: params
    })
}

// 项目移除成员
export function deleteProjectMember(ids) {
    return request({
        url: "/project/member/del/"+ids,
        method: 'post',
    })
}


// 获取系统所有用户

export function getAllUserList(params) {
    return request({
        url: "/project/member/alluser",
        method: 'get',
        params: params
    })
}