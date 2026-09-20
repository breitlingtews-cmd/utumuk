import request from '@/utils/request'
import store from "@/store";
import offline from "@/utils/offline";

// 新增钻机班组
export function addDrillingRigGroup(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.addDrillingRigGroupOff(data);
    } else {
        const promise = request({
            url: '/device/drillingRigGroup',
            method: 'post',
            data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:钻机班组')
                offline.addDrillingRigGroupOff(data)
            }
        })
        return promise;
    }

}

// 修改钻机班组
export function editDrillingRigGroup(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.editDrillingRigGroupOff(data);
    } else {
        const promise = request({
            url: '/device/drillingRigGroup/modify',
            method: 'post',
            data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:钻机班组')
                offline.editDrillingRigGroupOff(data)
            }
        })
        return promise;
    }

}

// 查询钻机班组列表
export function getDrillingRigGroupList(params) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getDrillingRigGroupListOff(params);
    } else {
        return request({
            url: '/device/drillingRigGroup/list',
            method: 'get',
            params
        })
    }

}


// 查询钻机班组详情
export function getDrillingRigGroup(id) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getDrillingRigGroupOff(id);
    } else {
        return request({
            url: '/device/drillingRigGroup/' + id,
            method: 'get',
        })
    }

}

// 查询钻机详情
export function getInfo(id) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getRigInfoOff(id);
    } else {
        return request({
            url: '/device/drillingRig/' + id,
            method: 'get',
        })
    }

}

// 删除钻机班组及钻机
export function deleteDrillingRigGroupByIds(ids) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.deleteDrillingRigGroupByIdsOff(ids);
    } else {
        const promise = request({
            url: '/device/drillingRigGroup/del/' + ids,
            method: 'post',
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:钻机班组')
                offline.deleteDrillingRigGroupByIdsOff(ids)
            }
        })
        return promise;
    }

}


// 查询钻机列表模糊查询
export function getDrillingRigListLikeDrillCode(params) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getDrillingRigListLikeDrillCodeOff(params);
    } else {
        return request({
            url: '/device/drillingRig/listAllLikeDrillingRigCode',
            method: 'get',
            params
        })
    }

}


// 新增钻机
export function addRig(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.addRigOff(data);
    } else {
        const promise = request({
            url: '/device/drillingRig',
            method: 'post',
            data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:钻机')
                offline.addRigOff(data)
            }
        })
        return promise;
    }

}

// 编辑钻机
export function editDrillingRig(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.editDrillingRigOff(data);
    } else {
        const promise = request({
            url: '/device/drillingRig/modify',
            method: 'post',
            data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:钻机')
                offline.editDrillingRigOff(data)
            }
        })
        return promise;
    }

}

// 删除钻机
export function deleteDrillingRig(ids) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.deleteDrillingRigOff(ids);
    } else {
        const promise = request({
            url: '/device/drillingRig/del/' + ids,
            method: 'post',
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:钻机')
                offline.deleteDrillingRigOff(ids)
            }
        })
        return promise;
    }
}

// 查询项目列表
export function getProjectList() {
    return request({
        url: '/project/project/list',
        method: 'get',
        params: {
            pageSize: 10000,
            pageNum: 1
        }
    })
}

// 迁移钻机
export function copyDrillingRig(fromProjectId, toProjectId) {
    return request({
        url: '/device/drillingRig/copy',
        method: 'post',
        data: {
            fromProjectId,
            toProjectId
        }
    })
}
