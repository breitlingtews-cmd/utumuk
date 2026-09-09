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
 * 删除土工试验原始数据（按委托ID删除）
 * @param entrustId 委托ID
 */
export function delGeoOriginalByEntrust(entrustId) {
    return request({
        url: '/soil-test/original/geo/deleteByEntrust',
        method: 'post',
        params: { entrustId }
    })
}

/**
 * 导入土工试验原始数据
 * @param file Excel文件
 * @param projectId 项目ID
 * @param entrustId 委托ID
 */
export function importGeoOriginal(file, projectId, entrustId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('projectId', projectId)
    if (entrustId) {
        formData.append('entrustId', entrustId)
    }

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
 * 删除岩石单轴抗压试验原始数据（按委托ID删除）
 * @param entrustId 委托ID
 */
export function delRockUniaxialOriginalByEntrust(entrustId) {
    return request({
        url: '/soil-test/original/rock-uniaxial/deleteByEntrust',
        method: 'post',
        params: { entrustId }
    })
}

/**
 * 导入岩石单轴抗压试验原始数据
 * @param file Excel文件
 * @param projectId 项目ID
 * @param entrustId 委托ID
 */
export function importRockUniaxialOriginal(file, projectId, entrustId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('projectId', projectId)
    if (entrustId) {
        formData.append('entrustId', entrustId)
    }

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
 * @param file Excel文件
 * @param projectId 项目ID
 * @param entrustId 委托ID
 */
export function importRockPointLoadOriginal(file, projectId, entrustId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('projectId', projectId)
    if (entrustId) {
        formData.append('entrustId', entrustId)
    }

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
 * 按当前项目导出岩石点荷载原始记录表
 */
export function exportRockPointLoadProjectOriginal(options = {}) {
    return request({
        url: '/soil-test/original/rock-point-load/project-original-export',
        method: 'post',
        params: options,
        // PDF预留LibreOffice启动、排队和转换时间；Excel保持原超时。
        timeout: options.format === 'pdf' ? 420000 : 60000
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

/**
 * 删除岩石点载荷试验原始数据（按委托ID删除）
 * @param entrustId 委托ID
 */
export function delRockPointLoadOriginalByEntrust(entrustId) {
    return request({
        url: '/soil-test/original/rock-point-load/deleteByEntrust',
        method: 'post',
        params: { entrustId }
    })
}

/**
 * 获取土工试验有数据的不重复委托列表
 * @param projectId 项目ID
 */
export function getGeoEntrustList(projectId) {
    return request({
        url: '/soil-test/original/geo/entrustList',
        method: 'get',
        params: { projectId }
    })
}

/**
 * 获取岩石单轴有数据的不重复委托列表
 * @param projectId 项目ID
 */
export function getRockUniaxialEntrustList(projectId) {
    return request({
        url: '/soil-test/original/rock-uniaxial/entrustList',
        method: 'get',
        params: { projectId }
    })
}

/**
 * 获取岩石点载荷有数据的不重复委托列表
 * @param projectId 项目ID
 */
export function getRockPointLoadEntrustList(projectId) {
    return request({
        url: '/soil-test/original/rock-point-load/entrustList',
        method: 'get',
        params: { projectId }
    })
}

