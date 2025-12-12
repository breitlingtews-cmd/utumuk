import request from '@/utils/request'

export function importData(data) {
    return request({
      url: '/transfer/import',
      method: 'post',
      data: data,
      timeout: 60000
    })
}

export function exportData(data) {
    return request({
      url: '/transfer/export',
      method: 'post',
      responseType: 'blob',
      data: data,
      timeout: 60000
    })
}

