import request from '@/utils/request'

/**
 * 查询土工试验原始数据列表
 * @param query 查询参数
 */
export function listGeoOriginal(query) {
    return request({
        url: '/soil-test/original/geo/list',
        method: 'get',
        params: query
    })
}

/**
 * 获取土工试验原始数据详情
 * @param id 数据ID
 */
export function getGeoOriginal(id) {
    return request({
        url: '/soil-test/original/geo/' + id,
        method: 'get'
    })
}

/**
 * 新增土工试验原始数据
 * @param data 数据对象
 */
export function addGeoOriginal(data) {
    return request({
        url: '/soil-test/original/geo/add',
        method: 'post',
        data: data
    })
}

/**
 * 修改土工试验原始数据
 * @param data 数据对象
 */
export function updateGeoOriginal(data) {
    return request({
        url: '/soil-test/original/geo/edit',
        method: 'post',
        data: data
    })
}

/**
 * 删除土工试验原始数据（按项目ID删除所有）
 * @param projectId 项目ID
 */
export function delGeoOriginalByProject(projectId) {
    return request({
        url: '/soil-test/original/geo/deleteByProject',
        method: 'post',
        params: { projectId }
    })
}

/**
 * 导入土工试验原始数据
 * @param file Excel文件
 * @param projectId 项目ID
 */
export function importGeoOriginal(file, projectId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('projectId', projectId)

    return request({
        url: '/soil-test/original/geo/import',
        method: 'post',
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

/**
 * 导出土工试验原始数据
 * @param query 查询参数
 */
export function exportGeoOriginal(query) {
    return request({
        url: '/soil-test/original/geo/export',
        method: 'post',
        data: query,
        responseType: 'blob'
    })
}

// ==================== 岩石单轴抗压试验原始数据 ====================

/**
 * 查询岩石单轴抗压试验原始数据列表
 * @param query 查询参数
 */
export function listRockUniaxialOriginal(query) {
    return request({
        url: '/soil-test/original/rock-uniaxial/list',
        method: 'get',
        params: query
    })
}

/**
 * 获取岩石单轴抗压试验原始数据详情
 * @param id 数据ID
 */
export function getRockUniaxialOriginal(id) {
    return request({
        url: '/soil-test/original/rock-uniaxial/' + id,
        method: 'get'
    })
}

/**
 * 新增岩石单轴抗压试验原始数据
 * @param data 数据对象
 */
export function addRockUniaxialOriginal(data) {
    return request({
        url: '/soil-test/original/rock-uniaxial/add',
        method: 'post',
        data: data
    })
}

/**
 * 修改岩石单轴抗压试验原始数据
 * @param data 数据对象
 */
export function updateRockUniaxialOriginal(data) {
    return request({
        url: '/soil-test/original/rock-uniaxial/edit',
        method: 'post',
        data: data
    })
}

/**
 * 删除岩石单轴抗压试验原始数据（按项目ID删除所有）
 * @param projectId 项目ID
 */
export function delRockUniaxialOriginalByProject(projectId) {
    return request({
        url: '/soil-test/original/rock-uniaxial/deleteByProject',
        method: 'post',
        params: { projectId }
    })
}

/**
 * 导入岩石单轴抗压试验原始数据
 * @param file Excel文件
 * @param projectId 项目ID
 */
export function importRockUniaxialOriginal(file, projectId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('projectId', projectId)

    return request({
        url: '/soil-test/original/rock-uniaxial/import',
        method: 'post',
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

/**
 * 导出岩石单轴抗压试验原始数据
 * @param query 查询参数
 */
export function exportRockUniaxialOriginal(query) {
    return request({
        url: '/soil-test/original/rock-uniaxial/export',
        method: 'post',
        data: query,
        responseType: 'blob'
    })
}

// ==================== 岩石点载荷试验原始数据 ====================

/**
 * 查询岩石点载荷试验原始数据列表
 */
export function listRockPointLoadOriginal(query) {
    return request({
        url: '/soil-test/original/rock-point-load/list',
        method: 'get',
        params: query
    })
}

/**
 * 导入岩石点载荷试验原始数据
 */
export function importRockPointLoadOriginal(file, projectId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('projectId', projectId)

    return request({
        url: '/soil-test/original/rock-point-load/import',
        method: 'post',
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

/**
 * 删除岩石点载荷试验原始数据（按项目ID删除所有）
 * @param projectId 项目ID
 */
export function delRockPointLoadOriginalByProject(projectId) {
    return request({
        url: '/soil-test/original/rock-point-load/deleteByProject',
        method: 'post',
        params: { projectId }
    })
}
