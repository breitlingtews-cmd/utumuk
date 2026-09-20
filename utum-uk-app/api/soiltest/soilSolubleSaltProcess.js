import request from '@/utils/request'

export function listSoilSolubleSaltProcess(query) {
  return request({ url: '/soil-test/soil-soluble-salt-process/list', method: 'get', params: query })
}

export function getSoilSolubleSaltProcessBySamplingId(samplingId) {
  return request({ url: '/soil-test/soil-soluble-salt-process/sampling/' + samplingId, method: 'get' })
}

export function addSoilSolubleSaltProcess(data) {
  return request({ url: '/soil-test/soil-soluble-salt-process', method: 'post', data })
}

export function updateSoilSolubleSaltProcess(data) {
  return request({ url: '/soil-test/soil-soluble-salt-process', method: 'put', data })
}

export function deleteSoilSolubleSaltProcess(id) {
  return request({ url: '/soil-test/soil-soluble-salt-process/' + id, method: 'delete' })
}

export function exportSoilSolubleSaltOriginal() {
  return request({
    url: '/soil-test/soil-soluble-salt-process/project-original-export',
    method: 'post',
    timeout: 60000
  })
}
