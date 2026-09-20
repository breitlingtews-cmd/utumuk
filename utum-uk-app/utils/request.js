import store from '@/store'
import config from '@/config'
import { getToken } from '@/utils/auth'
import errorCode from '@/utils/errorCode'
import { toast, showConfirm, tansParams } from '@/utils/common'

let timeout = 10000
const baseUrl = config.baseUrl

// 存储正在进行的非GET请求，用于防抖
const pendingRequests = new Map()

// 生成请求的唯一标识
const generateRequestKey = (config) => {
  const { url, method, data } = config
  return `${method || 'get'}_${url}_${JSON.stringify(data || {})}`
}

const request = config => {
  console.log(config.url);
  // 是否需要设置 token
  const isToken = (config.headers || {}).isToken === false
  config.header = config.header || {}
  config.header['Projectid'] = store.getters.projectId
  if (getToken() && !isToken) {
    config.header['Authorization'] = 'Bearer ' + getToken()
  }
  // get请求映射params参数
  if (config.params) {
    let url = config.url + '?' + tansParams(config.params)
    url = url.slice(0, -1)
    config.url = url
  }

  const method = (config.method || 'get').toLowerCase()
  const requestKey = generateRequestKey(config)

  // 非GET请求防抖处理
  if (method !== 'get') {
    // 检查是否有相同的请求正在进行
    if (pendingRequests.has(requestKey)) {
      console.log('请求正在进行中，已拦截重复请求:', config.url)
      return Promise.reject({ message: '请求正在进行中，请勿重复提交', isDebounce: true })
    }
    // 标记请求开始
    pendingRequests.set(requestKey, true)
  }

  // 清理请求标记的函数
  const clearPendingRequest = () => {
    if (method !== 'get') {
      pendingRequests.delete(requestKey)
    }
  }

  return new Promise((resolve, reject) => {
    uni.request({
      method: config.method || 'get',
      timeout: config.timeout || timeout,
      url: config.baseUrl || baseUrl + config.url,
      data: config.data,
      header: config.header,
      dataType: 'json'
    }).then(response => {
      /* let [error, res] = response
       if (error) {
         toast('后端接口连接异常')
         reject('后端接口连接异常')
         return
       } */
      console.log(response);
      const res = response
      const code = res.data.code || 200
      const msg = errorCode[code] || res.data.msg || errorCode['default']
      if (code === 401) {
        showConfirm('登录状态已过期，您可以继续留在该页面，或者重新登录?').then(res => {
          if (res.confirm) {
            store.dispatch('LogOut').then(res => {
              uni.reLaunch({ url: '/pages/login' })
            })
          }
        })
        clearPendingRequest()
        reject('无效的会话，或者会话已过期，请重新登录。')
      } else if (code === 500) {
        toast(msg)
        clearPendingRequest()
        reject('500')
      } else if (code !== 200) {
        toast(msg)
        clearPendingRequest()
        reject(code)
      }
      clearPendingRequest()
      resolve(res.data)
    })
      .catch(error => {
        clearPendingRequest()
        // uni.request失败可能只返回errMsg，避免异常处理自身报错导致请求一直不结束。
        let message = String(error?.message || error?.errMsg || error || '后端接口请求失败')
        if (message === 'Network Error') {
          message = '后端接口连接异常'
        } else if (message.includes('timeout')) {
          message = '系统接口请求超时'
        } else if (message.includes('Request failed with status code')) {
          message = '系统接口' + message.substr(message.length - 3) + '异常'
        }
        toast(message)
        reject(error)
      })
  })
}

export default request

