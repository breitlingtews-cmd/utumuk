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
