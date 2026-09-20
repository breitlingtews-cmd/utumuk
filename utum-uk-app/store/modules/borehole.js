import storage from '@/utils/storage'
import constant from '@/utils/constant'

const borehole = {
    state: {
        latestDesignList: storage.get(constant.latestDesignList),
    },
    mutations: {
        SET_Latest_Design_List: (state, latestDesignList) => {
            state.latestDesignList = latestDesignList
            storage.set(constant.latestDesignList, latestDesignList)
        },
    },
    actions: {
        // 设置最近使用的钻孔
        setLatestDesignList({commit}, latestDesignList) {
            return new Promise((resolve, reject) => {
                try {
                    commit('SET_Latest_Design_List', latestDesignList)
                    resolve({success: true})
                } catch (error) {
                    reject(error)
                }
            })
        }
    }
}

export default borehole
