

const useMenuStore = defineStore(
  'menu',
  {
    state: () => ({
      menuListIndex: '',
    }),
    actions: {

      setMenuListIndex(index) {
        this.menuListIndex = index
      },
      getMenuListIndex() {
        return this.menuListIndex
      }
    }
  })

export default useMenuStore
