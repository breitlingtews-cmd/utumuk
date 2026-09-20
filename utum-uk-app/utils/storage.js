import constant from './constant'

// 存储变量名
let storageKey = 'storage_data'

// 存储节点变量名
let storageNodeKeys = [constant.avatar, constant.name, constant.roles, constant.permissions,constant.offline,constant.imageAutoUpload,constant.userId,constant.videoAutoUpload,constant.videoTimeLimit,constant.videoCompress,constant.projectId,constant.projectInfo,constant.custombar,constant.lastUpdateTime]

// 存储的数据
// 存储的数据（动态获取，而非模块初始化时固定）
const getStorageData = () => {
  return uni.getStorageSync(storageKey) || {}
}

const storage = {
  set: function(key, value) {
    if (storageNodeKeys.indexOf(key) != -1) {
      let tmp = getStorageData()
      tmp[key] = value
      uni.setStorageSync(storageKey, tmp)
      console.log('持久化key：'+key+',值：'+value+" 成功")
    }
  },
  get: function(key) {
    // 修复布尔值false被当作假值的问题
    // 使用 !== undefined 来判断值是否存在
    const storageData = getStorageData()
    return storageData[key] !== undefined ? storageData[key] : ""
  },
  remove: function(key) {
    let storageData = getStorageData()
    delete storageData[key]
    uni.setStorageSync(storageKey, storageData)
  },
  clean: function() {
    uni.removeStorageSync(storageKey)
  }
}

export default storage
