import { login,cropWeixinLogin, logout, getInfo } from '@/api/manage/login'
import { getToken, setToken, removeToken } from '@/utils/auth'
import defAva from '@/assets/images/profile.jpg'

const useUserStore = defineStore(
  'user',
  {
    state: () => ({
      token: getToken(),
      id: '',
      deptId: '',
      name: '',
      avatar: defAva,
      roles: [],
      permissions: []
    }),
    actions: {
      // 登录
      login(userInfo) {
        const type = userInfo.type
        // const username = type===1 ?'': userInfo.username.trim()
        // const phonenumber = (type===2 || type === 1) ? '': userInfo.phonenumber.trim()
        const password = userInfo.password
        const code = userInfo.code
        const uuid = userInfo.uuid
        const cropWeiXinCode = userInfo.cropWeiXinCode
        const state = userInfo.state
        const userId = userInfo.userId
        if(type !== 4){
          return new Promise((resolve, reject) => {
            login(type, userInfo.phonenumber,userInfo.username, password, code, uuid).then(res => {
              setToken(res.token)
              this.token = res.token
              resolve()
            }).catch(error => {
              reject(error)
            })
          })
        } else {
          return new Promise((resolve, reject) => {
            cropWeixinLogin(type, state,userId).then(res => {
              setToken(res.token)
              this.token = res.token
              resolve()
            }).catch(error => {
              reject(error)
            })
          })
        }

      },
      // 获取用户信息
      getInfo() {
        return new Promise((resolve, reject) => {
          getInfo().then(res => {
            const user = res.user
            // const avatar = (user.avatar == "" || user.avatar == null) ? defAva : import.meta.env.VITE_APP_BASE_API + user.avatar;
            const avatar = (user.avatar == "" || user.avatar == null) ? defAva :  user.avatar;
            //
            if (res.roles && res.roles.length > 0) { // 验证返回的roles是否是一个非空数组
              this.roles = res.roles
              this.permissions = res.permissions
            } else {
              this.roles = ['ROLE_DEFAULT']
            }
            this.id = user.userId
            this.name = user.userName
            this.avatar = avatar
            this.deptId = user.deptId
            resolve(res)
          }).catch(error => {
            reject(error)
          })
        })
      },
      // 退出系统
      logOut() {
        return new Promise((resolve, reject) => {
          logout(this.token).then(() => {
            this.token = ''
            this.roles = []
            this.permissions = []
            removeToken()
            resolve()
          }).catch(error => {
            reject(error)
          })
        })
      }
    }
  })

export default useUserStore
