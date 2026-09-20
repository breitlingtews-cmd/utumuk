import request from '@/utils/request'
import store from "@/store";

import offline from "@/utils/offline";
// 查询钻孔列表
export function getDesignList(params) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
		console.log("测试离线")
	} else {
		return request({
			url: '/borehole-design/list',
			method: 'get',
			params: params
		})
	}
}

// 根据钻孔编号模糊查询钻孔列表
export function listAllLikeBoreholeCode(params) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        console.log("测试离线模糊查询")
        return offline.listAllLikeBoreholeCodeOff(params);
    } else {
        return request({
            url: '/borehole-design/listAllLikeBoreholeCode',
            method: 'get',
            params: params
        })
    }
}

// 查询钻孔详情
export function getDesign(id) {
    if (store.state.settings.offline) {
        let whereObj = {
            id: id
        }
        console.log("离线查询钻孔详情")
        return offline.getDesignObj(whereObj);
    } else {
        return request({
            url: '/borehole-design/' + id,
            method: 'get',
        })
    }
}


// 添加钻孔设计数据
export function addDesign(data) {
    if (store.state.settings.offline) {
        return offline.addDesign(data)
        //自己在offline里面创建方法
        console.log("测试离线")
    } else {
        const promise = request({
            url: '/borehole-design/add',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:钻孔设计')
                offline.addDesign(data)
            }
        })
        return promise;
    }
}

export function getBoreHoleList(belongProjectId) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        console.log("测试离线")
        // return offline.getDesignObj({belongProjectId:belongProjectId})
    } else {
        return request({
            url: '/borehole-design/list',
            method: 'get',
            params: {
                belongProjectId,
                pageNum: 1,
                pageSize: 100000
            }
        })
    }
}
// 删除钻孔设计数据
export function delDesign(data) {
    if (store.state.settings.offline) {
        const { ids } = data;
        return offline.deleteDesign(ids)
        //自己在offline里面创建方法
    } else {
        const promise = request({
            url: '/borehole-design/delete',
            method: 'post',
            params: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除数据需要同步本地数据库
                const { ids } = data;
                console.log('在线模式修改删除数据需要同步本地数据库:钻孔设计')
                offline.deleteDesign(ids)
            }
        })
        return promise;
    }
}

// 修改钻孔设计数据
export function editDesign(data) {
    if (store.state.settings.offline) {
        return offline.editDesign(data)
        //自己在offline里面创建方法
    } else {
        const promise = request({
            url: '/borehole-design/update',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除数据需要同步本地数据库
                offline.editDesign(data)
            }
        })
        return promise;
    }
}
