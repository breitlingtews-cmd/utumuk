<template>
  <router-view />
</template>

<script setup>
import useSettingsStore from '@/store/modules/settings'
import { handleThemeStyle } from '@/utils/theme'
import {listConfig } from "@/api/manage/system/config";
import { useFavicon,useTitle } from '@/utils/favicon'

const {favicon,reset} = useFavicon();
const {title,resetTitle} = useTitle();
onMounted(() => {
  nextTick(() => {
    // 初始化主题样式
    handleThemeStyle(useSettingsStore().theme)
    getFavicon()
    getTitle()
  })
})


function getFavicon(){
  listConfig({configKey:'system.favicon'}).then(res => {
    if(res.code == 200 && res.rows && res.rows.length > 0){
      console.log('faviconl返回',res.rows[0])
      favicon.value = res.rows[0].configResource
    } else {
      reset()
    }
  })
}

function getTitle(){
  listConfig({configKey:'system.name'}).then(res => {
    if(res.code == 200 && res.rows && res.rows.length > 0){
      console.log('系统名称返回',res.rows[0])
      title.value = res.rows[0].configValue
    } else {
      resetTitle()
    }
  })
}
</script>
