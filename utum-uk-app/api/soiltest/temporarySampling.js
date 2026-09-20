import request from '@/utils/request'

export function listTemporarySampling(params) {
  return request({ url: '/soil-test/temporary-sampling/list', method: 'get', params })
}

export function getTemporarySampling(id) {
  return request({ url: `/soil-test/temporary-sampling/${id}`, method: 'get' })
}

export function getTemporarySamplingPendingCount(projectId) {
  return request({ url: '/soil-test/temporary-sampling/pending-count', method: 'get', params: { projectId } })
}

export function addTemporarySampling(data) {
  return request({ url: '/soil-test/temporary-sampling', method: 'post', data })
}

export function updateTemporarySampling(data) {
  return request({ url: '/soil-test/temporary-sampling', method: 'put', data })
}

export function voidTemporarySampling(id, version) {
  return request({ url: `/soil-test/temporary-sampling/${id}/void`, method: 'post', params: { version } })
}

export function restoreTemporarySampling(id, version) {
  return request({ url: `/soil-test/temporary-sampling/${id}/restore`, method: 'post', params: { version } })
}

export function deleteTemporarySampling(id, version) {
  return request({ url: `/soil-test/temporary-sampling/${id}`, method: 'delete', params: { version } })
}

export function convertTemporarySampling(id, data) {
  return request({ url: `/soil-test/temporary-sampling/${id}/convert`, method: 'post', data })
}
