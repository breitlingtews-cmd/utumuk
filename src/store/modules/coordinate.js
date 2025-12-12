const useCoordinateStore = defineStore(
    'coordinate',
    {
        state: () => ({
            epsg: '',
        }),
        actions: {
            setEpsg(epsg) {
                this.epsg = epsg
            },
            getEpsg() {
                return this.epsg
            },

        }
    })

export default useCoordinateStore
