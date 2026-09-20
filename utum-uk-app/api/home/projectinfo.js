import request from '@/utils/request'

// 获取项目详细信息
export function getProjectInfo(projectId) {
    return request({
        url: '/project/project/' + projectId,
        method: 'get'
    })
}

// 获取取样信息
export function getSamplingWithType(projectId) {
    return request({
        url: '/borehole/sampling/getSamplingWithType',
        method: 'get',
        params: {
            projectId
        }
    })
}

// 获取原位试验信息
export function getTestWithType(projectId) {
    return request({
        url: '/borehole/test/getTestWithType',
        method: 'get',
        params: {
            projectId
        }
    })
}

// 获取钻孔按状态分类
export function getDesignWithStatus(projectId) {
    return request({
        url: '/borehole-design/getDesignWithStatus',
        method: 'get',
        params: {
            projectId
        }
    })
}

// 根据传递的月份获取项目的钻孔相关信息
export function getBoreInfoByMonth(projectId, month) {
    return request({
        url: '/borehole-design/getBoreInfoByMonth',
        method: 'get',
        params: {
            projectId,
            month
        }
    })
}


// 退出方法
// export function logout() {
//     return request({
//         url: '/logout',
//         method: 'post'
//     })
// }


