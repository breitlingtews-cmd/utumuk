import request from '@/utils/request'
import store from "@/store";

import offline from "@/utils/offline";
// 查询钻孔测量列表
export function getZkMeasureList(params) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
	} else {
		return request({
			url: '/borehole/measure/searchByBoreholeCode',
			method: 'get',
			params: params
		})
	}
}

// 获取钻孔测量详情
export function getZkMeasure(id) {
	if (store.state.settings.offline) {
		let whereObj = {
			boreholeId:id
		}
		return offline.getMeasureObj(whereObj);
		//自己在offline里面创建方法
	} else {
		return request({
			url: '/borehole/measure/getByBoreholeId',
			params: {
				boreholeId: id
			},
			method: 'get',
		})
	}
}

// 新增钻孔测量
export function addZkMeasure(data) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
		return offline.addMeasure(data)
	} else {
		const promise = request({
			url: '/borehole/measure',
			method: 'post',
			data
		})
		promise.then((res) => {
			if (res.code === 200) {
				//在线模式修改删除增加数据需要同步本地数据库
				console.log('在线模式修改删除增加数据需要同步本地数据库:钻孔测量')
				offline.addMeasure(data)
			}
		})
		return promise;
	}
}


// 修改钻孔测量
export function editZkMeasure(data) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
		return offline.editMeasure(data)
	} else {
		const promise = request({
			url: '/borehole/measure/update',
			method: 'post',
			data
		})
		promise.then((res) => {
			if (res.code === 200) {
				//在线模式修改删除增加数据需要同步本地数据库
				console.log('在线模式修改删除增加数据需要同步本地数据库:钻孔测量')
				offline.editMeasure(data)
			}
		})
		return promise;
	}
}