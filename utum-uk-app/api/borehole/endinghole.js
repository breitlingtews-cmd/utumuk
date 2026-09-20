import request from '@/utils/request'
import upload from "@/utils/upload";
import store from "@/store";

import offline from "@/utils/offline";
// 根据钻孔ID获取终孔记录
export function getEndingInfo(data) {
	if (store.state.settings.offline) {
		const { boreholeId } = data;
		//自己在offline里面创建方法
		let whereObj = {
			boreholeId:boreholeId
		}
		return offline.getZkEndingObj(whereObj);
	} else {
		return request({
			url: '/ending-info/find',
			method: 'get',
			data
		})
	}
}

// 根据钻孔ID添加终孔记录
export function addEndingInfo(data) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
		return offline.addZkEnding(data)
	} else {
		const promise = request({
			url: '/ending-info/add',
			method: 'post',
			data: data
		})
		promise.then((res) => {
			if (res.code === 200) {
				//在线模式修改删除增加数据需要同步本地数据库
				console.log('在线模式修改删除增加数据需要同步本地数据库:终孔记录')
				offline.addZkEnding(data)
			}
		})
		return promise;
	}
}

export function editEndingInfo(data) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
		return offline.editZkEnding(data)
	} else {
		const promise = request({
			url: '/ending-info/update',
			method: 'post',
			data: data
		})
		promise.then((res) => {
			if (res.code === 200) {
				//在线模式修改删除增加数据需要同步本地数据库
				console.log('在线模式修改删除增加数据需要同步本地数据库:终孔记录')
				offline.editZkEnding(data)
			}
		})
		return promise;
	}
}