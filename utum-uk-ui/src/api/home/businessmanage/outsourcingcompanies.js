import request from '@/utils/request'

// 查询外包公司信息列表
export function listCompanies(query) {
  return request({
    url: '/system/outcompanies/list',
    method: 'get',
    params: query
  })
}

// 查询外包公司信息详细
export function getCompanies(id) {
  return request({
    url: '/system/outcompanies/' + id,
    method: 'get'
  })
}

// 新增外包公司信息
export function addCompanies(data) {
  return request({
    url: '/system/outcompanies',
    method: 'post',
    data: data
  })
}

// 修改外包公司信息
export function updateCompanies(data) {
  return request({
    url: '/system/outcompanies/modify',
    method: 'post',
    data: data
  })
}

// 删除外包公司信息
export function delCompanies(id) {
  return request({
    url: '/system/outcompanies/del/' + id,
    method: 'post'
  })
}
