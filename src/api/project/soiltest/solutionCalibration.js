import request from '@/utils/request'

export function listSolutionCalibration(query) {
  return request({ url: '/soil-test/solution-calibration/list', method: 'get', params: query })
}

export function getSolutionCalibration(id) {
  return request({ url: `/soil-test/solution-calibration/${id}`, method: 'get' })
}

export function addSolutionCalibration(data) {
  return request({ url: '/soil-test/solution-calibration', method: 'post', data })
}

export function updateSolutionCalibration(data) {
  return request({ url: '/soil-test/solution-calibration', method: 'put', data })
}

export function completeSolutionCalibration(id) {
  return request({ url: `/soil-test/solution-calibration/${id}/complete`, method: 'post' })
}

export function reopenSolutionCalibration(id) {
  return request({ url: `/soil-test/solution-calibration/${id}/reopen`, method: 'post' })
}

export function restoreSolutionCalibration(id) {
  return request({ url: `/soil-test/solution-calibration/${id}/restore`, method: 'post' })
}

export function voidSolutionCalibration(id) {
  return request({ url: `/soil-test/solution-calibration/${id}/void`, method: 'post' })
}

export function deleteSolutionCalibration(id) {
  return request({ url: `/soil-test/solution-calibration/${id}`, method: 'delete' })
}

export function deleteCustomSolution(sheetId, itemId) {
  return request({ url: `/soil-test/solution-calibration/${sheetId}/item/${itemId}`, method: 'delete' })
}

export function exportSolutionCalibration(id) {
  return request({ url: `/soil-test/solution-calibration/${id}/export`, method: 'post', timeout: 60000 })
}
