import request from '@/utils/request'


// 获取钻孔设计详情
export function getZkDesign(id) {
    return request({
        url: '/borehole-design/' + id,
        method: 'get',
    })
}

// 获取钻孔设计和geom位置信息

export function getZkDesignWithGeom(belongProjectId) {
    return request({
        url: '/borehole-design/listWithGeom',
        method: 'get',
        params: {
            belongProjectId: belongProjectId
        }
    })
}

// 查询项目的钻孔列表,模糊查询
export function getBoreHoleListQuery(belongProjectId, queryParams) {
    return request({
        url: '/borehole-design/listAllLikeBoreholeCode',
        method: 'get',
        params: {
            ...queryParams,
            belongProjectId,
        }
    })
}

// 查询项目的钻孔列表,需要epsg值
export function getBoreHoleListWithGeom(belongProjectId) {
    return request({
        url: '/borehole-design/listWithGeom',
        method: 'get',
        params: {
            belongProjectId,
        }
    })
}

// 查询项目的钻孔测量列表,需要epsg值
export function getZkMeasureListWithGeom(projectId) {
    return request({
        url: '/borehole/measure/listWithGeom',
        method: 'get',
        params: {
            projectId,
        }
    })
}

export function  getBoreHoleListAndDescriptionByIds(ids){

    return request({
        url: '/borehole-design/boreHoleAndDescriptionByIds',
        method: 'post',
        data:ids
   })

}

