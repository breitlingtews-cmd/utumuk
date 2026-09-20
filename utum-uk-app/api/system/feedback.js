import request from '@/utils/request'

// 新增加反馈
export function addFeedback(data) {
    return request({
        url: '/system/feedback',
        method: 'post',
        data: data
    })
}