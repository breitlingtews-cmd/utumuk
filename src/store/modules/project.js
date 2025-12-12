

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
