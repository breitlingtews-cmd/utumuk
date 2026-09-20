import request from '@/utils/request'

// 查询组织结构列表
export function listCompany(query) {
    return request({
        url: '/system/user/deptTree',
        method: 'get',
        params: query
    })
}