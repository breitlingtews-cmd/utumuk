import request from '@/utils/request'
import store from "@/store";
import offline from "@/utils/offline";

// 获取取样列表
export function getSamplingList(params) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getSamplingListOff(params);
    } else {
        return request({
            url: '/borehole/sampling/list',
            method: 'get',
            params
        })
    }

}


// 新增取样
export function addSampling(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.addSamplingOff(data);
    } else {
        const promise = request({
            url: '/borehole/sampling',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:取样')
                offline.addSamplingOff(data)
            }
        })
        return promise;
    }

}

// 匹配地层
export function matchStratum(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.matchStratumOff(data);
    } else {
        return request({
            url: '/borehole/sampling/matchStratum',
            method: 'post',
            data: data
        })
    }

}

// 获取取样详细信息
export function getInfo(id) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getSamplingInfoOff(id);
    } else {
        return request({
            url: '/borehole/sampling/' + id,
            method: 'get',
        })
    }

}

// 修改取样
export function editSampling(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.editSamplingOff(data);
    } else {
        const promise = request({
            url: '/borehole/sampling/update',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:取样')
                offline.editSamplingOff(data)
            }
        })
        return promise;
    }

}

// 删除取样
export function deleteSampling(ids) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.deleteSamplingOff(ids);
    } else {
        const promise = request({
            url: '/borehole/sampling/delete',
            method: 'post',
            data: ids
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:取样')
                offline.deleteSamplingOff(ids)
            }
        })
        return promise;
    }

}


// 获取取样详细信息
export function getInfoByRqCode(belongProjectId,sampleRqCode) {
    return request({
        url: '/borehole/sampling/getByCode',
        method: 'get',
        params: {
            code: sampleRqCode,
            belongProjectId: belongProjectId
        }
    })

}

// 获取自动生成的取样编号
export function getNextSamplingCode(params) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getNextSamplingCodeOff(params);
    } else {
        return request({
            url: '/borehole/sampling/nextSamplingCode',
            method: 'get',
            params
        })
    }

}
