import request from '@/utils/request'

export function listMdbResults(query) {
  return request({
    url: '/inside/mdbresult/list',
    method: 'get',
    params: query
  })
}

export function uploadMdbResult(data) {
  return request({
    url: '/inside/mdbresult/upload',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function getMdbResultViewer(id) {
  return request({
    url: `/inside/mdbresult/${id}/viewer`,
    method: 'get'
  })
}

export function listMdbBoreholes(id, query) {
  return request({
    url: `/inside/mdbresult/${id}/boreholes`,
    method: 'get',
    params: query
  })
}

export function getMdbBoreholeDetail(id, boreholeCode) {
  return request({
    url: `/inside/mdbresult/${id}/boreholes/${encodeURIComponent(boreholeCode)}`,
    method: 'get'
  })
}
