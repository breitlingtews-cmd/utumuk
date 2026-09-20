import request from '@/utils/request'
import upload from "@/utils/upload";
import store from "@/store";
import offline from "@/utils/offline";

// 获取地层描述列表
export function getStratumDescriptionList(params) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getStratumDescriptionListOff(params);
    } else {
        return request({
            url: '/borehole/description/list',
            method: 'get',
            params
        })
    }

}

// 获取最后一层地层描述的底层深度
export function getLatestBottomDepth(boreholeId) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getLatestBottomDepthOff(boreholeId);
    } else {
        return request({
            url: '/borehole/description/getLatestBottomDepth',
            method: 'get',
            params: {
                boreholeId: boreholeId,
            }
        })
    }

}


// 获取地层描述详细信息
export function getInfo(id) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getStratumDescriptionInfoOff(id);
    } else {
        return request({
            url: '/borehole/description/' + id,
            method: 'get',
        })
    }

}


// 新增地层描述
export function addStratumDescription(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.addStratumDescriptionOff(data);
    } else {
        const promise = request({
            url: '/borehole/description',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:地层描述')
                offline.addStratumDescriptionOff(data)
            }
        })
        return promise;
    }

}


// 插入地层描述
/*export function insertStratumDescription(data) {
    return request({
        url: '/borehole/description/insert',
        method: 'post',
        data: data
    })
}*/

// 获取项目的标准层
/*export function queryStandardStratumList(belongProjectId) {
    return request({
        url: '/stratum/standardstratum/list',
        method: 'get',
        params: {
            belongProjectId,
            pageSize: 10000,
            pageNum:1
        }
    })
}*/

// 修改地层描述
export function editStratumDescription(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.editStratumDescriptionOff(data);
    } else {
        const promise = request({
            url: '/borehole/description/update',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:地层描述')
                offline.editStratumDescriptionOff(data)
            }
        })
        return promise;
    }

}


// 删除地层描述
export function deleteStratumDescription(ids) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.deleteStratumDescriptionOff(ids);
    } else {
        const promise = request({
            url: '/borehole/description/delete',
            method: 'post',
            data: ids
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:地层描述')
                offline.deleteStratumDescriptionOff(ids)
            }
        })
        return promise;
    }

}

// 拆分地层描述
export function spiltStratumDescription(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        // return offline.deleteStratumDescriptionOff(data);
    } else {
        return request({
            url: '/borehole/description/spilt',
            method: 'post',
            data: data
        })
    }

}

// 通用文件上传
export function uploadStratumDescriptionImage(data) {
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

