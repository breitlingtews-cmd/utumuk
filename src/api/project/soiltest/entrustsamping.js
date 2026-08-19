import request from '@/utils/request'

const ENTRUST_SAMPING_BATCH_TIMEOUT = 2 * 60 * 1000

// 查询【请填写功能名称】列表
export function listSamping(query) {
  return request({
    url: '/soil-test/entrust-samping/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getSamping(id) {
  return request({
    url: '/soil-test/entrust-samping/' + id,
    method: 'get'
  })
}
// 新增【请填写功能名称】
export function saveBatch(data) {
  return request({
    url: '/soil-test/entrust-samping/save-batch',
    method: 'post',
    data: data,
    timeout: ENTRUST_SAMPING_BATCH_TIMEOUT
  })
}

// 新增【请填写功能名称】
export function addSamping(data) {
  return request({
    url: '/soil-test/entrust-samping/add',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateSamping(data) {
  return request({
    url: '/soil-test/entrust-samping/edit',
    method: 'post',
    data: data
  })
}

// 删除【请填写功能名称】
export function delSamping(id) {
  return request({
    url: '/soil-test/entrust-samping/delete',
    method: 'post',
    data: id

  })
}




// 根据选择的option数组获取委托样品列表
export function getEntrustSamplingByOptions(options) {
  return request({
    url: '/soil-test/entrust-samping/getEntrustSamplingByOptions',
    method: 'post',
    data: options,
    timeout: ENTRUST_SAMPING_BATCH_TIMEOUT
  })
}

// 查询【请填写功能名称】列表
export function listSampingByProjectId(query) {
  return request({
    url: '/soil-test/entrust-samping/listByProjectId',
    method: 'get',
    params: query
  })
}

// 查询项目下所有钻孔取样（不依赖委托，直接查 zk_sampling + zk_design）
export function listAllSampingByProjectId(projectId, includeTemporary = false) {
  return request({
    url: '/soil-test/entrust-samping/listAllByProjectId',
    method: 'get',
    params: { projectId, includeTemporary, pageNum: 1, pageSize: 99999 }
  })
}


export function getEntrustSampingChart(query) {
  return request({
    url: '/soil-test/entrust-samping/getEntrustSampingChart',
    method: 'get',
    params: query
  })
}

// 收样接口
export function receiveSamping(data) {
  return request({
    url: '/soil-test/entrust-samping/receive',
    method: 'post',
    data: data
  })
}
