import request from '@/utils/request'

export function previewWaterCorrosionData(sampleId) {
  return request({
    url: '/soil-test/report/preview/water-corrosion/' + sampleId + '/data',
    method: 'post',
    timeout: 60000
  })
}

export function previewWaterCorrosionReport(sampleId) {
  return request({
    url: '/soil-test/report/preview/water-corrosion/' + sampleId,
    method: 'post',
    timeout: 60000
  })
}

export function previewWaterCorrosionDocument(sampleId) {
  return request({
    url: '/soil-test/report/preview/water-corrosion/' + sampleId + '/document',
    method: 'post',
    timeout: 120000
  })
}

export function previewSoilSolubleSaltData(sampleId) {
  return request({
    url: '/soil-test/report/preview/soil-soluble-salt/' + sampleId + '/data',
    method: 'post',
    timeout: 60000
  })
}

export function previewSoilSolubleSaltReport(sampleId) {
  return request({
    url: '/soil-test/report/preview/soil-soluble-salt/' + sampleId,
    method: 'post',
    timeout: 60000
  })
}

export function previewSoilSolubleSaltDocument(sampleId) {
  return request({
    url: '/soil-test/report/preview/soil-soluble-salt/' + sampleId + '/document',
    method: 'post',
    timeout: 120000
  })
}
