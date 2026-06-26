import { getProjectExtInfo } from '@/api/project/projectinfo'

const useProjectStore = defineStore(
  'project',
  {
    state: () => ({
      id: '',
      projectInfo: {},
      singlePointMultiPoint: true,
      isStandardLayerStronglyAssociated: false,
      isIterationRecordingRequired: true,
    }),
    actions: {
        setId(id) {
            this.id = id
        },
        getId() {
            return this.id
        },
        setProjectInfo(projectInfo) {
            this.projectInfo = projectInfo
            let projectConfig = JSON.parse(projectInfo.projectConfig)
            this.singlePointMultiPoint = projectConfig.singlePointMultiPoint
            this.isStandardLayerStronglyAssociated = projectConfig.isStandardLayerStronglyAssociated
            this.isIterationRecordingRequired = projectConfig.isIterationRecordingRequired
        },
        getProjectInfo() {
            return this.projectInfo
        },
        clearProjectInfo() {
            this.projectInfo = {}
            this.id = null

        },
        /**
         * 异步获取最新项目扩展信息并更新 store
         * @param {string} projectId 项目ID
         */
        async fetchAndUpdateProjectInfo(projectId) {
            try {
                const res = await getProjectExtInfo(projectId)
                if (res.code === 200 && res.data) {
                    this.setProjectInfo(res.data)
                }
            } catch (error) {
                console.error('获取项目配置信息失败:', error)
            }
        }

    },
      // persist: true
      persist: {
        enabled: true,
        strategies: [
          {
            key: 'project',
            storage: localStorage,
          },
        ],
      },
  })

export default useProjectStore
