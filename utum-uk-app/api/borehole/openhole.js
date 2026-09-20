import request from '@/utils/request'
import upload from "@/utils/upload";
import store from "@/store";

import offline from "@/utils/offline";
// 通用文件上传
export function uploadImage(data) {
	return upload({
		url: '/common/upload/images',
		method: 'post',
		name: data.name,
		filePath: data.filePath,
		headers: {
			'Content-Type': 'multipart/form-data'
		}
	})
}

// 新增钻孔开孔
export function addOpenHole(data) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
		return offline.addOpenHole(data)
	} else {
		const promise = request({
			url: '/borehole/hole',
			method: 'post',
			data: data
		})
		promise.then((res) => {
			if (res.code === 200) {
				//在线模式修改删除增加数据需要同步本地数据库
				console.log('在线模式修改删除增加数据需要同步本地数据库:钻孔开孔')
				offline.addOpenHole(data)
			}
		})
		return promise;
	}
}


// 获取钻孔开孔
export function getOpenHole(boreholeId) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
		let whereObj = {
			boreholeId:boreholeId
		}
		return offline.getOpenHoleObj(whereObj);
	} else {
		return request({
			url: '/borehole/hole/getByBoreholeId',
			method: 'get',
			params: {
				boreholeId: boreholeId
			}
		})
	}
}

// 获取钻孔开孔
export function editOpenHole(data) {
	if (store.state.settings.offline) {
		//自己在offline里面创建方法
		return offline.editOpenHole(data)
	} else {
		const promise = request({
			url: '/borehole/hole/update',
			method: 'post',
			data: data
		})
		promise.then((res) => {
			if (res.code === 200) {
				//在线模式修改删除增加数据需要同步本地数据库
				console.log('在线模式修改删除增加数据需要同步本地数据库:钻孔开孔')
				offline.editOpenHole(data)
			}
		})
		return promise;
	}
}