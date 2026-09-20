import request from '@/utils/request'
import upload from "@/utils/upload";
import store from "@/store";

import offline from "@/utils/offline";

// 查询项目列表
export function listProject(query) {
    if(store.state.settings.offline){
        //自己在offline里面创建方法
        return offline.listProject(query);
    } else {
        return request({
            url: '/project/project/list',
            method: 'get',
            params: query
        })
    }

}
//查询所有项目
export function listMyAndCoProject(query) {
    if(store.state.settings.offline){
        //自己在offline里面创建方法
        return offline.listProject(query);
    } else {
        return request({
            url: '/project/project/listMyAndCoProject',
            method: 'get',
            params: query
        })
    }

}


// 查询项目详细
export function getProject(id) {
    if(store.state.settings.offline){
        //自己在offline里面创建方法
        return offline.getProject(id);
    } else {
        return request({
            url: '/project/project/' + id,
            method: 'get'
        })
    }
}

// 新增项目
export function addProject(data) {
    if(store.state.settings.offline){
        //自己在offline里面创建方法
        return offline.addProject(data);
    } else {
        const promise = request({
            url: '/project/project',
            method: 'post',
            data: data
        })
        promise.then((res) => {
            if (res.code === 200) {
                //在线模式修改删除增加数据需要同步本地数据库
                console.log('在线模式修改删除增加数据需要同步本地数据库:项目')
                offline.addProject(data)
            }
        })
        return promise;
    }
}

// 修改项目
export function updateProject(data) {
    return request({
        url: '/project/project/modify',
        method: 'post',
        data: data
    })
}

// 删除项目
export function delProject(id) {
    return request({
        url: '/project/project/del/' + id,
        method: 'post'
    })
}

// 通用文件上传
export function uploadProjectImage(data) {
    return upload({
        url: '/common/upload',
        method: 'post',
        name: data.name,
        filePath: data.filePath,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

//获取外包单位列表
// 查询外包公司信息列表
export function listCompanies(query) {
    return request({
        url: '/system/outcompanies/list',
        method: 'get',
        params: query
    })
}
