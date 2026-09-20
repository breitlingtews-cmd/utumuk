import storage from '@/utils/storage'
import constant from '@/utils/constant'
import {listProject,listMyAndCoProject,getProject} from "@/api/home/project";
import store from "../index";

import {useRvo} from "@/public/hook/useRvo";

import offline from "@/utils/offline";

const project = {
    state: {
        projectId: storage.get(constant.projectId),
        projectInfo: storage.get(constant.projectInfo),
        singlePointMultiPoint: true,
        isStandardLayerStronglyAssociated: false,
        isIterationRecordingRequired: true,
    },
    mutations: {
        SET_PROJECT_INFO: (state, projectInfo) => {
            state.projectInfo = projectInfo
            storage.set(constant.projectInfo, projectInfo)
        },
        SET_PROJECT_ID: (state, projectId) => {
            state.projectId = projectId
            storage.set(constant.projectId, projectId)
        },
        SET_SINGLE_POINT_MULTI_POINT: (state, singlePointMultiPoint) => {
            state.singlePointMultiPoint = singlePointMultiPoint
        },
        SET_IS_STANDARD_LAYER_STRONGLY_ASSOCIATED: (state, isStandardLayerStronglyAssociated) => {
            state.isStandardLayerStronglyAssociated = isStandardLayerStronglyAssociated
        },
        SET_IS_ITERATION_RECORDING_REQUIRED: (state, isIterationRecordingRequired) => {
            state.isIterationRecordingRequired = isIterationRecordingRequired
        }
    },
    actions: {
        // 选择项目
        SwitchProject({ commit }, projectInfo) {

            const projectId = projectInfo.id
            return new Promise((resolve, reject) => {
                    try {
                        commit('SET_PROJECT_ID',projectId )
                        commit('SET_PROJECT_INFO',projectInfo )
                        if(projectInfo.projectConfig){
                            console.log('项目配置',projectInfo.projectConfig)
                            let config = JSON.parse(projectInfo.projectConfig)
                            commit('SET_SINGLE_POINT_MULTI_POINT',config.singlePointMultiPoint)
                            commit('SET_IS_STANDARD_LAYER_STRONGLY_ASSOCIATED',config.isStandardLayerStronglyAssociated)
                            commit('SET_IS_ITERATION_RECORDING_REQUIRED',config.isIterationRecordingRequired)
                        }

                        resolve({success:true})
                    } catch (error){
                        reject(error)
                    }
            })
        },
        // 获取项目信息，设置默认项目
        getProject({ commit , state}) {
            const projectId = state.projectId
            if(projectId){
                console.log('store存在已选择项目:',projectId)
                return new Promise((resolve, reject) => {
                    console.log('store存在已选择项目 离线模式：',store.state.settings.offline)
                    getProject(projectId).then(res => {
                        console.log('查询项目返回',res);
                        commit('SET_PROJECT_ID',projectId)
                        commit('SET_PROJECT_INFO',res.data)
                        if(res.data.projectConfig){
                            console.log('项目配置',res.data.projectConfig)
                            let config = JSON.parse(res.data.projectConfig)
                            commit('SET_SINGLE_POINT_MULTI_POINT',config.singlePointMultiPoint)
                            commit('SET_IS_STANDARD_LAYER_STRONGLY_ASSOCIATED',config.isStandardLayerStronglyAssociated)
                            commit('SET_IS_ITERATION_RECORDING_REQUIRED',config.isIterationRecordingRequired)
                        }

                        resolve()
                    }).catch(error => {
                        commit('SET_PROJECT_ID',null)
                        commit('SET_PROJECT_INFO',null)
                        reject(error)
                    })
                })
            } else {
                console.log('store不存在已选择项目,查询默认第一个')
                return new Promise((resolve, reject) => {
                    console.log('store不存在已选择项目,查询默认第一个 离线模式：',store.state.settings.offline)
                    // 判断是否为管理员
                    const roles = store.getters.roles || []
                    const isAdmin = roles.includes('admin')
                    
                    // 如果是管理员，添加 coProjectQuery 参数
                    const queryParams = isAdmin 
                        ? { ...useRvo().projectListQuery, coProjectQuery: true }
                        : useRvo().projectListQuery
                    
                    listProject(queryParams).then((res)=>{
                        console.log('项目列表返回',res)
                        if(res&&res.code == 200){
                             if(res.rows&&res.rows.length>0){
                                 commit('SET_PROJECT_ID',res.rows[0].id)
                                 commit('SET_PROJECT_INFO',res.rows[0])
                                 if(res.rows[0].projectConfig){
                                     console.log('项目配置',res.rows[0].projectConfig)
                                     let config = JSON.parse(res.rows[0].projectConfig)
                                     commit('SET_SINGLE_POINT_MULTI_POINT',config.singlePointMultiPoint)
                                     commit('SET_IS_STANDARD_LAYER_STRONGLY_ASSOCIATED',config.isStandardLayerStronglyAssociated)
                                     commit('SET_IS_ITERATION_RECORDING_REQUIRED',config.isIterationRecordingRequired)
                                 }
                             } else {
                                 commit('SET_PROJECT_ID',null)
                                 commit('SET_PROJECT_INFO',null)
                             }
                        }
						resolve()
                    }).catch(error => {
                        commit('SET_PROJECT_ID',null)
                        commit('SET_PROJECT_INFO',null)
                        reject(error)
                    })
                })
            }
        },
        // 清除项目信息
        async clearProject({commit}) {
            //删除所有项目db文件
            await offline.deleteAllProjectDb()
            commit('SET_PROJECT_ID', null)
            commit('SET_PROJECT_INFO', null)

        },

    }
}

export default project
