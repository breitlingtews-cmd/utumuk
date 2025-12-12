import request from '@/utils/request'

// 查询项目扩展管理列表
export function listExtra(query) {
  return request({
    url: '/system/extra/list',
    method: 'get',
    params: query
  })
}

// 查询项目扩展管理详细
export function getExtra(id) {
  return request({
    url: '/system/extra/' + id,
    method: 'get'
  })
}

// 新增项目扩展管理
export function addExtra(data) {
  return request({
    url: '/system/extra',
    method: 'post',
    data: data
  })
}

// 修改项目扩展管理
export function updateExtra(data) {
  return request({
    url: '/system/extra',
    method: 'put',
    data: data
  })
}

// 删除项目扩展管理
export function delExtra(id) {
  return request({
    url: '/system/extra/' + id,
    method: 'delete'
  })
}


// 查询项目扩展属性列表
export function listAttribute(query) {
  return request({
    url: '/system/extra/attribute/list',
    method: 'get',
    params: query
  })
}

// 查询项目扩展属性详细
export function getAttribute(query) {
  return request({
    url: '/system/extra/attribute',
    method: 'get',
    params: query
  })
}

// 新增项目扩展属性
export function addAttribute(data) {
  return request({
    url: '/system/extra/attribute',
    method: 'post',
    data: data
  })
}

// 修改项目扩展属性
export function updateAttribute(data) {
  return request({
    url: '/system/extra/attribute/modiy',
    method: 'post',
    data: data
  })
}

// 删除项目扩展属性
export function delAttribute(data) {
  return request({
    url: '/system/extra/attribute/del',
    method: 'post',
    data: data
  })
}
