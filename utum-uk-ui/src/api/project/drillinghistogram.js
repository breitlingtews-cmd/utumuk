import request from '@/utils/request'

// 查询完成的钻孔列表
export function getBoreList(belongProjectId) {
    return request({
        url: '/borehole-design/list',
        method: 'get',
        params: {
            belongProjectId,
            boreStatus: 3,
            pageNum: 1,
            pageSize: 100000
        }
    })
}

// 查询有岩芯照片的钻孔列表
export function listBoreFilterCorePhoto(belongProjectId) {
    return request({
        url: '/borehole-design/listFilterCorePhoto',
        method: 'get',
        params: {
            belongProjectId,
            pageNum: 1,
            pageSize: 100000
        }
    })
}

