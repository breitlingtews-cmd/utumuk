import request from '@/utils/request'
import store from "@/store";
import offline from "@/utils/offline";

// 获取回次记录列表
export function getRoundTripList(params) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getRoundTripListOff(params);
    } else {
        return request({
            url: '/borehole/trip/list',
            method: 'get',
            params
        })
    }

}

// 获取最后一条回次记录列表
/*
export function getLastRoundTrip(boreholeId) {
    return request({
        url: '/borehole/trip/getLatestRoundTrip',
        method: 'get',
        params: {
            boreholeId: boreholeId,
        }
    })
}
*/

// 获取回次记录详细信息
export function getInfo(id) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getRoundTripInfoOff(id);
    } else {
        return request({
            url: '/borehole/trip/' + id,
            method: 'get',
        })
    }

}


// 新增回次记录
export function addRoundTrip(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.addRoundTripOff(data);
    } else {
        const promise = request({
            url: '/borehole/trip',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:回次记录')
                offline.addRoundTripOff(data)
            }
        })
        return promise;
    }

}

// 修改回次记录
export function editRoundTrip(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.editRoundTripOff(data);
    } else {
        const promise = request({
            url: '/borehole/trip/update',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:回次记录')
                offline.editRoundTripOff(data)
            }
        })
        return promise;
    }

}

// 删除回次记录
export function deleteRoundTrip(ids) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.deleteRoundTripOff(ids);
    } else {
        const promise = request({
            url: '/borehole/trip/delete',
            method: 'post',
            data: ids
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:回次记录')
                offline.deleteRoundTripOff(ids)
            }
        })
        return promise;
    }

}

// 查询回次记录图片
export function getRoundTripImageList(params) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getRoundTripImageListOff(params);
    } else {
        return request({
            url: '/borehole/trip/image/list',
            method: 'get',
            params
        })
    }

}

export function getInfoImage(id) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getRoundTripInfoImageOff(id);
    } else {
        return request({
            url: '/borehole/trip/image/' + id,
            method: 'get',
        })
    }

}

// 新增回次记录图片
export function addRoundTripImage(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.addRoundTripImageOff(data);
    } else {
        const promise = request({
            url: '/borehole/trip/image',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:回次记录图片')
                offline.addRoundTripImageOff(data)
            }
        })
        return promise;
    }
}

// 修改回次记录图片
export function editRoundTripImage(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.editRoundTripImageOff(data);
    } else {
        const promise = request({
            url: '/borehole/trip/image/update',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:回次记录图片')
                offline.editRoundTripImageOff(data)
            }
        })
        return promise;
    }

}

// 删除回次记录图片
export function deleteRoundTripImage(ids) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.deleteRoundTripImageOff(ids);
    } else {
        const promise = request({
            url: '/borehole/trip/image/delete',
            method: 'post',
            data: ids
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:回次记录图片')
                offline.deleteRoundTripImageOff(ids)
            }
        })
        return promise;
    }

}
