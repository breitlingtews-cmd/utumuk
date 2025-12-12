/**
 * v-checkLogin 检测是否登录
 * Copyright (c) 2023 huangboran
 */
import useUserStore from '@/store/modules/user'
import useAppStore from "@/store/modules/app"
import {watch} from "vue";
export default {

    mounted(el, binding) {
        const appStore = useAppStore()
        const userStore = useUserStore()
        const { value } = binding;
        const { modifiers } = binding;
        //登录弹窗点击事件
        const showLoginClick = (event) => {
            if(modifiers.stop){
                event.stopPropagation();
            }
            appStore.setRlDialogVisable(true)
        }
        // 元素传入原始点击事件
        const originalClick = (event) => {
            // 阻止事件传播
            if(modifiers.stop){
                event.stopPropagation();
            }
            value(event);
        }
        // 判断是否登录
        if(!userStore.token){
            el.addEventListener('click', showLoginClick);
        } else {
            el.addEventListener('click', originalClick);
        }
        //指令响应式变化（依赖外部数据时）
        watch(()=>userStore.token,(newValue)=>{
            // 判断是否登录
            if(newValue&&newValue.length>0){
                // 移除原来事件
                el.removeEventListener('click',showLoginClick)
                el.addEventListener('click', originalClick);
            } else {
                // 移除原来事件
                el.removeEventListener('click',originalClick)
                el.addEventListener('click', showLoginClick);
            }
        },{deep:true})

    },
}