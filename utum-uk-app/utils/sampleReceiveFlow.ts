import { getInfoByRqCode } from '@/api/borehole/sampling'
import { hasBatch, listSamping, receiveSampling } from '@/api/soiltest/entrustsamping'

const S_TEST_MAP: Record<number, string> = {
  0: '常规',
  1: '颗粒分析',
  2: '固结系数',
  3: '高压固结',
  4: '固结快剪',
  5: '无侧限',
  6: '收缩试验',
  7: '热物理',
  8: '有机质',
  9: '渗透试验',
  10: '三轴试验',
  11: '天然坡度',
  12: '自由膨胀',
  13: '腐蚀性',
  14: '其它'
}

const R_TEST_MAP: Record<number, string> = {
  0: '天然',
  1: '风干',
  2: '饱和',
  3: '软化系数k',
  4: '密度',
  5: '热物理',
  6: '点荷载',
  7: '波速',
  8: '特殊要求'
}

const W_TEST_MAP: Record<number, string> = {
  0: '水样来源',
  1: '水对混凝土结构腐蚀性',
  2: '特殊要求',
  3: '备注'
}

type ReceiveStatus = 'invalid-code' | 'no-entrust' | 'need-batch' | 'ok'

export interface ReceiveContextResult {
  status: ReceiveStatus
  sampling?: any
  entrust?: any
  testInfo?: string
  nextBatchSampleNumber?: string | null
}

export function getTestInfoBySampingEntity(sampling: any): string {
  if (!sampling || !sampling.data) {
    return ''
  }
  let testArr: any[] = []
  try {
    testArr = JSON.parse(sampling.data)
  } catch (e) {
    return ''
  }
  let test = ''
  const type = sampling.smapingType
  const testMap = type === '土样' ? S_TEST_MAP : type === '岩样' ? R_TEST_MAP : type === '水样' ? W_TEST_MAP : {}
  for (let i = 0; i < testArr.length; i++) {
    const value = testArr[i]
    if (value == null || testMap[i] == null) {
      continue
    }
    if (typeof value === 'boolean') {
      if (value) {
        test += `${testMap[i]}\n`
      }
      continue
    }
    if (typeof value === 'string') {
      test += `${testMap[i]}:${value}\n`
    }
  }
  return test
}

export async function getReceiveContextBySampleCode(projectId: string, sampleRqCode: string): Promise<ReceiveContextResult> {
  const samplingRes = await getInfoByRqCode(projectId, sampleRqCode)
  if (!(samplingRes.code === 200 && samplingRes.data)) {
    return { status: 'invalid-code' }
  }
  const sampling = samplingRes.data
  const entrustRes = await listSamping({ pageNum: 1, pageSize: 1, sampingId: sampling.id })
  if (!(entrustRes.code === 200 && entrustRes.rows && entrustRes.rows.length > 0)) {
    return { status: 'no-entrust', sampling }
  }
  const entrust = entrustRes.rows[0]
  let nextBatchSampleNumber: string | null = null
  if (entrust.entrustId != null) {
    const batchInfo = await hasBatch({
      entrustId: entrust.entrustId
    })
    if (batchInfo.code === 200 && batchInfo.data) {
      nextBatchSampleNumber = batchInfo.data.nextSampleNumber
    } else {
      return { status: 'need-batch', sampling, entrust }
    }
  }
  return {
    status: 'ok',
    sampling,
    entrust,
    testInfo: getTestInfoBySampingEntity(entrust),
    nextBatchSampleNumber
  }
}

export async function receiveBySamplingId(sampingId: string, isPackagingIntact = 0, areLabelsComplete = 0) {
  return receiveSampling({
    sampingId,
    isPackagingIntact,
    areLabelsComplete
  })
}
