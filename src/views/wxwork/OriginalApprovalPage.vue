<template>
  <main class="original-approval-page" v-loading="loading">
    <h1>原始记录校核</h1>
    <el-result v-if="error" icon="error" :title="error"><template #extra><el-button type="primary" @click="authorize">重新登录</el-button></template></el-result>
    <OriginalApprovalDetail v-else-if="ready" :id="id" :preview-file="previewOriginalFile" :close-preview="closeOriginalPreview" @resubmit="resubmit" />
    <OriginalApprovalCreate ref="createRef" @submitted="submitted" />
    <DocumentPreview ref="originalPreviewRef" />
  </main>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getToken, setToken } from '@/utils/auth'
import request from '@/utils/request'
import useUserStore from '@/store/modules/user'
import { wxworkApprovalLogin } from '@/api/manage/login'
import OriginalApprovalDetail from '@/views/project/soiltest/processdata/components/OriginalApprovalDetail.vue'
import OriginalApprovalCreate from '@/views/project/soiltest/processdata/components/OriginalApprovalCreate.vue'
import DocumentPreview from '@/components/DocumentPreview/index.vue'
const route = useRoute(), router = useRouter(), userStore = useUserStore()
const id = ref(String(route.query.id || '')), ready = ref(false), loading = ref(true), error = ref(''), createRef = ref()
const originalPreviewRef = ref()
async function previewOriginalFile(file) {
  if (!originalPreviewRef.value) throw new Error('预览组件未就绪')
  return originalPreviewRef.value.open(file)
}
function closeOriginalPreview() { originalPreviewRef.value?.close() }
async function authorize() {
  if (!/MicroMessenger|wxwork/i.test(navigator.userAgent)) {
    router.replace({ path: '/login', query: { redirect: '/wxwork/original-approval?id=' + id.value } }); return
  }
  const res = await request({ url: '/wxwork/originalApprovalOAuthUrl', params: { id: id.value }, headers: { isToken: false } })
  if (!res.url) throw new Error('获取企业微信登录地址失败')
  window.location.replace(res.url)
}
onMounted(async () => {
  try {
    if (!/^[a-f0-9]{32}$/i.test(id.value)) throw new Error('缺少有效的原始记录校核编号')
    if (route.query.code) {
      const res = await wxworkApprovalLogin(String(route.query.code))
      setToken(res.token); userStore.token = res.token
      sessionStorage.setItem('original-record-wx-token', res.token)
      await router.replace({ path: '/wxwork/original-approval', query: { id: id.value } })
    } else if (!getToken() || (/MicroMessenger|wxwork/i.test(navigator.userAgent) && sessionStorage.getItem('original-record-wx-token') !== getToken())) {
      await authorize(); return
    }
    await userStore.getInfo(); ready.value = true
  } catch (e) { error.value = e.message || '登录失败，请重新登录' }
  finally { loading.value = false }
})
function resubmit(record) { createRef.value.open(record.projectId, record.businessType, record) }
async function submitted(newId) { id.value = newId; await router.replace({ path: '/wxwork/original-approval', query: { id: newId } }) }
</script>
<style scoped>
.original-approval-page { max-width: 1100px; padding: 20px; margin: 0 auto; min-height: 100vh; background: #fff; }
h1 { margin: 0 0 20px; font-size: 20px; color: #303133; }
@media (max-width: 600px) { .original-approval-page { padding: 12px; } }
</style>
