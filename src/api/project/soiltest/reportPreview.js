import request from '@/utils/request'

/**
 * 预览土工试验成果表
 * @param projectId 项目ID
 */
export function previewGeoReport(projectId) {
    return request({
        url: '/soil-test/report/preview/geo/' + projectId,
        method: 'post'
    })
}

/**
 * 获取土工试验成果表表头配置
 * @param projectId 项目ID
 */
export function getGeoReportHeaderConfig(projectId) {
    return request({
        url: '/soil-test/report/header-config/geo/' + projectId,
        method: 'get'
    })
}

/**
 * 保存土工试验成果表表头配置
 * @param data 表头配置
 */
export function saveGeoReportHeaderConfig(data) {
    return request({
        url: '/soil-test/report/header-config/geo',
        method: 'post',
        data
    })
}

/**
 * 获取岩石单轴抗压成果表表头配置
 * @param projectId 项目ID
 */
export function getRockUniaxialReportHeaderConfig(projectId) {
    return request({
        url: '/soil-test/report/header-config/rock-uniaxial/' + projectId,
        method: 'get'
    })
}

/**
 * 保存岩石单轴抗压成果表表头配置
 * @param data 表头配置
 */
export function saveRockUniaxialReportHeaderConfig(data) {
    return request({
        url: '/soil-test/report/header-config/rock-uniaxial',
        method: 'post',
        data
    })
}

/**
 * 获取岩石点荷载成果表表头配置
 * @param projectId 项目ID
 */
export function getRockPointLoadReportHeaderConfig(projectId) {
    return request({
        url: '/soil-test/report/header-config/rock-point-load/' + projectId,
        method: 'get'
    })
}

/**
 * 保存岩石点荷载成果表表头配置
 * @param data 表头配置
 */
export function saveRockPointLoadReportHeaderConfig(data) {
    return request({
        url: '/soil-test/report/header-config/rock-point-load',
        method: 'post',
        data
    })
}

/**
 * 获取水腐蚀性分析成果表表头配置
 * @param sampleId 取样ID
 */
export function getWaterCorrosionReportHeaderConfig(sampleId) {
    return request({
        url: '/soil-test/report/header-config/water-corrosion/' + sampleId,
        method: 'get'
    })
}

/**
 * 保存水腐蚀性分析成果表表头配置
 * @param data 表头配置
 */
export function saveWaterCorrosionReportHeaderConfig(data) {
    return request({
        url: '/soil-test/report/header-config/water-corrosion',
        method: 'post',
        data
    })
}

/**
 * 获取土中易溶盐分析成果表表头配置
 * @param sampleId 取样ID
 */
export function getSoilSolubleSaltReportHeaderConfig(sampleId) {
    return request({
        url: '/soil-test/report/header-config/soil-soluble-salt/' + sampleId,
        method: 'get'
    })
}

/**
 * 保存土中易溶盐分析成果表表头配置
 * @param data 表头配置
 */
export function saveSoilSolubleSaltReportHeaderConfig(data) {
    return request({
        url: '/soil-test/report/header-config/soil-soluble-salt',
        method: 'post',
        data
    })
}

/**
 * 预览岩石单轴抗压成果表
 * @param projectId 项目ID
 */
export function previewRockUniaxialReport(projectId) {
    return request({
        url: '/soil-test/report/preview/rock-uniaxial/' + projectId,
        method: 'post'
    })
}

/**
 * 预览岩石点荷载成果表
 * @param projectId 项目ID
 */
export function previewRockPointLoadReport(projectId) {
    return request({
        url: '/soil-test/report/preview/rock-point-load/' + projectId,
        method: 'post'
    })
}

/**
 * 预览水腐蚀性分析成果表
 * @param sampleId 取样ID
 */
export function previewWaterCorrosionReport(sampleId) {
    return request({
        url: '/soil-test/report/preview/water-corrosion/' + sampleId,
        method: 'post'
    })
}

/**
 * 预览土的易溶盐分析成果表
 * @param sampleId 取样ID
 */
export function previewSoilSolubleSaltReport(sampleId) {
    return request({
        url: '/soil-test/report/preview/soil-soluble-salt/' + sampleId,
        method: 'post'
    })
}
