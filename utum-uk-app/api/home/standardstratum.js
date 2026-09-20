import request from '@/utils/request'
import store from "@/store";
import offline from "@/utils/offline";

// 新增标准层
export function addStandardStratum(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.addStandardStratumOff(data);
    } else {
        const promise = request({
            url: '/stratum/standardstratum',
            method: 'post',
            data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:标准层')
                offline.addStandardStratumOff(data)
            }
        })
        return promise;
    }

}


// 修改地层
export function editStandardStratum(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.editStandardStratumOff(data);
    } else {
        const promise = request({
            url: '/stratum/standardstratum/update',
            method: 'post',
            data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:标准层')
                offline.editStandardStratumOff(data)
            }
        })
        return promise;
    }

}


// 查询标准地层列表
/*export function getStandardStratumList(params) {
    return request({
        url: '/stratum/standardstratum/list',
        method: 'get',
        params
    })
}*/

// 查询标准地层列表模糊查询
export function listAllLikeLayerCode(params) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.listAllLikeLayerCodeOff(params);
    } else {
        return request({
            url: '/stratum/standardstratum/listAllLikeLayerCode',
            method: 'get',
            params
        })
    }

}

// 删除地层
export function deleteStandardStratum(ids) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.deleteStandardStratumOff(ids);
    } else {
        const promise = request({
            url: '/stratum/standardstratum/del/' + ids,
            method: 'post',
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:标准层')
                offline.deleteStandardStratumOff(ids)
            }
        })
        return promise;
    }

}

// 获取地层详情
export function getInfo(id) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getStandardStratumInfoOff(id);
    } else {
        return request({
            url: '/stratum/standardstratum/' + id,
            method: 'get',
        })
    }

}


// 上传标准地层的照片
export function uploadStandardStratumImage(formData) {
    return request({
        url: '/common/upload/images',
        method: 'post',
        data: formData
    })
}

