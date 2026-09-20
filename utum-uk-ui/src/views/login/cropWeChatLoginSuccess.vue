<template>
  <div class="app-container">
    <div class="xtx-pay-page">
      <div class="container">
        <!-- 支付结果 -->
        <div class="pay-result">
          <span class="iconfont icon-queren2 green"></span>
          <span class="iconfont icon-shanchu red"></span>
          <p class="tit">登录成功</p>
        </div>
      </div>
    </div>

  </div>

</template>

<script setup>
import {useRoute, useRouter} from "vue-router"
import useUserStore from "@/store/modules/user"
import useAppStore from '@/store/modules/app'
import {nextTick, onMounted, ref, watch} from "vue"

const route = useRoute()
const router = useRouter()


</script>

<style scoped lang="scss">
.pay-result {
  padding: 100px 0;
  background: #fff;
  text-align: center;
  margin-top: 20px;

  >.iconfont {
    font-size: 100px;
  }

  .green {
    color: #1dc779;
  }

  .red {
    color: var(--el-color-primary);
  }

  .tit {
    font-size: 24px;
    color: var(--el-color-primary);
  }

  .tip {
    color: #999;
  }

  p {
    line-height: 40px;
    font-size: 16px;
  }

  .btn {
    margin-top: 50px;
  }

  .alert {
    font-size: 12px;
    color: #999;
    margin-top: 50px;
  }

  .ready-jump-cp{
    font-size: 13px;
    color: var(--el-color-primary);
  }
}
</style>
