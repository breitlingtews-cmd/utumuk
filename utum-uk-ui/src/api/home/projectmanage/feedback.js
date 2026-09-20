import request from '@/utils/request'


// 新增项目
export function addFeedback(data) {
    return request({
        url: '/system/feedback',
        method: 'post',
        data: data
    })
}
