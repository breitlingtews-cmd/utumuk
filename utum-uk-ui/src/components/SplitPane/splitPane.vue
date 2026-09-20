<template>
    <div ref="splitPane" class="split-pane" :class="direction" :style="{ flexDirection: direction }">
        <div class="pane pane-one" :style="lengthType + ':' + paneLengthValue">
            <slot name="one"></slot>
        </div>

        <div class="pane-trigger"
            :style="{ [lengthType]: triggerLengthValue, cursor: direction === 'row' ? 'col-resize' : 'row-resize' }"
            @mousedown="handleMouseDown">
            <div class="icon-wrapper">
                <el-icon><Operation /></el-icon>
            </div>
        </div>

        <div class="pane pane-two">
            <slot name="two"></slot>
        </div>
    </div>
</template>
  
<script>
export default {
    props: {
        direction: {
            type: String,
            default: 'row'
        },
        min: {
            type: Number,
            default: 10
        },
        max: {
            type: Number,
            default: 90
        },
        paneLengthPercent: {
            type: Number,
            default: 50
        },
        triggerLength: {
            type: Number,
            default: 20
        }
    },
    data() {
        return {
            triggerLeftOffset: 0
        }
    },
    computed: {
        lengthType() {
            return this.direction === 'row' ? 'width' : 'height'
        },
        paneLengthValue() {
            return `calc(${this.paneLengthPercent}% - ${this.triggerLength / 2}px)`
        },
        triggerLengthValue() {
            return 5 + 'px'
        }
    },
    methods: {
        handleMouseDown(e) {
            document.addEventListener('mousemove', this.handleMouseMove);
            document.addEventListener('mouseup', this.handleMouseUp);
            const rect = e.target.getBoundingClientRect();
            this.triggerLeftOffset = this.direction === 'row' ? e.clientX - rect.left : e.clientY - rect.top;
        },
        handleMouseMove(e) {
            const clientRect = this.$refs.splitPane.getBoundingClientRect();
            let paneLengthPercent = this.direction === 'row'
                ? (e.clientX - clientRect.left - this.triggerLeftOffset + (this.triggerLength / 2)) / clientRect.width * 100
                : (e.clientY - clientRect.top - this.triggerLeftOffset + (this.triggerLength / 2)) / clientRect.height * 100;

            paneLengthPercent = Math.max(this.min, Math.min(this.max, paneLengthPercent));
            this.$emit('update:paneLengthPercent', paneLengthPercent);
        },
        handleMouseUp() {
            document.removeEventListener('mousemove', this.handleMouseMove);
            document.removeEventListener('mouseup', this.handleMouseUp);
        }
    }
}
</script>
  
<style scoped>
.split-pane {

    height: 100%;
    display: flex;

    &.row {
        .pane {
            height: 100%;
        }

        .pane-trigger {
            width: var(--trigger-width, 10px);
            height: 100%;
            cursor: col-resize;
            background: #ebeef5;
            /* Element UI typical background color */
            display: flex;
            align-items: center;
            justify-content: center;
            border-right: 1px solid #dcdfe6;
            /* Element UI border style */
            border-left: 1px solid #dcdfe6;
        }
    }

    .icon-wrapper {
        width: 100%; /* Ensure the icon wrapper takes full width */
        height: 100%; /* Ensure the icon wrapper takes full height */
        overflow: hidden; /* Hide overflow content */
        display: flex;
        align-items: center;
        justify-content: center;
    }
    
    &.column {
        .pane {
            width: 100%;
        }

        .pane-trigger {
            height: var(--trigger-height, 20px);
            width: 100%;
            cursor: row-resize;
            background: #ebeef5;
            display: flex;
            align-items: center;
            justify-content: center;
            border-top: 1px solid #dcdfe6;
            border-bottom: 1px solid #dcdfe6;
        }
    }

    .pane-one {}

    .pane-trigger {
        user-select: none;
        background: palegoldenrod;
    }

    .pane-two {
        flex: 1;
        min-width: 40vw;
    }
}</style>
  