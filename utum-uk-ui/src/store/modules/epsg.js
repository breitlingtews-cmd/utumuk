

const useEpsgStore = defineStore(
    'epsg',
    {
      state: () => ({
        epsg: null
      }),
      actions: {
          setEpsg(epsg) {
              this.epsg = epsg
          },
          getEpsg() {
              return this.epsg
          }
      },
        persist: {
            enabled: true,
            strategies: [
                {
                    key: 'epsg',
                    storage: localStorage,
                },
            ],
        },
    })
  
  export default useEpsgStore
