export function useFavicon(newIcon){
  const favicon = ref(newIcon)
  function update(icon){
    //匹配头部关于icon的link
    document.head.querySelectorAll('Link[rel*="icon"]')
        .forEach(el => el.href = icon)
  }

  const reset = ()=>favicon.value = '/favicon.ico'
  //当响应式变量favicon发生改变时触发更新
  watch(favicon,(i)=>{
    update(i)
  })
  //将响应式变量暴露给外部，以便修改
  return {favicon,reset}
}

export function useTitle(newTitle){
  const title = ref(newTitle)
  function update(title){
    //匹配头部关于icon的link
    document.title = title
  }

  const resetTitle = ()=>title.value = import.meta.env.VITE_APP_TITLE
  //当响应式变量favicon发生改变时触发更新
  watch(title,(i)=>{
    update(i)
  })
  //将响应式变量暴露给外部，以便修改
  return {title,resetTitle}
}
