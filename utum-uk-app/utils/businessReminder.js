import { getTemporarySamplingPendingCount } from '@/api/soiltest/temporarySampling'
import { getOriginalApprovalPendingCount } from '@/api/soiltest/originalApproval'

// 新增业务提醒时，在此注册计数接口、展示信息和目标页面。
export const businessReminderSources = [
  {
    type: 'ORIGINAL_RECORD_APPROVAL',
    scope: 'global',
    businessLabel: '原始记录校核',
    title: '原始记录待校核',
    description: '查看并校核试验人员提交的原始记录',
    icon: 'notification',
    url: '/pages/soiltest/originalApproval/index?scope=todo',
    loadCount: async () => {
      const res = await getOriginalApprovalPendingCount()
      return Number(res.data?.total || 0)
    }
  },
  {
    type: 'TEMPORARY_SAMPLING',
    scope: 'project',
    businessLabel: '临时样品',
    title: '临时样品信息待补全',
    description: '请补全取样信息并转为正式取样',
    icon: 'compose',
    url: '/pages/soiltest/temporarySampling/index',
    loadCount: async projectId => {
      const res = await getTemporarySamplingPendingCount(projectId)
      return Number(res.data?.total || 0)
    }
  }
]

export async function loadBusinessReminders(projectId) {
  const sources = businessReminderSources.filter(source => source.scope === 'global' || projectId)
  return Promise.all(sources.map(async source => {
    const reminder = { ...source, url: typeof source.url === 'function' ? source.url(projectId) : source.url }
    try {
      return { ...reminder, count: Math.max(0, await source.loadCount(source.scope === 'global' ? undefined : projectId)) }
    } catch (error) {
      console.warn(`加载业务提醒失败: ${source.type}`, error)
      return { ...reminder, count: 0 }
    }
  }))
}
