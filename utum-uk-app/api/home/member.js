import request from '@/utils/request'
import store from '@/store'
import offline from '@/utils/offline'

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
    if(store.state.settings.offline){
        //自己在offline里面创建方法
        return offline.getProjectMemberList(params);
    } else {
        return request({
            url: "/project/member/list",
            method: 'get',
            params: params
        })
    }
}

// 项目移除成员
export function deleteProjectMember(ids) {
    return request({
        url: "/project/member/del/"+ids,
        method: 'post',
    })
}