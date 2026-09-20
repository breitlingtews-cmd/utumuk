import request from '@/utils/request'

export function listRockPointLoadGroups(query) {
  return request({ url: '/soil-test/original/rock-point-load/group-list', method: 'get', params: query })
}

export function getRockPointLoadGroup(sampleNo) {
  return request({
    url: '/soil-test/original/rock-point-load/group',
    method: 'get',
    params: { sampleNo }
  })
}

export function saveRockPointLoadGroup(data) {
  return request({ url: '/soil-test/original/rock-point-load/group/save', method: 'post', data })
}

export function deleteRockPointLoadGroup(sampleNo) {
  return request({
    url: '/soil-test/original/rock-point-load/group/delete',
    method: 'post',
    params: { sampleNo }
  })
}

export function listRockPointLoadSampleOptions(query) {
  return request({ url: '/soil-test/original/rock-point-load/sample-options', method: 'get', params: query })
}

export function exportRockPointLoadGroup(sampleNo, options = {}) {
  return request({
    url: '/soil-test/original/rock-point-load/group/original-export',
    method: 'post',
    params: { sampleNo, ...options },
    timeout: options.format === 'pdf' ? 420000 : 60000
  })
}

export function exportRockPointLoadProject(options = {}) {
  return request({
    url: '/soil-test/original/rock-point-load/project-original-export',
    method: 'post',
    params: options,
    timeout: options.format === 'pdf' ? 420000 : 60000
  })
}
