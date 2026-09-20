import request from '@/utils/request'
import store from "@/store";
import offline from "@/utils/offline";

// 获取原位试验列表
export function getInsituTestList(params) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getInsituTestListOff(params);
    } else {
        return request({
            url: '/borehole/test/list',
            method: 'get',
            params
        })
    }

}


// 新增原位试验
export function addInsituTest(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.addInsituTestOff(data);
    } else {
        const promise = request({
            url: '/borehole/test',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:原位试验')
                offline.addInsituTestOff(data)
            }
        })
        return promise;
    }

}

// 获取原位试验详细信息
export function getInfo(id) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.getInsituInfoOff(id);
    } else {
        return request({
            url: '/borehole/test/' + id,
            method: 'get',
        })
    }

}

// 修改原位试验
export function editInsituTest(data) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.editInsituTestOff(data);
    } else {
        const promise = request({
            url: '/borehole/test/update',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:原位试验')
                offline.editInsituTestOff(data)
            }
        })
        return promise;
    }

}

// 删除原位试验
export function deleteInsituTest(ids) {
    if (store.state.settings.offline) {
        //自己在offline里面创建方法
        return offline.deleteInsituTestOff(ids);
    } else {
        const promise = request({
            url: '/borehole/test/delete',
            method: 'post',
            data: ids
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:原位试验')
                offline.deleteInsituTestOff(ids)
            }
        })
        return promise;
    }

}
