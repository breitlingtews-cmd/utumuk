import request from '@/utils/request'
import store from "@/store";
import offline from "@/utils/offline";

// 查询岩芯照片列表
export function listPhoto(query) {
  if (store.state.settings.offline) {
    //自己在offline里面创建方法
    return offline.listCorePhotoOff(query);
  } else {
    return request({
      url: '/borehole/core-photo/list',
      method: 'get',
      params: query
    })
  }
}

// 查询岩芯照片详细
export function getPhoto(id) {
  if (store.state.settings.offline) {
    //自己在offline里面创建方法
    return offline.getCorePhotoOff(id);
  } else {
    return request({
      url: '/borehole/core-photo/' + id,
      method: 'get'
    })
  }
}

// 新增岩芯照片
export function addPhoto(data) {
  if (store.state.settings.offline) {
    //自己在offline里面创建方法
    return offline.addCorePhotoOff(data);
  } else {
    const promise = request({
      url: '/borehole/core-photo/add',
      method: 'post',
      data: data
    })
    promise.then((res) => {
      if (res.code === 200) {
        //在线模式修改删除增加数据需要同步本地数据库
        console.log('在线模式修改删除增加数据需要同步本地数据库:岩芯照片')
        offline.addCorePhotoOff(data)
      }
    })
    return promise;
  }
}

// 修改岩芯照片
export function updatePhoto(data) {
  if (store.state.settings.offline) {
    //自己在offline里面创建方法
    return offline.updateCorePhotoOff(data);
  } else {
    const promise = request({
      url: '/borehole/core-photo/edit',
      method: 'post',
      data: data
    })
    promise.then((res) => {
      if (res.code === 200) {
        //在线模式修改删除增加数据需要同步本地数据库
        console.log('在线模式修改删除增加数据需要同步本地数据库:岩芯照片')
        offline.updateCorePhotoOff(data)
      }
    })
    return promise;
  }
}

// 删除岩芯照片
export function delPhoto(ids) {
  if (store.state.settings.offline) {
    //自己在offline里面创建方法
    return offline.delCorePhotoOff(ids);
  } else {
    const promise = request({
      url: '/borehole/core-photo/delete',
      method: 'post',
      data: ids
    })
    promise.then((res) => {
      if (res.code === 200) {
        //在线模式修改删除增加数据需要同步本地数据库
        console.log('在线模式修改删除增加数据需要同步本地数据库:岩芯照片')
        offline.delCorePhotoOff(ids)
      }
    })
    return promise;
  }
}
