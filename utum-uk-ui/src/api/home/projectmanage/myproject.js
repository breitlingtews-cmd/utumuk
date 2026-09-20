import request from '@/utils/request'

// 查询项目列表
export function listProject(query) {
    return request({
        url: '/project/project/list',
        method: 'get',
        params: query
    })
}

// 查询项目详细
export function getProject(id) {
    return request({
        url: '/project/project/' + id,
        method: 'get'
    })
}

// 新增项目
export function addProject(data) {
    return request({
        url: '/project/project',
        method: 'post',
        data: data
    })
}

// 修改项目
export function updateProject(data) {
    return request({
        url: '/project/project/modify',
        method: 'post',
        data: data,
        headers: {
            'Projectid': data.id  // 使用项目ID作为请求头，解决未进入项目时的权限校验问题
        }
    })
}

// 删除项目
export function delProject(id) {
    return request({
        url: '/project/project/del/' + id,
        method: 'post',
        headers: {
            'Projectid': id  // 使用项目ID作为请求头，解决未进入项目时的权限校验问题
        }
    })
}

// 查询我的项目以及部分内的项目列表
export function listMyAndCoProject(query) {
    return request({
        url: '/project/project/listMyAndCoProject',
        method: 'get',
        params: query
    })
}
