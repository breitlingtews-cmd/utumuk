import request from '@/utils/request'

// 查询委托批次管理列表
export function listBatch(query) {
  return request({
    url: '/soil-test/batch/list',
    method: 'get',
    params: query
  })
}

// 查询委托批次管理详细
export function getBatch(id) {
  return request({
    url: '/soil-test/batch/' + id,
    method: 'get'
  })
}

// 新增委托批次管理
export function addBatch(data) {
  return request({
    url: '/soil-test/batch',
    method: 'post',
    data: data
  })
}

// 修改委托批次管理
export function updateBatch(data) {
  return request({
    url: '/soil-test/batch',
    method: 'put',
    data: data
  })
}

// 删除委托批次管理
export function delBatch(id) {
  return request({
    url: '/soil-test/batch/' + id,
    method: 'delete'
  })
}

// 自动生成下一次试验批批号信息
export function getNextTestBatchInfo(query) {
  return request({
    url: '/soil-test/batch/getNextTestBatchInfo',
    method: 'get',
    params: query
  })
}
