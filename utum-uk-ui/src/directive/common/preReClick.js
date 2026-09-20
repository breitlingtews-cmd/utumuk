/**
 * v-preReclick 按钮防抖
 * Copyright (c) 2023 huangboran
 */
export default {
    mounted(el, binding) {
        el.addEventListener('click', () => {
            if (!el.disabled) {
                el.disabled = true;
                setTimeout(() => {
                    el.disabled = false;
                }, binding.value || 2000)
            }
        })
    }

}