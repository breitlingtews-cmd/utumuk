import request from '@/utils/request'

// 查询钻孔复测列表
export function listZkMeasureRetest(query) {
  return request({
    url: '/measure/retest/list',
    method: 'get',
    params: query
  })
}

// 查询钻孔复测详细
export function getZkMeasureRetest(id) {
  return request({
    url: '/measure/retest/' + id,
    method: 'get'
  })
}

// 获取钻孔测量详情
export function getZkMeasureRetestByBoreholeId(id) {
  return request({
    url: '/measure/retest/getByBoreholeId',
    params: {
      boreholeId: id
    },
    method: 'get',
  })
}

// 新增钻孔复测
export function addZkMeasureRetest(data) {
  return request({
    url: '/measure/retest',
    method: 'post',
    data: data
  })
}

// 修改钻孔复测
export function editZkMeasureRetest(data) {
  return request({
    url: '/measure/retest',
    method: 'put',
    data: data
  })
}

// 删除钻孔复测
export function deleteZkMeasureRetest(id) {
  return request({
    url: '/measure/retest/' + id,
    method: 'delete'
  })
}


// 上传钻孔复测excel
export function importZkMeasureRetest(formData) {
  return request({
    url: '/measure/retest/import',
    method: 'post',
    data: formData
  })
}

