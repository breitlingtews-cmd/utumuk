import request from '@/utils/request'

const ENTRUST_SAMPING_OPTION_TIMEOUT = 2 * 60 * 1000

// 查询【请填写功能名称】列表
export function listEntrust(query) {
  return request({
    url: '/soil-test/entrust/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getEntrust(id) {
  return request({
    url: '/soil-test/entrust/' + id,
    method: 'get'
  })
}

// 新增【请填写功能名称】
export function addEntrust(data) {
  return request({
    url: '/soil-test/entrust/add',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateEntrust(data) {
  return request({
    url: '/soil-test/entrust/edit',
    method: 'post',
    data: data
  })
}

// 删除【请填写功能名称】
export function delEntrust(ids) {
  return request({
    url: '/soil-test/entrust/delete',
    method: 'post',
    data: ids
  })
}



// 查询【请填写功能名称】列表
export function getSampingByEntrustId(query) {
  return request({
    url: '/soil-test/entrust/samping/option',
    method: 'get',
    params: query,
    timeout: ENTRUST_SAMPING_OPTION_TIMEOUT
  })
}

// 获取委托的收样日期和送样日期
export function getSampingEntrustDateInfo(query) {
  return request({
    url: '/soil-test/entrust/getSampingEntrustDateInfo',
    method: 'get',
    params: query
  })
}

export function getBatchSampingOptions(query) {
  return request({
    url: '/soil-test/entrust/samping/batchOption',
    method: 'get',
    params: query
  })
}

