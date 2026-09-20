import request from '@/utils/request'

// 获取项目详细信息
export function getProjectInfo(projectId) {
    return request({
        url: '/project/project/' + projectId,
        method: 'get'
    })
}

// 获取项目扩展信息
export function getProjectExtInfo(projectId) {
    return request({
        url: '/project/project/ext/' + projectId,
        method: 'get'
    })
}

// 获取取样信息
export function getSamplingWithType(projectId, groupBy) {
    return request({
        url: '/borehole/sampling/getSamplingWithType',
        method: 'get',
        params: {
            projectId,
            groupBy
        }
    })
}

// 获取原位试验信息
export function getTestWithType(projectId, groupBy) {
    return request({
        url: '/borehole/test/getTestWithType',
        method: 'get',
        params: {
            projectId,
            groupBy
        }
    })
}

// 获取钻孔按状态分类
export function getDesignWithStatus(projectId, groupBy) {
    return request({
        url: '/borehole-design/getDesignWithStatus',
        method: 'get',
        params: {
            projectId,
            groupBy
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

// 获取第三方合同信息
export function getKCContracts(query) {
    return request({
        url: '/project/kcapi/contracts',
        method: 'get',
        params: query
    })
}

// 退出方法
// export function logout() {
//     return request({
//         url: '/logout',
//         method: 'post'
//     })
// }


