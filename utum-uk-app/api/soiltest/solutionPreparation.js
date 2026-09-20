import request from '@/utils/request'

export function listSolutionPreparation(query) {
  return request({
    url: '/soil-test/solution-preparation/list',
    method: 'get',
    params: query
  })
}

export function getSolutionPreparation(id) {
  return request({
    url: '/soil-test/solution-preparation/' + id,
    method: 'get'
  })
}

export function addSolutionPreparation(data) {
  return request({
    url: '/soil-test/solution-preparation',
    method: 'post',
    data
  })
}

export function updateSolutionPreparation(data) {
  return request({
    url: '/soil-test/solution-preparation',
    method: 'put',
    data
  })
}

export function deleteSolutionPreparation(id) {
  return request({
    url: '/soil-test/solution-preparation/' + id,
    method: 'delete'
  })
}

export function exportSolutionPreparation(data) {
  return request({
    url: '/soil-test/solution-preparation/export',
    method: 'post',
    data,
    timeout: 60000
  })
}
