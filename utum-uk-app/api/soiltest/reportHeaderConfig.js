import request from '@/utils/request'

export function getRockPointLoadReportHeaderConfig(projectId) {
  return request({
    url: '/soil-test/report/header-config/rock-point-load/' + projectId,
    method: 'get'
  })
}

export function getWaterCorrosionReportHeaderConfig(sampleId) {
  return request({
    url: '/soil-test/report/header-config/water-corrosion/' + sampleId,
    method: 'get'
  })
}

export function saveWaterCorrosionReportHeaderConfig(data) {
  return request({
    url: '/soil-test/report/header-config/water-corrosion',
    method: 'post',
    data
  })
}

export function getSoilSolubleSaltReportHeaderConfig(sampleId) {
  return request({
    url: '/soil-test/report/header-config/soil-soluble-salt/' + sampleId,
    method: 'get'
  })
}

export function saveSoilSolubleSaltReportHeaderConfig(data) {
  return request({
    url: '/soil-test/report/header-config/soil-soluble-salt',
    method: 'post',
    data
  })
}
