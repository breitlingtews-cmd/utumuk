import request from '@/utils/request'
import config from '@/config'
import { getToken } from '@/utils/auth'

/**
 * 导出钻孔柱状图
 * @param {Object} params 导出参数
 * @param {string} params.projectId 项目ID
 * @param {Array} params.boreholeIds 钻孔ID数组
 * @param {string} params.type 模板类型
 * @param {boolean} params.adjustment 是否外业数据
 * @param {boolean} params.isCoordinateReversed 是否坐标反转
 * @returns {Promise}
 */
export function exportBoreholeHistogram(params) {
  return request({
    url: '/transfer/export',
    method: 'post',
    data: params,
    timeout: 180000 // 3分钟超时
  })
}



