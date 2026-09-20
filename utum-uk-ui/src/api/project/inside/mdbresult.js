import request from '@/utils/request'

export function listMdbResults(query) {
  return request({
    url: '/inside/mdbresult/list',
    method: 'get',
    params: query
  })
}

export function uploadMdbResultSync(data) {
  return request({
    url: '/inside/mdbresult/sync/upload',
    method: 'post',
    data
  })
}

export function delMdbResultSync(id, projectId) {
  return request({
    url: `/inside/mdbresult/${id}`,
    method: 'delete',
    headers: projectId ? { Projectid: projectId } : undefined
  })
}

export function exportMdbResultSync(id) {
  return request({
    url: `/inside/mdbresult/${id}/sync/export`,
    method: 'get'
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

export function getMdbStandardLayers(id, query) {
  return request({
    url: `/inside/mdbresult/${id}/standard-layers`,
    method: 'get',
    params: query
  })
}

export function getMdbBoreholeTable(id, boreholeCode, query) {
  return request({
    url: `/inside/mdbresult/${id}/boreholes/${encodeURIComponent(boreholeCode)}/table`,
    method: 'get',
    params: query
  })
}
