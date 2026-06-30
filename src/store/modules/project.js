import { getProjectExtInfo } from '@/api/project/projectinfo'

const defaultProjectConfig = {
    singlePointMultiPoint: true,
    isStandardLayerStronglyAssociated: false,
    isIterationRecordingRequired: true,
}

function parseProjectConfig(projectConfig) {
    if (!projectConfig) {
        return { ...defaultProjectConfig }
    }
    if (typeof projectConfig === 'object') {
        return { ...defaultProjectConfig, ...projectConfig }
    }
    if (typeof projectConfig === 'string') {
        try {
            return { ...defaultProjectConfig, ...JSON.parse(projectConfig) }
        } catch (error) {
            console.error('项目配置解析失败:', error, projectConfig)
            return { ...defaultProjectConfig }
        }
    }
    return { ...defaultProjectConfig }
}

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
            const projectConfig = parseProjectConfig(projectInfo?.projectConfig)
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
