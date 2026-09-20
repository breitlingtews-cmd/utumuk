
import storage from '@/utils/storage'
import constant from '@/utils/constant'


const sysinfo = {
  state: {
    statusbar: storage.get(constant.statusbar),
    custombar: storage.get(constant.custombar),
    iosandroid: true, //true位为安卓 false位为ios
    sysinfo:{}
  },

  mutations: {
    SET_STATUSBAR: (state, statusbar) => {
      state.statusbar = statusbar
      storage.set(constant.statusbar, statusbar)
    },
    SET_CUSTOMBAR: (state, custombar) => {
      state.custombar = custombar
      storage.set(constant.custombar, custombar)
    },
    SET_SYSINFO: (state, sysinfo) => {
      state.sysinfo = sysinfo
    },
    SET_IOSANDROID: (state, iosandroid) => {
      state.iosandroid = iosandroid
    }
  },
  actions: {

  }
}

export default sysinfo
