import NetWorkHandle from '@/public/common/network.js'

import synchronization from '@/utils/synchronization'
import store from "../index";

// 防抖定时器，防止网络抖动时频繁切换离线状态
let onlineSyncDebounceTimer = null;
const ONLINE_SYNC_DEBOUNCE_MS = 3000; // 网络恢复后等待3秒再执行同步

const network = {
  state: {
    /**
     * 网络状态
     */
    status: '',
    /**
     * 网络类型
     */
    type: '',
    timer: null, // 定时器句柄
    run: false, // 定时器句柄
    // 网络状态处理实例
    netWorkHandle: null,
  },
  mutations: {
    SET_NETWORK_INFO: (state, status) => {
      // console.log('网络状态更新',status);
      state.status = status
    },
    SET_TIMER: (state, timer) => {
      state.timer = timer;
    },
    CLEAR_TIMER: (state) => {
      if (state.timer) {
        clearInterval(state.timer);
        state.timer = null;
        state.run = false;
      }
    },
  },
  actions: {
    async startNetWorkUpdates({ commit, state, dispatch }) {
      // commit('CLEAR_TIMER');
      state.netWorkHandle = new NetWorkHandle();
      // const timer = setInterval(async () => {
      //  await state.netWorkHandle.getNetWorkStatus(this)
      // }, 1200); // 每秒获取一次
      // commit('SET_TIMER', timer);
     state.run = true
     while (state.run) {
          await state.netWorkHandle.getNetWorkStatus(this);
          await new Promise(resolve => setTimeout(resolve, 500)); // 每500ms更新一次网络状态
     }


    },
    stopNetWorkUpdates({ commit, state }) {
      state.run = false
      // commit('CLEAR_TIMER');
    },
    async onlineSync({commit, state}) {
      console.log('--------有网执行同步操作-------')
      // 取消之前的防抖定时器（如果网络在抖动中）
      if (onlineSyncDebounceTimer) {
        clearTimeout(onlineSyncDebounceTimer);
        onlineSyncDebounceTimer = null;
      }
      // 防抖：等待网络稳定后再执行同步，避免网络抖动导致重复上传
      onlineSyncDebounceTimer = setTimeout(async () => {
        onlineSyncDebounceTimer = null;
        console.log('--------网络稳定，开始执行同步操作-------')
        // 使用 mutation 确保状态持久化
        store.commit('SET_OFFLINE', false)
        store.commit('SET_IMAGE_AUTO_UPLOAD', true)
        store.commit('SET_VIDEO_AUTO_UPLOAD', true)
        await synchronization.autoSync()
      }, ONLINE_SYNC_DEBOUNCE_MS);
    },
    async offline({commit, state}) {
      console.log('--------无网-------')
      // 如果有正在等待的在线同步，取消它
      if (onlineSyncDebounceTimer) {
        clearTimeout(onlineSyncDebounceTimer);
        onlineSyncDebounceTimer = null;
      }
      // 使用 mutation 确保状态持久化
      store.commit('SET_OFFLINE', true)
      store.commit('SET_IMAGE_AUTO_UPLOAD', false)
      store.commit('SET_VIDEO_AUTO_UPLOAD', false)
    },
  }
}

export default network;
