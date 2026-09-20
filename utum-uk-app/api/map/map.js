import request from '@/utils/request'


// 查询项目的钻孔列表,返回epsg坐标
export function getBoreHoleListWithGeom(params) {
    return request({
        url: '/borehole-design/listWithGeom4326',
        method: 'get',
        params
    })
}
