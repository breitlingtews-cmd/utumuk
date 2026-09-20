import request from '@/utils/request'

export function listWaterCorrosionProcess(query) {
  return request({ url: '/soil-test/water-corrosion-process/list', method: 'get', params: query })
}

export function getWaterCorrosionProcessBySamplingId(samplingId) {
  return request({ url: '/soil-test/water-corrosion-process/sampling/' + samplingId, method: 'get' })
}

export function addWaterCorrosionProcess(data) {
  return request({ url: '/soil-test/water-corrosion-process', method: 'post', data })
}

export function updateWaterCorrosionProcess(data) {
  return request({ url: '/soil-test/water-corrosion-process', method: 'put', data })
}

export function deleteWaterCorrosionProcess(id) {
  return request({ url: '/soil-test/water-corrosion-process/' + id, method: 'delete' })
}

export function exportWaterCorrosionOriginal() {
  return request({
    url: '/soil-test/water-corrosion-process/project-original-export',
    method: 'post',
    timeout: 60000
  })
}
