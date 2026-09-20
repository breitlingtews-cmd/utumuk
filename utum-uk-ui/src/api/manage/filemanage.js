import request from '@/utils/request'

export function loadFolderTree(data) {
    return request({
      url: '/loadFolder',
      method: 'post',
      params: data
    })
}

export function uploadFileByPath(data, onUploadProgress) {
  return request({
    url: '/uploadFileByPath',
    method: 'post',
    data: data,
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: onUploadProgress
  })
}

export function addFolderPath(data) {
  return request({
    url: '/addFolder',
    method: 'post',
    params: data,
  })
}

export function deleteFileByTableselection(data) {
  return request({
    url: '/deleteFileByTableselection',
    method: 'post',
    data: data,
  })
}

export function copyFileByPath(data) {
  return request({
    url: '/copyFile',
    method: 'post',
    data: data,
  })
}

export function moveFileByPath(data) {
  return request({
    url: '/moveFile',
    method: 'post',
    data: data,
  })
}

export function fileRenameByPath(data) {
  return request({
    url: '/fileRename',
    method: 'post',
    data: data,
  })
}

export function downLoadFileByPath(data) {
  return request({
    url: '/downloadFileByPath',
    method: 'post',
    responseType: 'blob',
    params: data,
  })
}

