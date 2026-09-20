import request from '@/utils/request'


// 获取原位试验列表
export function getInsituTestList(boreholeId) {
    return request({
        url: '/borehole/test/list',
        method: 'get',
        params: {
            boreholeId: boreholeId,
            pageNum: 1,
            pageSize: 10000,
            orderStr: 'top_depth asc'
        }
    })
}


// 新增原位试验
export function addInsituTest(data) {
    return request({
        url: '/borehole/test',
        method: 'post',
        data: data
    })
}
