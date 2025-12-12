import request from '@/utils/request'

// 查询岩芯照片列表
export function listPhoto(query) {
  return request({
    url: '/borehole/core-photo/list',
    method: 'get',
    params: query
  })
}

// 查询岩芯照片详细
export function getPhoto(id) {
  return request({
    url: '/borehole/core-photo/' + id,
    method: 'get'
  })
}

// 新增岩芯照片
export function addPhoto(data) {
  return request({
    url: '/borehole/core-photo/add',
    method: 'post',
    data: data
  })
}

// 修改岩芯照片
export function updatePhoto(data) {
  return request({
    url: '/borehole/core-photo/edit',
    method: 'post',
    data: data
  })
}

// 删除岩芯照片
export function delPhoto(ids) {
  return request({
    url: '/borehole/core-photo/delete',
    method: 'post',
	data:ids
  })
}
