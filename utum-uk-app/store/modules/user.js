import config from '@/config'
import storage from '@/utils/storage'
import constant from '@/utils/constant'
import { login, logout, getInfo,cropWeChatLogin } from '@/api/login_bak'
import { getToken, setToken, removeToken } from '@/utils/auth'

const baseUrl = config.baseUrl
const fileUrl = config.fileUrl

const user = {
  state: {
    userId: storage.get(constant.userId),
    token: getToken(),
    name: storage.get(constant.name),
    avatar: storage.get(constant.avatar),
    roles: storage.get(constant.roles),
    permissions: storage.get(constant.permissions),
    isStrongPwd: storage.get(constant.isStrongPwd) || true
  },

  mutations: {
    SET_TOKEN: (state, token) => {
      state.token = token
    },
    SET_NAME: (state, name) => {
      state.name = name
      storage.set(constant.name, name)
    },
    SET_AVATAR: (state, avatar) => {
      state.avatar = avatar
      storage.set(constant.avatar, avatar)
    },
    SET_ROLES: (state, roles) => {
      state.roles = roles
      storage.set(constant.roles, roles)
    },
    SET_PERMISSIONS: (state, permissions) => {
      state.permissions = permissions
      storage.set(constant.permissions, permissions)
    },
    SET_USERID: (state, userId) => {
      state.userId = userId
      storage.set(constant.userId, userId)
    },
    SET_STRONG_PWD: (state, isStrongPwd) => {
      state.isStrongPwd = isStrongPwd
      storage.set(constant.isStrongPwd, isStrongPwd)
    }
  },

  actions: {
    // 登录
    Login({ commit }, userInfo) {
		
		
      const username = userInfo.username
      const password = userInfo.password
      const type = userInfo.type
      const code = userInfo.code
      const uuid = userInfo.uuid
      const userId = userInfo.userId
      const state = userInfo.state
      return new Promise((resolve, reject) => {
        //授权扫码登录
        if(type === 4){
          cropWeChatLogin(type,userId, state).then(res => {
            console.log(res);
            setToken(res.token)
            commit('SET_TOKEN',res.token )
            resolve()
          }).catch(error => {
            reject(error)
          })
        } else{
          // 其它方式登录
          login(type,username, password, code, uuid).then(res => {
            console.log(res);
            setToken(res.token)
            commit('SET_TOKEN',res.token )
            resolve()
          }).catch(error => {
            reject(error)
          })
        }

      })
    },

    // 获取用户信息
    GetInfo({ commit, state }) {
      return new Promise((resolve, reject) => {
        getInfo().then(res => {
			console.log(res);
          const user = res.user
		  //const avatar = (user == null || user.avatar == "" || user.avatar == null) ? "@/static/images/profile.jpg" : baseUrl + user.avatar
		  /* cloud */
		  const avatar = (user == null || user.avatar == "" || user.avatar == null) ? "/static/images/profile.jpg" : user.avatar.includes("http") ? user.avatar : fileUrl+user.avatar
		  const username = (user == null || user.userName == "" || user.userName == null) ? "" : user.userName
          commit('SET_USERID', user.userId)
          if (res.roles && res.roles.length > 0) {
            commit('SET_ROLES', res.roles)
            commit('SET_PERMISSIONS', res.permissions)
          } else {
            commit('SET_ROLES', ['ROLE_DEFAULT'])
          }
          commit('SET_NAME', username)
          commit('SET_AVATAR', avatar)
          resolve(res)
        }).catch(error => {
          reject(error)
        })
      })
    },

    // 退出系统
    LogOut({ commit, state }) {
      return new Promise((resolve, reject) => {
        logout(state.token).then(() => {
          commit('SET_TOKEN', '')
          commit('SET_ROLES', [])
          commit('SET_PERMISSIONS', [])
          removeToken()
          storage.clean()
          resolve()
        }).catch(error => {
          reject(error)
        })
      })
    },
    LogOutOffLine({ commit, state }) {
      return new Promise((resolve, reject) => {
          commit('SET_TOKEN', '')
          commit('SET_ROLES', [])
          commit('SET_PERMISSIONS', [])
          removeToken()
          storage.clean()
          resolve()
      })
    }
  }
}

export default user
