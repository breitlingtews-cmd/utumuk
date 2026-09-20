import storage from '@/utils/storage'
import constant from '@/utils/constant'
const settings = {
    state: {
        offline: storage.get(constant.offline)? storage.get(constant.offline) : false,
        imageAutoUpload: storage.get(constant.imageAutoUpload) !== "" ? storage.get(constant.imageAutoUpload) : true,
        videoAutoUpload: storage.get(constant.videoAutoUpload) !== "" ? storage.get(constant.videoAutoUpload) : true,
        videoTimeLimit: storage.get(constant.videoTimeLimit) !== "" ? storage.get(constant.videoTimeLimit) : 60,
        videoCompress: storage.get(constant.videoCompress) !== "" ? storage.get(constant.videoCompress) : false,
        lastUpdateTime: storage.get(constant.lastUpdateTime) !== "" ? storage.get(constant.lastUpdateTime) : new Date().getTime(),
    },
    mutations: {
        SET_OFFLINE: (state, offline) => {
            state.offline = offline
            storage.set(constant.offline, offline)
        },
        SET_IMAGE_AUTO_UPLOAD: (state, imageAutoUpload) => {
            state.imageAutoUpload = imageAutoUpload
            storage.set(constant.imageAutoUpload, imageAutoUpload)
        },
        SET_VIDEO_AUTO_UPLOAD: (state, videoAutoUpload) => {
            state.videoAutoUpload = videoAutoUpload
            storage.set(constant.videoAutoUpload, videoAutoUpload)
        },
        SET_VIDEO_TIME_LIMIT: (state, videoTimeLimit) => {
            state.videoTimeLimit = videoTimeLimit
            storage.set(constant.videoTimeLimit, videoTimeLimit)
        },
        SET_VIDEO_COMPRESS: (state, videoCompress) => {
            state.videoCompress = videoCompress
            storage.set(constant.videoCompress, videoCompress)
        },
        SET_LAST_UPDATE_TIME: (state, milliseconds) => {
            state.lastUpdateTime = milliseconds
            storage.set(constant.lastUpdateTime, milliseconds)
        }
    },
    actions: {
        setLastUpdateTime: ({ commit }, milliseconds) => {
            commit('SET_LAST_UPDATE_TIME',milliseconds )
        }
    }
}

export default settings
