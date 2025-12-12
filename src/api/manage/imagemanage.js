import request from '@/utils/request'

export function selectImageByOptionsData(data) {
    return request({
      url: '/selectImageByOptions',
      method: 'post',
      params: data
    })
}