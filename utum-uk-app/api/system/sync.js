import request from '@/utils/request'


// 同步数据
export function syncTableData(data) {
    return request({
        url: '/system/sync/single',
        method: 'post',
        data: data
    })
}
