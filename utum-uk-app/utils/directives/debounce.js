/**
 * 按钮防抖指令
 * 使用方法：
 * 1. v-debounce 或 v-debounce="1000" - 默认1000ms防抖时间
 * 2. v-debounce="1000" - 自定义1000ms防抖时间
 * 
 * 示例：
 * <button v-debounce @click="handleClick">提交</button>
 * <button v-debounce="1000" @click="handleClick">提交</button>
 */

// 默认防抖时间（毫秒）
const DEFAULT_DELAY = 1000

/**
 * 设置防抖
 */
function setupDebounce(el, binding) {
    // 获取防抖时间
    const delay = typeof binding.value === 'number' ? binding.value : DEFAULT_DELAY

    // 存储原始点击状态
    el._debounceDisabled = false
    el._debounceTimer = null

    // 创建事件处理器
    el._debounceHandler = (event) => {
        if (el._debounceDisabled) {
            event.stopImmediatePropagation()
            console.log('按钮防抖：点击已被拦截')
            return false
        }

        // 禁用按钮
        el._debounceDisabled = true

        // 添加视觉反馈（可选）
        if(el.style){
            el.style.opacity = '0.6'
            el.style.pointerEvents = 'none'
        }

        // 设置定时器恢复
        el._debounceTimer = setTimeout(() => {
            el._debounceDisabled = false
            if(el.style){
                el.style.opacity = ''
                el.style.pointerEvents = ''
            }

        }, delay)
    }

    // 在捕获阶段添加事件监听，确保在其他点击事件之前执行
    el.addEventListener('click', el._debounceHandler, true)
}

/**
 * 清除防抖
 */
function clearDebounce(el) {
    // 检查元素是否存在
    if (!el) return

    if (el._debounceTimer) {
        clearTimeout(el._debounceTimer)
        el._debounceTimer = null
    }
    if (el._debounceHandler) {
        el.removeEventListener('click', el._debounceHandler, true)
        el._debounceHandler = null
    }
    el._debounceDisabled = false

    // 检查 style 是否存在后再操作
    if (el.style) {
        el.style.opacity = ''
        el.style.pointerEvents = ''
    }
}

// 导出指令对象，兼容 Vue2 和 Vue3
export const debounceDirective = {
    // Vue3 生命周期钩子
    mounted(el, binding) {
        setupDebounce(el, binding)
    },
    updated(el, binding) {
        if (binding.value !== binding.oldValue) {
            clearDebounce(el)
            setupDebounce(el, binding)
        }
    },
    beforeUnmount(el) {
        clearDebounce(el)
    },

    // Vue2 生命周期钩子
    bind(el, binding) {
        setupDebounce(el, binding)
    },
    update(el, binding) {
        if (binding.value !== binding.oldValue) {
            clearDebounce(el)
            setupDebounce(el, binding)
        }
    },
    unbind(el) {
        clearDebounce(el)
    }
}

export default debounceDirective
