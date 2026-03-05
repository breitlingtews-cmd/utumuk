import request from '@/utils/request'

// 登录方法
export function login(type,phonenumber,username, password, code, uuid) {
  const data = {
    type,
    phonenumber,
    username,
    password,
    code,
    uuid
  }
  return request({
    url: '/login',
    headers: {
      isToken: false,
      repeatSubmit: false
    },
    method: 'post',
    data: data
  })
}

export function cropWeixinLogin(type,state,userId){
  const data = {
    type,
    state,
    userId
  }
  return request({
    url: '/login',
    headers: {
      isToken: false,
      repeatSubmit: false
    },
    method: 'post',
    data: data
  })
}

// 注册方法
export function register(data) {
  return request({
    url: '/register',
    headers: {
      isToken: false
    },
    method: 'post',
    data: data
  })
}

// 获取用户详细信息
export function getInfo() {
  return request({
    url: '/getInfo',
    method: 'get'
  })
}

// 退出方法
export function logout() {
  return request({
    url: '/logout',
    method: 'post'
  })
}

// 获取验证码
export function getCodeImg() {
  return request({
    url: '/captchaImage',
    headers: {
      isToken: false
    },
    method: 'get',
    timeout: 20000
  })
}

// 获取手机验证码
export function getSmsVcode(query) {
  return request({
    url: '/getSmsVcode',
    headers: {
      isToken: false
    },
    method: 'get',
    params: query
  })
}

// 获取用户详细信息
export function getAuth2Url() {
  return request({
    url: '/getAuth2Url',
    method: 'get'
  })
}

export function getAuth2BindingUrl() {
  return request({
    url: '/getAuth2BindingUrl',
    method: 'get'
  })
}

// 注册方法
export function getAuth2LoginState(data) {
  return request({
    url: '/getAuth2LoginState',
    headers: {
      isToken: false
    },
    method: 'post',
    data: data
  })
}

// 登录或注册时获取企业用户敏感信息
export function getCropWechatPrivateUserInfo(data) {
  return request({
    url: '/getCropWechatPrivateUserInfo',
    headers: {
      isToken: false
    },
    method: 'post',
    data: data
  })
}

export function authLogin(data) {
  return request({
    url: '/authLogin',
    headers: {
      isToken: false
    },
    method: 'post',
    data: data
  })
}


// 绑定时获取企业用户敏感信息
export function getCropWechatPrivateUserInfoForBinding(data) {
  return request({
    url: '/getCropWechatPrivateUserInfoForBinding',
    headers: {
      isToken: false
    },
    method: 'post',
    data: data
  })
}

// 执行绑定操作
export function cropWechatBinding(data) {
  return request({
    url: '/cropWechatBinding',
    method: 'post',
    data: data
  })
}

//解除微信绑定
export function unbindCropWechat(data) {
  return request({
    url: '/unbindCropWechat',
    method: 'post',
    data: data
  })
}

// 企业微信审批页静默登录（snsapi_base code换token）
export function wxworkApprovalLogin(code) {
  return request({
    url: '/wxwork/approvalLogin',
    headers: {
      isToken: false,
      repeatSubmit: false
    },
    method: 'post',
    data: { code }
  })
}






