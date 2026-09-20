import request from '@/utils/request'
import store from "@/store";

import offline from "@/utils/offline";

// 根据钻孔ID获取水位记录
export function getWaterLevelInfo(data) {
	if (store.state.settings.offline) {
		const { boreholeId } = data;
		//自己在offline里面创建方法
		let whereObj = {
			boreholeId:boreholeId
		}
		return offline.getWaterLevelObj(whereObj);
	} else {
		return request({
			url: '/ground-water/find',
			method: 'get',
			data
		})
	}
}

// 添加水位记录
export function addWaterLevel(data) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
		return offline.addWaterLevel(data)
	} else {
		const promise = request({
			url: '/ground-water/add',
			method: 'post',
			data: data
		})
		promise.then((res) => {
			if (res.code === 200) {
				//在线模式修改删除增加数据需要同步本地数据库
				console.log('在线模式修改删除增加数据需要同步本地数据库:水位记录')
				offline.addWaterLevel(data)
			}
		})
		return promise;
	}
}

// 删除水位记录
export function delWaterLevel(data) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
		return offline.deleteWaterLevel(data)
	} else {
		const promise = request({
			url: '/ground-water/delete',
			method: 'post',
			params: data
		})
		promise.then((res) => {
			if (res.code === 200) {
				//在线模式修改删除增加数据需要同步本地数据库
				console.log('在线模式修改删除增加数据需要同步本地数据库:水位记录')
				offline.deleteWaterLevel(data)
			}
		})
		return promise;
	}
}

// 更新水位记录
export function updateWaterLevel(data) {
	if (store.state.settings.offline) {
		return offline.editWaterLevel(data)
		//自己在offline里面创建方法
	} else {
		const promise = request({
			url: '/ground-water/update',
			method: 'post',
			data: data
		})
		promise.then((res) => {
			if (res.code === 200) {
				//在线模式修改删除增加数据需要同步本地数据库
				console.log('在线模式修改删除增加数据需要同步本地数据库:水位记录')
				offline.editWaterLevel(data)
			}
		})
		return promise;
	}
}