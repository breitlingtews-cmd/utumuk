import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listProfile(query) {
  return request({
    url: '/inside/profile/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getProfile(id) {
  return request({
    url: '/inside/profile/' + id,
    method: 'get'
  })
}

// 新增【请填写功能名称】
export function addProfile(data) {
  return request({
    url: '/inside/profile/add',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateProfile(data) {
  return request({
    url: '/inside/profile/edit',
    method: 'post',
    data: data
  })
}

// 删除【请填写功能名称】
export function delProfile(ids) {
  return request({
    url: '/inside/profile/delete',
    method: 'post',
    data: ids
  })
}
